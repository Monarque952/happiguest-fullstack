const baseUrl = (process.env.ORGANIZER_BASE_URL || 'https://guest.happinesskolwezi.com').replace(/\/+$/, '');
const username = process.env.ORGANIZER_SMOKE_USERNAME;
const password = process.env.ORGANIZER_SMOKE_PASSWORD;
let eventId = process.env.ORGANIZER_SMOKE_EVENT_ID;

function organizerPath(path) {
  return `/organizer${path.startsWith('/') ? path : `/${path}`}`;
}

async function request(path, options = {}) {
  const response = await fetch(`${baseUrl}${path}`, {
    redirect: 'manual',
    ...options,
    headers: {
      Accept: 'application/json',
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(options.headers || {}),
    },
  });
  const text = await response.text();
  let body = null;
  try {
    body = text ? JSON.parse(text) : null;
  } catch {
    // Keep non-JSON responses available through status and headers only.
  }
  return { response, body };
}

function requireStatus(label, result, expected) {
  if (result.response.status !== expected) {
    const code = result.body?.error?.code || result.response.statusText;
    throw new Error(`${label}: expected ${expected}, received ${result.response.status} ${code}`);
  }
}

function cookiesFrom(response) {
  const values = typeof response.headers.getSetCookie === 'function'
    ? response.headers.getSetCookie()
    : [response.headers.get('set-cookie')].filter(Boolean);
  return values.map((value) => value.split(';', 1)[0]).join('; ');
}

const root = await request('/organizer');
if (![307, 308].includes(root.response.status)) {
  throw new Error(`Organizer root redirect: expected 307 or 308, received ${root.response.status}`);
}
const rootLocation = root.response.headers.get('location');
const expectedRootLocations = new Set([`${baseUrl}/organizer/login`, `${baseUrl}/organizer/events`, '/organizer/login', '/organizer/events']);
if (!expectedRootLocations.has(rootLocation)) {
  throw new Error('Organizer root did not redirect to the login page');
}

requireStatus('Organizer login page', await request(organizerPath('/login')), 200);
requireStatus('Protected events page', await request(organizerPath('/events')), 307);
requireStatus('Refresh without session', await request(organizerPath('/api/auth/refresh'), { method: 'POST' }), 401);
requireStatus('Logout without session', await request(organizerPath('/api/auth/logout'), { method: 'POST' }), 200);
console.log('Organizer public routing and anonymous session boundaries: PASS');

if (!username || !password) {
  console.log('Organizer authenticated checks: SKIPPED (set ORGANIZER_SMOKE_USERNAME and ORGANIZER_SMOKE_PASSWORD)');
  process.exit(0);
}

const login = await request(organizerPath('/api/auth/login'), {
  method: 'POST',
  body: JSON.stringify({ username, password }),
});
requireStatus('Organizer login', login, 200);
const sessionCookie = cookiesFrom(login.response);
if (!sessionCookie.includes('hgo_access_token=') || !sessionCookie.includes('hgo_refresh_token=')) {
  throw new Error('Organizer login did not set the expected scoped session cookies');
}

const refreshed = await request(organizerPath('/api/auth/refresh'), { method: 'POST', headers: { Cookie: sessionCookie } });
requireStatus('Authenticated session refresh', refreshed, 200);
const refreshedCookie = cookiesFrom(refreshed.response);
if (!refreshedCookie.includes('hgo_access_token=') || !refreshedCookie.includes('hgo_refresh_token=')) {
  throw new Error('Organizer refresh did not rotate the expected scoped session cookies');
}

const sessionHeaders = { Cookie: refreshedCookie };
const me = await request(organizerPath('/api/backend/api/v1/auth/me'), { headers: sessionHeaders });
requireStatus('Current Organizer user', me, 200);
const events = await request(organizerPath('/api/backend/api/v1/me/events'), { headers: sessionHeaders });
requireStatus('Organizer event memberships', events, 200);

if (!eventId) {
  const memberships = Array.isArray(events.body) ? events.body : events.body?.data;
  eventId = memberships?.find((membership) => membership.status === 'ACTIVE')?.eventId;
}

if (eventId) {
  const eventHeaders = { ...sessionHeaders, 'X-Event-ID': eventId, 'X-Request-ID': crypto.randomUUID() };
  const eventDetails = await request(organizerPath(`/api/backend/api/v1/events/${eventId}`), { headers: eventHeaders });
  requireStatus('Event details', eventDetails, 200);

  // Memberships can remain active after their event has been archived. In that
  // case the API must reject operational reads with 403; report this as a
  // qualification skip instead of misclassifying it as a client regression.
  if (eventDetails.body?.status !== 'ACTIVE') {
    console.log(`Organizer event-scoped checks: SKIPPED (event ${eventId} status is ${eventDetails.body?.status || 'unknown'})`);
  } else {
    requireStatus('Invitation read', await request(organizerPath('/api/backend/api/v1/invitations?query=&page=0&size=50'), { headers: eventHeaders }), 200);
    requireStatus('Table read', await request(organizerPath('/api/backend/api/v1/tables'), { headers: eventHeaders }), 200);
    requireStatus('Team read', await request(organizerPath(`/api/backend/api/v1/events/${eventId}/memberships`), { headers: eventHeaders }), 200);
    console.log('Organizer authenticated event-scoped reads: PASS');

    if (process.env.ORGANIZER_SMOKE_TABLE_MUTATION === 'true') {
    const createdTable = await request(organizerPath('/api/backend/api/v1/tables'), {
      method: 'POST',
      headers: eventHeaders,
      body: JSON.stringify({ name: `Codex smoke table ${crypto.randomUUID()}`, capacity: 5 }),
    });
    requireStatus('Table create', createdTable, 200);
    const tableId = createdTable.body?.id;
    if (!tableId) throw new Error('Table create did not return an id');
    requireStatus('Table update', await request(organizerPath(`/api/backend/api/v1/tables/${tableId}`), {
      method: 'PATCH',
      headers: eventHeaders,
      body: JSON.stringify({ name: 'Codex smoke table updated', capacity: 6, notes: 'Qualification cleanup' }),
    }), 200);
    requireStatus('Table delete', await request(organizerPath(`/api/backend/api/v1/tables/${tableId}`), { method: 'DELETE', headers: eventHeaders }), 200);
    console.log('Organizer reversible table mutation: PASS');
    }

    if (process.env.ORGANIZER_SMOKE_INVITATION_MUTATION === 'true') {
    const qrValue = `codex-smoke-${crypto.randomUUID()}`;
    const createdInvitation = await request(organizerPath('/api/backend/api/v1/invitations'), {
      method: 'POST',
      headers: eventHeaders,
      body: JSON.stringify({ qrValue, displayName: 'Codex smoke invitation', type: 'SINGLE', capacity: 1, guests: [{ name: 'Codex smoke guest' }] }),
    });
    requireStatus('Invitation create', createdInvitation, 200);
    const invitationId = createdInvitation.body?.id;
    if (!invitationId) throw new Error('Invitation create did not return an id');
    requireStatus('Invitation update', await request(organizerPath(`/api/backend/api/v1/invitations/${invitationId}`), {
      method: 'PATCH',
      headers: eventHeaders,
      body: JSON.stringify({ qrValue, displayName: 'Codex smoke invitation updated', type: 'SINGLE', capacity: 1, guests: [{ name: 'Codex smoke guest updated' }] }),
    }), 200);
    requireStatus('Invitation block', await request(organizerPath(`/api/backend/api/v1/invitations/${invitationId}/block`), {
      method: 'POST',
      headers: eventHeaders,
      body: JSON.stringify({ reason: 'Qualification block' }),
    }), 200);
    requireStatus('Invitation unblock', await request(organizerPath(`/api/backend/api/v1/invitations/${invitationId}/unblock`), {
      method: 'POST',
      headers: eventHeaders,
      body: JSON.stringify({ reason: 'Qualification unblock' }),
    }), 200);
    requireStatus('Invitation cancel', await request(organizerPath(`/api/backend/api/v1/invitations/${invitationId}/cancel`), {
      method: 'POST',
      headers: eventHeaders,
      body: JSON.stringify({ reason: 'Qualification cleanup' }),
    }), 200);
    console.log('Organizer reversible invitation mutation: PASS');
    }
  }
} else {
  console.log('Organizer event-scoped checks: SKIPPED (set ORGANIZER_SMOKE_EVENT_ID)');
}

requireStatus('Organizer logout', await request(organizerPath('/api/auth/logout'), { method: 'POST', headers: sessionHeaders }), 200);
console.log('Organizer login, current user, memberships and logout: PASS');
