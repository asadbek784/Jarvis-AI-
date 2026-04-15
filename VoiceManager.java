package com.jarvis.ai.voice;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import java.util.ArrayList;
import java.util.Locale;

public class VoiceManager {

    private static final String TAG = "VoiceManager";
    private final Context context;
    private SpeechRecognizer speechRecognizer;
    private TextToSpeech textToSpeech;
    private final SpeechCallback callback;
    private boolean ttsReady = false;

    public interface SpeechCallback {
        void onSpeechResult(String text);
    }

    public VoiceManager(Context context, SpeechCallback callback) {
        this.context = context;
        this.callback = callback;
        initTTS();
        initSTT();
    }

    private void initTTS() {
        textToSpeech = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                // O'zbek tili mavjud bo'lsa ishlatish
                int result = textToSpeech.setLanguage(new Locale("uz", "UZ"));
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Rus yoki ingliz tilga o'tish
                    result = textToSpeech.setLanguage(new Locale("ru", "RU"));
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        textToSpeech.setLanguage(Locale.ENGLISH);
                    }
                }
                textToSpeech.setSpeechRate(0.9f);
                textToSpeech.setPitch(1.0f);
                ttsReady = true;
                Log.d(TAG, "TTS tayyor");
            } else {
                Log.e(TAG, "TTS ishga tushmadi: " + status);
            }
        });
    }

    private void initSTT() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.e(TAG, "Nutq aniqlash mavjud emas!");
            return;
        }
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                Log.d(TAG, "Tinglashga tayyor");
            }

            @Override
            public void onBeginningOfSpeech() {
                Log.d(TAG, "Gap boshlandi");
            }

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {
                Log.d(TAG, "Gap tugadi");
            }

            @Override
            public void onError(int error) {
                String errorMsg = getSpeechErrorMessage(error);
                Log.e(TAG, "STT xatosi: " + errorMsg);
                callback.onSpeechResult("Xatolik: " + errorMsg);
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches =
                    results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String result = matches.get(0);
                    Log.d(TAG, "Eshitildi: " + result);
                    callback.onSpeechResult(result);
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });
    }

    public void startListening() {
        if (speechRecognizer == null) {
            initSTT();
        }
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "uz-UZ");
        intent.putExtra(RecognizerIntent.EXTRA_ALSO_RECOGNIZE_LANGUAGE, "ru-RU");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1000);
        speechRecognizer.startListening(intent);
    }

    public void stopListening() {
        if (speechRecognizer != null) {
            speechRecognizer.stopListening();
        }
    }

    public void speak(String text) {
        if (ttsReady && textToSpeech != null) {
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_" + System.currentTimeMillis());
        }
    }

    public void stopSpeaking() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }

    private String getSpeechErrorMessage(int error) {
        switch (error) {
            case SpeechRecognizer.ERROR_AUDIO: return "Audio xatosi";
            case SpeechRecognizer.ERROR_CLIENT: return "Mijoz xatosi";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS: return "Ruxsat yo'q";
            case SpeechRecognizer.ERROR_NETWORK: return "Tarmoq xatosi";
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT: return "Tarmoq vaqti tugadi";
            case SpeechRecognizer.ERROR_NO_MATCH: return "Mos kelmadi";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY: return "Band";
            case SpeechRecognizer.ERROR_SERVER: return "Server xatosi";
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT: return "Ovoz eshitilmadi";
            default: return "Noma'lum xato: " + error;
        }
    }

    public void destroy() {
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
            speechRecognizer = null;
        }
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
    }
}
