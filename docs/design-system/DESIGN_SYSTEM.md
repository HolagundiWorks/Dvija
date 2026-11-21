# Madhva Dvija design system

Status: implemented on branch `fresh-spec` (21 Nov 2026). Owner direction: a separate design system for this app only,
with every visual value taken from tokens.

## 1. Rules

1. The app (`dvija`) uses tokens and components only. No raw `dp` or `sp` values, colour literals, corner shapes or
   border widths in app code.
2. Values are defined once, in the design system module `designsystem`. Adding a value means adding a token there,
   documenting it in this file, and then using it.
3. Colours are used through theme roles (`MaterialTheme.colorScheme.*`), never through hex values.
4. Icons are Google Material Symbols (Outlined), converted to vector drawables. Attribution is in
   `dvija/src/main/assets/licenses/` (Apache License 2.0).
5. Enforcement: `dvija/src/test/.../design/NoRawValuesTest.kt` scans the app source and fails on any raw dp, sp, colour
   literal, `RoundedCornerShape(` or `BorderStroke(` with a literal width. It also fails if it finds no files to scan.

## 2. Module structure

| Module | Contents |
| --- | --- |
| `designsystem` (Android library, namespace `com.hcworks.madhvadvija.designsystem`) | Tokens (`Tokens.kt`), colours and roles (`Color.kt`), type scale and fonts (`Type.kt`), theme (`Theme.kt`), text (`DvijaText.kt`), pictograms and section titles (`Pictogram.kt`), icon buttons (`IconButtons.kt`), fonts in `res/font/`. |
| `dvija` (app) | Screens, navigation, view models, data, and app-specific mappings in `ui/components/Pictograms.kt`: `periodPictogram`, `stateIcon`, `stateLabelRes`, `StateGlyph`. Also `ui/components/ReaderOrientation.kt` (landscape for readers). App icons are in `dvija/src/main/res/drawable/`. |
| `shared/core` | Earlier catalogue and codec code from the MadhvaNidhi app. Not used by the app yet (kept for the planned export). |

## 3. Tokens

### 3.1 Space (`Space`, dp)

| Token | Value | Used for |
| --- | --- | --- |
| `Space.S2` | 2 | Hairline gaps, row padding in the dashboard Today list |
| `Space.S4` | 4 | Small gaps, week row padding |
| `Space.S6` | 6 | Chip and item padding |
| `Space.S8` | 8 | Default gap between controls and labels |
| `Space.S10` | 10 | Card header gap, row spacing |
| `Space.S12` | 12 | Gap between cards and sections |
| `Space.S16` | 16 | Card inner padding (Settings and onboarding spacing) |
| `Space.S20` | 20 | Section spacing (onboarding, Settings) |
| `Space.S24` | 24 | Count and minute button row spacing |
| `Space.S32` | 32 | Reserved (not used yet) |

### 3.2 Size (`Size`, dp)

| Token | Value | Used for |
| --- | --- | --- |
| `Size.IconInline` | 20 | Pictograms beside text: section titles, period chips, row icons, state icons, streak flame, onboarding ashrama icon |
| `Size.IconAction` | 24 | Icons inside buttons, bottom bar, top bar, item action icons, default `Pictogram` size |
| `Size.TouchTarget` | 48 | Smallest tappable area: item icon buttons, Settings buttons and rows, onboarding buttons |
| `Size.WeekRing` | 40 | Diameter of one day's ring in the weekly Sandhya overview |
| `Size.ContentMaxWidth` | 720 | Maximum width of text-heavy content (reserved for large screens) |

### 3.3 Radius (`Radius`, dp)

| Token | Value | Used for |
| --- | --- | --- |
| `Radius.Corner` | 8 | Reference value |
| `Radius.Shape` | 8 | Every button (filled, outlined, text), item icon button, card, chip, text field and dialog |

The theme's Material shapes (`extraSmall` to `extraLarge`) are also 8 dp, so components that read the theme get the same
value.

### 3.4 Border (`Border`, dp)

XML equivalents (`designsystem/src/main/res/values/tokens_dimens.xml`): `icon_inline`, `icon_action`, `touch_target`, `radius_corner`, `border_hairline`, `border_emphasis`, `brand_mark`. Colour equivalents (`tokens_colors.xml`): the brand colours and `icon_fill`.

### 3.4a Grid and lines (`Grid`, `Lines`)

| Token | Value | Used for |
| --- | --- | --- |
| `Grid.Equal` | 1 (weight) | Equal share of a row in a card or a row of cells |
| `Lines.Single` | 1 | Single-line labels (`maxLines`) |

### 3.4b Domain values used by the UI

The amounts on the Japa and minute cards (`PracticeRules.COUNT_AMOUNTS`, `MINUTE_AMOUNTS`) and the progress fraction (`OnboardingRules.progressFraction`) are logic, kept outside the UI. The notification permission check is in `reminders`.

| Token | Value | Used for |
| --- | --- | --- |
| `Border.Hairline` | 1 | Card outlines, unselected ashrama card |
| `Border.Emphasis` | 2 | Selected ashrama card |

### 3.5 Colour

Colours are defined in `designsystem/.../Color.kt`. There is one theme: a light IBM Carbon theme (owner request, 21 Nov
2026). No dark mode and no theme switch. The earlier earth palette and the dark scheme were removed.

`CarbonPalette` holds the Carbon grey, blue, red, green and yellow values used by the app. The accent is IBM Blue 60
(`#0F62FE`).

| Role | Value | Note |
| --- | --- | --- |
| `primary` | `#0F62FE` | Carbon Blue 60, the accent |
| `primaryContainer` | `#D0E2FF` | Selected dock item fill |
| `background`, `surface` | `#FFFFFF` | White |
| `onBackground`, `onSurface` | `#161616` | Gray 100 text |
| `surfaceVariant`, `surfaceContainer` | `#F4F4F4` | Card fill |
| `onSurfaceVariant` | `#525252` | Secondary text |
| `outline`, `outlineVariant` | `#8D8D8D`, `#E0E0E0` | Borders and hairlines |
| `error` | `#DA1E28` | Carbon Red 60 |
| `tertiary` | `#198038` | Carbon Green 60 |

Alert colours (`Alert.kt`, `AlertKind`: SUCCESS, WARNING, INFO, ERROR) come from `CarbonAlert`. Each kind has a solid
colour (for icons), a container colour and an on-container colour:

| Kind | Solid | Container | On container |
| --- | --- | --- | --- |
| Success | `#24A148` | `#DEFBE6` | `#0E6027` |
| Warning | `#F1C21B` | `#FCF4D6` | `#161616` |
| Info | `#0043CE` | `#EDF5FF` | `#0043CE` |
| Error | `#DA1E28` | `#FFF1F1` | `#A2191F` |

App code maps activity states to alert kinds in `stateAlert(state)` (Completed to Success, Missed and Skipped to Error,
Pending to Info, Excused to Warning). Missing or not-applicable states use the neutral roles.

State icon colours (`stateTint`, owner decision 22 Nov 2026): Completed green (`SuccessSolid`), Pending yellow
(`WarningSolid`, `#F1C21B`), Excused amber (`WarningIcon`, `#8E6A00`), and Missed, Skipped, N/A, Upcoming or no record
neutral grey. Pending yellow is about 1.6:1 on white, below the 3:1 used for icons elsewhere; it is the owner's choice
and is not a contrast pass. Excused amber and pending yellow are close in hue; this is open (section 9).
`AlertKind.icon()` (used by the chip and alert helpers) keeps the 3:1 rule: Warning there is `WarningIcon`.
Inside an alert chip, the icon uses the on-container colour, which keeps the text contrast in the chip.
The state word is not shown under a state icon; it is the icon's accessible name only.

App code uses the roles only, for example `MaterialTheme.colorScheme.primary`, `surfaceContainer`, `onSurfaceVariant`.

Contrast: `ColorContractTest` checks WCAG AA for the text pairs of the Carbon scheme (4.5:1), alert text on its
container (4.5:1), and alert solid colours on white for graphics (3:1). All pass.

Surfaces (`Patterns.kt`): `glassSurface` gives a translucent surface (alpha `Glass.Alpha` = 0.9), a `Elevation.Dock` soft
shadow and a hairline outline. It does not blur the content behind it. `selectedFill` gives a clipped filled background
for the selected dock item.

The launcher and notification artwork (`ic_brand_foreground`, `palette_tokens.xml`) still use the earlier board colours.
This is open (see section 9).

### 3.6 Typography

Fonts (in `designsystem/src/main/res/font/`):
- Baloo 2 variable (weights 400 to 700), the Latin text face.
- Noto Sans Kannada and Noto Sans Devanagari (regular and semibold), selected by the script of the text (`ScriptFonts`).

Type scale (`dvijaTypography`, sizes in sp, line heights in sp):

| Style | Size / line | Weight |
| --- | --- | --- |
| displayLarge | 57 / 64 | Normal |
| displayMedium | 45 / 52 | Normal |
| displaySmall | 36 / 44 | Normal |
| headlineLarge | 32 / 40 | Normal |
| headlineMedium | 28 / 36 | Normal |
| headlineSmall | 24 / 32 | Normal |
| titleLarge | 22 / 28 | Normal |
| titleMedium | 16 / 24 | Medium |
| titleSmall | 14 / 20 | Medium |
| bodyLarge | 16 / 24 | Normal |
| bodyMedium | 14 / 20 | Normal |
| bodySmall | 12 / 16 | Normal |
| labelLarge | 14 / 20 | Medium |
| labelMedium | 12 / 16 | Medium |
| labelSmall | 11 / 16 | Medium |

Text is written with `DvijaText`, which applies the script font. Text sizes are never shrunk to fit.

### 3.7 Icons (Material Symbols, vector drawables)

Icon drawables in `dvija/src/main/res/drawable/` (names keep the `ic_` prefix):

| Drawable | Symbol | Used for |
| --- | --- | --- |
| `ic_dashboard` | dashboard | Bottom bar: Dashboard |
| `ic_sun` | sun | Bottom bar: Nitya |
| `ic_japa_eda` | (japa) | Bottom bar: Japa |
| `ic_nav_calendar` | calendar | Bottom bar: Progress |
| `ic_nav_library` | library | Bottom bar: Resources |
| `ic_nav_settings` | settings | Top bar: Settings |
| `ic_wb_twilight` | sunrise | Pratah; Sandhya section |
| `ic_wb_sunny` | sun | Madhyahna |
| `ic_nights_stay` | evening crescent | Sayam |
| `ic_nightlight` | night | Ratri (not shown on a card yet) |
| `ic_temple_hindu` | temple | Deva Puja |
| `ic_self_improvement` | meditation | Gayatri Japa |
| `ic_spa` | lotus | Nama Japa |
| `ic_menu_book` | book | Svadhyaya; Settings: about |
| `ic_music_note` | music | Stotra |
| `ic_local_fire_department` | flame | Streak |
| `ic_home` | home | Grihastha; household |
| `ic_person` | person | Brahmachari; Settings: ashrama |
| `ic_today` | calendar day | Week list; Settings: activities |
| `ic_schedule` | clock | Pending state; Today card |
| `ic_check` | check | Done and Mark complete buttons |
| `ic_check_circle` | check in circle | Not used since 22 Nov 2026 (Completed has no icon). Kept in the project, not referenced. |
| `ic_block` | block | N/A state |
| `ic_undo` | undo | Undo buttons |
| `ic_close` | close (outlined) | Missed and Skipped state icon. Path entered from the symbol's standard geometry; check it against `symbols/web/close` in google/material-design-icons. |
| `ic_event_busy` | event busy | Excused state icon, and the Excuse button |
| `ic_today` | calendar day | Upcoming state icon, Week list, Settings: activities |
| `ic_event_busy` | event busy | Excuse button |
| `ic_add` | add | Count and minute buttons |
| `ic_done_all`, `ic_exposure_plus_1` | | Not used yet |
| `ic_library_books` | books | Settings: backup |
| `ic_wb_sunny`, `ic_brand_foreground`, `ic_stat_madhva_dvija` | | Brand and notification artwork |

## 4. Components

### 4.1 Design system (`designsystem`)

| Component | Parameters | Notes |
| --- | --- | --- |
| `DvijaText` | text, modifier, style, color, textAlign, maxLines | Applies the script font. Use for all text. |
| `Pictogram` | icon, size (default `Size.IconAction`), tint, description | Decorative unless a description is given. |
| `SectionTitle` | icon, title, modifier | Icon at `Size.IconInline` and title in `titleSmall`, primary colour. |
| `FilledItemIcon` | icon, description, onClick, testTag, modifier | Primary action. 48 dp target, 24 dp icon, 8 dp corner. |
| `OutlinedItemIcon` | icon, description, onClick, testTag, modifier | Secondary action. 48 dp target, 24 dp icon, 8 dp corner. |
| `FloatingDock` | items (`DockItem`: label, icon, selected, onClick), modifier | Floating translucent bottom navigation, 64 dp high, 8 dp corners, role Tab. |
| `AlertKind`, `solid()`, `container()`, `onContainer()` | `Alert.kt` | Status colours from `CarbonAlert`. |
| `glassSurface`, `selectedFill` | `Patterns.kt` | The only place clip, shadow and alpha are written. |
| `Color.kt`, `Theme.kt` | `MadhvaDvijaTheme(content)`, `CarbonLight`, `DvijaShapes` | Single light theme entry point. |
| `SegmentedRing(segments, track, modifier)` | `Patterns.kt` | A circle split into equal horizontal bands, one colour per band, top to bottom. The bands are separated by a `Border.Emphasis` gap in the card colour (`gap`), clipped to the circle, with a hairline `track` edge. Draws shapes, so it lives in the exempt pattern file. Used by the weekly rings (empty bands `surfaceContainerHigh`, edge `outlineVariant`, gap `surfaceContainer`). |
| `Type.kt` | `ScriptFonts`, `dvijaTypography(family)` | Fonts and type scale. |
| `Tokens.kt` | `Space`, `Size`, `Radius`, `Border` | See section 3. |

### 4.2 App mappings (`dvija/ui/components/Pictograms.kt`)

| Function | Maps | Notes |
| --- | --- | --- |
| `periodPictogram(period)` | Ritual period to icon | Pratah sunrise, Madhyahna sun, Sayam crescent, Ratri night, Anytime clock. |
| `stateIcon(state)` | Activity state to icon, or null | N/A block, Missed close, Excused event busy, Upcoming calendar day. Completed, Pending and Skipped have no icon (owner decision, 22 Nov 2026): they show by colour only, and `StateGlyph` keeps an empty space with the state name as its accessible name. |
| `stateAlert(state)` | Activity state to alert kind (chip containers) | Completed success, Pending and Excused warning; Missed, Skipped, N/A and Upcoming have no alert (grey). |
| `stateTint(state, neutral)` | State to icon colour | Completed green, Pending yellow, Excused amber, otherwise `neutral` (grey). Used by period pictograms, activity icons and state icons. |
| `stateLabelRes(state)` | Activity state to word | The accessible name of the state icon. |
| `StateGlyph(state, tint, modifier)` | Icon, or an empty space | Icon at `Size.IconInline` in the colour passed in. Where a state has no icon, an empty space of the same size with the state name as its accessible name. |

### 4.3 Screen-level components (private to their screens)

These are implemented in the screens and use tokens. They are candidates to move into the design system (section 9).

| Component | Screen | Structure |
| --- | --- | --- |
| `SectionCard(title, icon, modifier, content)` | Design system; used by Dashboard, Nityanushthana, Pathana | Card, `surfaceContainer`, 8 dp corner, 1 dp outline, `Space.S16` padding, `SectionTitle`. Replaces the earlier duplicate `DashCard`. |
| `StateChip(state)` | Removed (22 Nov 2026) | Was the coloured bar under each period on the dashboard. Removed on owner request; the period icon carries the state colour and the state is spoken through the chip's description. |
| `PeriodChip(period, state)` | Dashboard | Period pictogram in the state colour, and the period name. No bar. The description reads the period and its state. |
| `TodayCard`, `Streak`, `GayatriCard`, `NamaJapaCard`, `Week`, `TodayPeriods` | Dashboard | Dashboard cards (sections 5.1). |
| `ToggleRow(label, state, onToggle, testTag, icon)` | Nityanushthana, Pathana | Row: pictogram (optional), label and state glyph, then a filled check or outlined undo button. |
| `CountIcon(amount)`, `MinuteIcon(minutes)` | Pathana | Outlined add icon with the amount beneath. |
| `DayRow`, `PeriodCell` | Progress | Day card with three period cells; each cell has its pictogram, state and buttons. |
| `AshramaCard` | Onboarding | Selectable card: icon, title and description; border 2 dp when selected. |
| `OptionRow`, `ActivityRow`, `ReviewRow`, `Heading` | Onboarding | Radio and switch rows, headings. |
| `Toggle`, `GoalField`, `Section` | Settings | Switch row (48 dp), outlined text field (8 dp), section with `SectionTitle`. |

## 5. Current implementation by screen

### 5.1 Dashboard (portrait)
Order: header (date, ashrama, current period); a streak card with current and best side by side ("Sandhyavandana streak");
"Sandhyavandana today" with three period chips; "Sandhyavandana this week" (seven day rings, each in three horizontal bands: Pratah top, Madhyahna middle, Sayam bottom; the legend text says so); "Japa goal" (Gayatri and Nama Japa side by side, showing the goal when one is set); "Today" (next item and the day's rows).
Streak: current is the run up to today; best is the longest run since the routine started (`DashboardLogic.longestStreak`, over the full history from the routine start, not just the week).
Pictograms: section titles, period chips, streak flame. Shortcut buttons were removed on 21 Nov.

### 5.2 Nityanushthana
Sandhya card (three periods, each with a pictogram, state glyph and a filled check), Deva Puja card, household card when
enabled. Notice text at the top.

### 5.3 Pathana and Japa
Gayatri and Nama Japa cards: count, goal, +1, +10, +108 outlined add icons, and "Mark complete". Svadhyaya and Stotra
cards: minutes logged, +5, +10, +15 minute icons, and completion.

### 5.4 Progress
Summary line "Days complete: X of 30", then 30 day cards, newest first. Each card has the date, the day's state glyph and
three period cells (pictogram, state, and undo or check and excuse buttons where editable).

### 5.5 Resources
Empty state: title and body text. No pictogram (removed).

### 5.6 Settings
Sections with titles and pictograms: Ashrama (two outlined buttons), Daily activities (five switches), household switches
(Grihastha only), Personal goals (two outlined text fields), Reminders (one switch), Backup (two outlined buttons;
confirmation dialog), About and privacy (text). Dialogs use 8 dp corners. The theme section was removed (single theme).

### 5.7 Onboarding
Seven steps: welcome; ashrama cards (pictogram, 2 dp border when selected); paddhati options; activities switches;
preferences (reminders switch, goal field); review (edit buttons); finish. Bottom actions: Back (outlined), Skip (text),
Continue or Finish (filled). Buttons are 48 dp high with 8 dp corners.

### 5.8 Shell
Top bar: screen title and settings icon (Material top bar). Floating dock: five items (Dashboard, Nitya, Japa, Progress,
Resources) with short labels, placed over the content with a translucent glass surface. Screens reserve
`Size.DockClearance` (96 dp) at the bottom so the last row stays above the dock.

## 6. Exceptions (Material defaults kept)

- Top bar: the bar height and shape are Material component defaults. The icon and the settings touch target are set from `Size`.
- Floating dock: the selected item uses an 8 dp clipped fill (`selectedFill`), not a Material pill indicator. The dock's own shape is 8 dp.
- Switches, radio buttons and checkboxes: Material component sizes and circular shapes (no size or shape parameter used).
- Onboarding progress bar: Material linear indicator.

## 7. Changes in this pass (21 Nov 2026)

Carbon redesign (latest):
- Single light IBM Carbon theme (`CarbonLight`), IBM Blue accent. Dark mode, `ThemeMode` and the Settings theme section removed.
- Carbon alert colours (`AlertKind`) used for activity state chips and icons.
- Floating translucent dock (`FloatingDock`) replaces the bottom navigation bar. Glass surface and hairline outline (`glassSurface`); no background blur.
- `SectionCard` replaces the duplicate `DashCard`.

- Created `designsystem` module. Moved theme, colours, type, fonts, text, icon buttons and pictogram components into it.
- Added `Tokens.kt` (`Space`, `Size`, `Radius`, `Border`). Removed the older `Dimens` object.
- Replaced every raw dp value in the app with a token. Values moved to the nearest scale step: 3 dp to 4 dp, and 1 dp
  borders to `Border.Hairline`; 2 dp border to `Border.Emphasis`; 128 dp to `Size.StateChipWidth`; 48 dp to
  `Size.TouchTarget`; 720 dp to `Size.ContentMaxWidth`.
- Removed the icons on the Progress summary line and the Resources empty state, and the dashboard current-period icon.
- Added `NoRawValuesTest`, which enforces the rules in section 1.

## 8. Checks

- `:dvija:testDebugUnitTest` (21 Nov 2026, Carbon pass): 49 tests in 9 suites, 0 failures, including `NoRawValuesTest` (strict rule) and `ColorContractTest`. The first Carbon build failed on an experimental-API opt-in in `AppRoot.kt`; fixed with `@OptIn(ExperimentalMaterial3Api::class)`.
- Panchanga card (22 Nov 2026 session, owner decision): a Panchanga card at the end of the dashboard shows today's Tithi (with paksha), Nakshatra, Vara and Masa from the Sri Raghavendra Swami Matha (Mantralaya) daily page. It is the only network use: the app now has the INTERNET permission, the fetch sends only the date, and it runs once per local day on a background thread, separately from the practice data. No retry until the next day. The other nine mutts are not shown. `PanchangaParserTest` (4 tests) covers the parser; `:dvija:testDebugUnitTest`: 61 pass, 0 failures; token scan 0 violations. Device: the live page answered and the card showed today's values, no fatal exceptions.
- Bar removed (22 Nov 2026 session): the coloured bar under each period on the dashboard's today card is gone (`StateChip` deleted). `:dvija:testDebugUnitTest`: 57 pass; token scan 0 violations. Device: bars gone, icons and rings keep their colours.
- Ring finish (22 Nov 2026 session): gaps between bands are 2 dp in the card colour instead of grey hairlines; empty bands are lighter; the edge is a lighter outline. `:dvija:testDebugUnitTest`: 57 pass; token scan 0 violations. Device: checked on the dashboard.
- Weekly rings and icons (22 Nov 2026 session): the ring is split into three horizontal bands (Pratah top, Madhyahna middle, Sayam bottom) instead of wedges. Completed, Pending and Skipped have no state icon. `:dvija:testDebugUnitTest`: 57 pass, 0 failures; token scan 0 violations. Device: bands and colours seen on the dashboard; the Today chips show colour only for Completed and Pending.
- State colours (22 Nov 2026 session): Completed green, Pending yellow, Missed and Skipped grey (were red). `StateColourTest` covers the mapping. The visible state word under state icons was removed from the Progress period cells (the "Not tracked" line); the period names stay. `:dvija:testDebugUnitTest`: 57 pass, 0 failures; token scan 0 violations. Device: pending yellow and completed green seen on the dashboard.
- Dashboard order and cards (22 Nov 2026 session): streak card (current and best), today, weekly rings, Japa goal card, remaining today. Best streak uses the full history. The Japa goal card shows the profile's goal when set. `:dvija:testDebugUnitTest`: 53 pass, 0 failures; token scan 0 violations. Device: layout checked; the streak values are 0 because the routine started today, so a non-zero streak was not seen on the device.
- Weekly rings (22 Nov 2026 session): each day is a ring of three parts (Pratah, Madhyahna, Sayam), coloured by the period state through `stateTint`. Missing periods are shown by `DashboardLogic.periodDisplayState`: before the routine NOT_APPLICABLE, future NOT_DUE, today PENDING, past MISSED. `DashboardLogicTest` covers the rule. `:dvija:testDebugUnitTest`: 51 pass, 0 failures; token scan 0 violations. Device (test profile): today's Pratah marked done shows green, the other two parts blue; empty days grey. Past red and amber parts were not seen on the device (the routine started today).
- State icon pass (22 Nov 2026 session): `:dvija:testDebugUnitTest` 49 pass, 0 failures; `ColorContractTest` now checks the icon colour of all four alerts, Warning included, at 3:1 on white. Device: Dashboard, Progress and Nityanushthana show the state colours (Pending blue, N/A neutral); no fatal exceptions. Missed, Excused and Upcoming icons not seen on the device.
- Strict scan of the Kotlin UI and design system sources (scratch script `scan.ps1`, same exemptions as `NoRawValuesTest`): 0 violations.
- Device (portrait, one connected phone): dashboard renders with the Carbon light theme, the IBM Blue accent and the floating dock; no fatal exceptions in logcat. Dark mode and the theme switch no longer exist.
- Audit passes (21 Nov 2026):
  - Pass 1: strict scan of UI and design system code. 24 violations found (weights, line limits, numbers in UI logic, and a border expression). All fixed.
  - Pass 2: manual review. XML drawables had raw sizes and colours (104 hits, of which 91 were tokenized and 13 are artwork path data). Top and bottom bar icons and buttons used Material defaults; now set from `Size`. Brand colours moved from the app to the design system.
  - Pass 3: full rerun. Scanner reports 0; build and 48 unit tests pass; a planted violation is caught; device dashboard and Progress render correctly.
- Not rerun: instrumented tests (no data code changed in this pass; they were 7 passing on 21 Nov).

## 9. Completed and open items

Completed (21 Nov 2026):
- `SectionCard` (design system) replaces the two duplicate card components of the dashboard and the practice screens.
- Unused strings (nine) and icons (three) removed; the build confirms nothing referenced them.
- OFL licence texts for Noto Sans Kannada and Devanagari added to the licences folder, with their copyright lines.
- Device checks: the ashrama change dialog (cancel leaves the setting unchanged), and the Gayatri +1 count (count goes to 1).

Open (needs a decision or a source from the owner):
1. Recolour the launcher and notification artwork to the earth palette, or keep the board colours as a separate brand mark.
2. Kannada strings and a native review. Not started, because the wording needs a reviewer.
3. Decide whether the navigation indicator and top bar button should be pills or 8 dp rounded rectangles.
4. Ritual guides and Resources content, which need verified references.
5. Spec section 2 still says landscape-first; update it and `AGENTS.md` when confirmed.
6. Done: the spec's offline wording (section 2) and the README now name the Panchanga card as the one network use. `dvija/src/main/assets/licenses/NOTICE.txt` has no offline claim, so it needs no change.
7. Other mutts' Panchanga: Udupi and other mutt sources have no verified live feed. Shown only when a source is verified.