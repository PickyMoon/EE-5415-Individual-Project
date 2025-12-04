package com.example.focuslock.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.focuslock.R;

import java.util.List;
import java.util.Set;

/**
 * 白名单列表适配器：显示 icon / label / package，并可勾选
 */
public class AppListAdapter extends RecyclerView.Adapter<AppListAdapter.VH> {

    public interface OnSelectionChanged {
        void onChanged();
    }

    private final List<AppInfo> data;
    private final Set<String> selected;
    private final OnSelectionChanged cb;

    public AppListAdapter(List<AppInfo> data, Set<String> selected, OnSelectionChanged cb) {
        this.data = data;
        this.selected = selected;
        this.cb = cb;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AppInfo a = data.get(position);

        h.textLabel.setText(a.label);
        h.textPkg.setText(a.packageName);

        if (a.icon != null) h.icon.setImageDrawable(a.icon);
        else h.icon.setImageResource(android.R.drawable.sym_def_app_icon);

        boolean checked = selected.contains(a.packageName);
        h.check.setChecked(checked);

        // 整行点击 = 切换勾选
        View.OnClickListener toggle = v -> {
            boolean now = !h.check.isChecked();
            h.check.setChecked(now);

            if (now) selected.add(a.packageName);
            else selected.remove(a.packageName);

            if (cb != null) cb.onChanged();
        };

        h.itemView.setOnClickListener(toggle);
        h.check.setOnClickListener(v -> {
            boolean now = h.check.isChecked();
            if (now) selected.add(a.packageName);
            else selected.remove(a.packageName);
            if (cb != null) cb.onChanged();
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView textLabel;
        TextView textPkg;
        CheckBox check;

        VH(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.img_icon);
            textLabel = itemView.findViewById(R.id.text_label);
            textPkg = itemView.findViewById(R.id.text_pkg);
            check = itemView.findViewById(R.id.cb_select);
        }
    }
}
