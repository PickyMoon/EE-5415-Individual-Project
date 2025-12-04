package com.example.focuslock;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Prefs {

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
    }

    public static int getDefaultFocusMin(Context c) {
        return sp(c).getInt(Constants.KEY_DEFAULT_FOCUS_MIN, 50);
    }

    public static void setDefaultFocusMin(Context c, int min) {
        sp(c).edit().putInt(Constants.KEY_DEFAULT_FOCUS_MIN, min).apply();
    }

    public static int getDefaultAllowMin(Context c) {
        return sp(c).getInt(Constants.KEY_DEFAULT_ALLOW_MIN, 10);
    }

    public static void setDefaultAllowMin(Context c, int min) {
        sp(c).edit().putInt(Constants.KEY_DEFAULT_ALLOW_MIN, min).apply();
    }

    public static Set<String> getWhitelist(Context c) {
        Set<String> s = sp(c).getStringSet(Constants.KEY_WHITELIST, null);
        if (s == null) return Collections.emptySet();
        return new HashSet<>(s); // 防御性拷贝
    }

    public static void setWhitelist(Context c, Set<String> pkgs) {
        sp(c).edit().putStringSet(Constants.KEY_WHITELIST, new HashSet<>(pkgs)).apply();
    }
}
