# Zentra Media Player (Android)

Native Android starter project using Kotlin, Jetpack Compose, AndroidX Media3 ExoPlayer and the Android system Equalizer.

## Current implementation
- Select a local audio or video file using Android's document picker.
- Play selected media with Media3 ExoPlayer.
- Show playback controls through Media3 PlayerView.
- Attach the device-provided Android Equalizer and expose its available bands.
- Dark Material 3 interface.

## Planned development
- Audio cutter: trim, split and export.
- Video cutter: trim, split and export.
- Live and recorded-media noise reduction / voice enhancement.
- Foreground media playback service and notification controls.
- Playlists, subtitle selection and additional codec integrations.
- Unit, UI, compatibility and performance tests.

These planned features are not represented as implemented. Format support depends on codecs, Android version, device decoders and legally compatible optional decoder libraries. Equalizer availability and band count also vary by device.

## Requirements
- Android Studio (current stable)
- JDK 17
- Android SDK Platform 35
- Gradle 8.9 (the GitHub Actions workflow installs it)

## Open and run
1. Clone this repository.
2. In Android Studio, open the android/ZentraMediaPlayer directory.
3. Allow Gradle sync to finish.
4. Connect an Android phone with USB debugging enabled, or start an emulator.
5. Select the app run configuration and press Run.

## Build a debug APK locally
From the android/ZentraMediaPlayer directory:

    gradle assembleDebug

APK output:

    app/build/outputs/apk/debug/app-debug.apk

Install it with:

    adb install -r app/build/outputs/apk/debug/app-debug.apk

## Package
com.zentra.mediaplayer

## Release note
This is an early starter build, not a production-ready Play Store release. Complete the planned modules, add tests and privacy disclosures, review third-party codec licensing, and test on physical devices before public distribution.
