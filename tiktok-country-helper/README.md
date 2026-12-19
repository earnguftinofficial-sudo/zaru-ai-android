# Country Helper for TikTok

An independent Android helper that remembers a country choice and opens TikTok's official sign-up page inside this app.

## How it works

1. Search and select a country in the helper.
2. The selection is saved locally and remains selected next time.
3. Tap Continue. TikTok's official sign-up website opens inside the app in an Android WebView.
4. A header inside the sign-up screen shows the country selected in the helper and its calling code. On TikTok's own phone sign-up form, the user manually chooses the same country from TikTok's country-code menu.

## Important limitations

- This is an independent helper, not an official TikTok app and not affiliated with TikTok.
- The chosen country is passed to the in-app screen for display; it is not sent as a registration-country setting to TikTok.
- TikTok controls its own sign-up form. There is no documented public parameter/API that lets this helper force TikTok's country-code dropdown to a selected value.
- The selected phone calling code does not guarantee the TikTok account's region or eligibility.
- Never enter TikTok passwords or verification codes anywhere except TikTok's official sign-up page.
- If TikTok blocks sign-up inside WebView on a device, use the in-screen "Open in browser" fallback.

## Build

```bash
gradle --no-daemon :tiktok-country-helper:assembleDebug
```

APK output:

`tiktok-country-helper/build/outputs/apk/debug/`
