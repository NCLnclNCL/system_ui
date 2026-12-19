package com.coloros.systemui.notification.envelope.settings;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeAutoOpenObserver extends AbstractObserver {
    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return EnvelopeSettingsValueProxy.KEY_ENVELOPE_AUTO_OPEN_ENABLE;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }
}
