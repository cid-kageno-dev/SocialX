# SocialX AI (Milestone 0)

## Setup
1. Install a current Android Studio with JDK 17 or newer and the Android 37 SDK.
2. Open this folder and let Gradle sync (needs internet).

## Build and test
    ./gradlew testDebugUnitTest
    ./gradlew assembleDebug
    ./gradlew :core:connectedDebugAndroidTest   # phone attached
APK: `app/build/outputs/apk/debug/app-debug.apk`. Install with `./gradlew installDebug` (USB debugging on; turn off Samsung Auto Blocker).

## Status
- Present: modules, dark theme, placeholder navigation, initial Room schema (contacts, memories), Keystore-encrypted API key storage (no entry screen yet), interfaces for AI and screen reading.
- Not present: AI calls, OCR, capture, overlay, contact and memory screens, Hilt, the other four tables, release signing.
- Never commit API keys or keystores.

## Unverified
The Android build has not been run. Check versions first if sync fails.
