# ZARU AI Android

ZARU AI is an Android chat app foundation with a configurable OpenAI-compatible online provider. The app is designed so a true on-device GGUF runtime can be added as a separate provider without changing the chat UI.

## Current status
- Android app shell and chat interface.
- Optional OpenAI-compatible API mode; endpoint, model and key are configured on the device.
- GitHub Actions debug APK build.
- **Local/offline LLM inference is not yet integrated.** The app must not claim offline AI until the native model runtime and a compatible model are included and device-tested.
- API keys are stored only in the app's private preferences. Do not commit keys to GitHub.

## Build
GitHub Actions runs `assembleDebug` on pushes to `main`. Download the `zaru-debug-apk` artifact from the Actions run.

## Device notes
A first online request requires internet and a valid provider endpoint/key. Offline speech recognition and Urdu voices depend on Android language packs. A successful CI build confirms compilation, not runtime/model performance on every phone.

Build workflow trigger enabled; see Actions for the APK artifact.
