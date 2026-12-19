package com.color.settingslib.provider;

import android.content.Context;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ColorSearchIndexableData {
    public String className;
    public Context context;
    public boolean enabled;
    public int iconResId;
    public String intentAction;
    public String intentTargetClass;
    public String intentTargetPackage;
    public String key;
    public Locale locale;
    public String packageName;
    public int rank;
    public int userId;

    public ColorSearchIndexableData() {
        this.userId = -1;
        this.locale = Locale.getDefault();
        this.enabled = true;
    }

    public ColorSearchIndexableData(Context context) {
        this();
        this.context = context;
    }

    public String toString() {
        return "SearchIndexableData[context: " + this.context + ", locale: " + this.locale + ", enabled: " + this.enabled + ", rank: " + this.rank + ", key: " + this.key + ", userId: " + this.userId + ", className: " + this.className + ", packageName: " + this.packageName + ", iconResId: " + this.iconResId + ", intentAction: " + this.intentAction + ", intentTargetPackage: " + this.intentTargetPackage + ", intentTargetClass: " + this.intentTargetClass + NavigationBarInflaterView.SIZE_MOD_END;
    }
}
