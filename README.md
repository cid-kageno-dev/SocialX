# SocialX AI

A local-first Android assistant that helps you understand chats and write replies. Everything stays on the device except AI inference, and it never sends a message for you.

**Target device:** Samsung Galaxy A36. **Status:** in development, see [PLAN.md](PLAN.md).

## What works today
- Dark Compose UI with Home, Contacts and a Settings placeholder.
- Contacts: add, list, delete. Names are encrypted and duplicates rejected.
- Encrypted API key storage (no entry screen yet).
- Database tables for contacts and memories, and interfaces for AI and screen reading.

## Planned features
- Per-contact memories that you review, edit, approve or delete.
- Screen understanding (MediaProjection + on-device OCR) and a floating assistant.
- Context-aware reply suggestions and restyling (natural, confident, funny, romantic, flirty).
- Gemini and OpenAI behind one provider interface.

## Languages
English, Bangla script, romanized Bangla and romanized Hindi (Hinglish), including code-switching. Replies keep the conversation's language and should sound natural, slang included.

## Privacy rules
1. Ask for explicit permission before any conversation data goes to an AI provider.
2. Never send messages automatically.
3. Only approved memories reach a prompt. Sensitive ones need separate permission.
4. Never hardcode or commit API keys or keystores. Personal development keys are stored only on the device and never ship in a public APK.

## Modules
| Module | Responsibility |
|---|---|
| `app` | Screens, navigation, wiring |
| `core` | Database, encryption, shared models |
| `contacts` | Contact logic |
| `memory` | Memory rules |
| `chat` | Message models |
| `ai` | Provider interface and privacy gate |
| `screencapture` | Screen reading |
| `ui` | Theme and shared components |

## Stack
Kotlin, Jetpack Compose, Navigation 3, Room 3 with bundled SQLite, DataStore, Android Keystore (AES-GCM, HMAC). `minSdk` 34, `targetSdk` 37, `compileSdk` 37.2. Exact versions are in `gradle/libs.versions.toml`.

## Build and install (phone only)
1. Push to `main`. GitHub Actions runs `testDebugUnitTest` and `assembleDebug`.
2. Open the successful run and download the `socialx-debug` artifact.
3. Unzip it in My Files and tap `app-debug.apk`. If Auto Blocker stops it, turn it off for the install, then turn it back on.
4. Milestone 1 uses a fixed debug signing key from GitHub Secrets, so app updates preserve existing data. The key is never included in source or artifacts.

## Development rules
- Work one milestone at a time and stop for review.
- Keep the module boundaries and add as few dependencies as possible.
- Use stable, compatible library versions.
- Handle errors and add tests with each feature.
- Do not report something as working unless it was built and tested.
