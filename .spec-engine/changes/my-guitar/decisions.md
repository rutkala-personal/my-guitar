# Decisions of Claude

Basis: `approvals.md`, "Decisions of Claude". These words are a rule for all projects and no approval of this specification. Everything here is Claude's own recommendation. It is not Radek's word, and Radek has not reviewed it. Radek judges the released app, and any of this can be changed.

## 29 December 2026: what stands behind the requirements

51 requirements named the owner as a source. Radek had approved the whole specification on a card, but that is not the same as asking for each point.

- Chosen on a card that named the point, 8: STR-6, FRB-18, PLG-5, PRA-1, PRF-3, PRF-6, STD-2, SAF-1. What they say beyond the card is Claude's, such as the tempo range in PRA-1, the 6 dB in SAF-1, the last sentence of FRB-18, and everything in PLG-5 except that the plugin is made for live sound.
- Written by Radek in the chat of the project on 29 December, or proposed there by Claude and answered with yes (CHD-3), 13: STR-7, STR-8, FRB-2, FRB-9, FRB-10, FRB-12, FRB-13, FRB-14, CHD-1, CHD-2, CHD-3, CHD-7, USE-1. Amounts and details in them, such as "none" in CHD-1, the dimmed name in CHD-3, the nine buttons and the two other ways in CHD-7, are Claude's. Each link names the message. The chat is private: only Radek can open it, and it was not tried whether the address goes to the message or only to the project.
- Partly Radek's, 1, now "proposal": FRB-17 (Radek agreed to tune the amounts by playing; the sliders are Claude's).
- Only reported by Muse, the tool used before, 23, and with a link that showed no such wish, 6. Their source is now "proposal":

| What the app does | Requirements | Decision | Why |
| :--- | :--- | :--- | :--- |
| Six strings, frets 0 to 22, several fingers at once | FRB-1, FRB-8 | keep | built, and what the newer wishes of Radek rest on |
| Strings that sound like a real guitar, electric and acoustic | STR-1, STR-2 | keep; STR-1 changed | the string made by a formula is the weakest part of the sound. Recordings come with release 3 without a question first; today's string stays as the way out |
| Amp, cabinet, overdrive, delay and reverb from real plugins, later amp models, recorded cabinets and more pedals | EFF-1, EFF-2, EFF-3, EFF-4, EFF-5, EFF-11, PLG-1, CON-1 | keep | a free and tested way to real guitar sound; own files need no new plugin program |
| Ready sounds for each style, two of them after Metallica and Eric Johnson | SND-1, SND-2, SND-4 | keep | the shortest way from start to a good sound; the names of the artists stand only in the text below |
| Settings in groups, heard at once, with a way back | APP-2, APP-3 | keep | already designed and drawn |
| Other tunings, the number of visible frets, single steps along the neck | TUN-1, TUN-2, FRB-4, FRB-5 | keep, release 3 | usual in such apps, small, and they disturb nothing |
| Exercises, later a teacher | CMP-1, CMP-2, CMP-3, CMP-4, CMP-5 | keep, last release | nothing else waits for them |
| Android, offline, free, no sign-in, GPL; later in Google Play | CON-2, CON-3, INS-5 | keep; INS-5 changed | the plugins are under the GPL, and nothing needs a server. The account and its fee are Radek's to decide |

None is dropped: none costs money, and the later ones hold up nothing.

## 29 December 2026: no guesses about Radek

- PRF-1 and PRF-3 named "Radek's phone". Nobody had asked which phone it is, or how Radek listens. Now the app measures the delay and counts the gaps on the phone it runs on, and it says beside the number that Bluetooth comes later.
- PRF-3 had been chosen on a card with the words "promised for your phone only until the weakest other phone is tried". The text says the same again, without naming a model: it is promised first for the phone Radek plays on, whichever that is.
- For a while the text promised it for no phone at all. The second reader noticed that this was less than Radek had chosen.
- "At once" and "did not crackle" was one "Yes" of Radek about the very first build, before chords and bends. It proves nothing about later builds.

## 29 December 2026: open questions

Q-1 and Q-2 are decided in `questions.md`. The page Playing says beside the measured delay that Bluetooth adds more. The middle values for vibrato, bend and pull (FRB-17) are Claude's until a player of the released app finds them wrong.

## 29 December 2026: the specification is closed by a decision of Claude

- Decided by Claude, under Radek's rule that Claude takes the recommended decisions. Radek approved an earlier text and chose the added points on cards (`approvals.md`), and has not read the changes after that; the head of `01_SRS.md` lists them.
- A second Claude, which did not write the text, set each of Radek's wishes beside the requirement that does it (`owner-check.md`). It found three that the text missed or weakened: the frets that use the freed space, the choice of Electric or Acoustic, and the promise of no gaps. The text was corrected and read again.
- Of 163 requirements, 22 rest on Radek's words, 66 on a finding of the research, and 75 on neither: they are what the app has already, or Claude's proposal.
