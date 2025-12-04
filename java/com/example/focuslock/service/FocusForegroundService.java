package com.example.focuslock.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.focuslock.Constants;
import com.example.focuslock.DateUtils;
import com.example.focuslock.FocusActivity;
import com.example.focuslock.FocusCommands;
import com.example.focuslock.Prefs;
import com.example.focuslock.R;
import com.example.focuslock.db.AppDatabase;
import com.example.focuslock.db.SessionEntity;

public class FocusForegroundService extends Service {

    private static final String CHANNEL_ID = "focuslock_channel";
    private static final int NOTIF_ID = 1001;

    private SharedPreferences stateSp;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastTickAt = 0L;

    private Runnable ticker = new Runnable() {
        @Override public void run() {
            tick();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        stateSp = getSharedPreferences(Constants.PREFS_STATE, MODE_PRIVATE);
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String act = intent != null ? intent.getAction() : null;

        if (Constants.ACT_START_FOCUS.equals(act)) {
            long focusMs = intent.getLongExtra(Constants.EXTRA_FOCUS_MS, 0);
            handleStartFocus(focusMs);
        } else if (Constants.ACT_TOGGLE_PAUSE.equals(act)) {
            handleTogglePause();
        } else if (Constants.ACT_END_FOCUS.equals(act)) {
            handleEnd("MANUAL");
        } else if (Constants.ACT_START_ALLOW.equals(act)) {
            String pkg = intent.getStringExtra(Constants.EXTRA_ALLOW_PKG);
            long allowMs = intent.getLongExtra(Constants.EXTRA_ALLOW_MS, 0);
            handleStartAllowance(pkg, allowMs);
        }

        // 确保前台
        startForeground(NOTIF_ID, buildNotification());
        ensureTickerRunning();

        return START_STICKY;
    }

    private void ensureTickerRunning() {
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    private void handleStartFocus(long focusMs) {
        if (focusMs <= 0) return;

        long now = System.currentTimeMillis();

        stateSp.edit()
                .putBoolean(Constants.S_ACTIVE, true)
                .putBoolean(Constants.S_PAUSED, false)
                .putLong(Constants.S_SESSION_START, now)
                .putLong(Constants.S_FOCUS_END_AT, now + focusMs)
                .putLong(Constants.S_FOCUS_REMAIN, focusMs)
                .putBoolean(Constants.S_ALLOW_ACTIVE, false)
                .putString(Constants.S_ALLOW_PKG, "")
                .putLong(Constants.S_ALLOW_END_AT, 0)
                .putLong(Constants.S_ALLOW_REMAIN, 0)
                .putLong(Constants.S_ALLOW_ACCUM, 0)
                .apply();

        lastTickAt = now;

        // 立刻拉起全屏页
        FocusActivity.pullToFront(this);
    }

    private void handleTogglePause() {
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        if (!active) return;

        boolean paused = stateSp.getBoolean(Constants.S_PAUSED, false);
        long now = System.currentTimeMillis();

        if (!paused) {
            // 进入暂停：把剩余时间固化下来，清掉 endAt（避免继续倒计时）
            long remain = computeRemain(Constants.S_FOCUS_END_AT, Constants.S_FOCUS_REMAIN);
            long allowRemain = computeRemain(Constants.S_ALLOW_END_AT, Constants.S_ALLOW_REMAIN);

            stateSp.edit()
                    .putBoolean(Constants.S_PAUSED, true)
                    .putLong(Constants.S_FOCUS_REMAIN, remain)
                    .putLong(Constants.S_FOCUS_END_AT, 0)
                    .putLong(Constants.S_ALLOW_REMAIN, allowRemain)
                    .putLong(Constants.S_ALLOW_END_AT, 0)
                    .apply();
        } else {
            // 恢复：用剩余时间重新计算 endAt
            long remain = stateSp.getLong(Constants.S_FOCUS_REMAIN, 0);
            long allowRemain = stateSp.getLong(Constants.S_ALLOW_REMAIN, 0);

            stateSp.edit()
                    .putBoolean(Constants.S_PAUSED, false)
                    .putLong(Constants.S_FOCUS_END_AT, now + remain)
                    .putLong(Constants.S_ALLOW_END_AT, (stateSp.getBoolean(Constants.S_ALLOW_ACTIVE, false) ? now + allowRemain : 0))
                    .apply();

            lastTickAt = now;
        }

        updateNotification();
    }

    private void handleStartAllowance(String pkg, long allowMs) {
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        boolean paused = stateSp.getBoolean(Constants.S_PAUSED, false);
        if (!active || paused) return;
        if (pkg == null || pkg.trim().isEmpty() || allowMs <= 0) return;

        long now = System.currentTimeMillis();
        stateSp.edit()
                .putBoolean(Constants.S_ALLOW_ACTIVE, true)
                .putString(Constants.S_ALLOW_PKG, pkg)
                .putLong(Constants.S_ALLOW_END_AT, now + allowMs)
                .putLong(Constants.S_ALLOW_REMAIN, allowMs)
                .apply();

        updateNotification();
    }

    private void tick() {
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        if (!active) {
            stopSelfSafely();
            return;
        }

        boolean paused = stateSp.getBoolean(Constants.S_PAUSED, false);
        long now = System.currentTimeMillis();

        if (lastTickAt == 0) lastTickAt = now;
        long delta = Math.max(0, now - lastTickAt);
        lastTickAt = now;

        long focusRemain = paused ? stateSp.getLong(Constants.S_FOCUS_REMAIN, 0)
                : Math.max(0, stateSp.getLong(Constants.S_FOCUS_END_AT, 0) - now);

        boolean allowActive = stateSp.getBoolean(Constants.S_ALLOW_ACTIVE, false);
        long allowRemain = 0;

        if (allowActive) {
            allowRemain = paused ? stateSp.getLong(Constants.S_ALLOW_REMAIN, 0)
                    : Math.max(0, stateSp.getLong(Constants.S_ALLOW_END_AT, 0) - now);

            // 统计 allowance 使用时长（只在非暂停时累计）
            if (!paused) {
                long accum = stateSp.getLong(Constants.S_ALLOW_ACCUM, 0);
                stateSp.edit().putLong(Constants.S_ALLOW_ACCUM, accum + delta).apply();
            }

            if (allowRemain <= 0) {
                // allowance 到时：关闭 allowance 并拉回
                stateSp.edit()
                        .putBoolean(Constants.S_ALLOW_ACTIVE, false)
                        .putString(Constants.S_ALLOW_PKG, "")
                        .putLong(Constants.S_ALLOW_END_AT, 0)
                        .putLong(Constants.S_ALLOW_REMAIN, 0)
                        .apply();
                FocusActivity.pullToFront(this);
            } else {
                stateSp.edit().putLong(Constants.S_ALLOW_REMAIN, allowRemain).apply();
            }
        }

        stateSp.edit().putLong(Constants.S_FOCUS_REMAIN, focusRemain).apply();

        if (focusRemain <= 0) {
            handleEnd("COMPLETE");
            return;
        }

        // 每秒更新通知 & 发广播给 UI
        updateNotification();

        Intent tick = new Intent(Constants.ACT_TICK);
        tick.setPackage(getPackageName());
        sendBroadcast(tick);
    }

    private void handleEnd(String reason) {
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        if (!active) return;

        long now = System.currentTimeMillis();
        long start = stateSp.getLong(Constants.S_SESSION_START, now);
        long planned = (stateSp.getLong(Constants.S_FOCUS_END_AT, 0) > 0)
                ? (stateSp.getLong(Constants.S_FOCUS_END_AT, 0) - start)
                : stateSp.getLong(Constants.S_FOCUS_REMAIN, 0); // fallback

        // 实际专注时长：用(当前时间-开始)减去累计暂停时间很复杂；这里采用“planned - remaining”
        long remain = stateSp.getLong(Constants.S_FOCUS_REMAIN, 0);
        long actual = Math.max(0, planned - remain);

        long allowAccum = stateSp.getLong(Constants.S_ALLOW_ACCUM, 0);
        String dayKey = DateUtils.dayKey(start);

        // 写入 Room（异步）
        AppDatabase.dbExecutor.execute(() -> {
            AppDatabase db = AppDatabase.get(getApplicationContext());
            db.sessionDao().insert(new SessionEntity(dayKey, start, now, planned, actual, allowAccum, reason));
        });

        // 清状态
        stateSp.edit().clear().apply();

        stopSelfSafely();
    }

    private long computeRemain(String endKey, String remainKey) {
        long endAt = stateSp.getLong(endKey, 0);
        if (endAt > 0) return Math.max(0, endAt - System.currentTimeMillis());
        return Math.max(0, stateSp.getLong(remainKey, 0));
    }

    private void stopSelfSafely() {
        handler.removeCallbacks(ticker);
        stopForeground(true);
        stopSelf();
    }

    private void createChannel() {
        NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
        );
        ch.setDescription(getString(R.string.notif_channel_desc));
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.createNotificationChannel(ch);
    }

    private void updateNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.notify(NOTIF_ID, buildNotification());
    }

    private Notification buildNotification() {
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        boolean paused = stateSp.getBoolean(Constants.S_PAUSED, false);

        long focusRemain = stateSp.getLong(Constants.S_FOCUS_REMAIN, 0);

        boolean allowActive = stateSp.getBoolean(Constants.S_ALLOW_ACTIVE, false);
        long allowRemain = stateSp.getLong(Constants.S_ALLOW_REMAIN, 0);

        String title = active ? "FocusLock" : "FocusLock (idle)";
        String text = paused
                ? "Paused • Remaining " + DateUtils.hhmmss(focusRemain)
                : "Remaining " + DateUtils.hhmmss(focusRemain);

        if (allowActive) {
            text += " • Allow " + DateUtils.mmss(allowRemain);
        }

        // 点击通知回到 FocusActivity
        PendingIntent contentPi = PendingIntent.getActivity(
                this, 1,
                new Intent(this, FocusActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        PendingIntent pausePi = PendingIntent.getService(
                this, 2,
                new Intent(this, FocusForegroundService.class).setAction(Constants.ACT_TOGGLE_PAUSE),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        PendingIntent endPi = PendingIntent.getService(
                this, 3,
                new Intent(this, FocusForegroundService.class).setAction(Constants.ACT_END_FOCUS),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(active)
                .setContentIntent(contentPi)
                .addAction(0, paused ? "Resume" : "Pause", pausePi)
                .addAction(0, "End", endPi)
                .build();
    }

    @Nullable @Override
    public IBinder onBind(Intent intent) { return null; }
}
