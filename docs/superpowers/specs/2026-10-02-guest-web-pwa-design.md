# Guest Web / PWA RSVP — Design Specification

## Objective

Create a public, mobile-first Guest Web / PWA for HappiGuest so an invited person can open a secure invitation link, view the approved public event information, respond to the RSVP, manage only the guests assigned to that invitation, and update the response before the event deadline.

This is a new public surface. It must not weaken the authenticated Organizer, operator Web, Android, or backend authorization model.

## Scope

### Included in the first Guest Web release

- A dedicated Next.js client in `clients/web-guest`.
- A dedicated public host: `https://invite.happinesskolwezi.com`.
- A token URL format: `https://invite.happinesskolwezi.com/i/<token>`.
- Public event information: event name, date/time, venue and organizer-approved practical information.
- Invitation-scoped guest list and capacity display.
- RSVP states: `PENDING`, `ACCEPTED`, `DECLINED`.
- Confirmation of the guests already assigned to the invitation.
- Optional dietary/accessibility/contact preferences configured for the event.
- A deadline after which RSVP mutations are rejected.
- A responsive installable PWA shell with no mutation support while offline.
- Organizer visibility of RSVP state and confirmed capacity.
- Audit, idempotency, rate limiting and authorization tests.

### Explicitly excluded from this release

- Public account creation or password authentication for guests.
- Guest access to another invitation, event administration or operator data.
- Adding arbitrary guests beyond the invitation capacity.
- Offline RSVP mutations.
- Vendor Portal, marketplace, billing, advanced planning and notification campaigns.
- The marketing site; it is a separate `clients/marketing` project and deployment track.

## Public access and security

1. The backend generates a cryptographically random invitation access token when an organizer requests a guest link.
2. Only a hash of the token is persisted; the raw token is returned once to the authorized Organizer action that generates or rotates the link.
3. The public API resolves the token to exactly one invitation and returns only a guest-safe projection.
4. The token can be revoked and rotated without changing the invitation or its operational QR value.
5. Tokens are never logged, included in audit metadata, or returned by authenticated invitation list endpoints.
6. Public endpoints are rate-limited and return indistinguishable not-found responses for invalid, revoked, cancelled or expired links where practical.
7. RSVP mutations require an explicit `Idempotency-Key`; replaying the same key and payload returns the same result.
8. Every mutation is checked server-side against invitation status, event status, RSVP deadline and capacity.
9. The Guest Web has no shared cookies with Organizer. Any guest session state is memory/local state only and contains no authority beyond the token.

## Backend contract

Add append-only migrations after V7. The exact migration number is selected from the current `main` at implementation time.

### Persistence concepts

- `event_public_settings`: event-scoped public title/details, venue, practical information, RSVP deadline and enabled preference fields.
- `invitation_access_tokens`: invitation-scoped token hash, creation/rotation/revocation timestamps and last-used metadata without storing the token.
- `invitation_rsvp`: one current response per invitation, status, confirmed guest IDs, preferences, timestamps and optimistic version.
- Sensitive changes are recorded in the existing audit stream without raw tokens or preference values that are not needed for accountability.

### Public routes

The public namespace must be distinct from authenticated operational routes. The implementation should use the following stable contract:

- `POST /api/v1/public/invitation-links/resolve` — resolve a raw token from the request body and return a guest-safe invitation view.
- `PUT /api/v1/public/invitations/{accessId}/rsvp` — replace the RSVP atomically using the token-bound access context and `Idempotency-Key`.
- `GET /api/v1/public/invitations/{accessId}/rsvp` — read the current guest-safe response for the same access context.

The resolve response returns an opaque `accessId`; it does not grant authority by itself. The Guest Web keeps the raw token in memory only and sends it as a bearer credential on the subsequent GET/PUT requests. The API must verify that the bearer token resolves to the same `accessId` on every request. The access ID is never accepted as a substitute for the token, and the raw token is not persisted in browser storage, cookies, URLs sent to the API, logs or analytics.

The public route must not accept an invitation UUID as an authorization substitute. The response must include the event display data, invitation display name, assigned guests, capacity, current RSVP status, confirmed guest IDs and deadline, but never the operational QR value, internal audit data, phone numbers, notes or other invitations.

### Authenticated Organizer routes

Extend the existing event-scoped Organizer contract with operations to:

- read and update public event settings;
- create or rotate an invitation guest link;
- revoke an invitation guest link;
- read RSVP summaries and confirmed capacity.

All operations remain protected by existing event memberships and permissions. Organizer is the only client allowed to create or rotate a link.

## Guest Web / PWA UX

The first screen must explain the event and invitation context before requesting input. The main flow is:

1. Token landing and safe loading/error state.
2. Event and invitation summary.
3. Attendance choice: “Je serai présent” / “Je ne pourrai pas venir”.
4. Guest confirmation for the assigned people only.
5. Optional preferences when enabled.
6. Review and explicit confirmation.
7. Success state with the ability to modify the answer before the deadline.

The UI must be French-first, keyboard accessible, readable on narrow screens, responsive up to desktop widths, and explicit about deadline, invalid link, revoked invitation, cancelled event, capacity conflicts and network failures.

## Deployment boundary

- `invite.happinesskolwezi.com` routes to the Guest Web container.
- `guest.happinesskolwezi.com/organizer` remains exclusively Organizer.
- `guest-api.happinesskolwezi.com` remains the API endpoint.
- Nginx must have a separate server block and TLS certificate for `invite.happinesskolwezi.com`.
- PWA manifest and service worker are scoped to the invite host and must not cache authenticated Organizer or API responses.

## Acceptance criteria

- A valid token can load only its own invitation and approved public event data.
- Invalid, revoked, cancelled and expired access cannot expose invitation data.
- A guest can submit an RSVP exactly once per idempotency key and safely retry it.
- RSVP deadline and capacity rules are enforced by the backend, not only by the UI.
- Organizer sees the updated RSVP summary without exposing guest tokens.
- Two invitations from the same event cannot read or mutate each other.
- Existing authenticated Android, operator Web and Organizer tests remain green.
- Guest Web tests cover loading, success, invalid link, deadline, capacity conflict, retry and accessibility-critical controls.
- The container builds reproducibly and the public host passes HTTPS, health and smoke checks.

## Follow-up marketing site

The site vitrine will be designed as a separate, public, mostly-static `clients/marketing` application deployed at `https://happinesskolwezi.com`. It will link to Organizer and Guest Web but will not share guest tokens, authenticated cookies or business data. It must not be introduced into the Guest Web implementation until the public RSVP contract is stable.
