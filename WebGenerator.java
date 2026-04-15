package com.jarvis.ai.generator;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebView;

import com.jarvis.ai.core.ApiService;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WebGenerator {

    private static final String TAG = "WebGenerator";
    private final Context context;
    private final ApiService apiService;

    public interface GenerationCallback {
        void onSuccess(String htmlContent, String filePath);
        void onError(String errorMessage);
    }

    public WebGenerator(Context context) {
        this.context = context;
        this.apiService = new ApiService(context);
    }

    public void generateWebsite(String description, GenerationCallback callback) {
        Log.d(TAG, "Sayt yaratilmoqda: " + description);
        apiService.generateWebsite(description, htmlContent -> {
            if (htmlContent.startsWith("<h1>Xatolik")) {
                callback.onError(htmlContent);
                return;
            }
            // Faylga saqlash
            String filePath = saveToFile(htmlContent);
            if (filePath != null) {
                callback.onSuccess(htmlContent, filePath);
            } else {
                callback.onError("Faylga saqlashda xatolik");
            }
        });
    }

    private String saveToFile(String htmlContent) {
        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
            String fileName = "jarvis_site_" + timestamp + ".html";
            File outputFile = new File(context.getExternalFilesDir(null), fileName);

            try (FileWriter writer = new FileWriter(outputFile)) {
                writer.write(htmlContent);
            }

            Log.d(TAG, "Sayt saqlandi: " + outputFile.getAbsolutePath());
            return outputFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Saqlash xatosi: " + e.getMessage());
            return null;
        }
    }

    public void previewInWebView(WebView webView, String htmlContent) {
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
    }

    public void openInBrowser(String filePath) {
        try {
            File file = new File(filePath);
            Uri fileUri = Uri.fromFile(file);
            Intent intent = new Intent(Intent.ACTION_VIEW, fileUri);
            intent.setDataAndType(fileUri, "text/html");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Brauzerda ochishda xato: " + e.getMessage());
        }
    }

    public String getLocalTemplate() {
        try {
            InputStream is = context.getAssets().open("preview_template.html");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            Log.e(TAG, "Shablon o'qish xatosi: " + e.getMessage());
            return "<html><body><h1>Shablon topilmadi</h1></body></html>";
        }
    }
}
