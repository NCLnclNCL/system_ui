package com.color.support.widget.popupwindow;

import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes2.dex */
public class PopupListItem {
    private Drawable icon;
    private int iconId;
    private boolean isEnable;
    private String title;

    public PopupListItem(int i, String str, boolean z) {
        this.iconId = i;
        this.title = str;
        this.isEnable = z;
    }

    public PopupListItem(String str, boolean z) {
        this((Drawable) null, str, z);
    }

    public PopupListItem(Drawable drawable, String str, boolean z) {
        this.icon = drawable;
        this.title = str;
        this.isEnable = z;
    }

    public int getIconId() {
        return this.iconId;
    }

    public void setIconId(int i) {
        this.iconId = i;
    }

    public Drawable getIcon() {
        return this.icon;
    }

    public void setIcon(Drawable drawable) {
        this.icon = drawable;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String str) {
        this.title = str;
    }

    public boolean isEnable() {
        return this.isEnable;
    }

    public void setEnable(boolean z) {
        this.isEnable = z;
    }
}
