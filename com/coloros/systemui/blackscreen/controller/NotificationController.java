package com.coloros.systemui.blackscreen.controller;

import android.content.Context;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.systemui.notification.helper.NotificationClickDispatcher;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationController implements INotification, NotificationEntryListener {
    private IBrightness mBrightness;
    private Context mContext;
    private final NotificationClickDispatcher.OnClickListener mNotificationClickListener = new NotificationClickDispatcher.OnClickListener() { // from class: com.coloros.systemui.blackscreen.controller.-$$Lambda$NotificationController$cF4pkXq9qSvPPHsNMW0vEYLHhwI
        @Override // com.coloros.systemui.notification.helper.NotificationClickDispatcher.OnClickListener
        public final void onClick(boolean z) {
            BlackScreenController.getInstance().stopBlackScreenMode();
        }
    };
    private NotificationEntryManager mNotificationEntryManager;

    @Override // com.coloros.systemui.blackscreen.controller.INotification
    public void init(Context context, IBrightness iBrightness) {
        this.mContext = context;
        this.mBrightness = iBrightness;
        this.mNotificationEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
        NotificationEntryManager notificationEntryManager = this.mNotificationEntryManager;
        if (notificationEntryManager != null) {
            notificationEntryManager.addNotificationEntryListener(this);
        }
        NotificationClickDispatcher.getInstance().addListener(this.mNotificationClickListener);
    }

    @Override // com.coloros.systemui.blackscreen.controller.INotification
    public void release() {
        this.mContext = null;
        this.mBrightness = null;
        NotificationEntryManager notificationEntryManager = this.mNotificationEntryManager;
        if (notificationEntryManager != null) {
            notificationEntryManager.removeNotificationEntryListener(this);
        }
        NotificationClickDispatcher.getInstance().removeListener(this.mNotificationClickListener);
    }

    @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
    public void onNotificationAdded(NotificationEntry notificationEntry) {
        IBrightness iBrightness = this.mBrightness;
        if (iBrightness != null) {
            iBrightness.onLightBriefly();
        }
    }

    @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
    public void onPostEntryUpdated(NotificationEntry notificationEntry) {
        IBrightness iBrightness = this.mBrightness;
        if (iBrightness != null) {
            iBrightness.onLightBriefly();
        }
    }
}
