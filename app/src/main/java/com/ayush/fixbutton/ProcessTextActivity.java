package com.ayush.fixbutton;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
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

        showLoading();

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

    private void showLoading() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        int padding = dp(28);
        content.setPadding(padding, padding, padding, padding);

        ProgressBar progress = new ProgressBar(this);
        content.addView(progress);

        TextView message = new TextView(this);
        message.setText("Fixing your text…");
        message.setTextSize(16);
        message.setPadding(0, dp(16), 0, 0);
        content.addView(message);

        setContentView(content);
    }

    private void returnText(String fixed) {
        Intent result = new Intent();
        result.putExtra(Intent.EXTRA_PROCESS_TEXT, fixed);
        setResult(Activity.RESULT_OK, result);
        finish();
    }

    private void showError(String message) {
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
