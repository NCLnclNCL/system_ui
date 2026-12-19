package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeUpGestureMistouchPreventionObserver extends AbstractObserver {
    private static volatile SwipeUpGestureMistouchPreventionObserver sInstance;
    private int mSwipeUpGestureMistouchPrevention;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE;
    }

    public static SwipeUpGestureMistouchPreventionObserver getInstance() {
        if (sInstance == null) {
            synchronized (SwipeUpGestureMistouchPreventionObserver.class) {
                if (sInstance == null) {
                    sInstance = new SwipeUpGestureMistouchPreventionObserver();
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
        this.mSwipeUpGestureMistouchPrevention = NavBarSettingsValueProxy.getSwipeUpGestureMistouchPreventionEnable(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mSwipeUpGestureMistouchPrevention = NavBarSettingsValueProxy.getSwipeUpGestureMistouchPreventionEnable(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getSwipeUpGestureMistouchPrevention() {
        return this.mSwipeUpGestureMistouchPrevention;
    }
}
