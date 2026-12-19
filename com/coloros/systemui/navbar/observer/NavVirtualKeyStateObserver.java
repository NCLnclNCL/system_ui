package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class NavVirtualKeyStateObserver extends AbstractObserver {
    private static volatile NavVirtualKeyStateObserver sInstance;
    private int mNavVirtualKeyState;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_NAV_BAR_HIDE_STATE;
    }

    public static NavVirtualKeyStateObserver getInstance() {
        if (sInstance == null) {
            synchronized (NavVirtualKeyStateObserver.class) {
                if (sInstance == null) {
                    sInstance = new NavVirtualKeyStateObserver();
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
        this.mNavVirtualKeyState = NavBarSettingsValueProxy.getNavBarHideState(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mNavVirtualKeyState = NavBarSettingsValueProxy.getNavBarHideState(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getNavVirtualKeyState() {
        return this.mNavVirtualKeyState;
    }
}
