# Input: review of my-guitar, 29 December 2026

my-guitar exists, so this review takes the place of a brief. It covers every file on the main branch at 7e03de9. There are no open issues. The files were read by Claude, which also wrote most of them; a second Claude reviewed the code before it was merged.

## What the product is for
A guitar on an Android phone that is played with the fingers on the screen and sounds like one, clean or through a real amp and cabinet model. It works offline, is free and needs no account.

## What Radek decided
The words of the first version are kept in `first-version.md` in this folder. In short:
* 19 Dec: open source under the GPL is fine.
* 29 Dec: build the first working version. Effects only from VST or LV2 plugins. A native Android app, offline, free, no sign-in.
* 29 Dec: you play the neck on the screen, not a connected guitar.
* 29 Dec: no separate area for strumming, fret 0 has this role; it keeps its size and fixed place, and the freed space widens the other frets.
* 29 Dec: horizontal only. The right hand plays: thumb for bass and chords, four fingers for the melody. The left hand switches the type of chord.
* 29 Dec: the lowest two or three strings play chords, starting with two; the touched note is the root. By default a key is chosen, such as A minor, and each fret plays the chord of that key. Several ways to switch.
* 29 Dec: a fret outside the key plays root and fifth.
* 29 Dec: a held note sounds and fades as on a guitar. A small move both ways is vibrato, strings bend, a tap with a pull is louder. The amounts are tuned by playing.

## What he said about the first version
On his phone the sound came at once and did not crackle. Not answered yet: whether Electric sounds good, how it works with headphones, and whether vibrato, bends and pulls feel right.

## What exists and works
The README and the tests describe it. In short: the neck, the strings with vibrato, bends and pulls, chords in a key, nine chord buttons, one amp and one cabinet as LV2 plugins, saved settings, English and Polish, licences in the app.

## What is known to be missing or weak
* Acoustic is a bare string without the body of a guitar.
* One amp and one cabinet. No overdrive, reverb, delay, presets or models of other amps. The README of 19 Dec named GxSD1, GxPlexi, NAM, AIDA-X, reverb and delay as next steps, then adding one's own plugin and Google Play.
* No recording: what is played is gone.
* Only standard tuning. Keys only major and natural minor.
* No permanent signing key: each update needs the old app removed first, and the settings are lost.
* Other apps: the app does not ask Android for the sound (audio focus) and plays over music and calls.
* The app is made for Android 15 (API 35). Google Play asks for Android 16 (API 36) from new apps.
* The neck can't be played with a screen reader. The screen can't be mirrored for a left-handed player.
* The delay from touch to sound is shown in part, but has no target.
* "Companion / teacher" was named once in the first Android manifest, next to the microphone. Nothing says what it is.

## Not here
The app-shell prototype, `sound-vst-plan.md`, the 11 tickets and `native/host-test` were made in another tool and are not in this repository. When they come, they are compared with the specification.

## Every file
- .github/workflows | builds and tests every change, runs it on an emulated phone, shared safety checks
- .github/SECURITY.md | how to report a weakness, shared text of the lab
- .github/dependabot.yml | weekly updates of the build actions
- .gitignore | keeps built plugins and fetched sources out
- LICENSE | GPL 3
- README.md | install, build, tests, signing
- app/build.gradle.kts | how the app is built and signed; API 26 to 35, arm64 only
- app/src/main/AndroidManifest.xml | one horizontal screen, no permissions
- app/src/main/assets/licences.txt | licences of all parts, shown in the app
- app/src/main/cpp | the engine: strings, amp chain, output, plugin host
- app/src/main/java/com/myguitar/app | the screen, touch rules, chords, settings
- app/src/main/res | texts in English and Polish, icon, colours of the start
- app/src/test/java/com/myguitar/app | tests of touch, chords and plugin files
- build.gradle.kts | versions of the build tools
- gradle.properties | settings of the build
- gradle/wrapper/gradle-wrapper.properties | version of Gradle
- scripts/build_plugins_arm64.sh | builds amp, cabinet and host library for the phone
- scripts/fetch_deps.sh | fetches their sources at fixed versions
- settings.gradle.kts | names the one module of the build
- tests/native | tests of the engine with the real plugins, on Linux
- tests/phone/check.sh | installs and plays the app on an emulated phone
- third_party/README.md | where the parts of others come from, and their licences
