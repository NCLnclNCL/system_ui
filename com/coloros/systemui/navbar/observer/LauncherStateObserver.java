package com.coloros.systemui.navbar.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.gesture.GestureSettingsValueProxy;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.DanmakuHelper;

/* JADX INFO: loaded from: classes2.dex */
public class LauncherStateObserver extends AbstractObserver {
    private static volatile LauncherStateObserver sInstance;
    private int mLauncherState;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return GestureSettingsValueProxy.KEY_LAUNCHER_STATE;
    }

    public static LauncherStateObserver getInstance() {
        if (sInstance == null) {
            synchronized (LauncherStateObserver.class) {
                if (sInstance == null) {
                    sInstance = new LauncherStateObserver();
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
        this.mLauncherState = GestureSettingsValueProxy.getLauncherState(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        DanmakuHelper danmakuHelper;
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mLauncherState = GestureSettingsValueProxy.getLauncherState(this.mWeakCtx.get());
        if (this.mLauncherState == 2 && (danmakuHelper = (DanmakuHelper) NotificationCenterManager.getInstance().getHelper(DanmakuHelper.class)) != null) {
            danmakuHelper.removeDanmakuLayout();
        }
        super.onChange(z);
    }

    public int getLauncherState() {
        return this.mLauncherState;
    }
}
