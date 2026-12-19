package com.coloros.systemui.aod.aodclock.helper;

import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationStateHelper {
    private static NotificationStateHelper sNotificationHelper;
    private NotificationEntryManager mEntryManager;

    public static NotificationStateHelper getInstance() {
        if (sNotificationHelper == null) {
            sNotificationHelper = new NotificationStateHelper();
        }
        return sNotificationHelper;
    }

    public void init(NotificationEntryManager notificationEntryManager) {
        this.mEntryManager = notificationEntryManager;
    }

    private NotificationStateHelper() {
    }

    public void addNotificationEntryListener(NotificationEntryListener notificationEntryListener) {
        NotificationEntryManager notificationEntryManager = this.mEntryManager;
        if (notificationEntryManager != null) {
            notificationEntryManager.addNotificationEntryListener(notificationEntryListener);
        }
    }

    public void removeNotificationEntryListener(NotificationEntryListener notificationEntryListener) {
        NotificationEntryManager notificationEntryManager = this.mEntryManager;
        if (notificationEntryManager != null) {
            notificationEntryManager.removeNotificationEntryListener(notificationEntryListener);
        }
    }

    public List<NotificationEntry> getNotificationsForCurrentUser() {
        NotificationEntryManager notificationEntryManager = this.mEntryManager;
        if (notificationEntryManager != null) {
            return notificationEntryManager.getNotificationData().getNotificationsForCurrentUser();
        }
        return null;
    }
}
