package com.coloros.systemui.common.settings.search;

import android.content.Context;
import com.color.settingslib.provider.ColorSearchIndexableResource;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbsSettingsSearchProxy {
    public abstract Map<String, Boolean> getKeyMap(Context context);

    public abstract ColorSearchIndexableResource getResData(int i);

    public abstract int[] getScreenTitle();

    public abstract String getTargetAction();

    public abstract String getTargetClass();

    public boolean isEnable(Context context) {
        return true;
    }
}
