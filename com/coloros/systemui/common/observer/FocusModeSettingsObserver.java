package com.coloros.systemui.common.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class FocusModeSettingsObserver extends AbstractObserver {
    private static volatile FocusModeSettingsObserver sInstance;
    private volatile boolean mIsFocusMode = false;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return "focusmode_switch";
    }

    private FocusModeSettingsObserver() {
    }

    public static FocusModeSettingsObserver getsInstance() {
        if (sInstance == null) {
            synchronized (FocusModeSettingsObserver.class) {
                if (sInstance == null) {
                    sInstance = new FocusModeSettingsObserver();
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
        this.mIsFocusMode = CommonSettingsValueProxy.getFocusModeState(this.mWeakCtx.get()) == 1;
        super.onChange(z);
    }

    public boolean isFocusMode() {
        return this.mIsFocusMode;
    }
}
