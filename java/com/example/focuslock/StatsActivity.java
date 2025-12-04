package com.example.focuslock;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.focuslock.db.AppDatabase;
import com.example.focuslock.db.SessionEntity;
import com.example.focuslock.ui.StatsAdapter;

import java.util.ArrayList;
import java.util.List;

public class StatsActivity extends AppCompatActivity {

    private TextView textToday;
    private TextView textWeek;
    private TextView textWeekAllow;

    private StatsAdapter adapter;
    private final List<SessionEntity> items = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        db = AppDatabase.get(getApplicationContext());

        textToday = findViewById(R.id.text_today_focus);
        textWeek = findViewById(R.id.text_week_focus);
        textWeekAllow = findViewById(R.id.text_week_allow);

        findViewById(R.id.btn_back_stats).setOnClickListener(v -> finish());
        findViewById(R.id.btn_clear_stats).setOnClickListener(v -> confirmClear());

        RecyclerView rv = findViewById(R.id.rv_stats);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StatsAdapter(items);
        rv.setAdapter(adapter);

        reload();
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("Clear report data?")
                .setMessage("This will delete all session history stored locally.")
                .setPositiveButton("Clear", (d, w) -> {
                    AppDatabase.dbExecutor.execute(() -> {
                        db.sessionDao().deleteAll();
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Cleared", Toast.LENGTH_SHORT).show();
                            reload();
                        });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void reload() {
        final String todayKey = DateUtils.dayKey(System.currentTimeMillis());
        final String[] week = DateUtils.lastNDaysRange(7); // 近 7 天
        final String start = week[0];
        final String end = week[1];

        AppDatabase.dbExecutor.execute(() -> {
            List<SessionEntity> all = db.sessionDao().getAllDesc();
            List<SessionEntity> weekList = db.sessionDao().getBetweenDays(start, end);

            long todayFocusTmp = 0;
            long weekFocusTmp = 0;
            long weekAllowTmp = 0;

            for (SessionEntity s : weekList) {
                weekFocusTmp += s.actualFocusMillis;
                weekAllowTmp += s.allowanceMillis;
                if (todayKey.equals(s.dayKey)) {
                    todayFocusTmp += s.actualFocusMillis;
                }
            }

            // ✅ 关键：把要给 UI 用的数据放进 final
            final long todayFocus = todayFocusTmp;
            final long weekFocus = weekFocusTmp;
            final long weekAllow = weekAllowTmp;

            runOnUiThread(() -> {
                textToday.setText(DateUtils.hhmmss(todayFocus));
                textWeek.setText(DateUtils.hhmmss(weekFocus));
                textWeekAllow.setText(DateUtils.hhmmss(weekAllow));

                items.clear();
                items.addAll(all);
                adapter.notifyDataSetChanged();
            });
        });
    }
}
