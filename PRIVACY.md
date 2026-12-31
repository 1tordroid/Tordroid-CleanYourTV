<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# Privacy policy

Last updated: 31 December 2026. Applies to the Tordroid CleanYourTV app (`com.tordroid.cleanyourtv`), Normal and
Auto editions, version 3.8.0-tordroid.19 and later. Terms of use: [TERMS.md](TERMS.md).

## In short

- No account, no sign-in, no payments, no ads, no analytics, no crash reporting and no tracking.
- The app contains no third-party SDKs. Its only libraries are Android's own (AndroidX RecyclerView and
  DynamicAnimation).
- Everything the app keeps stays on your TV. We, the developer, receive nothing from the app.
- The **Normal edition** has no `INTERNET` permission, so it cannot connect to anything.
- The **Auto edition** connects to GitHub to update itself and, only if you switch on Continue watching, to the picture
  servers of the titles in that row (see below).

## What the app keeps on the TV

- Its settings, the line you type under the clock, which app opens at start, the wallpaper rotation, when you last opened
  an app from Home, and the rocket's times, in the app's private storage.
- With the Home button helper on: a still picture of this app's own Home for each time of day, to cover the screen while
  Home opens. It is in the app's private storage, left out of backups, and shows only this app's Home.
- The names and pictures you gave to tiles, and the remote buttons you set up. A picture you choose is copied small into
  the app's private storage; the app can read only the one you pick.
- If you took titles out of Continue watching, which ones, in the app's private storage.
- Auto edition, with Continue watching on: small copies of its web posters, 4 MB at most, in the app's private storage.
  Copies older than 30 days are deleted when you open the row, and all of them when you switch the row off.
- The theme files (pictures and colours), in the app's folder `Android/data/com.tordroid.cleanyourtv/files`.

To read the list of apps it shows as tiles, the app asks Android which apps are installed. That list is used on
screen only and is never sent. Uninstalling the app, or clearing its data in Settings > Apps, deletes
everything it kept.

## Permissions, and what each one is for

| Permission | Why |
|---|---|
| Network state, Wi-Fi state | To show whether the TV is online, and the signal strength, on the Home screen. |
| Precise location | Android requires it to read the Wi-Fi network's name, which Home can show. The app never asks for it, never uses your location, and this fork's setup script does not grant it, so the name appears only if you grant it yourself with ADB. |
| Change secure settings | Lets the app switch the Home button helper, or the remote's optional key helpers, back on after the TV force-stops it. Only granted if you grant it with ADB. |
| Run at start-up | Only so some TVs (Hisense) list the app as a launcher. Switched off in these builds; nothing runs at boot. |
| Ask to uninstall an app | Only when you choose Uninstall in the menu of a tile. Android then asks you to confirm. |
| Close background apps | For the rocket on Android 13 and older, to close the apps you chose. |
| Read TV listings | Only for Continue watching, which is off until you switch it on; Android asks you then. The app reads the list of films and series other apps share with home screens, only while the row is open, and shows it on this TV. It is not sent anywhere. |
| Yandex TV source | Only on Yandex TV OS, to open HDMI, AV and the tuner. Ignored on other TVs. |
| `INTERNET`, install packages, update without asking (Auto edition only) | To download and install a newer version of itself, and to show the posters in Continue watching. |

The app also has these optional parts, each off until you turn it on yourself:

- **Home button helper** (an accessibility service): opens this Home when Google TV's own home screen appears. It
  sees which screen of Google TV's launcher or this app opened. If you give a remote button a new job, it also sees when
  the app of that button opens, and opens the one you chose. When the rocket closes an app, it also opens that app's page in the TV's settings, finds the Force stop button there and presses it. It does not read your remote's
  keys, anything else on the screen or what you type, and it sends nothing.
- **Upstream's key helpers** (`InputKeyService`, `HomeKeyService`, accessibility services): remap remote keys
  when you set them up.
- **Restart helper** (a notification listener): only used so Android restarts Home after the TV stops it. It
  reads no notifications.
- **Screensaver**: shows the clock and date over the Home wallpaper while the TV is idle.

## The Auto edition and GitHub

At most once a day, when Home comes up, the Auto edition asks GitHub (`api.github.com`) for this project's
release list. When there is a newer version it downloads the update file and the new APK from this project's
releases on `github.com`, which GitHub serves from its own download servers, and installs it.
Where Android asks first, you can choose Skip.

These are ordinary web requests. They carry no ID, account, list of apps or anything else about you or the TV.
Like any website, GitHub sees the TV's IP address and the request, under
[GitHub's privacy statement](https://docs.github.com/site-policy/privacy-policies/github-general-privacy-statement).
To stop it, use the Normal edition, which installs over the Auto edition and keeps your settings.

## Continue watching and its posters

Continue watching is off until you switch it on in Launcher settings. An app that shares a title often gives its poster as
a web address. The Auto edition then loads that picture from the address the app gave, over https, when you open the
row, and keeps a small copy on the TV. It asks for the same picture again after a week. The server that holds the picture sees the TV's IP address and which picture was asked for, as with any web page. The
request carries no account, no ID and no list of what you watched. The Normal edition loads nothing from the web and shows
the title without that picture. Anyone who can see the TV can see the row while it is open.

## The setup tools

The scripts in `tools/` run on your computer or phone and talk to your TV over ADB on your own network. They send
nothing to us. If you use [`PROMPT.md`](PROMPT.md) with a coding assistant, what that assistant sees is handled under its
own provider's policy.

## Children

The app collects no personal data from anyone, children included.

## Changes and contact

When the app starts handling data differently, this page changes first and the date above moves. Questions:
[Telegram](https://t.me/TordroidCleanYourTV) or this repository's issues.
