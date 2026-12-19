package com.coloros.systemui.navbar.regionsampling;

import android.graphics.Rect;

/* JADX INFO: loaded from: classes2.dex */
public interface RegionSamplingPolicy {
    Rect getNavBarRect(int i);

    boolean shouldSamplingInOpaqueMode();

    void updateIcon(boolean z);
}
