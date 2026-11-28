# Dwija — Developer Specification
Version 1.1 | Android native | Kotlin | Jetpack Compose Material 3 | Offline-first

v1.1 records the owner's decisions since v1.0 (see "Changes in v1.1" at the end).

## 1. Product scope
Dwija (formerly Madhva Dvija) is a daily Nityanushthana companion for practitioners who follow their own Sampradaya and Guru. Tradition-specific references, such as a Peetham's panchanga, are shown with their source. The app has its own design-system module. The app provides a configurable daily schedule, tracking, verified ritual references, japa, svadhyaya, stotra, history, and local reminders. No login or cloud dependency.

**Important religious-content boundary:** The app does not decide ritual eligibility or prescribe mantra procedures. Ashrama selection changes suggestions, not spiritual authorization. Content requiring initiation or a particular paddhati is restricted to reviewed reference material and shown only after appropriate user selection. Never assume every household follows identical observances.

## 2. Non-negotiable technology and UX
- Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, StateFlow, Coroutines.
- Room for durable practice records; DataStore for small user settings; WorkManager for suitable deferrable background work and Android notification APIs for reminders.
- Portrait main shell with a bottom navigation bar; landscape only for content readers (stotra, mantra and ritual text, once verified). Responsive to compact and large widths; maintain usable accessibility and keyboard navigation.
- Baloo 2 for Latin and supported Devanagari; use an appropriate Kannada fallback such as Noto Sans Kannada. Preserve correct shaping, script line heights, and font scaling.
- Standard `RoundedCornerShape(8.dp)` for configurable container shapes. Preserve intrinsic circles (radio, switch, indicators) and component-specific accessibility affordances.
- 4dp base spacing; 8dp preferred increment. Minimum touch targets 48dp.
- Material Symbols Outlined; no arbitrary third-party icon mixture.
- Light, dark, system themes. Flat surfaces and restrained elevation.
- All primary flows work offline, without telemetry or account registration. The one online feature is the calculated panchanga, read as static monthly files from the Panchanga API Engine repository on GitHub (no server): a request names only a month and a chosen place, and the app works without it.

## 3. Brand and semantic tokens
App UI: earth palette (moss, terracotta, clay and oat in light; sage, peach and sand in dark). Brand mark (launcher and notification artwork): burnt orange `#8C2F06`, amber `#F59E0B`, ivory `#FFF8E8`, ink `#211713`. Do not use amber behind small white text.

| Semantic role | Light | Dark |
|---|---|---|
| background | #FBF7F0 | #1A1714 |
| surface | #FFFCF7 | #221E1A |
| surfaceVariant | #EFE6DA | #3A332C |
| primary | #4E6B3E | #A8C68F |
| onPrimary | #FFFFFF | #1A2A12 |
| onSurface | #2B2420 | #F2EBE2 |
| onSurfaceVariant | #5F5248 | #CDBFB2 |
| outline | #8A7B6E | #92857A |
| error | #B3261E | #FFB4AB |

The full role set is in `designsystem/.../Color.kt`; text pairs meet WCAG AA (`ColorContractTest`).

Complete the remaining Material 3 ColorScheme roles with tested accessible tones. Do not map the fixed branding palette directly onto every semantic role.

Typography: Material 3 type scale mapped to Baloo 2: displayLarge 57/64, displayMedium 45/52, displaySmall 36/44, headlineLarge 32/40, headlineMedium 28/36, headlineSmall 24/32, titleLarge 22/28, titleMedium 16/24, titleSmall 14/20, bodyLarge 16/24, bodyMedium 14/20, bodySmall 12/16, labelLarge 14/20, labelMedium 12/16, labelSmall 11/16 (sp size/line height). Test script-specific metrics and fontScale >= 1.3. Anthea is for optional external branding assets, not the application UI.

Spacing dp: 4, 8, 12, 16, 20, 24, 32, 40. Default card padding 12 or 16; screen margin 16; grid gutter 12; nav height approximately 64 subject to insets. Component heights: compact button 40 with >=48 touch area; normal button 48; text field 56; tabs 48. Shape 8dp except intrinsic circles. Prefer borders/tonal surfaces to shadows.

## 4. App information architecture
Five primary destinations:
1. **Dashboard**: current ritual period, next activity, three Sandhya statuses, weekly overview, streak, japa milestones, quick actions.
2. **Nityanushthana**: Pratah, Madhyahna, Sayam, Ratri; Sandhyavandana; Deva Puja; Nitya Achara; profile-appropriate Grihastha observances; reviewed guides.
3. **Pathana & Japa**: Gayatri tracking, additional Nama Japa, Stotra, Svadhyaya, Parayana, eligible mantra/sukta references. Separate counters by practice.
4. **Progress**: day/week/month history, completed/missed/pending/not-applicable statuses, streaks, milestones, corrections.
5. **Resources**: verified paddhati references, glossary, pronunciation/audio, saved resources, source citations, and the panchanga reference: the Sri Sringeri Sharada Peetham panchanga (bundled, in Kannada, with its source and review status) and the calculated Drigganita panchanga from the Panchanga API for a place chosen in Settings, labelled separately and never mixed with the Sringeri values.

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

## 9. Dashboard layout (portrait)
- Header: date, selected ashrama, current ritual period; Settings in the top app bar.
- Today's three Sandhya sessions (Pratah, Madhyahnika, Sayam) as status chips.
- Streak, Gayatri and Nama Japa cards side by side. The japa cards show the user's daily goal (optional) and the next lifetime milestone with progress, not the running count; the detailed count appears on the Japa screen.
- Sandhyavandana this week as a list, then today's remaining items and the next activity.
- Responsive: avoid horizontal clipping; allow vertical scrolling, without shrinking scripture text.
- States: NOT_DUE, PENDING, COMPLETED, MISSED, SKIPPED, NOT_APPLICABLE, EXCUSED. Only mark MISSED after the relevant period ends, with timezone and day-boundary policy; never mark future activity missed. EXCUSED is set only by the user (Progress screen).
- Streak: consecutive days with all enabled daily Sandhya sessions completed, counted over the full history. An open today does not break it; an excused day keeps it alive without adding to it. No public leaderboards. Home-screen widgets show the same streak.

## 10. Ritual and practice screens
Ritual list > detail > reference/steps > optional audio > Mark Complete. A guide must show title, classification, applicable ashrama, paddhati, source citation, reviewer/version, eligibility notice, and whether instructions are general or verified. If paddhati `NOT_SET`, show generic activity tracking and educational overview only; suppress procedural mantras and precise prescriptions. Allow edit/revert completion with audit timestamp. Do not equate a checked box with proof of correct ritual performance.

Japa: separate `GAYATRI_WITHIN_SANDHYA` and `ADDITIONAL_NAMA_JAPA`; no automatic double counting. Targets are optional: daily presets (10, 28, 32, 54, 108, 216, 324, 540, 1,008, 1,080) or a custom count as prescribed by one's Guru. Lifetime milestones (1,008; 10,000; 25,000; 50,000; 1,00,000; 2,00,000; 5,00,000; 10,00,000; 24,00,000; 1,00,00,000) are private encouragement, counted per practice. Svadhyaya and Stotra log text/resource, session, duration or completion as chosen. Avoid gamifying obligations; streaks are private encouragement.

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
enum class ActivityState { NOT_DUE, PENDING, COMPLETED, MISSED, SKIPPED, NOT_APPLICABLE, EXCUSED }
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
dvija/            (the app: Room and DataStore data, domain rules, Compose screens by feature, reminders, widgets, panchanga asset)
  data/  domain/  ui/{dashboard,onboarding,practice,progress,resources,settings,components}/  reminders/  widget/
designsystem/     (tokens, colours, type, theme, generic components; this app only)
```

Architecture: UI Compose -> ViewModel StateFlow -> Repositories -> Room/DataStore/assets, with pure domain rules (unit tested) between them. Navigation receives typed routes and stable IDs, not full entities. Dependency injection through a manual `AppContainer`. A split into `core/` and `feature/` modules can follow when the code base needs it. Avoid introducing a backend or analytics dependency.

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
All acceptance tests pass; no cloud requirement; no invented ritual content; user can onboard into either ashrama, skip paddhati, change ashrama without losing history, and use a coherent Material 3 / Baloo 2 / 8dp-radius UI. Keep content and data independent of the earlier Madhva Nidhi app.

## Changes in v1.1
- Name: Dwija (formerly Madhva Dvija); package, application id, database file and backup format unchanged for compatibility.
- Scope: not limited to one Sampradaya; tradition-specific references are shown with their source.
- Orientation: portrait main shell; landscape only for content readers (section 2).
- Palette: earth palette for the app UI; the board colours remain the brand mark (section 3).
- Dashboard: portrait stack; japa cards show goal and milestone; streak over the full history; home-screen widgets (section 9).
- States: EXCUSED added, set only by the user (sections 9 and 12).
- Japa: optional daily presets and lifetime milestones (section 10).
- Resources: the Sringeri Sharada Peetham panchanga in Kannada, and the calculated panchanga from the Panchanga API for a chosen place (sections 2 and 4).
- Modules: `dvija` and `designsystem`; manual dependency injection (section 13).
