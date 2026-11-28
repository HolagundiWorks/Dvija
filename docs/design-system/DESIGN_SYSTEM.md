# Dwija design system

A design system for this app only. Every visual value comes from a token, and the app uses the tokens and components
listed here.

## 1. Rules

1. The app (`dvija`) uses tokens and components only. No raw `dp` or `sp` values, colour literals, corner shapes,
   border widths, typography or numbers in UI code.
2. Values are defined once, in the `designsystem` module. Adding a value means adding a token there, documenting it in
   this file, and then using it.
3. Colours are used through theme roles (`MaterialTheme.colorScheme.*`), never through hex values. XML resources (the
   home-screen widgets, drawables) use the colour and size tokens in `tokens_*.xml`.
4. Icons are Google Material Symbols (Outlined), converted to vector drawables. Attribution is in
   `dvija/src/main/assets/licenses/` (Apache License 2.0).
5. Enforcement: `dvija/src/test/.../design/NoRawValuesTest.kt` scans the app and design system source, and the XML
   resources, and fails on any value outside the tokens. It also fails if it finds no files to scan.

## 2. Modules

| Module | Contents |
| --- | --- |
| `designsystem` (Android library, namespace `com.hcworks.madhvadvija.designsystem`) | Tokens (`Tokens.kt`), colours and roles (`Color.kt`), type scale and fonts (`Type.kt`), theme (`Theme.kt`), text (`DvijaText.kt`), pictograms and section titles (`Pictogram.kt`), icon buttons (`IconButtons.kt`), section card (`Cards.kt`), fonts in `res/font/`, XML tokens in `res/values/tokens_*.xml` and `res/values-night/tokens_colors.xml`. |
| `dvija` (app) | Screens, navigation, view models, data, widgets, and app-specific components in `ui/components/` (see section 4.2). App icons are in `dvija/src/main/res/drawable/`. |

## 3. Tokens

### 3.1 Space (`Space`, dp)

| Token | Value | Used for |
| --- | --- | --- |
| `Space.S2` | 2 | Hairline gaps, row padding in the dashboard Today list |
| `Space.S4` | 4 | Small gaps, week row padding, chip rows, above progress bars |
| `Space.S6` | 6 | Chip and item padding |
| `Space.S8` | 8 | Default gap between controls and labels |
| `Space.S10` | 10 | Gap below a card title |
| `Space.S12` | 12 | Gap between cards and sections |
| `Space.S16` | 16 | Card inner padding; screen side margin |
| `Space.S20` | 20 | Section spacing (onboarding, Settings) |
| `Space.S24` | 24 | Count and minute button row spacing |
| `Space.S32` | 32 | Reserved (not used yet) |

### 3.2 Size (`Size`, dp)

| Token | Value | Used for |
| --- | --- | --- |
| `Size.IconInline` | 20 | Pictograms beside text: section titles, period chips, row icons, state icons, streak flame |
| `Size.IconAction` | 24 | Icons inside buttons, bottom bar, top bar, item action icons, default `Pictogram` size |
| `Size.TouchTarget` | 48 | Smallest tappable area: item icon buttons, buttons and rows |
| `Size.StateChipWidth` | 128 | Width of each day's state chip in the week list |
| `Size.ContentMaxWidth` | 720 | Maximum width of text-heavy content (reserved for large screens) |

### 3.3 Radius, Border, Grid, Lines

| Token | Value | Used for |
| --- | --- | --- |
| `Radius.Corner` | 8 dp | Reference value |
| `Radius.Shape` | 8 dp | Every button, item icon button, card, chip, text field and dialog |
| `Border.Hairline` | 1 dp | Card outlines, unselected ashrama card |
| `Border.Emphasis` | 2 dp | Selected ashrama card |
| `Grid.Equal` | 1 (weight) | Equal share of a row |
| `Grid.Wide` | 2 (weight) | Value column beside a label (panchanga fields) |
| `Lines.Single` | 1 | Single-line labels (`maxLines`) |

The theme's Material shapes (`extraSmall` to `extraLarge`) are also 8 dp.

### 3.4 XML tokens

- Sizes (`designsystem/src/main/res/values/tokens_dimens.xml`): `icon_action`, `radius_corner`, `brand_mark`, and the
  widget sizes `widget_padding`, `widget_gap`, `widget_compact_min_width`, `widget_compact_min_height`,
  `widget_wide_min_width`, `widget_wide_min_height`, `widget_text_value`, `widget_text_label`, `widget_text_period`.
- Colours (`tokens_colors.xml`): the brand colours (`brand_*`), `icon_fill`, and the widget colours `widget_surface`,
  `widget_on_surface`, `widget_on_surface_variant`, `widget_primary`, with dark values in `values-night/tokens_colors.xml`.
  The widget colours are the same hex values as the theme roles surfaceContainer, onSurface, onSurfaceVariant and primary.

### 3.5 Colour

Colours are defined in `designsystem/.../Color.kt`. The earth palette:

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

Each theme sets the full Material 3 role set. Contrast: `ColorContractTest` checks WCAG AA (4.5:1) for 11 text pairs in
each theme. Theme choice: `ThemeMode` (SYSTEM, LIGHT or DARK), stored in the profile and set in Settings.

The launcher and notification artwork (`ic_brand_foreground`, `ic_stat_dwija`, `tokens_colors.xml` `brand_*`) use the
earlier board colours (burnt orange, amber, ivory, ink) as the brand mark.

### 3.6 Typography

Fonts (in `designsystem/src/main/res/font/`): Baloo 2 variable (weights 400 to 700) for Latin text; Noto Sans Kannada and
Noto Sans Devanagari (regular and semibold), selected by the script of the text (`ScriptFonts`). Licences are in
`dvija/src/main/assets/licenses/` with the full OFL 1.1 text for each family.

Type scale (`dvijaTypography`, sp): displayLarge 57/64, displayMedium 45/52, displaySmall 36/44, headlineLarge 32/40,
headlineMedium 28/36, headlineSmall 24/32, titleLarge 22/28, titleMedium 16/24 (medium), titleSmall 14/20 (medium),
bodyLarge 16/24, bodyMedium 14/20, bodySmall 12/16, labelLarge 14/20 (medium), labelMedium 12/16 (medium), labelSmall
11/16 (medium). Text is written with `DvijaText`, which applies the script font. Text sizes are never shrunk to fit.

The home-screen widgets use the system font (RemoteViews cannot use the variable font on API 25).

### 3.7 Icons (Material Symbols, vector drawables)

| Drawable | Used for |
| --- | --- |
| `ic_dashboard`, `ic_sun`, `ic_japa_eda`, `ic_nav_calendar`, `ic_nav_library` | Bottom bar: Dashboard, Nitya, Japa, Progress, Resources |
| `ic_nav_settings` | Top bar: Settings |
| `ic_wb_twilight`, `ic_wb_sunny`, `ic_nights_stay`, `ic_nightlight` | Pratah (and the Sandhya section), Madhyahna, Sayam, Ratri |
| `ic_temple_hindu` | Deva Puja |
| `ic_self_improvement`, `ic_spa` | Gayatri Japa; Nama Japa |
| `ic_menu_book`, `ic_music_note` | Svadhyaya (and Settings: about); Stotra |
| `ic_local_fire_department` | Streak |
| `ic_home`, `ic_person` | Grihastha and household; Brahmachari and Settings: ashrama |
| `ic_today` | Week list; Settings: activities; Panchanga |
| `ic_schedule`, `ic_check_circle`, `ic_block` | Pending, Completed, N/A states |
| `ic_check`, `ic_undo`, `ic_event_busy`, `ic_add` | Mark done; Undo and remove excuse; Excuse; count and minute buttons |
| `ic_library_books` | Settings: backup |
| `ic_brand_foreground`, `ic_stat_dwija` | Launcher foreground and notification icon (generated by `docs/split/brand/gen_brand.py`) |
| `widget_background` | Home-screen widget background (XML shape with tokens) |

## 4. Components

### 4.1 Design system (`designsystem`)

| Component | Parameters | Notes |
| --- | --- | --- |
| `DvijaText` | text, modifier, style, color, textAlign, maxLines | Applies the script font. Use for all text. |
| `Pictogram` | icon, size (default `Size.IconAction`), tint, description | Decorative unless a description is given. |
| `SectionTitle` | icon, title, modifier | Icon at `Size.IconInline` and title in `titleSmall`, primary colour. |
| `DvijaCard` | title, modifier (default full width), icon, content | Section card: surfaceContainer, 8 dp corner, hairline outline, 16 dp padding, title or `SectionTitle`. Used on every screen with cards. |
| `FilledItemIcon` | icon, description, onClick, testTag, modifier | Primary item action. 48 dp target, 24 dp icon, 8 dp corner. |
| `OutlinedItemIcon` | icon, description, onClick, testTag, modifier | Secondary item action. 48 dp target, 24 dp icon, 8 dp corner. |
| `DwijaTheme(mode)` | `LightColors`, `DarkColors`, `DvijaShapes`, `ThemeMode` | Theme entry point (`Theme.kt`, `Color.kt`). |
| `ScriptFonts`, `dvijaTypography(family)` | | Fonts and type scale (`Type.kt`). |
| `Space`, `Size`, `Radius`, `Border`, `Grid`, `Lines` | | Tokens (`Tokens.kt`), section 3. |

### 4.2 App components (`dvija/ui/components/`)

| Component | Notes |
| --- | --- |
| `periodPictogram`, `stateIcon`, `stateLabelRes`, `StateGlyph` (`Pictograms.kt`) | Ritual period and activity state to icon and word. Completed, Pending and N/A have icons; Missed, Excused and Upcoming stay as text. |
| `JapaMilestoneProgress`, `japaGoalText` (`JapaMilestones.kt`) | Last milestone reached, next milestone with a progress bar; the daily goal as text (preset name or count). Used on the dashboard and the Japa screen. |
| `presetNameRes`, `milestoneNameRes` (`JapaLabels.kt`) | Display names for japa presets and milestones; the counts live in `domain/JapaTargets.kt`. |
| `LandscapeReader` (`ReaderOrientation.kt`) | Allows landscape while a reader screen is open. No reader screen exists yet. |

### 4.3 Screen-level components (private to their screens)

| Component | Screen | Structure |
| --- | --- | --- |
| `StateChip`, `PeriodChip`, `TodayPeriods`, `Week`, `Streak`, `JapaCard`, `TodayCard` | Dashboard | Cards and chips built on `DvijaCard` and `StateGlyph`. |
| `ToggleRow`, `CountIcon`, `MinuteIcon`, `Notice` | Nityanushthana, Pathana | Row with pictogram, label, state glyph and a check or undo button; add icons with the amount beneath. |
| `DayRow`, `PeriodCell` | Progress | Day card with three period cells. |
| `PanchangaCard`, `DayButtons`, `DayRows`, `Field` | Resources | Panchanga card: source, notice, date, previous/today/next, label and value rows. |
| `AshramaCard`, `OptionRow`, `ActivityRow`, `SwitchRow`, `ReviewRow`, `Heading` | Onboarding | Selectable cards, radio and switch rows, headings. |
| `Section`, `Toggle`, `GoalField` | Settings | Section with `SectionTitle`; switch row (48 dp); japa goal with preset chips (`FilterChip`) and a custom count field. |

## 5. Screens

- **Dashboard (portrait):** header (date, ashrama, current period); today's three Sandhya periods; streak, Gayatri and
  Nama Japa cards (daily goal and next milestone); the week as a list; today's items.
- **Nityanushthana:** notice; Sandhya card (three periods with a check each); Deva Puja; household observances when enabled.
- **Pathana and Japa:** Gayatri and Nama Japa cards with today's count, goal, +1/+10/+108, Mark complete, lifetime count and
  milestones; Svadhyaya and Stotra cards with minutes logged, +5/+10/+15 and completion.
- **Progress:** "Days complete: X of 30", then 30 day cards, newest first, with three period cells each.
- **Resources:** the date in Kannada with previous/today/next; the Sringeri panchanga card (ಶೃಂಗೇರಿ ಪಂಚಾಂಗ: source, review
  notice, masa, paksha, tithi, nakshatra, yoga, karana, sunrise, sunset); the calculated panchanga card (ದೃಗ್ಗಣಿತ ಪಂಚಾಂಗ:
  source line with the place, then paksha and the day's segments, sunrise, sunset and festival, or its not-set-up,
  loading or retry state); then the empty state for ritual references.
- **Settings:** Ashrama, Daily activities, household switches (Grihastha only), Personal goals (preset chips and custom
  count for Gayatri and Nama Japa), Reminders, Theme, Panchanga place (radio list), Backup, About and privacy. Radio rows
  are selectable as a whole (`selectable`, radio role).
- **Onboarding:** seven steps; Back (outlined), Skip (text), Continue or Finish (filled); buttons 48 dp high, 8 dp corners.
- **Shell:** top bar with the screen title and settings icon; bottom bar with five items and short labels.
- **Widgets:** compact (streak number and caption) and wide (streak plus today's three Sandhya sessions), on the widget
  colour and size tokens with an 8 dp corner.

## 6. Exceptions (Material defaults kept)

- Top bar and bottom bar heights and the bottom bar active indicator (pill); icons and the settings touch target come from `Size`.
- Switches, radio buttons and checkboxes: Material sizes and circular shapes.
- Progress bars (onboarding, japa milestones): Material linear indicators.

## 7. Open items

1. Recolour the launcher and notification artwork to the earth palette, or keep the board colours as the brand mark.
2. Kannada app strings and a native review (the panchanga labels written for the screen included).
3. Decide whether the navigation indicator and top bar button should be pills or 8 dp rounded rectangles.
