package com.ayush.fixbutton;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.inputmethod.InputMethodManager;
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
        intro.setText("Fix Button includes its own keyboard with a correction toolbar. "
                + "It does not use Android Accessibility. Choose Fix Button as your keyboard "
                + "to use Fix in apps such as Instagram and Snapchat.");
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
                + "Flirty makes suitable personal chats more playful without adding new context. "
                + "You can also change mode from the keyboard toolbar.");
        modeHelp.setTextSize(13);
        modeHelp.setPadding(0, dp(4), 0, dp(12));
        box.addView(modeHelp);

        EditText words = field(box, "Personal words and names (optional)",
                prefs.getString("words", ""));
        words.setHint("Example: names and preferred spellings");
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

        Button enableKeyboard = new Button(this);
        enableKeyboard.setText("Enable Fix Button keyboard");
        enableKeyboard.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        box.addView(enableKeyboard);

        Button chooseKeyboard = new Button(this);
        chooseKeyboard.setText("Switch to Fix Button keyboard");
        chooseKeyboard.setOnClickListener(v -> {
            InputMethodManager manager =
                    (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (manager != null) manager.showInputMethodPicker();
        });
        box.addView(chooseKeyboard);

        TextView usage = new TextView(this);
        usage.setText("Setup\n1. Save your Gemini API key.\n"
                + "2. Enable Fix Button keyboard in Android settings.\n"
                + "3. Choose Fix Button from the keyboard picker.\n"
                + "4. Open Instagram, Snapchat or another app and type normally.\n"
                + "5. Tap Fix in the toolbar above the keys.\n\n"
                + "The keyboard reads the current text only when you tap Fix. "
                + "Fix is disabled in password fields. Android may show a system warning "
                + "when enabling a third-party keyboard because keyboards can process "
                + "the text you type.");
        usage.setTextSize(14);
        usage.setPadding(0, dp(18), 0, 0);
        box.addView(usage);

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
