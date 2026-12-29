# my-guitar

A guitar on an Android phone: touch the frets, strum, and hear it clean or through an amp and a cabinet from open source LV2 plugins. Offline, free, no sign-in.

What the first version does: [first version](.spec-engine/changes/my-guitar/first-version.md). What the whole product must do, approved on 29 December 2026: [specification](.spec-engine/changes/my-guitar/01_SRS.md).

## Install
Open the newest finished run of [Android app on main](../../actions/workflows/android.yml?query=branch%3Amain+event%3Apush) (sign in to GitHub), download `my-guitar-app` under Artifacts, unzip it on the phone and open the `.apk`. It needs Android 8 or newer and an arm64 phone.

## Build it yourself
You need Linux, JDK 17, Gradle 8.7, meson, ninja, pkg-config and the Android SDK with NDK 28.2.13676358, with `ANDROID_HOME` and `ANDROID_NDK_HOME` set.

```sh
./scripts/fetch_deps.sh            # source code of the plugins and the plugin host
./scripts/build_plugins_arm64.sh   # builds them for the phone
gradle :app:assembleRelease        # app/build/outputs/apk/release/
```

## Tests
- `./tests/native/run.sh`: the sound engine with the real plugins, on Linux (needs `liblilv-dev lv2-dev`).
- `gradle :app:testReleaseUnitTest`: touch and strum rules.
- `./tests/phone/check.sh <apk>`: starts and plays the app on a connected phone or emulator.

## Where things are
- `app/src/main/java`: the screen, the touch rules, saved settings.
- `app/src/main/cpp`: strings, amp chain, audio output (Oboe), LV2 plugin host (lilv).
- `scripts`: plugin sources at fixed versions, and their build.

## Signing
Android updates an app only when both builds have the same key. The build server takes the key from the repository secrets `SIGNING_KEY_BASE64` (a PKCS12 file with the alias `my-guitar`) and `SIGNING_KEY_PASSWORD`. Without them each build gets a throwaway key and the old app must be uninstalled first. The key never goes into this repository: it is public.

## Licence
GPL-3.0-or-later, see [LICENSE](LICENSE). It bundles GxBlueAmp and GxUltraCab by brummer10 (GPL-3.0), lilv, serd, sord, sratom, zix and LV2 (ISC), and Oboe (Apache-2.0). The app shows all licence texts, from `app/src/main/assets/licences.txt`.
