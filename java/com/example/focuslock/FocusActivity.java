package com.example.focuslock;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.focuslock.ui.AppInfo;
import com.example.focuslock.ui.WhitelistMiniAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FocusActivity extends AppCompatActivity {

    private SharedPreferences stateSp;

    private TextView textCountdown;
    private TextView textSub;
    private TextView btnPause;
    private TextView btnEnd;

    private final android.content.BroadcastReceiver tickReceiver = new android.content.BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            refreshUi();
        }
    };

    public static void pullToFront(Context c) {
        Intent i = new Intent(c, FocusActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        c.startActivity(i);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus);

        stateSp = getSharedPreferences(Constants.PREFS_STATE, MODE_PRIVATE);

        textCountdown = findViewById(R.id.text_countdown);
        textSub = findViewById(R.id.text_sub);
        btnPause = findViewById(R.id.btn_pause);
        btnEnd = findViewById(R.id.btn_end);

        btnPause.setOnClickListener(v -> FocusCommands.togglePause(this));

        // 长按结束 + 二次确认
        btnEnd.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("End session?")
                    .setMessage("This will stop Focus Mode.")
                    .setPositiveButton("End", (d, w) -> {
                        FocusCommands.endFocus(this);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        // 白名单快速入口
        RecyclerView rv = findViewById(R.id.rv_whitelist_mini);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        WhitelistMiniAdapter adapter = new WhitelistMiniAdapter(loadMiniList(), info -> {
            // 启动 allowance + 跳转到目标 app
            int allowMin = Prefs.getDefaultAllowMin(this);
            FocusCommands.startAllowance(this, info.packageName, allowMin * 60L * 1000L);

            Intent launch = getPackageManager().getLaunchIntentForPackage(info.packageName);
            if (launch != null) startActivity(launch);
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btn_whitelist_manage).setOnClickListener(v ->
                startActivity(new Intent(this, WhitelistActivity.class)));

        refreshUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // 动态注册 tick（target 33+ 需要 flags；这里用 ContextCompat）
        ContextCompat.registerReceiver(this, tickReceiver,
                new IntentFilter(Constants.ACT_TICK),
                ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(tickReceiver);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        if (!active) finish();
    }

    private void refreshUi() {
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        if (!active) {
            finish();
            return;
        }

        boolean paused = stateSp.getBoolean(Constants.S_PAUSED, false);
        long focusRemain = stateSp.getLong(Constants.S_FOCUS_REMAIN, 0);

        boolean allowActive = stateSp.getBoolean(Constants.S_ALLOW_ACTIVE, false);
        long allowRemain = stateSp.getLong(Constants.S_ALLOW_REMAIN, 0);

        textCountdown.setText(DateUtils.hhmmss(focusRemain));
        btnPause.setText(paused ? getString(R.string.resume) : getString(R.string.pause));

        if (paused) {
            textSub.setText("Paused • Stay here to keep focus");
        } else if (allowActive) {
            textSub.setText("Allowance: " + DateUtils.mmss(allowRemain) + " • Use whitelisted app then you’ll be pulled back");
        } else {
            textSub.setText("Focus running • Leaving to other apps will pull you back");
        }
    }

    private List<AppInfo> loadMiniList() {
        Set<String> wl = Prefs.getWhitelist(this);
        List<AppInfo> out = new ArrayList<>();
        for (String pkg : wl) {
            CharSequence label;
            try {
                label = getPackageManager().getApplicationLabel(
                        getPackageManager().getApplicationInfo(pkg, 0));
            } catch (Exception e) {
                label = pkg;
            }
            out.add(new AppInfo(pkg, String.valueOf(label)));
        }
        return out;
    }
}
