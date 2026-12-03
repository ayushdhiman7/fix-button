# Fix Button

An Android accessibility overlay that helps correct messages in the text field you are using.

## Features

- **Normal:** Corrects spelling, grammar and punctuation while preserving your words and tone.
- **Rewrite:** Makes the message more natural and fluent without changing its meaning.
- **Flirty:** Makes suitable personal chats more playful and subtly flirty without inventing extra context.
- Understands English, Roman Hindi (Hinglish), and mixed Hindi-English, including phonetic chat spellings such as `ap`, `rha`, `bhr`, and `bjh`.
- Shows the floating Fix Button only when an editable, non-password field is focused and an input-method (keyboard) window is visible.
- Checks that the original text and focused field have not changed before replacing anything.

## Build

- Open this folder in Android Studio and use **Build > Build APK**.
- Or push to GitHub and run **Actions > Build APK** to download the `FixButton-apk` artifact.

## Set up on your phone

1. Install the APK.
2. Open Fix Button and paste your Gemini API key.
3. Choose **Normal**, **Rewrite**, or **Flirty**.
4. Optionally add names or preferred spellings.
5. Tap **Save settings**.
6. Tap **Enable Fix Button** and enable the accessibility service.
7. Open WhatsApp, Instagram, or another app, tap a text field and open the keyboard. The floating button should appear while the keyboard is visible.

If Android shows **Restricted setting**, open phone Settings > Apps > Fix Button > menu > Allow restricted settings, then enable the accessibility service.

## Hinglish example

Input:

```
ya ap chela jao 7 bjh jye ga mera ko log rha hai
```

Expected correction:

```
Yaar, aap chale jao. 7 baj jayenge, mujhe late ho raha hai.
```

The exact wording can vary by context and selected mode.

## Privacy

- Text is sent to Google Gemini only after you tap the floating button.
- Password fields are excluded.
- The Gemini API key is stored in the app's local SharedPreferences on your device.
- Do not use the app on OTPs, banking details, passwords, or other sensitive text.
- Accessibility access is required so the app can identify the focused input field and replace its text.
