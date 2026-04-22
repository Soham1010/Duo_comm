# DuoComm

A gamified communication practice app for building consistency in practicing speaking skills.

## Features

- **Practice Sessions** - Speech practice, conversation prompts, and interview questions
- **Daily Streak Tracking** - Track consecutive days of practice
- **Home Screen Widget** - Quick access to streak and practice button
- **Haptic Feedback** - Tactile responses on interactions
- **XP & Progress** - Level progression and achievement badges

## Tech Stack

- Kotlin 1.9.x
- Jetpack Compose + Material Design 3
- MVVM + Clean Architecture
- Hilt (DI)
- Room (Local Database)
- Jetpack Glance (Widgets)
- Gradle 8.4

## Building

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`

## Screens

- **Home** - Streak counter, daily goal, quick actions
- **Practice** - Interactive practice sessions
- **Profile** - Progress history and achievements

## Requirements

- Min SDK: 26 (Android 8.0)
- Target SDK: 34 (Android 14)