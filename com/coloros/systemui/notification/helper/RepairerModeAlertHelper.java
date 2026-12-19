package com.coloros.systemui.notification.helper;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.UserHandle;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.systemui.common.helper.ColorNotificationChannels;
import com.coloros.systemui.common.util.NotificationID;
import com.coloros.systemui.notification.NotificationCenterManager;

/* JADX INFO: loaded from: classes2.dex */
public class RepairerModeAlertHelper extends Helper {
    private NotificationManager mNotificationManager;
    private final BroadcastReceiver mRepairModeReceiver;
    private String mRepairerModeAction;
    private int mRepairerModeUserId;

    public RepairerModeAlertHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mRepairerModeUserId = 888;
        this.mRepairerModeAction = "android.repairermode.notice";
        this.mRepairModeReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.helper.RepairerModeAlertHelper.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (intent != null) {
                    String action = intent.getAction();
                    RepairerModeAlertHelper.this.mNotificationManager = (NotificationManager) context2.getSystemService("notification");
                    if (!"android.intent.action.USER_SWITCHED".equals(action) || intent.getIntExtra("android.intent.extra.user_handle", 0) != RepairerModeAlertHelper.this.mRepairerModeUserId) {
                        RepairerModeAlertHelper.this.cancelNotification();
                    } else {
                        RepairerModeAlertHelper.this.sendNotification();
                    }
                }
            }
        };
        registerReceivers();
    }

    private void registerReceivers() {
        this.mContext.registerReceiverAsUser(this.mRepairModeReceiver, UserHandle.ALL, new IntentFilter("android.intent.action.USER_SWITCHED"), null, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendNotification() {
        this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        Intent intent = new Intent(this.mRepairerModeAction);
        intent.addFlags(536870912);
        this.mNotificationManager.notifyAsUser(null, NotificationID.NOTIFICATION_ID_REPAIRER_MODE, new Notification.Builder(this.mContext, ColorNotificationChannels.REPAIRER_MODE_NOTICE).setContentIntent(PendingIntent.getActivityAsUser(this.mContext, 0, intent, 134217728, null, UserHandle.CURRENT)).setSmallIcon(R.drawable.stat_notification_developer).setStyle(new Notification.BigTextStyle()).setContentTitle(this.mContext.getString(R.string.maintenance_space_desc)).setVisibility(1).setCategory(NotificationCompat.CATEGORY_SYSTEM).setOngoing(true).build(), UserHandle.CURRENT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelNotification() {
        this.mNotificationManager.cancelAsUser(null, NotificationID.NOTIFICATION_ID_REPAIRER_MODE, UserHandle.CURRENT);
    }

    public boolean isRepairerModeNoticeChannelNotification(NotificationEntry notificationEntry) {
        return (notificationEntry == null || notificationEntry.notification == null || notificationEntry.notification.getNotification() == null || !this.mContext.getPackageName().equals(notificationEntry.notification.getPackageName()) || !ColorNotificationChannels.REPAIRER_MODE_NOTICE.equals(notificationEntry.notification.getNotification().getChannelId()) || notificationEntry.notification.isClearable()) ? false : true;
    }
}
