package com.ayush.fixbutton;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class FixService extends AccessibilityService {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable visibilityCheck = this::refreshButtonVisibility;

    private WindowManager windows;
    private WindowManager.LayoutParams buttonParams;
    private TextView button;
    private boolean attached;
    private boolean busy;

    @Override
    protected void onServiceConnected() {
        windows = (WindowManager) getSystemService(WINDOW_SERVICE);
        int size = (int) (52 * getResources().getDisplayMetrics().density);

        button = new TextView(this);
        button.setContentDescription("Fix my text");
        button.setTextSize(24);
        button.setTextColor(Color.WHITE);
        button.setGravity(Gravity.CENTER);
        button.setVisibility(View.GONE);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(37, 99, 235));
        button.setBackground(circle);

        buttonParams = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        buttonParams.gravity = Gravity.TOP | Gravity.START;
        buttonParams.x = getResources().getDisplayMetrics().widthPixels - size;
        buttonParams.y = getResources().getDisplayMetrics().heightPixels / 3;

        // Drag to move, tap to fix.
        button.setOnTouchListener(new View.OnTouchListener() {
            float downX;
            float downY;
            int startX;
            int startY;
            boolean moved;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                float dx = event.getRawX() - downX;
                float dy = event.getRawY() - downY;

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getRawX();
                        downY = event.getRawY();
                        startX = buttonParams.x;
                        startY = buttonParams.y;
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(dx) > 20 || Math.abs(dy) > 20) moved = true;
                        if (moved) {
                            buttonParams.x = startX + (int) dx;
                            buttonParams.y = startY + (int) dy;
                            windows.updateViewLayout(button, buttonParams);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) fixCurrentText();
                        return true;

                    default:
                        return true;
                }
            }
        });

        windows.addView(button, buttonParams);
        attached = true;
        scheduleVisibilityCheck();
    }

    /**
     * The overlay is visible only while an editable, non-password field is focused
     * and Android exposes an on-screen input-method window.
     */
    private void refreshButtonVisibility() {
        if (button == null) return;

        boolean shouldShow = hasEligibleFocusedField() && isKeyboardVisible();
        button.setVisibility(shouldShow ? View.VISIBLE : View.GONE);
    }

    private boolean hasEligibleFocusedField() {
        AccessibilityNodeInfo node = findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        return node != null && node.isEditable() && !node.isPassword();
    }

    private boolean isKeyboardVisible() {
        try {
            List<AccessibilityWindowInfo> visibleWindows = getWindows();
            if (visibleWindows == null) return false;

            for (AccessibilityWindowInfo window : visibleWindows) {
                if (window != null
                        && window.getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
                    return true;
                }
            }
        } catch (RuntimeException ignored) {
            // Fail closed: never show the floating button when keyboard state is unknown.
        }
        return false;
    }

    private void scheduleVisibilityCheck() {
        main.removeCallbacks(visibilityCheck);
        main.postDelayed(visibilityCheck, 120);
    }

    private void fixCurrentText() {
        if (busy) return;

        AccessibilityNodeInfo node = findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (node == null || !node.isEditable()) {
            toast("Tap inside a text box first");
            return;
        }
        if (node.isPassword()) {
            toast("Password boxes are never read");
            return;
        }

        CharSequence current = node.getText();
        if (current == null || node.isShowingHintText() || current.toString().trim().isEmpty()) {
            toast("Nothing to fix");
            return;
        }

        SharedPreferences prefs = getSharedPreferences("fix", MODE_PRIVATE);
        String key = prefs.getString("key", "");
        if (key.isEmpty()) {
            toast("Add your Gemini key in the Fix Button app");
            return;
        }

        String model = prefs.getString("model", Gemini.DEFAULT_MODEL);
        String words = prefs.getString("words", "");
        String mode = prefs.getString("mode", Gemini.MODE_NORMAL);
        String original = current.toString();

        busy = true;
        if (button != null) button.setText("…");

        new Thread(() -> {
            try {
                String fixed = Gemini.fix(key, model, words, mode, original);
                main.post(() -> replace(node, original, fixed));
            } catch (Exception error) {
                main.post(() -> {
                    toast(error.getMessage() == null
                            ? "Could not fix text. Your original text was kept."
                            : error.getMessage());
                    done();
                });
            }
        }, "fix-button-gemini").start();
    }

    private void replace(AccessibilityNodeInfo node, String original, String fixed) {
        AccessibilityNodeInfo focusedNow = findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        boolean sameField = focusedNow != null && focusedNow.equals(node);

        // Never replace text if the user typed more or moved to another input while waiting.
        if (!sameField || !node.refresh() || node.getText() == null
                || !original.equals(node.getText().toString())) {
            toast("Text or input field changed. Nothing was replaced.");
        } else if (fixed.trim().equals(original.trim())) {
            toast("Already looks good");
        } else {
            Bundle args = new Bundle();
            args.putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, fixed);
            if (!node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) {
                toast("This app does not allow replacing text");
            }
        }
        done();
    }

    private void done() {
        busy = false;
        if (button != null) button.setText("");
        scheduleVisibilityCheck();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Keyboard and text-field visibility can change as the user types or switches apps.
        scheduleVisibilityCheck();
    }

    @Override
    public void onInterrupt() {
        if (button != null) button.setVisibility(View.GONE);
    }

    @Override
    public void onDestroy() {
        main.removeCallbacks(visibilityCheck);
        if (attached && button != null && windows != null) {
            try {
                windows.removeView(button);
            } catch (IllegalArgumentException ignored) {
                // The system may already have detached the accessibility overlay.
            }
        }
        attached = false;
        button = null;
        super.onDestroy();
    }
}
