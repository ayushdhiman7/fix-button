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

## Floating Fix Button

1. Open Fix Button and tap **Enable floating Fix Button**.
2. Allow Android's **Display over other apps** permission.
3. Return to Fix Button and enable it. A small translucent round bubble appears above other apps.
4. Drag the bubble to a convenient edge. Tap it to open Fix Button; copied text is pasted into the correction field automatically when available.
5. Turn it off from the same button inside Fix Button or from its notification.

The bubble is a shortcut only. It does not read the text field in another app or automatically replace text. Copy the message first, tap the bubble, correct it, then paste the result back. Gboard remains your keyboard.

## Permissions and privacy

- Uses Android's **Display over other apps** permission only for the floating shortcut. No Accessibility service.
- No custom keyboard / input method service. Gboard remains your active keyboard.
- The floating icon does not monitor other apps or capture their screen contents.
- Text is sent to Google Gemini only when you tap **Fix my text** or invoke Fix Button from the text-selection action.
- The Gemini API key is stored locally in app preferences.
- Avoid sending passwords, OTPs, banking details, or other sensitive information.

## Build

Open the project in Android Studio and build the debug APK, or download the `FixButton-apk` artifact from GitHub Actions.
