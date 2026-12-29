# Initial specification: my-guitar, first working version

Radek decided on 29 Dec 2026 to build the first working version now. This text says what that version does. It is not approved, and the gates of the framework (research, questions, full specification, design, backlog) are not closed. The earlier 11 tickets, `sound-vst-plan.md` and the app-shell prototype are not in this repository; when they arrive, they are compared with this text.

Decided by Radek: a native Android app, offline, free, no sign-in; effects only from VST or LV2 plugins; open source under the GPL; you play the neck on the screen, not a connected guitar (29 Dec 2026). Everything marked **assumed** is a choice of the builder that he can change.

## What it does

| No. | Requirement | Checked by |
| :--- | :--- | :--- |
| P-1 | Shows a neck with six strings in standard tuning and frets 0 to 22. Seven frets are visible; fret 0 always is. **Assumed** | touch tests |
| P-2 | Touching a fret plays it; several fingers play at once | touch tests; phone, by hand |
| P-3 | Sliding plays every fret and string the finger reaches | touch tests |
| P-4 | Fret 0 is where you strum: a string touched or crossed there sounds with the highest fret held on it, or open. No separate strum area; the frets from 1 up use that space (Radek, 29 Dec 2026) | touch tests |
| P-5 | A small neck below moves the visible part. **Assumed** | phone, by hand |
| P-6 | Works upright and sideways | phone check |
| S-1 | Every fret of every string is in tune within 1 cent | sound tests |
| S-2 | A note rings after the finger lifts, longer on low strings; playing it again does not click | sound tests |
| S-3 | Acoustic is the clean string. Electric goes through GxBlueAmp and GxUltraCab and sounds clearly different | sound tests; ear |
| S-4 | In Electric: cabinet on and off, amp volume, tone, master | sound tests |
| S-5 | Never louder than -1 dBFS | sound tests |
| S-6 | When the amp or cabinet can't load, the screen names it; Electric never silently plays clean | sound tests; screen by hand |
| A-1 | Leaving the app stops the sound; coming back restores it | phone check |
| A-2 | Changing headphones keeps the sound working | phone, by hand |
| A-3 | The sound settings and the place on the neck are kept after closing the app | phone check |
| A-4 | English, and Polish on a Polish phone. **Assumed** | phone, by hand |
| A-5 | No permissions | manifest |

"Sound tests" are `tests/native`, "touch tests" `app/src/test`, "phone check" `tests/phone` on an emulated phone.

## Known limits
- The neck is one picture with one description, so a blind player can't choose a fret with a screen reader.
- The delay between touch and sound has no target in numbers. On Radek's phone the sound came at once and did not crackle (29 Dec 2026). The app shows the part it can measure.
- "Acoustic" is a plain string without the body of an acoustic guitar.

## Open, for Radek
1. Whether v1 is accepted, after he has played it on his phone.
2. Where the app is offered: GitHub, F-Droid, Google Play.

## Later, not started
More plugins (GxSD1, GxPlexi, NAM, AIDA-X, reverb and delay) and adding one's own plugin, from the old README of 19 Dec 2026. Their order comes from the research and his answers.
