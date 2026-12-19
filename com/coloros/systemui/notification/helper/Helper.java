package com.coloros.systemui.notification.helper;

import android.content.Context;
import android.os.Handler;
import com.coloros.systemui.notification.NotificationCenterManager;

/* JADX INFO: loaded from: classes2.dex */
public class Helper {
    private static final String TAG = "Notification--Helper";
    Context mContext;
    NotificationCenterManager mNotificationCenterManager;

    public void initHelper(Handler handler) {
    }

    public Helper(Context context, NotificationCenterManager notificationCenterManager) {
        this.mContext = context;
        this.mNotificationCenterManager = notificationCenterManager;
    }
}
