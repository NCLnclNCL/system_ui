package com.coloros.systemui.notification.helper;

import android.app.ColorNotificationManager;
import android.content.Context;
import android.os.RemoteException;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;

/* JADX INFO: loaded from: classes2.dex */
public class SmartDriverHelper extends Helper {
    private static final String SMART_DRIVE_CHANNEL = "smart_drive_channel";
    private static final String SMART_DRIVE_PACKAGE_NAME = "com.coloros.smartdrive";
    private static final String TAG = "Notification--SmartDriverHelper";

    public SmartDriverHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
    }

    public boolean getSmartDriverBannerBlocked(String str) {
        if ("com.coloros.smartdrive".equals(str)) {
            return false;
        }
        try {
            return new ColorNotificationManager().isSuppressedByDriveMode(-1);
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Notification--getSmartDriverBannerBlocked--" + e.getMessage(), e);
            return false;
        }
    }

    public boolean isSmartDriveChannelNotification(NotificationEntry notificationEntry) {
        boolean z = false;
        if (notificationEntry != null && notificationEntry.notification != null && notificationEntry.notification.getNotification() != null) {
            if ("com.coloros.smartdrive".equals(notificationEntry.notification.getPackageName()) && SMART_DRIVE_CHANNEL.equals(notificationEntry.notification.getNotification().getChannelId()) && !notificationEntry.notification.isClearable()) {
                z = true;
            }
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "isSmartDriveChannelNotification:" + z + ",notification:" + notificationEntry.notification);
            }
        }
        return z;
    }
}
