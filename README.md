# Fix Button

Fix Button is an AI writing companion for **Gboard**. Keep your existing keyboard and use Gemini to correct English, Roman Hindi (Hinglish), and mixed Hindi-English messages.

## Features

- **Normal:** Fix spelling, grammar, punctuation, and phonetic Hinglish while preserving the original meaning and tone.
- **Rewrite:** Make a message sound more natural and fluent without changing its meaning.
- **Flirty:** Make suitable personal chats more playful and subtly flirty without inventing extra context.
- **Floating shortcut:** An optional small, translucent, draggable ✦ bubble that opens Fix Button from other apps.
- **Text-selection action:** An optional Android **Fix Button** action in apps that support `ACTION_PROCESS_TEXT`.

## Quick start

1. Install and open Fix Button.
2. Add your Google Gemini API key and model in Settings, then save.
3. Keep **Gboard** selected as your default keyboard.
4. Copy a message from Instagram, Snapchat, WhatsApp, or another app.
5. Open Fix Button and tap **Paste from clipboard**. You can also type or edit text directly.
6. Choose **Normal**, **Rewrite**, or **Flirty**, then tap **Fix my text**.
7. Tap **Copy result** or **Share**, then return to the original app.

## Enable the floating Fix Button

1. Open Fix Button and tap **Enable floating Fix Button**.
2. Android opens the special app permission screen. Allow **Display over other apps**.
3. Return to Fix Button and tap **Enable floating Fix Button** again.
4. A small, translucent, circular ✦ bubble appears above other apps. Drag it wherever it is convenient.
5. Copy the text you want to correct, then tap the bubble. Fix Button opens and imports the copied text when Android makes it available.
6. Correct the text, copy the result, and paste it back into the original app.

To hide the bubble, tap **Turn off floating Fix Button** inside the app or use **Turn off** in its ongoing notification.

### Important: what the floating button does (and does not do)

The floating bubble is a **shortcut to the Fix Button app**. It does not inspect another app's screen, read its text fields, or automatically replace text in Instagram, Snapchat, or other apps. Copy the message first, then use Fix Button and paste the corrected result back.

Android may show an ongoing notification while the floating shortcut is enabled. This is expected because Android requires a foreground service for this persistent floating control.

## Text-selection action

On apps that support Android's `ACTION_PROCESS_TEXT`, select text and choose **Fix Button** from the text-selection menu. Availability depends on the app and screen. If Fix Button does not appear in the selection menu, use the copy-and-paste workflow.

## Permissions and privacy

- **Display over other apps:** Used only to show the optional floating shortcut.
- **Foreground service:** Keeps the user-enabled floating shortcut available and displays its ongoing notification.
- **Internet:** Sends a correction request to Google Gemini when you explicitly tap **Fix my text** or invoke the text-selection action.
- **No Accessibility service.**
- **No custom keyboard / input method service.** Gboard remains your keyboard.
- The floating bubble does not monitor other apps or capture their screens.
- Your Gemini API key is stored locally in the app's preferences.
- Avoid sending passwords, OTPs, banking details, or other sensitive information.

## Build

Open the project in Android Studio and build the debug APK:

```bash
./gradlew assembleDebug
```

The APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

You can also download the **FixButton-apk** artifact from the repository's GitHub Actions workflow.
