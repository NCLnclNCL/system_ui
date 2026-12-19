package com.coloros.systemui.common.observer;

import android.content.Context;
import android.net.Uri;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;

/* JADX INFO: loaded from: classes2.dex */
public class SuperPowerSaveSettingsObserver extends AbstractObserver {
    private static volatile SuperPowerSaveSettingsObserver sInstance;
    private volatile boolean mIsSuperPowerSaveState = false;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return CommonSettingsValueProxy.SUPER_POWERSAVE_MODE_STATE;
    }

    private SuperPowerSaveSettingsObserver() {
    }

    public static SuperPowerSaveSettingsObserver getInstance() {
        if (sInstance == null) {
            synchronized (SuperPowerSaveSettingsObserver.class) {
                if (sInstance == null) {
                    sInstance = new SuperPowerSaveSettingsObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSystemUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        AonHelper aonHelper;
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        NotificationEntryManager notificationEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
        this.mIsSuperPowerSaveState = CommonSettingsValueProxy.getSuperPowerSaveState(this.mWeakCtx.get()) == 1;
        notificationEntryManager.updateNotifications();
        if (this.mIsSuperPowerSaveState && (aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class)) != null && aonHelper.isAonEnable()) {
            aonHelper.closeCamera();
        }
        super.onChange(z);
    }

    public boolean isSuperPowerSaveState() {
        return this.mIsSuperPowerSaveState;
    }
}
