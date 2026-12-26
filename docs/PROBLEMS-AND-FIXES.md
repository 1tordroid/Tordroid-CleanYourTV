<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# Problems we hit on the Xiaomi TV X Pro 43 (2025), and how each was fixed

The TV: Xiaomi TV X Pro 43 (2025) - Android reports model `MiTV-MZTU0`,
codename `river`. Google TV on Android 14 (build family `UKN1.240806.017`, `V816.0.26.x`), MediaTek
MT5896, 2 GB RAM, 32-bit userspace, 4K panel with a 1080p UI. All of this was tested over ADB and with the real
remote on 28 November 2026. The story in date order is in [HISTORY](HISTORY.md).

## a. Disabling Google TV's home made the YouTube button dead

**What happened.** The usual CleanYourTV setup disables Google TV's launcher
(`com.google.android.apps.tv.launcherx`). After that, the YouTube button did nothing.

**Why.** The YouTube button sends `KEYCODE_BUTTON_3` (190). The system's global-key map sends that key to
launcherx's `GlobalKeyListener_Receiver`, not to the app on screen. With launcherx disabled, nobody receives it.

**Fix.** Keep launcherx enabled, but stop it from running in the background with two app-ops
(`RUN_ANY_IN_BACKGROUND` and `RUN_IN_BACKGROUND` set to `ignore`) and the restricted standby bucket. The YouTube
button then works the way the TV maker intended.

## b. A key helper made held volume step once, and broke the Settings button

**What happened.** CleanYourTV's answer to (a) was its key helper (`InputKeyService` with an `app_keys` entry for
the YouTube button). The YouTube button worked, but holding Volume + or - moved one step per press, and the
Settings button misbehaved.

**Why.** Any accessibility service that filters key events puts an input filter in front of the keys. While that
filter is active, the system's key repeat stops. This is not specific to CleanYourTV: a button-mapper app does the
same. Upstream issue [#3360](https://github.com/Gathin23/cleanyourtv/issues/3360), still open.

**Fix.** No key filter anywhere. The YouTube button is handled by launcherx itself (see a), so no helper has to
filter keys. The Settings button goes to `mitv.service`, which needs `com.xiaomi.tvqs.overseas.y24` enabled (the
MZTU0 debloat list disables it).

## c. With launcherx enabled, Home always opened Google TV's home

**What happened.** Once launcherx was enabled again, the Home button opened Google TV's home, even with the
CleanYourTV launcher holding the Home role and `cmd package set-home-activity` answering `Success`.

**Why.** On this Google TV 14 build, Home is resolved by intent priority, and the saved default Home is ignored.
launcherx has the highest priority, so it wins whenever it is enabled.

**Fix.** A small accessibility service that does **not** filter keys and reads the TV's app page only while the rocket closes apps. It only
hears window events from launcherx and from the CleanYourTV launcher. When Google TV's home appears, it opens the
CleanYourTV launcher. In the fork's app (beta) it is built into the launcher as the **Home button helper**
(`com.tordroid.cleanyourtv/com.gathin.tvhome.HomeRedirectService`; `com.gathin.tvhome/.HomeRedirectService` in
3.6.0-tordroid.5 and before).

## d. The first redirect missed Google TV's home

**What happened.** The first version waited for a window-state event naming `HomeActivity`. Sometimes Home showed
Google TV's home and nothing happened.

**Why.** Google TV does not always send a window-state event when it brings its home back. Sometimes only its root
`FrameLayout` changes (a content or focus event).

**Fix.** Also listen to content and focus events from launcherx, and treat its root `FrameLayout` changing as
"home is back". A 700 ms pause between redirects stops it from firing twice.

## e. The next version closed Google TV's Settings panel

**What happened.** With (d) in place, the Settings button opened Google TV's settings panel, and a split second
later the helper closed it by opening the launcher.

**Why.** The settings panel (`DashboardActivity` / `DashboardHandler`) is also a launcherx window, and its own
`FrameLayout` changes looked like "home is back".

**Fix.** Remember when a launcherx window other than home opens (a "panel"), and ignore its content changes until
the CleanYourTV launcher or Google TV's real home comes to the front again.

<img src="tordroid/settings-panel.webp" width="480" alt="Google TV's settings panel opened by the Settings button over CleanYourTV; app rows, the profile picture and notifications are blurred">

## f. After a restart, Google TV's home shows for a few seconds

**What happens.** After the TV restarts, or after the launcher itself is restarted, Google TV's home is on screen
for a few seconds before CleanYourTV appears.

**Why.** The helper can only act once Android has started it, and Android starts accessibility services a little
after the first home screen.

**Status.** It can still happen while the TV starts, and goes away once the helper is running. With
3.7.0-tordroid.9 a restart of our Xiaomi Google TV opened straight into CleanYourTV.

**The flash after each Home press** is fixed since 3.7.0-tordroid.9: while Home opens, a still picture of your own
Home covers the screen. Since 3.8.0-tordroid.11 that picture is there right after a restart too, and Home also comes back
on its own after an update of the app. It needs the **Tordroid CleanYourTV Home button** helper switched on in Accessibility.

## The final working setup

- CleanYourTV (Tordroid CleanYourTV) installed and set as Home.
- No key filter anywhere: CleanYourTV's `InputKeyService` and `HomeKeyService` off, no button mapper.
- launcherx enabled, with `RUN_ANY_IN_BACKGROUND` and `RUN_IN_BACKGROUND` set to `ignore` and the standby bucket set
  to restricted.
- `com.xiaomi.tvqs.overseas.y24` enabled for the Settings button.
- The Home button helper switched on in Settings > Accessibility.

Result: the YouTube button, Home, held volume and the Settings button all work. The commands are in
[GUIDE-ADB-FROM-PHONE](GUIDE-ADB-FROM-PHONE.md).

## What CleanYourTV alone could not do here

Upstream CleanYourTV could give either a working YouTube button (with its key helper) or a held volume that ramps
and a working Settings button (without it), but not both on this TV. With launcherx enabled and no helper, Home
went to Google TV's home. The Home button helper, which filters no keys, is what makes all four work at once.
