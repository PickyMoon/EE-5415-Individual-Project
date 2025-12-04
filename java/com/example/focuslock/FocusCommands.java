package com.example.focuslock;

import android.content.Context;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import com.example.focuslock.service.FocusForegroundService;

public class FocusCommands {

    public static void startFocus(Context c, long focusMillis) {
        Intent i = new Intent(c, FocusForegroundService.class);
        i.setAction(Constants.ACT_START_FOCUS);
        i.putExtra(Constants.EXTRA_FOCUS_MS, focusMillis);
        ContextCompat.startForegroundService(c, i);
    }

    public static void togglePause(Context c) {
        Intent i = new Intent(c, FocusForegroundService.class);
        i.setAction(Constants.ACT_TOGGLE_PAUSE);
        ContextCompat.startForegroundService(c, i);
    }

    public static void endFocus(Context c) {
        Intent i = new Intent(c, FocusForegroundService.class);
        i.setAction(Constants.ACT_END_FOCUS);
        ContextCompat.startForegroundService(c, i);
    }

    public static void startAllowance(Context c, String pkg, long allowMillis) {
        Intent i = new Intent(c, FocusForegroundService.class);
        i.setAction(Constants.ACT_START_ALLOW);
        i.putExtra(Constants.EXTRA_ALLOW_PKG, pkg);
        i.putExtra(Constants.EXTRA_ALLOW_MS, allowMillis);
        ContextCompat.startForegroundService(c, i);
    }
}
