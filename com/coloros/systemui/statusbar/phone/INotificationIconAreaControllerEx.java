package com.coloros.systemui.statusbar.phone;

/* JADX INFO: loaded from: classes2.dex */
public interface INotificationIconAreaControllerEx {
    public static final int SHOW_IN_ICON_NOTIFICATION_MODE = 0;
    public static final int SHOW_IN_NUMBER_NOTIFICATION_MODE = 1;
    public static final int SHOW_OFF_NOTIFICATION_MODE = 2;

    default int getNotificationShowMode() {
        return 0;
    }

    default void setNotificationBadgeViewVisible(boolean z) {
    }

    default void updateNotificationIconTint(int i) {
    }
}
