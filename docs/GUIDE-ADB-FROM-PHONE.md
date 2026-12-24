<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# Set up the TV over ADB: PC script, phone, or the TV itself

This is the full setup tested on a Xiaomi TV X Pro 43 (2025) (Android model `MiTV-MZTU0`, codename `river`, Google TV on Android 14)
on 28 November 2026: the debloat in
[`examples/xiaomi-tv-a-pro-2026/debloat-tordroid.txt`](../examples/xiaomi-tv-a-pro-2026/debloat-tordroid.txt),
Google TV's launcher kept on but quiet (the YouTube button needs it), Xiaomi's quick settings on (the Settings
button needs it), Google's voice app kept, Tordroid CleanYourTV as Home and its Home button helper on. Why each
step is there: [PROBLEMS-AND-FIXES](PROBLEMS-AND-FIXES.md).

**Another TV?** That list is only for the model `MiTV-MZTU0`. On any other model the PC script (path 2) leaves it out,
does the other steps, and prints the lists in `examples/` that mention your model, each with the command that applies it.
The one-line setup in paths 3 and 4 is only for `MiTV-MZTU0`: on another TV use path 1, 2 or 5.

Nothing is uninstalled. Every package is turned off with `pm disable-user`, which `pm enable` undoes, and every
path below saves what it changed, so the undo puts back exactly that.

The app: download from https://cleanyourtv.tordroid.com/ (beta; tests on other TVs are welcome).
**Support and releases:** [Telegram (t.me/TordroidCleanYourTV)](https://t.me/TordroidCleanYourTV).
Without it the debloat and Google TV steps work on their own, and the Home and helper steps are skipped.

## Which way?

| Rank | Path | What you need | Effort | Result |
|---|---|---|---|---|
| 1 | **Recommended: with an AI assistant** ([guide](GUIDE-WITH-AI.md)) | A computer with a coding assistant; the TV on the same network | Low: answer a few questions | Full setup; it runs and checks every step and handles differences between TVs |
| 2 | **Second best: the one-command PC script** ([guide](GUIDE-ADB-FROM-PHONE.md#2-second-best-the-one-command-pc-script)) | A Windows PC (PowerShell), or a Mac or Linux computer, with adb | Low: one command | Full setup, checked step by step, with a saved undo list |
| 3 | **Phone only: one line in a phone ADB app** ([guide](GUIDE-ADB-FROM-PHONE.md#3-phone-only-one-line-in-a-phone-adb-app)) | An Android phone on the same Wi-Fi | Medium: connect, paste one line | Full setup, with an undo list saved on the TV |
| 4 | **TV only: one line in an ADB shell app on the TV** ([guide](GUIDE-ADB-FROM-PHONE.md#4-tv-only-one-line-in-an-adb-shell-app-on-the-tv)) | An ADB shell app on the TV | Medium to high: pairing on the TV itself | Full setup, with an undo list saved on the TV |
| 5 | **Simplest but partial: just the app** ([guide](GUIDE-NORMAL-USERS.md#5-simplest-but-partial-just-the-app)) | The TV and its remote | Lowest | New home screen and Home button only; no debloat, and Google TV's launcher keeps running in the background |

By hand instead: every command is in [one numbered list](GUIDE-ADB-FROM-PHONE.md#the-commands-one-by-one), each with
its undo.

## Before you start: debugging on the TV

1. On the TV, open **Settings > System > About**.
2. Select **Android TV OS build** seven times. The TV says **You are now a developer**.
3. Go back to **Settings > System > Developer options**.
4. For a PC or a phone, switch on **Network debugging** (or **ADB debugging**). For an app on the TV itself, switch
   on **Wireless debugging**.
5. Find the TV's address in **Settings > Network & Internet >** your network, for example `192.168.1.50`.

**Wi-Fi warning.** If the TV was set up with the Google Home app, the setup wizard may own the saved Wi-Fi network,
and turning the wizard off takes the TV off Wi-Fi. The scripts and the one-line command check this and skip the
wizard. By hand, run `dumpsys wifi | grep -o 'cname=[^ ]*'` first: if it names
`com.google.android.tungsten.setupwraith`, skip step 21 below, or forget and re-join the network in Settings first.

## 1. Recommended: with an AI assistant

See [GUIDE-WITH-AI](GUIDE-WITH-AI.md).

## 2. Second best: the one-command PC script

**Windows**

1. Install Google's **SDK Platform-Tools** and add its folder to PATH, so `adb` works in a terminal.
2. Download this repository (**Code > Download ZIP**) and unzip it.
3. Open **PowerShell** in the unzipped folder.
4. Optional, to see what it would do without changing anything:
   `powershell -ExecutionPolicy Bypass -File tools\tordroid-setup.ps1 -TvIp 192.168.1.50 -DryRun`
5. Run it: `powershell -ExecutionPolicy Bypass -File tools\tordroid-setup.ps1 -TvIp 192.168.1.50`
6. The TV shows **Allow debugging?** Select **Always allow from this computer** and choose **Allow**.
7. Read the lines it prints: **OK**, **SKIPPED** (not on this TV, or kept on purpose) or **FAILED**.
8. It saves the undo list next to the script as `tordroid-state-<tv address>-<date>.txt`. Keep it.

Undo: `powershell -ExecutionPolicy Bypass -File tools\tordroid-undo.ps1` uses the newest undo list; add
`-StateFile <file>` for another. Without a list, `tools\tordroid-undo.ps1 -All -TvIp 192.168.1.50` turns every
package in the list back on.

**macOS or Linux**

1. Install `adb` (macOS: `brew install android-platform-tools`; Debian or Ubuntu: `sudo apt install adb`).
2. Download this repository and open a terminal in it.
3. Optional: `tools/tordroid-setup.sh --dry-run 192.168.1.50`
4. Run: `tools/tordroid-setup.sh 192.168.1.50`
5. Allow debugging on the TV, as above.

Undo: `tools/tordroid-undo.sh` (the newest undo list) or `tools/tordroid-undo.sh <file>`. Without a list:
`tools/tordroid-undo.sh --all 192.168.1.50`.

**On another TV model.** If the script prints a command with `tools/disable.sh` or `tools\disable.ps1`, open the list it
names first and read the notes at the top. Those tools need Python 3 and a one-time setup, which they print when it is
missing. `tools/restore.sh <list>` or `tools\restore.ps1 <list>` turns the same packages back on.

## 3. Phone only: one line in a phone ADB app

You need an Android phone on the same Wi-Fi as the TV, and an ADB app. One widely used app is **Bugjaeger (Mobile
ADB)** by Roman Sisik on Google Play; other "remote ADB shell" apps work the same way.

1. Switch on **Network debugging** on the TV (see above) and note its address.
2. Open the ADB app on the phone. Choose to connect over the network (Wi-Fi or TCP).
3. Type the TV's address, for example `192.168.1.50`, and port `5555`. Choose **Connect**.
4. The TV shows **Allow debugging?** Choose **Allow**.
5. Open the app's **shell** screen.
6. Copy the whole **setup line** below, paste it into the shell box, and run it.
7. It prints one line per change and ends with `Done. Undo list: /sdcard/tordroid-cleanyourtv-undo.txt`.
8. Check with the real remote: Home, the YouTube button, the Settings button, and hold Volume +.
9. Switch debugging off again on the TV.

**Setup line** (only for a Xiaomi TV with the model `MiTV-MZTU0`; a package the TV does not have is skipped):

```sh
F=/sdcard/tordroid-cleanyourtv-undo.txt; echo "# Tordroid-CleanYourTV undo list" >> $F; for p in com.google.android.feedback com.miui.tv.analytics com.xiaomi.statistic com.mitv.tvhome.michannel com.mitv.tvhome.oemtab com.xm.webcontent android.autoinstalls.config.google.gtvpai com.google.android.play.games com.xiaomi.mimusic2 com.xiaomi.mitv.tvmanager com.xiaomi.mi_connect_service com.xiaomi.mitv.smartshare com.xiaomi.floatingframe com.mediatek.AirplayAPK com.mediatek.airplaydaemon com.mediatek.partner.airplay_sys com.xiaomi.wfdsinkhelperservice com.iwedia.tvinput com.mediatek.dtv.tvinput.atsctuner com.mediatek.dtv.tvinput.isdbtuner com.google.android.tungsten.setupwraith; do pm path $p >/dev/null 2>&1 || continue; pm list packages -d $p | grep -qx "package:$p" && continue; if [ $p = com.google.android.tungsten.setupwraith ] && dumpsys wifi | grep -q 'cname=com.google.android.tungsten.setupwraith'; then echo "skipped $p: it owns the saved Wi-Fi"; continue; fi; pm disable-user --user 0 $p >/dev/null && echo "disabled=$p" >> $F && echo "off: $p"; done; g=com.google.android.apps.tv.launcherx; if pm path $g >/dev/null 2>&1; then if pm list packages -d $g | grep -qx "package:$g"; then echo "enabled=$g" >> $F; pm enable $g >/dev/null; fi; for o in RUN_ANY_IN_BACKGROUND RUN_IN_BACKGROUND; do m=$(cmd appops get $g $o | sed -n "s/.*$o: \([a-z_]*\).*/\1/p" | head -n 1); echo "appop $g $o=${m:-default}" >> $F; cmd appops set $g $o ignore; done; am set-standby-bucket $g restricted; echo "Google TV launcher: on, kept in the background"; fi; q=com.xiaomi.tvqs.overseas.y24; if pm list packages -d $q | grep -qx "package:$q"; then echo "enabled=$q" >> $F; pm enable $q >/dev/null; echo "on: $q"; fi; v=com.google.android.katniss; if pm path $v >/dev/null 2>&1; then m=$(cmd appops get $v RUN_ANY_IN_BACKGROUND | sed -n 's/.*RUN_ANY_IN_BACKGROUND: \([a-z_]*\).*/\1/p' | head -n 1); echo "appop $v RUN_ANY_IN_BACKGROUND=${m:-default}" >> $F; cmd appops set $v RUN_ANY_IN_BACKGROUND ignore; fi; cmd appops write-settings; L=com.tordroid.cleanyourtv; pm path $L >/dev/null 2>&1 || L=com.gathin.tvhome; if pm path $L >/dev/null 2>&1; then cmd package set-home-activity --user 0 $L/com.gathin.tvhome.MainActivity; if dumpsys package $L | grep -q HomeRedirectService; then s=$(settings get secure enabled_accessibility_services); echo "accessibility_services=$s" >> $F; n=$(echo "$s" | tr ':' '\n' | grep -v -e '^null$' -e '^$' -e HomeRedirectService -e '^com.gathin.tvhome/.*KeyService$' -e '^com.tordroid.cleanyourtv/.*KeyService$' | paste -sd: -); settings put secure enabled_accessibility_services "${n:+$n:}$L/com.gathin.tvhome.HomeRedirectService"; settings put secure accessibility_enabled 1; echo "Home button helper: on"; fi; fi; echo "Done. Undo list: $F"
```

**Undo line** (reads the undo list on the TV and puts back exactly what the setup line changed):

```sh
F=/sdcard/tordroid-cleanyourtv-undo.txt; if [ -f $F ]; then while IFS='=' read -r k v; do case "$k" in disabled) pm enable "$v" >/dev/null && echo "on again: $v";; enabled) pm disable-user --user 0 "$v" >/dev/null && echo "off again: $v";; "appop "*) set -- $k; cmd appops set $2 $3 ${v:-default};; accessibility_services) if [ -z "$v" ] || [ "$v" = null ]; then settings put secure enabled_accessibility_services ''; else settings put secure enabled_accessibility_services "$v"; fi;; esac; done < $F; g=com.google.android.apps.tv.launcherx; pm path $g >/dev/null 2>&1 && am set-standby-bucket $g active; cmd appops write-settings; mv $F $F.done; echo "Undo done."; else echo "No undo list at $F. Use the restore-everything line instead."; fi
```

**Restore-everything line** (no undo list needed: turns every package in the list back on, and puts Google TV's
launcher and voice app back to normal):

```sh
for p in com.google.android.feedback com.miui.tv.analytics com.xiaomi.statistic com.mitv.tvhome.michannel com.mitv.tvhome.oemtab com.xm.webcontent android.autoinstalls.config.google.gtvpai com.google.android.play.games com.xiaomi.mimusic2 com.xiaomi.mitv.tvmanager com.xiaomi.mi_connect_service com.xiaomi.mitv.smartshare com.xiaomi.floatingframe com.mediatek.AirplayAPK com.mediatek.airplaydaemon com.mediatek.partner.airplay_sys com.xiaomi.wfdsinkhelperservice com.iwedia.tvinput com.mediatek.dtv.tvinput.atsctuner com.mediatek.dtv.tvinput.isdbtuner com.google.android.tungsten.setupwraith; do pm path $p >/dev/null 2>&1 && pm enable $p >/dev/null && echo "on: $p"; done; for g in com.google.android.apps.tv.launcherx com.google.android.katniss; do pm path $g >/dev/null 2>&1 && cmd appops set $g RUN_ANY_IN_BACKGROUND default; done; g=com.google.android.apps.tv.launcherx; pm path $g >/dev/null 2>&1 && cmd appops set $g RUN_IN_BACKGROUND default && am set-standby-bucket $g active; cmd appops write-settings; s=$(settings get secure enabled_accessibility_services); n=$(echo "$s" | tr ':' '\n' | grep -v -e '^null$' -e '^$' -e HomeRedirectService | paste -sd: -); if [ -n "$n" ]; then settings put secure enabled_accessibility_services "$n"; else settings put secure enabled_accessibility_services ''; fi; echo "Everything in the list is back on."
```

## 4. TV only: one line in an ADB shell app on the TV

An "on-device ADB shell" app connects to the TV's own **Wireless debugging** and gives a shell on the same TV, with
no phone or computer. One example is **LADB** (Local ADB Shell, `com.draco.ladb`). It was made for phones, and
pairing on a TV can be awkward, because the pairing code has to be typed while the TV shows it. It was not tested
on the Xiaomi TV X Pro 43 (2025).

1. Install the ADB shell app on the TV.
2. Switch on **Wireless debugging** in Developer options.
3. In Wireless debugging, choose **Pair device with pairing code**. Enter the code and the port in the app, as the
   app explains.
4. When the app shows a shell, paste the **setup line** from path 3 and run it.
5. Undo with the **undo line** or the **restore-everything line** from path 3.
6. Switch Wireless debugging off when you are done.

## 5. Simplest but partial: just the app

See [GUIDE-NORMAL-USERS](GUIDE-NORMAL-USERS.md#5-simplest-but-partial-just-the-app).

## The commands one by one

On a PC, run `adb connect 192.168.1.50:5555` first and put `adb shell ` in front of each command. In a phone or TV
shell app, paste them as they are. Run them one at a time, in this order. A package line answers
`Unknown package` when the TV does not have that package: just go on.

| # | What it does | Command | Undo |
|---|---|---|---|
| 1 | Turn off Google feedback reports | `pm disable-user --user 0 com.google.android.feedback` | `pm enable com.google.android.feedback` |
| 2 | Turn off Xiaomi analytics | `pm disable-user --user 0 com.miui.tv.analytics` | `pm enable com.miui.tv.analytics` |
| 3 | Turn off Xiaomi statistics | `pm disable-user --user 0 com.xiaomi.statistic` | `pm enable com.xiaomi.statistic` |
| 4 | Turn off PatchWall Mi channels | `pm disable-user --user 0 com.mitv.tvhome.michannel` | `pm enable com.mitv.tvhome.michannel` |
| 5 | Turn off PatchWall tab | `pm disable-user --user 0 com.mitv.tvhome.oemtab` | `pm enable com.mitv.tvhome.oemtab` |
| 6 | Turn off Xiaomi web content rows | `pm disable-user --user 0 com.xm.webcontent` | `pm enable com.xm.webcontent` |
| 7 | Turn off Google TV partner app auto-installs | `pm disable-user --user 0 android.autoinstalls.config.google.gtvpai` | `pm enable android.autoinstalls.config.google.gtvpai` |
| 8 | Turn off Play Games | `pm disable-user --user 0 com.google.android.play.games` | `pm enable com.google.android.play.games` |
| 9 | Turn off Mi Music | `pm disable-user --user 0 com.xiaomi.mimusic2` | `pm enable com.xiaomi.mimusic2` |
| 10 | Turn off TV Manager | `pm disable-user --user 0 com.xiaomi.mitv.tvmanager` | `pm enable com.xiaomi.mitv.tvmanager` |
| 11 | Turn off Mi Connect | `pm disable-user --user 0 com.xiaomi.mi_connect_service` | `pm enable com.xiaomi.mi_connect_service` |
| 12 | Turn off Smart Share | `pm disable-user --user 0 com.xiaomi.mitv.smartshare` | `pm enable com.xiaomi.mitv.smartshare` |
| 13 | Turn off store demo mode | `pm disable-user --user 0 com.xiaomi.floatingframe` | `pm enable com.xiaomi.floatingframe` |
| 14 | Turn off AirPlay (skip if you use AirPlay) | `pm disable-user --user 0 com.mediatek.AirplayAPK` | `pm enable com.mediatek.AirplayAPK` |
| 15 | Turn off AirPlay service (skip if you use AirPlay) | `pm disable-user --user 0 com.mediatek.airplaydaemon` | `pm enable com.mediatek.airplaydaemon` |
| 16 | Turn off AirPlay system part (skip if you use AirPlay) | `pm disable-user --user 0 com.mediatek.partner.airplay_sys` | `pm enable com.mediatek.partner.airplay_sys` |
| 17 | Turn off Miracast receiver (skip if you cast from Windows or Android) | `pm disable-user --user 0 com.xiaomi.wfdsinkhelperservice` | `pm enable com.xiaomi.wfdsinkhelperservice` |
| 18 | Turn off unused TV input (off at the factory on the tested TV) | `pm disable-user --user 0 com.iwedia.tvinput` | `pm enable com.iwedia.tvinput` |
| 19 | Turn off ATSC tuner, not used outside North America (off at the factory) | `pm disable-user --user 0 com.mediatek.dtv.tvinput.atsctuner` | `pm enable com.mediatek.dtv.tvinput.atsctuner` |
| 20 | Turn off ISDB tuner, not used outside Japan and South America (off at the factory) | `pm disable-user --user 0 com.mediatek.dtv.tvinput.isdbtuner` | `pm enable com.mediatek.dtv.tvinput.isdbtuner` |
| 21 | Turn off first-run setup wizard (read the Wi-Fi warning first) | `pm disable-user --user 0 com.google.android.tungsten.setupwraith` | `pm enable com.google.android.tungsten.setupwraith` |
| 22 | Turn on Google TV's launcher (the YouTube button needs it) | `pm enable com.google.android.apps.tv.launcherx` | `pm disable-user --user 0 com.google.android.apps.tv.launcherx` (only if it was off before) |
| 23 | Stop Google TV's launcher running in the background | `cmd appops set com.google.android.apps.tv.launcherx RUN_ANY_IN_BACKGROUND ignore` | `cmd appops set com.google.android.apps.tv.launcherx RUN_ANY_IN_BACKGROUND default` |
| 24 | Same, second rule | `cmd appops set com.google.android.apps.tv.launcherx RUN_IN_BACKGROUND ignore` | `cmd appops set com.google.android.apps.tv.launcherx RUN_IN_BACKGROUND default` |
| 25 | Put it in the restricted standby group | `am set-standby-bucket com.google.android.apps.tv.launcherx restricted` | `am set-standby-bucket com.google.android.apps.tv.launcherx active` |
| 26 | Turn on Xiaomi quick settings (the Settings button needs it) | `pm enable com.xiaomi.tvqs.overseas.y24` | `pm disable-user --user 0 com.xiaomi.tvqs.overseas.y24` |
| 27 | Keep Google's voice app, but not in the background | `cmd appops set com.google.android.katniss RUN_ANY_IN_BACKGROUND ignore` | `cmd appops set com.google.android.katniss RUN_ANY_IN_BACKGROUND default` |
| 28 | Save the app-op changes | `cmd appops write-settings` | `cmd appops write-settings` |
| 29 | Make Tordroid CleanYourTV the Home app (once installed) | `cmd package set-home-activity --user 0 com.tordroid.cleanyourtv/com.gathin.tvhome.MainActivity` (see the note) | Choose another Home app in Settings > Apps > Default apps, or uninstall the app |
| 30 | See which accessibility services are on (write the answer down) | `settings get secure enabled_accessibility_services` | - |
| 31 | Switch on the Home button helper (replaces the list; see the note) | `settings put secure enabled_accessibility_services com.tordroid.cleanyourtv/com.gathin.tvhome.HomeRedirectService` | `settings put secure enabled_accessibility_services '<the list you wrote down>'` |
| 32 | Accessibility on | `settings put secure accessibility_enabled 1` | `settings put secure accessibility_enabled <the value before, usually 0 or 1>` |

Step 31 replaces the whole accessibility list. If step 30 showed services you want to keep, put them first,
separated by `:`, for example
`settings put secure enabled_accessibility_services <the list>:com.tordroid.cleanyourtv/com.gathin.tvhome.HomeRedirectService`.

Steps 29 and 31 use the app's package from 3.6.0-tordroid.6 on, `com.tordroid.cleanyourtv`. An older Tordroid
CleanYourTV (3.6.0-tordroid.5 or before) is `com.gathin.tvhome`: put that before the `/` instead. The part after the
`/` stays `com.gathin.tvhome...` for every version. The setup line above picks the right one by itself.
Leave out CleanYourTV's `InputKeyService` and `HomeKeyService` and any button mapper: a key filter stops a held
volume key from repeating and breaks the Settings button ([#3360](https://github.com/Gathin23/cleanyourtv/issues/3360)).
Steps 29, 31 and 32 need the Tordroid CleanYourTV app installed.

## Check and close

1. **Home** opens Tordroid CleanYourTV, without Google TV's home showing first.
2. The **YouTube** button opens YouTube.
3. The **Settings** button opens Google TV's settings panel, and it stays open.
4. Holding **Volume +** keeps raising the volume.
5. Switch Network or Wireless debugging off in Developer options, and restart the TV.

## Undo

- PC: `tools\tordroid-undo.ps1` or `tools/tordroid-undo.sh` with the saved list, or `-All` / `--all` without it.
- Phone or TV: the undo line, or the restore-everything line.
- By hand: the **Undo** column above, from the bottom up.

Steps 18 to 20 (two tuners and one TV input) were already off at the factory on the tested TV; the
restore-everything path turns them on as well, which is harmless.

## Help

**Support and releases:** [Telegram (t.me/TordroidCleanYourTV)](https://t.me/TordroidCleanYourTV).
