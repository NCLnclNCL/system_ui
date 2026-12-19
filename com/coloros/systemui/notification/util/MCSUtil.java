package com.coloros.systemui.notification.util;

import android.service.notification.StatusBarNotification;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class MCSUtil {
    private static final String KEY_NOTI_SORT_PRIORITY = "sort_priority";
    private static final String NOTI_SORT_PRIORITY_DEFAULT = "0";
    public static final int NOTI_SORT_PRIORITY_HIGH = 2;
    public static final int NOTI_SORT_PRIORITY_IMPORTANT = 1;
    public static final int NOTI_SORT_PRIORITY_LOW = -1;

    public static int getSortPriority(NotificationEntry notificationEntry) {
        List<ExpandableNotificationRow> notificationChildren = notificationEntry.getRow().getNotificationChildren();
        if (notificationChildren != null && notificationChildren.size() > 0) {
            Iterator<ExpandableNotificationRow> it = notificationChildren.iterator();
            int i = 0;
            while (it.hasNext()) {
                int sortPriority = getSortPriority(it.next().getStatusBarNotification());
                if (sortPriority > i) {
                    i = sortPriority;
                }
            }
            return i;
        }
        return getSortPriority(notificationEntry.notification);
    }

    public static int getSortPriority(StatusBarNotification statusBarNotification) {
        if (isMCSPkg(statusBarNotification)) {
            try {
                return Integer.parseInt(statusBarNotification.getNotification().extras.getString(KEY_NOTI_SORT_PRIORITY, "0"));
            } catch (NumberFormatException unused) {
            }
        }
        return 0;
    }

    private static boolean isMCSPkg(StatusBarNotification statusBarNotification) {
        return SystemMediaRouteProvider.PACKAGE_NAME.equals(statusBarNotification.getOpPkg());
    }

    public static boolean isLowPriority(StatusBarNotification statusBarNotification) {
        return getSortPriority(statusBarNotification) == -1;
    }

    public static boolean isHighPriority(StatusBarNotification statusBarNotification) {
        return getSortPriority(statusBarNotification) == 2;
    }

    public static boolean isImportantPriority(StatusBarNotification statusBarNotification) {
        return getSortPriority(statusBarNotification) == 1;
    }
}
