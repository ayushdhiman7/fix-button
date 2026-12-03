package com.ayush.fixbutton;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String[] MODE_VALUES = {
            Gemini.MODE_NORMAL, Gemini.MODE_REWRITE, Gemini.MODE_FLIRTY
    };
    private static final String[] MODE_LABELS = { "Normal", "Rewrite", "Flirty" };

    private final Button[] modeButtons = new Button[MODE_VALUES.length];
    private int selectedMode;

    private EditText input;
    private EditText key;
    private EditText model;
    private EditText words;
    private Button fixButton;
    private LinearLayout resultCard;
    private EditText result;
    private View homeScreen;
    private View settingsScreen;
    private boolean showingSettings;
    private Button floatingToggleButton;
    private boolean pasteWhenFocused;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("fix", MODE_PRIVATE);
        selectedMode = indexForMode(prefs.getString("mode", Gemini.MODE_NORMAL));
        homeScreen = buildHome();
        settingsScreen = buildSettings(prefs);
        showHome();
        updateFloatingButtonLabel();
        handleFloatingOpen(getIntent());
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
        handleFloatingOpen(intent);
        if (pasteWhenFocused && hasWindowFocus()) pasteFromFloating();
    }

    // Android only lets an app read the clipboard once its window has focus.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && pasteWhenFocused) pasteFromFloating();
    }

    private void handleFloatingOpen(Intent intent) {
        if (!intent.getBooleanExtra("open_from_floating", false)) return;
        intent.removeExtra("open_from_floating");
        pasteWhenFocused = true;
        showHome();
    }

    private void pasteFromFloating() {
        pasteWhenFocused = false;
        resultCard.setVisibility(View.GONE);
        pasteClipboard();
    }

    private void toggleFloatingButton() {
        if (FloatingBubbleService.isRunning()) {
            stopService(new Intent(this, FloatingBubbleService.class));
            setFloatingLabel(false);
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            Toast.makeText(this, "Allow \u201cDisplay over other apps\u201d, then return and tap Enable.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        Intent service = new Intent(this, FloatingBubbleService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service);
        else startService(service);
        Toast.makeText(this, "Floating Fix Button enabled", Toast.LENGTH_SHORT).show();
        // The service starts a moment later, so set the label directly
        setFloatingLabel(true);
    }

    private void updateFloatingButtonLabel() {
        setFloatingLabel(FloatingBubbleService.isRunning());
    }

    private void setFloatingLabel(boolean on) {
        if (floatingToggleButton == null) return;
        floatingToggleButton.setText(on
                ? "Turn off floating button" : "Enable floating button");
    }

    private View buildHome() {
        LinearLayout box = page();

        LinearLayout header = row();
        TextView heading = Ui.text(this, "Fix Button", 28, Ui.INK, true);
        header.addView(heading, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        ImageButton settings = iconButton(R.drawable.ic_settings, "Settings");
        settings.setOnClickListener(v -> showSettings());
        header.addView(settings, new LinearLayout.LayoutParams(dp(48), dp(48)));
        box.addView(header);

        LinearLayout modes = row();
        modes.setBackground(Ui.shape(this, Ui.TRACK, 14));
        modes.setPadding(dp(4), dp(4), dp(4), dp(4));
        for (int i = 0; i < MODE_LABELS.length; i++) {
            final int index = i;
            Button mode = Ui.button(this, MODE_LABELS[i], Ui.TRACK, Ui.INK, 0);
            mode.setTextSize(14);
            mode.setOnClickListener(v -> selectMode(index));
            modeButtons[i] = mode;
            modes.addView(mode, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        box.addView(modes, Ui.below(this, 16));
        styleModes();

        LinearLayout messageCard = Ui.column(this, Ui.CARD, 18, 16);
        messageCard.addView(Ui.text(this, "Your message", 13, Ui.MUTED, true));
        input = area("Type or paste your message", 4);
        input.setBackground(null);
        input.setPadding(0, dp(8), 0, dp(8));
        messageCard.addView(input, Ui.below(this, 0));
        Button paste = Ui.button(this, "Paste", Ui.CARD, Ui.INK, Ui.LINE);
        paste.setTextSize(14);
        paste.setOnClickListener(v -> pasteClipboard());
        LinearLayout.LayoutParams end = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        end.gravity = Gravity.END;
        messageCard.addView(paste, end);
        box.addView(messageCard, Ui.below(this, 16));

        fixButton = Ui.button(this, "Fix my text", Ui.ACCENT, Ui.CARD, 0);
        fixButton.setOnClickListener(v -> fixText());
        box.addView(fixButton, Ui.below(this, 16));

        resultCard = Ui.column(this, Ui.TINT, 18, 16);
        resultCard.addView(Ui.text(this, "Corrected", 13, Ui.ACCENT, true));
        result = area("Your corrected message", 2);
        result.setBackground(null);
        result.setPadding(0, dp(8), 0, dp(12));
        resultCard.addView(result, Ui.below(this, 0));
        LinearLayout actions = row();
        Button copy = Ui.button(this, "Copy", Ui.INK, Ui.CARD, 0);
        copy.setOnClickListener(v -> copyResult());
        actions.addView(copy, new LinearLayout.LayoutParams(0, dp(48), 1));
        Button share = Ui.button(this, "Share", Ui.TINT, Ui.INK, Ui.INK);
        share.setOnClickListener(v -> shareResult());
        LinearLayout.LayoutParams shareParams = new LinearLayout.LayoutParams(0, dp(48), 1);
        shareParams.leftMargin = dp(10);
        actions.addView(share, shareParams);
        resultCard.addView(actions);
        resultCard.setVisibility(View.GONE);
        box.addView(resultCard, Ui.below(this, 16));

        return scroll(box);
    }

    private View buildSettings(SharedPreferences prefs) {
        LinearLayout box = page();

        LinearLayout header = row();
        ImageButton back = iconButton(R.drawable.ic_back, "Back");
        back.setOnClickListener(v -> closeSettings());
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView heading = Ui.text(this, "Settings", 24, Ui.INK, true);
        heading.setPadding(dp(12), 0, 0, 0);
        header.addView(heading);
        box.addView(header);

        LinearLayout card = Ui.column(this, Ui.CARD, 18, 16);
        key = field(card, "Gemini API key", "Paste your key", prefs.getString("key", ""));
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        model = field(card, "Model", Gemini.DEFAULT_MODEL,
                prefs.getString("model", Gemini.DEFAULT_MODEL));
        words = field(card, "My words and names", "Names and preferred spellings",
                prefs.getString("words", ""));
        words.setSingleLine(false);
        words.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        words.setMinLines(3);
        words.setGravity(Gravity.TOP | Gravity.START);
        box.addView(card, Ui.below(this, 16));

        Button save = Ui.button(this, "Save", Ui.ACCENT, Ui.CARD, 0);
        save.setOnClickListener(v -> {
            saveSettings();
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            showHome();
        });
        box.addView(save, Ui.below(this, 16));

        LinearLayout floating = Ui.column(this, Ui.CARD, 18, 16);
        floating.addView(Ui.text(this, "Floating shortcut", 18, Ui.INK, true));
        floating.addView(Ui.text(this, "A small round button stays above other apps. Copy your "
                + "message, then tap it to open Fix Button with the text pasted.",
                15, Ui.MUTED, false), Ui.below(this, 8));
        floatingToggleButton = Ui.button(this, "Enable floating button",
                Ui.CARD, Ui.INK, Ui.LINE);
        floatingToggleButton.setOnClickListener(v -> toggleFloatingButton());
        floating.addView(floatingToggleButton, Ui.below(this, 12));
        box.addView(floating, Ui.below(this, 16));

        LinearLayout help = Ui.column(this, Ui.CARD, 18, 16);
        help.addView(Ui.text(this, "How to use", 18, Ui.INK, true));
        help.addView(Ui.text(this, "1. Copy your message in any app.\n"
                + "2. Open Fix Button and tap Paste.\n"
                + "3. Tap Fix my text, then Copy.", 15, Ui.INK, false), Ui.below(this, 8));
        help.addView(Ui.text(this, "Or select text and choose Fix Button, where the app "
                + "allows it.", 15, Ui.MUTED, false), Ui.below(this, 8));
        box.addView(help, Ui.below(this, 16));

        box.addView(Ui.text(this, "Text is sent to Google Gemini only when you ask for a fix. "
                + "Do not send passwords, OTPs or bank details.", 13, Ui.MUTED, false),
                Ui.below(this, 16));

        return scroll(box);
    }

    private void showHome() {
        showingSettings = false;
        setContentView(homeScreen);
    }

    private void showSettings() {
        showingSettings = true;
        setContentView(settingsScreen);
    }

    private void closeSettings() {
        saveSettings();
        showHome();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (showingSettings) closeSettings();
        else super.onBackPressed();
    }

    private void selectMode(int index) {
        selectedMode = index;
        styleModes();
        saveSettings();
    }

    private void styleModes() {
        for (int i = 0; i < modeButtons.length; i++) {
            boolean on = i == selectedMode;
            modeButtons[i].setBackground(Ui.shape(this, on ? Ui.CARD : Ui.TRACK, 10));
            modeButtons[i].setSelected(on);
        }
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
            showSettings();
            key.setError("Add your Gemini API key first");
            key.requestFocus();
            return;
        }

        String selectedModel = model.getText().toString().trim();
        String personalWords = words.getText().toString().trim();
        String mode = MODE_VALUES[selectedMode];

        fixButton.setEnabled(false);
        fixButton.setText("Fixing…");
        resultCard.setVisibility(View.GONE);

        Thread worker = new Thread(() -> {
            try {
                String fixed = Gemini.fix(apiKey, selectedModel, personalWords,
                        mode, original);
                runOnUiThread(() -> {
                    result.setText(fixed);
                    resultCard.setVisibility(View.VISIBLE);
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
                .putString("mode", MODE_VALUES[selectedMode])
                .apply();
    }

    private int indexForMode(String mode) {
        for (int i = 0; i < MODE_VALUES.length; i++) {
            if (MODE_VALUES[i].equalsIgnoreCase(mode)) return i;
        }
        return 0;
    }

    private ImageButton iconButton(int icon, String label) {
        ImageButton button = new ImageButton(this);
        button.setImageResource(icon);
        button.setContentDescription(label);
        button.setBackground(Ui.shape(this, Ui.CARD, 24));
        return button;
    }

    private LinearLayout page() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(24), dp(20), dp(24));
        return box;
    }

    private LinearLayout row() {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        return line;
    }

    private ScrollView scroll(View content) {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.GROUND);
        scroll.setFitsSystemWindows(true);
        scroll.setFillViewport(true);
        scroll.addView(content);
        return scroll;
    }

    private EditText area(String hint, int minLines) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setTextSize(17);
        edit.setTextColor(Ui.INK);
        edit.setHintTextColor(Ui.MUTED);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        edit.setMinLines(minLines);
        edit.setMaxLines(8);
        edit.setGravity(Gravity.TOP | Gravity.START);
        return edit;
    }

    private EditText field(LinearLayout card, String label, String hint, String value) {
        card.addView(Ui.text(this, label, 13, Ui.MUTED, true),
                Ui.below(this, card.getChildCount() == 0 ? 0 : 16));
        EditText edit = new EditText(this);
        edit.setSingleLine(true);
        edit.setHint(hint);
        edit.setText(value);
        edit.setTextSize(16);
        edit.setTextColor(Ui.INK);
        edit.setHintTextColor(Ui.MUTED);
        android.graphics.drawable.GradientDrawable border = Ui.shape(this, Ui.CARD, 12);
        border.setStroke(dp(1), Ui.LINE);
        edit.setBackground(border);
        edit.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.addView(edit, Ui.below(this, 6));
        return edit;
    }

    private int dp(int value) {
        return Ui.dp(this, value);
    }
}
