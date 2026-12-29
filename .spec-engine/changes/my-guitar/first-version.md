# Initial specification: my-guitar, first working version

Radek decided on 29 Dec 2026 to build the first working version now. This text says what that version does. It is not approved, and the gates of the framework (research, questions, full specification, design, backlog) are not closed. The earlier 11 tickets, `sound-vst-plan.md` and the app-shell prototype are not in this repository; when they arrive, they are compared with this text.

Decided by Radek: a native Android app, offline, free, no sign-in; effects only from VST or LV2 plugins; open source under the GPL; you play the neck on the screen, not a connected guitar (29 Dec 2026). Everything marked **assumed** is a choice of the builder that he can change.

## What it does

| No. | Requirement | Checked by |
| :--- | :--- | :--- |
| P-1 | Shows a neck with six strings in standard tuning and frets 0 to 22. Seven frets are visible; fret 0 always is. **Assumed** | touch tests |
| P-2 | Touching a fret plays it; several fingers play at once | touch tests; phone, by hand |
| P-3 | Sliding along a string plays every fret the finger reaches, and ends in tune | touch tests |
| P-4 | Fret 0 is where you strum: a string touched or crossed there sounds with the highest fret held on it, or open. No separate strum area; the frets from 1 up use that space (Radek, 29 Dec 2026) | touch tests |
| M-1 | A note on a melody string sounds while the finger holds it, fading like on a guitar, and stops when the finger lifts (Radek, 29 Dec 2026). Open strings ring on. **Assumed** | touch tests; sound tests |
| M-2 | Moving the finger a little both ways along the string is vibrato (Radek, 29 Dec 2026) | touch tests; sound tests |
| M-3 | Dragging slowly across the string bends the note up without a new pluck: a whole tone for the distance to the next string, three semitones at most (Radek, 29 Dec 2026; the amounts are **assumed**) | touch tests; sound tests |
| M-4 | Tapping with a quick pull across the string is louder, the more the faster (Radek, 29 Dec 2026). Leaving with the pull lets the note ring on. **Assumed** | touch tests; sound tests |
| M-5 | Lifting one of two fingers on a string sounds the other one's fret softly, like a pull-off. **Assumed** | touch tests |
| P-5 | A small neck below moves the visible part. **Assumed** | phone, by hand |
| P-6 | Horizontal only (Radek, 29 Dec 2026) | phone check |
| C-1 | The right hand plays: the thumb plays bass and chords on the lowest strings, the four fingers play melodies on the others, as before (Radek, 29 Dec 2026) | touch tests |
| C-2 | The two lowest strings, E and A, play chords. None or three can be set instead. The touched note is the root of the chord | chord tests |
| C-3 | A key is set, A minor at first. Each fret in the key plays the chord the key builds there: Am, B°, C, Dm, Em, F, G (Radek, 29 Dec 2026) | chord tests |
| C-4 | A fret outside the key plays root and fifth (Radek, 29 Dec 2026), and its name is dimmed | chord tests |
| C-5 | The type can be switched while playing, in more than one way: hold one of nine buttons with the left hand, build the key's chords with sevenths, or keep the last button tapped. **Assumed**: which ways and which nine types | chord tests; phone, by hand |
| C-6 | A chord sounds from low to high like a short strum. A new chord ends the old one, a lifted thumb does not, and neither cuts a melody note. **Assumed** | sound tests |
| C-7 | The chord strings show the name of the chord on each fret; this can be switched off. **Assumed** | phone check |
| S-1 | Every fret of every string is in tune within 1 cent | sound tests |
| S-2 | A held note rings longer on low strings; playing it again does not click | sound tests |
| S-3 | Acoustic is the clean string. Electric goes through GxBlueAmp and GxUltraCab and sounds clearly different | sound tests; ear |
| S-4 | In Electric: cabinet on and off, amp volume, tone, master | sound tests |
| S-5 | Never louder than -1 dBFS | sound tests |
| S-6 | When the amp or cabinet can't load, the screen names it; Electric never silently plays clean | sound tests; screen by hand |
| A-1 | Leaving the app stops the sound; coming back restores it | phone check |
| A-2 | Changing headphones keeps the sound working | phone, by hand |
| A-3 | The sound settings and the place on the neck are kept after closing the app | phone check |
| A-4 | English, and Polish on a Polish phone. **Assumed** | phone, by hand |
| A-5 | No permissions | manifest |
| A-6 | The licences of everything inside, and where the source is, can be read in the app | phone check |

"Sound tests" are `tests/native`, "touch tests" and "chord tests" `app/src/test`, "phone check" `tests/phone` on an emulated phone.

## Known limits
- Keys are major and natural minor. In A minor the E chord is Em; E7 needs the "7" button.
- The neck is one picture with one description, so a blind player can't choose a fret with a screen reader.
- The delay between touch and sound has no target in numbers. On Radek's phone the sound came at once and did not crackle (29 Dec 2026). The app shows the part it can measure.
- "Acoustic" is a plain string without the body of an acoustic guitar.

## Open, for Radek
1. Where the app is offered: GitHub, F-Droid, Google Play.
2. How it feels and sounds: the amounts for vibrato, bends and pulls, and whether Electric sounds good.

## Decided by Claude
Radek's rule of 29 Dec 2026 leaves technical decisions and merging tested work to Claude.
- **The old v1 (the app before this version) is closed as not accepted.** Replaced by this version, because a mistake had switched its amp and cabinet off, only 3 of its 11 tickets are named in this repository, and nearly all its code is replaced. It stays in the git history.
- **Pull request 1 is reviewed by a second Claude before it is merged**, because it is large. It found faults in slides, chords, pulls and chord buttons; all are fixed and tested.
- **The action updates of pull request 3 are made in pull request 1**, because both change the same workflow and only the new one stays. Gradle's cache is set to its open source version; the new default is not open source.

## Later, not started
More plugins (GxSD1, GxPlexi, NAM, AIDA-X, reverb and delay) and adding one's own plugin, from the old README of 19 Dec 2026. Their order comes from the research and his answers.
