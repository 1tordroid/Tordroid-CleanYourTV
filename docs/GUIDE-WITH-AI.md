<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# Set up the TV with an AI assistant

This is the recommended path: a coding assistant on your computer runs every step over ADB, checks the result,
asks you to press the real remote buttons, and adapts when your TV differs from the tested one. The other paths
are ranked in [GUIDE-NORMAL-USERS](GUIDE-NORMAL-USERS.md#which-way-best-result-for-the-least-effort-first).

## What you need

- A computer with a coding assistant that can run commands (one that works in a terminal).
- The TV and the computer on the same network.
- Network debugging on in the TV's Developer options ([how](GUIDE-ADB-FROM-PHONE.md#before-you-start-debugging-on-the-tv)).

## Steps

1. Download this repository (**Code > Download ZIP**) and unzip it, or clone it.
2. Open your coding assistant in that folder.
3. Paste the contents of upstream's [`PROMPT.md`](../PROMPT.md), then the **additions** below, and send them.
4. Answer its questions: which apps you use, the dock, the voice assistant, casting and firmware updates.
5. When the TV shows **Allow debugging?**, choose **Allow**.
6. When it asks you to press a button on the remote, press the real one and say what happened.
7. At the end, ask it to switch debugging off again and to give you the undo commands.

## Additions for this fork (paste after PROMPT.md)

```text
This is the Tordroid-CleanYourTV fork, for any Android TV or Google TV 8.0 or later. Also follow these. They were tested on
a Xiaomi TV X Pro 43 (2025), Android model MiTV-MZTU0 (Google TV 14), so on another TV check each one before you rely on it:
- First read ro.product.model. For any other model, look for it in examples/ (tv.json and debloat.txt), show me the list's
  notes, and apply it with tools/disable.sh, which has its own safety checks. No list: propose one and ask me.
- For a TV whose Android model is MiTV-MZTU0, use examples/xiaomi-tv-a-pro-2026/debloat-tordroid.txt, not debloat.txt. Disable only
  packages the TV has. Never uninstall.
- Keep Google TV's launcher (com.google.android.apps.tv.launcherx) ENABLED: the YouTube button needs it. Restrict it
  instead: cmd appops set ... RUN_ANY_IN_BACKGROUND ignore, RUN_IN_BACKGROUND ignore, cmd appops write-settings,
  am set-standby-bucket ... restricted.
- Keep com.xiaomi.tvqs.overseas.y24 enabled when present (the Settings button), and com.google.android.katniss
  (voice) with RUN_ANY_IN_BACKGROUND ignore.
- Do not enable InputKeyService, HomeKeyService or any key-filtering accessibility service: they stop a held volume
  key from repeating and break the Settings button (upstream #3360).
- Install the Tordroid CleanYourTV APK if I give you one, set it as Home, and switch on its Home button helper:
  com.tordroid.cleanyourtv/com.gathin.tvhome.HomeRedirectService (append it to the accessibility list, keep the
  others). A Tordroid CleanYourTV older than 3.6.0-tordroid.6 is the package com.gathin.tvhome instead: check with
  `pm path` and use the one installed; the class part after the `/` is the same for both.
- The family theme (themes/family, five apps per row) is the default. Ask me "Please enter the line you want to
  add (for example a loved one's name)" and "Which emoji do you want to add?". I may skip both. If I answer, either
  set it in the app (Launcher settings > Edit my line), or run
  tools/venv/bin/python -I tools/personal_line.py "<line>" --emoji "<emoji>" and push work/personal-family with
  tools/theme.sh. Not both, or the line shows twice.
- Before anything changes, save the current state (disabled packages, app-ops, standby bucket, accessibility list,
  Home and assistant roles) to a file, and give me the exact undo commands at the end.
- The scripted version of all this is tools/tordroid-setup.ps1 or tools/tordroid-setup.sh; you may run it with
  -DryRun / --dry-run first and use it.
```

## Undo

Ask the assistant to undo using the state it saved, or use the scripts and lines in
[GUIDE-ADB-FROM-PHONE](GUIDE-ADB-FROM-PHONE.md#undo).
