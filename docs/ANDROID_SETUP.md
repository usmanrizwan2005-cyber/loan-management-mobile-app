# Android Setup

The Android app lives in `android/` and is built as a native Kotlin + Jetpack Compose app.

## Current Step

The native project foundation is in place:

- Kotlin Android project structure.
- Jetpack Compose and Material 3.
- Firebase Auth and Firestore wired into the Android app.
- Native sign-in, welcome, dashboard, bottom navigation, and portfolio screen scaffolding.
- Shared loan models and status/payment calculation logic.
- Gradle wrapper included and debug build verified.

Firebase Android app details:

- Firebase project: `loan-management-app-ca579`
- Android package name: `com.loanmanager.mobile`
- Firebase Android app id: `1:957450939217:android:baff44c677fafc24e10170`

The local `google-services.json` file has been downloaded into `android/app/` and is ignored by Git.

## Required Local Tools

Install these before running the Android build:

- JDK 17 or newer.
- Android Studio.
- Android SDK Platform 36.
- Android SDK Build Tools.

After installing Android Studio, open the `android/` folder as the Android project.

## Firebase Config

If you ever need to refresh the Android `google-services.json` file from Firebase Console, place it here:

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

## Current Result

- Google Services plugin enabled.
- Firebase Google sign-in wired with Credential Manager.
- Firestore listener connected for the signed-in user's active loans.
- Verified debug APK built successfully.

## Next Build Step

1. Open the app on a real Android device or emulator.
2. Verify Google sign-in works on-device.
3. Verify your real Firestore loans appear in Portfolio.
4. Build the native Add Loan form.
5. Build native Loan Details, payments, archive, and settings polish.
