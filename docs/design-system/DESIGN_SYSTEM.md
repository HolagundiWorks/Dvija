# Madhva Dvija design system

Status: implemented on branch `claude/lucid-allen-8wj1cz` (21 Nov 2026; called `fresh-spec` at the time). Owner direction: a separate design system for this app only,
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
| `Size.StateChipWidth` | 128 | Width of each day's state chip in the week list |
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
| `Grid.Wide` | 2 (weight) | Value column beside a label (panchanga fields) |
| `Lines.Single` | 1 | Single-line labels (`maxLines`) |

### 3.4b Domain values used by the UI

The amounts on the Japa and minute cards (`PracticeRules.COUNT_AMOUNTS`, `MINUTE_AMOUNTS`) and the progress fraction (`OnboardingRules.progressFraction`) are logic, kept outside the UI. The notification permission check is in `reminders`.

| Token | Value | Used for |
| --- | --- | --- |
| `Border.Hairline` | 1 | Card outlines, unselected ashrama card |
| `Border.Emphasis` | 2 | Selected ashrama card |

### 3.5 Colour

Colours are defined in `designsystem/.../Color.kt`. The earth palette (owner request, 21 Nov 2026):

| Name | Hex | Role use |
| --- | --- | --- |
| Moss | `#4E6B3E` | Primary (light) |
| Terracotta | `#A4532E` | Secondary (light) |
| Clay | `#7A5C3E` | Tertiary (light) |
| Oat | `#FBF7F0` | Background (light) |
| Espresso | `#2B2420` | Text on light (`onBackground`, `onSurface`) |
| Sage | `#A8C68F` | Primary (dark) |
| Peach | `#F0A27E` | Secondary (dark) |
| Sand | `#D9BF9A` | Tertiary (dark) |

Each theme sets the full Material 3 role set (`primary`, `onPrimary`, `primaryContainer`, `secondary`, `tertiary`, `error`,
`background`, `surface`, `surfaceVariant`, `surfaceContainer*`, `outline`, `outlineVariant`, and the inverse roles). App
code uses the roles only, for example `MaterialTheme.colorScheme.primary`, `surfaceContainer`, `onSurfaceVariant`.

Contrast: `ColorContractTest` checks WCAG AA (4.5:1) for 11 text pairs in each theme. All pass.

Theme choice: `ThemeMode` is SYSTEM, LIGHT or DARK, stored in the profile and set in Settings.

The launcher and notification artwork (`ic_brand_foreground`, `tokens_colors.xml`) still use the earlier board colours.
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
| `ic_check_circle` | check in circle | Completed state |
| `ic_block` | block | N/A state |
| `ic_undo` | undo | Undo buttons |
| `ic_event_busy` | event busy | Excuse button |
| `ic_add` | add | Count and minute buttons |
| `ic_done_all`, `ic_exposure_plus_1`, `ic_edit` | | Not used yet |
| `ic_library_books` | books | Settings: backup |
| `ic_brand_foreground`, `ic_stat_madhva_dvija` | | Brand and notification artwork |

### 3.8 Home-screen widgets

The streak widgets (`dvija/.../widget/`) are RemoteViews, not Compose, so their values are XML tokens:

- Dimensions: `widget_*` entries in `designsystem/src/main/res/values/tokens_dimens.xml`. They have no Kotlin
  counterpart, because they are only used by the widget layouts.
- Colours: `widget_*` entries in `tokens_colors.xml` (light) and `values-night/tokens_colors.xml` (dark). They are the
  same hex values as the theme roles in `Color.kt`: surfaceContainer, onSurface, onSurfaceVariant and primary.
- Corner radius: `@dimen/radius_corner`. Text uses the system font, not Baloo 2 (RemoteViews cannot use a variable font
  on API 25).

## 4. Components

### 4.1 Design system (`designsystem`)

| Component | Parameters | Notes |
| --- | --- | --- |
| `DvijaText` | text, modifier, style, color, textAlign, maxLines | Applies the script font. Use for all text. |
| `Pictogram` | icon, size (default `Size.IconAction`), tint, description | Decorative unless a description is given. |
| `SectionTitle` | icon, title, modifier | Icon at `Size.IconInline` and title in `titleSmall`, primary colour. |
| `FilledItemIcon` | icon, description, onClick, testTag, modifier | Primary action. 48 dp target, 24 dp icon, 8 dp corner. |
| `OutlinedItemIcon` | icon, description, onClick, testTag, modifier | Secondary action. 48 dp target, 24 dp icon, 8 dp corner. |
| `Color.kt`, `Theme.kt` | `MadhvaDvijaTheme(mode)`, `LightColors`, `DarkColors`, `DvijaShapes`, `ThemeMode` | Theme entry point. |
| `Type.kt` | `ScriptFonts`, `dvijaTypography(family)` | Fonts and type scale. |
| `Tokens.kt` | `Space`, `Size`, `Radius`, `Border` | See section 3. |

### 4.2 App mappings (`dvija/ui/components/Pictograms.kt`)

| Function | Maps | Notes |
| --- | --- | --- |
| `periodPictogram(period)` | Ritual period to icon | Pratah sunrise, Madhyahna sun, Sayam crescent, Ratri night, Anytime clock. |
| `stateIcon(state)` | Activity state to icon | Completed, Pending, N/A only. Missed, Excused and Upcoming stay as text. |
| `stateLabelRes(state)` | Activity state to word | Used as the accessible name and as the text where there is no icon. |
| `StateGlyph(state, tint, textStyle, modifier)` | Icon or word | Icon at `Size.IconInline` with the word as its description. |

### 4.3 Screen-level components (private to their screens)

These are implemented in the screens and use tokens. They are candidates to move into the design system (section 9).

| Component | Screen | Structure |
| --- | --- | --- |
| `DashCard(modifier, title, icon, content)` | Dashboard | Card, `surfaceContainer`, 8 dp corner, 1 dp outline, `Space.S16` padding, optional `SectionTitle`. |
| `DashCard(title, icon, content)` | Nityanushthana and Pathana | Same look as the dashboard card. Duplicated, to be merged. |
| `StateChip(state)` | Dashboard | Card in the state's container colour, with `StateGlyph` centred. |
| `PeriodChip(period, state)` | Dashboard | Period pictogram, label and state chip. |
| `TodayCard`, `Streak`, `GayatriCard`, `NamaJapaCard`, `Week`, `TodayPeriods` | Dashboard | Dashboard cards (sections 5.1). |
| `ToggleRow(label, state, onToggle, testTag, icon)` | Nityanushthana, Pathana | Row: pictogram (optional), label and state glyph, then a filled check or outlined undo button. |
| `CountIcon(amount)`, `MinuteIcon(minutes)` | Pathana | Outlined add icon with the amount beneath. |
| `DayRow`, `PeriodCell` | Progress | Day card with three period cells; each cell has its pictogram, state and buttons. |
| `AshramaCard` | Onboarding | Selectable card: icon, title and description; border 2 dp when selected. |
| `OptionRow`, `ActivityRow`, `ReviewRow`, `Heading` | Onboarding | Radio and switch rows, headings. |
| `Toggle`, `GoalField`, `Section` | Settings | Switch row (48 dp), outlined text field (8 dp), section with `SectionTitle`. |

## 5. Current implementation by screen

### 5.1 Dashboard (portrait)
Order: header (date, ashrama, current period); "Sandhyavandana today" with three period chips; a row of streak, Gayatri
and Nama Japa cards; "Sandhyavandana this week" (seven day rows with state chips); "Today" (next item and the day's rows).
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
(Grihastha only), Personal goals (two outlined text fields), Reminders (one switch), Theme (three radio buttons), Backup
(two outlined buttons; confirmation dialog), About and privacy (text). Dialogs use 8 dp corners.

### 5.7 Onboarding
Seven steps: welcome; ashrama cards (pictogram, 2 dp border when selected); paddhati options; activities switches;
preferences (reminders switch, goal field); review (edit buttons); finish. Bottom actions: Back (outlined), Skip (text),
Continue or Finish (filled). Buttons are 48 dp high with 8 dp corners.

### 5.8 Shell
Top bar: screen title and settings icon. Bottom bar: five items (Dashboard, Nitya, Japa, Progress, Resources) with short
labels. The bottom bar and top bar use Material defaults for their shapes (section 6).

## 6. Exceptions (Material defaults kept)

- Top bar and bottom bar: the bar heights and the indicator shape are Material component defaults. The icons and the settings touch target are set from `Size`.
- Bottom bar active indicator: pill (Material 3 fixes this shape).
- Switches, radio buttons and checkboxes: Material component sizes and circular shapes (no size or shape parameter used).
- Onboarding progress bar: Material linear indicator.

## 7. Changes in this pass (21 Nov 2026)

- Created `designsystem` module. Moved theme, colours, type, fonts, text, icon buttons and pictogram components into it.
- Added `Tokens.kt` (`Space`, `Size`, `Radius`, `Border`). Removed the older `Dimens` object.
- Replaced every raw dp value in the app with a token. Values moved to the nearest scale step: 3 dp to 4 dp, and 1 dp
  borders to `Border.Hairline`; 2 dp border to `Border.Emphasis`; 128 dp to `Size.StateChipWidth`; 48 dp to
  `Size.TouchTarget`; 720 dp to `Size.ContentMaxWidth`.
- Removed the icons on the Progress summary line and the Resources empty state, and the dashboard current-period icon.
- Added `NoRawValuesTest`, which enforces the rules in section 1.

## 8. Checks

- `:dvija:assembleDebug`, `:dvija:testDebugUnitTest`: 48 pass, including `NoRawValuesTest` (strict rule) and `ColorContractTest`.
- Audit passes (21 Nov 2026):
  - Pass 1: strict scan of UI and design system code. 24 violations found (weights, line limits, numbers in UI logic, and a border expression). All fixed.
  - Pass 2: manual review. XML drawables had raw sizes and colours (104 hits, of which 91 were tokenized and 13 are artwork path data). Top and bottom bar icons and buttons used Material defaults; now set from `Size`. Brand colours moved from the app to the design system.
  - Pass 3: full rerun. Scanner reports 0; build and 48 unit tests pass; a planted violation is caught; device dashboard and Progress render correctly.
- Not rerun: instrumented tests (no data code changed in this pass; they were 7 passing on 21 Nov).

## 9. Open items

1. Merge the duplicate `DashCard` (Dashboard and Nityanushthana or Pathana) and move it, with `ToggleRow` and
   `StateChip`, into the design system.
2. Recolour the launcher and notification artwork to the earth palette, or keep the board colours as a separate brand mark.
3. Add the OFL licence text for Noto Sans Kannada and Devanagari to the licences folder.
4. Kannada strings and a native review (not started).
5. Decide whether the navigation indicator and top bar button should be pills or 8 dp rounded rectangles.
