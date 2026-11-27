# Gap audit: spec, code and acceptance tests

Date: 21 Nov 2026. Scope: `FINAL_DEVELOPER_SPEC.md` v1.0 against the snapshot taken on branch `claude/lucid-allen-8wj1cz` (called `fresh-spec` at the time). Status key:
**Done** = built and verified (device or automated test). **Partial** = built, not fully verified. **Open** = not built.
**Owner** = needs a source or decision from the owner before it can be built correctly.

No ritual procedure, mantra or prescription is added by this audit. Those need reviewed references (spec sections 6, 10, 16).

## 1. Sections

| Spec | Status | Evidence | Next step |
| --- | --- | --- | --- |
| 4 Information architecture | Partial | Dashboard, Nityanushthana, Pathana & Japa, Progress, Settings built. Resources shows the empty state. | Resources content: **Owner** (verified references). |
| 5 Onboarding (common) | Done | Seven steps; device check of both paths. | Draft restore after process death is not automated (acceptance 3). |
| 6 Brahmachari | Done | Device: onboarding, dashboard, relaunch. | None. |
| 7 Grihastha | Done | Device: household switch appears in Nityanushthana (Naivedya) and reverts. | Dashboard with household on is not checked on device. |
| 8 Profile switching and revisions | Partial | Ashrama change writes a revision and keeps logs (instrumented test). | Paddhati change does not write a revision; no profile switch UI. |
| 9 Dashboard | Done | Device: week, periods, today list, streak. | Midnight change not checked on device (code path tested by reading only). |
| 10 Ritual and practice | Partial | Japa counters separate (instrumented). Svadhyaya and Stotra duration logs added (instrumented + device). Completion toggles. Progress corrections. | Ritual guides (detail, steps, sources, reviewer): **Owner**. Text or resource logs for Svadhyaya and Stotra: Open. |
| 11 Data model (Room) | Done | Version 1; `ContentReference` and `ReminderEntity` tables exist. | `ContentReference` has no content (see Owner). `ReminderEntity` is not written by the reminder setting, which uses the profile's Sandhya config. |
| 12 Domain types | Done | Model.kt, rules and tests. | None. |
| 13 Module structure | Open | App module `dvija`, plus `designsystem` (Compose tokens and components, created 21 Nov) and `shared/core`. The spec lists `core/` and `feature/` modules. | Decision recorded: keep the single module until M7; confirm with the owner before any split. |
| 14 Material 3 inventory | Partial | Compose M3 components used; item actions use icon buttons. | Full inventory not reviewed. |
| 15 Asset usage | Partial | Baloo 2, Noto Sans Kannada and Devanagari, Material Symbols bundled. | OFL text for Noto Sans not bundled. |
| 16 Accessibility, privacy, localisation | Partial | Icon buttons have content descriptions; no internet permission; backup is user-initiated. | TalkBack not tested; font scaling not tested; Kannada strings missing; DST and device-clock changes not tested. |
| 17 Acceptance tests | Partial | See section 2 below. | See section 2. |
| 18 Milestones M1 to M7 | Partial | M1 to M4 built; M5 partial; M6 blocked on Owner; M7 partial. | See section 3. |

## 2. Acceptance tests (section 17)

| # | Test | Status | How it is covered |
| --- | --- | --- | --- |
| 1 | Brahmachari onboarding to dashboard | Done | Device check (earlier session). |
| 2 | Grihastha onboarding with household rites | Done | Device check (Ekadashi on at finish). |
| 3 | Back and process death restore the onboarding draft | Partial | `OnboardingDraftRestoreTest` (instrumented): draft survives reopening the store, and clear returns the defaults. Same process only; a real process kill is not tested. |
| 4 | Repeated Finish: one profile, no duplicate rows | Done | `RecordsIntegrityTest.repeatedFinish_...` on device. |
| 5 | Ashrama change keeps logs, revises future tasks | Done | `RecordsIntegrityTest.ashramaChange_...` on device; device settings check pending. |
| 6 | NOT_SET paddhati never shows unverified steps | Done by design | No procedure screen exists; Resources is empty. |
| 7 | Three Sandhya sessions separate; no future missed | Done | Unit tests (`DashboardLogicTest`) and device check. |
| 8 | Gayatri and Nama Japa do not double count | Done | `RecordsIntegrityTest.gayatriAndNamaJapa_...` on device. |
| 9 | Light, dark, system; font scale; Kannada; TalkBack; compact landscape | Partial | Light and dark checked on device. Font scale 1.3: onboarding ashrama step reads without clipping; paddhati step scrolls. Icon-button labels present in the accessibility tree. Dashboard at 1.3 fits (week grid and streak readable; lower rows scroll). Spoken TalkBack and Kannada not checked. |
| 10 | Works with airplane mode | Done | Device: airplane mode on; dashboard and Progress load with data; airplane mode restored. |
| 11 | 8 dp shapes; circular primitives stay circular | Partial | 8 dp shapes in the theme; circular checks not done. |
| 12 | Migrations, timezone change, notifications denied, restarts | Partial | Schema v1 is exported to `dvija/schemas`; `SchemaBaselineTest` validates the current entities against it (passes on device). No second version yet, so no migration test. Timezone change and notification-denied path are not device-tested. |

## 3. Milestones (section 18)

- **M1 Foundation:** done, including the `designsystem` module (created 21 Nov; see `DESIGN_SYSTEM.md`).
- **M2 Onboarding:** done; draft restore not verified (acceptance 3).
- **M3 Dashboard:** done; midnight change not verified on device.
- **M4 Practice:** Japa, Svadhyaya and Stotra logs done (duration added); text logs and ritual detail open.
- **M5 Grihastha extras:** household switches done; paddhati revision and profile switching open.
- **M6 Content:** blocked on **Owner**. No verified references have been supplied.
- **M7 Quality:** instrumented tests for records added; migrations, font scale, TalkBack, Kannada, DST and airplane-mode tests open.

## 4. Content that needs the owner (not implemented, on purpose)

1. **Verified paddhati references** for ritual steps (spec 6, 10, 16). Each needs a source citation, reviewer and version. Without them, no step-by-step procedure is shown.
2. **Gayatri target** confirmation (spec: configure). Gayatri currently has no target.
3. **Kannada review:** `values-kn` is not created. Any Kannada text needs a native reviewer before release.
4. **Resources list:** entries need verified sources (ContentReference). The screen stays empty until then.
5. **Fonts:** the OFL text for Noto Sans Kannada and Devanagari, and the earlier font choices noted in STATUS.md.

## 5. Recommended next steps (no owner input needed)

1. Process-death test for the draft (acceptance 3). A same-process restore test exists (`OnboardingDraftRestoreTest`).
2. Migration test scaffold for the next schema version (acceptance 12).
3. TalkBack labels check and font-scale check on the device (acceptance 9).
4. Airplane-mode run of the core flows (acceptance 10).
5. Done: the module decision is recorded in STATUS.md ("Single module").
