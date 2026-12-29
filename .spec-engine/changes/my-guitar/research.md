# Research: my-guitar

29 December 2026. Three to nine sources for each module and topic, each with the exact words, a link and the day. What follows from them is in `01_SRS.md`.

How it was checked:
* A script opened every page it could reach and looked for the exact words. The pages of apple.com, tone3000.com, support.google.com, freepats.zenvoid.org and others refuse scripts here; their quotes were read through a page reader only. They are **not checked by a script**: R-1, R-2, R-3, R-4, R-5, R-6, R-9, R-10, R-11, R-16, R-17, R-18, R-22, R-23, R-24, R-25, R-26, R-149, R-29, R-30, R-31, R-32, R-33, R-34, R-35, R-36, R-37, R-38, R-40, R-41, R-45, R-46, R-49, R-50, R-53, R-54, R-60, R-61, R-67, R-68, R-70, R-79, R-80, R-88, R-92, R-93, R-95, R-98, R-99, R-101, R-102, R-103, R-108, R-110, R-112, R-113, R-114, R-115, R-116, R-117, R-119, R-120, R-121, R-122, R-127, R-128, R-129, R-132, R-133, R-134, R-135, R-136, R-137, R-139, R-143. The report of the script is in `quotes-report.txt`.
* A second Claude, which did not write this file, tried to disprove every line. Nothing was invented. 13 lines were dropped as empty or outdated, 6 quotes were corrected, 17 lines got another topic and about 30 new ones were added.
* Links to developer.android.com carry `hl=en`: without it the site answers in changing languages, and the same quote is found once and missed the next time.
* R-139 to R-150 were added after the list for musical instruments was accepted: practice for MIDI, and elements the first research did not cover. No second Claude has read them.
* Searched for mistakes with MIDI: two web searches, the MIDI pages of Android, midi.org and the Android MIDI group. Not opened: the full MPE specification and the Bluetooth MIDI specification.

How to read some lines:
* Reviews in an app store (mute, tunings, sus2, "does not really help") are what one user wrote, not a fact.
* The 10 ms in the study on delay was measured on tiles that are struck, not on a phone. The finger alone needs about 20 ms on a phone, so it is a target for the part behind the touch.
* The study on touch guitars had a sensor in place of the strings: it says something about the strumming hand, not about fretting.
* Android 17 rules for apps that target it (library files, dynamic code) hold for the next target version, not for today's.
* F-Droid allows downloaded programs when the user agrees first; Google Play does not allow them at all.
* Not found: a freely licensed recording of an acoustic guitar with a proven licence page. One author says in a forum that theirs is CC0; the files themselves were not opened.
* Not measured: how much of a phone's power an amp model of the NAM kind needs.

## fretboard
- R-1 | fretboard | product | "You can also bend strings vertically to bend the pitch of a note up." | https://support.apple.com/guide/garageband-iphone/chs39282a88/ios | 2026-12-29
- R-2 | fretboard | product | "A fluid, expressive playing surface with finger vibrato, slide, and intelligent pitch rounding" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-3 | fretboard | product | "Full 22-Fret Scale: Explore the entire fretboard." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-4 | fretboard | product | "Option to Switch to left-handed mode" | https://apps.apple.com/app/357828853 | 2026-12-29
- R-5 | fretboard | product | "you can only mute them with the button after. not during." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-6 | fretboard | practice | "Criticisms of the touch sensor from this group repeatedly focused on the lack of an anchor" | https://www.nime.org/proceedings/2018/nime2018_paper0063.pdf | 2026-12-29
- R-7 | fretboard | practice | "Games must make sure to only exclude these areas when necessary, such as during gameplay." | https://developer.android.com/develop/ui/views/touch-and-input/gestures/gesturenav?hl=en | 2026-12-29
- R-8 | fretboard | practice | "When it comes to haptic feedback on mobile devices, less is more." | https://developer.android.com/develop/ui/views/haptics/haptics-principles?hl=en | 2026-12-29
- R-9 | fretboard | practice | "the net effect is always to raise pitch relative to an unbent string" | https://pmc.ncbi.nlm.nih.gov/articles/PMC4108333/ | 2026-12-29
- R-10 | fretboard | practice | "Currently available commodity hardware does not offer direct pressure sensing on the screen." | https://www.medien.ifi.lmu.de/pubdb/publications/pub/essl2010pressuremusic/essl2010pressuremusic.pdf | 2026-12-29
- R-11 | fretboard | practice | "Their hands would often drift away from the sensing area if they were not visually monitoring it." | https://www.nime.org/proceedings/2018/nime2018_paper0063.pdf | 2026-12-29
- R-12 | fretboard | standard | "Ensure all touch targets are at least 48 dp, even if this extends past the UI" | https://developer.android.com/design/ui/mobile/guides/foundations/accessibility?hl=en | 2026-12-29
- R-13 | fretboard | standard | "Describe each UI element, except for TextView, using contentDescription." | https://developer.android.com/docs/quality-guidelines/core-app-quality?hl=en | 2026-12-29
- R-14 | fretboard | standard | "the system will put a limit of 200dp on the vertical extent of the exclusions it takes into account." | https://developer.android.com/reference/android/view/View?hl=en | 2026-12-29
- R-15 | fretboard | standard | "In cases where only one pointer is cancelled, ACTION_POINTER_UP with FLAG_CANCELED will be sent instead." | https://developer.android.com/reference/android/view/MotionEvent?hl=en | 2026-12-29
- R-16 | fretboard | layout | "Adjustable Scale Size: Customize the fretboard to your preference." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-17 | fretboard | layout | "To play notes of a particular scale, tap the Scale button, then tap the scale you want to play." | https://support.apple.com/guide/garageband-iphone/chs39282a88/ios | 2026-12-29

## strings
- R-18 | strings | product | "Built-in physically modeled guitar" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-19 | strings | product | "Classical nylon-string sound" | https://sourceforge.net/app/real-guitar-free/android/ | 2026-12-29
- R-20 | strings | product | "12-string guitar tone" | https://sourceforge.net/app/real-guitar-free/android/ | 2026-12-29
- R-21 | strings | product | "Sfizz can be used most easily within an LV2 host such as [Carla] or [Ardour]." | https://raw.githubusercontent.com/sfztools/sfizz/develop/README.md | 2026-12-29
- R-22 | strings | product | "FSBS Electric Guitar Direct" | https://freepats.zenvoid.org/ElectricGuitar/clean-electric-guitar.html | 2026-12-29
- R-23 | strings | practice | "the guitar's standard tuning consists of the following notes: E2–A2–D3–G3–B3–E4" | https://en.wikipedia.org/wiki/Guitar_tunings | 2026-12-29
- R-24 | strings | practice | "which is needed for coupling to the surrounding air" | https://ccrma.stanford.edu/~jos/pasp05/Commuted_Synthesis_Strings.html | 2026-12-29
- R-25 | strings | practice | "The Rhodes and acoustic guitar are CC0 for sure because I released them." | https://www.kvraudio.com/forum/viewtopic.php?p=9179000 | 2026-12-29
- R-26 | strings | standard | "Creative Commons CC0 1.0" | https://freepats.zenvoid.org/ElectricGuitar/clean-electric-guitar.html | 2026-12-29
- R-27 | strings | standard | "BSD 2-Clause License" | https://raw.githubusercontent.com/sfztools/sfizz/develop/LICENSE | 2026-12-29
- R-28 | strings | standard | "(`libsfizz.so`) for JNI/`System.loadLibrary`" | https://raw.githubusercontent.com/sfztools/sfizz/develop/BUILDING.md | 2026-12-29
- R-149 | strings | standard | "Specifies the frequency for the note A in the treble stave and shall be 440 Hz." | https://www.iso.org/standard/3601.html | 2026-12-29
- none | strings | layout | a sound has no screen of its own; its choice is in the modules sounds and app

## chords
- R-29 | chords | product | "Swipe across the strings in one of the chord strips." | https://support.apple.com/guide/garageband-iphone/chs39282a88/ios | 2026-12-29
- R-30 | chords | product | "Diatonic keyboard mode, where every key is in the scale" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-31 | chords | product | "You can add your own custom chords to a song." | https://support.apple.com/guide/garageband-iphone/chsab9d1c4c/ios | 2026-12-29
- R-32 | chords | product | "Swipe the Bass wheel if you want to add an alternate bass note." | https://support.apple.com/guide/garageband-iphone/chsab9d1c4c/ios | 2026-12-29
- R-33 | chords | product | "Touch and hold the fretboard to the left or right of the chord strips as you play." | https://support.apple.com/guide/garageband-iphone/chs39282a88/ios | 2026-12-29
- R-34 | chords | practice | "Only noticeable chord layout I noticed missing is suspended 2nd chords (xsus2)." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-35 | chords | practice | "the symbol C7 indicates a dominant-quality seventh chord" | https://viva.pressbooks.pub/openmusictheory/chapter/chord-symbols/ | 2026-12-29
- R-36 | chords | practice | "this is shown with a slash followed by the letter name of the bass note." | https://viva.pressbooks.pub/openmusictheory/chapter/chord-symbols/ | 2026-12-29
- none | chords | standard | chord symbols are a convention, not a standard; see practice
- R-37 | chords | layout | "Custom chords can include extensions (added notes) and alternate bass notes." | https://support.apple.com/guide/garageband-iphone/chsab9d1c4c/ios | 2026-12-29
- R-38 | chords | layout | "turn the Autoplay knob to one of the numbered positions." | https://support.apple.com/guide/garageband-iphone/chs39282a88/ios | 2026-12-29

## effects
- R-39 | effects | product | "Chain multiple LV2 plugins with drag-and-drop reordering" | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-40 | effects | product | "Physically modeled effects including Distortion, Wah, EQ, VCF, Flanger, Phaser, Chorus, Tremolo, Reverb" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-41 | effects | product | "Build your own guitar or bass rig with up to 6 stompbox FX, an amplifier and cabinet with mics." | https://apps.apple.com/us/app/-/id373750924 | 2026-12-29
- R-42 | effects | product | "Based on the [Boss SD-1 Super Overdrive]" | https://raw.githubusercontent.com/brummer10/GxPlugins.lv2/master/README.md | 2026-12-29
- R-43 | effects | practice | "you will need to run an impulse reponse after this plugin" | https://raw.githubusercontent.com/mikeoliphant/neural-amp-modeler-lv2/main/README.md | 2026-12-29
- R-44 | effects | practice | "no resampling is done by the plugin" | https://raw.githubusercontent.com/mikeoliphant/neural-amp-modeler-lv2/main/README.md | 2026-12-29
- R-45 | effects | practice | "You cannot turn recording on or off while the effect engine is running." | https://djshaji.github.io/amp-rack/faqs.html | 2026-12-29
- R-46 | effects | practice | "all tested phones, including models up to 10 years old, are capable of running neural audio effects in real-time" | https://dafx.de/paper-archive/2024/papers/DAFx24_paper_78.pdf | 2026-12-29
- R-47 | effects | standard | "Plugin is capable of running in a hard real-time environment." | https://raw.githubusercontent.com/lv2/lv2/main/lv2/core.lv2/lv2core.ttl | 2026-12-29
- R-48 | effects | standard | "Plugins can use this interface to safely perform work that is not real-time safe" | https://raw.githubusercontent.com/lv2/lv2/main/lv2/worker.lv2/worker.meta.ttl | 2026-12-29
- R-49 | effects | standard | "If the main program dynamically links plug-ins, and they make function calls to each other and share data structures" | https://www.gnu.org/licenses/old-licenses/gpl-2.0-faq | 2026-12-29
- R-50 | effects | layout | "When you choose an electric guitar sound, stompbox effects appear above the Guitar fretboard." | https://support.apple.com/guide/garageband-iphone/chs39282a88/ios | 2026-12-29
- R-51 | effects | layout | "The little icon on the left side allows to turn on/off the Amp Model and Cabinet IR." | https://raw.githubusercontent.com/AidaDSP/AIDA-X/main/README.md | 2026-12-29
- R-148 | effects | standard | "Plugin is capable of running in a hard real-time environment." | https://raw.githubusercontent.com/lv2/lv2/main/lv2/core.lv2/lv2core.ttl | 2026-12-29

## audio output
- R-52 | audio output | product | "Real-time audio processing with low-latency Oboe I/O" | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-53 | audio output | practice | "should aim for a latency of 10ms or less with 1ms jitter" | https://andrewmcpherson.org/instrumentslab-data/data/andrew/jack_am2016.pdf | 2026-12-29
- R-54 | audio output | practice | "significantly rated more positively than the 10ms with jitter and 20ms latency conditions in six quality measures" | https://andrewmcpherson.org/instrumentslab-data/data/andrew/jack_am2016.pdf | 2026-12-29
- R-55 | audio output | practice | "Use double buffering by setting the buffer size to twice the burst size." | https://developer.android.com/games/sdk/oboe/low-latency-audio?hl=en | 2026-12-29
- R-56 | audio output | practice | "Use the natural sample rate of the device." | https://developer.android.com/games/sdk/oboe/low-latency-audio?hl=en | 2026-12-29
- R-57 | audio output | practice | "You must always stop and close a disconnected stream, regardless of the error code." | https://developer.android.com/ndk/guides/audio/aaudio/aaudio?hl=en | 2026-12-29
- R-58 | audio output | practice | "If you listen to music at a high volume, this can be a noisy surprise." | https://developer.android.com/media/platform/output?hl=en | 2026-12-29
- R-59 | audio output | practice | "The audio **device** does not support `LowLatency` streams, for example Bluetooth." | https://raw.githubusercontent.com/google/oboe/main/docs/FAQ.md | 2026-12-29
- R-60 | audio output | practice | "AAC is the worst performer across these Android devices. Average latency clocks in at 369ms." | https://www.soundguys.com/android-bluetooth-latency-22732/ | 2026-12-29
- R-61 | audio output | practice | "with 20ms being fairly typical on modern Android devices." | https://android-developers.googleblog.com/2021/03/an-update-on-androids-audio-latency.html?hl=en | 2026-12-29
- R-62 | audio output | practice | "games should indicate usage AAUDIO_USAGE_GAME to take full advantage of latency optimizations, especially when connected to Bluetooth headsets." | https://developer.android.com/games/sdk/oboe/low-latency-audio?hl=en | 2026-12-29
- R-63 | audio output | practice | "Other apps, like games that don't include controls, should keep playing." | https://developer.android.com/media/platform/output?hl=en | 2026-12-29
- R-64 | audio output | standard | "App should request audio focus when audio starts playing and abandon audio focus when playback stops." | https://developer.android.com/docs/quality-guidelines/core-app-quality?hl=en | 2026-12-29
- R-65 | audio output | standard | "A media or game app that uses audio focus shouldn't play audio after it loses focus." | https://developer.android.com/media/optimize/audio-focus?hl=en | 2026-12-29
- R-66 | audio output | standard | "indicates a continuous output latency of 45 ms or less." | https://developer.android.com/ndk/guides/audio/audio-latency?hl=en | 2026-12-29
- R-67 | audio output | standard | "Mode 1 for adults: 80 dB for 40 hours per week." | https://who.int/publications/i/item/9789241515276 | 2026-12-29
- R-68 | audio output | standard | "the audio framework analyzes and computes CSD" | https://source.android.com/docs/core/audio/sound-dose | 2026-12-29
- R-69 | audio output | standard | "All apps running on Android 17 that have these background audio interactions must have a visible activity" | https://developer.android.com/about/versions/17/changes/bg-audio?hl=en | 2026-12-29
- R-145 | audio output | standard | "avoid communicating important information using only sound." | https://developer.apple.com/design/human-interface-guidelines/playing-audio.md | 2026-12-29
- R-146 | audio output | standard | "When the app plays audio in the background, app must create a notification styled with MediaStyle." | https://developer.android.com/docs/quality-guidelines/core-app-quality?hl=en | 2026-12-29
- R-147 | audio output | practice | "If the callback is blocked, the buffer underflows and glitches occur in the audio." | https://developer.android.com/games/sdk/oboe/low-latency-audio?hl=en | 2026-12-29
- none | audio output | layout | the only thing on a screen is a message when the sound is missing and the measured delay; both are in the module app

## app
- R-70 | app | product | "iCloud preset synchronization" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-71 | app | practice | "Auto Backup for Apps automatically backs up a user's data from apps that target and run on Android 6.0 (API level 23) or higher." | https://developer.android.com/guide/topics/data/autobackup?hl=en | 2026-12-29
- R-72 | app | practice | "The app preserves user or app state when leaving the foreground and prevents accidental data loss due to back navigation and other state changes." | https://developer.android.com/docs/quality-guidelines/core-app-quality?hl=en | 2026-12-29
- R-73 | app | standard | "Ensure the contrast between the background and text is at least 4.5:1." | https://developer.android.com/design/ui/mobile/guides/foundations/accessibility?hl=en | 2026-12-29
- R-74 | app | standard | "The app's content, and all web content accessed by the app, support both light and dark themes." | https://developer.android.com/docs/quality-guidelines/core-app-quality?hl=en | 2026-12-29
- R-75 | app | standard | "For apps targeting Android 16 (API level 36), orientation, resizability, and aspect ratio restrictions no longer apply on displays" | https://developer.android.com/about/versions/16/behavior-changes-16?hl=en | 2026-12-29
- R-76 | app | standard | "App supports standard back button navigation and does not make use of any custom, onscreen back button prompts." | https://developer.android.com/docs/quality-guidelines/core-app-quality?hl=en | 2026-12-29
- R-77 | app | standard | "Additionally, onBackPressed is not called and KeyEvent.KEYCODE_BACK is not dispatched anymore." | https://developer.android.com/about/versions/16/behavior-changes-16?hl=en | 2026-12-29
- none | app | layout | the settings follow the platform rules under standard; no source was found that is specific to instrument apps

## install and update
- R-78 | install and update | product | "Plugins split into asset packs (gxplugins, neural, brummer) for Play Store delivery" | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-79 | install and update | practice | "The F-Droid infrastructure compiles applications from publicly accessible source code" | https://www.f-droid.org/en/docs/Inclusion_Policy/ | 2026-12-29
- R-80 | install and update | practice | "Free and open-source software (FOSS) is placed on the market only if its publisher monetises it" | https://cms.law/en/hun/legal-updates/eu-commission-clarifies-how-cyber-resilience-act-applies-to-software-open-source-and-cloud | 2026-12-29
- R-81 | install and update | standard | "if you lose your app’s signing key, you lose the ability to update your app." | https://developer.android.com/studio/publish/app-signing?hl=en | 2026-12-29
- R-82 | install and update | standard | "by preventing users from installing an APK with a lower versionCode than the version currently installed on their device." | https://developer.android.com/studio/publish/versioning?hl=en | 2026-12-29
- R-83 | install and update | standard | "Share apps with up to 50 devices that end-users have explicitly authorized." | https://developer.android.com/developer-verification/guides/limited-distribution?hl=en | 2026-12-29
- R-84 | install and update | standard | "Google payments profile: You need to link a Google payments profile to your account." | https://developer.android.com/developer-verification/guides/limited-distribution?hl=en | 2026-12-29
- R-85 | install and update | standard | "Apps installed using ADB won't require verification." | https://developer.android.com/developer-verification/guides/faq?hl=en | 2026-12-29
- R-86 | install and update | standard | "For apps distributed from unverified developers, users can enable advanced flow with a one-time setup." | https://developer.android.com/developer-verification/guides/faq?hl=en | 2026-12-29
- R-87 | install and update | standard | "New apps and app updates must target Android 16 (API level 36) or higher to be submitted to Google Play" | https://developer.android.com/google/play/requirements/target-sdk?hl=en | 2026-12-29
- R-88 | install and update | standard | "All applications in the repository must be Free, Libre and Open Source Software (FLOSS)" | https://www.f-droid.org/en/docs/Inclusion_Policy/ | 2026-12-29
- R-89 | install and update | standard | "User protections will continue to gradually expand to all countries to cover all installation sources" | https://developer.android.com/blog/posts/android-developer-verification-2027?hl=en | 2026-12-29
- R-90 | install and update | standard | "Unregistered apps can only be installed or updated when the advanced flow is enabled or by using ADB" | https://developer.android.com/developer-verification/guides/faq?hl=en | 2026-12-29
- R-91 | install and update | standard | "Starting February 1, 2027, if your app updates don't support 16 KB memory page sizes, you won't be able to release these updates." | https://developer.android.com/guide/practices/page-sizes?hl=en | 2026-12-29
- R-92 | install and update | standard | "At least 12 testers must be opted in to your closed test when you apply for production access" | https://support.google.com/googleplay/android-developer/answer/14151465?hl=en | 2026-12-29
- none | install and update | layout | the installer is a screen of Android; the page to download from is in the README

## sounds
- R-93 | sounds | product | "Plug in and play the world's largest library of Neural Amp Modeler (NAM) captures and impulse responses" | https://tone3000.com/plugin | 2026-12-29
- R-94 | sounds | product | "Named presets, recording presets (including dry takes) and recovery presets save the rack and metronome together." | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-95 | sounds | practice | "When you save a preset, the entire effect engine configuration is saved." | https://djshaji.github.io/amp-rack/faqs.html | 2026-12-29
- R-96 | sounds | practice | "a cabinet simulator via impulse response files, which runs after the Amp Model." | https://raw.githubusercontent.com/AidaDSP/AIDA-X/main/README.md | 2026-12-29
- R-97 | sounds | practice | "The product names modeled in this software are trademarks of their respective companies that do not endorse and are not associated or affiliated with this simulation." | https://raw.githubusercontent.com/brummer10/GxPlugins.lv2/master/README.md | 2026-12-29
- R-98 | sounds | standard | "Do not preload catalog content onto devices or bundle it with your product without written permission from TONE3000." | https://www.tone3000.com/api/terms | 2026-12-29
- R-99 | sounds | standard | "Openly licensed IRs: impulse responses released under a license that allows sharing." | https://tone3000.com/policy | 2026-12-29
- R-100 | sounds | standard | "named sets of control values and possibly other state." | https://raw.githubusercontent.com/lv2/lv2/main/lv2/presets.lv2/presets.meta.ttl | 2026-12-29
- R-101 | sounds | standard | "You may not package, bundle, or redistribute tones obtained from TONE3000" | https://www.tone3000.com/terms | 2026-12-29
- R-102 | sounds | layout | "Easy preset sharing via email or iCloud" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29

## add a plugin
- R-103 | add a plugin | product | "AUv3 plug-in support with parameter automation" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-104 | add a plugin | product | "Neural amp modeling (NAM, AIDA-X)" | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-105 | add a plugin | practice | "Setting the model to use requires that your LV2 host supports atom:Path parameters." | https://raw.githubusercontent.com/mikeoliphant/neural-amp-modeler-lv2/main/README.md | 2026-12-29
- R-106 | add a plugin | practice | "We recommend that apps avoid dynamically loading code whenever possible" | https://developer.android.com/about/versions/17/behavior-changes-17?hl=en | 2026-12-29
- R-107 | add a plugin | standard | "All native files loaded using System.load() must be marked as read-only." | https://developer.android.com/about/versions/17/behavior-changes-17?hl=en | 2026-12-29
- R-108 | add a plugin | standard | "Applications must not download additional executable binary files" | https://www.f-droid.org/en/docs/Inclusion_Policy/ | 2026-12-29
- R-109 | add a plugin | standard | "This extension defines a simple mechanism that allows hosts to save and restore a plugin instance's state." | https://raw.githubusercontent.com/lv2/lv2/main/lv2/state.lv2/state.meta.ttl | 2026-12-29
- R-110 | add a plugin | standard | "an app may not download executable code (such as dex, JAR, .so files) from a source other than Google Play." | https://support.google.com/googleplay/android-developer/answer/16559646?hl=en | 2026-12-29
- R-111 | add a plugin | layout | "Because the user is involved in selecting the files or directories that your app can access, this mechanism doesn't require any system permissions" | https://developer.android.com/training/data-storage/shared/documents-files?hl=en | 2026-12-29

## companion
- R-112 | companion | product | "Learn to play the guitar at your own pace with step-by-step tutorials" | https://apps.apple.com/app/id1476695335 | 2026-12-29
- R-113 | companion | product | "the app will immediately recognize what you are playing" | https://apps.apple.com/app/id1476695335 | 2026-12-29
- R-114 | companion | practice | "will pop up if you fret the right note at roughly the right time." | https://www.guitarworld.com/features/simply-guitar-vs-yousician | 2026-12-29
- R-115 | companion | practice | "this app does not really help new guitarists learn in my opinion" | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- none | companion | standard | no standard for teaching an instrument was found that a script or a person could check
- R-116 | companion | layout | "just three sections: Courses, Songs and Chords." | https://www.guitarworld.com/features/simply-guitar-vs-yousician | 2026-12-29
- R-150 | companion | standard | "Apps must request explicit user consent and provide a clear visual and/or audible indication when recording, logging, or otherwise making a record of user activity." | https://developer.apple.com/app-store/review/guidelines/ | 2026-12-29

## Module: recording
Source: R-117
- R-117 | recording | product | "Recording Mode: Record your tunes and share them on social media." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-118 | recording | product | "Audio recording (raw input + processed output)" | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-119 | recording | product | "Included 2-track recorder (in-app purchase unlocks up to 8-tracks)" | https://apps.apple.com/us/app/-/id373750924 | 2026-12-29
- R-120 | recording | product | "Capture MIDI lets you retrieve the material you've just played on those tracks." | https://help.ableton.com/hc/en-us/articles/360000776450-Capture-MIDI | 2026-12-29
- R-121 | recording | product | "Export loops or entire tracks as professional quality WAV files" | https://apps.apple.com/us/app/koala-sampler-beat-maker/id1449584007 | 2026-12-29
- R-122 | recording | practice | "Record your tunes and share them on social media." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-123 | recording | standard | "On devices that run Android 10 or higher, you don't need storage-related permissions to access and modify media files that your app owns" | https://developer.android.com/training/data-storage/shared/media?hl=en | 2026-12-29
- R-124 | recording | standard | "By default, apps that target Android 10 (API level 29) or higher allow their audio to be captured." | https://developer.android.com/media/platform/av-capture?hl=en | 2026-12-29
- R-125 | recording | layout | "Don't display your app's own list of share targets or create your own" | https://developer.android.com/training/sharing/send?hl=en | 2026-12-29

## Module: practice tools
Source: R-126
- R-126 | practice tools | product | "Scrollable metronome with tap tempo, beat accents and independent volume." | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-127 | practice tools | product | "Includes speed trainer, metronome and tuner" | https://apps.apple.com/us/app/-/id373750924 | 2026-12-29
- R-128 | practice tools | product | "Interactive Loops: Play along with professionally crafted loops." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-129 | practice tools | product | "Backing tracks" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-130 | practice tools | product | "Presets and app startup restore the tempo, meter, accents, volume, visibility and play state." | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- R-131 | practice tools | practice | "The click stays out of recordings and exports." | https://raw.githubusercontent.com/Varcain/GuitarRackCraft/main/README.md | 2026-12-29
- none | practice tools | standard | no standard for a metronome was found; the rules for sound are in the module audio output

- none | practice tools | layout | a metronome is one panel with a tempo, a beat and a volume; no source on its layout was found

## Module: tunings
Source: R-132
- R-132 | tunings | product | "Support for world scales and temperaments, including Indian ragas, Arabic scales, and Balinese scales" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-133 | tunings | product | "i wish there were more tuning options and a way to mute strums consistently." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-134 | tunings | practice | "The low E string is tuned down one whole step (to D) and the rest of the strings remain in standard tuning." | https://en.wikipedia.org/wiki/Guitar_tunings | 2026-12-29
- R-135 | tunings | practice | "An open tuning allows the guitarist to play a chord by strumming the open strings (no strings fretted)." | https://en.wikipedia.org/wiki/Guitar_tunings | 2026-12-29
- none | tunings | standard | tunings are a custom of players, not a standard; see practice
- none | tunings | layout | a tuning is chosen from a list in the settings; no source on its layout was found

## Module: midi
Source: R-136
- R-136 | midi | product | "MIDI/MPE In/Out support" | https://apps.apple.com/us/app/id1064769019?l=en-us | 2026-12-29
- R-137 | midi | product | "MIDI Support: Connect your MIDI devices for enhanced control." | https://apps.apple.com/us/app/-/id1148690279 | 2026-12-29
- R-138 | midi | standard | "Provides classes for sending and receiving messages using the standard MIDI" | https://developer.android.com/reference/android/media/midi/package-summary?hl=en | 2026-12-29
- R-139 | midi | practice | "When there are more active notes in a Zone than available Channels, two or more notes will have to share the same Channel." | https://www.midi.org/midi-articles/midi-polyphonic-expression-mpe | 2026-12-29
- R-140 | midi | practice | "If there were any MIDI NoteOff message left in the buffer then they will be discarded and you may get stuck notes." | https://developer.android.com/reference/android/media/midi/package-summary?hl=en | 2026-12-29
- R-141 | midi | practice | "By scheduling events in the future we can mask scheduling jitter." | https://developer.android.com/reference/android/media/midi/package-summary?hl=en | 2026-12-29
- R-142 | midi | practice | "Note that AMidi blocks when writing data." | https://developer.android.com/ndk/guides/audio/midi?hl=en | 2026-12-29
- R-143 | midi | practice | "The normal Bluetooth pairing UI on Android does not support BLE-MIDI." | https://groups.google.com/g/android-midi/c/RdxL54PFJuw | 2026-12-29
- R-144 | midi | standard | "companion device pairing performs a Bluetooth or Wi-Fi scan of nearby devices on behalf of your app without requiring the ACCESS_FINE_LOCATION permission." | https://developer.android.com/develop/connectivity/bluetooth/companion-device-pairing?hl=en | 2026-12-29
- none | midi | layout | one switch and a list of devices; no source on its layout was found

