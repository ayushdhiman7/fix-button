# Fix Button

An AI writing companion for Gboard. Keep using your preferred keyboard while Fix Button corrects English, Roman Hindi (Hinglish), and mixed Hindi-English messages.

## Use with Gboard

1. Keep Gboard selected as your phone's keyboard. Fix Button does not ask you to switch keyboards.
2. Type a message in Instagram, Snapchat, WhatsApp, or another app.
3. Select and copy the message.
4. Open Fix Button and tap **Paste from clipboard**.
5. Choose **Normal**, **Rewrite**, or **Flirty**, then tap **Fix my text**.
6. Tap **Copy result**, return to the original app, and paste the corrected message.

You can also type or edit the message directly inside Fix Button. The app includes a Share action for the corrected result.

### Quick text-selection action

On Android apps that support `ACTION_PROCESS_TEXT`, select text and choose **Fix Button** from the text-selection menu. Android returns the corrected text to the selected field. Some apps, including certain versions or screens in Instagram and Snapchat, may not expose this action; use copy/paste in those apps.

## Modes

- **Normal:** Correct spelling, grammar, punctuation, and Roman-Hindi phonetic typos while preserving the original meaning and tone.
- **Rewrite:** Make the text more natural and fluent without changing its meaning.
- **Flirty:** Make suitable personal chats more playful and subtly flirty without inventing extra context.

## Floating button

1. Open Fix Button > Settings, save your Gemini key, then tap **Open Accessibility settings**.
2. Turn on **Fix Button**. If Android shows **Restricted setting**, allow restricted settings from the app's info page first.
3. Type in any app and tap the round button to correct the text in the same box.

The button shows only while a text box is focused and the keyboard is open. Some apps may not allow replacing text. Play Protect may block a direct install; install from a computer with `adb install`.

## Permissions and privacy

- Uses an Accessibility service for the floating button. No overlay permission.
- No custom keyboard / input method service. Gboard remains your active keyboard.
- The service reads the focused text only when you tap the button, never from password fields.
- Text is sent to Google Gemini only when you tap **Fix my text**, tap the floating button, or invoke Fix Button from the text-selection action.
- The Gemini API key is stored locally in app preferences.
- Avoid sending passwords, OTPs, banking details, or other sensitive information.

## Build

Open the project in Android Studio and build the debug APK, or download the `FixButton-apk` artifact from GitHub Actions.
