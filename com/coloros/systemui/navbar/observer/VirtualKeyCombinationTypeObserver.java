package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class VirtualKeyCombinationTypeObserver extends AbstractObserver {
    private static volatile VirtualKeyCombinationTypeObserver sInstance;
    private int mVirtualKeyCombinationType;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_VIRTUAL_KEY_COMBINATION_TYPE;
    }

    public static VirtualKeyCombinationTypeObserver getInstance() {
        if (sInstance == null) {
            synchronized (VirtualKeyCombinationTypeObserver.class) {
                if (sInstance == null) {
                    sInstance = new VirtualKeyCombinationTypeObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onRegister(Context context) {
        super.onRegister(context);
        this.mVirtualKeyCombinationType = NavBarSettingsValueProxy.getVirtualKeyCombinationType(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mVirtualKeyCombinationType = NavBarSettingsValueProxy.getVirtualKeyCombinationType(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getVirtualKeyCombinationType() {
        return this.mVirtualKeyCombinationType;
    }
}
