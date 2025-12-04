package com.example.focuslock;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 权限健康检查页：
 * - Usage Access（可选）
 * - Accessibility（强烈建议：实现拉回）
 * - Notifications（服务通知）
 * - Ignore Battery Optimizations（建议）
 */
public class PermissionsActivity extends AppCompatActivity {

    private TextView textUsage;
    private TextView textAcc;
    private TextView textNotif;
    private TextView textBattery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_permissions);

        textUsage = findViewById(R.id.text_usage_status);
        textAcc = findViewById(R.id.text_acc_status);
        textNotif = findViewById(R.id.text_notif_status);
        textBattery = findViewById(R.id.text_battery_status);

        findViewById(R.id.btn_back_permissions).setOnClickListener(v -> finish());

        findViewById(R.id.btn_usage_settings).setOnClickListener(v ->
                startActivity(PermissionUtils.usageAccessSettingsIntent()));

        findViewById(R.id.btn_acc_settings).setOnClickListener(v ->
                startActivity(PermissionUtils.accessibilitySettingsIntent()));

        findViewById(R.id.btn_battery_settings).setOnClickListener(v ->
                startActivity(PermissionUtils.batteryOptimizationIntent(this)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatuses();
    }

    private void refreshStatuses() {
        boolean usage = PermissionUtils.hasUsageAccess(this);
        boolean acc = PermissionUtils.isFocusAccessibilityEnabled(this);
        boolean notif = PermissionUtils.areNotificationsEnabled(this);
        boolean battery = PermissionUtils.isIgnoringBatteryOptimizations(this);

        textUsage.setText(usage ? "Granted" : "Not granted");
        textAcc.setText(acc ? "Enabled" : "Disabled");
        textNotif.setText(notif ? "Enabled" : "Disabled");
        textBattery.setText(battery ? "Ignoring optimizations" : "Not ignoring (may stop in background)");
    }
}
