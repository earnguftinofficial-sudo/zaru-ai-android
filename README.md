# Karaboz AI for Android

Karaboz AI is an Urdu-first native Android client for the Karaboz API running on the same Android phone in Termux.

## Automatic local connection

The app defaults to `http://localhost:8000`. This is the local Termux `app_server.py` proxy. That proxy serves the web UI and forwards chat requests to the authenticated API on port 8080 using the API key stored privately in Termux. Therefore the APK does not contain or need the API key, and no public Cloudflare URL is needed when the app and Termux are on the same phone.

Keep these Termux services running:
- `app_server.py` on port 8000
- Karaboz API on port 8080
- the configured local AI engine/upstream (for example Qwen on port 8081)

The app uses `GET /` on the local proxy for a connection check and `POST /v1/chat/completions` for chat. Settings also accepts an external HTTPS API endpoint; an API key is required only for that direct external connection.

## Features

- Urdu-first native chat UI.
- Local Termux proxy configured by default.
- No API key embedded in the APK or committed to GitHub.
- Complete-answer system guidance and local conversation history.
- Cleartext networking is allowed only for localhost; external endpoints must use HTTPS.

## Build

GitHub Actions builds a debug APK on every push to `main`. The artifact is named `karaboz-ai-apk`.