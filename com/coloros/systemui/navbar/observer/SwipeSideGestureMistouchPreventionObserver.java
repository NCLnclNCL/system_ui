package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SwipeSideGestureMistouchPreventionObserver extends AbstractObserver {
    private static volatile SwipeSideGestureMistouchPreventionObserver sInstance;
    private int mSwipeSideGestureMistouchPrevention;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return NavBarSettingsValueProxy.KEY_SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE;
    }

    public static SwipeSideGestureMistouchPreventionObserver getInstance() {
        if (sInstance == null) {
            synchronized (SwipeSideGestureMistouchPreventionObserver.class) {
                if (sInstance == null) {
                    sInstance = new SwipeSideGestureMistouchPreventionObserver();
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
        this.mSwipeSideGestureMistouchPrevention = NavBarSettingsValueProxy.getSwipeSideGestureMistouchPreventionEnable(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mSwipeSideGestureMistouchPrevention = NavBarSettingsValueProxy.getSwipeSideGestureMistouchPreventionEnable(this.mWeakCtx.get());
        super.onChange(z);
    }

    public int getSwipeSideGestureMistouchPrevention() {
        return this.mSwipeSideGestureMistouchPrevention;
    }
}
