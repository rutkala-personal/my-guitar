# Architecture: my-guitar

**Approved by Radek on 29 December 2026** ("Yes, approve and merge", on a card in the project; pull request 6). As that card said, a second Claude then checked it; its technical corrections are in this text. Later the same day the specification got eight more points ("Add all eight", `approvals.md`); the beat marks and the points under "Rules of the sound thread" come from there. The controls it found missing on the screens were added as Radek chose on a second card ("Add them as drawn", `approvals.md`). Building is not part of this approval. Then Claude changed how the string is made, the promise of no gaps and one line on the page Playing (`decisions.md`); Radek has not reviewed that. The text follows the specification `01_SRS.md`. All screens are in `screens.html`; open it in a browser. What is built and what is taken is in `feasibility.md`. The folders and what may use what are in `design.json`.

## 1. Introduction and Goals
What the app must do is in `01_SRS.md`. The order of what matters: usable, free, fast. The design is led by three qualities:
1. Sound at once and without gaps (PRF-1 to PRF-3).
2. A part can be added or fail without touching the rest (FLX-1, REL-1).
3. The neck stays the app (USE-2, APP-2).

Claude takes the recommended decisions and writes them down; what stays with Radek is in `01_SRS.md`, 1.5.

## 2. Architecture Constraints
Native Android, offline, free, no sign-in, GPL 3. Effects only as LV2 plugins. One processor type: 64-bit ARM. Android 8 and newer. Programs are only loaded from the installed app, never from a folder the app can write to (R-106, R-107, R-110).

## 3. System Scope and Context
```mermaid
C4Context
  title my-guitar and what is around it
  Person(player, "Player")
  System(app, "my-guitar", "Android app")
  System_Ext(out, "Speaker or headphones")
  System_Ext(files, "Files of the phone", "amp models, cabinets, backing tracks")
  System_Ext(share, "Other apps", "through Android's sharing window")
  System_Ext(midi, "MIDI device")
  Rel(player, app, "touches the neck")
  Rel(app, out, "sound")
  Rel(player, files, "picks a file")
  Rel(files, app, "copy")
  Rel(app, share, "recordings, sounds")
  BiRel(app, midi, "notes")
```
There is no server and no network.

## 4. Solution Strategy
- **Three layers.** Screens and playing rules in Kotlin, the sound engine in C++, effects as plugins. A touch becomes a small command that goes to the sound thread through a queue without waiting.
- **The core knows no module.** Modules announce themselves to the core: a screen, a source of sound, or a listener. So a module can be added or left out.
- **Tables and small files in place of code** for chord types, tunings, ready sounds, exercises and the list of plugins.
- **What exists stays.** The rules of touch, the chords, the string and the limiter move into their folders. They are not written again.
- **The plugin host is extended.** Today it passes no LV2 features and connects only sound and control ports, and it is mono. It gets the features urid:map, options with the block size, worker and state, the message (atom) ports through which a plugin is given a file, and stereo. Without this neither neural-amp-modeler-lv2 nor zconvo.lv2 starts.

## 5. Building Block View
```mermaid
C4Container
  title Inside the app
  Person(player, "Player")
  Container(ui, "Screens and playing rules", "Kotlin, Compose")
  Container(engine, "Sound engine", "C++, Oboe")
  Container(plugins, "Plugins", "LV2, C++")
  ContainerDb(store, "Files of the app", "JSON, WAV")
  Rel(player, ui, "touch")
  Rel(ui, engine, "commands without waiting")
  Rel(engine, plugins, "sound, block by block")
  Rel(ui, store, "reads and writes")
  Rel(engine, store, "loads recordings; writes through a helper thread")
```

**Core**

| Module | What it holds | Offers to others |
| :--- | :--- | :--- |
| strings | one string as a source of sound: the formula, or recordings through the sampler | `StringSource`: stroke, bend, release, render |
| fretboard | what the fingers do, the neck and its picture | `Strings`, the interface that hears strokes; marks on the neck |
| chords | chord types, keys, own chords | `Chord` |
| effects | the plugin host, the chain of five places, the list of parts | `Chain`, `Part` |
| audio output | the Oboe stream, the command queue, the limiter, calls and headphones | `Engine`, `SoundSource` (mixed in), `SoundTap` (hears the result) |
| app | frame, panel, settings, help, licences, languages | `Module`: a title, a screen, a place in the menu, and where wanted a button on the playing screen or a source of choices for a place in the chain |
| install and update | build, tests, release, list of parts | nothing at run time |

**Modules:** sounds, add a plugin, tunings, recording, practice tools, midi, companion. Each is one folder, implements `Module`, and is found at the start through Java's `ServiceLoader`; a small task of the build writes that list from the classes. In C++ a module adds a `SoundSource` (metronome, backing track) or a `SoundTap` (recorder).

What may use what is in `design.json`. The core never uses a module.

## 6. Runtime View
**A note**
```mermaid
sequenceDiagram
  autonumber
  participant F as Finger
  participant R as Playing rules
  participant Q as Queue
  participant S as Sound thread
  participant O as Output
  F->>R: touch with its time
  R->>Q: stroke, string, pitch, strength, time
  S->>Q: takes all commands before each block
  S->>S: strings, chain, backing track, limiter
  S->>S: taps hear the sound, then the click is added
  S->>O: block
  Note over R,O: time of the touch to time of the output is measured here
```
The order in the sound thread: strings, overdrive, amp, cabinet, delay, reverb, loudness of the sound, backing track, limiter at -1 dBFS, taps, metronome, a last limiter. So a recording holds what is heard, without the click (PRA-2). If the player wants the click in recordings, the metronome is mixed in before the first limiter instead. Acoustic skips overdrive and amp; in the place of the cabinet zconvo.lv2 plays the recorded wooden body, once one is found. With an amp model a cabinet always follows (EFF-4). The sound is stereo from the delay on.

**Changing a part while it sounds** (EFF-7). A helper thread loads the new part. A part with a file is run together with its worker until the plugin reports the file as loaded; if it reports none within five seconds, the old part stays and the message names the file. Then the helper thread plays silence through the new part once. Then the sound thread fades from the old part to the new one in 10 ms, and the helper thread removes the old one.

**A part that crashes the app** (REL-1). Parts start one after the other. Before a part starts, its name is written to a small file; after five seconds of clean sound, or when the app is left normally, the name is removed. If a name is still there at the next start, that part stays off and is named. For a later crash, on every Android version, a small handler for crashes of native code notes which part was running. Where Android gives its own report of the crash, it is read as well; from which version it names the library is to be checked when this is built.

**A part that is too slow** (EFF-9). The sound thread measures each part. If a part needs more than half of the time of a block for one second, it is bypassed with a fade and named. If all together need more than 80 percent of the block for one second, the part that needs most is bypassed. The numbers are proposals; the trial on the phone sets them.

**Calls, headphones, leaving.** The app asks Android for the sound at the first stroke. When it is taken away, all strings end, a recording is closed, and the next touch asks again. When an output disappears, the stream closes, everything ends, and the new output opens silent.

**The last two minutes** (REC-2). A tap writes into a ring of 23 MB in memory: two minutes, stereo, 16 bit, 48 kHz. A second ring keeps the commands with their times; it is the playing, for "other sound" and for MIDI. A helper thread writes recordings to the file system, so the sound thread never waits.

## 7. Deployment View
One Android app file, built by GitHub from the main branch and offered there, as now. Tests run before it: rules on a computer, the engine with the real plugins on Linux, the app on an emulated phone with the oldest and the newest Android. Google Play, a signed bundle and the permanent key are prepared in the design and wait for Radek. Plugins lie in the app as read-only libraries. Large recordings of strings go into an asset pack that Google Play installs with the app; the file on GitHub contains them.

## 8. Crosscutting Concepts

### Rules of the sound thread
- Files, waiting, memory requests and other one-time work never run in it (PRF-6). A test build stops when one of them does.
- The stream takes the sample rate the phone gives, and its buffer is a small multiple of the block the phone asks for; it grows when a gap is counted (PRF-3). The promise of no gaps holds first for the phone Radek plays on; before it is made for others, the weakest one is named and tried.
- A touch taken back sends its own command that ends the note with a short fade. The engine knows the finger of each held note, so a held note can't stay on without one; open strings and chords ring on as before (FRB-18, FRB-9).
- The app never calls Android's functions that set the volume; a script looks for them in each build (SAF-1).
- Only plugins that say in their own file that they are made for live sound (`hardRTCapable`) are taken; a script checks it (PLG-5).

### Screens and states
All are drawn in `screens.html`. The panel covers the right 57 percent; the left part of the neck stays playable. On a tablet held upright or in a narrow window the panel sits below the neck.

| Screen | Requirements | Empty | Waiting | Broken |
| :--- | :--- | :--- | :--- | :--- |
| Playing | FRB, CHD, AUD, STR | cannot be empty | a line after two seconds | a line names the part, the reason, and what still works |
| Sounds | SND | ready sounds are always there | the old sound plays until the new one is loaded | a sound with a missing part says which |
| Effects | EFF | a place without a part says "none" | the part is grey until it is loaded | the part is named and off |
| Chords | CHD | no own chords: "Own +" | none, it is immediate | none |
| Neck, Tuning, Playing | FRB, TUN, AUD | none | none | an impossible own tuning is not accepted, with the reason |
| Record | REC | "No recordings yet", with what to do | a bar while a file is shared | phone full: what was recorded is kept |
| Practice | PRA | "Pick a sound file" | a bar while the file is read | a file that can't be read says why |
| Files | PLG | "No files yet", and where to find some | a bar while the file is checked | refused, with the reason |
| MIDI devices | MID | "Nothing connected" | "Searching" | a device that left is named |
| Exercises | CMP | own ones: "Make one from a recording" | none | a broken file is left out and named |
| Help, About, first hints | APP | none | none | none |

What the pictures alone do not say:
- Effects: with Acoustic the first three parts are grey. With an amp model the cabinet can be exchanged but not switched off (EFF-4).
- Chords: the type comes from the key, from the key with sevenths, or the last button stays (CHD-7).
- Sounds, recordings and files have a menu behind three dots: rename, send or share, copy out, delete with a way back (SND-5, REC-6, PLG-3). A ready sound can only get a star and be sent. "Open a file" brings in a sound (SND-6).
- Effects, Chords, Neck, Tuning, Playing and Practice have "Back to the start" (APP-3).
- While the metronome runs, small marks show each beat, the first one larger (PRA-1): on the button under the neck, and in Practice while the panel covers that button. A mark lights when its click leaves the speaker, by the time stamp of the output, not when the click is computed.
- The warning about narrow frets depends on the size of the phone, not on a number of frets (FRB-5).
- After a crash nothing is sent before the player taps "Share a report" and chooses where to (REL-2).
- On a phone smaller than the one drawn, Chords, Tuning and More scroll (USE-2).

Every button has a touch area of at least 48 dp, also where its picture is smaller. The neck is offered to a screen reader as six strings with a fret value each: swipe up and down changes the fret, a double tap plays.

### Data
| File | Holds | In the phone's backup |
| :--- | :--- | :--- |
| `settings.json` | everything in the panel, place on the neck | yes |
| `sounds/*.json` | one sound: guitar, five parts with values, loudness, star | yes |
| `chords.json` | own chords, the nine buttons | yes |
| `files/` and `files.json` | amp models and cabinets, name, kind, size, fingerprint | no, too large; named as missing |
| `recordings/*.wav`, `*.json` | sound; name, day, and the playing | no |
| `exercises/*.json` | own exercises | yes |

Each JSON file has a version number, and a table of steps brings an old version up to date (DAT-2). A file is written beside the old one and then takes its name (DAT-3). The settings of today, in Android's own store, are taken over once. A sound names a file by its fingerprint, so it finds the same file on another phone.

### Errors
The engine reports a number and the name of the part; the app words it in the language of the phone (USE-6). Errors go to the message line above the neck, never to a window that must be closed first. The log holds no file names and no personal data.

### Files from outside
Checked before any plugin sees them: kind by content, not by name; size (amp model up to 20 MB, cabinet up to 2 seconds of sound, backing track up to 20 minutes); numbers finite. Then the plugin gets a test tone on a helper thread. The limits are proposals.

## 9. Architecture Decisions
1. **The string is exchangeable** (STR-1). `StringSource` has two forms, the formula and the sampler. Cost: every string test runs twice. Gain: the recordings come later without a change of the rest, and the formula plays when they can't be loaded.
2. **One sampler for each string, and one for chords.** Each string must bend alone, and we expect a sampler to bend all its notes together (not checked; if it can bend them apart, one is enough). Cost: memory; the trial measures it.
3. **One plugin for all amp models.** neural-amp-modeler-lv2 reads NAM and AIDA-X files. AIDA-X's own plugin is left out. It does not convert the sample rate (R-44): if the phone does not run at the rate of the model, the host converts before and after it.
4. **Recorded cabinets through zconvo.lv2**, because it converts the sample rate and its licence is clear.
5. **Plugins stay inside the app's own process.** A process of their own would survive their crashes, but adds delay. The note before the start covers it.
6. **A panel over half of the neck, not full pages,** so that each change is heard while playing (APP-2). Cost: the high frets are covered meanwhile.
7. **JSON files, no database.** There are tens of small things, not thousands.
8. **`ServiceLoader` for the modules,** so that the core names none of them. No further library is needed.
9. **Compose and Oboe stay.** Both are in use and work in the first version.
10. **The assembly line can't build this app yet** (rutkala-lab/spec-engine-template, issue 153). The backlog is written in its format, so it can move there; until then Claude writes the code.

## 10. Quality Requirements
The numbers are in `01_SRS.md`, 3.4. How each is measured:
- Delay: the moment the app receives a touch, as PRF-1 says, against the time stamp Oboe gives for the block that holds its note. Shown under "Playing", with the variation. The time since Android's own stamp of the touch is measured apart.
- Gaps: counted by Oboe; a test plays six strings for ten minutes with the full chain on a real phone, and the app counts them on every phone.
- Clicks, pitch, loudness, difference of sounds: the engine tests with the real plugins.
- Contrast and touch areas: tests over the colour file and the screens.

## 11. Risks and Technical Debt
| Risk | What is done |
| :--- | :--- |
| Amp models may need too much of the phone | trial 1, before their issues are fixed; the light setting of the plugin; EFF-9 |
| Seven samplers may need too much memory | trial 2, before the recordings are built in |
| Muting may feel wrong | trial 3: a second finger that rests on the same string near fret 0, against a flat finger |
| Another bass note may be hard to reach | trial 4: two chord strings touched together, the lower one is the bass |
| No free recording of an acoustic guitar or of a wooden body with a proven licence was found | Until a recorded guitar is found, today's string gets a recorded body; until that is found too, Acoustic stays as it is and STR-2 is open |
| A touch may arrive late, before the app can do anything | measured apart, so that the app's share is known |
| Tempo at 50 percent may sound poor | said beside the slider |

A trial answers one question and is thrown away. None has been made: building has not started. The two gestures in trials 3 and 4 are first ideas.

Debt taken over: the engine words its errors in English; `PlayScreen.kt` holds screen, touch and settings in one file of 641 lines. Both are resolved when the files move into their folders. The stream, the chain, the host and the limiter are mono; they become stereo before delay and reverb are added, and the limiter uses one gain for both sides. The string stops at 60 Hz; for tunings its lowest pitch becomes 35 Hz (TUN-2 reaches 36.7 Hz), and the tests of STR-6 and STR-7 run there too.

## 12. Glossary
The words are in `01_SRS.md`, 1.9. In addition: **tap**, something that listens to the finished sound; **part**, one plugin in one of the five places of the chain; **panel**, what slides over the right side of the neck.
