# ZARU AI

ZARU is being developed as a two-part Android system:

- **Owner / Host phone:** keeps the GGUF model on the owner's storage and performs inference locally.
- **ZARU Lite:** a small chat client for a friend's phone. It sends chat requests to the owner's host API; it does not contain or download the GGUF model.

## Current build status

The `lite/` Android application is the first client milestone. It provides an Urdu-first chat screen and connects to an OpenAI-compatible endpoint at `/v1/chat/completions`. The endpoint URL and optional bearer token are configured in the app's Server dialog.

**Important:** The Lite APK is a client only. It does not make the owner's Android phone a public server. The owner-side Android host service, GGUF loading from the memory card, secure internet reachability, authentication, and end-to-end device testing still need to be implemented and verified. Do not share an unauthenticated public endpoint.

## Model

The Qwen2.5-1.5B-Instruct Q4_K_M GGUF is a separate model download (about 1.12 GB). It is not embedded in either APK. Keep it on the memory card; the owner app must be granted access to that file. The current upstream llama.android sample copies a selected model into app-private storage, so direct SD-card streaming needs a custom implementation.

## Build

GitHub Actions builds the Lite Android APK and also builds the upstream llama.cpp Android sample as a separate inference-engine test artifact. A successful build only proves compilation, not that the complete owner-host + friend-client system is ready.
