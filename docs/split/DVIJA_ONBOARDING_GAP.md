# Madhva Dvija onboarding: gap analysis against the two specifications

Sources (read from the Downloads folder):
- `Madhva_Dvija_Onboarding_Specification.md` (general onboarding)
- `Madhva_Dvija_Grihastha_Onboarding_Specification.md` (Grihastha profile)

Status: analysis only. No app code changed. The specs ask for a rebuild of the app's foundation, so the decisions in section 3 come first.

## 1. What the specs require

- Kotlin, Jetpack Compose, Material 3, landscape-first, offline-first.
- Seven-step wizard: Welcome, Ashrama, Paddhati, Activities (five, all on), Observances (Grihastha only), Reminders and goals, Review and finish.
- Draft kept in a ViewModel (`SavedStateHandle`); profile written only on Finish.
- Room for logs and sessions; DataStore for the profile and draft; a repository layer; `StateFlow` ViewModels; idempotent finish.
- Defaults: Grihastha (or Brahmachari in the general spec), paddhati NOT_SET, five activities on, reminders off, no japa goal.
- Dashboard after onboarding: three Sandhya states, weekly overview, streak, Japa milestones, quick actions, "Select paddhati" prompt.
- Ritual safety: no procedural steps without a verified paddhati; no inferred eligibility, counts, or timing.
- Tests: unit tests for defaults, toggles, validation, persistence recovery and migrations; Compose UI tests for all seven steps; TalkBack.

## 2. Gap against the current Dvija app

| Requirement | Current Dvija | Gap |
| --- | --- | --- |
| Compose | Views and XML (no Compose in `dvija/build.gradle`) | Full UI rewrite |
| Landscape-first onboarding | Shell is portrait (`screenOrientation="portrait"`); only the reader is `sensorLandscape` | Conflicts with AGENTS.md (portrait shell). Needs a decision. |
| Room | Not a dependency | Add Room and a schema with migrations |
| DataStore | Not a dependency; settings and practice use SharedPreferences (16 files) | Add DataStore, or keep SharedPreferences and say so |
| Wizard with seven steps | First-run routine setup is one screen (ashrama, paddhati, three activities) | Multi-step wizard, welcome, observances, reminders and goals, review |
| Draft with `SavedStateHandle` | Not present | New |
| Five activities, all on | Routine setup: Sandhya always on; Deva Puja, Japa, Svadhyaya, Stotra off by default | Defaults differ. The spec wants all five on by default. |
| Grihastha observances (Naivedya, Vaishvadeva, Brahma Yajna, Pancha Mahayajna) | Not present | New, off by default |
| Sandhya as three independent periods | Three sessions per day already (`practice.sandhya`) | Met |
| Future periods not marked missed | Now true for the weekly grid (today pending, future upcoming) | Met for the grid; not yet tested across midnight |
| Four or five statuses | `DayStatus`: COMPLETE, SKIPPED, PENDING, FUTURE, NOT_APPLICABLE | Map to the spec's statuses. EXCUSED (general spec) is missing. |
| Streak counts only eligible activities; no penalty for disabled categories | Streak counts Sandhya only | Needs a per-activity rule |
| Japa milestones, not a live count on the dashboard | Dashboard shows the live Japa total | Change |
| Gayatri not double-counted under Japa | Sandhya and Japa are separate counters | Needs a rule and a test |
| Settings > Daily Routine | Routine entry is in Settings → Practice | Met, but it is a setup screen, not the full review |
| Paddhati NOT_SET does not block | Setup allows "Not selected yet" | Met |
| Procedural guidance only with verified paddhati | Sandhya and Puja screens show procedures with no paddhati check | Gap. Needs gating and labels. |
| Paddhati ID only when verified; `paddhatiId == null` when NOT_SET | `paddhati` string, no verification | Gap |
| Reminders off until permission and opt-in | Reminders exist (alarms) and are user-added | Mostly met. Default-off must be checked. |
| Idempotent finish | Setup saves a JSON object (`saveRoutine`), repeat-safe | Partly met |
| Offline | Yes | Met |
| Accessibility, TalkBack, 48 dp targets | Partly | Needs an audit |

## 3. Conflicts between the two specs

1. **Default ashrama:** the general spec says BRAHMACHARI; the Grihastha spec says GRIHASTHA. The Grihastha spec is for a Grihastha profile, so each app build needs one default. The Dvija app can't be both.
2. **Paddhati enum:** the general spec uses `VERIFIED_SELECTED`; the Grihastha spec uses `SELECTED`.
3. **Activity list:** the general spec has five; the Grihastha spec adds Naivedya, Vaishvadeva, Brahma Yajna and Pancha Mahayajna.
4. **Status enum:** the general spec has `EXCUSED`; the Grihastha spec does not.
5. **Profile fields:** the general spec has `completed`; the Grihastha spec has `onboardingComplete` and separate `schemaVersion`, `createdAt` and `updatedAt`.

## 4. Conflicts with earlier decisions

- **Landscape:** AGENTS.md freezes the portrait shell. Both specs say landscape-first onboarding.
- **Compose:** the earlier Nityanushthana brief also asked for Compose; AGENTS.md and the current build use Views.
- **Gamification:** the Grihastha spec asks for streaks and weekly overview. Streaks are allowed there as "private consistency indicators", but the earlier brief asked to avoid them. Owner decision.

## 5. Decisions needed before any code

1. Platform: rebuild the onboarding in Compose (landscape, new shell), or keep Views (portrait)?
2. Storage: add Room and DataStore, or keep SharedPreferences with an atomic write?
3. Default ashrama: Brahmachari or Grihastha for Dvija? (The two specs disagree.)
4. Default activities: all five on (both specs), with Grihastha observances off?
5. Paddhati verification: who reviews paddhati content, and where is the reviewed list stored?
6. Streaks: keep as private indicators (Grihastha spec), or remove (earlier brief)?
7. Frozen layouts (Sandhya, Japa, Puja, User): does the onboarding change them?

## 6. Suggested order once decided

1. Decisions in section 5.
2. Models and the draft (`OnboardingDraft`, `PracticeProfile`) with unit tests.
3. Persistence with recovery-safe finish and idempotent upserts; migration test.
4. Wizard screens, then Compose UI tests for the seven steps.
5. Dashboard initialization and the Sandhya status model.
6. Reminders opt-in and permission request.
7. Offline test (airplane mode), TalkBack, font scaling.

## 7. Implemented (decisions applied: Views, portrait, Room and DataStore, ask ashrama, five on, streaks private)

Done and verified (build, 15 unit tests, device run on 720x1560):
- **Dependencies:** Room 2.6.1 (with KSP 2.0.21-1.0.28) and DataStore 1.1.1. Build passes.
- **Models** (`onboarding/OnboardingModels.kt`): ashrama has no default; paddhati NOT_SET; five activities on; four Grihastha observances off; statuses PENDING, COMPLETED, MISSED, NOT_APPLICABLE, EXCUSED; `PracticeProfile` with schema version and timestamps.
- **Validation:** Finish is blocked until an ashrama is chosen; `paddhatiId` must be null while NOT_SET; a verified paddhati needs an id; Japa goal, when set, is at least 1.
- **Streak policy** (private indicator): only tracked activities count; disabled categories never penalize; EXCUSED keeps the streak alive; today is not missed while open; NOT_APPLICABLE is skipped.
- **Draft:** kept in `SavedStateHandle` through back navigation and process death (`OnboardingViewModel`, `DraftCodec`).
- **Storage:** DataStore holds the profile, written only by Finish, and is idempotent (the completion flag is checked inside the same edit). Room (`daily_logs`, key: date, activity, session) holds daily records, with upsert for retroactive correction.
- **Wizard** (`OnboardingFragment`, Views, portrait): seven steps, Back, Skip where allowed, Continue with validation, Finish with a double-tap guard. Opened on first run and from Settings → Practice → Daily routine. Dock is hidden during onboarding.
- **Device check:** ashrama is not preselected; Continue is blocked until one is chosen; paddhati defaults to "Not selected yet" and the verified options are disabled; the review shows the defaults; Finish opens the dashboard; relaunch opens the dashboard; the DataStore file holds GRIHASTHA, NOT_SET and the tracked activities.

Not done yet (honest status):
- **Room is not wired to the dashboard.** The dashboard still reads the SharedPreferences practice store. Existing practice data has no migration into Room yet.
- **Paddhati content.** No blog-sourced procedures were added. The brief forbids unverified procedure, so paddhati stays NOT_SET and the two paddhati options are disabled until a reviewed source exists. Reader gating (labelling unverified steps) is not done.
- **Frozen layouts (Sandhya, Japa, Puja, User).** Approved to change for onboarding, but no layout change is made yet beyond the dock hide. Proposed: Puja shows "not tracked" when disabled; User shows ashrama; Japa shows milestones and separates Gayatri from Nama Japa.
- **Reminders permission** is not requested. The switch stores the choice only; scheduling still uses the existing alarm screen.
- **Dashboard "Select paddhati" prompt, and the Japa milestone display**, are not added.
- **Tests:** unit tests cover the logic. Room and DataStore instrumented tests, and the process-death and migration tests, are not written yet.
- **Accessibility:** TalkBack and font-scale checks are not done.
