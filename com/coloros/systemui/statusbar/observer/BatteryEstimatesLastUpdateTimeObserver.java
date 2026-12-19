package com.coloros.systemui.statusbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryEstimatesLastUpdateTimeObserver extends AbstractObserver {
    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return "battery_estimates_last_update_time";
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getGlobalUri(this.mKey);
    }
}
