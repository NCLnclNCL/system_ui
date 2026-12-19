package com.coloros.commons.app;

import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;

/* JADX INFO: loaded from: classes2.dex */
public class AppInfo {
    private ApplicationInfo appInfo;
    private CharSequence appName;
    private Bitmap icon;
    private CharSequence packageName;
    private int versionCode;
    private String versionName;

    public CharSequence getPackageName() {
        return this.packageName;
    }

    public void setPackageName(CharSequence charSequence) {
        this.packageName = charSequence;
    }

    public CharSequence getAppName() {
        return this.appName;
    }

    public void setAppName(CharSequence charSequence) {
        this.appName = charSequence;
    }

    public Bitmap getIcon() {
        return this.icon;
    }

    public void setIcon(Bitmap bitmap) {
        this.icon = bitmap;
    }

    public String getVersionName() {
        return this.versionName;
    }

    public void setVersionName(String str) {
        this.versionName = str;
    }

    public ApplicationInfo getApplicationInfo() {
        return this.appInfo;
    }

    public void setApplicationInfo(ApplicationInfo applicationInfo) {
        this.appInfo = applicationInfo;
    }

    public int getVersionCode() {
        return this.versionCode;
    }

    public void setVersionCode(int i) {
        this.versionCode = i;
    }
}
