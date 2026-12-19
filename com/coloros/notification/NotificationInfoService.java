package com.coloros.notification;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.service.notification.StatusBarNotification;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.HeadsUpHelper;
import com.coloros.systemui.notification.helper.KeyguardHelper;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationInfoService extends Service {
    private static final String TAG = "NotificationInfoService";
    private final IBinder mBinder = new INotificationInterface.Stub() { // from class: com.coloros.notification.NotificationInfoService.1
        @Override // com.coloros.notification.INotificationInterface
        public boolean sbnIsFold(StatusBarNotification statusBarNotification) {
            return false;
        }

        @Override // com.coloros.notification.INotificationInterface
        public boolean shouldShowOnKeyguard(String str) {
            return ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).shouldShowOnKeguard(str);
        }

        @Override // com.coloros.notification.INotificationInterface
        public boolean shouldShowHeadsup(String str, int i) {
            return ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).shouldShowHeadsup(str, i);
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onBind");
        return this.mBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onUnbind");
        return super.onUnbind(intent);
    }
}
