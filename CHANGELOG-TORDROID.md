# Tordroid-CleanYourTV changelog

Changes in this fork only, newest first. Upstream's own history is in its commits and releases.

1. Tordroid - https://tordroid.com
2. GitHub: https://github.com/1tordroid (this fork: 1tordroid/Tordroid-CleanYourTV)
3. CleanYourTV by Gathin - github.com/Gathin23/cleanyourtv - MIT licence

## Guides and scripts (2026-11-28)

Based on upstream `main` at `3de030de` (launcher 3.6).

### Added

- **Tested setup for the Xiaomi MiTV-MZTU0** (Google TV 14): the debloat list
  `examples/xiaomi-tv-a-pro-2026/debloat-tordroid.txt` and a report in `docs/devices/xiaomi-tv-a-pro-43.md`.
- **Setup and undo scripts**: `tools/tordroid-setup.ps1` and `tools/tordroid-undo.ps1` (Windows),
  `tools/tordroid-setup.sh` and `tools/tordroid-undo.sh` (macOS, Linux). They debloat only packages the TV has,
  keep Google TV's launcher on but restricted (YouTube button), keep Xiaomi's quick settings on (Settings button),
  keep Google's voice app out of the background, set Tordroid CleanYourTV as Home and switch on its Home button
  helper when the app is installed. Every change is written to an undo list; the undo puts back exactly that, or
  everything in the list with `-All` / `--all`. `-DryRun` / `--dry-run` changes nothing.
- **One-line commands** for a phone ADB app or an ADB shell app on the TV, with an undo list saved on the TV
  (`/sdcard/tordroid-cleanyourtv-undo.txt`), an undo line and a restore-everything line.
- **Guides**: `docs/GUIDE-NORMAL-USERS.md` (all paths, ranked), `docs/GUIDE-ADB-FROM-PHONE.md` (scripts, one-liners
  and every command one by one with its undo), `docs/GUIDE-WITH-AI.md`, `docs/PROBLEMS-AND-FIXES.md`,
  `docs/HISTORY.md`, a fork section in `README.md` and `SECURITY.md`.
- **`tools/personal_line.py`**: writes a line and a heart or emoji onto the family theme's three wallpapers, into
  `work/personal-family` (git-ignored), ready for `tools/theme.sh`.
- **Family theme as the default**: `launcher/build-and-install.sh` and `.ps1` push `themes/family` on a first install
  (`THEME=none` or `-Theme none` to skip, `THEME=<folder>` for another). The family theme shows five apps per row.

### Coming in the app (Tordroid CleanYourTV)

- A Home button helper built into the launcher (no key filtering, no screen content).
- "Edit my line" on the TV, with a pink heart drawn after the text.
- A guided first start, and the family theme bundled for installs without a computer.
- Download from https://tordroid.com/apps/cleanyourtv/ (coming soon).
