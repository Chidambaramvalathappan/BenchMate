package com.chida.benchmate.util;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSettings {
    private static final String PREF_NAME = "BenchMateSettings";
    private static final String KEY_USERNAME = "username";
    private static final String DEFAULT_USERNAME = "mobile_user";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static String getUsername(Context context) {
        return getPrefs(context).getString(KEY_USERNAME, DEFAULT_USERNAME);
    }

    public static void setUsername(Context context, String username) {
        if (username != null && !username.trim().isEmpty()) {
            getPrefs(context).edit().putString(KEY_USERNAME, username.trim()).apply();
        }
    }
}
