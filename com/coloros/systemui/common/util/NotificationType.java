package com.coloros.systemui.common.util;

import android.os.Bundle;
import android.service.notification.StatusBarNotification;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.NotificationListener;
import com.coloros.common.util.LogUtil;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationType {
    public static final String NOTIFICATIOIN_TYPE = "notificationType";
    public static final int NOTIFICATION_DEFAULT = 0;
    public static final int NOTIFICATION_FOCUS = 1;
    public static final int NOTIFICATION_SLEEP = 2;
    private static final String TAG = "NotificationType";
    private static final String PKG_FOCUS_MODE = "com.coloros.focusmode";
    private static final String[] PKG_ARRAY = {PKG_FOCUS_MODE};

    public static int getNotificationType(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null) {
            return 0;
        }
        Bundle bundle = ((NotificationListener) Dependency.get(NotificationListener.class)).mExtras.get(statusBarNotification.getKey());
        String packageName = statusBarNotification.getPackageName();
        if (!Arrays.asList(PKG_ARRAY).contains(packageName) || bundle == null) {
            return 0;
        }
        int i = bundle.getInt(NOTIFICATIOIN_TYPE, 0);
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "notification package: " + packageName + " type: " + i);
        return i;
    }

    public static boolean isFocusModeNotification(StatusBarNotification statusBarNotification) {
        return statusBarNotification != null && PKG_FOCUS_MODE.equals(statusBarNotification.getPackageName()) && getNotificationType(statusBarNotification) == 1;
    }
}
