# Fix Button

An Android text-correction app for English, Roman Hindi (Hinglish), and mixed Hindi-English.

## How to use — no Accessibility permission

1. Install Fix Button and save your Gemini API key and preferred mode.
2. In WhatsApp, Instagram, Messages, or another app, select the text you want to correct.
3. Open the text-selection menu's **More** option.
4. Choose **Fix Button**.
5. Fix Button sends the selected text to Gemini and returns the corrected text to replace the selection.

This uses Android's `ACTION_PROCESS_TEXT` intent. It does not require an Accessibility service, floating overlay permission, or replacing your current keyboard.

Some apps do not expose Android text-selection actions. In those apps, this integration may not appear.

## Modes

- **Normal:** Correct spelling, grammar, punctuation and Roman-Hindi phonetic typos while preserving the original meaning and tone.
- **Rewrite:** Make the text more natural and fluent without changing its meaning.
- **Flirty:** Make suitable personal chats more playful and subtly flirty without inventing extra context.

## Hinglish support

The correction prompt understands Roman Hindi/Hinglish, mixed Hindi-English, and common phonetic typing patterns such as `ap`, `rha`, `bhr`, `bjh`, and context-dependent mistakes across whole phrases.

Example:

Input:
```
ya ap chela jao 7 bjh jye ga mera ko log rha hai
```

Expected Normal correction:
```
Yaar, aap chale jao. 7 baj jayenge, mujhe late ho raha hai.
```

## Build

- Open this folder in Android Studio and use **Build > Build APK**.
- Or push to GitHub and run **Actions > Build APK** to download the `FixButton-apk` artifact.

## Privacy

- Text is sent to Google Gemini only after you select text and choose Fix Button.
- The app does not use Accessibility access to inspect other apps.
- The Gemini API key is stored in the app's local SharedPreferences.
- Do not use it to process passwords, OTPs, banking details, or other sensitive text.
