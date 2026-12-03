package com.ayush.fixbutton;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Shared colours, shapes and views. */
final class Ui {
    static final int GROUND = Color.parseColor("#F6F5F2");
    static final int CARD = Color.WHITE;
    static final int INK = Color.parseColor("#16181D");
    static final int MUTED = Color.parseColor("#565A64");
    static final int ACCENT = Color.parseColor("#3340C9");
    static final int TINT = Color.parseColor("#E9EBFC");
    static final int TRACK = Color.parseColor("#E8E6E0");
    static final int LINE = Color.parseColor("#C9C6BD");

    private Ui() { }

    static int dp(Context c, int value) {
        return (int) (value * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    static GradientDrawable shape(Context c, int fill, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    static TextView text(Context c, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(c);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    /** A rounded button. Pass 0 as stroke for no border. */
    static Button button(Context c, String label, int fill, int textColor, int stroke) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(textColor);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setStateListAnimator(null);
        b.setMinHeight(dp(c, 48));
        b.setMinimumHeight(dp(c, 48));
        GradientDrawable background = shape(c, fill, 28);
        if (stroke != 0) background.setStroke(dp(c, 1), stroke);
        b.setBackground(new RippleDrawable(
                ColorStateList.valueOf(Color.parseColor("#33808080")), background, null));
        return b;
    }

    static LinearLayout column(Context c, int fill, int radius, int padding) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(shape(c, fill, radius));
        int p = dp(c, padding);
        box.setPadding(p, p, p, p);
        return box;
    }

    /** Full-width layout params with a top margin. */
    static LinearLayout.LayoutParams below(Context c, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(c, top);
        return params;
    }
}
