# Madhva Dvija: fresh start status (branch claude/lucid-allen-8wj1cz)

Source of truth: `FINAL_DEVELOPER_SPEC.md` (v1.0). Decisions from the owner, 2026-11-20:

| Decision | Choice |
| --- | --- |
| Stack | Jetpack Compose and Material 3 (the spec's requirement; Views dropped) |
| Orientation | Portrait main shell; landscape only for content readers (owner decision, 21 Nov 2026). Supersedes the 20 Nov landscape-first choice. Spec section 2 still says landscape-first: update it when confirmed. |
| Palette | Brand board: Burnt Orange #8C2F06 (light primary), Amber #F59E0B (dark primary), Ivory #FFF8E8, Ink #211713 |
| Repo | Fresh start in MadhvaDvija; MadhvaNidhi/dvija untouched |
| Existing practice data | Dropped on the test phone (no migration) |
| Dependency injection | Manual `AppContainer` (no Hilt yet) |
| Navigation | Navigation Compose with typed route enum; Settings in the top app bar |

## Done (verified)

- **Removal (commit 83e6c9b):** all Views code, layouts, bundled texts and Views-only resources. Revertible.
- **Foundation:** Compose theme with the full colour role set for both themes (`Color.kt`), spec type scale on Baloo 2 (`Type.kt`), 8 dp shapes (`Theme.kt`), script-aware text (`DvijaText`, Noto Sans Kannada and Devanagari bundled as resources).
- **Navigation:** landscape `NavigationRail` with five destinations; Settings in the top bar (`AppRoot.kt`).
- **Data:** Room schema from spec section 11 (version 1); DataStore onboarding draft; repository with one transactional Finish. Finish is idempotent (completion time checked first; unique daily keys; `INSERT IGNORE`).
- **Onboarding (M2):** the seven steps in Compose; ashrama required; paddhati NOT_SET by default and skippable; five activities on; Grihastha household observances only for Grihastha, off by default; reminders off; draft saved after every answer.
- **Device check:** Brahmachari path finished in landscape; dashboard shell shown; relaunch opens the dashboard; database holds 1 profile, 1 revision, 6 activity settings, and 8 daily rows (Sandhya 3 periods + 5 activities).
- **Unit tests:** 17 pass (onboarding rules, activity catalogue, WCAG AA contrast in both themes).

## Dashboard (M3, built and checked on device)

- Five-column landscape grid per spec section 9: header (date, ashrama, current period), Sandhya week across four columns with a streak column, Gayatri and Nama Japa cards plus today's list across three, and five shortcuts.
- Data: `DashboardViewModel` on Room. Opening the dashboard refreshes today's rows (idempotent) and closes past days.
- Day boundary: a PENDING row whose local day has ended becomes MISSED. Today is never missed while open. Future days are NOT_DUE. Days before the routine start are NOT_APPLICABLE.
- Streak: consecutive days with all three Sandhya periods completed. Today does not break it while open. Not a ranking.
- Current period: by the device clock (Pratah 04-11, Madhyahna 12-15, Sayam 16-20, Ratri otherwise). Labelled as approximate; no ritual times are claimed.
- Checked: unit tests (27 pass, including 10 dashboard rules); device: week, periods, today list and shortcuts render; lower rows scroll.
- Not yet: Gayatri and Nama progress (no session logging until M4; cards show "No target set yet"); EXCUSED state; the streak's exception policy; a live refresh at midnight (refresh runs when the dashboard opens).

## Milestone M4 practice (built and checked on device)

- **Grihastha path (checked):** finished with Ekadashi on. The profile is GRIHASTHA, one household observance is enabled, and there are 9 daily rows. The household observances start off.
- **Nityanushthana:** Sandhya Pratah, Madhyahna and Sayam, each with Mark done and Undo; Deva Puja; enabled household observances. No ritual steps are shown.
- **Pathana & Japa:** Gayatri and Nama Japa as separate counters, with +1, +10 and +108 and Mark complete; Svadhyaya and Stotra as completion toggles.
- **Audit:** every toggle and count is a PracticeSession row (a correction is a negative count). The day's state changes in the same transaction.
- **Goal:** a personal Nama Japa goal completes the row when reached. Gayatri has no goal until its target is confirmed (spec: configure).
- **Checked:** unit tests (30 pass, including 3 practice rules). Device: Pratah marked done (persisted, dashboard updated, next item moved); Gayatri +108 shows 108; database holds the sessions.
- **Not yet:** ritual detail with guides and verified references (M6); past-day corrections (Progress screen only; see below); Gayatri target and progress display; Svadhyaya and Stotra text or duration logs.

## Settings, reminders and fixes batch (built; partly checked on device)

- **Settings screen:** ashrama (with a confirmation dialog), the five activity switches, household switches (Grihastha only), Gayatri and Nama Japa goal fields, a reminders switch (asks for notification permission on Android 13+ only when turned on), theme (System, Light, Dark), and about and privacy text. Content is shown only after the profile is loaded, so a default state cannot be saved by mistake.
- **Theme:** `MainActivity` reads the stored theme, so Light, Dark and System take effect.
- **Reminders:** `ReminderScheduler` (6-hour `PeriodicWorkRequest`) and `ReminderWorker` (notifies when Sandhya sessions are still open today). Not yet checked on the device.
- **EXCUSED:** `PracticeRepository.setExcused` writes a session; the streak treats it as neutral. The EXCUSED state label is shown. It is set from the Progress screen (Excuse, Remove excuse).
- **Fixes:** the Grihastha profile's Settings showed "Not selected" for a moment at cold start (fixed by holding the content until loaded). The `EXCUSED` state is handled in both `when` expressions.
- **Removed:** the Views-era styles in the old `designsystem/` module. A Compose `designsystem` module was created on 21 Nov (see `DESIGN_SYSTEM.md`).
- **Checked:** `:dvija:assembleDebug` passes; `:dvija:testDebugUnitTest` passes (32 tests: onboarding rules 9, activity catalogue 6, colour contrast 2, dashboard logic 12, practice rules 3). Device (landscape, Samsung, serial R9ZN608PGKD): dashboard and Settings load with the saved Grihastha profile and its switches.
- **Not checked on the device:** the ashrama change dialog and its effect on today's rows; toggle writes; reminders; theme switching; the goal fields.

## Progress and Resources (built; checked on device)

- **Progress:** the last 30 days of Sandhyavandana, newest first, with the day's state and each period's state. Each past period can be marked done or undone, or excused. Excusing a completed period is refused, so an excuse never overwrites a record. Future days and days before the routine cannot be changed (`ProgressRules`).
- **Corrections keep the record:** every change is an audited session row (`PracticeRepository`). Undoing a past completed period or removing an excuse returns it to MISSED, not PENDING, because a past day cannot still be pending (`PracticeRules.reopened`). This was a bug found on the device and fixed in this batch.
- **Resources:** the empty state only. No reference is listed until its source is verified (spec section 6). The placeholder screen and its string were removed.
- **Checked:** unit tests (40 pass at that point: catalogue 6, colour 2, dashboard 12, onboarding 9, practice 4, progress 7). Device: Progress lists 30 days; Excuse then Remove excuse on a past period writes and reverts; a past pending period shows MISSED after reopening Progress; Resources shows the empty state.
- **Not checked:** the 30-day list on a longer history (only a few days have rows); Progress with Sandhya switched off (message shown, not tapped); the layout at phone-portrait width (the app is landscape-first).

## Midnight refresh and backup (built; checked on device, except midnight)

- **Midnight refresh:** `DateKeys.minuteTicks()` emits the time every minute. The dashboard, Progress and Nityanushthana/Pathana screens map it to the local day (and, on the dashboard, the period) and re-query only when one changes. Opening a new day refreshes its rows and closes past pending periods.
- **Not checked:** the midnight change itself. It needs the device clock moved past midnight, which was not done. The code path is the same one used on open.
- **Backup format:** `BackupCodec` writes versioned JSON (format `madhva-dvija-backup`, version 1) with the profile, revisions, profile activities, daily rows and practice sessions. Activity definitions are seeded by the app, so they are not in the file. Reminder rows are not in the file either; reminders are restored from the profile's Sandhya setting.
- **Export and import:** through the system save and open dialogs (no file sharing or FileProvider). Import shows a confirmation, then replaces this profile's records in one transaction. The file is checked first: format, version, profile id, and that every reference points at a row in the file. A failed check changes nothing.
- **Checked:** unit tests (43 pass: the new codec tests cover a full round trip with nulls, a wrong format and a wrong version). Device: export saved `madhva-dvija-backup.json` with 1 revision, 16 profile activities, 18 daily rows and 4 sessions; after marking today's Sandhya Pratah done, import restored the file and today's Pratah returned to Pending.
- **Not checked:** importing a file for another profile or a damaged file on the device (covered by the code checks, not by a run); the 8-second cold start.

## Device checks of settings, and reminder timing (checked on device, with limits)

- **Theme:** Dark applies (amber accent, dark surfaces) and "Follow device" restores the light theme. Checked.
- **Activity switch:** Naivedya (household) turned on; it appeared in today's Nityanushthana list. Turned off again. Checked.
- **Reminders:** the switch turns the periodic work on and shows the notification channel `sandhya_reminders`. A reminder was posted at 08:26 with the earlier wording ("3 Sandhya session(s) are still open today.").
- **Reminder timing (changed):** the worker now posts only while a Sandhya period is current by the device clock and still pending, and it names that period (`ReminderRules`, 3 unit tests). The earlier version posted at any hour, including night. On the device (08:36, Pratah pending), turning the switch off and on posted "Pratah Sandhyavandana is still open today. Record it when you can." The switch was left on, as it is now. The night case (no reminder) is covered by the unit tests only: the device clock was not moved.
- **Android 12 (API 31) on the test phone:** the app asks for notification permission only on Android 13 and later, so no prompt is expected here. Not checked on Android 13+.
- **Test-phone state:** reminders are on, as the test left them. They were off before the run.
- **Ashrama dialog:** not yet checked on the device.

## Repository audit (removals and rebuild)

- **Removed:** `NOTICE.txt` from the old MadhvaNidhi app (it held a personal contact number and described content this app does not bundle), `haridasa-wikisource.txt`, `OFL-NotoSerif.txt`, `material-icons.txt`, `material-symbols-icons.txt`, the unused `NotoSerif-Regular.ttf`, and eight unused drawables (`ic_check`, `ic_chevron_right`, `ic_evening`, `ic_morning`, `ic_nav_puja`, `ic_noon`, `ic_today`, `ic_user`).
- **Rewritten:** `dvija/src/main/assets/licenses/NOTICE.txt` now covers only the bundled fonts and icons. `README.md` describes the current app.
- **Kept:** `shared/core` (not used by app code; kept for the planned M7 export; its ProGuard keep rule stays with it), `baloo2-OFL.txt`, `material-symbols-license.txt`.
- **Open:** the OFL text for Noto Sans Kannada and Devanagari is not bundled yet. Decide whether `shared/core` stays until M7.
- **Checked:** `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` pass (46 tests). Device: dashboard renders with Baloo 2 and the icons after the removals; no crash in logcat.

## Icon buttons on item actions (checked on device)

- **Changed:** per-item actions on Nityanushthana, Pathana & Japa and Progress are icon buttons with 48 dp targets and a content description for screen readers: Mark done (check), Undo (undo), Excuse (event busy), Remove excuse (undo), count +1, +10, +108 (add, with the amount shown beneath), Mark complete (check).
- **Icons:** Material Symbols Outlined, converted to vector drawables (`ic_check`, `ic_undo`, `ic_event_busy`, `ic_add`, `ic_done_all`, `ic_exposure_plus_1`). `ic_done_all` and `ic_exposure_plus_1` are not used yet.
- **Left as text:** screen-level buttons (Continue, Back, Finish, Export backup, Import backup, Replace, Cancel), because they are not per-item.
- **Checked:** `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` pass (46 tests). Device: all three screens show the icon buttons; Progress spacing fixed.
- **Not checked:** tapping each icon on the device (the click handlers are unchanged); the TalkBack reading of the icons.

## Gap audit, duration logs, instrumented tests

- **Gap audit:** `docs/spec/GAP_AUDIT.md` lists each spec section and acceptance test with its status, and what needs the owner.
- **Duration logs (spec 10):** Svadhyaya and Stotra have +5, +10 and +15 minute icon buttons and a "Logged today" total. A duration never marks the row done. `PracticeRules.isValidDuration` (1 to 600 minutes) and `PracticeRepository.logDuration`.
- **Instrumented tests:** `dvija/src/androidTest/.../RecordsIntegrityTest.kt` (in-memory Room): repeated Finish (acceptance 4), ashrama change keeps logs (5), Gayatri and Nama separate (8), duration log. All four pass on the device.
- **Checked:** `:dvija:assembleDebug`, `:dvija:testDebugUnitTest` (47 pass), `:dvija:connectedDebugAndroidTest` (4 pass). Device: Stotra +5 min updated the total to 5 min; state stayed Pending.
- **Test-phone data:** the instrumented run uninstalls the app, which cleared the test phone's practice data. The phone was onboarded again (Brahmachari).
- **Not done:** draft restore test (acceptance 3); migration test; TalkBack and font-scale checks; airplane-mode run; Kannada strings; ritual guides (owner).

## Next checks from the gap audit

- **Draft restore (acceptance 3):** `OnboardingDraftRestoreTest` passes on the device (draft survives reopening the store). This is the same process; a real process kill is still untested.
- **Airplane mode (acceptance 10):** dashboard and Progress load with data while airplane mode is on. Airplane mode is turned off again.
- **Font scale 1.3 (acceptance 9):** onboarding ashrama step reads without clipping; the paddhati step scrolls. The dashboard at 1.3 is not checked.
- **Accessibility labels:** icon buttons have content descriptions (Mark done, Undo, Add 1, Add 10, Add 108, Add minutes). Spoken TalkBack is not tested.
- **Single module:** kept until M7 (decision recorded; the owner should confirm).
- **Checks:** `connectedDebugAndroidTest` passes 6 tests. The connected run uninstalls the app, so it was reinstalled for the device checks.
- **Not done:** migration test (no second schema version yet); Kannada strings; ritual guides and Resources content (owner).

## Schema baseline and font scale (checked)

- **Schema:** Room exports version 1 to `dvija/schemas` (`exportSchema = true`, `room.schemaLocation` set). `SchemaBaselineTest` validates the current entities against the exported v1 schema. It fails if an entity changes without a version bump. Passes on the device.
- **Font scale 1.3:** dashboard fits (week grid and streak readable); onboarding ashrama step reads without clipping; paddhati step scrolls.
- **Checks:** `:dvija:testDebugUnitTest` 47 pass; `:dvija:connectedDebugAndroidTest` 7 pass.
- **Not done:** a migration test needs a second schema version; Kannada strings; spoken TalkBack; timezone and device-clock tests; ritual guides and Resources content (owner).

## Portrait shell (owner decision, 21 Nov 2026)

- **Main shell:** portrait (`android:screenOrientation="portrait"`), with a bottom `NavigationBar` (Dashboard, Nitya, Japa, Progress, Resources). Settings stays in the top bar. The navigation rail is removed.
- **Dashboard:** stacked: today's Sandhya periods; streak, Gayatri and Nama Japa side by side; the week as a list; today's items; shortcuts in pairs.
- **Progress:** each day is a card, with its three Sandhya periods below the date.
- **Readers:** `LandscapeReader` (`ui/components/ReaderOrientation.kt`) allows landscape only while a reader screen is open, then returns to portrait. No reader screen exists yet; stotra, mantra and ritual text readers wait for verified content (owner).
- **Checked:** `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` (47 pass). Device (portrait): onboarding ashrama step, dashboard, lower dashboard and Progress render; bottom bar labels read whole (short labels "Nitya" and "Japa").
- **Not checked:** Nityanushthana, Pathana, Settings and onboarding paddhati and review steps in portrait; the reader orientation switch (no reader exists yet).

## Pictograms and visual polish (21 Nov 2026, owner request)

- **Pictograms:** Material Symbols Outlined (Apache 2.0), converted to vector drawables. Section titles use `SectionTitle` (`designsystem/.../Pictogram.kt`): Sandhya (wb_twilight), Deva Puja (temple_hindu), Gayatri (self_improvement), Nama Japa (spa), Svadhyaya (menu_book), Stotra (music_note), household (home), streak (local_fire_department), Settings sections.
- **Dashboard:** card titles carry pictograms; the Nama Japa card uses the short title "Nama Japa" so it does not break mid-word.
- **Onboarding:** ashrama cards carry a person (Brahmachari) or home (Grihastha) pictogram. Compiled; not checked on the device (needs a data reset).
- **Progress:** the "Days complete" summary has a calendar pictogram.
- **Not yet:** state chips have no pictograms; no colour and spacing design pass yet.
- **Checked:** `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` (47 pass). Device (portrait): dashboard top and middle, Settings top render with the pictograms; no clipped labels (Nama Japa fixed).

## Earth palette (owner request, 21 Nov 2026)

- **Change:** the app UI moved from the board palette (burnt orange and ivory, decided 20 Nov) to an earth palette: light uses moss and sage, terracotta, clay, oat cream and espresso; dark uses espresso, sage, peach and sand. Roles are set in `ui/theme/Color.kt`.
- **Contrast:** `ColorContractTest` (WCAG AA for the text pairs) passes in both themes.
- **Not changed:** the launcher and notification artwork (`ic_brand_foreground`, `tokens_colors.xml`) still use the board colours. Decide whether to recolour the launcher icon to match.
- **Checked:** `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` (47 pass). Device: dashboard renders in light and dark mode with the new palette.

## Size and corner standard (owner request, 21 Nov 2026)

- **Scale** (`designsystem/.../Tokens.kt`): icons beside text 20 dp; icons in buttons, bars and item actions 24 dp; touch target 48 dp; corner 8 dp.
- **Corners 8 dp:** text buttons (Button, OutlinedButton, TextButton), item icon buttons, cards, dashboard chips, text fields and dialogs. The theme shapes are 8 dp.
- **Removed icons:** the dashboard current-period icon, the Progress days-complete icon, and the Resources empty-state icon.
- **Left as the Material defaults:** the top bar settings button and the bottom bar indicator (Material 3 fixes their shapes), switches and radio buttons (circular by design), and the onboarding progress bar.
- **Checked:** `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` (48 pass, see DESIGN_SYSTEM.md section 8). Device: dashboard and Settings show 8 dp corners on buttons and fields.
- **Not checked:** the item icon buttons' new 24 dp icon on the device; the dialogs' corners.

## Not done

- **M4 Practice:** the core is built (see above). Ritual detail and text logs remain.
- **M5 Grihastha extras:** profile switching with revisions, history preserved.
- **M6 Content:** reviewed references only (`ContentReference`). No procedure is shown anywhere yet. The Views-era bundled texts were removed on purpose.
- **M7 Quality:** accessibility and TalkBack checks, font-scale tests (1.3), Kannada strings (`values-kn`, awaiting native review), migration tests, timezone handling, a check of the midnight change on the device.
- **Cold start** shows a blank ivory frame for a few seconds on the test phone before the dashboard appears. Not yet investigated.
- **Repository idempotency** is covered by the instrumented test `RecordsIntegrityTest.repeatedFinish_...` (see above).

## Open decisions and notes

- `designsystem/` is the Compose design-system module, created 21 Nov (see `DESIGN_SYSTEM.md`). The Views-era styles were removed.
- `shared/core` (codec and catalogue models) is kept for the encrypted export in M7. Its Views-era classes need review.
- AGENTS.md (MadhvaNidhi) still sets the old accent and portrait rule. This branch follows the spec and the owner's decisions above; AGENTS.md needs updating when the owner confirms.
- Household observance classes in `HouseholdObservance` are placeholders until a reviewer confirms them.
- The spec's `householdActivities: Set<String>` is modelled as `Set<HouseholdObservance>` (type-safe; same meaning).

## Sandhyavandana streak: full history and home-screen widgets

- **Streak fix:** the dashboard counted the streak only over the 7 days on screen, so it could never exceed 7. It now counts over all stored Sandhya rows (`data/SandhyaStreak.kt`, `DashboardLogic.streakFromHistory`, capped at 3650 days). The rule itself is unchanged: an open today does not break it, an excused day keeps it alive without adding to it, and a missed day or a day before the routine ends it.
- **Widgets:** two home-screen widgets, `SandhyaStreakCompactWidget` (the streak number) and `SandhyaStreakWideWidget` (the number plus today's three Sandhya sessions). Both use `StreakSnapshotLoader`, the same data as the dashboard. Tapping either opens the app. Code is in `dvija/src/main/java/.../widget/`, layouts in `res/layout/widget_streak_*.xml`.
- **Refresh:** a Room invalidation observer in `DvijaApp` refreshes the widgets after any write to the profile, activity, daily or session tables. `updatePeriodMillis` is 30 minutes, which covers the day change when the app is not used. The refresh calls `refreshDay`, as opening the app does, so a past PENDING row cannot be shown.
- **Checked here:** the streak logic compiles and runs on the JVM with the bundled Kotlin compiler. `StreakHistoryTest` (7 tests) and `DashboardLogicTest` (12) pass. `NoRawValuesTest` passes with the new widget files. The XML is well-formed, and every widget ID, dimension, colour and string the code uses is defined.
- **Not checked:** no Android SDK is installed in this environment, so the app, the widget Kotlin and the instrumented tests have not been compiled or run. Not checked on a device: the widgets' appearance, the refresh after a write, the day change, and the dark theme.

## Sringeri Sharada Peetham panchanga 2026-27 (imported as a draft, not shown)

- **Source:** `sringeri_panchanga_2026_27.json` supplied by the owner. Publisher Sringeri Sharada Peetham; samvatsara Paraabhava; method Surya Siddhanta; 385 days, 19 Mar 2026 to 7 Apr 2027.
- **Status in the file:** `draft_extraction_requires_review`. Every row has `review_required: true`. Yoga and karana are provisional (numbers only, no names).
- **Bundled:** `dvija/src/main/assets/panchanga/sringeri_panchanga_2026_27.json`. Only the structured fields are kept. The garbled legacy Kannada text and clock strings were dropped; `source_page` is kept for tracing back to the printed page.
- **Known gaps (kept as nulls, not filled):** 3 days without a tithi, 1 day without yoga, 6 days without karana, 4 nakshatra entries without a name.
- **Code:** `domain/Panchanga.kt` (types and `PanchangaRules.problems`: consecutive dates, weekday against the calendar, ghati and vighati ranges), `data/PanchangaReader.kt` (JSON via `org.json`), `PanchangaYearTest`.
- **Shared list:** `PanchangaTraditions` has a Sringeri entry (`sringeri_sharada`). Its Kannada name and the publisher URL are not in the source; the URL is empty until confirmed.
- **Shown in the app (owner decision):** the Resources tab shows one day at a time (previous, today, next): masa and paksha, tithi and nakshatra with end times ("next day" after midnight), yoga, karana, sunrise and sunset, with the source and a review notice. The year is still marked as not verified.
- **Checked:** the data's dates, weekdays and ranges pass the rules in Python. `PanchangaRules` and `PanchangaTraditionsTest` pass when compiled with the bundled Kotlin compiler (3 and 2 tests). `PanchangaYearTest` needs `org.json` and the Android build, so it has not been run.

## Japa presets and milestones (owner list)

- **Daily presets (optional):** 10 Dashaka, 28 Traditional Gayatri count, 32 Alternative traditional count, 54 Half mala, 108 One mala (Ashtottara Shata), 216, 324, 540 (two, three and five malas), 1,008 Sahasra Ashtaka, 1,080 Ten malas, and a custom count as prescribed by one's Guru. In Settings, each of Gayatri and Nama Japa has a chip row; tapping a chip sets the daily goal, tapping it again clears it. No goal is set by default (spec section 10).
- **Lifetime milestones:** 1,008; 10,000 Dasha Sahasra; 25,000 Quarter lakh; 50,000 Half lakh; 1,00,000 Laksha; 2,00,000 Dvi Laksha; 5,00,000 Pancha Laksha; 10,00,000 Dasha Laksha; 24,00,000 Purashcharana count; 1,00,00,000 Koti Japa. The dashboard Gayatri and Nama cards show the daily goal, the last milestone reached and the next one with a progress bar. Totals are separate per practice; corrections (negative entries) count. The running count stays on the Japa screen (spec section 9).
- **Code:** `domain/JapaTargets.kt` (presets, milestones, progress, Indian digit grouping), `ui/components/JapaLabels.kt`, `PracticeSessionDao.observeLifetimeCount`, Settings `GoalField`, Dashboard `JapaCard`.
- **Checked here:** `JapaTargetsTest` (5 tests) passes with the bundled Kotlin compiler; `NoRawValuesTest` passes; every new string resource exists.
- **Not checked:** the Android build and the screens on a device (no Android SDK here).
- **Japa screen (added):** each japa card also shows the lifetime count, the last milestone reached and the next one with a progress bar (shared `JapaMilestoneProgress`, also used on the dashboard). The daily goal shows its preset name. Fixed: the Japa screen read only the Nama goal, once per day; it now observes both goals live.
- **Panchanga in Kannada:** the Resources panchanga card shows Kannada names in the publisher's spelling (from its digital panchanga: ತಿಥಿ, ನಕ್ಷತ್ರ, ಯೋಗ, ಕರಣ, ಮಾಸ and ಪಕ್ಷ names), the title and samvatsara from the printed cover, Kannada field labels, and the date with Kannada weekday and month names. Times follow the book: name, ghati (ಘಳಿಗೆ), then the clock time, marked ಮರುದಿನ after midnight. The buttons and review notice stay in the app's English. The Kannada labels written for the screen need a native review.
