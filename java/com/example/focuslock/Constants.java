package com.example.focuslock;

public final class Constants {
    private Constants() {}

    public static final String PREFS = "focuslock_prefs";
    public static final String PREFS_STATE = "focuslock_state";

    public static final String KEY_WHITELIST = "whitelist_set";
    public static final String KEY_DEFAULT_FOCUS_MIN = "default_focus_min";
    public static final String KEY_DEFAULT_ALLOW_MIN = "default_allow_min";

    // runtime state (SharedPreferences)
    public static final String S_ACTIVE = "active";
    public static final String S_PAUSED = "paused";
    public static final String S_FOCUS_END_AT = "focus_end_at"; // wall millis
    public static final String S_FOCUS_REMAIN = "focus_remain"; // millis
    public static final String S_SESSION_START = "session_start"; // wall millis

    public static final String S_ALLOW_ACTIVE = "allow_active";
    public static final String S_ALLOW_PKG = "allow_pkg";
    public static final String S_ALLOW_END_AT = "allow_end_at"; // wall millis
    public static final String S_ALLOW_REMAIN = "allow_remain"; // millis
    public static final String S_ALLOW_ACCUM = "allow_accum"; // millis accumulated

    // service actions
    public static final String ACT_START_FOCUS = "com.example.focuslock.ACT_START_FOCUS";
    public static final String ACT_TOGGLE_PAUSE = "com.example.focuslock.ACT_TOGGLE_PAUSE";
    public static final String ACT_END_FOCUS = "com.example.focuslock.ACT_END_FOCUS";
    public static final String ACT_START_ALLOW = "com.example.focuslock.ACT_START_ALLOW";

    public static final String EXTRA_FOCUS_MS = "extra_focus_ms";
    public static final String EXTRA_ALLOW_MS = "extra_allow_ms";
    public static final String EXTRA_ALLOW_PKG = "extra_allow_pkg";

    // UI broadcast
    public static final String ACT_TICK = "com.example.focuslock.ACT_TICK";
}
