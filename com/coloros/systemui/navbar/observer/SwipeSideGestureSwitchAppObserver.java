package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeSideGestureSwitchAppObserver extends AbstractObserver {
    private static volatile SwipeSideGestureSwitchAppObserver sInstance;
    private int mSwipeSideGestureSwitchApp;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE;
    }

    public static SwipeSideGestureSwitchAppObserver getInstance() {
        if (sInstance == null) {
            synchronized (SwipeSideGestureSwitchAppObserver.class) {
                if (sInstance == null) {
                    sInstance = new SwipeSideGestureSwitchAppObserver();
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
        this.mSwipeSideGestureSwitchApp = NavBarSettingsValueProxy.getSwipeSideEnableSwitchApp(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mSwipeSideGestureSwitchApp = NavBarSettingsValueProxy.getSwipeSideEnableSwitchApp(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getSwipeSideGestureSwitchApp() {
        return this.mSwipeSideGestureSwitchApp;
    }
}
