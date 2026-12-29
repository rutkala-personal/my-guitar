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

## What was approved and tried before, 14 to 19 December
From the record of the tool used then. It is kept outside this public repository because it also holds private notes; these are its facts about the product. Radek's later words win.

Kept, and not in the app yet:
* Tunings: standard, Drop D, DADGAD, each up to 12 semitones lower or higher; open strings follow the tuning.
* The number of visible frets can be set, 3 to 12.
* Ready sounds in the manner of Metallica and Eric Johnson, and a full list of genres. In the old app the list was short and changed no sound.
* The sound plan he said yes to ("Do all from the list you proposed"): amps, cabinet and overdrive from Guitarix (GxSD1, GxPlexi, GxBlueAmp, GxUltraCab, GxMicroAmp); amp models of the NAM and AIDA-X kind; reverb and delay from MDA. Later the sampler Sfizz, more Guitarix parts (GxSupersonic, GxCreamMachine, fuzz pedals), and recorded cabinets. GxUltraCab takes no recorded cabinet; Jester's Brutal Pack was named as a free one.
* He wants to get plugins, "you or me", and add them to the app.
* Settings: hidden panels for guitar, playing, frets, sound, tuning, presets; a way back to the defaults.
* Offered in Google Play, phone in the hand, offline, free, no sign-in. Order of what matters: usable, free, fast. The greatest risk is delay.
* A guitar teacher that listens or sees, advises, guides and shows things: "Finish VST sound first, companion after", as a part with its own questions.
* From an older app, 14 December: exercises such as fast licks and a famous solo, shown note by note, with play and pause, 40 to 180 beats a minute, a loop, a mode that follows the player, and a neck that moves along.

Replaced by his words of 29 December:
* Upright neck, now horizontal only.
* A strip of strings at the bottom for strumming, now fret 0.
* Two modes, tap only or hold and strum, now one: a tap sounds, and held frets sound when fret 0 is strummed.

Changed by Claude in the first version, not asked for:
* Two arrows that move the neck by one fret or smoothly: now a small neck to drag.
* Settings that wait for "Apply": now each change is heard at once.

**Rejected:** on 19 December the sound was two strings made by a formula (Karplus-Strong), acoustic and electric, without any plugin. Radek: "No, it is bad quality of effect. I think i would consider only vst for other guitar effects". Today's app has real amp and cabinet plugins, but its string is still made by a formula of the same family. Radek has not judged that sound yet.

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
- third_party/README.md | says in one sentence what is fetched there
