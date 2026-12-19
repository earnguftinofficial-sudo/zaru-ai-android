# Country Helper for TikTok

An independent Android helper that lets a person choose and save a country/region, search an alphabetical country list, and then open TikTok's official sign-up page.

## Important limitations

- This is not an official TikTok app and is not affiliated with TikTok.
- The selected country is saved only inside this helper. TikTok does not provide a public registration API or documented parameter that lets this app force the country on TikTok's signup form.
- The Continue button opens https://www.tiktok.com/signup. The user must confirm/select the desired country on TikTok itself.
- The app never asks for, collects, or stores a TikTok password, phone verification code, or email verification code.
- Account registration, eligibility checks, verification and country/region rules remain controlled by TikTok.

## Build

From the repository root:

```bash
gradle --no-daemon :tiktok-country-helper:assembleDebug
```

The debug APK is written under:

`tiktok-country-helper/build/outputs/apk/debug/`
