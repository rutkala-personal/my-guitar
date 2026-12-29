# Notes of the second reading

A second Claude, which did not write the issues, read them once on 29 December 2026: 82 issues, 21 notes. An earlier reading of 81 issues gave 25 notes, which were corrected before. The corrected issues were checked by script. Then another Claude read the 21 corrections again: 13 held and 9 faults were found, listed at the end. Those last corrections were checked by script and not read again.

- STRING-003 | "a stroke without waiting, release or silence drops those that still wait" | R-02: on really fast slides the first fret of the next report drops the frets that still wait (FRB-11).
  Answer: Corrected in NECK-002 and STRING-003: a finger that slides on queues behind its own frets; only a new touch, a release or silence drops them.
- OUT-010 | "The first touch asks Android for the sound" | R-06: no issue sends touches to SoundFocus.
  Answer: Corrected: Engine.onStroke (OUT-009) runs before each stroke, and APP-017 connects it to touched().
- APP-019 | "Engine.apply, Guitar electric or acoustic, play along" | R-06: the engine has no function for play along, so the switch would do nothing.
  Answer: Corrected: SoundFocus gets the value from Session.listen, connected in APP-017.
- FX-006 | "Before each part the chain calls running(part) of FX-008" | R-04: nothing clears the note after the last part, so any later crash blames it.
  Answer: Corrected: running(none) after the last part, and the handler writes only for the sound thread.
- OUT-009 | "a new part is requested, a value is set" | R-06: a blamed part that is switched on again would never be loaded.
  Answer: Corrected: apply requests a part that was never loaded when its place is switched on.
- SOUND-003 | "it calls beginChange of the engine" | R-04: the guard of one second can be over before a slow part is loaded.
  Answer: Corrected: the chain begins the guard again at the moment a part really goes in (FX-006, OUT-006). The new loudness still works at once; the guard covers it.
- APP-012 | "exchange, switch off, its main controls as sliders" | R-02: only a new sound used the guard, not an exchange, a switch or the guitar (SAF-1).
  Answer: Corrected by the same function of FX-006: every part, switch and guitar change begins the guard.
- FX-009 | "puts it into the chain of FX-006 and removes the note" | R-03: FX-006 lacked put, takeOld, setOn and set, and nobody deleted old plugins.
  Answer: Corrected in FX-006 and FX-009.
- OUT-008 | "status as an array of numbers" | R-01: it was not said what the array holds or who asks.
  Answer: Corrected: 11 fields are fixed in OUT-008, EngineStatus is in OUT-009, and APP-017 asks once a second.
- FX-009 | "When loading fails the old part stays" | R-03: the message said the guitar is heard without the part, though the old one still plays.
  Answer: Corrected: an own sentence in APP-005, the settings go back in APP-017, and a sound with a missing part switches the place off (SOUND-003).
- FX-002 | "effects/plugin.h and plugin.cpp hold the class Plugin" | R-06: new C++ files are not compiled or tested before OUT-001 and OUT-002.
  Answer: Corrected: every first C++ issue waits for OUT-001, FX-002 for OUT-002.
- APP-009 | "gives a module the Session of APP-019, the message line and open(module)" | R-03: it needs the class Messages of APP-010.
  Answer: Corrected: it waits for APP-010.
- APP-005 | "as the approved pictures show them" | R-06: later issues need texts that no picture shows.
  Answer: Corrected: they are listed in APP-005.
- OUT-013 | "jni_bridge.cpp and tests/native/engine_test.cpp are removed" | R-02: the only tests of STR-6 to STR-9 and CHD-5 would go.
  Answer: Corrected: the new issue STRING-007 takes them over, and OUT-013 waits for it.
- FX-008 | "returns the id and removes the file" | R-04: it could delete the file the handler has open.
  Answer: Corrected: it empties the file, before the handler is set.
- FX-010 | "returns Polish for" | R-07: another language needed a change of the program.
  Answer: Corrected: names is a map from language to name, in FX-001, FX-010 and SOUND-001.
- APP-003 | "id of the sound in use or none" | R-01: not said what a new phone starts with and what the button shows.
  Answer: Corrected: Electric and the sound Clean, as the picture of the first start shows; Own sound for settings taken over.
- SOUND-001 | "guitar electric or acoustic, ChainSettings of FX-012, which holds its loudness, star, and own or ready" | R-02: playing (vibrato, bend, pull) was left out without a word.
  Answer: Corrected: it says that they join in release 3.
- APP-005 | "The texts of today stay until APP-017" | R-06: nobody removed the old texts, and names could collide.
  Answer: Corrected: new names carry the page, and the new issue APP-020 removes the old ones.
- BUILD-005 | "a licence outside MIT, BSD, ISC, Apache-2.0, CC0-1.0, CC-BY-4.0, LGPL, GPL-2.0-or-later and GPL-3.0" | R-04: libc++ (Apache 2.0 with LLVM exceptions) would be refused.
  Answer: Corrected: two licences added to the list.
- FX-009 | "a later crash is the matter of FX-008" | R-03: the design keeps the note until five seconds of clean sound.
  Answer: Corrected: the last note stays for five seconds of sound.
- APP-020 | "lose every text that no file of the app uses" | R-06: SOUND-005 and SOUND-006 come later and need texts of APP-005 that would be gone.
  Answer: Corrected. APP-020 removes only texts that were there before APP-005.
- OUT-008 | "blamed, which asks StartNote and then the crash note" | R-04: the last loaded part could be blamed for a crash of another one.
  Answer: Corrected. The crash note is asked first. FX-006 now counts what it has played, so FX-009 can tell the five seconds.
- OUT-009 | "NO_OUTPUT, PART_MISSING, PART_TOO_SLOW, PART_CRASHED" | R-06: the sentence for a failed exchange could never be chosen.
  Answer: Corrected. A fifth kind, EXCHANGE_FAILED, comes from state 4.
- APP-017 | "it puts the id of the old part back into the settings" | R-02: the old part would come back without its values (REL-1, APP-1).
  Answer: Corrected. takeBack of APP-019 puts the whole place back, with a scenario in APP-017.
- SOUND-005 | "it chooses Clean at the first start" | R-06: the file of Clean comes from SOUND-007, which it did not wait for.
  Answer: Corrected. SOUND-005 waits for SOUND-007.
- APP-003 | "no sound is in use" | R-02: a new phone and settings taken over looked the same, so Clean could replace the player's own values (DAT-2).
  Answer: Corrected. The new value chooseFirst tells them apart.
- APP-019 | "tells the listeners given to listen(function)" | R-04: a saved "play along" was not in force after a new start.
  Answer: Corrected. listen calls the function at once with the present settings.
- APP-005 | "Also needed, though no picture shows them" | R-06: the note on brands, the variation of the delay, the gaps and the sentence for no output were missing.
  Answer: Corrected. Added. APP-010 uses the words of the approved picture for the loading sound.
- FX-010 | "Polish is used only for Polish" | R-07: the scenario passed also when the language was ignored.
  Answer: Corrected. It uses a control whose names differ, TREBLE of GxPlexi.
