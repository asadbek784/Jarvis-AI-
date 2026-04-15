package com.jarvis.ai;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.jarvis.ai.voice.VoiceManager;
import com.jarvis.ai.core.ApiService;
import com.jarvis.ai.phone.NotificationService;
import com.jarvis.ai.automation.AutomationScheduler;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSIONS_REQUEST_CODE = 100;
    private VoiceManager voiceManager;
    private ApiService apiService;
    private TextView tvResponse;
    private TextView tvStatus;
    private ImageButton btnMic;
    private ScrollView scrollView;
    private LinearLayout chatContainer;
    private boolean isListening = false;

    private static final String[] REQUIRED_PERMISSIONS = {
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.CALL_PHONE,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.RECEIVE_BOOT_COMPLETED,
        Manifest.permission.FOREGROUND_SERVICE,
        Manifest.permission.INTERNET,
        Manifest.permission.ACCESS_NETWORK_STATE
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        checkPermissions();

        apiService = new ApiService(this);
        voiceManager = new VoiceManager(this, this::onSpeechResult);

        // Bildirishnoma xizmatini ishga tushirish
        Intent serviceIntent = new Intent(this, NotificationService.class);
        startService(serviceIntent);

        // Avtomatik vazifalar rejalashtiruvchisi
        AutomationScheduler.init(this);

        setStatus("JARVIS tayyor. Mikrofonni bosing.");
    }

    private void initViews() {
        tvResponse = findViewById(R.id.tvResponse);
        tvStatus = findViewById(R.id.tvStatus);
        btnMic = findViewById(R.id.btnMic);
        scrollView = findViewById(R.id.scrollView);
        chatContainer = findViewById(R.id.chatContainer);

        btnMic.setOnClickListener(v -> toggleListening());

        Button btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    private void toggleListening() {
        if (!isListening) {
            isListening = true;
            btnMic.setImageResource(R.drawable.ic_mic_active);
            setStatus("Tinglayapman...");
            voiceManager.startListening();
        } else {
            isListening = false;
            btnMic.setImageResource(R.drawable.ic_mic);
            setStatus("To'xtatildi.");
            voiceManager.stopListening();
        }
    }

    private void onSpeechResult(String spokenText) {
        runOnUiThread(() -> {
            isListening = false;
            btnMic.setImageResource(R.drawable.ic_mic);
            addUserMessage(spokenText);
            setStatus("Javob izlayapman...");

            apiService.sendMessage(spokenText, response -> {
                runOnUiThread(() -> {
                    addJarvisMessage(response);
                    setStatus("JARVIS tayyor.");
                    voiceManager.speak(response);
                });
            });
        });
    }

    private void addUserMessage(String text) {
        TextView tv = new TextView(this);
        tv.setText("Siz: " + text);
        tv.setTextColor(0xFF00E5FF);
        tv.setPadding(16, 8, 16, 8);
        tv.setTextSize(15);
        chatContainer.addView(tv);
        scrollToBottom();
    }

    private void addJarvisMessage(String text) {
        TextView tv = new TextView(this);
        tv.setText("JARVIS: " + text);
        tv.setTextColor(0xFFFFFFFF);
        tv.setPadding(16, 8, 16, 8);
        tv.setTextSize(15);
        chatContainer.addView(tv);
        scrollToBottom();
    }

    private void scrollToBottom() {
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void setStatus(String status) {
        runOnUiThread(() -> tvStatus.setText(status));
    }

    private void checkPermissions() {
        boolean allGranted = true;
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }
        if (!allGranted) {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSIONS_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            for (int result : results) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "Ba'zi ruxsatlar berilmadi!", Toast.LENGTH_LONG).show();
                    return;
                }
            }
            Toast.makeText(this, "Barcha ruxsatlar berildi!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (voiceManager != null) voiceManager.destroy();
    }
}
