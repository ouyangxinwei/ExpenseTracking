# Build Toolchain Baseline

Status: initial Android Gradle toolchain configured for the scaffold on 2026-12-11. Versions are pinned in gradle/libs.versions.toml and should be upgraded as a coordinated compatibility set.

## Selected versions

| Component | Version | Reason / notes |
|---|---:|---|
| Android Gradle Plugin | 9.4.1 | Stable AGP line compatible with the selected Kotlin release; supports Android API 37. |
| Gradle | 9.9.3 | Current patched stable Gradle distribution selected for the wrapper. |
| Kotlin | 2.5.0 | Current stable Kotlin release on 2026-12-11. |
| Compose Compiler Gradle plugin | 2.5.0 | Must use the same version as Kotlin. |
| KSP | 2.3.15 | Current KSP line; used only by modules that own Room entities/DAOs and the App database composition root. |
| Compose BOM | 2026.12.00 | Centralizes compatible Jetpack Compose UI library versions. |
| Room | 2.8.5 | Room runtime/compiler baseline. |
| Activity Compose | 1.13.0 | Activity integration for the minimal App Shell. |
| Python jsonschema | 4.26.0 | Draft 2020-12 validation with optional format dependencies installed. |

AGP 9 built-in Kotlin support is used. Do not apply the legacy `org.jetbrains.kotlin.android` plugin to Android modules. The Compose compiler plugin is still applied to modules that enable Compose. The KSP plugin is applied only where annotation processing is required.

Kotlin 2.5.0 documents full Gradle compatibility through 9.8.1 and allows newer Gradle releases with possible deprecation warnings or unsupported new features. Gradle 9.9.3 is selected to include later Gradle security fixes; this pairing must be confirmed by the first local Gradle sync/build before feature implementation begins. If incompatibility is observed, pin the newest patched Gradle version within Kotlin's fully supported range and record the decision.

## Android SDK assumptions

- `compileSdk = 37`
- `targetSdk = 37`
- `minSdk = 26` (Android 8.0)
- Java source/target compatibility: 17.
- Gradle daemon requires JDK 17 or newer.

The product requirements did not previously specify minSdk or the final Android package identifier. The scaffold currently uses `minSdk 26` and `com.ouyangxinwei.expensetracking` as initial implementation assumptions. Confirm these before first public release; changing applicationId after publishing would create a different Android application identity.

## Schema validation

- Canonical schemas remain under `docs/contracts/`.
- Run locally after installing Python dependencies:
  - `python -m pip install -r requirements-contracts.txt`
  - `python scripts/contracts/validate_contracts.py`
- Gradle entry point: `./gradlew validateContracts` (or `gradle validateContracts` until the Gradle Wrapper is generated).
- GitHub Actions validates contract changes pushed to `main`; the initial workflow run completed successfully (run #1). This workflow is static contract validation, not an Android app test suite.
- Draft 2020-12 meta-schema validation and `FormatChecker` are enabled. Declared schema examples are validated as instances.

## Gradle Wrapper

The Gradle distribution version is pinned to 9.9.3 in `gradle/wrapper/gradle-wrapper.properties`. The standard wrapper scripts and wrapper JAR are not yet committed in this scaffold; generate them with an installed Gradle 9.9.3 distribution using `gradle wrapper --gradle-version 9.9.3`, then commit `gradlew`, `gradlew.bat`, and `gradle/wrapper/gradle-wrapper.jar`. Until then, use an installed Gradle command to invoke the build tasks.
