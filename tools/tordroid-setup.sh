#!/usr/bin/env bash
# Tordroid-CleanYourTV: the whole TV setup for macOS and Linux, over ADB, with a saved undo.
# Tordroid - https://tordroid.com | GitHub: https://github.com/1tordroid | CleanYourTV by Gathin, MIT licence.
#
# The same steps as tools/tordroid-setup.ps1 (read its header): on a MiTV-MZTU0, debloat with
# examples/xiaomi-tv-a-pro-2026/debloat-tordroid.txt (only packages the TV has, never uninstalled; the setup wizard
# is skipped when it owns the saved Wi-Fi). On any other model that list is not used: the script names the lists in
# examples/ that mention the model, and tools/disable.sh applies one with its own checks. Then Google TV's launcher enabled but kept from running in the background,
# Xiaomi quick settings enabled, Google's voice app kept but not in the background, Tordroid CleanYourTV as Home, its
# Home button helper on and the key-filtering helpers off. Every change goes into a state file next to this script
# (tordroid-state-<tv address>-<date>.txt); tools/tordroid-undo.sh reads it.
#
# Needs: adb (Google's SDK Platform-Tools) on PATH; Network or Wireless debugging on in the TV's Developer options.
# Usage: tools/tordroid-setup.sh [--dry-run] [<tv ip>[:port]]
#   --dry-run  reads the TV and prints every command instead of running it; nothing changes, no file is written.
set -uo pipefail

DRY=0
TV=""
for arg in "$@"; do
  case "$arg" in
    --dry-run|-n) DRY=1 ;;
    -h|--help) sed -n '2,16p' "$0"; exit 0 ;;
    *) TV="$arg" ;;
  esac
done
HERE="$(cd "$(dirname "$0")" && pwd)"
EXAMPLES="$HERE/../examples"
TESTED_MODEL=MiTV-MZTU0
TESTED_LIST="$EXAMPLES/xiaomi-tv-a-pro-2026/debloat-tordroid.txt"
LIST="${LIST:-}"
# The ready-made APK is com.tordroid.cleanyourtv from 3.6.0-tordroid.6 on; older ones (and CleanYourTV itself) are
# com.gathin.tvhome. The one on the TV is picked after connecting. The classes stay in com.gathin.tvhome either way,
# so components are always spelled in full.
LAUNCHER=com.tordroid.cleanyourtv
OLD_LAUNCHER=com.gathin.tvhome
CLS=com.gathin.tvhome
GTV=com.google.android.apps.tv.launcherx
QS=com.xiaomi.tvqs.overseas.y24
VOICE=com.google.android.katniss
WIZARD=com.google.android.tungsten.setupwraith
FAILED=0
STATE=""

stop() {
  echo; echo "STOPPED: $1"
  if [ -n "$STATE" ] && [ -f "$STATE" ]; then echo "What was changed so far is in $STATE; tools/tordroid-undo.sh $STATE puts it back."
  else echo "Nothing on the TV was changed after this point."; fi
  exit 1
}
step() { echo; echo "== $1"; }
ok() { echo "   OK      $1"; }
failed() { echo "   FAILED  $1"; FAILED=$((FAILED + 1)); }
skip() { echo "   SKIPPED $1"; }

command -v adb >/dev/null 2>&1 || stop "adb was not found. Install Google's SDK Platform-Tools and put adb on PATH."
[ -f "${LIST:-$TESTED_LIST}" ] || stop "the debloat list ${LIST:-$TESTED_LIST} is missing."
if [ -z "$TV" ]; then read -r -p "The TV's IP address (Settings > Network & Internet, for example 192.168.1.50): " TV; fi
case "$TV" in *[!0-9A-Za-z.:-]*|"") stop "'$TV' does not look like an IP address." ;; esac
case "$TV" in *:*) SERIAL="$TV" ;; *) SERIAL="$TV:5555" ;; esac

tv() { adb -s "$SERIAL" shell "$1" </dev/null 2>&1 | tr -d '\r'; }
run() { if [ "$DRY" = 1 ]; then echo "   would run: adb shell $1"; else tv "$1" >/dev/null; fi; }
has() { tv "pm path $1" | grep -q '^package:'; }
off() { tv "pm list packages -d $1" | grep -qx "package:$1"; }
appop() { local m; m=$(tv "cmd appops get $1 $2" | sed -n "s/.*$2: \([a-z_]*\).*/\1/p" | head -n 1); echo "${m:-default}"; }
save() { [ "$DRY" = 1 ] || printf '%s=%s\n' "$1" "$2" >> "$STATE"; }

step "Connecting to $SERIAL"
adb connect "$SERIAL"
echo '   The TV may show "Allow debugging?". Select "Always allow from this computer" and choose Allow.'
S=""
for i in $(seq 1 30); do
  S=$(adb -s "$SERIAL" get-state 2>&1 | tr -d '\r')
  [ "$S" = device ] && break
  [ $((i % 5)) = 1 ] && echo "   waiting for the TV ($S)..."
  sleep 2
done
[ "$S" = device ] || stop "the TV did not accept the connection ($S). Check the address, that debugging is on, and answer the prompt on the TV."
ok connected
MODEL=$(tv 'getprop ro.product.model')
echo "   model: $MODEL, Android $(tv 'getprop ro.build.version.release'), build $(tv 'getprop ro.build.display.id')"
if ! has "$LAUNCHER" && has "$OLD_LAUNCHER"; then LAUNCHER=$OLD_LAUNCHER; fi
HELPER=$LAUNCHER/$CLS.HomeRedirectService

if [ "$DRY" = 0 ]; then
  STATE="$HERE/tordroid-state-$(printf '%s' "$SERIAL" | tr -c '0-9A-Za-z.-' '_')-$(date +%Y%m%d-%H%M%S).txt"
  echo "# Tordroid-CleanYourTV state before setup; tools/tordroid-undo.sh reads this." > "$STATE"
  save serial "$SERIAL"; save time "$(date +%Y-%m-%dT%H:%M:%S)"
  ok "undo list: $STATE"
fi
save note_home_role_before "$(tv 'cmd role get-role-holders android.app.role.HOME')"
save note_assistant_role_before "$(tv 'cmd role get-role-holders android.app.role.ASSISTANT')"

step "1. Debloat (disable, never uninstall)"
if [ -z "$LIST" ] && [ "$MODEL" = "$TESTED_MODEL" ]; then LIST="$TESTED_LIST"; fi
if [ -z "$LIST" ]; then
  skip "the tested list is for $TESTED_MODEL, and this TV is ${MODEL:-unknown}"
  FOUND=""
  if [ -n "$MODEL" ]; then FOUND=$(cd "$EXAMPLES" && grep -liwF -e "$MODEL" -- */tv.json */debloat.txt | cut -d/ -f1 | sort -u); fi
  if [ -n "$FOUND" ]; then
    echo "   Lists that mention this model. Read the top of one before you use it:"
    printf '%s\n' "$FOUND" | while IFS= read -r d; do echo "     TV_HOST=$SERIAL tools/disable.sh examples/$d/debloat.txt"; done
  else
    echo "   No list names this model. Look for your TV in examples/README.md or on https://cleanyour.tv/tvs"
  fi
  LIST=/dev/null
fi
WIFI_OWNER=$(tv "dumpsys wifi | grep -o 'cname=[^ ]*' | sort -u")
while IFS= read -r raw; do
  p="${raw%%#*}"; p="$(printf '%s' "$p" | tr -d ' \t\r')"
  [ -n "$p" ] || continue
  case "$p" in "$GTV"|"$QS"|"$VOICE"|"$LAUNCHER"|"$OLD_LAUNCHER") skip "$p is kept on purpose"; continue ;; esac
  has "$p" || { skip "$p is not on this TV"; continue; }
  off "$p" && { ok "$p was already off"; continue; }
  if [ "$p" = "$WIZARD" ] && printf '%s' "$WIFI_OWNER" | grep -q setupwraith; then
    skip "$p owns the saved Wi-Fi network; disabling it would take the TV off Wi-Fi (forget and re-join the network first)"
    continue
  fi
  run "pm disable-user --user 0 $p"
  [ "$DRY" = 1 ] && continue
  if off "$p"; then save disabled "$p"; ok "$p disabled"; else failed "$p could not be disabled"; fi
done < "$LIST"

step "2. Google TV's launcher: enabled for the YouTube button, kept from running in the background"
if ! has "$GTV"; then skip "$GTV is not on this TV"; else
  if off "$GTV"; then save enabled "$GTV"; run "pm enable $GTV"; fi
  for op in RUN_ANY_IN_BACKGROUND RUN_IN_BACKGROUND; do
    save "appop $GTV $op" "$(appop "$GTV" "$op")"
    run "cmd appops set $GTV $op ignore"
  done
  save "bucket $GTV" "$(tv "am get-standby-bucket $GTV")"
  run "am set-standby-bucket $GTV restricted"
  run "cmd appops write-settings"
  if [ "$DRY" = 0 ]; then
    if off "$GTV"; then failed "still disabled"; else ok enabled; fi
    if [ "$(appop "$GTV" RUN_ANY_IN_BACKGROUND)" = ignore ] && [ "$(appop "$GTV" RUN_IN_BACKGROUND)" = ignore ]; then ok "background running blocked"; else failed "background app-ops not set"; fi
    B=$(tv "am get-standby-bucket $GTV")
    if [ "$B" = 45 ]; then ok "standby bucket restricted"; else skip "standby bucket reads $B (Android exempts some system apps; the app-ops are what count)"; fi
  fi
fi

step "3. Xiaomi quick settings, for the Settings button"
if ! has "$QS"; then skip "$QS is not on this TV"
elif ! off "$QS"; then ok "already enabled"
else
  save enabled "$QS"; run "pm enable $QS"
  [ "$DRY" = 1 ] || { if off "$QS"; then failed "still disabled"; else ok enabled; fi; }
fi

step "4. Google's voice app: kept, but not running in the background"
if ! has "$VOICE"; then skip "$VOICE is not on this TV"; else
  save "appop $VOICE RUN_ANY_IN_BACKGROUND" "$(appop "$VOICE" RUN_ANY_IN_BACKGROUND)"
  run "cmd appops set $VOICE RUN_ANY_IN_BACKGROUND ignore"
  run "cmd appops write-settings"
  [ "$DRY" = 1 ] || { if [ "$(appop "$VOICE" RUN_ANY_IN_BACKGROUND)" = ignore ]; then ok set; else failed "app-op not set"; fi; }
fi

step "5. Tordroid CleanYourTV as Home"
if ! has "$LAUNCHER"; then
  skip "Tordroid CleanYourTV is not installed yet: download it from https://cleanyourtv.tordroid.com/, then run this again"
else
  save home_before "$(tv 'cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME' | tail -n 1)"
  if [ "$DRY" = 1 ]; then run "cmd package set-home-activity --user 0 $LAUNCHER/$CLS.MainActivity"
  else
    OUT=$(tv "cmd package set-home-activity --user 0 $LAUNCHER/$CLS.MainActivity")
    case "$OUT" in *Success*) ok "set as Home" ;; *) failed "the TV answered: $OUT" ;; esac
  fi
  # Auto edition only (it asks for REQUEST_INSTALL_PACKAGES): let it install its own updates, and make it its own
  # installer of record, so Android 12+ installs even the first update without a prompt.
  if [ "$(tv "dumpsys package $LAUNCHER | grep -c 'android.permission.REQUEST_INSTALL_PACKAGES'")" != 0 ]; then
    run "appops set $LAUNCHER REQUEST_INSTALL_PACKAGES allow"
    run "pm set-installer $LAUNCHER $LAUNCHER"
    ok "Auto edition: installs its own updates"
  fi
fi

step "6. The Home button helper on, key filters off"
BEFORE=$(tv 'settings get secure enabled_accessibility_services')
HAS_HELPER=0
has "$LAUNCHER" && [ "$(tv "dumpsys package $LAUNCHER | grep -c HomeRedirectService")" != 0 ] && HAS_HELPER=1
KEEP=$(printf '%s' "$BEFORE" | tr ':' '\n' | grep -v -e '^null$' -e '^$' -e HomeRedirectService \
  -e '^\(com\.gathin\.tvhome\|com\.tordroid\.cleanyourtv\)/\(com\.gathin\.tvhome\)\?\.\(Input\|Home\)KeyService$' | paste -sd: -)
OTHERS=$(printf '%s' "$KEEP" | tr ':' '\n' | grep -v -e '^com\.gathin\.tvhome/' -e '^com\.tordroid\.cleanyourtv/' | paste -sd, -)
if [ -n "$OTHERS" ]; then
  echo "   These other accessibility services stay on: $OTHERS"
  echo "   If one is a button mapper, switch it off yourself: any key filter stops held volume from repeating (#3360)."
fi
[ "$HAS_HELPER" = 1 ] || skip "this version of the app has no Home button helper; get Tordroid CleanYourTV from https://cleanyourtv.tordroid.com/"
WANT="$KEEP"
if [ "$HAS_HELPER" = 1 ]; then WANT="${KEEP:+$KEEP:}$HELPER"; fi
if [ "$WANT" != "$BEFORE" ]; then
  save accessibility_services "$BEFORE"
  save accessibility_enabled "$(tv 'settings get secure accessibility_enabled')"
  if [ -n "$WANT" ]; then run "settings put secure enabled_accessibility_services $WANT"; run "settings put secure accessibility_enabled 1"
  else run "settings put secure enabled_accessibility_services ''"; fi
fi
if [ "$DRY" = 0 ]; then
  NOW=$(tv 'settings get secure enabled_accessibility_services')
  if [ "$HAS_HELPER" = 1 ]; then case "$NOW" in *HomeRedirectService*) ok "Home button helper on" ;; *) failed "helper not in the list" ;; esac; fi
  case "$NOW" in *InputKeyService*|*HomeKeyService*) failed "a key helper is still on" ;; *) ok "no CleanYourTV key filter on" ;; esac
fi

echo
if [ "$DRY" = 1 ]; then echo "Dry run finished: nothing on the TV was changed, no file was written."; exit 0; fi
echo "Undo list: $STATE"
echo "Undo: tools/tordroid-undo.sh \"$STATE\""
if [ "$FAILED" -gt 0 ]; then echo "Finished with $FAILED failed check(s)."; exit 1; fi
echo "Done. Check with the real remote: Home, the YouTube button, the Settings button, and hold Volume +."
echo "Then switch debugging off again in the TV's Developer options."
