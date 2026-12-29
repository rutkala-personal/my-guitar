# Software requirements specification: my-guitar

**Approved by Radek on 29 December 2026** ("Yes, approve and merge", on a card in the project; pull request 5). Two things stay open and are not decided by this: whether Electric sounds good enough, and when and where the app is offered later (`questions.md`). The text follows the recommendations there and names the question. The permanent key is put off.

**Changed on the same day, with Radek's yes** ("Add all eight", `approvals.md`). The framework got a list of standard elements for musical instruments, so the step was opened again and compared with it (`elements.md`). Eight points were added: PRA-1, PRF-3, PRF-6, FRB-18, STR-6, SAF-1, STD-2 and PLG-5. Everything else is as approved before.

**Four parts were Claude's proposals and are approved with it.** Radek can still change or strike each one. They are marked "proposal 1" to "proposal 4":
1. Recording what you play, with the last two minutes always kept (module recording).
2. A metronome, and playing along with a sound file of your own (module practice tools).
3. You add amp models and cabinet recordings as files; a new plugin program comes with an update of the app (module add a plugin).
4. MIDI to other music devices, late (module midi).

Smaller proposals inside the other parts have "proposal" as a source.

## 1. Introduction

### 1.1 Purpose
my-guitar is a guitar in the phone. You play the neck on the screen with your fingers, and it sounds like a real guitar, clean or through a real amp. Type: software, a musical instrument for Android.
It solves one thing: to play and try something out at once, without a guitar, cables, an account or the internet.

### 1.2 Scope
It does: the neck and its touch, the strings, chords for one hand, amps, cabinets and effects as plugins, ready and own sounds, tunings, recording, practice tools and later a companion that helps to learn.
It does not: process a connected guitar, need an account, show advertising, sell anything, or send anything over the network.
What matters most, in this order: usable, free, fast (Radek, 16 December).

### 1.3 Product perspective
The first playable version exists and is on the main branch. This text extends it to the whole product. It runs alone on the phone. Outside are only Android, headphones or a speaker, files the player picks, and later a MIDI device.

### 1.4 Product functions
- strings: how one string sounds, and in which pitch
- fretboard: the neck, and what each finger does
- chords: whole chords from the lowest strings
- effects: overdrive, amp, cabinet, reverb, delay
- audio output: sound at once, without gaps and never too loud
- app: settings, help, languages, licences
- install and update: how the app comes to the phone and stays current
- sounds: ready sounds and own ones
- add a plugin: amp models and cabinets of one's own
- tunings: other notes for the open strings
- recording: keep what was played
- practice tools: metronome and something to play along with
- midi: connect other music devices
- companion: exercises, later a teacher

### 1.5 User characteristics
- The player. Plays guitar or wants to, holds the phone sideways, the right hand plays, the left hand switches. Wants sound at once. May do everything in the app; there is no other role.
- The maintainer. Claude, with Radek's yes for keys, money, publishing and what the product does.

### 1.6 Limitations
- Effects come only from VST or LV2 plugins. LV2 plugins are known to run inside an Android app (R-39, R-78); for VST no way was looked for.
- Everything is free, and what is inside must fit the GPL 3.
- Amp models and cabinets from TONE3000 may not be shipped with the app without its written permission (R-98, R-101).
- A finger on the glass gives no pressure, so loudness comes from its movement (R-10).
- The phone's touch alone takes about 20 ms (R-61). Bluetooth headphones add much more (R-60). The app can't remove either.

### 1.7 Assumptions and dependencies
- Confirmed by Radek: native Android, offline, free, no sign-in, GPL; the neck on the screen is the instrument; horizontal only; the right hand plays.
- Needed from outside: the plugins and sources named in `scripts/fetch_deps.sh`, the Android build tools, GitHub for building.

### 1.8 Apportioning of requirements
Nothing is dropped, only ordered. The backlog holds the order of the single issues.
- Release 1, built: neck, touch, chords in a key, one amp and cabinet, settings, English and Polish.
- Release 2, sounds like a guitar: better strings (recordings, if Radek wants them), overdrive and second amp, reverb and delay, ready and own sounds, calls and other apps, measured delay and gaps, no loss of saved work.
- Release 3, everything on the neck: tunings, visible frets, left-handed, muting, more chords, recording, copy to a new phone, help.
- Release 4, your own gear: amp models, recorded cabinets, own files, more pedals, metronome, playing along.
- Release 5, Google Play, if Radek wants it (Q-2); it needs the permanent key: what the store asks for, screen reader, tablets and small windows, crash reports.
- Release 6: exercises, then MIDI, then the teacher with its own questions.

### 1.9 Definitions
- LV2: an open standard for audio plugins. VST: the usual standard on computers.
- Amp model: a file that imitates one real amp, of the NAM or AIDA-X kind.
- Cabinet recording: a short sound file (impulse response) that imitates a loudspeaker and its room.
- Sampler: a plugin that plays recorded notes.
- Root: the note a chord is built on. Key: the notes and chords that belong together, such as A minor.
- dBFS: loudness below the highest level a phone can play. -1 dBFS is just under it.
- dp: the unit of size on Android; 48 dp are about 9 mm.

## 2. References
- `input.md`: review of the product and what was approved before. `first-version.md`: what the first version does in detail.
- `research.md`: findings R-1 to R-150. `questions.md`: open questions.
- LV2, the Android quality guidelines, WCAG 2.2 AA, WHO and ITU-T H.870 on safe listening, GPL 3, ISO/IEC/IEEE 29148:2018, ISO/IEC 25010:2023.

## 3. Specified requirements

### 3.1 External interfaces
- Touch: up to ten fingers at once, with their movement.
- Sound out: speaker, cable, USB or Bluetooth.
- Files in, picked by the player: amp models, cabinet recordings, a backing track, saved sounds.
- Files out, by the player's wish: recordings, saved sounds.
- MIDI in and out, later.
- No network, no camera, no location, no contacts. A microphone only if the teacher needs one, and only after a question to Radek.

### 3.2 Functions

#### Core: strings
##### Feature: sound of a string
- **STR-1** Electric sounds like a real guitar string played with a finger or pick. Radek first plays today's build. If its string is not good enough for him, the notes come from recordings of a real guitar, played by a sampler plugin (Q-1). STR-6 to STR-9 then hold for the new string by the same tests. He hears the old and the new string side by side; the old one goes only after his yes.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-21, R-22, R-26, proposal
  Status: new
- **STR-2** Acoustic sounds like an acoustic guitar with its wooden body, not like a bare string. It gets recorded notes too when a recording with a proven licence is found; until then today's string gets a body.
  Source: existing app/src/main/cpp/karplus_strong.cpp, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-24, R-25, proposal
  Status: change
- **STR-3** Electric gives the amp the plain sound of an electric guitar, as from its cable, so that amps and amp models react as they do to a real guitar.
  Source: existing app/src/main/cpp/plugin_chain.cpp, R-22
  Status: change
- **STR-4** The hardest stroke is at least 6 dB louder than the softest and measurably brighter, and no two neighbouring steps differ by more than 1 dB.
  Source: existing app/src/main/cpp/karplus_strong.cpp, proposal
  Status: change
- **STR-5** The same note played again and again does not sound like a machine: two strokes in a row are never exactly the same.
  Source: existing app/src/main/cpp/karplus_strong.cpp, proposal
  Status: change
##### Feature: pitch and length
- **STR-6** Every fret of every string is in tune within 1 cent, with A at 440 Hz.
  Source: existing tests/native, existing app/src/main/cpp/karplus_strong.cpp, R-149, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md
  Status: built
- **STR-7** A held note fades by itself, low strings longer than high ones.
  Source: existing tests/native, existing app/src/main/cpp/karplus_strong.cpp, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **STR-8** Bends and vibrato move the pitch without a new stroke, a click or a step.
  Source: existing app/src/main/cpp/karplus_strong.cpp, existing tests/native, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **STR-9** A string plays one note at a time; the new one replaces the old one without a click.
  Source: existing app/src/main/cpp/karplus_strong.cpp, existing tests/native
  Status: built

#### Core: fretboard
##### Feature: the neck
- **FRB-1** The neck has six strings and frets 0 to 22, with marks at the usual frets and two at fret 12.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, existing app/src/main/java/com/myguitar/app/PlayScreen.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **FRB-2** Fret 0 keeps its size and place while the rest of the neck moves.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **FRB-3** A small neck below shows where you are; dragging it moves the neck.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt
  Status: built
- **FRB-4** A tap on either end of the small neck moves by one fret; holding it moves on smoothly.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md
  Status: new
- **FRB-5** The number of visible frets is a setting, 3 to 12, 7 at first. When a choice makes the frets narrower than 48 dp on this phone, the app says so.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-12, R-16, proposal
  Status: new
- **FRB-6** Left-handed: a setting mirrors the neck and the chord buttons.
  Source: R-4, proposal
  Status: new
- **FRB-7** The neck can show note names, or only the notes of the chosen key; both can be switched off.
  Source: R-17, proposal
  Status: new
##### Feature: playing
- **FRB-8** A touch on a fret sounds at once; several fingers sound together.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **FRB-9** A note on a melody string sounds while the finger holds it and stops when it lifts. Open strings, a note left with a quick pull, and chords ring on.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **FRB-10** Crossing the strings on fret 0 strums them, each with the highest fret held on it, or open.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **FRB-11** Sliding along a string plays each fret on the way and ends in tune, however fast the slide. Today a very fast slide skips some.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, proposal
  Status: change
- **FRB-12** A small move both ways along the string is vibrato.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md, R-2
  Status: built
- **FRB-13** Dragging slowly across the string bends the note up, never down: a whole tone for the distance to the next string, three semitones at most.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md, R-9, R-1, proposal
  Status: built
- **FRB-14** A tap with a quick pull is louder, the more the faster.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md, R-10
  Status: built
- **FRB-15** Lifting one of two fingers on a string sounds the other one softly, like a pull-off.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt
  Status: built
- **FRB-16** Muting: a way to play short, dull notes, as with the palm on the bridge, that never takes a touch on fret 0 away from strumming. The gesture is chosen by a trial in the design.
  Source: R-5, R-33, proposal
  Status: new
- **FRB-17** The amounts for vibrato, bend and pull each have a slider that starts at a middle value and is heard at once. The middle value is set after Radek has played with it.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md, proposal
  Status: new
- **FRB-18** A touch that Android takes back, such as a swipe of the system, ends its note at once and quietly, and no note stays on. It never counts as a stroke.
  Source: existing app/src/main/java/com/myguitar/app/Fretboard.kt, R-15, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md
  Status: change
- **FRB-19** While you play, the edges of the screen belong to the neck; the system's own swipes need a second swipe.
  Source: existing app/src/main/java/com/myguitar/app/MainActivity.kt, R-7, R-14
  Status: change
- **FRB-20** A short vibration when a string is struck can be switched on; it is off at first.
  Source: R-8, proposal
  Status: new

#### Core: chords
##### Feature: chord strings
- **CHD-1** The lowest two strings play whole chords; the touched note is the root. None or three can be chosen in the settings.
  Source: existing app/src/main/java/com/myguitar/app/Chords.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **CHD-2** In the chosen key each fret plays the chord of that key, A minor at first.
  Source: existing app/src/main/java/com/myguitar/app/Chords.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md, R-30
  Status: built
- **CHD-3** When the type comes from the key, a fret outside the key plays root and fifth. Its name is always dimmed.
  Source: existing app/src/main/java/com/myguitar/app/Chords.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **CHD-4** Each chord fret shows its name; this can be switched off.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt
  Status: built
- **CHD-5** A chord sounds from low to high like a short strum, ends the one before, and never cuts a melody note.
  Source: existing app/src/main/cpp/karplus_strong.cpp, existing app/src/main/java/com/myguitar/app/Fretboard.kt
  Status: built
- **CHD-6** A tap sounds the chord at once from low to high. A quick pull after the tap strums it again: towards the high strings down, towards the low ones up; the faster, the shorter the strum.
  Source: R-29, proposal
  Status: new
##### Feature: change the type
- **CHD-7** The left hand holds one of nine buttons and changes the type while it holds. Two other ways: the key with sevenths, or the last button stays.
  Source: existing app/src/main/java/com/myguitar/app/Chords.kt, existing app/src/main/java/com/myguitar/app/PlayScreen.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md, proposal
  Status: built
- **CHD-8** The buttons can be exchanged for others: at least sus2, add9, 6, m6, 9, 7sus4, augmented and diminished seventh.
  Source: R-34, R-37, proposal
  Status: new
- **CHD-9** A chord can stand on another bass note, written with a slash such as C/G. How the bass is chosen while playing is found by a trial in the design.
  Source: R-32, R-36, proposal
  Status: new
- **CHD-10** More keys: harmonic minor, so that E7 belongs to A minor, and the modes from Dorian to Locrian.
  Source: proposal
  Status: new
- **CHD-11** Own chords: name one, choose its notes on the neck, and put it on a button.
  Source: R-31, proposal
  Status: new

#### Core: effects
##### Feature: the chain
- **EFF-1** Electric goes through an amp and a cabinet, both real LV2 plugins.
  Source: existing app/src/main/cpp/plugin_chain.cpp, existing app/src/main/cpp/lv2_host.cpp, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **EFF-2** The chain is overdrive, amp, cabinet, delay, reverb. Each can be switched off, exchanged for another of its kind, and set. Acoustic uses delay and reverb, not the amp.
  Source: existing app/src/main/cpp/plugin_chain.cpp, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-39, R-41, proposal
  Status: change
- **EFF-3** The parts of the first set: GxSD1 as overdrive, GxPlexi and GxBlueAmp as amps, GxUltraCab as cabinet, and the reverb and delay of MDA.
  Source: existing app/src/main/cpp/plugin_chain.cpp, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-42
  Status: change
- **EFF-4** An amp model file of the NAM or AIDA-X kind can take the place of the amp, always followed by a cabinet.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-43, R-96
  Status: new
- **EFF-5** A cabinet can be a recorded one, from a free set whose licence allows shipping it.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-99
  Status: new
- **EFF-6** The most used controls of each part are sliders with plain names, with a value and a way back to the start value. The others are under "more".
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, R-51, R-50, proposal
  Status: change
- **EFF-7** Changing a part or its settings while a note sounds makes no click and no gap longer than 50 ms.
  Source: proposal
  Status: new
- **EFF-11** After the first set come GxMicroAmp, then GxSupersonic, GxCreamMachine and the fuzz pedals of the same maker.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md
  Status: new
##### Feature: when a part fails
- **EFF-8** A part that can't load is named on the screen. Electric then plays without it and says so; it never silently plays clean.
  Source: existing app/src/main/cpp/plugin_chain.cpp, existing app/src/main/java/com/myguitar/app/PlayScreen.kt
  Status: built
- **EFF-9** A part that needs more power than the phone has is switched off, named, and the rest goes on.
  Source: proposal
  Status: new
- **EFF-10** Each part is told the true sample rate of the phone. A model, cabinet or recording made for another rate is converted, so it sounds the same on every phone.
  Source: existing app/src/main/cpp/audio_engine.cpp, R-44, R-56, proposal
  Status: change

#### Core: audio output
##### Feature: sound at once
- **AUD-1** The app measures the delay of its sound output and shows it, or says that this phone does not report it.
  Source: existing app/src/main/cpp/audio_engine.cpp, existing app/src/main/java/com/myguitar/app/PlayScreen.kt
  Status: built
- **AUD-2** With Bluetooth headphones a short note says that the sound comes late and a cable is better. It appears once for each pair of headphones.
  Source: R-59, R-60, R-62, proposal
  Status: new
- **AUD-3** When headphones are plugged in or out, sound works again on the new output within two seconds, without a restart; a note that was sounding ends.
  Source: existing app/src/main/cpp/audio_engine.cpp, R-57, proposal
  Status: change
##### Feature: with others
- **AUD-4** The app asks Android for the sound when you play and gives it back when you leave. In a call or when another app takes over it goes silent, and it comes back by the next touch.
  Source: R-64, R-65
  Status: new
- **AUD-5** "Play along with other apps" is a setting: then music from another app goes on under the guitar.
  Source: proposal
  Status: new
- **AUD-6** Leaving the app ends the sound; coming back brings it back.
  Source: existing app/src/main/java/com/myguitar/app/MainActivity.kt, R-69
  Status: built
##### Feature: never too loud
- **AUD-7** The app never goes above -1 dBFS, whatever the chain does.
  Source: existing app/src/main/cpp/audio_engine.cpp, existing tests/native
  Status: built
- **AUD-8** Changing from one ready sound to another does not change the loudness by more than 3 dB.
  Source: proposal
  Status: new
- **AUD-9** When headphones are pulled out, everything stops: notes, metronome and backing track. The speaker stays silent until the next touch.
  Source: existing app/src/main/cpp/audio_engine.cpp, R-58, R-63, proposal
  Status: change

#### Core: app
##### Feature: settings
- **APP-1** Sound, chords, neck place and all settings are kept after closing.
  Source: existing app/src/main/java/com/myguitar/app/Settings.kt
  Status: built
- **APP-2** Settings are in groups: guitar, playing, neck, chords, sound, tuning, sounds. Each change is heard at once while you play.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, proposal
  Status: change
- **APP-3** Each group has a way back to its start values, which can be undone.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, proposal
  Status: new
- **APP-4** Own sounds, chords and settings come back on a new phone through the phone's own backup; this is tried on an emulated phone. Own amp models, cabinets and recordings are too large for it: they are named as missing, and can be copied out as files.
  Source: existing app/src/main/AndroidManifest.xml, R-71, proposal
  Status: change
##### Feature: getting to know it
- **APP-5** The first start shows the neck at once, with three short hints: play here, strum here, hold these for chords. They go away by playing and can be called again.
  Source: proposal
  Status: new
- **APP-6** A help page explains each way to play with a picture. It works offline.
  Source: proposal
  Status: new
- **APP-7** The licences of everything inside, and where the source is, can be read in the app.
  Source: existing app/src/main/assets/licences.txt, existing app/src/main/java/com/myguitar/app/MainActivity.kt
  Status: built
- **APP-8** A page "About" shows the version, an address for questions, and that the app collects nothing.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, proposal
  Status: change

#### Core: install and update
##### Feature: get it
- **INS-1** Only a change of the main branch that passed every test gives an app file. It installs on a phone with Android 8 or newer and a 64-bit ARM processor, and stays available.
  Source: existing .github/workflows/android.yml, existing app/build.gradle.kts, proposal
  Status: change
- **INS-2** The app is signed with one permanent key, so an update goes over the old version and keeps everything. Radek put this off on 29 December; until he takes it up again, an update needs the old app removed first, and the settings are lost.
  Source: existing README.md, R-81
  Status: new
- **INS-3** Every version has a higher number than the one before.
  Source: existing app/build.gradle.kts, R-82
  Status: built
- **INS-4** Until Google Play, the app is offered on GitHub, as now (Q-2), and installing from there goes on working under Google's check of app makers.
  Source: R-83, R-86, R-89, R-90, proposal
  Status: new
##### Feature: Google Play
- **INS-5** When the sounds are in, the app is offered in Google Play (Q-2), free and without advertising.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, proposal
  Status: new
- **INS-6** The build meets what the store asks for: the Android version of the year, a signed bundle, memory pages of 16 KB.
  Source: R-87, R-91
  Status: new
- **INS-7** Large sound files don't make the first download larger than 200 MB; the store delivers them with the app, not later over the network.
  Source: R-78, proposal
  Status: new
- **INS-8** A new version goes to a small group first and can be stopped.
  Source: proposal
  Status: new
- **INS-9** The store page is complete in English and Polish: age group, content rating, data form, no advertising declared, e-mail address, texts and pictures, and a page on data that is also linked in the app.
  Source: proposal
  Status: new
- **INS-10** Before the first release at least 12 testers use the app for 14 days in a row, if the account is personal and new.
  Source: R-92
  Status: new

#### Module: sounds
##### Feature: ready sounds
- **SND-1** A list of ready sounds, each a full setting of guitar, chain and playing: at least clean, warm, blues, crunch, hard rock, metal rhythm, lead, funk, country, jazz, reggae, ambient, and acoustic.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, proposal
  Status: new
- **SND-2** Two of them follow Metallica's rhythm sound and Eric Johnson's lead sound. Their names describe the sound; the text below says what it is modelled on and that the artist has nothing to do with the app.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-97, proposal
  Status: new
- **SND-3** One touch changes the sound, also while playing, and the name of the sound is always visible.
  Source: R-94, proposal
  Status: new
- **SND-4** Any two ready sounds differ by more than 3 dB in at least one octave at equal loudness; a script measures it.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, existing tests/native, proposal
  Status: new
##### Feature: own sounds
- **SND-5** Save the present setting under a name, rename, delete with a way back, and put favourites first.
  Source: R-95, R-100, proposal
  Status: new
- **SND-6** Send a sound as a file and open one. A file that names a part this app does not have says which.
  Source: R-102, proposal
  Status: new

#### Module: add a plugin
##### Feature: own files
- **PLG-1** The player picks amp models (.nam, AIDA-X .json) and cabinet recordings (.wav) through Android's own file window; the app copies them (proposal 3).
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-104, R-105, R-111, proposal
  Status: new
- **PLG-2** Each file is checked before use. A wrong, broken or too large one is refused with the reason, and nothing changes.
  Source: proposal
  Status: new
- **PLG-3** Own files are listed with name and size and can be renamed and deleted. A sound that uses a deleted one says so.
  Source: proposal
  Status: new
- **PLG-4** The app says where free models are found and that their licence is the player's matter. It opens no network connection itself.
  Source: R-93, R-98, proposal
  Status: new
##### Feature: new plugin programs
- **PLG-5** A new plugin program comes with an update of the app, never as a file from the player. Radek names it; it must be made for live sound, have a licence that fits GPL 3 and pass the sound tests.
  Source: R-106, R-107, R-108, R-110, R-49, R-148, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md, proposal
  Status: new

#### Module: tunings
##### Feature: choose a tuning
- **TUN-1** Standard, Drop D and DADGAD can be chosen.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-134
  Status: new
- **TUN-2** The whole guitar can be tuned up or down by up to 12 semitones.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md
  Status: new
- **TUN-3** More tunings: half a step down, open D, open G, open E, and an own one with each string set alone.
  Source: R-133, R-135, proposal
  Status: new
- **TUN-4** Note names, chords and key follow the tuning; chords keep the touched note as their root.
  Source: proposal
  Status: new

#### Module: recording
##### Feature: record
- **REC-1** One button starts and stops a recording. It records what is heard, without a microphone and without a permission: recordings stay in the app's own place and leave it only through sharing (proposal 1).
  Source: R-117, R-123, proposal
  Status: new
- **REC-2** (Proposal 1) The last two minutes of playing are always kept; "keep that" turns them into a recording. They are forgotten when the app is closed.
  Source: R-120, proposal
  Status: new
- **REC-3** With each recording the playing itself is kept, so it can be heard again with another sound.
  Source: R-118, proposal
  Status: new
- **REC-4** Starting or stopping makes no click and no gap in the sound.
  Source: R-45, proposal
  Status: new
- **REC-5** When the phone is full, recording stops, what was recorded so far is kept, and the app says why.
  Source: proposal
  Status: new
- **REC-8** Leaving the app, a call or a lost output ends a running recording, and what was recorded is kept.
  Source: proposal
  Status: new
##### Feature: recordings
- **REC-6** A list with name, day and length: play, rename, cut the ends, delete with a way back.
  Source: proposal
  Status: new
- **REC-7** A recording goes out as a WAV or a small file through Android's own sharing window; the playing goes out as a MIDI file.
  Source: R-121, R-125, proposal
  Status: new

#### Module: practice tools
##### Feature: metronome
- **PRA-1** A metronome from 40 to 240 beats a minute, set by number or by tapping, with the first beat stressed and its own loudness (proposal 2). Each beat can also be seen, the first one stronger.
  Source: R-126, R-145, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md, proposal
  Status: new
- **PRA-2** The click is not in recordings, unless the player wants it.
  Source: R-131, proposal
  Status: new
- **PRA-3** Over ten minutes the click is never more than 1 ms away from its beat.
  Source: proposal
  Status: new
##### Feature: play along
- **PRA-4** The player picks a sound file from the phone and plays along with it; a part of it can be looped (proposal 2).
  Source: R-128, R-129, proposal
  Status: new
- **PRA-5** Its tempo can be changed from 50 to 120 percent without changing its pitch.
  Source: R-127, proposal
  Status: new
- **PRA-6** While a backing track, the metronome or an exercise runs, the screen stays on.
  Source: proposal
  Status: new

#### Module: midi
##### Feature: connect devices
- **MID-1** The app sends what is played as MIDI by cable or Bluetooth (proposal 4), each string on its own channel, so bends stay right.
  Source: R-136, R-138, proposal
  Status: new
- **MID-2** A foot pedal or keyboard that sends MIDI can switch the sound or play notes.
  Source: R-137, proposal
  Status: new
- **MID-3** A device that is pulled out leaves no note hanging.
  Source: proposal
  Status: new

#### Module: companion
##### Feature: exercises
- **CMP-1** An exercise shows the next notes on the neck and plays them: play, pause, 40 to 180 beats a minute, and a loop over a part.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md
  Status: new
- **CMP-2** "Follow me" waits for the player and goes on when the right note is played. The app knows the touched note, so it needs no microphone.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-113, proposal
  Status: new
- **CMP-3** The neck moves along with the exercise.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md
  Status: new
- **CMP-4** Exercises: scales, chord changes, fast licks, and own ones made from a recording. A known solo only when its rights are cleared.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, proposal
  Status: new
##### Feature: teacher
- **CMP-5** A teacher listens to or sees the playing, advises, guides and shows things. It starts only after the sound is done, with its own questions to Radek about the microphone, the network and money.
  Source: owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/input.md, R-114, R-115
  Status: new

### 3.3 Usability requirements
- **USE-1** Horizontal only on phones. On tablets, open foldables and in small windows, where Android no longer allows this, the neck uses the space it gets and stays playable.
  Source: existing app/src/main/AndroidManifest.xml, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md, R-75
  Status: change
- **USE-2** Buttons and sliders are at least 48 dp. The strings may be closer together, because six of them share the height of the screen; a touch between two strings plays the nearer one.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, R-12, proposal
  Status: change
- **USE-3** Text has a contrast of at least 4.5 to 1, also on the neck.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, R-73
  Status: change
- **USE-4** The app follows light and dark, in the menus and pages. The neck keeps its wood in both.
  Source: existing app/src/main/res, R-74, proposal
  Status: change
- **USE-5** Every button and setting is read aloud with its name and state. With the screen reader on, each string can be chosen and fretted by swipes and played by a double tap.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, R-13, proposal
  Status: change
- **USE-6** English, and Polish on a Polish phone. No message mixes languages; today some faults of the sound are in English only. A language can be added without changing the program.
  Source: existing app/src/main/res, existing app/src/main/cpp/audio_engine.cpp, proposal
  Status: change
- **USE-7** Going back works as everywhere in Android: it closes a page first, then the app.
  Source: existing app/src/main/java/com/myguitar/app/MainActivity.kt, R-76, R-77
  Status: change
- **USE-8** Buttons, pages and movement are those of Android.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, proposal
  Status: change
- **USE-9** Empty, waiting and broken states each say what happened and what to do, in every list and on the neck.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, proposal
  Status: change

### 3.4 Performance requirements
- **PRF-1** From the moment the app gets a touch to the moment the sound leaves for the speaker: target 10 ms, never more than 20 ms, on Radek's phone with speaker or cable, measured by the app. The finger's way through the glass comes on top.
  Source: existing app/src/main/cpp/audio_engine.cpp, R-53, R-54, R-61, R-66, proposal
  Status: change
- **PRF-2** This time varies by 1 ms at best and never by more than 3 ms while playing.
  Source: R-53, R-55, proposal
  Status: new
- **PRF-3** No gap in the sound in ten minutes of playing six strings with the full chain on Radek's phone, the only one this is promised for so far. Before it is promised for others, the weakest one is named and tried. Buffer and sample rate fit the phone.
  Source: R-55, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md, proposal
  Status: new
- **PRF-4** The neck is playable within two seconds after the first tap on the icon; a longer wait for sound files is shown.
  Source: existing app/src/main/java/com/myguitar/app/MainActivity.kt, proposal
  Status: change
- **PRF-5** Movement on the screen runs at 60 pictures a second while six fingers play.
  Source: existing app/src/main/java/com/myguitar/app/PlayScreen.kt, proposal
  Status: change
- **PRF-6** Loading, saving and waiting never happen in the function that delivers the sound.
  Source: R-147, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md
  Status: new

### 3.5 Logical database requirements
- **DAT-1** The app keeps everything on the phone and sends nothing itself: settings, own sounds, own chords, own files, recordings, exercises. The phone's own backup, if the player uses it, may copy what APP-4 names. What the player saved is kept until they delete it.
  Source: existing app/src/main/java/com/myguitar/app/Settings.kt, proposal
  Status: change
- **DAT-2** Settings of an older version are taken over by a newer one. What can't be read goes back to its start value, and the rest stays.
  Source: existing app/src/main/java/com/myguitar/app/Settings.kt, proposal
  Status: change
- **DAT-3** Saving never leaves half a file, also when the phone runs out of power.
  Source: proposal
  Status: new

### 3.6 Design constraints
- **CON-1** Effects come only from VST or LV2 plugins.
  Source: existing app/src/main/cpp/lv2_host.cpp, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **CON-2** Native Android app, offline, free, without sign-in, advertising or purchases.
  Source: existing app/src/main/AndroidManifest.xml, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built
- **CON-3** The app and all its parts may be passed on under GPL 3.
  Source: existing app/src/main/assets/licences.txt, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/first-version.md
  Status: built

### 3.7 Standards compliance
- **STD-1** A list names every part, sound file, font and picture of others with version, licence and source, and a script refuses a part that is missing from it.
  Source: existing app/src/main/assets/licences.txt, R-49, proposal
  Status: change
- **STD-2** Parts named after real gear or artists carry the note that the brands belong to others and that their makers have nothing to do with the app.
  Source: R-97, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md
  Status: new
- **STD-3** The files of the build hold no amp model or cabinet from TONE3000 and none without a clear licence.
  Source: existing app/src/main/assets/licences.txt, R-98, R-101
  Status: built

### 3.8 Software system attributes

#### Compatibility
- **CMT-1** Android 8 to the newest version, on phones with a 64-bit ARM processor, tried on the oldest and the newest.
  Source: existing app/build.gradle.kts, existing .github/workflows/android.yml, proposal
  Status: change
- **CMT-2** Runs with memory pages of 4 KB and 16 KB.
  Source: existing app/build.gradle.kts, R-91
  Status: change

#### Reliability
- **REL-1** When a plugin or file makes the app crash, nothing saved is lost. At the next start that part is off and named, and the rest works.
  Source: existing app/src/main/cpp/lv2_host.cpp, proposal
  Status: change
- **REL-2** If the app does crash, the next start says so in plain words and offers to share the report. It sends nothing by itself.
  Source: proposal
  Status: new
- **REL-3** In Google Play less than 1 percent of the players per day see a crash or a freeze. It is looked at after each release; above the limit the release is stopped, and only one that repairs it goes out.
  Source: proposal
  Status: new
- **REL-4** After a call, a lock of the screen or a change of app the player finds everything as it was. Only leaving by the home key is tried today.
  Source: existing app/src/main/java/com/myguitar/app/MainActivity.kt, existing app/src/main/java/com/myguitar/app/Settings.kt, R-72
  Status: change

#### Security
- **SEC-1** The app asks for no permission today. A Bluetooth MIDI device may need one; it is asked only then, and the app works after a no.
  Source: existing app/src/main/AndroidManifest.xml, proposal
  Status: built
- **SEC-2** No network access at all, checked by a script in each build.
  Source: existing app/src/main/AndroidManifest.xml, proposal
  Status: change
- **SEC-3** Files from outside are checked for kind, size and content before a plugin sees them.
  Source: proposal
  Status: new
- **SEC-4** The signing key is only in the secret store of the build and in one copy that Radek keeps.
  Source: existing README.md, R-81
  Status: new
- **SEC-5** Logs and reports hold no names, files or fixed numbers of the device. A mail or report that a player sends by own choice is deleted when it is answered, after a year at the latest.
  Source: proposal
  Status: new
- **SEC-6** A public address tells how to report a weakness.
  Source: existing .github/SECURITY.md
  Status: built
- **SEC-7** The released app holds no test functions.
  Source: existing app/build.gradle.kts, proposal
  Status: change

#### Maintainability
- **MNT-1** Every change is tested by script before it is merged: strings, touch rules, chords, files, and the whole app on an emulated phone. The repository refuses a merge without it.
  Source: existing .github/workflows/android.yml, existing tests/native, proposal
  Status: change
- **MNT-2** Screens, playing rules, sound engine and saved data are apart, and each fact has one owner.
  Source: existing app/src/main/cpp/audio_engine.cpp, existing app/src/main/java/com/myguitar/app/Fretboard.kt, proposal
  Status: change
- **MNT-3** The parts of others are looked at once a month; one with a known weakness is renewed within 30 days.
  Source: existing app/src/main/assets/licences.txt, proposal
  Status: change

#### Flexibility
- **FLX-1** A plugin, a ready sound, a tuning, a chord type or a language can be added without changing the program around it.
  Source: existing app/src/main/cpp/lv2_host.cpp, existing app/src/main/java/com/myguitar/app/Chords.kt, proposal
  Status: change

#### Safety
- **SAF-1** The app never changes the phone's volume. No switch and no choice of a sound changes the loudness by more than 6 dB at once; sliders move it smoothly.
  Source: R-67, owner https://github.com/rutkala-personal/my-guitar/blob/main/.spec-engine/changes/my-guitar/approvals.md, proposal
  Status: new
- **SAF-2** The phone's own count of listening and its warnings go on working; the app does not get around them.
  Source: R-68
  Status: new

### 3.9 Operation, maintenance and retirement
- **OPS-1** A written guide tells how to build, release, take a release back, and renew the key.
  Source: existing README.md, proposal
  Status: change
- **OPS-2** A bad release is taken back by sending out the version before with a higher number.
  Source: R-82, proposal
  Status: new
- **OPS-3** Once a year the app is made ready for the Android version the store asks for.
  Source: R-87
  Status: new
- **OPS-4** Building costs nothing on GitHub for a public repository. Anything that costs money is asked first.
  Source: existing .github/workflows/android.yml, proposal
  Status: built
- **OPS-5** When the app ends, installed copies go on working, because nothing depends on a server. Own sounds and recordings can be taken out as files.
  Source: proposal
  Status: new

## 4. Verification
- Strings, effects, loudness: sound tests on a computer with the real plugins (`tests/native`) measure pitch, length, clicks, level and difference between sounds.
- Whether it sounds good: only Radek's ear, side by side. No number stands for it here.
- Neck, chords, tunings, exercises: touch and chord tests with exact fingers and expected notes.
- Settings, files, recordings, languages, state, going back: a scripted run on an emulated phone, on the oldest and the newest Android.
- Delay, gaps, power: measured by the app on Radek's phone. An emulated phone can't show them.
- Permissions, network, licences, page size: scripts over each built file.
- Screen reader, contrast, target size: the accessibility check of Android, then one try by hand.

## 5. Supporting information
Weak points, as they stood at the approval:
- STR-1 rests on one free recording of an electric guitar that nobody here has heard yet. How many strokes of different strength it holds is not known. For the acoustic guitar no free recording with a proven licence was found.
- How much power amp models need on Radek's phone is not measured (EFF-4, EFF-9).
- The numbers in STR-4, EFF-7, AUD-3, AUD-8, SND-4, PRF-1 to PRF-5, REL-3 and SAF-1 are Claude's proposals, not findings.
- FRB-16, CHD-6 and CHD-9 are ways to play that nobody has tried on glass; each needs a trial in the design.
- APP-2 changes something Radek had passed on 16 and 19 December: settings that wait for "Apply". Now each change is heard at once.
- REC-2 is stated as wanted by players of other apps; Radek has not asked for it.
- SND-2: Radek asked for sounds named Metallica and Eric Johnson. The draft moves the names from the title to the text below it, because of their rights.
- EFF-8: whether Electric plays on or stays silent when its amp can't load was asked in December and never answered. The draft keeps what the app does today: it plays on with a message.
- From January 2027 Google wants to know the maker of installed apps, step by step in all countries (R-89). A free account covers up to 50 phones and needs a payments profile (R-83, R-84). Installing by cable, or a one-time setting on the phone, works without it (R-85, R-86).
- The requirements of the module midi come from other apps only; Radek has not asked for them (proposal 4).
- 9 of the 150 quotes were read through a page reader, not found by a script (`quotes-report.txt`).
- Law outside Google's rules, such as the EU's Cyber Resilience Act, was read only in a law firm's summary (R-80): it does not cover free software that earns no money.
