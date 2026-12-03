package com.ayush.fixbutton;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class ProcessTextActivity extends Activity {
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        if (!Intent.ACTION_PROCESS_TEXT.equals(getIntent().getAction())) {
            finish();
            return;
        }

        CharSequence selected = getIntent().getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        if (selected == null || selected.toString().trim().isEmpty()) {
            showError("Select some text first, then choose Fix Button.");
            return;
        }

        String original = selected.toString();
        SharedPreferences prefs = getSharedPreferences("fix", MODE_PRIVATE);
        String key = prefs.getString("key", "");
        if (key.trim().isEmpty()) {
            showError("Add your Gemini API key in the Fix Button app, then try again.");
            return;
        }

        String model = prefs.getString("model", Gemini.DEFAULT_MODEL);
        String words = prefs.getString("words", "");
        String mode = prefs.getString("mode", Gemini.MODE_NORMAL);

        showLoading(original);

        Thread worker = new Thread(() -> {
            try {
                String fixed = Gemini.fix(key, model, words, mode, original);
                main.post(() -> returnText(fixed));
            } catch (Exception error) {
                String message = error.getMessage() == null
                        ? "Could not fix this text. Your original text was not changed."
                        : error.getMessage();
                main.post(() -> showError(message));
            }
        }, "fix-button-process-text");
        worker.start();
    }

    private void showLoading(String original) {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setGravity(Gravity.BOTTOM);
        screen.setBackgroundColor(0x99000000);
        screen.setFitsSystemWindows(true);

        LinearLayout sheet = Ui.column(this, Ui.GROUND, 28, 20);
        sheet.addView(Ui.text(this, "Fixing your text\u2026", 22, Ui.INK, true));

        TextView preview = Ui.text(this, original, 16, Ui.MUTED, false);
        preview.setMaxLines(4);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        preview.setBackground(Ui.shape(this, Ui.CARD, 16));
        preview.setPadding(dp(14), dp(14), dp(14), dp(14));
        sheet.addView(preview, Ui.below(this, 14));

        ProgressBar progress = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        sheet.addView(progress, Ui.below(this, 10));

        Button cancel = Ui.button(this, "Cancel", Ui.GROUND, Ui.INK, Ui.INK);
        cancel.setOnClickListener(v -> {
            setResult(Activity.RESULT_CANCELED);
            finish();
        });
        sheet.addView(cancel, Ui.below(this, 10));

        screen.addView(sheet, Ui.below(this, 0));
        setContentView(screen);
    }

    private void returnText(String fixed) {
        if (isFinishing() || isDestroyed()) return;
        Intent result = new Intent();
        result.putExtra(Intent.EXTRA_PROCESS_TEXT, fixed);
        setResult(Activity.RESULT_OK, result);
        finish();
    }

    private void showError(String message) {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
                .setTitle("Fix Button")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> {
                    setResult(Activity.RESULT_CANCELED);
                    finish();
                })
                .setOnCancelListener(dialog -> {
                    setResult(Activity.RESULT_CANCELED);
                    finish();
                })
                .show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
