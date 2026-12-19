package com.android.systemui.power;

import com.android.settingslib.fuelgauge.Estimate;

/* JADX INFO: loaded from: classes2.dex */
public interface EnhancedEstimates {
    Estimate getEstimate();

    boolean getLowWarningEnabled();

    long getLowWarningThreshold();

    long getSevereWarningThreshold();

    boolean isHybridNotificationEnabled();
}
