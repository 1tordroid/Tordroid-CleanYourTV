<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# Tordroid-CleanYourTV changelog

Changes in this fork only, newest first. Upstream's own history is in its commits and releases.

## v3.8.0-tordroid.20 (2026-12-31): links to Tordroid in the setup guide

Normal and Auto editions: the same app, signing key and version code (36), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.20).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.20.apk` | 1,304,437 | `0c3eb74b2240e97a64449078723bf81a1dabecfabc51e5e3a5d9c1f946ba1f35` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.20.apk` | 1,308,589 | `0a3528ba0a06fc5090738a562624cbd2b095f8130692720409d9f7c190746388` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.12.apk` | 173,471 | `5ae09a09647be82aa1b5ba9bb64259885d0503c2e5c1f0b198192f17f29cf43e` |

**New:**
- The first page of the setup guide has links to Tordroid on GitHub and to tordroid.com. Open it again any time from
  Launcher settings, Setup guide.

**Better:**
- A shorter welcome in the setup guide.

**Remote Mapper 1.0.0-beta.12:** the button you are on is now light with dark words, so you can see it from the sofa. A
button that opens an app switches to your choice a little sooner. On Xiaomi TVs, the TV+ button is shown by its name when
you add it. Holding the volume button slides again when "Buttons that open no app" is on, after a first step. After a TV update,
Remote Mapper puts its helper back if the TV switched it off and you gave it the permission. An About part has the same
two links.

## v3.8.0-tordroid.19 (2026-12-31): Continue watching keeps its posters

Normal and Auto editions: the same app, signing key and version code (35), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.19).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.19.apk` | 1,300,341 | `753c3a6e802477698a0f59955b51d6aeab116dae3e4ba5038ae7998e311483c4` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.19.apk` | 1,308,589 | `f8c49a30a16f77461cc3acb77e7ce5b06bdfa18cf7791fe7091e0c5f01f9ee27` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.10.apk` | 173,471 | `df7d99685b0da46de7f186ae009ff569e2a1cae4b91c5a5f9c18025f0f9175a1` |

**Better:**
- Continue watching in the Auto edition keeps its web posters on the TV for a while. They are there at once when you open
  the page again, also without internet. They take 4 MB at most and go when you switch Continue watching off.
- When a list is empty, it now says what to do next: Inputs, All apps, module cards and the rocket.
- The buttons on the update page grow with large text.
- After failed update checks, the Auto edition waits longer each time before it asks again.

**Also:** security and stability improvements.

**Remote Mapper 1.0.0-beta.10:** the update page says more clearly what to do when your TV asks the first time, and its
buttons grow with large text. After failed update checks it waits longer each time. Security and stability improvements.

## v3.8.0-tordroid.18 (2026-12-30): your own names for HDMI inputs

Normal and Auto editions: the same app, signing key and version code (34), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.18).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.18.apk` | 1,300,341 | `5a22629d8ad84dba191d2769860d6bee6e931baf49cb3fac96dc7dc2110f5741` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.18.apk` | 1,304,493 | `bdb411e3a14c26fb960cc0ecb3defefcc9336f1bcdc8ec45375c8d7becdcab5c` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.9.apk` | 173,471 | `1fcb5d58d975204bb3dfd16cfecae3ff66723022f5913c40c9cdc0a611eced85` |

**New:**
- Give your inputs their own names. Open Inputs, hold OK on HDMI 1, choose Rename and type, for example, PlayStation.
  The list then shows "PlayStation · HDMI 1". The TV's own settings stay as they are.
- Hide an input you never use: hold OK on it and choose Hide under More inputs. It is never lost: open More inputs,
  hold OK on it and choose Show in the list again.

**Better:**
- Where your TV asks before an update, the Auto edition now shows its own page first: Update now, or Skip. After Skip it
  asks again after three days, not every day.
- When you rename an app or an input, the tick on the TV's keyboard now saves the name.
- Security and stability improvements.

**Fixed:**
- In the setup guide, a long text could push the buttons partly off the screen. The text now gets a little smaller, so
  the buttons are always in full view.

**Remote Mapper 1.0.0-beta.9:** when a new version is ready, you choose Update now or Skip. After Skip it is offered
again after three days. Security and stability improvements.

## v3.8.0-tordroid.17 (2026-12-30): your theme stays, even when the TV cannot read it for a moment

Normal and Auto editions: the same app, signing key and version code (33), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.17).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.17.apk` | 1,300,341 | `04bcdce6619ea06d3b440d16d82118410c9d6dbf316ee8b319833f6ef394e004` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.17.apk` | 1,300,397 | `729bbe6027a89654f12e569a97d3600c82830f9a69dfee421090d64e06480f41` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.8.apk` | 169,375 | `2f9b8f4dc72e37ba3e892d8d5285cfc47b68e6b6b81e7cff12197fd67ab66b03` |

**Better:**
- If the TV cannot read your theme for a moment, for example while it starts, Home now keeps your look and the choices
  you made on the TV. Before, one failed read could count as "theme removed" and reset them.
- A theme picture that is replaced while Home copies it is copied again, so no half picture is kept.
- The late-morning greeting is translated into Korean, Portuguese, Russian, Ukrainian and Simplified Chinese.

**Fixed:**
- An HDMI device without a name of its own now shows its port instead of a technical name.
- An input that the TV marks as "PC" (seen on Philips TVs) gets a proper name.
- A free memory figure that cannot be true is left out.

Thank you to Jesencloud for the idea behind the safer theme reading, and to Gathin and the contributors of the original
CleanYourTV for the small fixes.

**Remote Mapper 1.0.0-beta.8** is unchanged.

## v3.8.0-tordroid.16 (2026-12-28): Home is ready sooner after a restart

Normal and Auto editions: the same app, signing key and version code (32), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.16).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.16.apk` | 1,300,341 | `d0163ac6e26f1523731f41ac9ab5081b7c2ceb754795f1e22b47d4c7cd4131bb` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.16.apk` | 1,300,397 | `018a98612bd61450d9aad5f400703cd6d81abbfef491adbfd3603ca0b3f24a39` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.8.apk` | 169,375 | `2f9b8f4dc72e37ba3e892d8d5285cfc47b68e6b6b81e7cff12197fd67ab66b03` |

**Better:**
- Home is ready much sooner after the TV restarts. On a Xiaomi TV X Pro 43 (2025) it was ready about 33 seconds
  after the start instead of 38 to 40 (three restarts each). Your picture is there from the first moment.
- If a picture cannot be read at first, Home tries it again by itself instead of leaving it out.
- After a restart, Home notices within seconds when the TV's storage is ready, and shows a theme you changed meanwhile.

**Fixed:**
- The app's own copy of the theme settings is replaced in one step, so a power cut can no longer leave half a file.

Thank you to LanceOsom, Jesencloud and bardesss: their fixes for the original CleanYourTV gave us the ideas for the
second try, the safe copy and the regular look at the storage.

**Remote Mapper 1.0.0-beta.8** is unchanged.

## v3.8.0-tordroid.15 (2026-12-28): remote buttons, and tiles with your own name and picture

Normal and Auto editions: the same app, signing key and version code (31), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.15).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.15.apk` | 1,296,245 | `f2552b21bfcbf25e5178300018149488279ebdc1d5f598ce85ecf3996f09b482` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.15.apk` | 1,300,397 | `7f660722ddb732ce78031baf5de6e2ff4f29e35c08b377ad0e63ad8dba99e592` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.8.apk` | 169,375 | `2f9b8f4dc72e37ba3e892d8d5285cfc47b68e6b6b81e7cff12197fd67ab66b03` |

**New:**
- Remote buttons: a button on your remote that opens an app can open another one instead. Hold OK on the gear, choose
  Remote buttons, pick the app the button opens now and the app it should open. With Droid Stream installed, its Live TV is in the list too. Off
  until you add a button. It uses the same Home button helper; holding a volume button works as before.
- Your own tiles: hold OK on an app and choose Rename or Change picture. The picture can be the app's own icon or, on TVs
  with a file or photo picker, one of yours. The original name and picture come back with one press.
- What's new: after an update, one card says what changed. It shows once.

**Better:**
- If the Home button helper is switched off after it was on, Home tells you once and opens the right settings page. Where
  you allowed it over ADB, the helper switches itself on again.
- The help for the switch now says what to do when Android 13 or later shows it in grey.

**Fixed:**
- Android 13 and older: the rocket said "Apps closed" for apps that were still running. With the Home button helper on it
  now closes them for real, and it counts only those. Without the helper it says that Android was asked to close them.
- Security and stability improvements.

**Remote Mapper 1.0.0-beta.8:** security and stability improvements. It updates itself and keeps your buttons.

## v3.8.0-tordroid.14 (2026-12-28): Home on Hisense JuUI 9

Normal and Auto editions: the same app, signing key and version code (30), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.14).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.14.apk` | 1,292,149 | `7dd253da3339b0c11f2f4069f08761e312a837799b04c4fc08d7002f7e033639` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.14.apk` | 1,292,205 | `38190f3d40c9e6b860f49cbdad2e35d5faab508c592629851f48c9298c50b9da` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.7.apk` | 70,599 | `6c9871e24ecf2af46d8574ebcab5160990bfa3a680e792dc758101eba6ba40c7` |

**Fixed:**
- Hisense TVs with JuUI 9: the Home button helper now knows that TV's own home screen under its second name, so Home
  brings you back here. The fix comes from the original project, with thanks.

Everything from 3.8.0-tordroid.13 is in it: the gear's first-press note, and the completed Indonesian, Arabic and Polish
texts. Remote Mapper is the same file as in that release (1.0.0-beta.7): nothing to update there.

## v3.8.0-tordroid.13 (2026-12-28): the gear explains itself, and three languages are complete

Normal and Auto editions: the same app, signing key and version code (29), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.13).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.13.apk` | 1,292,149 | `2e4697f2d0ba6bbb20d26a6260ecf9f774d5b9321fd5670e5be1faacdfb12ad4` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.13.apk` | 1,292,205 | `08a84976e7ae29a5e48eea6a7a5c00b2e1157332e3971165cba2f5c3f1d8a57d` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.7.apk` | 70,599 | `6c9871e24ecf2af46d8574ebcab5160990bfa3a680e792dc758101eba6ba40c7` |

**New:**
- The gear explains itself: the first time you press it, a small note says that a press opens the TV's settings and
  holding OK opens the launcher's own settings, Edit dock and Reorder apps. It shows once, then the gear works as before.

**Better:**
- Indonesian, Arabic and Polish: the missing texts are filled in, taken from the original project with thanks to its
  translators.
- Remote Mapper 1.0.0-beta.7 is ready for the newest Android devices, which handle memory in larger pages. It installs
  over the version you have and keeps your buttons.
- Security and stability improvements.

## v3.8.0-tordroid.12 (2026-12-27): choose a theme on the TV, and pick up a film where you left it

Normal and Auto editions: the same app, signing key and version code (28), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.12).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.12.apk` | 1,283,957 | `742c211475688cfdb04c056c6acbe90de1309800d52870b9a031664a5dc470ec` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.12.apk` | 1,288,109 | `aab3fdcb4cf9dd70045ae6c4c72111036aecbd14847ef8d5d4b44ee433d7660d` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.6.apk` | 70,599 | `23c32d432568d8acaab8905f4b2d1c57aa7eb305821ee0e7e6828d36d9e38bba` |

**New:**
- Themes on the TV: Launcher settings, Theme. Left and Right show each one over the whole screen, OK takes it. Until now
  a theme needed a computer. Your own theme stays in the list, and your apps, Live TV and buttons stay as they are.
- Pulse, a new theme: the screen takes the colour of the app you are on, with a heartbeat running through it.
- Ridgelines, Stockholm and Tidal come with the app, next to the family theme, which is still the first one you see.
- Continue watching: a button at the top of Home opens a row with the films and series you started, Droid Stream first,
  then the other apps that share their titles with home screens. OK opens the title in its app, holding OK takes it out.
  Off until you switch it on. Posters from the web show in the Auto edition.

**Better:**
- While Home opens, the picture that covers Google TV's home is of the theme you chose, from the first moment.
- The new parts use no memory worth naming while they are closed: on a Xiaomi TV X Pro 43 this version and the last one
  measured the same.

**Fixed:**
- The rocket no longer hides an app when the TV's clock was wrong for a while.
- The page about the Home button helper now says that it also presses Force stop for the rocket.

## v3.8.0-tordroid.11 (2026-12-26): fast on TVs with little memory, and a rocket that closes apps

Normal and Auto editions: the same app, signing key and version code (27), so either installs over the other and over
older versions, keeping the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.11).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.11.apk` | 873,277 | `869a8e08e7e700909a0f09c46c527170016d16a6e7c9d43cd053b0b75d9ea9b9` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.11.apk` | 877,429 | `f8092cfe3b1d6351076620cc204108769cef67eb908a39918ae2f2df9cd15982` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.5.apk` | 41,771 | `e65cfc27fb25d04d43609a18ecd9871a404ac01a248b0bb2a5464f1414e2afbc` |

**New:**
- A rocket in the top bar. It shows the free memory and the apps you opened lately. Close one, or press Close all.
  It uses the TV's own Force stop, so files, sign-ins and downloads stay. On Android 14 it needs the Home button helper.
- The rocket can also do it on its own: 6 hours after you leave an app, 10 hours, your own time, or never, for all apps
  and for each app. It waits until Home is open, nothing plays and nobody has used the remote for a minute.
- Close all leaves Droid Stream alone. CleanYourTV and Remote Mapper are never in the rocket's list.
- Uninstall in the menu of a tile (hold OK), for every app that is not part of the TV's system.
- Lite mode in Launcher settings, on from the start: no heavy effects.
- Birds in the family theme: four in the sky in the morning and evening, and one that sits on the heart.

**Better:**
- Coming back to Home from an app is much faster when the TV is short of memory. On a Xiaomi TV X Pro 43 the first
  return took about 1.6 seconds before and 5 to 30 ms now.
- The family theme is a still picture now. Home uses almost no processor time while it is open.
- "Add to dock" is called "Put in top row", which is what it does.
- From CleanYourTV by Gathin: the missing Bengali and Spanish texts, and fixes for other TVs and for the setup script.
- After an update, Home comes back on its own. Google TV's home can still show for some seconds while Android replaces the
  app.
- Remote Mapper 1.0.0-beta.5: from this version on, a page tells you about an update and what is new in it. It waits until
  nothing plays.
- Security and stability improvements.

**Fixed:**
- When Android had ended the app to free memory, Google TV's home could stay on the screen after a press of Home. Now it
  leaves after a few seconds at most.
- A theme with an empty background colour no longer stops Home from starting.

**Tested on** a Xiaomi TV X Pro 43 (2025) with 2 GB, and on an Android TV 14 emulator set up like a small TV: 1 GB
of memory and the storage of an 8 GB TV. There the slowest return to Home went from 0.54 to 0.15 seconds. The
rocket was tested on Android 14 only. Do you have a
real TV with 1 GB? Tell us in [Issues](https://github.com/1tordroid/Tordroid-CleanYourTV/issues) how it runs.

## Setup and guides, 24 December 2026 (no new app version)

- The PC setup scripts read the TV's model first. The list tested on the Xiaomi `MiTV-MZTU0` is applied only on that
  model; on any other TV the script names the lists that mention it and gives the command for each.
- The README and the guides now cover every Android TV and Google TV, and say which TV was tested.
- New screenshots and a recording of the family theme, from version 3.8.0-tordroid.10.

## v3.8.0-tordroid.10 (2026-12-22): the holiday looks of CleanYourTV 3.8, and fixes for what happens after a restart

Normal and Auto editions: the same app, package (`com.tordroid.cleanyourtv`), signing key (certificate SHA-256
`a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`) and version code (26), so either installs over
the other and over 3.7.0-tordroid.9, keeping the theme, your line and the settings. Beta. Download from
https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.8.0-tordroid.10).

| Edition | File | Bytes | SHA-256 |
|---|---|---|---|
| Normal | `Tordroid-CleanYourTV-3.8.0-tordroid.10.apk` | 856,837 | `5ba4f468a5ebb8816c69efcaacc98e182ee5fab3e00636ed07fff9937ea9d047` |
| Auto | `Tordroid-CleanYourTV-Auto-3.8.0-tordroid.10.apk` | 860,989 | `54a6a474faca7cee7e9402a22f92bcfbecdee6eee38a4674718c030c36519375` |
| Remote Mapper | `Tordroid-Remote-Mapper-1.0.0-beta.4.apk` | 24,076 | `d8998577bf0242ed89514de3e8b07df2ce08e6f455a6db97932d42fdc2ccaa5d` |

**New:**
- Two holiday themes from CleanYourTV 3.8, Christmas and New Year: fairy lights on the network button, a tree or a star on Settings, a bell on Inputs, and snow or confetti the first time Home opens each day. They switch themselves off on 7 January and 3 January. Your own theme does not change unless you apply one.
- Everything else in CleanYourTV 3.8.

**Improvements:**
- Very large app banners use less memory. (upstream PR 5158, LanceOsom)
- The Auto edition tries again after half an hour when an update check fails, for example because the Wi-Fi was not up yet. Before, it waited until the next day.

**Fixes:**
- For setups that use the `stock_home_redirect` option: Google TV's home no longer stays on screen when the TV wakes up. (PR 5129, LanceOsom)
- After a restart, Home has its wallpaper at once. On our Xiaomi Google TV it was missing for about 10 seconds. The first restart right after this update can still show it late.
- After a restart, an app is selected on Home straight away. (PR 5116, Seigiard)
- After a restart, the wallpaper no longer changes twice while the TV gets its time. (PR 5067, AryanTiwari0808)
- Photos taken on a phone are no longer shown sideways. (PR 5066, AryanTiwari0808)
- Your theme is kept when the TV's storage is slow to start.
- The app's name is right in Greek, Hungarian, Japanese, Slovak and Slovenian.

**Remote Mapper 1.0.0-beta.4:**
- Fix: wireless debugging now comes back after the TV restarts, when you switched that on. The first time, tick "Always allow on this network" when the TV asks.
- Fix: updates are found on a TV that only sleeps, and a check that fails is tried again after half an hour.
- Fix: the settings show the mapper as on when it was switched on over ADB.
- Fix: Export and Import no longer crash on Android TV 7.

## v3.7.0-tordroid.9 (2026-12-20): no more Google TV flash on Home, a family theme that moves, a new app icon

Normal and Auto editions: the same app, package (`com.tordroid.cleanyourtv`), signing key (certificate SHA-256
`a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`) and version code (24), so either installs over
the other and over 3.7.0-tordroid.8, keeping the theme, your line and the settings. The Auto edition on a TV picks
this version up by itself. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.7.0-tordroid.9).

| Edition | File | Size | SHA-256 |
|---|---|---|---|
| **Normal** - no internet, update by hand | `Tordroid-CleanYourTV-3.7.0-tordroid.9.apk` | 848,645 B | `6f65e8ea1ccf73572a4693dbd669643846c5bf1be7575dda5531be332a01c75b` |
| **Auto** - updates itself | `Tordroid-CleanYourTV-Auto-3.7.0-tordroid.9.apk` | 848,701 B | `93f19b12dfb78e122af9d08e642a1b1355e6f005ea2d6ce299cfe34449fbe99c` |

**New:**
- Google TV's home no longer shows when you press Home. With the Home button helper on, a still picture of your
  own Home covers the screen until Home is back, also when Home is pressed many times in a row. Measured on a
  Xiaomi Google TV (Android 14): Google TV's home was on screen for about 0.6 s per press before, and in none of
  the recorded frames now. Every remote button keeps working. From inside another app, Home still takes about
  half a second to open: Android reports the press late.
- The family theme moves. A light runs along the heartbeat line and the small hearts beat; the sun's rays sway
  and two birds fly past in the morning and evening; at night the moon glows and the stars twinkle. The pictures
  and your own line stay as they are. A new install has it on. It rests while Home is not on screen, and stays
  still when animations are off in the TV's settings.
- On the family theme the selected tile has a glass shine and glows in the app's colour.
- Themes can add the same motion to their own line drawings with `live_art` (see `themes/CREATE_A_THEME.md`).
- A new app icon and Android TV banner: a cleaner, flat design. The logo files in `docs/brand/` follow it.

**Improvements:**
- The Auto edition is now the one we recommend: it installs new releases by itself.
- Security and stability improvements.

**Fixes:**
- On the family theme, a line you type under the clock no longer touches the heartbeat line below it.

**Already on an earlier version?** The update keeps your theme as it is, so the motion is not switched on for
you, and neither is the glass shine. To get both, push the family theme again, or copy `live_art`,
`glass_style` and `app_glow` from `themes/family/config.json` into your theme.

## v3.7.0-tordroid.8 (2026-12-17): upstream up to 17 December, plus six community fixes

Normal and Auto editions again: the same app, package (`com.tordroid.cleanyourtv`), signing key (certificate SHA-256
`a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`) and version code (23), so either installs over
the other and over 3.7.0-tordroid.7, keeping the theme, your line and the settings. The Auto edition on a TV picks
this version up by itself. Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.7.0-tordroid.8).

| Edition | File | Size | SHA-256 |
|---|---|---|---|
| **Normal** - no internet, update by hand | `Tordroid-CleanYourTV-3.7.0-tordroid.8.apk` | 789,803 B | `b56da23e090791357031d91ebc569ba064d1a65e53a0da2c75ebaaaee6d6137f` |
| **Auto** - updates itself | `Tordroid-CleanYourTV-Auto-3.7.0-tordroid.8.apk` | 792,551 B | `efdeffe69e2702af12549bffa119734a1e412b273d0fb1ad1f84ab69705a9566` |

**From upstream CleanYourTV (merged up to 17 December):**
- Home no longer waits on a read-only USB drive at every cold start (#4868).
- A held Home button that runs its own action no longer opens Home as well, and a second hold is no longer seen when
  the TV reports the same time for both presses (#4920).
- The CPU figure stays right when you come back to Home (#4933).
- The Input button opens the TV's own input switcher when the maker's panel does not start.
- With Google TV's launcher kept on (`stock_home_redirect`), voice search results stay on screen.
- The clock screensaver follows `wallpaper_true_color`.
- New opt-in settings: `power_menu_via_settings` (#4932), the `notifications` action word for `app_keys`, hold-only
  Home actions with `home_long_press_home`, and start times under each game in `game_day`.
- Upstream added a Hisense listing switch that needs `RECEIVE_BOOT_COMPLETED`; its receiver is off in these builds.

**Fixes from upstream pull requests not merged there yet** (each small, and each already reviewed by the upstream
maintainer, who is waiting only for a run on a TV):
- The full app grid appears right after boot, instead of up to 20 seconds later (#4990, by joelrithick).
- The Inputs menu is no longer lost when Home is already in front (#4995, by joelrithick).
- `wait_storage` also sees apps on adopted storage and waits only once per start (#4886, by M-khalifa).
- `stock_home_redirect`: the second look still works when an app closes a pane on its way out (#4926, by mtzanidakis).
- PatchWall's "..." tile opens this launcher's app list (#3510, by tripathiakash).
- A key helper is not switched back on while another app is the TV's Home (#2844, by leisurely-dev).

- The fork's wallpaper-after-restart fix, the Home button helper and Edit my line stay as they were.
- Version `3.7.0-tordroid.8` (code 23; the Auto edition reports `3.7.0-tordroid.8-auto`). 409 unit tests (411 in the
  Auto build) and lint pass. Not yet run on a TV.

## v3.7.0-tordroid.7 (2026-12-09): upstream 3.7, and a second edition that updates itself

Two APKs, the same app, package (`com.tordroid.cleanyourtv`), signing key (certificate SHA-256
`a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`) and version code (22), so either installs over
the other and keeps the theme, your line and the settings. Beta. Download from https://cleanyourtv.tordroid.com/
or the [release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.7.0-tordroid.7).

| Edition | File | Size | SHA-256 |
|---|---|---|---|
| **Normal** - no internet, update by hand | `Tordroid-CleanYourTV-3.7.0-tordroid.7.apk` | 787,347 B | `713b444e5e439f7fdd81dd20cc38e1c9fb302cbe96f820198e54521953ccf975` |
| **Auto** - updates itself | `Tordroid-CleanYourTV-Auto-3.7.0-tordroid.7.apk` | 790,263 B | `27da9d64bf7750a941eb337ee9c2411fa2983e87a38724e632f2e75ea4ad0fbc` |

- **New: the Auto edition, for a TV nobody wants to update by hand.** When Home comes up, at most once a day, it
  reads this fork's newest GitHub release and installs a newer Auto APK over itself. It only takes a file from this
  fork's own release downloads, checks its SHA-256 first, and Android refuses any APK not signed with this fork's
  key. On Android 12 and later the update installs without a prompt once the app is its own installer, which
  `tools/tordroid-setup.*` sets up (and allows it to install apps); a TV set up by hand asks once, on the first update.
  It is the only edition with the `INTERNET` permission; the Normal edition still has none.
- **Upstream 3.7 merged in** (46 launcher changes since 28 November), among them: the native screensaver starts again on
  Google TV 14; the ambient glow behind Netflix and YouTube tiles is their red, not grey; an opt-in `wait_storage`
  switch rebuilds the tiles once apps on adopted USB storage are mounted; `settings_button_panel` opens the quick
  settings panel from Home's Settings button; the CPU figure after returning Home no longer reads high; Japanese,
  Slovak, Greek, Slovenian and Hungarian translations, and fuller Turkish, German and Latin American Spanish.
- The fork's wallpaper-after-restart fix stays, next to upstream's new `wait_storage` check.
- **Switching editions:** install the other APK over this one. Android never installs an older version over a newer
  one, so take both from the same release.
- Version `3.7.0-tordroid.7` (code 22; the Auto edition reports `3.7.0-tordroid.7-auto`). 372 unit tests (374 in the
  Auto build) and lint pass.

## v3.6.0-tordroid.6 (2026-12-04): its own package name, so it installs next to CleanYourTV

Tordroid CleanYourTV, `Tordroid-CleanYourTV-3.6.0-tordroid.6.apk` (752,095 B, SHA-256
`1b1d82615bf002a20b0f68d3e4837d109a696d6a1c9ec5fe952ea5c9d68afd79`), signed with the same key as 3.6.0-tordroid.1
(certificate SHA-256 `a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`).
Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.6.0-tordroid.6).

- **New package name: `com.tordroid.cleanyourtv`.** Earlier versions kept CleanYourTV's own `com.gathin.tvhome`, so
  on a TV with both apps the two clashed. They now install side by side. The code inside keeps upstream's class
  names, so every add-on and theme works as before.
- **Updating from 3.6.0-tordroid.5 or older:** this installs as a new app, not over the old one. Install it, make it
  Home (the first start walks you through it), switch its Home button helper on again in Settings > Accessibility,
  set your line again with Edit my line, then uninstall the old Tordroid CleanYourTV (`com.gathin.tvhome`).
  `tools/tordroid-setup.*` and the one-line setup in the ADB guide find whichever version is installed.
- **Theme tools:** name the app with `LAUNCHER_APPLICATION_ID=com.tordroid.cleanyourtv tools/theme.sh <theme>`
  (Windows: `$env:LAUNCHER_APPLICATION_ID = 'com.tordroid.cleanyourtv'` before `tools\theme.ps1`).
- Includes upstream #4610: `build-and-install` spells component names in full under another applicationId.
- Version `3.6.0-tordroid.6` (code 21). 353 unit tests and lint pass.

## v3.6.0-tordroid.5 (2026-11-29): the Home button answers fast repeats

Tordroid CleanYourTV, `Tordroid-CleanYourTV-3.6.0-tordroid.5.apk` (752,115 B, SHA-256
`25d6becb6a2e77d2e649f247ab28924c00df495d2426f3472e2d1234eff30182`), signed with the same key as 3.6.0-tordroid.1
(certificate SHA-256 `a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`), so it installs over it.
Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.6.0-tordroid.5).

- **Fix: the Home button is more responsive when pressed quickly in a row.** The Home button helper keeps a 700 ms
  guard between redirects so a single press does not switch twice. A second press inside that guard used to be
  dropped, so a quick double press could leave Google TV's home on screen until the next press. It is now held and
  runs once as soon as the guard ends, so a fast repeat still lands on Tordroid CleanYourTV.
- Version `3.6.0-tordroid.5` (code 20). 353 unit tests and lint pass.

## v3.6.0-tordroid.4 (2026-11-29): the wallpaper check no longer trusts the storage state alone

Tordroid CleanYourTV, `Tordroid-CleanYourTV-3.6.0-tordroid.4.apk` (752,087 B, SHA-256
`413312d95c20dcea865e1ee7c41b08fe0d6e53fbc69d6de9708c772e9d2a0f56`), signed with the same key as 3.6.0-tordroid.1
(certificate SHA-256 `a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`), so it installs over it.
Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.6.0-tordroid.4).

- **Fix, more robust: no wallpaper after restarting the TV.** 3.6.0-tordroid.3 rebuilt Home only when the TV reported
  its storage as newly mounted. Home now also remembers when it loaded without the wallpaper its theme asks for (a
  rotation, `"wallpaper": true` or a picture picked on the TV), or could not read the theme folder at all, and rebuilds
  once as soon as those pictures can be read: on the mount broadcast, the next return to Home or the next minute.
- **Tested on a second TV.** On 29 November 2026 a second Xiaomi TV X Pro 43 (2025) with the same firmware was set
  up with this version and `tools/tordroid-setup.ps1`; the Home, YouTube and Settings buttons worked. The wallpaper
  fix itself is checked by unit tests.
- **Why Google TV's home shows for a moment after Home:** on Google TV the Home key passes through Google TV's own
  home before Tordroid CleanYourTV opens. Switching off Google TV's launcher removes that, but the remote's YouTube
  button then stops working, so the setup keeps it on.
- Version `3.6.0-tordroid.4` (code 19). 353 unit tests and lint pass.

## v3.6.0-tordroid.3 (2026-11-29): the wallpaper comes back after a TV restart

Tordroid CleanYourTV, `Tordroid-CleanYourTV-3.6.0-tordroid.3.apk` (751,571 B, SHA-256
`c86083452d12efaa5133e6e1ec68de1590c35b9cd8b2b27cf328927e2f348fdc`), signed with the same key as 3.6.0-tordroid.1
(certificate SHA-256 `a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`), so it installs over it.
Beta. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.6.0-tordroid.3).

- **Fix: no wallpaper after restarting the TV.** Home can start before the TV's storage is mounted. It then kept the
  theme (from its own copy of config.json) but showed a black background, because the wallpapers live only on that
  storage, and they stayed away until the launcher was force-stopped. Home now rebuilds once the storage is mounted
  (on the mount broadcast, on the next return to Home or at the next minute) and the wallpaper appears without a
  restart of the app.
- Version `3.6.0-tordroid.3` (code 18). 352 unit tests and lint pass. The fault was seen on the Xiaomi TV X Pro 43
  (2025) with an older build of the launcher; this build has not been run on a TV yet.

## v3.6.0-tordroid.2 (2026-11-28): new logo and TV banner

Tordroid CleanYourTV, `Tordroid-CleanYourTV-3.6.0-tordroid.2.apk` (751,427 B, SHA-256
`83f6f65b7838689112cbebd0ec7b2cd81f0138511d8947cb61e0e5aa4442cc83`), signed with the same key as 3.6.0-tordroid.1
(certificate SHA-256 `a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94`), so it installs over it.
Beta - tested by unit tests, first TV tests welcome. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.6.0-tordroid.2).

- **New Tordroid CleanYourTV logo and TV banner**: an adaptive app icon (the logo on its dark green background) and a
  new 320x180 Android TV banner. The logo's source (`mark.svg`) and its main sizes are in `docs/brand/`.
- **Support and releases on Telegram**: [t.me/TordroidCleanYourTV](https://t.me/TordroidCleanYourTV), also listed
  under Credits at the bottom of Launcher settings.
- Version `3.6.0-tordroid.2` (code 17). 351 unit tests and lint pass; not yet run on an emulator or a TV.
- Docs: the README opens with the logo, "Made by Tordroid" and a Tested TV section (the Xiaomi TV X Pro 43 (2025),
  Android model `MiTV-MZTU0`), the TVs from upstream's list likely to work the same way (not yet tested), and the
  screenshots blurred tile by tile.

## v3.6.0-tordroid.1 (2026-11-28): the app

Tordroid CleanYourTV, `Tordroid-CleanYourTV-3.6.0-tordroid.1.apk`, built on upstream launcher 3.6. Beta - tested by
unit tests, first TV tests welcome. Download from https://cleanyourtv.tordroid.com/ or the
[release page](https://github.com/1tordroid/Tordroid-CleanYourTV/releases/tag/v3.6.0-tordroid.1).

- **Home button helper** (`com.gathin.tvhome/.HomeRedirectService`): an accessibility service with no key filtering
  and no window-content access. When Google TV's home appears (`HomeActivity`, or its root `FrameLayout` without a
  window-state event) it opens this launcher; it leaves Google TV's Settings dashboard and other panels alone; 700 ms
  between redirects. Off until you switch it on. `InputKeyService` and `HomeKeyService` stay off by default.
- **Guided first start**: welcome, 1 the Home button helper (opens Settings > Accessibility and checks it on the way
  back, with Try again and Skip), 2 Home and the family theme, 3 your own line, 4 Start. The step is saved, so leaving
  resumes there; Launcher settings > Setup guide opens it again. A card with the same disclosure covers a guide that
  was skipped.
- **Edit my line** in Launcher settings: up to 40 characters, a heart (drawn pink as a shape right after the last
  letter) or another emoji or none, a live preview and an on/off switch. Drawn under the clock in Android's
  "cursive" typeface (the launcher's font where the TV has none), cream with a soft shadow; it moves below a taller
  header, gets smaller when too wide, and hides when it would touch the app rows. Theme keys `personal_line`,
  `personal_line_text`, `personal_line_emoji` (off by default).
- **Family theme bundled**, five apps per row, copied into place on the first start when no theme is on the TV.
- **Credits** at the bottom of Launcher settings.
- The app is named **Tordroid CleanYourTV** in every language; the package stays `com.gathin.tvhome`. Version
  `3.6.0-tordroid.1` (code 16). Release builds are signed with the fork's own key when `work/signing/` holds it.
- Known limits: the plain build is 607,053 B, over upstream's 589,824 B size gate, so this fork's CI gate is raised to
  757,760 B (740 KB), which also fits the release APK with the bundled theme (738,189 B); the merged app passed its
  unit tests and lint but was not yet run on a TV.

## Guides and scripts (2026-11-28)

Based on upstream `main` at `3de030de` (launcher 3.6).

### Added

- **Tested setup for the Xiaomi TV X Pro 43 (2025)** (Android model `MiTV-MZTU0`, Google TV 14): the debloat list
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
