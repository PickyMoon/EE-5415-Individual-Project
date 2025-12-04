package com.example.focuslock.ui;

import android.graphics.drawable.Drawable;

/**
 * 一个可启动 app 的展示模型（用于白名单）
 */
public class AppInfo {
    public final String packageName;
    public final String label;
    public final Drawable icon; // 可为空

    public AppInfo(String packageName, String label) {
        this(packageName, label, null);
    }

    public AppInfo(String packageName, String label, Drawable icon) {
        this.packageName = packageName;
        this.label = label;
        this.icon = icon;
    }
}
