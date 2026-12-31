<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# Tordroid CleanYourTV: every way to set up your TV

For any TV with Android TV or Google TV 8.0 or later. Nothing here uninstalls anything from the TV, and every path
can be undone.

We tested the whole setup on a Xiaomi TV X Pro 43 (2025), which reports the model `MiTV-MZTU0`. On another TV the app
is the same, but the list of apps to turn off is different for each model, so start here:

| Your TV | Best way |
|---|---|
| Model `MiTV-MZTU0` | Any path below |
| Another model, and you have a computer | Path 1, or path 2: the script names the lists that mention your model |
| Another model, no computer | Path 5, just the app |

The model is in the TV's Settings, under About. Tell us on Telegram how it went on yours, also when something did not
work.

The app, **Tordroid CleanYourTV** (`Tordroid-CleanYourTV-<version>.apk`): download from
https://cleanyourtv.tordroid.com/ (beta; tests on other TVs are welcome). New versions are
announced there and on Telegram: **Support and releases:** [Telegram (t.me/TordroidCleanYourTV)](https://t.me/TordroidCleanYourTV).

## Which way? Best result for the least effort first

| Rank | Path | What you need | Effort | Result |
|---|---|---|---|---|
| 1 | **Recommended: with an AI assistant** ([guide](GUIDE-WITH-AI.md)) | A computer with a coding assistant; the TV on the same network | Low: answer a few questions | Full setup; it runs and checks every step and handles differences between TVs |
| 2 | **Second best: the one-command PC script** ([guide](GUIDE-ADB-FROM-PHONE.md#2-second-best-the-one-command-pc-script)) | A Windows PC (PowerShell), or a Mac or Linux computer, with adb | Low: one command | Full setup, checked step by step, with a saved undo list |
| 3 | **Phone only: one line in a phone ADB app** ([guide](GUIDE-ADB-FROM-PHONE.md#3-phone-only-one-line-in-a-phone-adb-app)) | An Android phone on the same Wi-Fi | Medium: connect, paste one line | Full setup, with an undo list saved on the TV |
| 4 | **TV only: one line in an ADB shell app on the TV** ([guide](GUIDE-ADB-FROM-PHONE.md#4-tv-only-one-line-in-an-adb-shell-app-on-the-tv)) | An ADB shell app on the TV | Medium to high: pairing on the TV itself | Full setup, with an undo list saved on the TV |
| 5 | **Simplest but partial: just the app** ([below](#5-simplest-but-partial-just-the-app)) | The TV and its remote | Lowest | New home screen and Home button only; no debloat, and Google TV's launcher keeps running in the background |

By hand instead: every command is in [one numbered list](GUIDE-ADB-FROM-PHONE.md#the-commands-one-by-one), each with
its undo.

"Full setup" means: the bloat turned off (the list tested on `MiTV-MZTU0`; on other models see the table above), Google TV's launcher kept on but quiet so the YouTube
button works, Xiaomi's quick settings on for the Settings button, Tordroid CleanYourTV as Home and its Home button
helper on. Paths 2 to 4 do not install the APK, and the assistant (path 1) installs it only when you give it the
file: put it on the TV first (path 5, "Get the APK onto the TV" below), then they set it as Home and switch its
helper on.

## 5. Simplest but partial: just the app

### Get the APK onto the TV

Pick one way.

**With a USB stick**

1. Download the APK from https://cleanyourtv.tordroid.com/ on a computer.
2. Copy it onto a USB stick.
3. Plug the stick into the TV.
4. Open a file manager app on the TV (the TV's own media or files app, or one from the Play Store).
5. Open the USB stick and select the APK.

**With a "send files to TV" app**

1. Install a "send files to TV" type app from the Play Store on the TV and on your phone.
2. Send the APK from the phone to the TV.
3. On the TV, open the file you received.

**Allow the install**

1. The TV says the app that opened the file may not install apps. Choose **Settings**.
2. Switch on **Allow from this source** for that app.
3. Press **Back**. The install screen shows **Tordroid CleanYourTV**.
4. Choose **Install**. Wait for **App installed**.
5. Choose **Done**.

If the TV says **App not installed** and you had CleanYourTV before, uninstall the old one first (Settings > Apps).
It was signed with a different key, so Android will not update it.

### Make it your Home screen

1. Open **Tordroid CleanYourTV** from the TV's list of apps.
2. If the TV asks which app to use for Home, choose **Tordroid CleanYourTV**, then **Always**.
3. Google TV often does not ask. That is fine: the next step makes the Home button open it.

### Switch on the Home button helper

On Google TV the Home button opens Google TV's own home. The helper lets Tordroid CleanYourTV open instead. You switch it
on yourself, once. It does not read your keys or what you type. When you close an app with the rocket, it presses Force
stop for you on that app's page.

1. The app explains this on its first start. Choose **Open Accessibility settings**.
2. In the list, choose **Tordroid CleanYourTV Home button**.
3. Switch it **on**. The TV asks to confirm. Choose **Allow** (or **OK**).
4. Press **Back** to return to the app.
5. Press **Home** on the remote. Tordroid CleanYourTV opens, and Google TV's home is not shown on the way.

**The switch is grey, or the TV says "Restricted setting"?** Android 13 and later can block this switch for apps that were
installed from a file. If the app's page in Settings > Apps offers **Allow restricted settings**, choose it and try again.
If not, allow it from a computer: `adb shell cmd appops set com.tordroid.cleanyourtv ACCESS_RESTRICTED_SETTINGS allow`. We
have not met this on our own TV, where the app was installed over ADB: tell us if you do.

The helper has to stay **on**. With it off, the Home button opens Google TV's home again. After an app update or
a TV restart it stays on by itself; if the Home button ever opens Google TV, come back to this list and check
the switch.

If you see CleanYourTV's **Input** or **Home key** helpers in Accessibility, leave them **off**. On this TV they
stop a held volume key from repeating and break the Settings button
([#3360](https://github.com/Gathin23/cleanyourtv/issues/3360)).

### Press OK, or hold it

A short press opens; holding OK for a second shows a menu.

| On Home | Press OK | Hold OK |
|---|---|---|
| **The gear** | The TV's own settings | Launcher settings, Module cards, Edit dock, Reorder apps |
| **An app's tile** | Opens the app | Replace with another app, Move, App info, Uninstall |

Looking for the TV's settings? Press the gear once. Looking for this app's settings? Hold it. The first time you
press the gear, a small note on the TV says the same.

### Give a remote button a new job

Many remotes have a button for one app, such as the TV's own channel service. It can open another app instead:

1. Hold **OK** on the gear at the top right, then choose **Remote buttons** and **Add a button**.
2. Choose the app the button opens **now**. Not sure? Press the button once and look which app comes up.
3. Choose what it should open instead. With Droid Stream on the TV, its **Live TV** is in the list too.

Press the button to try it. The Home button helper has to be on. The first app may show for a moment before yours opens.
To undo it, open **Remote buttons**, choose the line and then **Leave as it is**. If you already changed the same button in
Remote Mapper, change it in one of the two only. Opening the app from its own tile on Home still opens that app.

### Change a tile's name or picture

Hold **OK** on an app. **Rename** gives it your own name; **Original name** brings the first one back. **Change picture**
offers the app's own icon and, if the TV has a photo or file picker, a picture of yours. **Original picture** undoes it.

### Name or hide an input

Open **Inputs** at the top right and hold **OK** on an input, for example HDMI 1. **Rename** gives it your own name, such as
PlayStation; **Original name** brings the first one back. **Hide under More inputs** takes one you never use out of the
list. To get it back, open **More inputs**, hold **OK** on it and choose **Show in the list again**.

### Add your own line (optional)

1. On the home screen, hold **OK** on the **Settings** button (the gear).
2. Choose **Launcher settings**, then **Edit my line**.
3. Select the text box and press **OK**. The TV keyboard opens.
4. Type your line, for example `Love you always` (up to 40 characters). Close the keyboard.
5. Pick the heart, another emoji, or **None**.
6. Check the **Preview**, and that the switch reads **Show on Home: on**.
7. Choose **Save**. The line shows under the clock.

### The family theme

A fresh install starts with the family theme: line drawings that change with the time of day, five apps per row.

The drawings are still pictures: the sun and four birds in the morning and evening, the moon and stars at night, and
always a small bird on the heart at the end of the line.
In **Launcher settings** you can change **Apps per row** (4 to 7), the **Wallpaper** and the **Clock**.

### Choose a theme on the TV

Open **Launcher settings** (hold OK on the gear) and choose **Theme** at the top. Left and Right show each theme over the
whole screen, OK takes it, Back keeps the one you have.

- **Family**: a family drawn in lines, for the morning, the evening and the night.
- **Pulse**: the screen takes the colour of the app you are on, with a heartbeat running through it.
- **Ridgelines** and **Stockholm**: mountains, or a city across the water, with a picture for each part of the day.
- **Tidal**: soft teal light on black.

A theme you put on the TV from a computer stays in the list as **Your theme**. Only the look changes: the order of your
apps, Live TV and the buttons of the remote stay as they are.

### Continue watching

Launcher settings, **Continue watching**: off from the start. Switch it on and allow it when Android asks. A new button at
the top of Home then opens a row with the films and series you started, those of Droid Stream first, then those of your
other apps. OK opens the title in its app. Hold OK to take it out of the row.

- An app shows there only if it shares its titles with home screens. Not every app does.
- Everyone in the room can see the row while it is open.
- Posters from the web show in the Auto edition, which keeps small copies on the TV, so they are there at once the next
  time. The Normal edition has no internet permission and shows the titles.

### Close apps with the rocket

1. On Home press Up and open the rocket in the top bar. It shows the free memory and the apps you opened from Home lately.
2. Press OK on an app to close it, or on **Close all**. Files, sign-ins and downloads stay.
3. **Automatic** sets when apps are closed on their own: Off, 6 hours, 10 hours or your own time (Left and Right change
   it). Under **Different for one app** each app can have its own time, or **Never**.

On Android 14 the rocket needs the Home button helper from the step above. Without it, OK opens the app's page, where you
choose Force stop yourself. Apps opened with a button of the remote are not in the list.

### Uninstall an app from Home

Hold OK on its tile and choose **Uninstall**. Apps that came with the TV do not show it.

### Lite mode

Launcher settings, **Lite mode**: on from the start. It leaves out the heavy effects, for TVs with little memory.

### Show the Play Store (or another app) as a tile

The launcher shows apps that have a TV entry. Some, such as the Play Store on some TVs, have none, so the stock
launcher shows them and this one does not. A theme can add them through the App library: in the theme's
`config.json`, `"app_library": true` adds an App library pill with every installed app, and
`"library_apps": ["com.android.vending"]` puts the Play Store on Home from the start. Push the theme with
`tools/theme.sh` or `tools\theme.ps1` from a computer ([themes](../themes/README.md)).

### Check the remote

1. Press **Home**. Tordroid CleanYourTV opens.
2. Press the **YouTube** button. YouTube opens.
3. Press **Home**, then the **Settings** button. Google TV's settings panel opens.
4. Hold **Volume +** for two seconds. The volume keeps rising.

The Settings button needs Xiaomi's quick settings package on some Xiaomi TVs; paths 1 to 4 switch it on.

### Undo

1. Settings > System > Accessibility > **Tordroid CleanYourTV Home button** > switch **off**.
2. Settings > Apps > **Tordroid CleanYourTV** > **Uninstall**.
3. Press **Home**. Google TV's own home is back.

The undo for paths 1 to 4 is in [GUIDE-ADB-FROM-PHONE](GUIDE-ADB-FROM-PHONE.md#undo).

## Help

**Support and releases:** [Telegram (t.me/TordroidCleanYourTV)](https://t.me/TordroidCleanYourTV).
