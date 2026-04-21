package com.example.syneralite;

import android.content.Context;
import android.content.SharedPreferences;

public final class AppSession {

    private static final String PREFS_NAME = "synera_session";
    private static final String KEY_USER_ID = "user_id";

    private AppSession() {
        // Prevent instantiation.
    }

    public static void saveUser(Context context, long userId) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_USER_ID, userId)
                .apply();
    }

    public static long getUserId(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    public static void clear(Context context) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
