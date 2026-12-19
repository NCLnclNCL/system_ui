package com.coloros.systemui.notification.danmaku.settings;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class DanmakuBgObserver extends AbstractObserver {
    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return DanmakuSettingsValueProxy.KEY_BARRAGE_BACKGROUND_SWITCH;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }
}
