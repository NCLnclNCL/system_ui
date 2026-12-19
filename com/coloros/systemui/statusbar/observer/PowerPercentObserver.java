package com.coloros.systemui.statusbar.observer;

import android.content.Context;
import android.net.Uri;
import com.color.compat.provider.ColorSettings;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class PowerPercentObserver extends AbstractObserver {
    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return ColorSettings.System.DISPLAY_POWER_PERCENT;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSystemUri(this.mKey);
    }
}
