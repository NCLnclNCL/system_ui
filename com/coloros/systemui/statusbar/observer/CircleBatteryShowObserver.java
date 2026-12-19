package com.coloros.systemui.statusbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class CircleBatteryShowObserver extends AbstractObserver {
    public static final String KEY_DISPLAY_RING_POWER = "display_ring_power_switch";

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return KEY_DISPLAY_RING_POWER;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSystemUri(this.mKey);
    }
}
