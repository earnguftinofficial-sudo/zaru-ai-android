# ZARU AI — Offline Android build

This repository builds an Android chat app using the official **llama.cpp Android GGUF inference engine**. It does not use an API key, cloud chat endpoint, or remote inference service.

## Important model requirement
The APK contains the native inference engine, **not the language model weights**. Before chatting offline, download a compatible GGUF instruct model while connected to Wi-Fi, then open the app and select that .gguf file using the model picker. Once the model is stored on the phone, airplane mode can be enabled and inference runs locally.

For this device class, start with a small 0.5B–1B parameter quantized GGUF model (Q4). Larger models may be slow or run out of memory. The first model download requires internet; the actual chat generation after model loading does not.

## Build
GitHub Actions builds the official llama.cpp Android example against its native Android inference library and uploads an APK artifact named `zaru-ai-offline-debug-apk`.

Open the Actions tab, select the latest successful **ZARU AI Offline APK** run, and download the artifact.

## Honest status
A successful CI build proves that the Android project compiles. It does not prove performance on every phone. Test model loading and generation on the target device. The upstream example currently asks the user to select a GGUF model from device storage.
