package com.coloros.systemui.common.observer;

import android.content.Context;
import android.net.Uri;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.SuperPowerNotificationHelper;

/* JADX INFO: loaded from: classes2.dex */
public class SuperPowerListSettingsObserver extends AbstractObserver {
    private static volatile SuperPowerListSettingsObserver sInstance;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return CommonSettingsValueProxy.SUPER_POWER_SAVE_DESKTOP_APP_LIST;
    }

    private SuperPowerListSettingsObserver() {
    }

    public static SuperPowerListSettingsObserver getInstance() {
        if (sInstance == null) {
            synchronized (SuperPowerListSettingsObserver.class) {
                if (sInstance == null) {
                    sInstance = new SuperPowerListSettingsObserver();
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
        if (NotificationCenterManager.getInstance().getHelper(SuperPowerNotificationHelper.class) != null) {
            ((SuperPowerNotificationHelper) NotificationCenterManager.getInstance().getHelper(SuperPowerNotificationHelper.class)).updateSuperPowerList();
        }
        ((NotificationEntryManager) Dependency.get(NotificationEntryManager.class)).updateNotifications();
        super.onChange(z);
    }
}
