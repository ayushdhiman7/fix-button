package com.ayush.fixbutton;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("fix", MODE_PRIVATE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 48, 48, 48);

        EditText key = field(box, "Gemini API key", prefs.getString("key", ""));
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText model = field(box, "Model", prefs.getString("model", Gemini.DEFAULT_MODEL));
        EditText words = field(box, "My spellings (example: write mena, not mana)",
                prefs.getString("words", ""));

        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(v -> {
            prefs.edit()
                    .putString("key", key.getText().toString().trim())
                    .putString("model", model.getText().toString().trim())
                    .putString("words", words.getText().toString().trim())
                    .apply();
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        });
        box.addView(save);

        Button enable = new Button(this);
        enable.setText("Turn on floating button");
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        box.addView(enable);

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(box);
        setContentView(scroll);
    }

    private EditText field(LinearLayout box, String label, String value) {
        TextView title = new TextView(this);
        title.setText(label);
        box.addView(title);
        EditText edit = new EditText(this);
        edit.setText(value);
        box.addView(edit);
        return edit;
    }
}
