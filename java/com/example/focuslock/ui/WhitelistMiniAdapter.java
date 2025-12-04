package com.example.focuslock.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.focuslock.R;

import java.util.List;

/**
 * FocusActivity 底部的小“白名单快捷入口”
 */
public class WhitelistMiniAdapter extends RecyclerView.Adapter<WhitelistMiniAdapter.VH> {

    public interface OnPick {
        void onPick(AppInfo info);
    }

    private final List<AppInfo> data;
    private final OnPick onPick;

    public WhitelistMiniAdapter(List<AppInfo> data, OnPick onPick) {
        this.data = data;
        this.onPick = onPick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_mini, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AppInfo a = data.get(position);
        h.text.setText(a.label);
        h.itemView.setOnClickListener(v -> {
            if (onPick != null) onPick.onPick(a);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView text;
        VH(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.text_mini);
        }
    }
}
