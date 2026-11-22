# Madhva Dvija — Final Developer Specification
Version 1.0 | Android native | Kotlin | Jetpack Compose Material 3 | Offline-first

## 1. Product scope
Madhva Dvija is a daily Nityanushthana companion for eligible Madhva Sampradaya practitioners. It is a separate app from Madhva Nidhi, but shares a design-system module, typography, components, and navigation conventions. The app provides a configurable daily schedule, tracking, verified ritual references, japa, svadhyaya, stotra, history, and local reminders. No login or cloud dependency.

**Important religious-content boundary:** The app does not decide ritual eligibility or prescribe mantra procedures. Ashrama selection changes suggestions, not spiritual authorization. Content requiring initiation or a particular paddhati is restricted to reviewed reference material and shown only after appropriate user selection. Never assume every household follows identical observances.

## 2. Non-negotiable technology and UX
- Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, StateFlow, Coroutines.
- Room for durable practice records; DataStore for small user settings; WorkManager for suitable deferrable background work and Android notification APIs for reminders.
- Landscape-first, responsive to compact and large landscape widths; maintain usable accessibility and keyboard navigation. No portrait-first layouts.
- Baloo 2 for Latin and supported Devanagari; use an appropriate Kannada fallback such as Noto Sans Kannada. Preserve correct shaping, script line heights, and font scaling.
- Standard `RoundedCornerShape(8.dp)` for configurable container shapes. Preserve intrinsic circles (radio, switch, indicators) and component-specific accessibility affordances.
- 4dp base spacing; 8dp preferred increment. Minimum touch targets 48dp.
- Material Symbols Outlined; no arbitrary third-party icon mixture.
- Light, dark, system themes. Flat surfaces and restrained elevation.
- All primary flows work offline, without telemetry or account registration.
- The one network use is the Panchanga card (section 9 dashboard). It fetches the daily page of the mutt chosen in Settings (Mantralaya or Vyasaraja Matha) once per local day, and needs the INTERNET permission. Mantralaya receives only the date; the Vyasaraja page takes no parameters. Nothing else is sent. If the fetch fails, the card shows a local estimate for the day, labelled as an estimate; the rest of the app is unaffected.

## 3. Brand and semantic tokens
Brand: burnt orange `#A93408`, light orange `#FF9B17`, ivory `#FFF8E8`, ink `#211713`. Do not use light orange behind small white text.

| Semantic role | Light | Dark |
|---|---|---|
| background | #FFFCF8 | #171310 |
| surface | #FFFFFF | #241D19 |
| surfaceVariant | #FFF1E4 | #332720 |
| primary | #A93408 | #FFB18C |
| onPrimary | #FFFFFF | #351000 |
| onSurface | #211713 | #F5EDE6 |
| onSurfaceVariant | #685A52 | #C7B9AF |
| outline | #D9CBC2 | #64554B |
| error | #B3261E | #FFB4AB |
| success (custom) | #386847 | #A4D6B1 |

Complete the remaining Material 3 ColorScheme roles with tested accessible tones. Do not map the fixed branding palette directly onto every semantic role.

Typography: Material 3 type scale mapped to Baloo 2: displayLarge 57/64, displayMedium 45/52, displaySmall 36/44, headlineLarge 32/40, headlineMedium 28/36, headlineSmall 24/32, titleLarge 22/28, titleMedium 16/24, titleSmall 14/20, bodyLarge 16/24, bodyMedium 14/20, bodySmall 12/16, labelLarge 14/20, labelMedium 12/16, labelSmall 11/16 (sp size/line height). Test script-specific metrics and fontScale >= 1.3. Anthea is for optional external branding assets, not the application UI.

Spacing dp: 4, 8, 12, 16, 20, 24, 32, 40. Default card padding 12 or 16; screen margin 16; grid gutter 12; nav height approximately 64 subject to insets. Component heights: compact button 40 with >=48 touch area; normal button 48; text field 56; tabs 48. Shape 8dp except intrinsic circles. Prefer borders/tonal surfaces to shadows.

## 4. App information architecture
Five primary destinations:
1. **Dashboard**: current ritual period, next activity, three Sandhya statuses, weekly overview, streak, japa milestones, quick actions.
2. **Nityanushthana**: Pratah, Madhyahna, Sayam, Ratri; Sandhyavandana; Deva Puja; Nitya Achara; profile-appropriate Grihastha observances; reviewed guides.
3. **Pathana & Japa**: Gayatri tracking, additional Nama Japa, Stotra, Svadhyaya, Parayana, eligible mantra/sukta references. Separate counters by practice.
4. **Progress**: day/week/month history, completed/missed/pending/not-applicable statuses, streaks, milestones, corrections.
5. **Resources**: verified paddhati references, glossary, pronunciation/audio, saved resources, source citations, Panchanga reference where implemented.

Settings from top app bar: Ashrama, paddhati, activities, targets, reminders, language, font size, theme, backup/export/import, about, privacy. Use Material 3 NavigationBar or NavigationRail as layout warrants. Child categories use Material 3 TabRow with seamless indicator, not bordered individual tabs.

## 5. First-run onboarding: common steps
Onboarding is a single seven-step flow. State is persisted as a draft so process death does not erase selections. Back returns to previous step. No network access required.

1. **Welcome**: purpose, privacy/offline promise, Guru/paddhati disclaimer. CTA Continue.
2. **Choose Ashrama**: two equal Material 3 selectable cards: `BRAHMACHARI` and `GRIHASTHA`. Neither is silently inferred. Selection required to continue. Show concise descriptions. User can change later.
3. **Paddhati**: `NOT_SET` default, `GURU_FAMILY` (reference/label only), or verified installed content pack if available. Allow Skip. Never invent an authoritative sequence when not set.
4. **Daily activities**: Sandhya, Puja, Japa, Svadhyaya, Stotra preselected for both paths; individual toggles. Clearly explain enabled means *tracked*, not religious eligibility. Present optional Grihastha-specific observances only for Grihastha.
5. **Practice preferences**: optional user-defined goals, preferred reminder periods, notification permission only at appropriate user action, text/audio preferences. Do not assign mandatory japa counts.
6. **Review**: selected ashrama, paddhati, activity categories, additional observances, goals, reminders. Edit shortcuts for each section.
7. **Finish**: atomic transaction persists configuration, creates active profile revision, initializes today's activities idempotently, marks onboarding complete, navigates to Dashboard, clears draft.

Validation: ashrama required; paddhati optional; at least one tracked activity recommended but not required (allow empty custom routine with explicit confirmation). Do not require notification permission. Restore draft on relaunch. Do not create duplicate records on repeated Finish.

## 6. Brahmachari profile
Default tracked activities: Sandhyavandana (Pratah, Madhyahnika, Sayam), Deva Puja, Japa, Svadhyaya, Stotra. Surface Brahmachari-relevant instructions only if supported by verified references and applicable eligibility. Do not show Grihastha-only household rites as default tasks. Dashboard uses the same layout as Grihastha with profile-specific activity catalogue and copy.

## 7. Grihastha profile
Default tracked activities: same five. Provide *opt-in* additional household observances: Naivedya, Vaishvadeva and related prescribed duties, Pancha Mahayajna categories (Brahma, Deva, Pitru, Bhuta, Manushya), and separate occasional observances (Ekadashi, Dvadashi, Naimittika Karma). Do not classify all as mandatory for every user. The profile's dashboard shows opted-in observances in the daily routine, not as fixed universal obligations.

## 8. Profile switching and migration
Settings > Ashrama > Change: show confirmation explaining changes to future suggestions only. Save a new `ProfileRevision` with effective date/time; preserve prior completion logs and historic schedule snapshots. Generate new future schedule instances; do not rewrite historical records. When switching Grihastha to Brahmachari, hide optional household activities from the current schedule but retain their history. Paddhati changes follow the same revision mechanism. Provide reversible user settings without destructive resets.

## 9. Dashboard layout (five-column landscape)
- Header: date, selected ashrama, current ritual period, notification/settings.
- Row 1: Sandhyavandana weekly overview across four columns; one-column streak card. Also prominent three-session status chips (Pratah, Madhyahnika, Sayam) in header/row as space permits.
- Row 2: Gayatri milestone progress (one column), additional Japa progress (one column), today's remaining Nityanushthana and next activity (three columns). Do not show running counts on progress cards if the UI brief specifies next target/progress only; detailed count appears on Japa screen.
- Row 3: compact shortcuts to Sandhya, Puja, Stotra, Svadhyaya/Resources.
- Responsive: avoid horizontal clipping; reflow on smaller landscape widths; allow vertical scrolling if required, without shrinking scripture text.
- States: NOT_DUE, PENDING, COMPLETED, MISSED, SKIPPED, NOT_APPLICABLE. Only mark MISSED after the relevant period ends, with timezone and day-boundary policy; never mark future activity missed.
- Streak: complete all enabled, prescribed daily Sandhya sessions; missing/exception policy configurable and transparent. No public leaderboards.

## 10. Ritual and practice screens
Ritual list > detail > reference/steps > optional audio > Mark Complete. A guide must show title, classification, applicable ashrama, paddhati, source citation, reviewer/version, eligibility notice, and whether instructions are general or verified. If paddhati `NOT_SET`, show generic activity tracking and educational overview only; suppress procedural mantras and precise prescriptions. Allow edit/revert completion with audit timestamp. Do not equate a checked box with proof of correct ritual performance.

Japa: separate `GAYATRI_WITHIN_SANDHYA` and `ADDITIONAL_NAMA_JAPA`; no automatic double counting. Targets are optional. Svadhyaya and Stotra log text/resource, session, duration or completion as chosen. Avoid gamifying obligations; streaks are private encouragement.

## 11. Data model (Room)
- `UserProfile(id, currentAshrama, paddhatiId?, language, theme, onboardingCompletedAt)`
- `ProfileRevision(id, profileId, ashrama, paddhatiId?, effectiveFrom, reason)`
- `ActivityDefinition(id, category, titleKey, ashramaApplicability, obligationClass, eligibilityRule, sourceId?)`
- `ProfileActivity(id, profileId, activityDefinitionId, enabled, goal?, reminderConfig?)`
- `DailyActivity(id, profileId, activityDefinitionId, localDate, period, state, dueWindowStart?, dueWindowEnd?, profileRevisionId)`
- `PracticeSession(id, dailyActivityId?, practiceType, count?, durationSeconds?, completedAt, notes?)`
- `ContentReference(id, title, language, source, reviewer, version, paddhatiId?, eligibilityTags, verified)`
- `Reminder(id, profileId, activityId, enabled, localTime?, schedulePolicy)`
- `OnboardingDraft` in DataStore (step, ashrama?, paddhati?, toggles, preferences).

Use stable IDs, schema migrations, uniqueness `(profileId, activityDefinitionId, localDate, period)` for daily instances, transactional completion updates, and clear distinction between local date and absolute timestamp. Do not hardcode religious eligibility in UI components.

## 12. Kotlin domain types
```kotlin
enum class Ashrama { BRAHMACHARI, GRIHASTHA }
enum class PaddhatiStatus { NOT_SET, SELECTED }
enum class ActivityCategory { SANDHYA, PUJA, JAPA, SVADHYAYA, STOTRA, HOUSEHOLD }
enum class RitualPeriod { PRATAH, MADHYAHNA, SAYAM, RATRI, ANYTIME }
enum class ActivityState { NOT_DUE, PENDING, COMPLETED, MISSED, SKIPPED, NOT_APPLICABLE }
enum class ObligationClass { NITYA_KARMA, NITYA_ACHARA, OPTIONAL_SADHANA, NAIMITTIKA }

data class OnboardingState(
    val step: Int = 0,
    val ashrama: Ashrama? = null,
    val paddhatiStatus: PaddhatiStatus = PaddhatiStatus.NOT_SET,
    val trackedActivities: Set<ActivityCategory> = setOf(
        ActivityCategory.SANDHYA, ActivityCategory.PUJA,
        ActivityCategory.JAPA, ActivityCategory.SVADHYAYA,
        ActivityCategory.STOTRA
    ),
    val householdActivities: Set<String> = emptySet(),
    val remindersEnabled: Boolean = false
)
```

## 13. Module structure
```text
app/
core/designsystem/  (shared with Madhva Nidhi: theme, Baloo2, Material3 components, icons)
core/model/
core/database/     (Room entities, DAO, migrations)
core/datastore/    (settings, onboarding draft)
core/content/      (verified offline ritual references)
core/scheduling/   (local periods, reminders, timezone handling)
feature/onboarding/
feature/dashboard/
feature/nityanushthana/
feature/pathana/
feature/japa/
feature/progress/
feature/resources/
feature/settings/
```

Architecture: UI Compose -> ViewModel StateFlow -> UseCases -> Repositories -> Room/DataStore/content. Navigation receives typed routes and stable IDs, not full entities. Dependency injection via Hilt or existing project convention. Avoid introducing a backend or analytics dependency.

## 14. Material 3 component inventory
Use Material 3 `Button`, `OutlinedButton`, `TextButton`, `FilledTonalButton`, `IconButton`, `Card`, `OutlinedCard`, `ListItem`, `Checkbox`, `RadioButton`, `Switch`, `Slider`, `OutlinedTextField`, `FilterChip`, `AssistChip`, `SegmentedButton`, `TabRow`, `NavigationBar`/`NavigationRail`, `TopAppBar`, `DropdownMenu`, `AlertDialog`, `DatePicker`, `TimePicker`, `LinearProgressIndicator`, `CircularProgressIndicator`, `Snackbar`, `Badge`, `HorizontalDivider`, `ModalBottomSheet` where appropriate. Preserve native accessibility semantics. Apply 8dp custom shapes only where component supports shape override; do not distort controls intended to be circular.

## 15. Asset and pattern usage
App icon: dark-orange outer square, light-orange inner circle, white wordmark in primary lockup, and a restrained geometric four-petal pattern at bottom-left. At small launcher sizes use simplified icon without long text. Geometric pattern only for splash/onboarding/empty states, never behind mantras or tables. Keep a single SVG master and export variants from it. Verify typography licensing; do not embed unlicensed Anthea font. UI text remains Baloo 2.

## 16. Accessibility, privacy, localization
- TalkBack labels and state announcements; >=48dp touch targets; contrast WCAG AA where feasible; scalable text; keyboard focus.
- Kannada, Sanskrit/Devanagari, English: script-appropriate fallback, proper Unicode normalization, no clipped diacritics.
- Local-only data; optional encrypted export/import with clear user control; never upload practice data implicitly.
- Android notification runtime permission optional; handle denied permission gracefully.
- Date/time: local timezone, travel, DST, device clock changes, midnight crossing, missed-event reconciliation.
- No claims of Guru endorsement or authoritative ritual accuracy without reviewed references.

## 17. Acceptance tests
1. Fresh install -> select Brahmachari -> skip paddhati -> retain five activities -> finish -> Brahmachari dashboard.
2. Fresh install -> select Grihastha -> skip paddhati -> five activities -> opt-in household rites -> finish -> Grihastha dashboard.
3. Back and process death restore onboarding draft.
4. Repeated Finish creates one profile and no duplicate daily rows.
5. Changing ashrama preserves historical logs and revises future tasks only.
6. NOT_SET paddhati never displays unverified step-by-step mantras as prescribed.
7. Three Sandhya sessions tracked separately; no future missed state.
8. Gayatri and Nama Japa do not double count.
9. Light/dark/system, font scaling, Kannada shaping, TalkBack, compact landscape tested.
10. Entire core app works with airplane mode enabled.
11. All shape-overridable Material components use 8dp; circular primitives remain circular.
12. Database migrations, timezone changes, notifications denied, and app restarts are tested.

## 18. Implementation milestones
**M1 Foundation:** shared design-system, navigation, Room/DataStore, theme, fonts, icons.
**M2 Onboarding:** seven steps, ashrama branching, persisted draft, atomic completion.
**M3 Dashboard:** five-column layout, daily activity engine, Sandhya status, streaks.
**M4 Practice:** ritual detail, manual tracking, Japa/Svadhyaya/Stotra logs.
**M5 Grihastha extras:** opt-in household activities and profile switching.
**M6 Content:** reviewed paddhati content, eligibility gating, source metadata.
**M7 Quality:** accessibility, localization, migration, offline and release testing.

## 19. Definition of done
All acceptance tests pass; no cloud requirement; no invented ritual content; user can onboard into either ashrama, skip paddhati, change ashrama without losing history, and use a coherent Material 3 / Baloo 2 / 8dp-radius UI. Keep Madhva Nidhi's content and data independent while reusing shared design-system code.
