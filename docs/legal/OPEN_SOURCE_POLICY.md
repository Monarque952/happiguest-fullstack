# HappiGuest Open-Source Dependency Policy

## Objective

HappiGuest is proprietary software. Original HappiGuest business logic and source
code must remain closed unless the lawful rights holder expressly decides otherwise.
Third-party software may be used when its license is compatible with that model and
its obligations are satisfied.

## Default policy

### Allowed by default

Permissive licenses such as MIT, ISC, BSD-2-Clause, BSD-3-Clause, Apache-2.0,
PostgreSQL-style, and similar licenses may be used subject to their attribution,
notice, patent, and redistribution terms.

### Review required, not automatically prohibited

Weak/file-level copyleft and similar licenses such as LGPL, MPL, EPL, and CDDL
require review before a new dependency is introduced or an existing dependency is
materially changed. They may be compatible with proprietary HappiGuest releases,
but release packaging must preserve their specific obligations.

Known examples in the current dependency graph include `argon2-jvm`, optional
`libvips` artifacts brought through the web toolchain, and MPL-2.0 packages such as
`axe-core` and `lightningcss`/platform-specific variants. A lockfile entry does not
prove that a package is present in the final runtime artifact; artifact/SBOM review
remains the release-level source of truth.

### Blocked pending explicit approval

Do not introduce the following into HappiGuest production dependencies without an
explicit legal and architectural review:

- AGPL;
- GPL strong-copyleft libraries/components where linking/combination would impose
  incompatible source-disclosure obligations;
- SSPL;
- Business Source License / BUSL dependencies whose production-use restrictions are
  incompatible with HappiGuest commercial operation;
- Commons Clause restrictions;
- non-commercial-only licenses;
- licenses that prohibit commercial SaaS use, resale, or ordinary proprietary
  distribution required by the product model;
- dependencies with missing licence metadata, `UNLICENSED` metadata, or a package
  manifest that merely refers to an unreviewed external licence file.

A blocked classification is a review gate, not a claim that every possible use of
the license is unlawful. A dependency can be approved after its actual licence and
intended integration/distribution model have been reviewed and documented.

## Distribution model

HappiGuest should preferably be operated as a hosted service controlled by LTEX /
MonarQue Group under the separate exploitation licence granted by the rights holder,
with compiled mobile/web clients delivered only as needed. Source code is not part
of ordinary customer delivery.

If binaries, APKs, containers, installers, or server packages are delivered to a
third party, a release-specific SBOM and third-party-notice bundle must be retained
with that release. Proprietary terms must not be used to restrict rights that a
recipient independently receives in third-party components under their own
licenses.

## Source-code transfer

Transfer of HappiGuest source code or intellectual property is outside ordinary
product licensing. It requires a separate written assignment, sale, escrow, or
source-code license authorized by the lawful rights holder.

## CI enforcement

The repository license-policy workflow audits npm lockfiles. It:

- fails on detected blocked license classes;
- fails closed when a dependency has missing, `UNLICENSED`, or unresolved licence
  metadata;
- reports weak-copyleft license classes for human review;
- does not treat LGPL as GPL;
- does not replace artifact-level release compliance checks.

JVM/Android dependencies must additionally be reviewed from their resolved release
artifacts because Gradle manifests do not provide a reliable complete license
inventory by themselves.

## Historical versions

This policy applies prospectively to proprietary HappiGuest releases. It does not
purport to revoke license rights already validly granted with historical copies.
