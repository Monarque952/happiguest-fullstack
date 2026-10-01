# HappiGuest Proprietary Transition Record

## Decision

Effective for current/future releases adopting the repository `LICENSE`, original
HappiGuest code is distributed as proprietary software. The product's business
logic and source code are not part of ordinary customer access or delivery.

This transition intentionally does **not** attempt to remove, relicense, or evade
the licenses of third-party dependencies. Those components remain under their own
terms.

## What changes

- repository-level licensing of original HappiGuest materials moves away from the
  previous AGPL notice to the HappiGuest Proprietary Software License;
- the README and NOTICE no longer promise public corresponding source for future
  proprietary versions;
- third-party obligations are separated into `THIRD_PARTY_NOTICES.md`;
- dependency policy is documented in `OPEN_SOURCE_POLICY.md`;
- npm lockfiles receive an automated license-policy check.

## What does not change

This transition makes no functional change to:

- Android application behavior;
- backend/API behavior;
- database schema or migrations;
- authentication/authorization;
- web-client behavior;
- deployment topology;
- dependency versions.

## Historical copies

A change of license for future copies does not purport to revoke rights already
validly granted with an earlier copy. If an earlier HappiGuest copy was supplied
under AGPL or another license, that copy must be treated according to the terms that
accompanied it.

## Ownership assumption used for this transition

The transition is based on the rights holder's statement that KIZELE MWINE Ameno is
the owner of the original HappiGuest system and that no third-party developer owns
original HappiGuest application/business code requiring consent to relicense.
If contrary evidence is discovered (for example, externally owned code copied into
the repository), that component must be isolated and reviewed before this branch is
merged.

No assignment of HappiGuest intellectual property to MonarQue Group S.A.S. or LTEX
is recorded by this transition. The intended structure is personal ownership by
KIZELE MWINE Ameno, with any exploitation or commercialization by MonarQue Group
S.A.S. through LTEX governed by a separate written operating licence granted by the
rights holder. This repository transition does not itself grant that licence.

## Commercial operating model

Ordinary customers receive access to the service and, where applicable, compiled
client applications. They do not receive HappiGuest source code or intellectual
property. Any future sale/assignment of the system, including source code and IP,
requires a separate written transfer executed by the lawful rights holder.

The contemplated commercial operating licence for MonarQue Group S.A.S. is a
separate contractual instrument from the repository software licence. It should
define the scope, exclusivity or non-exclusivity, territory, duration, sublicensing
rights, commercialization rights, termination, and treatment of future versions
without transferring copyright unless a later written assignment expressly
provides for it.

## Third-party compliance

Permissive and compatible weak-copyleft dependencies may continue to be used under
their original terms. In particular, use of an LGPL component does not by itself
make original HappiGuest business code open source; however, distribution of a
combined artifact can create notice, replacement/relinking, source, or other
component-specific obligations that must be satisfied.

Hosted operation and delivery of binaries/containers are therefore treated as
separate compliance scenarios. Artifact-specific SBOM/license reports should be
retained for releases delivered to third parties.

## Merge gate

Before merging this transition into `main`:

1. license-policy tests must pass;
2. current npm lockfiles must contain no blocked license class under the policy;
3. branch diff must contain no application/runtime behavior change;
4. existing project CI must remain green;
5. any newly discovered third-party code with unclear ownership/licensing must be
   resolved or excluded;
6. current-facing documentation must contain no contradictory statement that the
   current proprietary HappiGuest code is distributed under AGPL or that network
   users are entitled to HappiGuest proprietary source code.

This document is an engineering/compliance record and is not a substitute for
jurisdiction-specific legal advice where a transaction, dispute, acquisition,
operating licence, or source-code assignment requires counsel.
