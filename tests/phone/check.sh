#!/usr/bin/env bash
# Installs the app on a connected phone or emulator, plays it, and checks what
# is on the screen. Prints small screenshots as text, to read them from a log.
set -euo pipefail
apk="$1"
app=com.myguitar.app
shots="${SHOTS:-$(mktemp -d)}"

screen() { # all texts and states now on the screen
  adb exec-out uiautomator dump /dev/tty 2>/dev/null | sed 's/<node/\n<node/g'
}
fail() {
  echo "FAILED: $*"
  screen | grep -oE '(text|content-desc)="[^"]+"' || true
  shot failed
  adb logcat -d -t 400 | grep -iE 'myguitar|AndroidRuntime|linker|DEBUG|AAudio' | tail -80 || true
  exit 1
}
# Closes what Android itself puts over the app: its one-time tip about full
# screen, and messages that another app of a slow emulator hangs.
clear_way() {
  local now
  now=$(screen)
  if grep -q 'text="my-guitar isn' <<< "$now"; then fail "the app hangs"; fi
  if grep -q "isn't responding\|isn&apos;t responding" <<< "$now"; then tap_text Wait "$now"; fi
  if grep -q 'text="Got it"' <<< "$now"; then tap_text "Got it" "$now"; fi
}
# grep -q stops reading early, which would fail the pipe: so no pipes into it.
shows() { grep -qE "$1" <<< "$(screen)"; }
see() {
  for _ in $(seq 20); do
    clear_way
    if shows "$1"; then echo "ok: $2"; return; fi
    sleep 1
  done
  fail "$2"
}
not_see() { if shows "$1"; then fail "$2"; else echo "ok: $2"; fi; }
tap_text() { # the text, and the screen where it was already seen: a second look can miss a tip that still moves
  local b
  b=$(echo "${2:-$(screen)}" | grep -E "text=\"$1\"" | grep -oE 'bounds="[^"]+"' | head -1 | grep -oE '[0-9]+' | tr '\n' ' ') || true
  [ -n "$b" ] || fail "no button $1"
  # shellcheck disable=SC2086
  set -- $b
  adb shell input tap $((($1 + $3) / 2)) $((($2 + $4) / 2))
}
board() { # left top right bottom of the fretboard
  screen | grep 'content-desc="Fretboard' | grep -oE 'bounds="[^"]+"' | grep -oE '[0-9]+' | tr '\n' ' '
}
shot() {
  adb exec-out screencap -p > "$shots/$1.png"
  if [ -n "${CI:-}" ]; then
    convert "$shots/$1.png" -resize 900x900 -quality 55 "$shots/$1.jpg"
    echo "SHOT-BEGIN $1"; base64 -w 2000 "$shots/$1.jpg"; echo "SHOT-END $1"
  fi
}
# How many sounds of the app Android is playing now; silence of ours counts too.
playing() {
  local pid
  pid=$(adb shell pidof $app)
  grep -cE "AudioPlaybackConfiguration.*/$pid .*state:started" <<< "$(adb shell dumpsys audio)" || true
}
neck_strip() { # a picture of the small neck
  local x y x2 y2
  read -r x y x2 y2 <<< "$(screen | grep 'content-desc="Place on the neck' | grep -oE 'bounds="[^"]+"' | grep -oE '[0-9]+' | tr '\n' ' ')"
  adb exec-out screencap -p > "$shots/full.png"
  convert "$shots/full.png" -crop "$((x2 - x))x$((y2 - y))+$x+$y" +repage "$shots/$1.png"
  echo "$((x + (x2 - x) * 7 / 10)) $((y + (y2 - y) / 2))"
}
differs() { [ "$(compare -metric AE "$shots/$1.png" "$shots/$2.png" null: 2>&1 | cut -d' ' -f1 | cut -d. -f1)" != 0 ]; }
alive() { [ -n "$(adb shell pidof $app)" ] || fail "the app is not running"; }
open() { adb shell am start -W -n $app/.MainActivity >/dev/null; }

adb install -r "$apk"
adb logcat -c
adb shell settings put global hide_error_dialogs 1 # hangs and crashes of ours are read from the log
open
see 'content-desc="Fretboard' "the play screen opens"
sleep 3
not_see 'Trying again|Starting the sound' "the sound output is open"

read -r l t r b <<< "$(board)"
adb shell input tap $((l + (r - l) / 2)) $((t + (b - t) / 4)) &
sleep 0.25; shot melody; wait
[ $((r - l)) -gt $((b - t)) ] || fail "the app is not horizontal"
# The lowest string, fret 5: a whole chord.
adb shell input tap $((l + (r - l) * 69 / 100)) $((b - (b - t) / 12)) &
sleep 0.25; shot chord; wait
tap_text Electric
sleep 2
not_see 'not complete' "the amp and the cabinet are loaded"
adb shell input swipe $((l + 40)) $((t + 20)) $((l + 40)) $((b - 20)) 300
sleep 0.3
echo "-- output level, from Android:"
adb shell dumpsys media.audio_flinger | grep -iA12 'signal power history' | head -40 || true
tap_text Sound
see 'text="Tone"' "the sound settings open"
screen | grep -oE 'text="(Sound delay|Version)[^"]+"' || true
shot settings
# It is at the end of the settings, below the edge of a small screen.
adb shell input swipe $(((l + r) / 2)) $((t + (b - t) * 3 / 4)) $(((l + r) / 2)) $((t - 100)) 300
sleep 1
tap_text "Licences and source code"
see 'text="[^"]*GNU General Public License' "the licences can be read"
tap_text Close
sleep 1
tap_text Close

# A slow drag on the B string: a bend.
adb shell input swipe $((l + (r - l) * 69 / 100)) $((t + (b - t) / 4)) $((l + (r - l) * 69 / 100)) $((t + (b - t) / 2)) 2500 &
sleep 2.4; shot bend; wait
tap_text "A minor"
see 'text="From the key"' "the chord settings open"
shot chords
tap_text "From the key, with sevenths"
tap_text Close
sleep 1
shot sevenths
alive

[ "$(playing)" -gt 0 ] || fail "Android does not see the app playing"
adb shell input keyevent HOME
# Android tells an app that it left the screen once the next screen is ready,
# after 10 seconds at the latest. A slow emulator can need most of that.
left=$SECONDS
until [ "$(playing)" -eq 0 ]; do
  if [ $((SECONDS - left)) -gt 15 ]; then
    adb shell dumpsys activity activities | grep -A25 "$app/.MainActivity" | grep -iE 'state=|stopped=|visible' | head -8 || true
    fail "the sound goes on after leaving the app"
  fi
  sleep 1
done
echo "ok: leaving the app stops the sound (after $((SECONDS - left)) s)"
sleep 3 # the app looks after a lost output every second; now it must not
[ "$(playing)" -eq 0 ] || fail "the sound came back while the app was away"
echo "ok: it stays off"
open
see 'content-desc="Fretboard' "the app comes back"
sleep 2
[ "$(playing)" -gt 0 ] || fail "the sound does not come back"
echo "ok: the sound comes back"

at=$(neck_strip neck-before)
# shellcheck disable=SC2086
adb shell input tap $at
sleep 1
neck_strip neck-moved > /dev/null
differs neck-before neck-moved || fail "the small neck does not move the place"
adb shell am force-stop $app
open
see 'content-desc="Fretboard' "the app starts again"
sleep 3
not_see 'Trying again|Starting the sound|not complete' "the sound works after a restart"
neck_strip neck-after > /dev/null
if differs neck-moved neck-after; then fail "the place on the neck was not remembered"; fi
echo "ok: the place on the neck was remembered"
screen | grep -E 'text="Electric"|checked="true"|selected="true"' | cut -c1-400
grep -qE '(checked|selected)="true"[^/]*(/>)?[^/]*text="Electric"|text="Electric"[^>]*(checked|selected)="true"' <<< "$(screen | tr -d '\n')" \
  && echo "ok: Electric was remembered" || fail "Electric was not remembered"
if grep -E "FATAL EXCEPTION|Fatal signal|ANR in $app" <<< "$(adb logcat -d)"; then fail "the app crashed or hung"; fi
echo "PHONE CHECK PASSED"
