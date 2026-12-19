# Country Helper for TikTok

An independent Android helper for choosing and remembering a country before opening TikTok's official sign-up page.

## How it works

1. Search and select a country in this app.
2. The selected country is saved on the device and remains selected when the helper is reopened.
3. Tap Continue. The app shows the selected country and its calling code, then opens TikTok's official sign-up page.
4. On TikTok, choose the same country in TikTok's own phone country-code selector and finish registration directly with TikTok.

## Important limitations

- This is an independent helper, not an official TikTok app and not affiliated with TikTok.
- TikTok does not document a public sign-up URL parameter or registration API that lets this helper set the country in TikTok's form. The app therefore does not pretend to change TikTok's form or inject scripts into it.
- The selected country is remembered locally by this helper. The user must select it in TikTok's own country-code menu.
- A phone country calling code is not a guarantee of the TikTok account region. TikTok controls account registration and region eligibility.
- Never enter TikTok passwords or verification codes into this helper. They belong only on TikTok's official sign-up flow.

## Build

From the repository root:

```bash
gradle --no-daemon :tiktok-country-helper:assembleDebug
```

The debug APK is written under:

`tiktok-country-helper/build/outputs/apk/debug/`
