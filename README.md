# Fix Button

An Android keyboard with an AI correction toolbar for English, Roman Hindi (Hinglish), and mixed Hindi-English.

## Use in Instagram, Snapchat, WhatsApp and other apps

1. Open Fix Button and save your Gemini API key.
2. Tap **Enable Fix Button keyboard** and enable it in Android's keyboard settings.
3. Tap **Switch to Fix Button keyboard** and select it.
4. Open an app and tap a text field.
5. Type normally, then tap **Fix** in the toolbar above the keys.
6. Choose Normal, Rewrite, or Flirty from the mode selector.

Fix Button is a keyboard (IME), not an Accessibility service. It does not need Accessibility permission or an overlay permission. You can switch back to Gboard at any time through the keyboard picker.

## Modes

- **Normal:** Correct spelling, grammar, punctuation and Roman-Hindi phonetic typos while preserving the original meaning and tone.
- **Rewrite:** Make the text more natural and fluent without changing its meaning.
- **Flirty:** Make suitable personal chats more playful and subtly flirty without inventing extra context.

## Privacy and secure fields

- The keyboard reads the current field's text only after you tap **Fix**.
- It sends that text to Google Gemini to generate the correction.
- Fix is disabled for password and numeric-password fields.
- The app does not declare or register an Accessibility service.
- The Gemini API key is stored locally in app preferences.
- Do not use the feature on OTPs, banking details, passwords, or other sensitive content.

Android displays a system warning when enabling third-party keyboards because an input method can process text entered into fields. Enable only keyboards you trust.

## Build

Open the project in Android Studio and build the debug APK, or download the `FixButton-apk` artifact from GitHub Actions.
