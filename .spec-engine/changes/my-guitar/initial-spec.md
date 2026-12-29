# Initial specification: my-guitar

From the review alone (`input.md`), before the research. It names every module and what it does. Nobody approves it; it shows what to research. What the first version does in detail is in `first-version.md`.

## Module: fretboard
The neck on the screen and what the fingers do on it: tap, hold, strum on fret 0, slide, vibrato, bend and pull. A small neck moves the visible part.

Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, existing app/src/main/java/com/myguitar/app/PlayScreen.kt, owner https://github.com/rutkala-personal/my-guitar/blob/7e03de99c2dd64fd2d2f5c8be2f6667dda70b598/.spec-engine/changes/my-guitar/initial-spec.md

## Module: strings
The sound of the string itself: in tune, with a natural length, softer or harder.

Source: existing app/src/main/cpp/karplus_strong.cpp, existing README.md

## Module: chords
Whole chords from the lowest strings, in a key, and several ways to change their type while playing.

Source: existing app/src/main/java/com/myguitar/app/Chords.kt, owner https://github.com/rutkala-personal/my-guitar/blob/7e03de99c2dd64fd2d2f5c8be2f6667dda70b598/.spec-engine/changes/my-guitar/initial-spec.md

## Module: effects
What makes it electric: overdrive, amp, cabinet, reverb and delay, all as plugins, and their settings.

Source: existing app/src/main/cpp/plugin_chain.cpp, existing app/src/main/cpp/lv2_host.cpp, owner https://github.com/rutkala-personal/my-guitar/blob/7e03de99c2dd64fd2d2f5c8be2f6667dda70b598/.spec-engine/changes/my-guitar/initial-spec.md

## Module: audio output
Sound at once and without gaps, with headphones, calls and other apps, never too loud.

Source: existing app/src/main/cpp/audio_engine.cpp

## Module: app
The frame around it: start, saved settings, help, languages, licences.

Source: existing app/src/main/java/com/myguitar/app/MainActivity.kt, existing app/src/main/java/com/myguitar/app/Settings.kt, existing app/src/main/res

## Module: install and update
How the app gets on a phone and stays up to date without losing settings.

Source: existing .github/workflows/android.yml, existing app/build.gradle.kts, existing README.md

## Module: sounds
Ready sounds such as clean and crunch, own ones that are kept, and models of real amps and cabinets with their licences.

Source: existing README.md, existing third_party/README.md

## Module: add a plugin
Taking in a plugin, amp model or cabinet recording of one's own.

Source: existing README.md

## Module: companion
Named once as "companion/teacher". Helps to learn and practise; what it does is open.

Source: existing app/src/main/AndroidManifest.xml

