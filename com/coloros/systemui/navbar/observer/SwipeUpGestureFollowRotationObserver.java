package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeUpGestureFollowRotationObserver extends AbstractObserver {
    private static volatile SwipeUpGestureFollowRotationObserver sInstance;
    private int mSwipeUpGestureFollowRotationType = 1;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_SWIPE_UP_GESTURE_ROTATION_TYPE;
    }

    public static SwipeUpGestureFollowRotationObserver getInstance() {
        if (sInstance == null) {
            synchronized (SwipeUpGestureFollowRotationObserver.class) {
                if (sInstance == null) {
                    sInstance = new SwipeUpGestureFollowRotationObserver();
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
        this.mSwipeUpGestureFollowRotationType = NavBarSettingsValueProxy.getSwipeUpGestureFollowScreenRotationType(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mSwipeUpGestureFollowRotationType = NavBarSettingsValueProxy.getSwipeUpGestureFollowScreenRotationType(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getSwipeUpGestureFollowRotationType() {
        return this.mSwipeUpGestureFollowRotationType;
    }

    public boolean isGestureUpRangePinningMode() {
        return this.mSwipeUpGestureFollowRotationType == 0;
    }
}
