package com.coloros.systemui.airview;

import android.content.Context;
import android.net.Uri;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class GlobalToggleObserver extends AbstractObserver {
    private static volatile GlobalToggleObserver sInstance;
    private boolean mIsGlobalToggleOn = false;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return AirViewSettingsValueProxy.KEY_GLOBAL_TOGGLE;
    }

    private GlobalToggleObserver() {
    }

    public static GlobalToggleObserver getInstance() {
        if (sInstance == null) {
            synchronized (GlobalToggleObserver.class) {
                if (sInstance == null) {
                    sInstance = new GlobalToggleObserver();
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
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        update(this.mWeakCtx.get());
        LogUtil.normal(LogUtil.TAG_AV, this.TAG, "onChange toggle = " + isGlobalToggleOn());
        AirViewObserverManager.getInstance().onAirViewTogglesChanged(this.mWeakCtx.get());
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onRegister(Context context) {
        super.onRegister(context);
        update(context);
    }

    private void update(Context context) {
        this.mIsGlobalToggleOn = AirViewSettingsValueProxy.getGlobalToggleState(context) == 1;
    }

    public boolean isGlobalToggleOn() {
        return this.mIsGlobalToggleOn;
    }
}
