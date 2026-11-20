# Madhva Dvija

Android practice app for daily Nityanushthana: Dashboard, Sandhyavandana, Japa, Nitya Puja, Settings and the onboarding routine.

- Offline and local only. No login, no internet permission.
- Views and XML, portrait shell, Material 3 tokens (`dvija/src/main/res/values/*`), brand palette in `palette_tokens.xml`.
- Modules: `dvija` (app), `shared/core` (catalogue and practice codec), `designsystem` (shared tokens copied from the DesignSystem repo).

## Build

Open in Android Studio, or from a shell:

    .\gradlew.bat :dvija:assembleDebug
    .\gradlew.bat :dvija:testDebugUnitTest

Release signing is optional: place `keystore.properties` at the root (see `dvija/build.gradle.kts`). It is not committed.

## Docs

`docs/split/`: design tokens, information architecture, onboarding gap analysis, Nityanushthana brief, audit log, brand assets.
