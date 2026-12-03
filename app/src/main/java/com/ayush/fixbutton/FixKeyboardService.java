package com.ayush.fixbutton;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

public class FixKeyboardService extends InputMethodService {
    private static final int BLUE = Color.rgb(37, 99, 235);
    private static final int KEYBOARD_BG = Color.rgb(235, 239, 245);
    private static final int KEY_BG = Color.WHITE;
    private static final int SPECIAL_BG = Color.rgb(211, 220, 232);

    private final Handler main = new Handler(Looper.getMainLooper());
    private LinearLayout keyboardRoot;
    private TextView modeView;
    private Button fixButton;
    private boolean shifted;
    private boolean symbols;

    @Override
    public View onCreateInputView() {
        return buildKeyboard();
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        shifted = true;
        if (keyboardRoot != null) {
            updateModeLabel();
            updateFixAvailability(info);
            rebuildKeys();
        }
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    private View buildKeyboard() {
        keyboardRoot = new LinearLayout(this);
        keyboardRoot.setOrientation(LinearLayout.VERTICAL);
        keyboardRoot.setBackgroundColor(KEYBOARD_BG);
        keyboardRoot.setPadding(dp(4), dp(5), dp(4), dp(7));

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(4), 0, dp(4), dp(5));

        TextView brand = new TextView(this);
        brand.setText("Fix");
        brand.setTextColor(Color.rgb(24, 39, 75));
        brand.setTextSize(17);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brand.setGravity(Gravity.CENTER);
        toolbar.addView(brand, new LinearLayout.LayoutParams(dp(43), dp(42)));

        modeView = new TextView(this);
        modeView.setTextSize(12);
        modeView.setTypeface(Typeface.DEFAULT_BOLD);
        modeView.setTextColor(Color.rgb(35, 48, 70));
        modeView.setGravity(Gravity.CENTER);
        modeView.setPadding(dp(11), 0, dp(11), 0);
        modeView.setBackground(pill(SPECIAL_BG, dp(18)));
        modeView.setOnClickListener(this::showModeMenu);
        LinearLayout.LayoutParams modeParams =
                new LinearLayout.LayoutParams(0, dp(38), 1f);
        modeParams.setMargins(dp(4), 0, dp(8), 0);
        toolbar.addView(modeView, modeParams);

        fixButton = new Button(this);
        fixButton.setText("Fix  ✨");
        fixButton.setTextAllCaps(false);
        fixButton.setTextSize(14);
        fixButton.setTypeface(Typeface.DEFAULT_BOLD);
        fixButton.setTextColor(Color.WHITE);
        fixButton.setPadding(dp(12), 0, dp(12), 0);
        fixButton.setBackground(pill(BLUE, dp(18)));
        fixButton.setOnClickListener(v -> fixCurrentText());
        toolbar.addView(fixButton, new LinearLayout.LayoutParams(dp(94), dp(40)));

        keyboardRoot.addView(toolbar);
        rebuildKeys();
        return keyboardRoot;
    }

    private void rebuildKeys() {
        if (keyboardRoot == null) return;
        while (keyboardRoot.getChildCount() > 1) {
            keyboardRoot.removeViewAt(1);
        }

        if (symbols) {
            addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"});
            addRow(new String[]{"@","#","$","%","&","-","+","(",")","/"});
            addRow(new String[]{"=\\<", "*", "\"", "'", ":", ";", "!", "?", "⌫"},
                    new float[]{1.15f,1f,1f,1f,1f,1f,1f,1f,1.3f});
        } else {
            addRow(new String[]{"q","w","e","r","t","y","u","i","o","p"});
            addRow(new String[]{"a","s","d","f","g","h","j","k","l"});
            addRow(new String[]{"⇧","z","x","c","v","b","n","m","⌫"},
                    new float[]{1.35f,1f,1f,1f,1f,1f,1f,1f,1.35f});
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER);
        bottom.addView(keyView(symbols ? "ABC" : "?123", "MODE"),
                keyParams(1.45f));
        bottom.addView(keyView(",", "CHAR"), keyParams(0.85f));
        bottom.addView(keyView("English", "LANG"), keyParams(1.0f));
        bottom.addView(keyView("space", "SPACE"), keyParams(4.2f));
        bottom.addView(keyView(".", "CHAR"), keyParams(0.85f));
        bottom.addView(keyView("↵", "ENTER"), keyParams(1.25f));
        keyboardRoot.addView(bottom);
    }

    private void addRow(String[] labels) {
        float[] weights = new float[labels.length];
        for (int i = 0; i < weights.length; i++) weights[i] = 1f;
        addRow(labels, weights);
    }

    private void addRow(String[] labels, float[] weights) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        for (int i = 0; i < labels.length; i++) {
            String label = labels[i];
            String action = "KEY";
            if ("⇧".equals(label)) action = "SHIFT";
            else if ("⌫".equals(label)) action = "BACK";
            row.addView(keyView(label, action), keyParams(weights[i]));
        }
        keyboardRoot.addView(row);
    }

    private LinearLayout.LayoutParams keyParams(float weight) {
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(43), weight);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        return params;
    }

    private View keyView(String label, String action) {
        TextView key = new TextView(this);
        key.setText(label);
        key.setTextSize("SPACE".equals(action) ? 12 : 17);
        key.setTextColor(Color.rgb(31, 41, 55));
        key.setGravity(Gravity.CENTER);
        key.setSingleLine(true);
        key.setBackground(pill(
                ("KEY".equals(action) || "CHAR".equals(action) || "SPACE".equals(action))
                        ? KEY_BG : SPECIAL_BG, dp(7)));
        key.setOnClickListener(v -> handleKey(label, action));
        return key;
    }

    private void handleKey(String label, String action) {
        if ("MODE".equals(action)) {
            symbols = !symbols;
            rebuildKeys();
            return;
        }
        if ("SHIFT".equals(action)) {
            shifted = !shifted;
            rebuildKeys();
            return;
        }
        if ("BACK".equals(action)) {
            InputConnection connection = getCurrentInputConnection();
            if (connection == null) return;
            CharSequence selected = connection.getSelectedText(0);
            if (selected != null && selected.length() > 0) {
                connection.commitText("", 1);
            } else {
                connection.deleteSurroundingText(1, 0);
            }
            return;
        }
        if ("SPACE".equals(action)) {
            commit(" ");
            return;
        }
        if ("ENTER".equals(action)) {
            handleEnter();
            return;
        }
        if ("LANG".equals(action)) {
            InputMethodManager manager =
                    (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (manager != null) manager.showInputMethodPicker();
            return;
        }

        String value = label;
        if ("KEY".equals(action) && shifted) {
            value = label.toUpperCase();
        }
        commit(value);
        if ("KEY".equals(action) && shifted) {
            shifted = false;
            rebuildKeys();
        }
    }

    private void commit(String value) {
        InputConnection connection = getCurrentInputConnection();
        if (connection != null) connection.commitText(value, 1);
    }

    private void handleEnter() {
        EditorInfo info = getCurrentInputEditorInfo();
        InputConnection connection = getCurrentInputConnection();
        if (connection == null) return;

        if (info != null) {
            int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
            if (action == EditorInfo.IME_ACTION_GO
                    || action == EditorInfo.IME_ACTION_SEARCH
                    || action == EditorInfo.IME_ACTION_SEND
                    || action == EditorInfo.IME_ACTION_NEXT
                    || action == EditorInfo.IME_ACTION_DONE
                    || action == EditorInfo.IME_ACTION_PREVIOUS) {
                connection.performEditorAction(action);
                return;
            }
        }
        connection.commitText("\n", 1);
    }

    private void showModeMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, 0, 0, "Normal");
        popup.getMenu().add(0, 1, 1, "Rewrite");
        popup.getMenu().add(0, 2, 2, "Flirty");
        popup.setOnMenuItemClickListener(item -> {
            String mode = item.getItemId() == 1 ? Gemini.MODE_REWRITE
                    : item.getItemId() == 2 ? Gemini.MODE_FLIRTY : Gemini.MODE_NORMAL;
            getSharedPreferences("fix", MODE_PRIVATE).edit()
                    .putString("mode", mode).apply();
            updateModeLabel();
            return true;
        });
        popup.show();
    }

    private void updateModeLabel() {
        if (modeView == null) return;
        String mode = getSharedPreferences("fix", MODE_PRIVATE)
                .getString("mode", Gemini.MODE_NORMAL);
        String label = Gemini.MODE_REWRITE.equals(mode) ? "Rewrite  ▾"
                : Gemini.MODE_FLIRTY.equals(mode) ? "Flirty  ▾" : "Normal  ▾";
        modeView.setText(label);
    }

    private void updateFixAvailability(EditorInfo info) {
        if (fixButton == null) return;
        boolean secure = info != null && isPasswordField(info.inputType);
        fixButton.setEnabled(!secure);
        fixButton.setAlpha(secure ? 0.45f : 1f);
    }

    private boolean isPasswordField(int inputType) {
        int typeClass = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (typeClass == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        return typeClass == InputType.TYPE_CLASS_NUMBER
                && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    private void fixCurrentText() {
        EditorInfo info = getCurrentInputEditorInfo();
        if (info != null && isPasswordField(info.inputType)) {
            toast("Fix is disabled in password fields.");
            return;
        }

        InputConnection connection = getCurrentInputConnection();
        if (connection == null) {
            toast("This text field is not available to the keyboard.");
            return;
        }

        CharSequence selectedValue = connection.getSelectedText(0);
        boolean hasSelection = selectedValue != null && selectedValue.length() > 0;
        String selected = hasSelection ? selectedValue.toString() : "";
        CharSequence beforeValue = connection.getTextBeforeCursor(8000, 0);
        CharSequence afterValue = connection.getTextAfterCursor(8000, 0);

        if (hasSelection) {
            // Selection is the smallest, safest unit to correct.
            beforeValue = beforeValue == null ? "" : beforeValue;
            afterValue = afterValue == null ? "" : afterValue;
        } else if (beforeValue == null || afterValue == null) {
            toast("This app does not expose text to the keyboard.");
            return;
        }

        String before = beforeValue == null ? "" : beforeValue.toString();
        String after = afterValue == null ? "" : afterValue.toString();
        String original = hasSelection ? selected : before + after;
        if (original.trim().isEmpty()) {
            toast("Type or select some text first.");
            return;
        }

        SharedPreferences prefs = getSharedPreferences("fix", MODE_PRIVATE);
        String key = prefs.getString("key", "");
        if (key.trim().isEmpty()) {
            toast("Add your Gemini API key in Fix Button settings.");
            return;
        }
        String model = prefs.getString("model", Gemini.DEFAULT_MODEL);
        String words = prefs.getString("words", "");
        String mode = prefs.getString("mode", Gemini.MODE_NORMAL);

        fixButton.setEnabled(false);
        fixButton.setText("Fixing…");
        InputConnection capturedConnection = connection;
        String capturedSelected = selected;
        String capturedBefore = before;
        String capturedAfter = after;
        boolean capturedHasSelection = hasSelection;

        new Thread(() -> {
            try {
                String fixed = Gemini.fix(key, model, words, mode, original);
                main.post(() -> {
                    try {
                        applyResult(capturedConnection, capturedHasSelection,
                                capturedSelected, capturedBefore, capturedAfter, fixed);
                    } finally {
                        resetFixButton();
                    }
                });
            } catch (Exception error) {
                main.post(() -> {
                    toast(error.getMessage() == null
                            ? "Could not fix text. Your original text was kept."
                            : error.getMessage());
                    resetFixButton();
                });
            }
        }, "fix-button-keyboard").start();
    }

    private void applyResult(InputConnection connection, boolean hasSelection,
                             String selected, String before, String after, String fixed) {
        if (getCurrentInputConnection() != connection) {
            toast("Input field changed. Your text was not replaced.");
            return;
        }

        CharSequence currentSelectedValue = connection.getSelectedText(0);
        String currentSelected = currentSelectedValue == null
                ? "" : currentSelectedValue.toString();
        CharSequence currentBeforeValue = connection.getTextBeforeCursor(8000, 0);
        CharSequence currentAfterValue = connection.getTextAfterCursor(8000, 0);
        String currentBefore = currentBeforeValue == null ? "" : currentBeforeValue.toString();
        String currentAfter = currentAfterValue == null ? "" : currentAfterValue.toString();

        boolean unchanged = hasSelection
                ? selected.equals(currentSelected)
                : currentSelected.isEmpty()
                    && before.equals(currentBefore)
                    && after.equals(currentAfter);

        if (!unchanged) {
            toast("Text changed while fixing. Nothing was replaced.");
            return;
        }
        if (fixed.trim().equals((hasSelection ? selected : before + after).trim())) {
            toast("Already looks good.");
            return;
        }

        connection.beginBatchEdit();
        try {
            if (hasSelection) {
                connection.commitText(fixed, 1);
            } else {
                connection.deleteSurroundingText(before.length(), after.length());
                connection.commitText(fixed, 1);
            }
        } finally {
            connection.endBatchEdit();
        }
    }

    private void resetFixButton() {
        if (fixButton == null) return;
        fixButton.setText("Fix  ✨");
        fixButton.setEnabled(true);
        updateFixAvailability(getCurrentInputEditorInfo());
    }

    private GradientDrawable pill(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
