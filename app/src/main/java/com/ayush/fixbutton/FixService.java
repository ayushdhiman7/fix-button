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
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import android.widget.Toast;

public class FixService extends AccessibilityService {
    private final Handler main = new Handler(Looper.getMainLooper());
    private WindowManager windows;
    private TextView button;
    private boolean busy;

    @Override
    protected void onServiceConnected() {
        windows = (WindowManager) getSystemService(WINDOW_SERVICE);
        int size = (int) (52 * getResources().getDisplayMetrics().density);

        button = new TextView(this);
        button.setText("✓");
        button.setTextSize(24);
        button.setTextColor(Color.WHITE);
        button.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(37, 99, 235));
        button.setBackground(circle);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = getResources().getDisplayMetrics().widthPixels - size;
        params.y = getResources().getDisplayMetrics().heightPixels / 3;

        // Drag to move, tap to fix
        button.setOnTouchListener(new android.view.View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            boolean moved;

            @Override
            public boolean onTouch(android.view.View v, MotionEvent e) {
                float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startX = params.x;
                        startY = params.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(dx) > 20 || Math.abs(dy) > 20) moved = true;
                        if (moved) {
                            params.x = startX + (int) dx;
                            params.y = startY + (int) dy;
                            windows.updateViewLayout(button, params);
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
        windows.addView(button, params);
    }

    // Reads the screen only when the button is tapped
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
        String original = current.toString();

        busy = true;
        button.setText("…");
        new Thread(() -> {
            try {
                String fixed = Gemini.fix(key, model, words, original);
                main.post(() -> replace(node, original, fixed));
            } catch (Exception e) {
                main.post(() -> {
                    toast(e.getMessage() == null ? "Could not fix text" : e.getMessage());
                    done();
                });
            }
        }).start();
    }

    private void replace(AccessibilityNodeInfo node, String original, String fixed) {
        // Do not overwrite if the user kept typing or left the box
        if (!node.refresh() || node.getText() == null
                || !original.equals(node.getText().toString())) {
            toast("Text changed, tap again");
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
        if (button != null) button.setText("✓");
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    @Override
    public void onDestroy() {
        if (button != null) windows.removeView(button);
        button = null;
        super.onDestroy();
    }
}
