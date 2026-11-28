# Dwija

Android app for a daily practice routine: Nityanushthana (Sandhyavandana, Deva Puja), Pathana and Japa, Stotra, Svadhyaya, Progress, a private streak, and a panchanga reference.

- Offline and local only. No login, no internet permission. Records stay on the device.
- Jetpack Compose and Material 3. Portrait main screens with a bottom navigation bar; landscape only for content readers. Room for records, DataStore for the onboarding draft, WorkManager for reminders.
- Earth palette (moss, terracotta, clay and oat; sage, peach and sand in dark mode), Baloo 2 type with Noto Sans for Kannada and Devanagari.
- Home-screen widgets for the Sandhyavandana streak (compact and wide).
- Japa: optional daily presets (10 to 1,080, or a custom count) and lifetime milestones (1,008 to 1,00,00,000), counted separately for Gayatri and Nama Japa.
- Panchanga: the Sri Sringeri Sharada Peetham panchanga for Paraabhava samvatsara (2026-27), shown in Kannada on the Resources tab. Calendar data only, with its source and review status.
- Ritual procedures are not shown until a verified source is available (see `docs/spec`).

Formerly "Madhva Dvija". The display name, theme and project are Dwija. The package (`com.hcworks.madhvadvija`), application id (`in.hcworks.madhvadvija`), database file and backup format tag keep the earlier name, so installed copies and backups keep working.

## Modules

- `dvija`: the app.
- `designsystem`: the app's design system (tokens, colours, type, theme, generic components). See `docs/design-system/DESIGN_SYSTEM.md`.

## Build and test

From a PowerShell prompt at the repository root:

    .\gradlew.bat :dvija:assembleDebug
    .\gradlew.bat :dvija:testDebugUnitTest
    .\gradlew.bat :dvija:connectedDebugAndroidTest

On macOS or Linux, use an installed Gradle 8.11 or later (`gradle :dvija:assembleDebug`); the repository carries only the Windows wrapper script. A JDK 17 or later and the Android SDK (compile SDK 36) are required.

Release signing is optional: place `keystore.properties` at the root (see `dvija/build.gradle.kts`). It is not committed.

## Docs

- `docs/spec/FINAL_DEVELOPER_SPEC.md`: the developer specification (v1.1).
- `docs/spec/STATUS.md`: what is built, what is checked, and what is open.
- `docs/design-system/DESIGN_SYSTEM.md`: tokens, components and screens.
- `docs/data/PANCHANGA_AUDIT_2026_27.md`: how the panchanga data was extracted, decoded and cross-checked.
- `docs/split/brand/`: brand icon source and generator.
