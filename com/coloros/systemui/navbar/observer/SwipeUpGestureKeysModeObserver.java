package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeUpGestureKeysModeObserver extends AbstractObserver {
    private static volatile SwipeUpGestureKeysModeObserver sInstance;
    private int mSwipeUpGestureKeysMode;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_SWIPE_UP_GESTURE_KEYS_MODE;
    }

    public static SwipeUpGestureKeysModeObserver getInstance() {
        if (sInstance == null) {
            synchronized (SwipeUpGestureKeysModeObserver.class) {
                if (sInstance == null) {
                    sInstance = new SwipeUpGestureKeysModeObserver();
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
        this.mSwipeUpGestureKeysMode = NavBarSettingsValueProxy.getSwipeUpGestureKeysMode(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mSwipeUpGestureKeysMode = NavBarSettingsValueProxy.getSwipeUpGestureKeysMode(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getSwipeUpGestureKeysMode() {
        return this.mSwipeUpGestureKeysMode;
    }
}
