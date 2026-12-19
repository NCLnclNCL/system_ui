package com.coloros.systemui.notification.base;

import android.service.notification.StatusBarNotification;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationDataBase {
    public boolean isNotificationStowed(StatusBarNotification statusBarNotification) {
        return ((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).shouldStowed(statusBarNotification);
    }
}
