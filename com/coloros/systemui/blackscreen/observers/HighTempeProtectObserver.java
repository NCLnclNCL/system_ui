package com.coloros.systemui.blackscreen.observers;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.blackscreen.controller.BlackScreenController;
import com.coloros.systemui.blackscreen.utils.BlackScreenSettingsValueProxy;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class HighTempeProtectObserver extends AbstractObserver {
    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return BlackScreenSettingsValueProxy.KEY_HIGH_TEMPE_PROTECT;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    public void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null || BlackScreenSettingsValueProxy.getHighTempProtectState(this.mWeakCtx.get()) != 1) {
            return;
        }
        BlackScreenController.getInstance().stopBlackScreenMode();
    }
}
