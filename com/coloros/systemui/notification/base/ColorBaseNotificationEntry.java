package com.coloros.systemui.notification.base;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import androidx.annotation.Nullable;

/* JADX INFO: loaded from: classes2.dex */
public class ColorBaseNotificationEntry {
    private static final String TAG = "ColorBaseNotificationEntry";
    private boolean mClose = false;
    public long postTime = -1;

    public ColorBaseNotificationEntry(StatusBarNotification statusBarNotification) {
    }

    public ColorBaseNotificationEntry(StatusBarNotification statusBarNotification, @Nullable NotificationListenerService.Ranking ranking) {
    }

    public boolean isClose() {
        return this.mClose;
    }

    public void setClose(boolean z) {
        this.mClose = z;
    }
}
