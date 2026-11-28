# Dwija

Formerly "Madhva Dvija". The display name is Dwija; the Gradle namespace, package (`com.hcworks.madhvadvija`) and application id (`in.hcworks.madhvadvija`) are unchanged so installed copies and backups keep working.

Android app for a daily practice routine: Nityanushthana (Sandhyavandana, Deva Puja), Pathana and Japa, Stotra, Svadhyaya, Progress and a private streak.

- Offline and local only. No login, no internet permission. Records stay on the device.
- Jetpack Compose and Material 3. Portrait main screens with a bottom navigation bar; landscape only for content readers. Room for records, DataStore for the onboarding draft, WorkManager for reminders.
- Earth palette (moss, terracotta, clay and oat; sage, peach and sand in dark mode), Baloo 2 type with Noto Sans for Kannada and Devanagari.
- Ritual procedures are not shown until a verified source is available (see `docs/spec`).

## Modules

- `dvija`: the app, including the Sandhyavandana streak home-screen widgets (`widget` package; compact and wide).
- `designsystem`: the app's design system (tokens, colours, type, theme, generic components). See `docs/design-system/DESIGN_SYSTEM.md`.
- `shared/core`: catalogue, codec and text models from the earlier MadhvaNidhi app. Not used by the app yet; kept for the planned encrypted export (see `docs/spec/STATUS.md`).

## Build and test

From a PowerShell prompt at the repository root:

    .\gradlew.bat :dvija:assembleDebug
    .\gradlew.bat :dvija:testDebugUnitTest

Release signing is optional: place `keystore.properties` at the root (see `dvija/build.gradle.kts`). It is not committed.

## Docs

- `docs/spec/FINAL_DEVELOPER_SPEC.md`: the developer specification (v1.0).
- `docs/spec/STATUS.md`: what is built, what was checked on a device, and what is open.
- `docs/spec/GAP_AND_REMOVAL.md`: gap analysis and the removal list.
- `docs/split/brand/`: brand icon source and generator.
