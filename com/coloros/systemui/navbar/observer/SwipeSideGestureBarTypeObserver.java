package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeSideGestureBarTypeObserver extends AbstractObserver {
    private static volatile SwipeSideGestureBarTypeObserver sInstance;
    private int mSwipeSideGestureBarType;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_SWIPE_SIDE_GESTURE_BAR_TYPE;
    }

    public static SwipeSideGestureBarTypeObserver getInstance() {
        if (sInstance == null) {
            synchronized (SwipeSideGestureBarTypeObserver.class) {
                if (sInstance == null) {
                    sInstance = new SwipeSideGestureBarTypeObserver();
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
        this.mSwipeSideGestureBarType = NavBarSettingsValueProxy.getSwipeSideGestureBarType(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mSwipeSideGestureBarType = NavBarSettingsValueProxy.getSwipeSideGestureBarType(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getSwipeSideGestureBarType() {
        return this.mSwipeSideGestureBarType;
    }
}
