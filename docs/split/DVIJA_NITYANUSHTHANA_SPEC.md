# Madhva Dvija: Nityanushthana design brief, gap analysis and setup specification

Status: proposal for review. No app code changed. The brief is the pasted "Madhva Dvija — App Structure, Navigation & Dashboard" document; it is marked "Illustrative data" and "Conceptual layout, not a functioning app screen".

## 1. What the brief asks for

Five primary items: Dashboard, Nityanushthana, Pathana & Japa, Progress, Resources. Settings lives in the app shell. Dashboard shows today's Sandhyas (Pratah, Madhyahna, Sayam), a weekly grid, streak, Gayatri and Nama Japa progress, and today's activities. Each ritual screen uses one pattern: guided steps, reference, text, audio, previous and next. First-time setup chooses ashrama, paddhati, and the activities to track. Shared Material 3 design library with Madhva Nidhi, separate data.

## 2. Gap against the current Dvija app

| Brief | Current Dvija | Gap |
| --- | --- | --- |
| Five menu items | Dock: Sandhyavandana · Japa · Dashboard · Nitya Puja; Settings from the dashboard button | Different set. Nityanushthana, Pathana, Progress and Resources do not exist. |
| Pratah, Madhyahna, Sayam, Ratri | Sandhyavandana has Pratah, Madhya, Sayam | Ratri is missing. Snana, Gopichandana, Mudra, Brahma Yajna, Svadhyaya, Ratri Stotra and Samarpana are not in the app. |
| Gayatri Japa with milestones | Japa with targets, daily count, sankalpa | Milestones and history are missing. The brief says the Gayatri ladder is "configure" until the target is confirmed (AGENTS.md). |
| Nama Japa | Not a separate goal | Missing |
| Weekly overview with completed, missed, pending, not applicable | Sandhyavandana weekly 0/7 with day chips | Four-state model is missing (the app has done or not done). |
| Streak = all prescribed Sandhyas done | Streak counter exists | Definition must be checked against the brief's rule. |
| Shortcuts open rituals directly | Shortcuts now open Sandhya, Japa, Puja | Largely met. |
| Ritual screen pattern (guided, reference, next) | Sandhya screen and Japa stages (Poorvanga → Count → Uttaranga) | Japa already follows a guided sequence. Sandhya does not show steps. |
| Landscape, five-column dashboard | Portrait dashboard, portrait-first shell | Conflicts with AGENTS.md ("Portrait-first; main shell is portrait; readers may use landscape"). |
| Jetpack Compose | Android Views with XML layouts and Material components | Conflicts with the current architecture. Moving to Compose is a rewrite, not a change. |
| Shared design library with Nidhi | `:designsystem` module (external DesignSystem path) used by both | Partly met. Madhva apps don't yet use the shared components (see AUDIT.md). |
| Guru / family paddhati, custom reference | Veda shakha and Panchanga parampara in User → Practice preferences | Partly met. The brief's ashrama and "activities to track" are not in the app. |
| Correct a past entry | Sandhya is per day; past-day editing is not clear | Needs checking. |
| Offline core rituals | Catalogue and texts are bundled | Largely met. |
| No gamification of religious duties | Streaks, badges and "Share progress as image" exist | Conflicts with the brief. Badges and the share card reward streaks, which the brief asks to avoid. |

## 3. Conflicts that need a decision

1. **Compose vs Views.** The brief says Jetpack Compose. The app is Views + XML. Choose: keep Views (recommended, no rewrite), or migrate.
2. **Landscape-first vs portrait-first.** AGENTS.md freezes the portrait shell. The brief wants landscape for the dashboard. Choose: keep portrait for the shell, or change AGENTS.md.
3. **Five primary items vs four in the dock.** The brief's Nityanushthana, Pathana, Progress and Resources are new top-level items. Choose: add them, or fold them under the current four.
4. **Gamification.** Badges and the share card conflict with "avoid gamifying the religious obligations". Choose: remove them, or keep them as optional.
5. **Ritual content.** The brief says not to invent ritual instructions; sources must be reviewed and tradition-specific. Current catalogue texts are the only verified source. Gopichandana, Mudra Dharana, Brahma Yajna and Ratri steps need owner-supplied, reviewed sources before they are built.
6. **Frozen contracts.** Sandhya, Japa, Puja and User layouts are frozen (AGENTS.md). Restructuring them needs a design pass.

## 4. Setup specification (for the brief's "Prepare setup specification" step)

**Screen:** first run, before the dashboard. Three questions, each can be changed later in Settings → Practice.

| Field | Choices | Stored as | Default |
| --- | --- | --- | --- |
| Ashrama | Brahmachari · Grihastha · Other/custom | `routine.ashrama` | not set; the dashboard shows only Sandhyavandana until set |
| Ritual paddhati | Not selected yet · Guru/family-prescribed · Custom verified reference | `routine.paddhati` | Not selected yet |
| Activities to track | Sandhyavandana (on by default) · Deva Puja · Japa · Svadhyaya · Stotra Pathana | `routine.track.<id>` | Sandhyavandana only |

Rules:
- Setup can be skipped. A skipped setup means Sandhyavandana only, with the existing dock.
- No ritual step is shown from a paddhati until its source is reviewed. "Custom verified reference" opens the user's own reference entry.
- Data stays on the device, encrypted with the existing `SecurePrefs` (AES-GCM), consistent with the current User profile.
- Migration: existing users keep their data; they see the setup once, after the next update.

## 5. Recommended order (from the brief, adjusted to the code)

1. Decide the conflicts in section 3. Nothing else should start before this.
2. Setup screen (section 4). Small, and it unlocks the activity list.
3. Dashboard: add Ratri and the four-state weekly model, keep Views and portrait.
4. Japa: milestones for Gayatri; separate Nama Japa goal.
5. Nityanushthana section, only for activities with reviewed sources.
6. Progress and Resources, after 1–5.

## 6. Not done in this step

- No Compose migration, no new menu items, no removal of badges or the share card. Each waits for the decisions in section 3.
- No ritual steps were written. The brief requires reviewed sources.

## 7. Autopilot run: what was implemented

Done (built, unit tests passed, verified on the phone 720x1560):
- **Setup (section 4):** first-run routine setup (ashrama, paddhati, activities to track), skippable. Stored in the settings JSON (`routine`, `routineSetupDone`, `routineSetupDate`). Can be reopened from Settings → Practice → "Daily routine". Verified: first run opens the setup; Skip saves and opens the dashboard.
- **Four weekly states:** completed, missed, pending, not applicable. Days before the routine was set up are "not applicable"; a past day without all three Sandhyas is "missed"; today is "pending"; future days are "upcoming". Each row shows a visible label. Verified: past days show "ಅನ್ವಯಿಸದು", today shows "ಬಾಕಿ".
- **No gamified obligations (section 2, "Avoid gamifying"):** badges and the share card are hidden (`SHOW_GAMIFICATION = false` in `DashboardFragment.kt`). Code is kept; set the flag to true to restore them.

Not done, and why:
- **Ratri Sandhya, Pratah Karma steps (Snana, Gopichandana, Mudra, Brahma Yajna, Svadhyaya, Ratri Stotra, Samarpana):** the brief says ritual steps need reviewed, tradition-specific sources. None are in the app and none were written here.
- **Gayatri milestones and Nama Japa goal:** AGENTS.md keeps the Gayatri ladder as "configure" until the target is confirmed. Needs the owner's target.
- **Progress page:** the brief asks for a fifth top-level item. The dock change needs a layout decision (section 3, item 3). The weekly overview already shows Sandhya history.
- **Resources:** needs verified paddhati and reference content.
- **Five-item dock, landscape dashboard, Compose:** each conflicts with an existing rule or architecture (section 3). Waiting for the owner.
- **Nityanushthana section and ritual reader steps:** depend on the sources above.
