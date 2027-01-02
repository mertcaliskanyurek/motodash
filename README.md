# MotoDash

A landscape-first, glove-friendly Android motorcycle launcher (`CATEGORY_HOME`) built for sunlight legibility and AMOLED night riding.

Designed to stay out of the way on handlebar mounts: oversized touch targets (64dp+), high-contrast themes, live ride telemetry, universal media controls, and a floating quick-return bar when using navigation apps like Google Maps or Waze.

## Screenshots

<img width="2424" height="1080" alt="Screenshot_20261229_205433" src="https://github.com/user-attachments/assets/2eafcd58-228f-402d-a33c-6c058c3b8479" />

<img width="2424" height="1080" alt="Screenshot_20261229_205841" src="https://github.com/user-attachments/assets/5027e8ed-d460-4f58-9053-f3a065383971" />

<img width="2424" height="1080" alt="Screenshot_20261229_205703" src="https://github.com/user-attachments/assets/b80a9516-a7b6-40cb-95f6-9846c931dd07" />

<img width="2424" height="1080" alt="Screenshot_20261229_205640" src="https://github.com/user-attachments/assets/cb9e0e7d-8bd4-444b-b00a-34e479e88f25" />




## Download

Download the latest signed APK from [GitHub Releases](https://github.com/mertcaliskanyurek/motodash/releases/latest) (requires Android 8.0 / API 26 or newer).

## Features

- **Split Landscape Cockpit (`sensorLandscape`)**
  - **Left Panel — Ride Computer:** Configurable GPS speedometer (km/h or mph) with speed warning limit, lean angle indicator with 1-tap zero/calibration, compass heading, altitude, battery level & overheat alert, and clock.
  - **Right Panel — Media & Quick Actions:** Universal media controller (album art backdrop, track info, giant Prev / Play-Pause / Next buttons) that works with Spotify, YouTube Music, Apple Music, etc., plus 4 customizable quick-launch shortcuts.
- **Glove-Friendly Controls**
  - Minimum 64dp touch targets, strong haptic feedback, always-visible Day/Night toggle, Settings button, and an Exit button to return to your phone's normal launcher (with one-tap launcher switch when MotoDash is set as default Home).
- **Theme & Display**
  - Default **KTM Orange + AMOLED Black** plus Yamaha Blue, Kawasaki Green, Ducati/Honda Red, BMW Light Blue, and High-Visibility Yellow.
  - **Auto** (ambient light sensor with hysteresis / system fallback), **Day** (sunlight high-contrast), and **Night** (pure black).
  - Optional keep-screen-on and auto max brightness while charging.
- **App Drawer & Floating Ride Bar**
  - Oversized landscape grid of installed launchable apps.
  - Optional draggable floating overlay (`SYSTEM_ALERT_WINDOW`) when launching external apps, showing a **Back to MotoDash** button, live speed, and media controls. Configurable position, size, and opacity.

## Permissions & Privacy

Everything runs locally on your device — **no accounts, no analytics, no tracking, no ads.** MotoDash also avoids `QUERY_ALL_PACKAGES` and `AccessibilityService` to stay compliant with Google Play policies.

| Permission | Why it's used | Required? |
| --- | --- | --- |
| Location (`ACCESS_FINE_LOCATION`) | GPS speed, compass heading, and altitude | Optional |
| Notification Access | Universal `MediaSession` control for music apps | Optional |
| Display Over Other Apps (`SYSTEM_ALERT_WINDOW`) | Floating ride bar over Maps / Waze | Optional |
| Default Home App (`ROLE_HOME`) | Use MotoDash as your home launcher | Optional |

Missing permissions are handled gracefully with clear tap-to-enable prompts.

## Building from Source

### Prerequisites

- **Android Studio** (recent stable release with AGP 9.2 support)
- **JDK 21** (configured automatically by Gradle toolchain if available)
- **Android SDK** with **API 36 (36.1)** installed
- Minimum supported device: **Android 8.0 (API 26)**

### Clone & Build

```bash
git clone https://github.com/mertcaliskanyurek/motodash.git
cd motodash

# Build the debug APK
./gradlew :app:assembleDebug

# Install directly onto a connected device or emulator
./gradlew :app:installDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Tests & Code Quality

```bash
# Run JVM unit and DataStore integration tests
./gradlew :app:testDebugUnitTest

# Run Compose UI tests (requires a connected device or emulator)
./gradlew :app:connectedDebugAndroidTest

# Run Ktlint, Detekt, and Android Lint
./gradlew :app:ktlintCheck :app:detekt :app:lintDebug

# Auto-format Kotlin files
./gradlew :app:ktlintFormat
```

### Release Builds

To build an unsigned release APK locally:

```bash
./gradlew :app:assembleRelease
```

To sign a release build for distribution, configure your own keystore locally (never commit `*.jks`, `*.keystore`, or `keystore.properties` — they are ignored by `.gitignore`).

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

Released under the [MIT License](LICENSE).
