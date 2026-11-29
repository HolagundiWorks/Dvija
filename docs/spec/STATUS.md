# Dwija: status

Source of truth: `FINAL_DEVELOPER_SPEC.md` (v1.1). This file says what is built, what has been checked, and what is open. The history of each change is in git.

## Decisions

| Decision | Choice |
| --- | --- |
| Network | Records stay on the device. The only network use is the calculated panchanga: monthly files for the chosen place, read from the Panchanga API Engine repository on GitHub; no server (owner decisions, 28 Nov 2026). |
| Name | Dwija (formerly Madhva Dvija). Package, application id, database file and backup format tag unchanged, for compatibility. |
| Stack | Jetpack Compose and Material 3 |
| Orientation | Portrait main shell with a bottom navigation bar; landscape only for content readers (`LandscapeReader`) |
| Palette | Earth palette (moss, terracotta, clay, oat; sage, peach, sand in dark mode). Launcher and notification artwork still use the earlier board colours. |
| Modules | `dvija` (app) and `designsystem` (tokens, theme, type, generic components) |
| Dependency injection | Manual `AppContainer` |
| Navigation | Navigation Compose, typed route enum; Settings in the top app bar |
| Repository | github.com/HolagundiWorks/Dvija (formerly MadhvaDvija) |

## Built

- **Onboarding:** seven steps; ashrama required; paddhati NOT_SET by default and skippable; five activities on; Grihastha household observances only for Grihastha, off by default; draft saved after every answer; idempotent Finish.
- **Dashboard:** today's Sandhya periods, streak, Gayatri and Nama Japa cards (daily goal and lifetime milestone), the week as a list, today's items. Refreshes at local midnight.
- **Sandhyavandana streak:** counted over the full history (`SandhyaStreak`, `DashboardLogic.streakFromHistory`). An open today does not break it; an excused day keeps it alive without adding to it.
- **Nityanushthana and Pathana & Japa:** Sandhya periods and activities with mark done and undo; Gayatri and Nama Japa counters (+1, +10, +108) with the daily goal, lifetime count and milestones; Svadhyaya and Stotra duration logs. Every change is an audited session row.
- **Japa presets and milestones:** optional daily presets (10 Dashaka to 1,080 Ten malas) and a custom count in Settings; lifetime milestones from 1,008 to 1,00,00,000 (Koti Japa), counted separately per practice (`JapaTargets`).
- **Progress:** the last 30 days of Sandhyavandana with past-period corrections and excuses (`ProgressRules`).
- **Settings:** ashrama (with confirmation), activities, household observances, japa goals, reminders, theme, backup export and import, about and privacy.
- **Reminders:** WorkManager every 6 hours while on; a notification only while a Sandhya period is current and pending (`ReminderRules`).
- **Backup:** versioned JSON through the system save and open dialogs; import validates format, version, profile and references before replacing records in one transaction.
- **Widgets:** compact (streak) and wide (streak plus today's sessions) home-screen widgets, refreshed after database writes and every 30 minutes.
- **Calculated panchanga (Resources tab, online):** from the Panchanga API Engine's static files in its repository (`data/v1/panchanga/{place}/{yyyy-MM}.json`, fetched a month at a time; Drigganita, Lahiri; 2026 and 2027 published) for the place chosen in Settings (11 cities, default Sringeri; no location permission), shown in Kannada as its own card beside the Sringeri card: paksha, tithi, nakshatra, yoga and karana with end times and ghati, sunrise, sunset, and the API's festival label. The base URL defaults to the repository's raw GitHub address and can be overridden with `panchangaApiBaseUrl` (empty turns it off). Checked on the emulator against a local copy of the files: loading, place change, failure and retry.
- **Panchanga (Resources tab):** the Sri Sringeri Sharada Peetham panchanga for Paraabhava samvatsara (19 Mar 2026 to 7 Apr 2027), shown one day at a time in Kannada: masa, paksha, tithi and nakshatra with end times (ಮರುದಿನ after midnight), yoga, karana, sunrise and sunset, with the source and a review notice. Shown by owner decision; the data is cross-checked but still marked not verified. Details: `docs/data/PANCHANGA_AUDIT_2026_27.md`. The year is loaded from the Panchanga API Engine repository (`data/v1/publications/sringeri_2026_27.json`), so corrections reach the app without a release; the last good download is kept for offline use, and the bundled copy is the fallback (`PanchangaYearSource`).
- **Resources:** ritual references stay empty until a verified source exists.
- **Sandhyavandana guide (Nityanushthana, owner request 29 Nov 2026):** the Krishna Yajurveda (Apastamba) morning sandhyavandanam from "Yajurveda Kaalai Sandhyaavandanam" (2020): 34 steps (Poorvangam 1-10, Uttarangam 11-34), procedures in English as printed, mantras in Kannada script, plus the gotra and pravara table. Tabs for Pratah, Madhyahna and Sayam; midday and evening say "source needed" (owner decision: no mantra text from memory). Gated by paddhati: shown only when Krishna Yajurveda (Apastamba) is chosen in onboarding or in Settings > Ritual paddhati (a change writes a ProfileRevision). Source text and its conversion: `docs/data/SANDHYA_GUIDE_SOURCE.md` and `docs/data/sandhya/build_guide.py`.
- **Rigveda (Ashvalayana, Madhva) trikala guide (owner request 29 Nov 2026):** pratah (31 steps), madhyahnika (21) and sayam (30) from a Kannada booklet supplied as OCR text; all text in Kannada, with viniyoga lines, mantra-and-action lists, and the paksha-wise tarpana. OCR errors corrected and logged; unreadable parts marked […]. A third choice under Ritual paddhati. Checked on the emulator.

## Checks

- **Unit tests:** 72 in `dvija/src/test` (backup codec 3, design tokens 1, activity catalogue 6, colour contrast 2, dashboard logic 12, japa targets 5, onboarding rules 9, panchanga display 3, panchanga year 9, practice rules 5, progress rules 7, reminder rules 3, streak history 7).
- **Instrumented tests:** 7 in `dvija/src/androidTest` (records integrity 4, onboarding draft restore 2, schema baseline 1).
- **Build (28 Nov 2026):** `:dvija:assembleDebug` succeeds and `:dvija:testDebugUnitTest` passes all 72 unit tests (Gradle 8.14.3, JDK 21, Android SDK 36, build tools 35.0.0). The build found two errors in code that had not been compiled before, both fixed: an unescaped apostrophe in a string resource and an unclosed comment in `PanchangaReader`.
- **Instrumented tests (28 Nov 2026):** all 7 pass on an Android 11 (API 30) x86_64 emulator without hardware acceleration (records integrity 4, onboarding draft restore 2, schema baseline 1). They were run with `adb shell am instrument`, because Gradle's `connectedDebugAndroidTest` skipped the slow emulator ("Unknown API Level"). The app launches to the onboarding welcome screen with no crash. Not yet run on a physical device or on Android 13 and later.
- **Kannada panchanga on the emulator (28 Nov 2026):** after onboarding (Brahmachari), the Resources tab shows the card in Kannada; 28, 29 and 30 November match the bundled data (masa, paksha, tithi and nakshatra with end times, yoga, karana, sunrise, sunset), including two tithis and a ಮರುದಿನ (next day) time on 30 November. Fixed during the check: the "Previous day" button label was clipped (now "Previous" and "Next"), and label and value rows are aligned on the text baseline. The dashboard japa card shows "Next: First milestone (1,008)".
- **Device checks done earlier:** onboarding (both ashramas), dashboard, Nityanushthana, Pathana, Progress, Settings, theme switching, reminder timing, backup round trip, airplane mode, font scale 1.3.

## Open

- **Device:** check the widgets and the japa presets on a device, and the Kannada panchanga on a physical device; run the instrumented tests on Android 13 or later.
- **Panchanga API:** the static files (`data/`, from `panchanga publish --start 2026-01 --end 2027-12`) must be committed to the Panchanga API Engine repository's main branch before the default address works; later years need a new publish. The calculations and the festival list (imported from Madhva Nidhi) are not reviewed.
- **Panchanga data:** karana name for 25 Mar 2026; the 7 Apr 2027 row (not in the publisher's digital data); the meaning of `ವಿಷಂ` in the printed rows; 21 rows where the printed clock and sunrise plus ghati differ by more than 3 minutes; redistribution permission from the Peetham before release.
- **Kannada:** the panchanga field labels and two short phrases written for the screen need a native review; app strings in Kannada (`values-kn`) are not started.
- **Sandhyavandana guides:** for Apastamba, a reviewer for the retyped mantras and the Kannada conversion, and midday and evening sources; for the Rigveda guide, a check against the printed booklet (corrections table in `docs/data/SANDHYA_GUIDE_SOURCE.md`) and the booklet's title, editor and publisher; redistribution permission for both before release.
- **Content (owner):** verified paddhati references for other ritual guides; Gayatri target confirmation (presets are optional); a reviewer to confirm the obligation classes of the household observances (placeholders in `HouseholdObservance`).
- **Spec items not built:** profile switching UI (spec 8); text or resource logs for Svadhyaya and Stotra (spec 10); a migration test once a second schema version exists; spoken TalkBack, timezone and device-clock tests.
- **Design:** recolour the launcher and notification artwork to the earth palette, or keep the board colours as the brand mark; decide on the navigation indicator shape.
- **Cold start:** a blank frame for a few seconds on the test phone; not investigated.
