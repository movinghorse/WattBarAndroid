<p align="center"><img src="app/src/main/res/drawable/brand.webp" width="88" alt="WattBar"></p>

# WattBar · Android

[简体中文](README.md) · **English** · [Source release](https://github.com/movinghorse/WattBarAndroid/releases/latest) · [MIT](LICENSE)

[![Android CI](https://github.com/movinghorse/WattBarAndroid/actions/workflows/check.yml/badge.svg)](https://github.com/movinghorse/WattBarAndroid/actions/workflows/check.yml)

WattBar shows net battery power on Android. It samples once a second in the foreground and displays charge level, voltage, signed current, temperature and a 60-second graph with average and peak power. No network access, extra permissions or saved history. The app interface is in Simplified Chinese.

<p align="center"><img src="docs/images/charging.png" width="320" alt="WattBar · 98% · 3.85 W"></p>

**Why just 3.85 W while plugged in?** At 98% charge the phone reported 4.472 V and 860 mA. Multiplying 4.472 by 0.860 gives about 3.85 W flowing into the battery. Phone load and conversion losses are separate. Measure USB input with an external meter.

## Run on a device

Requires Android 8.0 (API 26) or newer. This release ships source, not a developer-signed debug APK. Open the project in Android Studio and run the app module on a phone, or use JDK 21, Android SDK 35 and the included Gradle wrapper:

```sh
git clone https://github.com/movinghorse/WattBarAndroid.git
cd WattBarAndroid
./gradlew :app:testDebugUnitTest :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows use `gradlew.bat`. Uninstall an older test build first if its signing key differs. Emulators are useful for layout checks, not power measurements.

## Reading the display

- WattBar combines instantaneous current from [BatteryManager](https://developer.android.com/reference/android/os/BatteryManager) with voltage and status from the battery broadcast. Watts are unsigned. A phone can briefly discharge even while Android reports it as charging.
- Missing readings leave gaps and do not affect statistics. Zero counts. Hardware may update more slowly than the display. Pause freezes readings. A power source or status change, or a sampling gap over 2.5 seconds, resets the window.
- Tested on HONOR FLC-AN00. Only on this model, a charge counter of 1–6000 and an absolute raw current up to 30000 select mA instead of µA. Other devices use the standard µA conversion.

Other platforms: [macOS](https://github.com/movinghorse/WattBar) · [HarmonyOS](https://github.com/movinghorse/WattBarHarmony)

[Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) · [Changelog](CHANGELOG.md)
