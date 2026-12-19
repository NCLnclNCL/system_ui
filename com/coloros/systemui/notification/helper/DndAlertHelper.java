package com.coloros.systemui.notification.helper;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;
import android.os.UserHandle;
import android.provider.Settings;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.policy.ZenModeController;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.helper.ColorNotificationChannels;
import com.coloros.systemui.common.util.NotificationID;
import com.coloros.systemui.notification.NotificationCenterManager;

/* JADX INFO: loaded from: classes2.dex */
public class DndAlertHelper extends Helper implements ZenModeController.Callback {
    public static final String ACTION_AGREE_DND = "action_agree_dnd";
    private static final String ACTION_CLICK_CLOSE_DND = "action_click_close_dnd";
    private static final int CANCEL_DND_CODE = 102;
    private static final String OPPO_ENGINEER_MODE_PACKAGENAME = "com.oppo.engineermode";
    private static final String TAG = "DndAlertHelper";
    private static final int ZENMODE_SETTING_CODE = 101;
    private final BroadcastReceiver mDndReceiver;
    private NotificationManager mNotificationManager;
    private int mZenMode;

    public DndAlertHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mDndReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.helper.DndAlertHelper.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (intent != null) {
                    String action = intent.getAction();
                    if (DndAlertHelper.ACTION_CLICK_CLOSE_DND.equals(action)) {
                        DndAlertHelper.this.mNotificationManager.setZenMode(0, null, DndAlertHelper.TAG);
                    } else if ("action_agree_dnd".equals(action)) {
                        DndAlertHelper.this.mNotificationManager.setZenMode(1, null, DndAlertHelper.TAG);
                    }
                }
            }
        };
        IntentFilter intentFilter = new IntentFilter(ACTION_CLICK_CLOSE_DND);
        intentFilter.addAction("action_agree_dnd");
        this.mContext.registerReceiverAsUser(this.mDndReceiver, UserHandle.ALL, intentFilter, null, null);
        this.mNotificationManager = (NotificationManager) context.getSystemService("notification");
        ((ZenModeController) Dependency.get(ZenModeController.class)).addCallback(this);
        initDndNotification();
    }

    public void initDndNotification() {
        int i = Settings.Global.getInt(this.mContext.getContentResolver(), "zen_mode", 0);
        operateNotification(i, false);
        this.mZenMode = i;
    }

    private void operateNotification(int i, boolean z) {
        if (this.mZenMode == i && z) {
            return;
        }
        if (i != 0 && !isOppoEngineerMode()) {
            sendNotification();
        } else {
            cancelNotification();
        }
    }

    @Override // com.android.systemui.statusbar.policy.ZenModeController.Callback
    public void onZenChanged(int i) {
        operateNotification(i, true);
        this.mZenMode = i;
    }

    private void sendNotification() {
        Intent intent = new Intent("android.settings.ZEN_MODE_SETTINGS");
        intent.addFlags(67108864);
        Notification.Builder contentText = new Notification.Builder(this.mContext, ColorNotificationChannels.CHANNEL_DND_STATUS_NOTICE).addAction(new Notification.Action.Builder((Icon) null, this.mContext.getString(R.string.dnd_notification_action_close), cancelNotificationIntent()).build()).setContentIntent(PendingIntent.getActivityAsUser(this.mContext, 101, intent, 134217728, null, UserHandle.CURRENT)).setSmallIcon(R.drawable.app_icon).setContentTitle(this.mContext.getString(R.string.dnd_setting_opened)).setVisibility(1).setStyle(new Notification.BigTextStyle()).setContentText(this.mContext.getString(R.string.dnd_notification_content));
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.notifyAsUser(null, NotificationID.NOTIFICATION_ID_DNDALERT, contentText.build(), UserHandle.CURRENT);
        }
    }

    private void cancelNotification() {
        this.mNotificationManager.cancelAsUser(null, NotificationID.NOTIFICATION_ID_DNDALERT, UserHandle.CURRENT);
    }

    private PendingIntent cancelNotificationIntent() {
        return PendingIntent.getBroadcast(this.mContext, 102, new Intent(ACTION_CLICK_CLOSE_DND), 134217728);
    }

    public boolean isDNDNoticeChannelNotification(NotificationEntry notificationEntry) {
        boolean z = false;
        if (notificationEntry != null && notificationEntry.notification != null && notificationEntry.notification.getNotification() != null) {
            if (this.mContext.getPackageName().equals(notificationEntry.notification.getPackageName()) && ColorNotificationChannels.CHANNEL_DND_STATUS_NOTICE.equals(notificationEntry.notification.getNotification().getChannelId())) {
                z = true;
            }
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--isDNDNoticeChannelNotification:" + z + ",notification:" + notificationEntry.notification);
            }
        }
        return z;
    }

    private boolean isOppoEngineerMode() {
        return OPPO_ENGINEER_MODE_PACKAGENAME.equals(Util.getCurrentTopAppPackageName());
    }
}
