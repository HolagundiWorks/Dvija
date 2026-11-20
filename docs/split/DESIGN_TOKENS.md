# Madhva Dvija design tokens

Status: complete for colour, spacing, shape, size and motion. Typography sizes are complete; font families are not (see Open items).
Source files live in `dvija/src/main/res/values` and `values-night`. Code must not carry hex values or raw dp or sp numbers. It reads these tokens.

## 1. Brand palette (`values/palette_tokens.xml`, `brand_*`)

From the brand identity board (the owner's reference, which replaces the bundle palette).

| Token | Hex | Role |
| --- | --- | --- |
| brand_burnt_orange | #8C2F06 | Light-theme primary; launcher background |
| brand_amber_orange | #F59E0B | Dark-theme primary |
| brand_ivory | #FFF8E8 | On-primary (light); petals in the launcher |
| brand_ink | #211713 | On-primary (dark) |

## 2. Colour roles (`values/m3_colors.xml`, `values-night/m3_colors.xml`)

Light and dark define the same 35 roles (`md_theme_*`). The `TokenContractTest` checks this.

| Role | Light | Dark |
| --- | --- | --- |
| primary | #8C2F06 | #F59E0B |
| onPrimary | #FFF8E8 | #211713 |
| primaryContainer | #F6E1D3 | #4A2A08 |
| onPrimaryContainer | #3A1203 | #FFE3B0 |
| background / surface | #FFFFFF | #000000 |
| onSurface | #000000 | #FFFFFF |
| surfaceContainer | #F5F5F5 | #1E1E1E |
| surfaceContainerHigh | #EEEEEE | #2C2C2C |
| onSurfaceVariant | #616161 | #BDBDBD |
| outline / outlineVariant | #9E9E9E / #E0E0E0 | #757575 / #3A3A3A |
| error / onError | #B3261E / #FFFFFF | #F2B8B5 / #601410 |
| hover (ripple) | #1F8C2F06 | #29F59E0B |
| inversePrimary | #F59E0B | #8C2F06 |

Neutrals are white, black and grey (AGENTS.md). Warm tones are used only for the accent and its containers.

Status and text helpers (`values/md_colors.xml`): `md_support_success`, `md_support_error`, `md_text_disabled`, `md_border_strong`. Each theme has its own value.

## 3. Semantic and component tokens

- `tokens_semantic.xml`: `ds_text_primary`, `ds_text_secondary`, `ds_border_subtle`, `ds_interaction_accent`, `ds_interaction_hover`, `ds_bg_raised`. These point at `md_theme_*`, so they follow the theme.
- `tokens_component.xml`: button, card, dock and touch sizes, and the text-style scale (`TextAppearance.DS.*`).
- `ui_tokens.xml`: the earth tones for the desk canvas and footer.

## 4. Spacing, shape, size, elevation

| Token | Value |
| --- | --- |
| ds_space_half, _1, _2, _3, _4, _5, _6, _8, _10, _12 | 2, 4, 8, 12, 16, 20, 24, 32, 40, 48 dp |
| ds_shape_md / ds_shape_lg | 12 / 16 dp |
| ds_size_touch | 48 dp (minimum touch target) |
| ds_size_control | 56 dp |
| ds_size_icon | 24 dp |
| ds_elevation_low | 6 dp |

## 5. Typography sizes

Sizes and line heights are defined in `tokens_foundation.xml` (`ds_font_*`) and applied through `TextAppearance.DS.*` in `tokens_component.xml`. Display 57/45/36, headline 32/28/24, title 22/16/14, body 16/14/12, label 14/12/11 sp. Scripture and mantra text have their own sizes (`ds_font_scripture_*`, `ds_font_mantra_*`).

## 6. Motion

`md_motion.xml`: `md_duration_fast_01` 70 ms, `md_duration_fast_02` 110 ms.

## 7. Verification

- `dvija/src/test/.../tokens/TokenContractTest.kt` (4 tests, passing): light and dark define the same roles; every value is a hex colour; the retired accents (#FF4F18, #BA4E00, #A93408, #FF9B17 and the old containers) are absent; text pairs (onPrimary/primary, onSurface/surface, onSurfaceVariant/surfaceContainer, and others) reach WCAG AA 4.5:1 in both themes.
- No hex literal in Kotlin UI code. Checked by grep on 2026-11-20 (only the stored accent default, which is data).

## 8. Open items

- **Font families.** Anthea (logo and headings) and IBM Plex Sans (UI) are not in the repo. Until the font files and licences are provided, the app uses the system font. Sizes do not change when the family is added.
- **Symbol artwork.** The board's symbol is a raster image. The launcher uses the bundle's petal geometry in the board's colours. An SVG of the board's symbol would replace it.
- **Light theme on device.** Dvija forces the dark theme by default. The light theme is covered by the contract test but not checked on a device.
- **AGENTS.md.** It still sets the accent to `#FF4F18` and forbids warm surfaces. This file describes the approved palette and should replace those rules once the owner confirms it.
