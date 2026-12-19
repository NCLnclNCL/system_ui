package com.color.settingslib.provider;

import android.content.Context;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSearchIndexableResource extends ColorSearchIndexableData {
    public int xmlResId;

    public ColorSearchIndexableResource(int i, int i2, String str, int i3) {
        this.rank = i;
        this.xmlResId = i2;
        this.className = str;
        this.iconResId = i3;
    }

    public ColorSearchIndexableResource(Context context) {
        super(context);
    }

    @Override // com.color.settingslib.provider.ColorSearchIndexableData
    public String toString() {
        return "SearchIndexableResource[" + super.toString() + ", xmlResId: " + this.xmlResId + NavigationBarInflaterView.SIZE_MOD_END;
    }
}
