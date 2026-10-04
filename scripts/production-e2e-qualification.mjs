import crypto from 'node:crypto';

const apiBaseUrl = (process.env.HAPPI_E2E_API_URL || 'https://guest-api.happinesskolwezi.com').replace(/\/+$/, '');
const organizerBaseUrl = (process.env.HAPPI_E2E_ORGANIZER_URL || 'https://guest.happinesskolwezi.com').replace(/\/+$/, '');
const guestBaseUrl = (process.env.HAPPI_E2E_GUEST_URL || 'https://invite.happinesskolwezi.com').replace(/\/+$/, '');
const username = process.env.HAPPI_E2E_USERNAME;
const password = process.env.HAPPI_E2E_PASSWORD;
const existingEventId = process.env.HAPPI_E2E_EXISTING_EVENT_ID;

if (!username || !password) {
  throw new Error('Set HAPPI_E2E_USERNAME and HAPPI_E2E_PASSWORD only in the process environment.');
}

const fixture = {
  accessToken: null,
  refreshToken: null,
  eventId: null,
  organizationId: null,
  tableId: null,
  invitationId: null,
  accessId: null,
  guestToken: null,
  checkInId: null,
  existingEventOriginalStatus: null,
};

function unwrap(body) {
  return body && typeof body === 'object' && body.data && typeof body.data === 'object' ? body.data : body;
}

async function request(baseUrl, path, { method = 'GET', headers = {}, body, bearer, cookie, expected = null, label = path } = {}) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 20_000);
  try {
    const response = await fetch(`${baseUrl}${path}`, {
      method,
      redirect: 'manual',
      signal: controller.signal,
      headers: {
        Accept: 'application/json',
        ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
        ...(bearer ? { Authorization: `Bearer ${bearer}` } : {}),
        ...(cookie ? { Cookie: cookie } : {}),
        ...headers,
      },
      ...(body === undefined ? {} : { body: JSON.stringify(body) }),
    });
    const text = await response.text();
    let parsed = null;
    try {
      parsed = text ? JSON.parse(text) : null;
    } catch {
      parsed = text;
    }
    if (expected !== null && response.status !== expected) {
      const code = parsed?.error?.code || response.statusText || response.status;
      throw new Error(`${label}: expected ${expected}, received ${response.status} ${code}`);
    }
    if (expected === null && !response.ok) {
      const code = parsed?.error?.code || response.statusText || response.status;
      throw new Error(`${label}: received ${response.status} ${code}`);
    }
    return { response, body: parsed };
  } finally {
    clearTimeout(timer);
  }
}

function cookiesFrom(response) {
  const values = typeof response.headers.getSetCookie === 'function'
    ? response.headers.getSetCookie()
    : [response.headers.get('set-cookie')].filter(Boolean);
  return values.map((value) => value.split(';', 1)[0]).join('; ');
}

function assert(condition, message) {
  if (!condition) throw new Error(message);
}

function unique(label) {
  return `HappiGuest E2E ${label} ${new Date().toISOString()} ${crypto.randomUUID()}`;
}

async function loginApi() {
  const result = await request(apiBaseUrl, '/api/v1/auth/login', {
    method: 'POST',
    body: { username, password, deviceId: `happiguest-e2e-${crypto.randomUUID()}` },
    expected: 200,
    label: 'API login',
  });
  const body = unwrap(result.body);
  fixture.accessToken = body?.accessToken;
  fixture.refreshToken = body?.refreshToken;
  assert(fixture.accessToken, 'API login did not return an access token');
}

async function runQualification() {
  await loginApi();

  const me = unwrap(await request(apiBaseUrl, '/api/v1/auth/me', { bearer: fixture.accessToken, expected: 200, label: 'current user' }).then((r) => r.body));
  assert(me?.username, 'current user response is incomplete');

  if (existingEventId) {
    fixture.eventId = existingEventId;
    const existingEvent = unwrap((await request(apiBaseUrl, `/api/v1/events/${fixture.eventId}`, {
      bearer: fixture.accessToken,
      expected: 200,
      label: 'existing event lookup',
    })).body);
    fixture.existingEventOriginalStatus = existingEvent?.status;
    assert(['ACTIVE', 'ARCHIVED'].includes(fixture.existingEventOriginalStatus), 'existing event must be ACTIVE or ARCHIVED');
    if (fixture.existingEventOriginalStatus === 'ARCHIVED') {
      await request(apiBaseUrl, `/api/v1/events/${fixture.eventId}/restore`, {
        method: 'POST', bearer: fixture.accessToken, expected: 200, label: 'existing event activation',
      });
    }
  } else {
    const organization = unwrap((await request(apiBaseUrl, '/api/v1/organizations', {
      method: 'POST',
      bearer: fixture.accessToken,
      body: { name: unique('organization'), slug: `happiguest-e2e-${crypto.randomUUID().slice(0, 8)}` },
      expected: 200,
      label: 'temporary organization creation',
    })).body);
    fixture.organizationId = organization?.id;
    assert(fixture.organizationId, 'temporary organization creation did not return an id');

    await request(apiBaseUrl, `/api/v1/organizations/${fixture.organizationId}`, {
      method: 'PATCH', bearer: fixture.accessToken,
      body: { name: organization.name, slug: organization.slug },
      expected: 200, label: 'organization lifecycle update',
    });

    const event = unwrap((await request(apiBaseUrl, `/api/v1/organizations/${fixture.organizationId}/events`, {
      method: 'POST',
      bearer: fixture.accessToken,
      body: { name: unique('event'), startsAt: new Date().toISOString() },
      expected: 200,
      label: 'temporary event creation',
    })).body);
    fixture.eventId = event?.id;
    assert(fixture.eventId, 'temporary event creation did not return an id');

    await request(apiBaseUrl, `/api/v1/events/${fixture.eventId}`, {
      method: 'PATCH', bearer: fixture.accessToken,
      body: { name: event.name, startsAt: event.startsAt, endsAt: event.endsAt },
      expected: 200, label: 'event lifecycle update',
    });

    // Newly created events start as DRAFT; the public RSVP contract only exposes ACTIVE events.
    await request(apiBaseUrl, `/api/v1/events/${fixture.eventId}/archive`, {
      method: 'POST', bearer: fixture.accessToken, expected: 200, label: 'event preparation archive',
    });
    await request(apiBaseUrl, `/api/v1/events/${fixture.eventId}/restore`, {
      method: 'POST', bearer: fixture.accessToken, expected: 200, label: 'event activation',
    });
  }

  const memberships = unwrap((await request(apiBaseUrl, '/api/v1/me/events', {
    bearer: fixture.accessToken, expected: 200, label: 'event membership listing',
  })).body);
  assert(Array.isArray(memberships) && memberships.some((item) => item.eventId === fixture.eventId && item.status === 'ACTIVE'), 'activated event is missing from active memberships');

  const eventHeaders = { 'X-Event-ID': fixture.eventId, 'X-Request-ID': crypto.randomUUID() };
  const table = unwrap((await request(apiBaseUrl, '/api/v1/tables', {
    method: 'POST', bearer: fixture.accessToken, headers: eventHeaders,
    body: { name: unique('table'), capacity: 1, notes: 'Temporary end-to-end qualification fixture' },
    expected: 200, label: 'table creation',
  })).body);
  fixture.tableId = table?.id;
  assert(fixture.tableId, 'table creation did not return an id');

  const qrValue = ` HG-E2E-${crypto.randomUUID()} `;
  const invitation = unwrap((await request(apiBaseUrl, '/api/v1/invitations', {
    method: 'POST', bearer: fixture.accessToken, headers: eventHeaders,
    body: { qrValue, displayName: unique('invitation'), type: 'SINGLE', capacity: 1, tableId: fixture.tableId, guests: [{ name: unique('guest') }] },
    expected: 200, label: 'invitation creation',
  })).body);
  fixture.invitationId = invitation?.id;
  assert(fixture.invitationId, 'invitation creation did not return an id');

  const guestLink = unwrap((await request(apiBaseUrl, `/api/v1/events/${fixture.eventId}/invitations/${fixture.invitationId}/guest-link`, {
    method: 'POST', bearer: fixture.accessToken, expected: 200, label: 'guest link creation',
  })).body);
  fixture.accessId = guestLink?.accessId;
  const guestUrl = guestLink?.url;
  assert(fixture.accessId && guestUrl, 'guest link creation did not return access data');
  fixture.guestToken = new URL(guestUrl).pathname.split('/').filter(Boolean).at(-1);
  assert(fixture.guestToken, 'guest link token could not be extracted');

  const guestPage = await request(guestBaseUrl, `/i/${encodeURIComponent(fixture.guestToken)}`, { expected: 200, label: 'guest invitation page' });
  assert(typeof guestPage.body === 'string' && guestPage.body.includes('HappiGuest'), 'guest invitation page marker is missing');

  const resolved = unwrap((await request(apiBaseUrl, '/api/v1/public/invitation-links/resolve', {
    method: 'POST', body: { token: fixture.guestToken }, expected: 200, label: 'public invitation resolution',
  })).body);
  assert(resolved?.accessId === fixture.accessId && resolved.guests?.length === 1, 'public invitation resolution returned incomplete data');

  const currentRsvp = unwrap((await request(apiBaseUrl, `/api/v1/public/invitations/${fixture.accessId}/rsvp`, {
    bearer: fixture.guestToken, expected: 200, label: 'public RSVP read',
  })).body);
  assert(currentRsvp?.status === 'PENDING', 'new public invitation should start as PENDING');
  const guestId = resolved.guests[0].id;
  const rsvp = unwrap((await request(apiBaseUrl, `/api/v1/public/invitations/${fixture.accessId}/rsvp`, {
    method: 'PUT', bearer: fixture.guestToken, headers: { 'Idempotency-Key': `happiguest-e2e-rsvp-${crypto.randomUUID()}` },
    body: { status: 'ACCEPTED', confirmedGuestIds: [guestId], preferences: {} }, expected: 200, label: 'public RSVP submission',
  })).body);
  assert(rsvp?.status === 'ACCEPTED' && rsvp.confirmedGuestIds?.includes(guestId), 'public RSVP submission was not persisted');

  const resolvedQr = unwrap((await request(apiBaseUrl, '/api/v1/invitations/resolve', {
    method: 'POST', bearer: fixture.accessToken, headers: eventHeaders, body: { qrValue }, expected: 200, label: 'exact QR resolution',
  })).body);
  assert(resolvedQr?.id === fixture.invitationId, 'exact QR resolution did not find the invitation');

  const checkIn = unwrap((await request(apiBaseUrl, '/api/v1/check-ins', {
    method: 'POST', bearer: fixture.accessToken, headers: { ...eventHeaders, 'Idempotency-Key': `happiguest-e2e-checkin-${crypto.randomUUID()}` },
    body: { invitationId: fixture.invitationId, persons: 1, deviceId: 'happiguest-e2e-device' }, expected: 200, label: 'check-in creation',
  })).body);
  fixture.checkInId = checkIn?.checkInId;
  assert(fixture.checkInId && checkIn.admittedCount === 1 && checkIn.remainingCount === 0, 'check-in counters are inconsistent');

  const history = unwrap((await request(apiBaseUrl, '/api/v1/check-ins?page=0&size=20', {
    bearer: fixture.accessToken, headers: eventHeaders, expected: 200, label: 'check-in history',
  })).body);
  assert(Array.isArray(history) && history.some((item) => item.id === fixture.checkInId), 'check-in history did not return the created passage');

  await request(apiBaseUrl, `/api/v1/check-ins/${fixture.checkInId}/reverse`, {
    method: 'POST', bearer: fixture.accessToken, headers: eventHeaders, body: { reason: 'Temporary end-to-end qualification cleanup' }, expected: 200, label: 'check-in reversal',
  });

  const organizerLogin = await request(organizerBaseUrl, '/organizer/api/auth/login', {
    method: 'POST', body: { username, password }, expected: 200, label: 'organizer portal login',
  });
  const organizerCookie = cookiesFrom(organizerLogin.response);
  assert(organizerCookie.includes('hgo_access_token=') && organizerCookie.includes('hgo_refresh_token='), 'organizer portal did not set scoped session cookies');
  const organizerHeaders = { Cookie: organizerCookie, 'X-Event-ID': fixture.eventId };
  for (const [label, path] of [
    ['organizer event details', `/organizer/api/backend/api/v1/events/${fixture.eventId}`],
    ['organizer invitations', '/organizer/api/backend/api/v1/invitations?query=&page=0&size=50'],
    ['organizer tables', '/organizer/api/backend/api/v1/tables'],
    ['organizer memberships', `/organizer/api/backend/api/v1/events/${fixture.eventId}/memberships`],
  ]) {
    await request(organizerBaseUrl, path, { headers: organizerHeaders, expected: 200, label });
  }

  console.log('Production end-to-end qualification: PASS (organizer, guest RSVP, exact QR, check-in, reversal and organizer proxy)');
}

async function cleanup() {
  const errors = [];
  const safe = async (label, operation) => {
    try { await operation(); } catch (error) { errors.push(`${label}: ${error.message}`); }
  };

  if (fixture.checkInId && fixture.accessToken && fixture.eventId) {
    // Reversal is idempotent from the fixture's perspective; do not retry after a successful reversal.
  }
  if (fixture.guestToken && fixture.accessId) {
    await safe('guest link revoke', () => request(apiBaseUrl, `/api/v1/events/${fixture.eventId}/invitations/${fixture.invitationId}/guest-link/revoke`, {
      method: 'POST', bearer: fixture.accessToken, expected: 204, label: 'guest link revoke',
    }));
  }
  if (fixture.invitationId && fixture.eventId) {
    await safe('invitation unassign', () => request(apiBaseUrl, `/api/v1/invitations/${fixture.invitationId}`, {
      method: 'PATCH', bearer: fixture.accessToken, headers: { 'X-Event-ID': fixture.eventId },
      body: { displayName: 'HappiGuest E2E temporary invitation', type: 'SINGLE', capacity: 1, tableId: null, guests: [{ name: 'HappiGuest E2E temporary guest' }] },
      expected: 200, label: 'invitation unassign',
    }));
    await safe('invitation cancel', () => request(apiBaseUrl, `/api/v1/invitations/${fixture.invitationId}/cancel`, {
      method: 'POST', bearer: fixture.accessToken, headers: { 'X-Event-ID': fixture.eventId },
      body: { reason: 'Temporary end-to-end qualification cleanup' }, expected: 200, label: 'invitation cancel',
    }));
  }
  if (fixture.tableId && fixture.eventId) {
    await safe('table delete', () => request(apiBaseUrl, `/api/v1/tables/${fixture.tableId}`, {
      method: 'DELETE', bearer: fixture.accessToken, headers: { 'X-Event-ID': fixture.eventId }, expected: 200, label: 'table delete',
    }));
  }
  if (fixture.eventId && fixture.accessToken && fixture.existingEventOriginalStatus === 'ARCHIVED') {
    await safe('event archive', () => request(apiBaseUrl, `/api/v1/events/${fixture.eventId}/archive`, {
      method: 'POST', bearer: fixture.accessToken, expected: 200, label: 'event archive',
    }));
  }
  if (fixture.organizationId && fixture.accessToken) {
    await safe('organization archive', () => request(apiBaseUrl, `/api/v1/organizations/${fixture.organizationId}/archive`, {
      method: 'POST', bearer: fixture.accessToken, expected: 200, label: 'organization archive',
    }));
  }
  if (fixture.accessToken) {
    await safe('API logout', () => request(apiBaseUrl, '/api/v1/auth/logout', {
      method: 'POST', bearer: fixture.accessToken, body: { refreshToken: fixture.refreshToken }, expected: 204, label: 'API logout',
    }));
  }
  if (errors.length) throw new Error(`Cleanup incomplete: ${errors.join('; ')}`);
  console.log(`Production end-to-end cleanup: PASS (link revoked, invitation canceled, table deleted${fixture.existingEventOriginalStatus === 'ARCHIVED' ? ', event re-archived' : ''})`);
  if (fixture.organizationId) console.log('Temporary organization archived: V1.1 preserves its audit trail and exposes no physical organization deletion.');
}

let failure = null;
try {
  await runQualification();
} catch (error) {
  failure = error;
  console.error(`Production end-to-end qualification: FAIL (${error.message})`);
}

try {
  await cleanup();
} catch (error) {
  console.error(error.message);
  if (!failure) failure = error;
}

if (failure) process.exitCode = 1;
