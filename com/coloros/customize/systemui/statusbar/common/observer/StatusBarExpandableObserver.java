package com.coloros.customize.systemui.statusbar.common.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarExpandableObserver extends AbstractObserver {
    private static final String TAG = "StatusBarExpandableObserver";
    private static volatile StatusBarExpandableObserver sInstance;
    private boolean mIsStatusBarExpandDisableMode = false;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return CommonSettingsValueProxy.KEY_STATUSBAR_EXPAND_DISABLE;
    }

    private StatusBarExpandableObserver() {
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    public static StatusBarExpandableObserver getInstance() {
        if (sInstance == null) {
            synchronized (StatusBarExpandableObserver.class) {
                if (sInstance == null) {
                    sInstance = new StatusBarExpandableObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onRegister(Context context) {
        super.onRegister(context);
        this.mIsStatusBarExpandDisableMode = CommonSettingsValueProxy.getStatusbarExpandDisable(context) == 1;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    public void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mIsStatusBarExpandDisableMode = CommonSettingsValueProxy.getStatusbarExpandDisable(this.mWeakCtx.get()) == 1;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mStatusBarExpandDisableObserver onChange mIsStatusBarExpandDisableMode " + this.mIsStatusBarExpandDisableMode);
        super.onChange(z);
    }

    public boolean isStatusBarExpandDisableMode() {
        return this.mIsStatusBarExpandDisableMode;
    }
}
