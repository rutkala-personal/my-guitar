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
see() {
  for _ in $(seq 20); do
    if screen | grep -qE "$1"; then echo "ok: $2"; return; fi
    sleep 1
  done
  fail "$2"
}
not_see() { if screen | grep -qE "$1"; then fail "$2"; else echo "ok: $2"; fi; }
tap_text() {
  local b
  b=$(screen | grep -E "text=\"$1\"" | grep -oE 'bounds="[^"]+"' | head -1 | grep -oE '[0-9]+' | tr '\n' ' ') || true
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
alive() { [ -n "$(adb shell pidof $app)" ] || fail "the app is not running"; }
open() { adb shell am start -W -n $app/.MainActivity >/dev/null; }

adb install -r "$apk"
adb logcat -c
open
sleep 5
# Android's own tip about full screen, once per phone.
if screen | grep -q 'text="Got it"'; then tap_text "Got it"; fi
see 'content-desc="Fretboard' "the play screen opens"
sleep 3
not_see 'Trying again|Starting the sound' "the sound output is open"

read -r l t r b <<< "$(board)"
adb shell input tap $((l + (r - l) / 2)) $((t + (b - t) / 4)) &
sleep 0.25; shot portrait; wait
tap_text Electric
sleep 2
not_see 'not complete' "the amp and the cabinet are loaded"
adb shell input swipe $((r - 60)) $((t + 20)) $((r - 60)) $((b - 20)) 300
sleep 0.3
echo "-- output level, from Android:"
adb shell dumpsys media.audio_flinger | grep -iA12 'signal power history' | head -40 || true
tap_text Sound
see 'text="Tone"' "the sound settings open"
screen | grep -oE 'text="(Sound delay|Version)[^"]+"' || true
shot settings
tap_text Close

adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
sleep 3
read -r l t r b <<< "$(board)"
adb shell input swipe $((r - 90)) $((t + 20)) $((r - 90)) $((b - 20)) 250
shot landscape
alive

adb shell input keyevent HOME
sleep 2
open
see 'content-desc="Fretboard' "the app comes back"
adb shell am force-stop $app
open
see 'content-desc="Fretboard' "the app starts again"
sleep 3
not_see 'Trying again|Starting the sound|not complete' "the sound works after a restart"
screen | grep -E 'text="Electric"|checked="true"|selected="true"' | cut -c1-400
screen | tr -d '\n' | grep -qE '(checked|selected)="true"[^/]*(/>)?[^/]*text="Electric"|text="Electric"[^>]*(checked|selected)="true"' \
  && echo "ok: Electric was remembered" || fail "Electric was not remembered"
if adb logcat -d | grep -E 'FATAL EXCEPTION|Fatal signal'; then fail "the app crashed"; fi
echo "PHONE CHECK PASSED"
