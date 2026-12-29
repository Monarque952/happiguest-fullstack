# F6 — Guest Web / PWA

## Scope

F6 enriches the existing Guest Web/PWA without changing the public marketing site, Android client or payment integration. A small additive backend projection was added so the backend remains the authority for invitation validity, allowed sessions, RSVP policy, consent, capacity and deadline enforcement.

## Delivered

- Displays the invitation status (`PENDING`, `ACCEPTED`, `DECLINED`) in a clear guest-facing state.
- Displays the event end time when supplied, public description and practical information.
- Displays only the event sessions linked to the invitation's active access entitlement, including venue information and cancellation state.
- Applies the public RSVP policy: `NOT_REQUIRED` shows information without an RSVP form; `OPTIONAL` and `REQUIRED` expose the response flow with distinct guidance.
- Keeps the invitation projection readable after the RSVP deadline and marks `rsvpClosed`; RSVP mutation remains rejected by the backend after the deadline.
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

From `backend`:

```text
..\gradlew.bat ktlintCheck test --no-daemon            # BUILD SUCCESSFUL
```

The tests cover a positive RSVP, practical information and consent blocking, `NOT_REQUIRED`, and an unknown invitation without exposing the token in the rendered UI.

## Limits and gate status

`READY_FOR_REVIEW`, not `VALIDATED`. No production deployment or authenticated browser/device journey was performed in this tranche. Public sessions/programme are now covered by the additive projection and verified by backend integration tests. Guest ticket/pass views remain outside F6: F7 still needs a dedicated public credential contract and policy. A complete F6 gate still needs responsive/browser evidence and production-like E2E against a synthetic invitation, without logging or capturing the bearer URL.

## Rollback

Revert the F6 commit/PR; the change is forward-compatible and contains no database migration, payment provider change or production data mutation.
