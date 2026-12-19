package com.coloros.systemui.notification.aon;

import android.content.Context;
import android.net.Uri;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class AonEnableObserver extends AbstractObserver {
    private static final String TAG = "AonEnableObserver";
    private boolean mAonEnabled;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return AonEnableSettingsValueProxy.SMART_ANTI_VOYEUR_ENABLE;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onRegister(Context context) {
        super.onRegister(context);
        this.mAonEnabled = AonEnableSettingsValueProxy.getAonSwitchState(context);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onChange");
        this.mAonEnabled = AonEnableSettingsValueProxy.getAonSwitchState(this.mWeakCtx.get());
        super.onChange(z);
    }

    public boolean isAonEnabled() {
        return this.mAonEnabled;
    }
}
