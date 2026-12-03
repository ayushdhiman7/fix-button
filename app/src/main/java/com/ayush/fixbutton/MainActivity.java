package com.ayush.fixbutton;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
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

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        SharedPreferences prefs = getSharedPreferences("fix", MODE_PRIVATE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(22);
        box.setPadding(padding, padding, padding, padding);

        TextView heading = new TextView(this);
        heading.setText("Fix Button");
        heading.setTextSize(26);
        heading.setPadding(0, 0, 0, dp(6));
        box.addView(heading);

        TextView intro = new TextView(this);
        intro.setText("Choose how your messages should be corrected. Your selected mode "
                + "is used by the floating button in other apps.");
        intro.setTextSize(14);
        intro.setPadding(0, 0, 0, dp(18));
        box.addView(intro);

        EditText key = field(box, "Gemini API key", prefs.getString("key", ""));
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText model = field(box, "Gemini model",
                prefs.getString("model", Gemini.DEFAULT_MODEL));
        model.setSingleLine(true);

        TextView modeTitle = new TextView(this);
        modeTitle.setText("Correction mode");
        modeTitle.setPadding(0, dp(12), 0, dp(4));
        box.addView(modeTitle);

        Spinner modeSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, MODE_LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modeSpinner.setAdapter(adapter);
        modeSpinner.setSelection(indexForMode(prefs.getString("mode", Gemini.MODE_NORMAL)));
        box.addView(modeSpinner);

        TextView modeHelp = new TextView(this);
        modeHelp.setText("Normal keeps your wording. Rewrite improves sentence flow. "
                + "Flirty makes suitable personal chats more playful without adding a new story.");
        modeHelp.setTextSize(13);
        modeHelp.setPadding(0, dp(4), 0, dp(12));
        box.addView(modeHelp);

        EditText words = field(box, "Personal words and names (optional)",
                prefs.getString("words", ""));
        words.setHint("Example: Ayush, Kashish, preferred spellings or names");
        words.setMinLines(2);
        words.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);

        Button save = new Button(this);
        save.setText("Save settings");
        save.setOnClickListener(v -> {
            prefs.edit()
                    .putString("key", key.getText().toString().trim())
                    .putString("model", model.getText().toString().trim())
                    .putString("words", words.getText().toString().trim())
                    .putString("mode", MODE_VALUES[modeSpinner.getSelectedItemPosition()])
                    .apply();
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        });
        box.addView(save);

        Button enable = new Button(this);
        enable.setText("Enable Fix Button");
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        box.addView(enable);

        TextView privacy = new TextView(this);
        privacy.setText("Your text is sent to Google Gemini only when you tap the floating "
                + "button. Password fields are excluded. Your API key is stored locally on "
                + "this device.");
        privacy.setTextSize(12);
        privacy.setPadding(0, dp(14), 0, 0);
        box.addView(privacy);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(box);
        setContentView(scroll);
    }

    private int indexForMode(String mode) {
        for (int i = 0; i < MODE_VALUES.length; i++) {
            if (MODE_VALUES[i].equalsIgnoreCase(mode)) return i;
        }
        return 0;
    }

    private EditText field(LinearLayout box, String label, String value) {
        TextView title = new TextView(this);
        title.setText(label);
        title.setPadding(0, dp(10), 0, 0);
        box.addView(title);

        EditText edit = new EditText(this);
        edit.setText(value);
        box.addView(edit);
        return edit;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
