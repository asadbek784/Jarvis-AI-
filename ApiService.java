package com.jarvis.ai.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiService {

    private static final String TAG = "ApiService";
    private final Context context;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public interface ResponseCallback {
        void onResponse(String response);
    }

    public ApiService(Context context) {
        this.context = context;
    }

    private String getServerUrl() {
        SharedPreferences prefs = context.getSharedPreferences("jarvis_settings", Context.MODE_PRIVATE);
        return prefs.getString("server_url", "http://10.0.2.2:3000");
    }

    private String getApiKey() {
        SharedPreferences prefs = context.getSharedPreferences("jarvis_settings", Context.MODE_PRIVATE);
        return prefs.getString("api_key", "");
    }

    public void sendMessage(String message, ResponseCallback callback) {
        executor.execute(() -> {
            try {
                String serverUrl = getServerUrl();
                URL url = new URL(serverUrl + "/api/chat");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + getApiKey());
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(30000);

                JSONObject body = new JSONObject();
                body.put("message", message);

                byte[] input = body.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(input, 0, input.length);
                }

                int responseCode = conn.getResponseCode();
                InputStream is = (responseCode >= 200 && responseCode < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();

                BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line.trim());
                }

                JSONObject jsonResponse = new JSONObject(sb.toString());
                String reply = jsonResponse.optString("reply", "Xatolik yuz berdi.");
                callback.onResponse(reply);

            } catch (Exception e) {
                Log.e(TAG, "API xatosi: " + e.getMessage());
                callback.onResponse("Server bilan bog'lanishda xatolik: " + e.getMessage());
            }
        });
    }

    public void sendCommand(String command, String params, ResponseCallback callback) {
        executor.execute(() -> {
            try {
                String serverUrl = getServerUrl();
                URL url = new URL(serverUrl + "/api/command");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + getApiKey());
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(30000);

                JSONObject body = new JSONObject();
                body.put("command", command);
                body.put("params", params);

                byte[] input = body.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(input, 0, input.length);
                }

                BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line.trim());
                }

                JSONObject jsonResponse = new JSONObject(sb.toString());
                callback.onResponse(jsonResponse.optString("result", "OK"));

            } catch (Exception e) {
                Log.e(TAG, "Buyruq xatosi: " + e.getMessage());
                callback.onResponse("Xatolik: " + e.getMessage());
            }
        });
    }

    public void generateWebsite(String description, ResponseCallback callback) {
        executor.execute(() -> {
            try {
                String serverUrl = getServerUrl();
                URL url = new URL(serverUrl + "/api/generate-website");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + getApiKey());
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(60000);

                JSONObject body = new JSONObject();
                body.put("description", description);

                byte[] input = body.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(input, 0, input.length);
                }

                BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line.trim());
                }

                JSONObject jsonResponse = new JSONObject(sb.toString());
                callback.onResponse(jsonResponse.optString("html", "<h1>Xatolik</h1>"));

            } catch (Exception e) {
                Log.e(TAG, "Sayt yaratish xatosi: " + e.getMessage());
                callback.onResponse("<h1>Xatolik: " + e.getMessage() + "</h1>");
            }
        });
    }
}
