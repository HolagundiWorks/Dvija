# Madhva Dvija: fresh start status (branch fresh-spec)

Source of truth: `FINAL_DEVELOPER_SPEC.md` (v1.0). Decisions from the owner, 2026-11-20:

| Decision | Choice |
| --- | --- |
| Stack | Jetpack Compose and Material 3 (the spec's requirement; Views dropped) |
| Orientation | Landscape-first (`sensorLandscape` in the manifest) |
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
- **Not yet:** ritual detail with guides and verified references (M6); past-day corrections (only today is editable); Gayatri target and progress display; Svadhyaya and Stotra text or duration logs.

## Not done

- **M4 Practice:** the core is built (see above). Ritual detail and text or duration logs remain.
- **M5 Grihastha extras:** profile switching with revisions, history preserved.
- **M6 Content:** reviewed references only (`ContentReference`). No procedure is shown anywhere yet. The Views-era bundled texts were removed on purpose.
- **M7 Quality:** accessibility and TalkBack checks, font-scale tests (1.3), Kannada strings (`values-kn`), migrations tests, notifications with WorkManager, timezone handling.
- **Grihastha path** not yet walked on the device (the Brahmachari path is verified).
- **Dashboard within a Grihastha profile** not yet checked on the device.
- **Settings screen** is a placeholder.
- **Repository idempotency** is covered by design, not by an instrumented test yet.

## Open decisions and notes

- `designsystem/` (shared module) still contains Views-era styles. The spec says to share a design-system module. It is included in the build but unused by the app. Decide whether to update it to Compose or remove it.
- `shared/core` (codec and catalogue models) is kept for the encrypted export in M7. Its Views-era classes need review.
- AGENTS.md (MadhvaNidhi) still sets the old accent and portrait rule. This branch follows the spec and the owner's decisions above; AGENTS.md needs updating when the owner confirms.
- Household observance classes in `HouseholdObservance` are placeholders until a reviewer confirms them.
- The spec's `householdActivities: Set<String>` is modelled as `Set<HouseholdObservance>` (type-safe; same meaning).
