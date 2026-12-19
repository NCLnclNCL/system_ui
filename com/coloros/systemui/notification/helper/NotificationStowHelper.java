package com.coloros.systemui.notification.helper;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.text.TextUtils;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.VisualStabilityManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.HeadsUpManagerPhone;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationStowHelper extends Helper {
    private static final int FORMAT_VALUE_LENGTH = 4;
    private static final String NOTIFICATION_STOW = "notification_stow";
    private static final String TAG = "NotificationStowHelper";
    private final NotificationEntryManager mEntryManager;
    private final NotificationStowSettingsObserver mStowSettingsObserver;

    public NotificationStowHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mStowSettingsObserver = new NotificationStowSettingsObserver();
        this.mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
    }

    @Override // com.coloros.systemui.notification.helper.Helper
    public void initHelper(Handler handler) {
        super.initHelper(handler);
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor(NOTIFICATION_STOW), false, this.mStowSettingsObserver);
    }

    public String getNotificationStowValue() {
        return Settings.Global.getString(this.mContext.getContentResolver(), NOTIFICATION_STOW);
    }

    public void setNotificationStowValue(String str, int i, int i2) {
        String str2 = String.format("%s|%s|%s|%s", Integer.valueOf(Process.myPid()), str, Integer.valueOf(i), Integer.valueOf(i2));
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "setNotificationStowValue--value" + str2);
        if (Settings.Global.putString(this.mContext.getContentResolver(), NOTIFICATION_STOW, str2)) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "setNotificationStowValue--Failed to put String!");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNotificationStow(String str) {
        Handler handler;
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "updateNotificationStow--" + str);
        if (TextUtils.isEmpty(str) || this.mEntryManager == null) {
            return;
        }
        String[] strArrSplit = str.split("\\|");
        if (strArrSplit.length != 4 || String.valueOf(Process.myPid()).equals(strArrSplit[0])) {
            return;
        }
        try {
            String str2 = strArrSplit[1];
            int i = Integer.parseInt(strArrSplit[2]);
            int i2 = Integer.parseInt(strArrSplit[3]);
            if (TextUtils.isEmpty(str2)) {
                return;
            }
            if (this.mNotificationCenterManager != null) {
                ((NotificationCenterHelper) this.mNotificationCenterManager.getHelper(NotificationCenterHelper.class)).updateStowRecord(str2, i, i2);
            }
            final List<NotificationEntry> listUpdateEntryStowStateAndIgnoreSmallApp = this.mEntryManager.getNotificationData().updateEntryStowStateAndIgnoreSmallApp(str2, i, i2);
            if (listUpdateEntryStowStateAndIgnoreSmallApp == null || listUpdateEntryStowStateAndIgnoreSmallApp.size() <= 0 || (handler = (Handler) Dependency.get(Dependency.MAIN_HANDLER)) == null) {
                return;
            }
            handler.post(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationStowHelper$A2TBqYBZ6BUxeTIb1FrTnlgYe_A
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$updateNotificationStow$0$NotificationStowHelper(listUpdateEntryStowStateAndIgnoreSmallApp);
                }
            });
        } catch (NumberFormatException e) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "Notification--e:" + e.getMessage(), e);
        }
    }

    public /* synthetic */ void lambda$updateNotificationStow$0$NotificationStowHelper(List list) {
        int size = list.size();
        for (int i = 0; i < size; i++) {
            NotificationEntry notificationEntry = (NotificationEntry) list.get(i);
            if (notificationEntry != null && notificationEntry.getRow() != null) {
                notificationEntry.getRow().closeControls();
            }
        }
        HeadsUpManager headsUpManager = this.mNotificationCenterManager.getHeadsUpManager();
        if (headsUpManager instanceof HeadsUpManagerPhone) {
            ((HeadsUpManagerPhone) headsUpManager).removeAlertEntry((List<NotificationEntry>) list);
        }
        VisualStabilityManager visualStabilityManager = (VisualStabilityManager) Dependency.get(VisualStabilityManager.class);
        if (visualStabilityManager != null && !visualStabilityManager.isReorderingAllowed()) {
            visualStabilityManager.setReorderingAllowed(true);
            this.mEntryManager.updateNotifications();
            visualStabilityManager.setReorderingAllowed(false);
            return;
        }
        this.mEntryManager.updateNotifications();
    }

    private class NotificationStowSettingsObserver extends ContentObserver {
        private NotificationStowSettingsObserver() {
            super(new Handler((Looper) Dependency.get(Dependency.BG_LOOPER)));
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            NotificationStowHelper notificationStowHelper = NotificationStowHelper.this;
            notificationStowHelper.updateNotificationStow(notificationStowHelper.getNotificationStowValue());
        }
    }
}
