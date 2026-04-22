# DuoComm - Communication Practice App Specification

## 1. Project Overview

**Project Name:** DuoComm  
**Type:** Android Native Application  
**Core Functionality:** A Duolingo-style gamified app for building consistency in practicing communication skills (public speaking, conversations, interviews). Features streak tracking, practice sessions, and home screen widgets.

## 2. Technology Stack & Choices

- **Framework:** Native Android with Kotlin 1.9.x
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)
- **UI Framework:** Jetpack Compose with Material Design 3
- **Architecture:** MVVM + Clean Architecture
- **State Management:** Kotlin StateFlow + Compose State
- **Dependency Injection:** Hilt
- **Local Database:** Room
- **Navigation:** Jetpack Compose Navigation
- **Haptics:** Android VibrationEffect API
- **Widgets:** Glance (Jetpack Compose for App Widgets)
- **Build System:** Gradle 8.4 with Kotlin DSL

## 3. Feature List

### Core Features
1. **Practice Sessions** - Interactive communication exercises (speech practice, conversation prompts, interview questions)
2. **Daily Streak Tracking** - Track consecutive days of practice with visual streak counter
3. **Progress Dashboard** - View practice history, streaks, and achievements
4. **Home Screen Widget** - Duolingo-style widget showing current streak and quick practice button

### UI/UX Features
5. **Haptic Feedback** - Tactile responses on interactions (success, failure, button taps)
6. **Gamified Progress** - XP points, level progression, achievement badges
7. **Animated Transitions** - Smooth animations between screens

### Practice Types
- **Speech Practice:** Timed speaking exercises with prompts
- **Conversation Prompts:** Scenarios for practicing everyday conversations  
- **Interview Questions:** Common interview questions with sample responses

## 4. UI/UX Design Direction

### Visual Style
- **Design System:** Material Design 3 with custom theming
- **Aesthetic:** Clean, playful, modern - inspired by Duolingo's friendly interface
- **Typography:** Bold, rounded fonts for headings; clean sans-serif for body

### Color Scheme
- **Primary:** Vibrant Green (#58CC02) - represents growth and progress
- **Secondary:** Bright Blue (#1CB0F6) - for interactive elements
- **Error/Wrong:** Coral Red (#FF4B4B)
- **Success/Correct:** Mint Green (#1DD958)
- **Background:** Light cream/white (#F7F7F7)
- **Surface:** Pure White (#FFFFFF)
- **Dark accents:** Dark Gray (#3C3C3C)

### Layout Approach
- **Navigation:** Bottom navigation bar with 3 tabs (Home, Practice, Profile)
- **Home Screen:** Widget-like cards showing streak, daily goal, and quick actions
- **Practice Screen:** Full-screen interactive sessions with progress bar
- **Cards:** Rounded corners (16dp), subtle shadows, playful colors
- **Buttons:** Large, pill-shaped CTA buttons with haptic feedback
