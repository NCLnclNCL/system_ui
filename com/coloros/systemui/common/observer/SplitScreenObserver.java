package com.coloros.systemui.common.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenObserver extends AbstractObserver {
    private static volatile SplitScreenObserver sInstance;
    private boolean mIsSplitScreenEnabled;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return SplitScreenSettingsValueProxy.KEY_SPLIT_SCREEN;
    }

    public static SplitScreenObserver getInstance() {
        if (sInstance == null) {
            synchronized (SplitScreenObserver.class) {
                if (sInstance == null) {
                    sInstance = new SplitScreenObserver();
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
        this.mIsSplitScreenEnabled = SplitScreenSettingsValueProxy.getSplitScreenEnable(context) == 1;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mIsSplitScreenEnabled = SplitScreenSettingsValueProxy.getSplitScreenEnable(this.mWeakCtx.get()) == 1;
        super.onChange(z);
    }

    public boolean isSplitScreenEnabled() {
        return this.mIsSplitScreenEnabled;
    }
}
