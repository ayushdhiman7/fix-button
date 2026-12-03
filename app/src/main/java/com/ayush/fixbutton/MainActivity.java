package com.ayush.fixbutton;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Build;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String[] MODE_VALUES = {
            Gemini.MODE_NORMAL, Gemini.MODE_REWRITE, Gemini.MODE_FLIRTY
    };
    private static final String[] MODE_LABELS = {
            "Normal — Fix spelling and grammar",
            "Rewrite — Make it sound natural",
            "Flirty — Playful and subtly flirty"
    };

    private EditText input;
    private EditText key;
    private EditText model;
    private EditText words;
    private Spinner modeSpinner;
    private Button fixButton;
    private TextView resultTitle;
    private EditText result;
    private Button copyButton;
    private Button shareButton;
    private Button floatingToggleButton;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("fix", MODE_PRIVATE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        box.setPadding(padding, padding, padding, padding);

        TextView heading = new TextView(this);
        heading.setText("Fix Button");
        heading.setTextSize(28);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        box.addView(heading);

        TextView intro = new TextView(this);
        intro.setText("Your AI writing companion for Gboard. Keep using Gboard exactly as you do now — no keyboard switching and no Accessibility permission.");
        intro.setTextSize(14);
        intro.setPadding(0, dp(6), 0, dp(18));
        box.addView(intro);

        floatingToggleButton = new Button(this);
        floatingToggleButton.setText("Enable floating Fix Button");
        floatingToggleButton.setOnClickListener(v -> toggleFloatingButton());
        box.addView(floatingToggleButton);

        TextView floatingHelp = new TextView(this);
        floatingHelp.setText("A small, translucent ✦ icon can stay above other apps. Drag it anywhere and tap it to open Fix Button with your copied text. This needs the Android “Display over other apps” permission — not Accessibility.");
        floatingHelp.setTextSize(12);
        floatingHelp.setPadding(0, dp(2), 0, dp(10));
        box.addView(floatingHelp);

        TextView inputTitle = sectionTitle("Your message");
        box.addView(inputTitle);

        input = new EditText(this);
        input.setHint("Paste or type your English / Hinglish message here…");
        input.setMinLines(4);
        input.setMaxLines(8);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        box.addView(input);

        Button paste = new Button(this);
        paste.setText("Paste from clipboard");
        paste.setOnClickListener(v -> pasteClipboard());
        box.addView(paste);

        box.addView(sectionTitle("Correction mode"));
        modeSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, MODE_LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modeSpinner.setAdapter(adapter);
        modeSpinner.setSelection(indexForMode(prefs.getString("mode", Gemini.MODE_NORMAL)));
        box.addView(modeSpinner);

        TextView modeHelp = new TextView(this);
        modeHelp.setText("Normal keeps your wording. Rewrite improves flow. Flirty makes suitable personal chats more playful.");
        modeHelp.setTextSize(12);
        modeHelp.setPadding(0, dp(4), 0, dp(8));
        box.addView(modeHelp);

        fixButton = new Button(this);
        fixButton.setText("Fix my text");
        fixButton.setOnClickListener(v -> fixText());
        box.addView(fixButton);

        resultTitle = sectionTitle("Corrected message");
        resultTitle.setVisibility(TextView.GONE);
        box.addView(resultTitle);

        result = new EditText(this);
        result.setHint("Your corrected message will appear here.");
        result.setMinLines(3);
        result.setMaxLines(8);
        result.setGravity(Gravity.TOP | Gravity.START);
        result.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        result.setVisibility(EditText.GONE);
        box.addView(result);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        copyButton = new Button(this);
        copyButton.setText("Copy result");
        copyButton.setOnClickListener(v -> copyResult());
        copyButton.setVisibility(Button.GONE);
        actions.addView(copyButton, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        shareButton = new Button(this);
        shareButton.setText("Share");
        shareButton.setOnClickListener(v -> shareResult());
        shareButton.setVisibility(Button.GONE);
        actions.addView(shareButton, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        box.addView(actions);

        TextView setupTitle = sectionTitle("Settings");
        setupTitle.setPadding(0, dp(20), 0, 0);
        box.addView(setupTitle);

        key = field(box, "Gemini API key", prefs.getString("key", ""));
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        model = field(box, "Gemini model", prefs.getString("model", Gemini.DEFAULT_MODEL));
        model.setSingleLine(true);

        words = field(box, "Personal words and names (optional)",
                prefs.getString("words", ""));
        words.setHint("Example: names and preferred spellings");
        words.setMinLines(2);
        words.setGravity(Gravity.TOP | Gravity.START);

        Button save = new Button(this);
        save.setText("Save settings");
        save.setOnClickListener(v -> saveSettings());
        box.addView(save);

        TextView usage = new TextView(this);
        usage.setText("How to use with Gboard\n"
                + "1. Type a message in any app using Gboard.\n"
                + "2. Select and copy the message.\n"
                + "3. Open Fix Button and tap Paste from clipboard.\n"
                + "4. Choose a mode and tap Fix my text.\n"
                + "5. Tap Copy result, return to your app, and paste.\n\n"
                + "Tip: In apps that support Android text actions, select text and look for Fix Button in the selection menu. It can correct the selected text without leaving the app. Instagram and Snapchat may not show this action.\n\n"
                + "Your text is sent to Google Gemini only when you tap Fix. The app does not read what you type in other apps.");
        usage.setTextSize(13);
        usage.setPadding(0, dp(16), 0, dp(8));
        box.addView(usage);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(box);
        setContentView(scroll);
        updateFloatingButtonLabel();
        if (getIntent().getBooleanExtra("open_from_floating", false)) {
            pasteClipboard();
            getIntent().removeExtra("open_from_floating");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateFloatingButtonLabel();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra("open_from_floating", false)) {
            pasteClipboard();
            intent.removeExtra("open_from_floating");
        }
        updateFloatingButtonLabel();
    }

    private void toggleFloatingButton() {
        if (FloatingBubbleService.isRunning()) {
            stopService(new Intent(this, FloatingBubbleService.class));
            updateFloatingButtonLabel();
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(permission);
            Toast.makeText(this, "Allow “Display over other apps”, then return and tap Enable.", Toast.LENGTH_LONG).show();
            return;
        }
        Intent service = new Intent(this, FloatingBubbleService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service);
        else startService(service);
        Toast.makeText(this, "Floating Fix Button enabled", Toast.LENGTH_SHORT).show();
        updateFloatingButtonLabel();
    }

    private void updateFloatingButtonLabel() {
        if (floatingToggleButton == null) return;
        floatingToggleButton.setText(FloatingBubbleService.isRunning()
                ? "Turn off floating Fix Button"
                : "Enable floating Fix Button");
    }

    private void fixText() {
        String original = input.getText().toString();
        if (original.trim().isEmpty()) {
            input.setError("Paste or type a message first");
            return;
        }
        saveSettings();
        String apiKey = key.getText().toString().trim();
        if (apiKey.isEmpty()) {
            key.setError("Add your Gemini API key first");
            key.requestFocus();
            return;
        }

        String selectedModel = model.getText().toString().trim();
        String personalWords = words.getText().toString().trim();
        String selectedMode = MODE_VALUES[modeSpinner.getSelectedItemPosition()];

        fixButton.setEnabled(false);
        fixButton.setText("Fixing…");
        resultTitle.setVisibility(TextView.GONE);
        result.setVisibility(EditText.GONE);
        copyButton.setVisibility(Button.GONE);
        shareButton.setVisibility(Button.GONE);

        Thread worker = new Thread(() -> {
            try {
                String fixed = Gemini.fix(apiKey, selectedModel, personalWords,
                        selectedMode, original);
                runOnUiThread(() -> {
                    result.setText(fixed);
                    resultTitle.setVisibility(TextView.VISIBLE);
                    result.setVisibility(EditText.VISIBLE);
                    copyButton.setVisibility(Button.VISIBLE);
                    shareButton.setVisibility(Button.VISIBLE);
                    fixButton.setEnabled(true);
                    fixButton.setText("Fix my text");
                });
            } catch (Exception error) {
                String message = error.getMessage() == null
                        ? "Could not fix the text. Your original message is unchanged."
                        : error.getMessage();
                runOnUiThread(() -> {
                    fixButton.setEnabled(true);
                    fixButton.setText("Fix my text");
                    new android.app.AlertDialog.Builder(this)
                            .setTitle("Could not fix text")
                            .setMessage(message)
                            .setPositiveButton("OK", null)
                            .show();
                });
            }
        }, "fix-button-companion");
        worker.start();
    }

    private void pasteClipboard() {
        ClipboardManager clipboard = (ClipboardManager)
                getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null || !clipboard.hasPrimaryClip()) {
            Toast.makeText(this, "Clipboard is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipData clip = clipboard.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) {
            Toast.makeText(this, "Clipboard is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence copied = clip.getItemAt(0).coerceToText(this);
        if (copied == null || copied.toString().trim().isEmpty()) {
            Toast.makeText(this, "No text found in clipboard", Toast.LENGTH_SHORT).show();
            return;
        }
        input.setText(copied);
        input.setSelection(input.length());
        Toast.makeText(this, "Text pasted", Toast.LENGTH_SHORT).show();
    }

    private void copyResult() {
        String text = result.getText().toString();
        if (text.trim().isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager)
                getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Fixed message", text));
            Toast.makeText(this, "Corrected message copied", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        String text = result.getText().toString();
        if (text.trim().isEmpty()) return;
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(share, "Share corrected message"));
    }

    private void saveSettings() {
        getSharedPreferences("fix", MODE_PRIVATE).edit()
                .putString("key", key.getText().toString().trim())
                .putString("model", model.getText().toString().trim())
                .putString("words", words.getText().toString().trim())
                .putString("mode", MODE_VALUES[modeSpinner.getSelectedItemPosition()])
                .apply();
    }

    private int indexForMode(String mode) {
        for (int i = 0; i < MODE_VALUES.length; i++) {
            if (MODE_VALUES[i].equalsIgnoreCase(mode)) return i;
        }
        return 0;
    }

    private TextView sectionTitle(String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(16);
        title.setPadding(0, dp(12), 0, dp(4));
        return title;
    }

    private EditText field(LinearLayout box, String label, String value) {
        box.addView(sectionTitle(label));
        EditText edit = new EditText(this);
        edit.setText(value);
        box.addView(edit);
        return edit;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
