<sub>Tordroid CleanYourTV - maintained by Tordroid ([tordroid.com](https://tordroid.com) · [github.com/1tordroid](https://github.com/1tordroid)) · based on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) by Gathin (MIT) · Support and releases: [Telegram](https://t.me/TordroidCleanYourTV)</sub>

# How this TV got here

The story of making CleanYourTV work fully on one Xiaomi TV X Pro 43 (2025) (Android model `MiTV-MZTU0`, Google TV on Android 14),
in date order. The
technical detail of each problem is in [PROBLEMS-AND-FIXES](PROBLEMS-AND-FIXES.md).

## 25 October 2026: the first install

CleanYourTV v2.7 went onto the TV. The bloat was disabled over ADB with the debloat list, the CleanYourTV launcher
was installed and made Home, and Google TV's own home (launcherx) was disabled, as the usual setup does.

The YouTube button stopped working, because the TV sends it to launcherx. CleanYourTV's key helper was switched on
with a mapping for the YouTube button, and the button worked again.

## The weeks after

The key helper had a cost. Holding Volume + or - moved one step per press instead of ramping, and the Settings
button misbehaved. Upstream issue [#3360](https://github.com/Gathin23/cleanyourtv/issues/3360) describes the same
thing on other TVs: any accessibility service that filters keys stops the key repeat.

## 28 November 2026: getting all the buttons back

1. **The YouTube button without a helper.** launcherx was enabled again and kept from running in the background
   with two app-ops and the restricted standby bucket. The YouTube button worked natively, and no key filter was
   needed any more.
2. **The Settings button.** It goes to Xiaomi's `mitv.service`, which needs `com.xiaomi.tvqs.overseas.y24`. That
   package was enabled again.
3. **Home went to Google TV.** With launcherx enabled, the Home button opened Google TV's home, whatever the default
   Home setting said.
4. **A helper that does not touch keys.** A small accessibility service, "TV Keys", was written. It listens only to
   window events from launcherx and the CleanYourTV launcher, and opens the launcher when Google TV's home appears.
5. **First fix to the helper.** Google TV did not always announce its home with a window-state event, so the helper
   also watched launcherx's root `FrameLayout`.
6. **Second fix to the helper.** That made it close Google TV's Settings panel a moment after it opened. The helper
   now leaves `DashboardActivity` / `DashboardHandler` alone.
7. **Result.** YouTube button, Home, held volume and the Settings button all worked with the real remote. Google
   TV's home can flash briefly after Home, and for a few seconds after a restart.
8. **The fork.** The same day, the work became Tordroid-CleanYourTV: one app with the Home button helper built into
   the launcher, a first-start card that explains it, "Edit my line" for a personal line under the clock, the
   family theme as the default, guides for people without a computer, and this report.

The helper's logic in the fork is the tested TV Keys logic, moved into the launcher. That merged build passed its
unit tests and lint but had not yet been run on the TV when this was written.
