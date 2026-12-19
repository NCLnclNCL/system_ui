package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeSideGestureBackVibrateObserver extends AbstractObserver {
    private static volatile SwipeSideGestureBackVibrateObserver sInstance;
    private int mSwipeSideGestureBackVibrate;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_SWIPE_SIDE_GESTURE_BACK_VIBRATE_ENABLE;
    }

    public static SwipeSideGestureBackVibrateObserver getInstance() {
        if (sInstance == null) {
            synchronized (SwipeSideGestureBackVibrateObserver.class) {
                if (sInstance == null) {
                    sInstance = new SwipeSideGestureBackVibrateObserver();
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
        this.mSwipeSideGestureBackVibrate = NavBarSettingsValueProxy.getSwipeSideEnableBackVibrate(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mSwipeSideGestureBackVibrate = NavBarSettingsValueProxy.getSwipeSideEnableBackVibrate(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getSwipeSideGestureSwitchApp() {
        return this.mSwipeSideGestureBackVibrate;
    }
}
