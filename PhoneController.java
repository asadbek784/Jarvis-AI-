package com.jarvis.ai.phone;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhoneController {

    private static final String TAG = "PhoneController";
    private final Context context;

    public PhoneController(Context context) {
        this.context = context;
    }

    // --- QO'NG'IROQ ---

    public void makeCall(String phoneNumber) {
        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + phoneNumber));
            callIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(callIntent);
            Log.d(TAG, "Qo'ng'iroq qilindi: " + phoneNumber);
        } catch (Exception e) {
            Log.e(TAG, "Qo'ng'iroq xatosi: " + e.getMessage());
        }
    }

    public void callByName(String name) {
        String number = findContactNumber(name);
        if (number != null) {
            makeCall(number);
        } else {
            Log.w(TAG, name + " kontakt topilmadi");
        }
    }

    // --- SMS ---

    public boolean sendSms(String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            ArrayList<String> parts = smsManager.divideMessage(message);
            smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null);
            Log.d(TAG, "SMS yuborildi: " + phoneNumber);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "SMS xatosi: " + e.getMessage());
            return false;
        }
    }

    public boolean sendSmsByName(String name, String message) {
        String number = findContactNumber(name);
        if (number != null) {
            return sendSms(number, message);
        }
        Log.w(TAG, name + " kontakt topilmadi SMS uchun");
        return false;
    }

    // --- KONTAKTLAR ---

    public String findContactNumber(String name) {
        ContentResolver cr = context.getContentResolver();
        Cursor cursor = cr.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            new String[]{
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            },
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?",
            new String[]{"%" + name + "%"},
            null
        );

        if (cursor != null && cursor.moveToFirst()) {
            String number = cursor.getString(
                cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER));
            cursor.close();
            return number;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public List<Map<String, String>> getAllContacts() {
        List<Map<String, String>> contacts = new ArrayList<>();
        ContentResolver cr = context.getContentResolver();
        Cursor cursor = cr.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            new String[]{
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            },
            null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, String> contact = new HashMap<>();
                contact.put("name", cursor.getString(0));
                contact.put("number", cursor.getString(1));
                contacts.add(contact);
            }
            cursor.close();
        }
        return contacts;
    }

    // --- DIALER OCHISH ---

    public void openDialer(String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    // --- ILOVALAR OCHISH ---

    public void openApp(String packageName) {
        try {
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } else {
                Log.w(TAG, "Ilova topilmadi: " + packageName);
            }
        } catch (Exception e) {
            Log.e(TAG, "Ilova ochish xatosi: " + e.getMessage());
        }
    }

    public void openBrowser(String url) {
        try {
            if (!url.startsWith("http")) url = "https://" + url;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Brauzer xatosi: " + e.getMessage());
        }
    }

    public void shareText(String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(Intent.createChooser(intent, "Ulashish").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
}
