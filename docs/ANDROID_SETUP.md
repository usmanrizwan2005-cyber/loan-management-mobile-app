# Android Setup

The Android app lives in `android/` and is built as a native Kotlin + Jetpack Compose app.

## Current Step

The native project foundation is in place:

- Kotlin Android project structure.
- Jetpack Compose and Material 3.
- Firebase Auth and Firestore dependencies prepared.
- Native sign-in, welcome, dashboard, bottom navigation, and portfolio screen scaffolding.
- Shared loan models and status/payment calculation logic.
- Gradle wrapper included and debug build verified.

Firebase sign-in and Firestore are not connected yet. That is the next build step after Android tooling is installed and the Firebase Android app config is available.

## Required Local Tools

Install these before running the Android build:

- JDK 17 or newer.
- Android Studio.
- Android SDK Platform 36.
- Android SDK Build Tools.

After installing Android Studio, open the `android/` folder as the Android project.

## Firebase Config

When we connect Firebase, download the Android `google-services.json` file from Firebase Console and place it here:

```text
android/app/google-services.json
```

That file is ignored by Git so local Firebase config is not accidentally committed.

## Build Commands

From the Android project folder:

```bash
cd android
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
cd android
.\gradlew.bat assembleDebug
```

The Gradle wrapper is included in this repo. A verified debug build was produced with:

```powershell
.\gradlew.bat assembleDebug
```

## Next Build Step

1. Add the Android Firebase app in Firebase Console.
2. Add `google-services.json`.
3. Enable the Google Services Gradle plugin.
4. Replace the temporary sign-in navigation with real Firebase Google sign-in.
5. Connect Firestore and replace sample loans with real user loans.
