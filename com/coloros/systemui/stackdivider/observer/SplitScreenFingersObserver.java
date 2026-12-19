package com.coloros.systemui.stackdivider.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenFingersObserver extends AbstractObserver {
    private static volatile SplitScreenFingersObserver sInstance;
    private boolean mIsSplitScreenFingersEnabled;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return SplitScreenSettingsValueProxy.KEY_SPLIT_SCREEN_FINGERS;
    }

    public static SplitScreenFingersObserver getInstance() {
        if (sInstance == null) {
            synchronized (SplitScreenFingersObserver.class) {
                if (sInstance == null) {
                    sInstance = new SplitScreenFingersObserver();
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
        this.mIsSplitScreenFingersEnabled = SplitScreenSettingsValueProxy.getSplitScreenFingersEnable(context) == 1;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx != null && this.mWeakCtx.get() != null) {
            this.mIsSplitScreenFingersEnabled = SplitScreenSettingsValueProxy.getSplitScreenFingersEnable(this.mWeakCtx.get()) == 1;
        }
        super.onChange(z);
    }

    public boolean isSplitScreenFingersEnabled() {
        return this.mIsSplitScreenFingersEnabled;
    }
}
