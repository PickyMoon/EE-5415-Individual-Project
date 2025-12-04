package com.example.focuslock;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.focuslock.ui.AppInfo;
import com.example.focuslock.ui.AppListAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/**
 * 白名单管理：
 * - 列出所有 launcher 应用（可启动的 app）
 * - 勾选加入白名单（保存在 SharedPreferences）
 * - 设置 allowance 默认分钟（保存在 SharedPreferences）
 */
public class WhitelistActivity extends AppCompatActivity {

    private EditText editAllowMin;
    private TextView textSelected;
    private AppListAdapter adapter;

    private final Set<String> selectedPkgs = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_whitelist);

        editAllowMin = findViewById(R.id.edit_allow_min);
        textSelected = findViewById(R.id.text_selected);

        // 初始化：读取已保存白名单
        selectedPkgs.clear();
        selectedPkgs.addAll(Prefs.getWhitelist(this));

        // allowance 默认分钟
        editAllowMin.setText(String.valueOf(Prefs.getDefaultAllowMin(this)));

        // Recycler
        RecyclerView rv = findViewById(R.id.rv_apps);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<AppInfo> apps = loadLauncherApps();
        adapter = new AppListAdapter(apps, selectedPkgs, this::updateSelectedCount);
        rv.setAdapter(adapter);

        updateSelectedCount();

        findViewById(R.id.btn_save_whitelist).setOnClickListener(v -> saveAndFinish());
        findViewById(R.id.btn_back_whitelist).setOnClickListener(v -> finish());
    }

    private void updateSelectedCount() {
        textSelected.setText("Selected: " + selectedPkgs.size());
    }

    private void saveAndFinish() {
        // 保存 allowance 分钟
        String s = editAllowMin.getText().toString().trim();
        if (TextUtils.isEmpty(s)) {
            Toast.makeText(this, "Enter allowance minutes", Toast.LENGTH_SHORT).show();
            return;
        }

        int min;
        try {
            min = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid minutes", Toast.LENGTH_SHORT).show();
            return;
        }

        if (min <= 0 || min > 120) {
            Toast.makeText(this, "Allowance minutes should be 1..120", Toast.LENGTH_SHORT).show();
            return;
        }

        Prefs.setDefaultAllowMin(this, min);
        Prefs.setWhitelist(this, selectedPkgs);

        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    /**
     * 获取所有 launcher app（可启动）
     */
    private List<AppInfo> loadLauncherApps() {
        PackageManager pm = getPackageManager();

        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolves = pm.queryIntentActivities(intent, 0);

        // 用 LinkedHashMap 去重（同一个包可能多个入口）
        LinkedHashMap<String, AppInfo> map = new LinkedHashMap<>();
        for (ResolveInfo ri : resolves) {
            String pkg = ri.activityInfo.packageName;
            if (pkg == null) continue;
            if (pkg.equals(getPackageName())) continue; // 不把自己放进去

            if (!map.containsKey(pkg)) {
                CharSequence labelCs = ri.loadLabel(pm);
                String label = (labelCs == null) ? pkg : labelCs.toString();
                map.put(pkg, new AppInfo(pkg, label, ri.loadIcon(pm)));
            }
        }

        ArrayList<AppInfo> out = new ArrayList<>(map.values());
        Collections.sort(out, Comparator.comparing(a -> a.label.toLowerCase()));
        return out;
    }
}
