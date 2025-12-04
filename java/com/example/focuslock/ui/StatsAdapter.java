package com.example.focuslock.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.focuslock.DateUtils;
import com.example.focuslock.R;
import com.example.focuslock.db.SessionEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 会话历史列表
 */
public class StatsAdapter extends RecyclerView.Adapter<StatsAdapter.VH> {

    private final List<SessionEntity> data;

    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public StatsAdapter(List<SessionEntity> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stat, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        SessionEntity s = data.get(position);

        String start = timeFmt.format(new Date(s.startAt));
        String end = timeFmt.format(new Date(s.endAt));

        h.textDay.setText(s.dayKey);
        h.textTime.setText(start + " - " + end);

        h.textFocus.setText("Focus: " + DateUtils.hhmmss(s.actualFocusMillis));
        h.textAllow.setText("Allowance: " + DateUtils.hhmmss(s.allowanceMillis));
        h.textReason.setText("End: " + s.endReason);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView textDay, textTime, textFocus, textAllow, textReason;
        VH(@NonNull View itemView) {
            super(itemView);
            textDay = itemView.findViewById(R.id.text_day);
            textTime = itemView.findViewById(R.id.text_time);
            textFocus = itemView.findViewById(R.id.text_focus);
            textAllow = itemView.findViewById(R.id.text_allow);
            textReason = itemView.findViewById(R.id.text_reason);
        }
    }
}
