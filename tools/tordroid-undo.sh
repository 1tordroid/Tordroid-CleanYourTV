#!/usr/bin/env bash
# Tordroid-CleanYourTV: undo tools/tordroid-setup.sh (macOS and Linux).
# Tordroid - https://tordroid.com | GitHub: https://github.com/1tordroid | CleanYourTV by Gathin, MIT licence.
#
# With a state file: puts back exactly what that setup run changed (packages, app-ops, standby bucket, Home,
# accessibility list). With --all (no state file needed): re-enables every package in the debloat list, sets Google
# TV's launcher and voice app back to normal background rules, and takes the Home button helper off the list.
# Never uninstalls anything.
#
# Usage: tools/tordroid-undo.sh [--dry-run] [<state file>]        (no file: the newest one next to this script)
#        tools/tordroid-undo.sh [--dry-run] --all <tv ip>[:port]
set -uo pipefail

DRY=0; ALL=0; ARG=""
for a in "$@"; do
  case "$a" in
    --dry-run|-n) DRY=1 ;;
    --all) ALL=1 ;;
    -h|--help) sed -n '2,12p' "$0"; exit 0 ;;
    *) ARG="$a" ;;
  esac
done
HERE="$(cd "$(dirname "$0")" && pwd)"
LIST="${LIST:-$HERE/../examples/xiaomi-tv-a-pro-2026/debloat-tordroid.txt}"
GTV=com.google.android.apps.tv.launcherx
VOICE=com.google.android.katniss

stop() { echo; echo "STOPPED: $1"; exit 1; }
ok() { echo "   OK      $1"; }
skip() { echo "   SKIPPED $1"; }
command -v adb >/dev/null 2>&1 || stop "adb was not found. Install Google's SDK Platform-Tools and put adb on PATH."

STATE=""
if [ "$ALL" = 1 ]; then
  TV="$ARG"
  [ -n "$TV" ] || read -r -p "The TV's IP address: " TV
else
  STATE="$ARG"
  if [ -z "$STATE" ]; then STATE=$(ls -t "$HERE"/tordroid-state-*.txt 2>/dev/null | head -n 1); fi
  [ -n "$STATE" ] && [ -f "$STATE" ] || stop "no state file found. Pass one, or --all <tv ip> to undo everything in the list."
  echo "Undo list: $STATE"
  TV=$(sed -n 's/^serial=//p' "$STATE" | head -n 1)
fi
case "$TV" in *:*) SERIAL="$TV" ;; *) SERIAL="$TV:5555" ;; esac

tv() { adb -s "$SERIAL" shell "$1" </dev/null 2>&1 | tr -d '\r'; }
run() {
  if [ "$DRY" = 1 ]; then echo "   would run: adb shell $1"; return; fi
  local out; out=$(tv "$1")
  case "$out" in *Exception*|*Error*|*Unknown*|*"not found"*) echo "   CHECK   $2 - the TV answered: $out" ;; *) ok "$2" ;; esac
}

adb connect "$SERIAL"
echo '   The TV may show "Allow debugging?". Choose Allow.'
S=""
for i in $(seq 1 30); do S=$(adb -s "$SERIAL" get-state 2>&1 | tr -d '\r'); [ "$S" = device ] && break; sleep 2; done
[ "$S" = device ] || stop "the TV did not accept the connection ($S)."

bucket_name() { case "$1" in 10) echo active ;; 20) echo working_set ;; 30) echo frequent ;; 40) echo rare ;; 45) echo restricted ;; *) echo "" ;; esac; }

if [ "$ALL" = 1 ]; then
  echo; echo "== Re-enabling every package in the list"
  while IFS= read -r raw; do
    p="${raw%%#*}"; p="$(printf '%s' "$p" | tr -d ' \t\r')"
    [ -n "$p" ] || continue
    tv "pm path $p" | grep -q '^package:' || { skip "$p is not on this TV"; continue; }
    run "pm enable $p" "$p enabled"
  done < "$LIST"
  echo; echo "== Normal background rules for Google TV's launcher and voice app"
  for p in "$GTV" "$VOICE"; do
    tv "pm path $p" | grep -q '^package:' || { skip "$p is not on this TV"; continue; }
    run "cmd appops set $p RUN_ANY_IN_BACKGROUND default" "$p RUN_ANY_IN_BACKGROUND default"
    if [ "$p" = "$GTV" ]; then
      run "cmd appops set $p RUN_IN_BACKGROUND default" "$p RUN_IN_BACKGROUND default"
      run "am set-standby-bucket $p active" "$p standby bucket active"
    fi
  done
  run "cmd appops write-settings" "app-ops saved"
  echo; echo "== Home button helper off"
  NOW=$(tv 'settings get secure enabled_accessibility_services')
  LEFT=$(printf '%s' "$NOW" | tr ':' '\n' | grep -v -e '^null$' -e '^$' -e HomeRedirectService | paste -sd: -)
  if [ "$LEFT" != "$NOW" ]; then
    if [ -n "$LEFT" ]; then run "settings put secure enabled_accessibility_services $LEFT" "helper taken off the list"
    else run "settings put secure enabled_accessibility_services ''" "helper taken off the list"; fi
  else skip "the helper was not on"; fi
else
  echo; echo "== Putting back what the setup changed"
  APPOPS=0
  # Newest change first.
  while IFS= read -r line; do
    case "$line" in \#*|"") continue ;; esac
    key="${line%%=*}"; value="${line#*=}"
    case "$key" in
      disabled) run "pm enable $value" "$value enabled again" ;;
      enabled) run "pm disable-user --user 0 $value" "$value disabled again, as it was" ;;
      "appop "*)
        set -- $key
        run "cmd appops set $2 $3 $value" "$2 $3 back to $value"; APPOPS=1 ;;
      "bucket "*)
        pkg="${key#bucket }"; name=$(bucket_name "$value")
        if [ -n "$name" ]; then run "am set-standby-bucket $pkg $name" "$pkg standby bucket back to $name"
        else skip "$pkg standby bucket was $value, which cannot be set back by hand; Android manages it"; fi ;;
      home_before)
        case "$value" in
          *ResolverActivity*|"") skip "Home before was '$value'; left as it is" ;;
          */*) run "cmd package set-home-activity --user 0 $value" "Home back to $value" ;;
          *) skip "Home before was '$value'; left as it is" ;;
        esac ;;
      accessibility_services)
        if [ -z "$value" ] || [ "$value" = null ]; then run "settings put secure enabled_accessibility_services ''" "accessibility list back to empty"
        else run "settings put secure enabled_accessibility_services $value" "accessibility list back as it was"; fi ;;
      accessibility_enabled)
        case "$value" in 0|1) run "settings put secure accessibility_enabled $value" "accessibility_enabled back to $value" ;; esac ;;
    esac
  done < <(grep -v '^#' "$STATE" | awk '{ a[NR] = $0 } END { for (i = NR; i > 0; i--) print a[i] }')
  [ "$APPOPS" = 1 ] && run "cmd appops write-settings" "app-ops saved"
fi
echo
if [ "$DRY" = 1 ]; then echo "Dry run finished: nothing on the TV was changed."
else echo "Undo finished. Restart the TV once, then switch debugging off in Developer options."; fi
