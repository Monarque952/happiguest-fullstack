const baseUrl = (process.env.HAPPIGUEST_BACKEND_URL || '').replace(/\/+$/, '');
const username = process.env.HAPPI_SMOKE_USERNAME;
const password = process.env.HAPPI_SMOKE_PASSWORD;

if (!baseUrl) {
  throw new Error('HAPPIGUEST_BACKEND_URL is required');
}

async function request(path, options = {}) {
  const response = await fetch(`${baseUrl}${path}`, {
    ...options,
    headers: {
      Accept: 'application/json',
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(options.headers || {}),
    },
  });

  const text = await response.text();
  let body = text;
  try {
    body = text ? JSON.parse(text) : null;
  } catch {
    // Keep non-JSON responses available for a useful failure message.
  }

  if (!response.ok) {
    const code = body?.error?.code || response.statusText;
    throw new Error(`${path}: ${response.status} ${code}`);
  }

  return body;
}

await request('/health');
await request('/ready');
await request('/openapi.yaml');
console.log('Public health, readiness and OpenAPI checks: PASS');

if (!username || !password) {
  console.log('Authenticated checks: SKIPPED (set HAPPI_SMOKE_USERNAME and HAPPI_SMOKE_PASSWORD)');
  process.exit(0);
}

const login = await request('/api/v1/auth/login', {
  method: 'POST',
  body: JSON.stringify({ username, password, deviceId: 'happiguest-web-smoke' }),
});

if (!login?.accessToken || !login?.refreshToken) {
  throw new Error('Login response did not contain the expected tokens');
}

const authHeaders = { Authorization: `Bearer ${login.accessToken}` };
const currentUser = await request('/api/v1/auth/me', { headers: authHeaders });
const memberships = await request('/api/v1/me/events', { headers: authHeaders });

if (!currentUser?.role || !Array.isArray(memberships)) {
  throw new Error('Authenticated profile/event response has an unexpected shape');
}

const activeEvent = memberships.find((membership) => membership.status === 'ACTIVE');
const operationalEvent = activeEvent
  ? await request(`/api/v1/events/${activeEvent.eventId}`, { headers: authHeaders })
  : null;

if (activeEvent && operationalEvent?.status === 'ACTIVE') {
  const eventHeaders = { ...authHeaders, 'X-Event-ID': activeEvent.eventId };
  await request('/api/v1/statistics/dashboard', { headers: eventHeaders });
  await request('/api/v1/invitations?page=0&size=1', { headers: eventHeaders });
  await request('/api/v1/check-ins?page=0&size=1', { headers: eventHeaders });

  if (currentUser.role === 'SUPERVISOR' || currentUser.role === 'ADMIN') {
    await request('/api/v1/audit?page=0&size=1', { headers: eventHeaders });
  }
  console.log('Authenticated event-scoped dashboard, invitations, check-ins and audit checks: PASS');
} else {
  const reason = activeEvent ? `event ${activeEvent.eventId} is not ACTIVE` : 'the account has no ACTIVE event membership';
  console.log(`Authenticated event-scoped checks: SKIPPED (${reason})`);
}

const refreshed = await request('/api/v1/auth/refresh', {
  method: 'POST',
  body: JSON.stringify({ refreshToken: login.refreshToken }),
});

if (!refreshed?.accessToken || !refreshed?.refreshToken) {
  throw new Error('Refresh response did not contain rotated tokens');
}

await request('/api/v1/auth/logout', {
  method: 'POST',
  headers: { Authorization: `Bearer ${refreshed.accessToken}` },
  body: JSON.stringify({ refreshToken: refreshed.refreshToken }),
});

console.log(
  `Authenticated profile, event context, dashboard, invitations, check-ins${
    currentUser.role === 'SUPERVISOR' || currentUser.role === 'ADMIN'
      ? ', audit'
      : ''
  }, refresh rotation and logout: PASS`
);
