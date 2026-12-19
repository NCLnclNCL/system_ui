package com.coloros.systemui.statusbar.observer;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.statusbar.utils.StatusBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationPromptModeObserver extends AbstractObserver {
    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return StatusBarSettingsValueProxy.KEY_NOTIFICATION_PROMPT_MODE;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Handler getHandler() {
        return new Handler();
    }
}
