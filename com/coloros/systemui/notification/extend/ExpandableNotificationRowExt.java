package com.coloros.systemui.notification.extend;

import android.content.Context;
import android.service.notification.StatusBarNotification;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import com.coloros.systemui.notification.helper.PrivacyHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ExpandableNotificationRowExt {
    private Context mContext;
    private boolean mEncrypted;

    public ExpandableNotificationRowExt(Context context) {
        this.mContext = context;
    }

    public void updateEncrypted(StatusBarNotification statusBarNotification) {
        this.mEncrypted = ((PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class)).needEncrypted(statusBarNotification.getPackageName(), statusBarNotification.getUserId());
        EnvelopeHelper envelopeHelper = (EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class);
        if (envelopeHelper.isEnvelopeNotification(statusBarNotification.getNotification())) {
            this.mEncrypted = envelopeHelper.shouldEncrypted(statusBarNotification.getNotification(), statusBarNotification.getUserId());
        }
    }

    public boolean getEncrypted() {
        return this.mEncrypted;
    }
}
