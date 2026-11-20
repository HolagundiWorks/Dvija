# Madhva Dvija: items and hierarchy (information architecture)

Status: inventory and proposal. Code changes wait for owner approval, because AGENTS.md freezes the Nitya Sandhya, Japa, Puja and User layouts and says they must not be redesigned without a design pass.

Source of truth for each row: `dvija/src/main` (manifest, `DvijaActivity`, fragments, layouts). Counts from a grep of Kotlin references.

## 1. Top level (dock)

| Item | Opens | Reached from | Notes |
| --- | --- | --- | --- |
| Dashboard (centre) | `DashboardFragment` | Home | Home screen |
| Sandhyavandana | `NityaKarmaFragment(single)` → `page_nitya_sandhya` | Dock | Standalone since 875bc4b |
| Japa | `NityaKarmaFragment(single)` → `page_japa` | Dock | Standalone since 875bc4b |
| Nitya Puja | `PujaFragment` → `page_nitya_puja` | Dock | Daily list only: 3 items |

Dock has 3 icons beside the centre button, so it is not balanced.

## 2. Dashboard (`page_dashboard`, `DashboardFragment`)

| Section | Item | Goes to |
| --- | --- | --- |
| Header | Greeting and profile meta | none (read-only) |
| Header | Settings text button | Settings (added 80d6dda) |
| Header | Badges (`item_dash_badge`) | Share/badges dialog |
| Today | Panchanga card | none |
| Today | Festival card | none |
| Daily practice | Sessions today, current/best streak | Sandhya dialog |
| Daily practice | Share progress as image | share sheet |
| Sandhyavandana weekly | Day chips | Sandhya page |
| Japa | Japa progress table | `dialog_dashboard_progress` (read-only), then Japa |
| Japa | Dashboard Japa slots | configured in Settings → Practice |
| Shortcuts | Panchanga, Japa, Grantha | Grantha has no Dvija screen (see problems) |
| Reminders | Reminder summary and add button | Settings → Reminders |

## 3. Settings (`page_dashboard_settings`, `DashboardSettingsFragment`, tabs)

| Tab | Contents | Goes to |
| --- | --- | --- |
| Practice (ಆಚರಣೆ) | Japa targets, Dashboard Japa slots, Dashboard shortcuts | `SettingsScreenBinder`, `JapaTargetsTable` |
| Reminders (ಜ್ಞಾಪನೆ) | Reminder list, add, remove | `AlarmStore`, `AlarmScheduler` |
| Data (ಆಮದು) | Encrypted practice import | `PracticeImport` |
| Profile (ಬಳಕೆದಾರ) | Button | User page |

## 4. User profile (`page_user_profile`, `UserProfileFragment`)

Practice preferences (Veda shakha, Panchanga parampara), profile fields with Edit, Japa targets view. Edit opens `ProfileRegisterActivity`.

## 5. Activities and receivers

| Item | Role |
| --- | --- |
| `DvijaActivity` | Host, dock, page switching |
| `ContentReaderActivity` | Landscape reader for texts. Opened from Sandhya, Japa, Puja and the catalogue |
| `ProfileRegisterActivity` | Profile edit |
| `AlarmAlertActivity` | Reminder alarm screen |
| `BootReceiver`, `AlarmReceiver` | Reschedule reminders; fire alarms |

## 6. Not reachable in Dvija

No Kotlin reference was found for these. Treat them as dead code unless you say otherwise.

- Fragments: `UiSettingsFragment`, `LegalSettingsFragment`, `ReaderFragment`, `RangavalliFragment`, `NaivedyaFragment`, `CatalogueListFragment`
- Layouts with no code reference: `page_rangavalli`, `page_naivedya`, `page_settings_legal`, `page_settings_tabs` (old settings host), `page_shell_hub`, `page_section_browse`, `page_profile_backup`, `page_catalogue_list`, `page_song_library`, `page_grantha_tabs`, `frozen_launcher`, `frozen_panchanga`, `item_hub_child`, `item_rangavalli`
- Nitya Parayana (`NityaParayanaBinder`, `page_nitya_parayana`): was a tab, now has no entry point

## 7. Problems in the current hierarchy

1. **Grantha shortcut points at nothing.** Dashboard shortcuts include Grantha, which Dvija does not have. It belongs to Madhva Nidhi.
2. **Profile is in two places.** The dashboard greeting shows it, and Settings → Profile opens it. Profile is identity, so it should live in one place.
3. **Settings is two levels deep for one action.** Settings → Profile → User page is a double hop.
4. **Nitya Parayana has no entry point.**
5. **Dock is unbalanced** (2 + centre + 1).
6. **Dead screens.** About 20 files and layouts from the shared Nidhi source are unused in Dvija. Removing them shrinks the app and avoids confusion.

## 8. Proposed hierarchy

```
Dvija
├─ Dock: Sandhyavandana · Japa · [Dashboard] · Nitya Puja (daily only)
├─ Dashboard
│  ├─ Settings ──► Practice · Reminders · Data · Profile
│  ├─ Today (Panchanga, festival)
│  ├─ Practice summary (streaks, share)
│  ├─ Sandhyavandana week ──► Sandhyavandana
│  └─ Japa progress ──► Japa
├─ Sandhyavandana (time of day, reader, skip/complete)
├─ Japa (mantra, counting, targets)
├─ Nitya Puja (3 daily items → reader)
└─ Profile (inside Settings, as one tab, not a separate hop)
```

## 9. Decisions needed

1. Parayana: move to Nitya Puja, move to Madhva Nidhi, or remove?
2. Profile: embed the User page content inside the Settings Profile tab (removes a hop), or keep it as its own page?
3. Grantha shortcut: remove it, or replace it with a Madhva Nidhi link?
4. Dock: add Settings back so the bar is balanced, or accept 2 + centre + 1?
5. Dead code (section 6): delete now, or keep?

## 10. Applied (owner approved the hierarchy; defaults chosen for the open decisions)

1. Parayana: no entry point in Dvija. Its code stays for now (decision 5).
2. Profile: the User page is embedded as the Settings → Profile tab (child fragment, loaded on first open). The separate Profile button is removed, so Profile is one hop from the dashboard.
3. Grantha: removed from the dashboard shortcuts and from the progress dialog. Dashboard shortcuts now open only Dvija screens: Sandhyavandana, Japa, Nitya Puja (defaults; saved shortcuts with removed ids fall back to these).
4. Dock: unchanged, Sandhyavandana · Japa | Dashboard | Nitya Puja.
5. Unused code (section 6): not deleted yet. Deleting it is a separate step for you to approve.

Verified on device: Settings → Profile tab shows the User page; dashboard renders; logcat has no fatal errors.
Built: `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` passed.

## 11. Unused code deleted (owner approved)

Removed after a grep found no references (Kotlin, layouts, or runtime name lookups):
- Fragments: `UiSettingsFragment`, `LegalSettingsFragment`, `ReaderFragment`, `CatalogueListFragment`, `FrozenPanchangaBinder`
- Layouts: `page_rangavalli`, `page_naivedya`, `page_settings_legal`, `page_settings_tabs`, `page_shell_hub`, `page_section_browse`, `page_profile_backup`, `page_catalogue_list`, `page_song_library`, `page_grantha_tabs`, `frozen_launcher`, `frozen_panchanga`, `item_hub_child`, `item_rangavalli`

Kept on purpose: `RangavalliFragment` and `NaivedyaFragment` were listed in section 6 but have no files in Dvija, so nothing was removed for them. Nitya Parayana (`NityaParayanaBinder`, `page_nitya_parayana`, the `nitya` route) is still wired in; it has no menu entry and can be removed in a later step.

Verified: `:dvija:assembleDebug` and `:dvija:testDebugUnitTest` passed; installed; dock smoke test (Sandhyavandana, Puja, Dashboard) with no fatal errors in logcat.
