package com.example.focuslock;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editFocusMin;
    private TextView textStatus;

    private SharedPreferences stateSp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        stateSp = getSharedPreferences(Constants.PREFS_STATE, MODE_PRIVATE);

        editFocusMin = findViewById(R.id.edit_focus_min);
        textStatus = findViewById(R.id.text_status);

        editFocusMin.setText(String.valueOf(Prefs.getDefaultFocusMin(this)));

        android.view.View startBtn = findViewById(R.id.btn_start);

// 按下缩小、松开弹回（更有质感）
        startBtn.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).start();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                    break;
            }
            return false; // 让 click 事件继续触发
        });

        startBtn.setOnClickListener(v -> startFocus());

        findViewById(R.id.btn_whitelist).setOnClickListener(v ->
                startActivity(new Intent(this, WhitelistActivity.class)));
        findViewById(R.id.btn_permissions).setOnClickListener(v ->
                startActivity(new Intent(this, PermissionsActivity.class)));
        findViewById(R.id.btn_stats).setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean active = stateSp.getBoolean(Constants.S_ACTIVE, false);
        boolean paused = stateSp.getBoolean(Constants.S_PAUSED, false);
        long remain = stateSp.getLong(Constants.S_FOCUS_REMAIN, 0);

        if (active) {
            textStatus.setText((paused ? "Paused" : "Running") + " • Remaining " + DateUtils.hhmmss(remain));
            // 如果已在专注，点回 Focus
            findViewById(R.id.btn_start).setEnabled(false);
            findViewById(R.id.btn_start).setAlpha(0.5f);
        } else {
            textStatus.setText("Idle • Ready to start");
            findViewById(R.id.btn_start).setEnabled(true);
            findViewById(R.id.btn_start).setAlpha(1f);
        }
    }

    private void startFocus() {
        String s = editFocusMin.getText().toString().trim();
        if (TextUtils.isEmpty(s)) {
            Toast.makeText(this, "Enter focus minutes", Toast.LENGTH_SHORT).show();
            return;
        }

        int min;
        try {
            min = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid minutes", Toast.LENGTH_SHORT).show();
            return;
        }

        if (min <= 0 || min > 24 * 60) {
            Toast.makeText(this, "Minutes should be 1..1440", Toast.LENGTH_SHORT).show();
            return;
        }

        Prefs.setDefaultFocusMin(this, min);

        // 强烈建议用户先开权限（但不强制）
        if (!PermissionUtils.isFocusAccessibilityEnabled(this)) {
            Toast.makeText(this, "Please enable Accessibility for auto pull-back", Toast.LENGTH_LONG).show();
        }

        FocusCommands.startFocus(this, min * 60L * 1000L);
        startActivity(new Intent(this, FocusActivity.class));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_permissions) {
            startActivity(new Intent(this, PermissionsActivity.class));
            return true;
        } else if (id == R.id.action_whitelist) {
            startActivity(new Intent(this, WhitelistActivity.class));
            return true;
        } else if (id == R.id.action_stats) {
            startActivity(new Intent(this, StatsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
