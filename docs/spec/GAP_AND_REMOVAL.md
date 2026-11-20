# Madhva Dvija: gap against the Final Developer Specification, and removal list

Status: proposal. Nothing is deleted yet. Approve the decisions in section 1 first, because they decide what is removed and what is rebuilt.

Spec: `docs/spec/FINAL_DEVELOPER_SPEC.md` (Version 1.0).

## 1. Conflicts that need your decision

The spec conflicts with decisions you made earlier in this project.

| # | Spec says | Earlier decision (this project) | Question |
| --- | --- | --- | --- |
| A | Kotlin Jetpack Compose, Navigation Compose, Hilt or existing convention, WorkManager | Views and XML, no Compose; AlarmManager reminders | Rebuild in Compose (the spec's "non-negotiable"), or keep Views? |
| B | Landscape-first, responsive to compact and large landscape widths; "No portrait-first layouts" | Portrait shell (AGENTS.md); you chose "keep Views and portrait" | Landscape-first, or portrait? |
| C | Brand burnt orange `#A93408`, light orange `#FF9B17` | You replaced the bundle palette with the board: burnt `#8C2F06`, amber `#F59E0B`, ivory `#FFF8E8`, ink `#211713` | Use the board palette (recommended), or the spec's? |
| D | Shape `RoundedCornerShape(8.dp)` for configurable containers | Current tokens use 12 and 16 dp | Adopt 8 dp (spec). Likely yes. |
| E | Start fresh, in the new repo `MadhvaDvija` | Dvija code lives in `MadhvaNidhi/dvija` and in `MadhvaDvija` (copy) | Start fresh in `MadhvaDvija` and leave `MadhvaNidhi/dvija` untouched (recommended)? |

Recommendation: start fresh in `MadhvaDvija`. It is already a separate repo, so `MadhvaNidhi` stays stable. Adopt the board palette and the 8 dp shape.

## 2. Gap analysis (current app → spec)

| Area | Spec | Current | Gap |
| --- | --- | --- | --- |
| UI toolkit | Compose, Material 3 | Views, XML fragments | Full rebuild of every screen |
| Navigation | Navigation Compose, typed routes | `DvijaActivity` page switching by string ids | Replace |
| Orientation | Landscape-first | Portrait | Depends on decision B |
| Architecture | UI → ViewModel StateFlow → UseCases → Repositories → Room/DataStore | Fragments read stores directly | Add use cases and repositories |
| DI | Hilt or project convention | None | Add |
| Modules | `app`, `core/designsystem`, `core/model`, `core/database`, `core/datastore`, `core/content`, `core/scheduling`, `feature/*` | `dvija`, `shared/core`, `designsystem` (copied) | Re-split into the spec's modules |
| Room | UserProfile, ProfileRevision, ActivityDefinition, ProfileActivity, DailyActivity, PracticeSession, ContentReference, Reminder | One table `daily_logs` | Build the full schema, with migrations |
| DataStore | Settings and OnboardingDraft | Profile and draft in DataStore (done) | Keep, add settings |
| Onboarding | 7 steps, Brahmachari and Grihastha as two cards, Grihastha observances only for Grihastha, atomic Finish | 7 steps, observances step shown for both paths (with a note) | Change the flow and the branching |
| Profile revisions | `ProfileRevision` with effective date; ashrama change revises future tasks only; history kept | None | Build |
| Dashboard | Five-column landscape; header; Sandhya weekly and streak; Gayatri and Nama Japa progress; today's activities; shortcuts; states | Portrait sections, Sandhya weekly, streak | Rebuild |
| States | NOT_DUE, PENDING, COMPLETED, MISSED, SKIPPED, NOT_APPLICABLE; MISSED only after the period ends | PENDING, COMPLETED, MISSED, NOT_APPLICABLE, EXCUSED (weekly grid) | Align, add NOT_DUE and period end |
| Navigation destinations | Dashboard, Nityanushthana, Pathana & Japa, Progress, Resources | Dock: Sandhyavandana, Japa, Dashboard, Nitya Puja; Settings via dashboard button | Add Pathana, Progress, Resources; restructure |
| Settings | Top app bar: ashrama, paddhati, activities, targets, reminders, language, font size, theme, backup, about, privacy | Settings page with tabs | Rebuild |
| Japa | Separate `GAYATRI_WITHIN_SANDHYA` and `ADDITIONAL_NAMA_JAPA`; no double count | One Japa screen with mantras | Split the counters |
| Ritual guides | Title, classification, ashrama, paddhati, source, reviewer, version, eligibility notice; NOT_SET shows no procedures | Puja and Sandhya readers show procedures without any gating | Gate content; add provenance |
| Content | `ContentReference` with `verified` flag | Bundled texts, no provenance metadata | Add metadata; suppress unverified procedure |
| Reminders | WorkManager and notification APIs | AlarmManager | Decide on WorkManager (spec) |
| Theme | Light, dark, system; flat | Dark forced by default; no system option | Add system; flatten |
| Typography | Baloo 2 scale; Kannada fallback Noto Sans Kannada; fontScale >= 1.3 test | Baloo 2 (in progress, unverified on device); Noto for Kannada and Devanagari | Verify rendering; add fontScale tests |
| Icons | Material Symbols Outlined only | Material Symbols drawables plus custom drawables | Keep Material Symbols; remove custom icons |
| Shapes | 8 dp for configurable containers | 12 and 16 dp | Change |
| Accessibility | TalkBack, 48 dp, WCAG AA, keyboard | Partly tested | Add tests |
| Offline | Core app works in airplane mode | Yes (no network) | Keep; test |
| Acceptance tests | 12 listed (onboarding, migrations, timezones, notifications denied, restarts) | 15 unit tests (onboarding logic, token contract) | Build the rest |

## 3. Stale items to remove if you approve the fresh start

Stale = would not be used by the spec. Counts from the current `dvija` module.

**Code (62 Kotlin files, Views-based)**
- All Fragments and Activities that build Views screens: `DashboardFragment`, `NityaKarmaFragment`, `PujaFragment`, `OnboardingFragment`, `DashboardSettingsFragment`, `UserProfileFragment`, `ProfileRegisterActivity`, `ContentReaderActivity`, `AlarmAlertActivity`, `DvijaActivity`, `PageFactory`, `PageNavigator`, `PagePalette`, `ListChoices`, `MdTabs`, `MaterialChoices`, `MaterialLayouts`, `JapaPadBinder`, `NityaParayanaBinder`, `SandhyaDayConfirmation`, `NityaDayChrome`, `DeskType` and similar helpers.
- Keep and adapt: domain logic that the spec reuses: `OnboardingLogic` (streak policy, draft codec), `OnboardingModels`, `OnboardingRepository` (DataStore), `PracticeDatabase` (rewrite as the spec's schema), `SecurePrefs`, `PracticeCrypto` and `PracticeExport`/`PracticeImport` (encrypted backup, spec section 16), the `shared/core` codec.
- Remove: `AlarmReceiver` and `AlarmScheduler` if WorkManager is chosen (decision A/notifications).

**Resources**
- Layouts: all 24 under `dvija/src/main/res/layout` (spec uses Compose).
- Views theme and styles: `themes.xml`, `m3_components.xml`, `madhva_components.xml`, `madhva_layout.xml`, `tokens_component.xml` (View-specific parts), `md_motion.xml`, `ui_tokens.xml`, `dock_clearance.xml`, `ids_dock.xml`, `colors.xml`, `material_ids.xml`.
- Drawables: 63 XML. Keep the Material Symbols drawables that the spec's icons need. Remove the custom dock, medal and sun-brand drawables unless the spec uses them. The brand launcher remains (adaptive icon).
- Fonts: keep Baloo 2 (`baloo2_variable.ttf`, `font/baloo2.xml`), Noto Sans Kannada and Devanagari (assets). Remove unused font assets.

**Docs (`docs/split/`)**
- Superseded by the spec: `DVIJA_IA.md`, `DVIJA_NITYANUSHTHANA_SPEC.md`, `DVIJA_ONBOARDING_GAP.md`, `DESIGN_TOKENS.md` (Views-era), `AUDIT.md` (keep as history, mark superseded).
- Keep: `docs/spec/`, `docs/split/brand/` (play icon, generator; update palette).

**Data**
- The Views-era practice store (`PracticeDayStore` SharedPreferences) and the `daily_logs` table have no migration path into the spec's schema. A fresh start drops them. Existing practice on the test phone would be lost. That needs your confirmation.

## 4. Proposed sequence after approval

1. Confirm decisions A–E in section 1.
2. Replace the docs: spec as the source of truth, stale docs marked superseded.
3. Start fresh in `MadhvaDvija` (new branch `fresh-spec`): delete stale code and resources in one commit, so the change can be reverted.
4. Build in order: M1 foundation (design system, navigation, Room, DataStore, theme, fonts, icons); M2 onboarding; M3 dashboard and activity engine; M4 practice (ritual detail, manual tracking, Japa, Svadhyaya, Stotra); M5 Grihastha extras and profile switching; M6 reviewed content; M7 quality (accessibility, localization, migration, offline, release).
5. Each milestone: unit tests, device check, commit.

## 5. Not done in this step

- No code deleted, no Compose written, no branch created.
- The spec's content boundary is respected: no ritual procedures were written. The reviewed-content milestone (M6) needs sources from you.
