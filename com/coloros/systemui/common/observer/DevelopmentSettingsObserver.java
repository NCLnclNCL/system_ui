package com.coloros.systemui.common.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class DevelopmentSettingsObserver extends AbstractObserver {
    private static volatile DevelopmentSettingsObserver sInstance;
    private volatile boolean mIsDevelopmentSettingsEnabled = false;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return CommonSettingsValueProxy.KEY_DEVELOPMENT_SETTINGS;
    }

    public static DevelopmentSettingsObserver getInstance() {
        if (sInstance == null) {
            synchronized (DevelopmentSettingsObserver.class) {
                if (sInstance == null) {
                    sInstance = new DevelopmentSettingsObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getGlobalUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onRegister(Context context) {
        super.onRegister(context);
        this.mIsDevelopmentSettingsEnabled = CommonSettingsValueProxy.getDevelopmentSettingsState(context) == 1;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mIsDevelopmentSettingsEnabled = CommonSettingsValueProxy.getDevelopmentSettingsState(this.mWeakCtx.get()) == 1;
        super.onChange(z);
    }

    public boolean isDevelopmentSettingsEnabled() {
        return this.mIsDevelopmentSettingsEnabled;
    }
}
