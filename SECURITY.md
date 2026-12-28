<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# Security

## Tordroid-CleanYourTV (this fork)

Problems in what this fork adds (the Home button helper, Edit my line, the default theme, the ready-made APK)
go to this fork's repository, through its **Security** tab (private vulnerability reporting). Problems in the
upstream launcher or tools go to upstream, as described further down.

**What the app may do.** The Normal edition of Tordroid CleanYourTV has **no `INTERNET` permission** and no network
code, no analytics, no ads and no tracking. It asks for the same small set of permissions as upstream's launcher. It
stores only its settings, your line and the theme files on the TV. The full list of permissions, what each one is for, and what
the app keeps is in the [privacy policy](PRIVACY.md).

**The Auto edition** adds three permissions for one job, updating itself: `INTERNET`, `REQUEST_INSTALL_PACKAGES` and
`UPDATE_PACKAGES_WITHOUT_USER_ACTION`. At most once a day, when Home comes up, it reads this repository's release list
from `api.github.com`, then downloads `update.json` and the Auto APK it names, only from
`github.com/1tordroid/Tordroid-CleanYourTV/releases/download/`. It installs the APK only when its version code is
higher and its SHA-256 matches; Android itself refuses an APK signed with any other key. It sends nothing about you or
the TV, only an ordinary web request with the user agent `Tordroid-CleanYourTV-updater`; like any website, GitHub
sees the TV's IP address, and the downloads come from GitHub's own download servers. The code is
`launcher/app/src/auto/`.

**The accessibility service.** The app contains one accessibility service of its own, the **Home button helper**
(`com.tordroid.cleanyourtv/com.gathin.tvhome.HomeRedirectService`; `com.gathin.tvhome/.HomeRedirectService` in
3.6.0-tordroid.5 and before). It is off until you switch it on in Settings > Accessibility.

- It **does**: receive window events (which screen opened) from Google TV's launcher
  (`com.google.android.apps.tv.launcherx`) and from this app only, and open this launcher when Google TV's home
  screen appears. If you set up a remote button, it also receives them from the app of that button, and opens the app
  you chose. While the rocket closes an app, it also receives them from the TV's settings app, reads
  that app's page there (`canRetrieveWindowContent="true"`) and presses Force stop.
- It **does not**: filter or read your remote's keys (`canRequestFilterKeyEvents="false"`), read any other
  screen, read what you type, or send anything anywhere.

Upstream's optional key helpers (`InputKeyService`, `HomeKeyService`) are still in the app and stay off unless you
switch them on; this fork's guides tell you to leave them off on TVs like the tested Xiaomi TV X Pro 43 (2025).

**Checking the APK.** The APK is signed with this fork's own key, not upstream's. Its release page lists the APK's
SHA-256 checksum, and the signing certificate's SHA-256 fingerprint is
`a609028c5aabd5b187fc8da2362b07ced6bc6837c213b8f6155e4b7e017ffc94` (CN=Tordroid, O=Tordroid). To check a download:

```sh
sha256sum Tordroid-CleanYourTV-<version>.apk            # compare with the release page
apksigner verify --print-certs Tordroid-CleanYourTV-<version>.apk   # compare "Signer #1 certificate SHA-256 digest"
```

On Windows, `certutil -hashfile Tordroid-CleanYourTV-<version>.apk SHA256` gives the checksum. `apksigner` is in the
Android SDK build-tools. Or build it yourself from this repository and compare.

## Upstream CleanYourTV

CleanYourTV talks to TVs over ADB and installs a launcher on them, so a security bug here can
reach people's living rooms. Please report anything you find privately, not in a public issue.

## How to report

Use GitHub's private vulnerability reporting: open the
[Security tab](https://github.com/Gathin23/cleanyourtv/security) and choose **Report a vulnerability**.
Only the maintainer sees the report. If that doesn't work for you, email
[hello@itsgathin.com](mailto:hello@itsgathin.com) with "Security" in the subject.

Please include what is affected (the prompt, a tool in `tools/`, the launcher, a debloat list),
the steps to reproduce it, and what an attacker could do with it.

## What counts

- The launcher (`com.gathin.tvhome`) doing something it shouldn't: reaching the network, exposing
  data to other apps, or being made to open something it shouldn't.
- The tools (`tools/tv.py`, `disable.sh`, `restore.sh`, `theme.sh`, `recovery.py`) running commands
  on a device or computer they weren't pointed at, or mishandling paths and input.
- A debloat list or the prompt leading to a TV that can't be restored with `tools/restore.sh`.
- Anything in a pull request that runs code on a contributor's or maintainer's machine.

ADB itself is powerful by design. Turning on USB or network debugging lets any computer on your
network ask to connect, and the TV asks you to allow it. Turn debugging off when you're done.

## What happens next

You'll get a reply within a few days. Fixes go into `main` with credit to you, unless you'd rather
stay anonymous. Please give a fix a reasonable chance to ship before you publish details.
