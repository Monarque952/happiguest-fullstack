# HappiGuest — Third-Party Notices

This file records material third-party components known to be used by HappiGuest.
It is a compliance aid, not a replacement for the exact license texts shipped by
those projects or for the machine-readable dependency manifests/lockfiles of a
specific HappiGuest release.

## Licensing principle

The HappiGuest proprietary license applies only to original HappiGuest materials.
Every third-party component remains governed by its own license. Inclusion of a
third-party component does not, by itself, grant rights in HappiGuest source code.

## Backend / JVM

Known direct dependencies include Kotlin, Ktor, kotlinx.serialization, JetBrains
Exposed, HikariCP, PostgreSQL JDBC, Flyway Community, java-jwt, Logback, JUnit,
Testcontainers, and `argon2-jvm`.

### Components requiring explicit compliance review

- **argon2-jvm 2.12** — LGPL-3.0. HappiGuest may remain proprietary while using
  this library, but any distribution of a combined binary/runtime package must
  preserve the rights and notices required by the LGPL. Do not remove or obscure
  the component's license information.
- **Logback** — distributed under its upstream dual-license terms. Use only in a
  manner permitted by the applicable upstream option and preserve notices where
  required.

## Android

Known direct dependencies include AndroidX/Jetpack Compose, CameraX, Kotlin
coroutines, Ktor Android client components, and Google ML Kit Barcode Scanning.

- AndroidX/Compose/CameraX components are generally distributed under permissive
  Android/Apache licensing; release-specific notices must still be generated from
  resolved artifacts.
- Google ML Kit Barcode Scanning is governed by Google's applicable SDK/ML Kit
  terms in addition to ordinary application privacy/data-disclosure obligations.

## Web clients

The Web Admin and Organizer clients use packages including Next.js, React,
TanStack Query, React Hook Form, Zod, Lucide, Tailwind-related tooling, and other
npm dependencies listed in their lockfiles.

The current npm lockfiles contain weak/file-level copyleft packages that require
release-specific review rather than relicensing HappiGuest as a whole:

- optional native `sharp`/`libvips` packages include **LGPL-3.0-or-later**
  components. `sharp` itself is permissively licensed, while packaged `libvips`
  artifacts can carry LGPL terms. If a production image actually includes such an
  artifact, retain its notices and satisfy the applicable LGPL distribution
  obligations;
- `axe-core` and `lightningcss` (including platform-specific/transitive variants)
  are present in the current npm dependency graph under **MPL-2.0**. MPL is
  file-level copyleft: HappiGuest's separate proprietary files can remain closed,
  while any MPL-covered files actually distributed must retain the rights and
  source-availability/noticing obligations required by MPL-2.0.

Some of these entries are development/build-time or optional transitive packages
and may not be present in a final runtime artifact. Their actual inclusion must be
checked from the release artifact/SBOM rather than inferred solely from a lockfile.

### Copied source component: shadcn/ui

The Organizer client configuration and UI source include/adapt components from
**shadcn/ui**, which is licensed under the MIT License. The following upstream
notice is preserved because MIT requires the copyright and permission notice to be
included in copies or substantial portions of the software:

MIT License

Copyright (c) 2023 shadcn

Permission is hereby granted, free of charge, to any person obtaining a copy of
this software and associated documentation files (the "Software"), to deal in the
Software without restriction, including without limitation the rights to use,
copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the
Software, and to permit persons to whom the Software is furnished to do so, subject
to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN
AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

This MIT notice applies to the shadcn/ui-derived material only. It does not license
original HappiGuest code under MIT.

## Container/runtime images

HappiGuest build/deployment definitions reference or can reference images such as:

- `node:20-alpine`;
- `gradle:9.3.1-jdk21`;
- `eclipse-temurin:21-jre`;
- `postgres:16-alpine`.

A container image is an aggregate of many packages. If HappiGuest distributes an
image to a third party rather than merely running it as a hosted service, the
release process must preserve the license/notices/source-offer obligations of the
packages actually present in that image.

## Release rule

Before transferring an APK, server binary, Docker/OCI image, installer, or source
bundle to a third party, generate and retain a release-specific SBOM/license report.
Weak-copyleft components are allowed only when their obligations are documented and
met. Strong-copyleft or source-available dependencies may not be introduced without
explicit legal/technical review under `docs/legal/OPEN_SOURCE_POLICY.md`.

For browser-delivered JavaScript, APKs, or other client artifacts that contain
third-party code, the applicable third-party notices must be shipped or made
reasonably accessible with the distributed artifact; keeping notices only inside a
private source repository is not the release-compliance mechanism.

## Historical licensing

Earlier HappiGuest copies, if any, that were validly distributed under a prior
license remain governed by the license that accompanied those copies. This file
applies to current/future proprietary releases and does not attempt to withdraw
historical grants.
