package com.example.hobbyhours.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SeedDataUtil {
    public static void seedIfFirstRun(Context context) {
        // Seeding is disabled for multi-user mode as it requires a specific userId.
        // Data should be created by the user after signing up.
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(Constants.PREF_FIRST_RUN, true)) {
            prefs.edit().putBoolean(Constants.PREF_FIRST_RUN, false).apply();
        }
    }
}
