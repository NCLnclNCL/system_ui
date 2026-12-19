package com.android.systemui.statusbar.policy;

import com.android.systemui.Dumpable;
import com.coloros.systemui.qs.IColorBaseHotspotController;

/* JADX INFO: loaded from: classes2.dex */
public interface HotspotController extends IColorBaseHotspotController, Dumpable {

    public interface Callback {
        void onHotspotChanged(boolean z, int i);
    }

    int getNumConnectedDevices();

    boolean isHotspotEnabled();

    boolean isHotspotSupported();

    boolean isHotspotTransient();

    void setHotspotEnabled(boolean z);
}
