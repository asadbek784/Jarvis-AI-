package com.jarvis.ai.automation;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.jarvis.ai.phone.NotificationService;

import java.util.Calendar;

public class AutomationScheduler {

    private static final String TAG = "AutomationScheduler";
    public static final String ACTION_ALARM = "com.jarvis.ai.ALARM";
    public static final String ACTION_REMINDER = "com.jarvis.ai.REMINDER";

    private static AlarmManager alarmManager;

    public static void init(Context context) {
        alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Log.d(TAG, "AutomationScheduler tayyor");
    }

    // Bir martalik alarm o'rnatish
    public static void scheduleAlarm(Context context, int hour, int minute, String message, int requestCode) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // Agar vaqt o'tgan bo'lsa, ertangi kunga o'tkazish
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction(ACTION_ALARM);
        intent.putExtra("message", message);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                pendingIntent
            );
            Log.d(TAG, "Alarm o'rnatildi: " + hour + ":" + minute + " - " + message);
        }
    }

    // Takrorlanuvchi alarm (kunlik)
    public static void scheduleDailyAlarm(Context context, int hour, int minute, String message, int requestCode) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction(ACTION_ALARM);
        intent.putExtra("message", message);
        intent.putExtra("daily", true);
        intent.putExtra("request_code", requestCode);
        intent.putExtra("hour", hour);
        intent.putExtra("minute", minute);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            );
        }
    }

    // Alarmni bekor qilish
    public static void cancelAlarm(Context context, int requestCode) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
            Log.d(TAG, "Alarm bekor qilindi: " + requestCode);
        }
    }

    // Kechiktirilgan vazifa (N soniyadan keyin)
    public static void scheduleDelayed(Context context, long delayMs, String message, int requestCode) {
        long triggerAt = System.currentTimeMillis() + delayMs;

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction(ACTION_REMINDER);
        intent.putExtra("message", message);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        }
    }

    // ---- Broadcast Receiver ----
    public static class AlarmReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            String message = intent.getStringExtra("message");
            if (message == null) message = "Eslatma!";

            Log.d(TAG, "Alarm qabul qilindi: " + action + " - " + message);

            // Bildirishnoma ko'rsatish
            NotificationService.showAlert(context, "JARVIS Eslatma", message);

            // Agar kunlik alarm bo'lsa, qayta rejalashtirish
            if (intent.getBooleanExtra("daily", false)) {
                int hour = intent.getIntExtra("hour", 8);
                int minute = intent.getIntExtra("minute", 0);
                int requestCode = intent.getIntExtra("request_code", 0);
                scheduleAlarm(context, hour, minute, message, requestCode);
            }
        }
    }

    // ---- Boot Receiver ----
    public static class BootReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
                Log.d(TAG, "Telefon yondi - JARVIS qayta ishga tushdi");
                // Xizmatni qayta boshlash
                Intent serviceIntent = new Intent(context, com.jarvis.ai.phone.NotificationService.class);
                context.startForegroundService(serviceIntent);
            }
        }
    }
}
