package com.android.systemui.assist;

import android.provider.DeviceConfig;
import androidx.annotation.Nullable;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes2.dex */
class PhenotypeHelper {
    PhenotypeHelper() {
    }

    long getLong(String str, long j) {
        return DeviceConfig.getLong("systemui", str, j);
    }

    int getInt(String str, int i) {
        return DeviceConfig.getInt("systemui", str, i);
    }

    @Nullable
    String getString(String str, @Nullable String str2) {
        return DeviceConfig.getString("systemui", str, str2);
    }

    boolean getBoolean(String str, boolean z) {
        return DeviceConfig.getBoolean("systemui", str, z);
    }

    void addOnPropertiesChangedListener(Executor executor, DeviceConfig.OnPropertiesChangedListener onPropertiesChangedListener) {
        DeviceConfig.addOnPropertiesChangedListener("systemui", executor, onPropertiesChangedListener);
    }
}
