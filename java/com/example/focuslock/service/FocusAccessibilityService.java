package com.example.focuslock.service;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

import com.example.focuslock.Constants;
import com.example.focuslock.FocusActivity;

import java.util.HashSet;
import java.util.Set;

public class FocusAccessibilityService extends AccessibilityService {

    private SharedPreferences stateSp;
    private long lastPullAt = 0;

    // 一些系统界面包名（避免死循环）
    private final Set<String> systemAllow = new HashSet<>();

    @Override
    public void onCreate() {
        super.onCreate();
        stateSp = getSharedPreferences(Constants.PREFS_STATE, MODE_PRIVATE);
        systemAllow.add("com.android.systemui");
        systemAllow.add("com.android.settings");
        systemAllow.add("com.google.android.permissioncontroller");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;

        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        if (!active) return;

        String pkg = String.valueOf(event.getPackageName());
        String myPkg = getPackageName();

        if (systemAllow.contains(pkg) || pkg.equals(myPkg)) return;

        boolean paused = stateSp.getBoolean(Constants.S_PAUSED, false);
        if (paused) return;

        boolean allowActive = stateSp.getBoolean(Constants.S_ALLOW_ACTIVE, false);
        String allowPkg = stateSp.getString(Constants.S_ALLOW_PKG, "");

        // 允许：当前 allowance 包 + 我们自己 + 系统界面
        if (allowActive && pkg.equals(allowPkg)) return;

        // 非允许包：拉回 FocusActivity（做节流）
        long now = SystemClock.elapsedRealtime();
        if (now - lastPullAt < 500) return;
        lastPullAt = now;

        FocusActivity.pullToFront(this);
    }

    @Override
    public void onInterrupt() {
        // no-op
    }
}
