package com.jarvis.ai;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.jarvis.ai.core.ApiService;

public class SettingsActivity extends AppCompatActivity {

    private EditText etServerUrl;
    private EditText etApiKey;
    private Switch swVoiceEnabled;
    private Switch swAutoResponse;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        etServerUrl = findViewById(R.id.etServerUrl);
        etApiKey = findViewById(R.id.etApiKey);
        swVoiceEnabled = findViewById(R.id.swVoiceEnabled);
        swAutoResponse = findViewById(R.id.swAutoResponse);
        btnSave = findViewById(R.id.btnSave);

        loadSettings();

        btnSave.setOnClickListener(v -> saveSettings());
    }

    private void loadSettings() {
        android.content.SharedPreferences prefs =
            getSharedPreferences("jarvis_settings", MODE_PRIVATE);
        etServerUrl.setText(prefs.getString("server_url", "http://10.0.2.2:3000"));
        etApiKey.setText(prefs.getString("api_key", ""));
        swVoiceEnabled.setChecked(prefs.getBoolean("voice_enabled", true));
        swAutoResponse.setChecked(prefs.getBoolean("auto_response", false));
    }

    private void saveSettings() {
        android.content.SharedPreferences prefs =
            getSharedPreferences("jarvis_settings", MODE_PRIVATE);
        prefs.edit()
            .putString("server_url", etServerUrl.getText().toString().trim())
            .putString("api_key", etApiKey.getText().toString().trim())
            .putBoolean("voice_enabled", swVoiceEnabled.isChecked())
            .putBoolean("auto_response", swAutoResponse.isChecked())
            .apply();
        Toast.makeText(this, "Sozlamalar saqlandi!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
