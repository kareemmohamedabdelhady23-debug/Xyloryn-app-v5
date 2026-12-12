# XYLORYN Official Owner App — Version 1.0 (Prototype)

**POWER. SILENCE. CONTROL.**

Official Android Owner App prototype built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **MVVM** architecture.

## Requirements
- **Android Studio Ladybug (2024.2.1)** or newer
- **JDK 17** (bundled with Android Studio)
- **Android SDK 35** (Compile/Target SDK 35, Min SDK 26)
- Internet connection on first Gradle sync to download AndroidX / Compose dependencies

## Building & Running the APK

### Option 1: Android Studio (Recommended)
1. Extract `XylorynOwnerApp.zip`.
2. Open **Android Studio** -> **Open** -> select the `XylorynOwnerApp` folder.
3. Wait for Gradle Sync to complete (Android Studio will automatically download Gradle 8.9 and the Jetpack Compose dependencies defined in `gradle/libs.versions.toml`).
4. Connect a physical Android device (USB Debugging enabled) or launch an Android Emulator (API 26+).
5. Click **Run** (`Shift + F10`) to install and launch the app, or **Build > Build Bundle(s) / APK(s) > Build APK(s)** to generate `app/build/outputs/apk/debug/app-debug.apk`.

### Option 2: Command Line (with Android SDK & Gradle installed)
```bash
cd XylorynOwnerApp
gradle assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Prototype Notes
- All vehicle telemetry, alerts, and quick actions (Lock, Unlock, Lights, Climate, Find Vehicle) are **interactive UI demonstrations using clearly labeled DEMO DATA**.
- Language switching between **English (LTR)** and **Arabic (RTL)** is available directly in the Home top bar (`عربي` / `EN`) and in **Profile > Language & Region**.
- Loading and connection-error states can be tested from **Profile > Prototype Diagnostics**.
