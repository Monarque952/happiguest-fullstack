# F6 — Guest Web / PWA

## Scope

F6 enriches the existing Guest Web/PWA without changing the public marketing site, backend contracts, Android client or payment integration. The backend remains the authority for invitation validity, RSVP policy, consent, capacity and deadline enforcement.

## Delivered

- Displays the invitation status (`PENDING`, `ACCEPTED`, `DECLINED`) in a clear guest-facing state.
- Displays the event end time when supplied, public description and practical information.
- Applies the public RSVP policy: `NOT_REQUIRED` shows information without an RSVP form; `OPTIONAL` and `REQUIRED` expose the response flow with distinct guidance.
- Adds the consent-version checkbox to the review step and blocks submission until required consent is accepted.
- Sends consent fields to the existing idempotent RSVP endpoint; no new endpoint or simulated result was introduced.
- Translates unknown/revoked links and rate limiting into understandable messages without displaying the bearer token.
- Keeps the existing token-in-memory and URL-clearing behavior. The service worker remains shell-only and never caches API responses or RSVP mutations.
- Does not add ticket/pass UI because no guest-facing ticket/pass contract is available in this phase. Showing one would be a false capability.

## Verification executed

From `clients/web-guest`:

```text
npm test -- --pool=forks --maxWorkers=1 --reporter=dot  # 4 tests passed
npm run typecheck                                      # exit 0
npm run lint                                           # exit 0
npm run build                                          # exit 0
```

The tests cover a positive RSVP, practical information and consent blocking, `NOT_REQUIRED`, and an unknown invitation without exposing the token in the rendered UI.

## Limits and gate status

`READY_FOR_REVIEW`, not `VALIDATED`. No production deployment or authenticated browser/device journey was performed in this tranche. Expired invitations remain backend-controlled: the current public resolve contract rejects an expired link, so the client does not claim to provide post-deadline read-only access. Public sessions/programme and guest ticket/pass views also require future backend contracts. A complete F6 gate still needs responsive/browser evidence and production-like E2E against a synthetic invitation, without logging or capturing the bearer URL.

## Rollback

Revert the F6 commit/PR; no database migration, backend route, payment provider or production data was changed.
