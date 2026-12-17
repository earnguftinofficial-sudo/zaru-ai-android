# Karaboz AI for Android

Karaboz AI is an Urdu-first Android chat client for the user's existing OpenAI-compatible Karaboz API.

## What the APK includes

- Native Android chat screen with Urdu-first layout.
- HTTPS server address and private API-key settings.
- Server health check using `GET /health`.
- Chat requests to `POST /v1/chat/completions`.
- Local conversation history and a clear-chat action.
- API credentials remain on the device in app-private preferences; they are not embedded in the APK or committed to GitHub.

## Connect your Karaboz API

1. Install the APK.
2. Open **سرور**.
3. Enter your public HTTPS API base URL (without a trailing slash), for example your Cloudflare HTTPS hostname.
4. Enter the private API key stored on your owner phone.
5. Tap **رابطہ چیک**, then **محفوظ کریں**.

The app calls `/health` to check availability and sends authenticated requests to `/v1/chat/completions`.

**Security:** Never put the API key in source code, GitHub Actions files, or a publicly shared APK. Use HTTPS only. The API key is stored locally in the app's private preferences. For a public multi-user launch, issue separate revocable keys per user rather than sharing the owner key.

## Build

GitHub Actions builds the debug APK on every push to `main`, and can also be started manually from the Actions tab. The resulting artifact is named `karaboz-ai-apk`.
