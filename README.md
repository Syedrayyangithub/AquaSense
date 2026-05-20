# AquaSense

**AquaSense** is an Android app that helps you learn about water conservation, track habits, and build awareness of daily water use. The UI is built with Jetpack Compose and Material 3 under the `AquaSenseTheme`.

## Features

| Tab | Description |
|-----|-------------|
| **Dashboard** | Overview of quiz and challenge progress, streaks, points, and recent activity with shortcuts to other sections |
| **Calculator** | Estimate daily water usage from activities such as showers, toilet flushes, dishes, laundry, and gardening |
| **Challenges** | Daily, weekly, and monthly conservation challenges with points and indoor/outdoor categories |
| **Quiz** | Multiple-choice quizzes on water conservation topics with scoring |
| **Tips** | Curated list of practical water-saving tips |

The app also schedules **periodic reminders** (every 6 hours) via WorkManager with water conservation tips. On Android 13+, notification permission is requested at launch.

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Material Icons Extended
- **Background work:** AndroidX WorkManager
- **Min SDK:** 24 (Android 7.0)
- **Target / compile SDK:** 35

## Project structure

```
app/src/main/java/com/example/lasttry/
├── MainActivity.kt              # App entry, navigation, tips list
├── DashboardScreen.kt           # Home dashboard
├── WaterFootprintCalculator.kt  # Usage calculator
├── WaterConservationChallenges.kt
├── WaterQuizScreen.kt
├── WaterNotificationManager.kt
└── ui/theme/                    # AquaSenseTheme, colors, typography
```

## Requirements

- [Android Studio](https://developer.android.com/studio) (Ladybug or newer recommended)
- JDK 11+
- Android SDK with API 35

## Getting started

1. Clone or open this repository in Android Studio.
2. Let Gradle sync finish (wrapper and version catalog are included).
3. Connect a device or start an emulator (API 24+).
4. Run the **app** configuration.

From the command line (Windows):

```bash
gradlew.bat assembleDebug
```

Install the debug APK from `app/build/outputs/apk/debug/`.

## Permissions

| Permission | Purpose |
|------------|---------|
| `POST_NOTIFICATIONS` | Show conservation tip notifications (Android 13+) |
| `RECEIVE_BOOT_COMPLETED` | Reschedule work after device reboot |
| `SCHEDULE_EXACT_ALARM` | Reliable periodic notification timing |

## Running tests

```bash
gradlew.bat test              # Unit tests
gradlew.bat connectedAndroidTest   # Instrumented tests (device/emulator required)
```

## License

No license file is included. Add one if you plan to distribute or open-source this project.
