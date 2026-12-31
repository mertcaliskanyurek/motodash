# Contributing to MotoDash

Thanks for helping improve MotoDash! Keep changes focused, simple, and glove-friendly.

## Before Opening a Pull Request

Run the local checks and make sure they pass:

```bash
./gradlew :app:ktlintFormat   # auto-format if needed
./gradlew :app:ktlintCheck :app:detekt :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

If your change affects UI, also run `./gradlew :app:connectedDebugAndroidTest` on a device or emulator.

## Guidelines

- **Glove ergonomics:** Keep primary interactive controls at `64dp` or larger with high Day/Night contrast.
- **Play Store compliance:** Do not add `QUERY_ALL_PACKAGES` or `AccessibilityService`. Use explicit `<queries>` intents in `AndroidManifest.xml`.
- **Keep it simple:** Follow the existing Clean Architecture + MVI conventions and avoid unnecessary abstractions or new dependencies.
- **Safety & privacy:** Do not introduce tracking, analytics, or network calls.
- **Tests:** Add or update unit tests for ViewModel/domain logic changes and UI tests for new interactive screens.

## Reporting Issues

Include your Android version, device model, mount orientation (if sensor-related), and steps to reproduce.
