package com.android.systemui.statusbar.notification;

import android.app.Notification;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import com.android.internal.statusbar.NotificationVisibility;
import com.android.systemui.statusbar.AlertingNotificationManager;
import com.android.systemui.statusbar.AmbientPulseManager;
import com.android.systemui.statusbar.NotificationListener;
import com.android.systemui.statusbar.NotificationRemoteInputManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.DanmakuHelper;
import com.coloros.systemui.notification.helper.FullScreenBannerHelper;
import com.coloros.systemui.notification.helper.HeadsUpHelper;
import dagger.Lazy;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class NotificationAlertingManager {
    private static final String TAG = "NotifAlertManager";
    private final AmbientPulseManager mAmbientPulseManager;
    private DanmakuHelper mDanmakuHelper;
    private FullScreenBannerHelper mFullScreenBannerHelper;
    private HeadsUpManager mHeadsUpManager;
    private final NotificationInterruptionStateProvider mNotificationInterruptionStateProvider;
    private final NotificationListener mNotificationListener;
    private final NotificationRemoteInputManager mRemoteInputManager;
    private final Lazy<ShadeController> mShadeController;
    private final VisualStabilityManager mVisualStabilityManager;

    @Inject
    public NotificationAlertingManager(NotificationEntryManager notificationEntryManager, AmbientPulseManager ambientPulseManager, NotificationRemoteInputManager notificationRemoteInputManager, VisualStabilityManager visualStabilityManager, Lazy<ShadeController> lazy, NotificationInterruptionStateProvider notificationInterruptionStateProvider, NotificationListener notificationListener) {
        this.mAmbientPulseManager = ambientPulseManager;
        this.mRemoteInputManager = notificationRemoteInputManager;
        this.mVisualStabilityManager = visualStabilityManager;
        this.mShadeController = lazy;
        this.mNotificationInterruptionStateProvider = notificationInterruptionStateProvider;
        this.mNotificationListener = notificationListener;
        notificationEntryManager.addNotificationEntryListener(new NotificationEntryListener() { // from class: com.android.systemui.statusbar.notification.NotificationAlertingManager.1
            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onEntryInflated(NotificationEntry notificationEntry, int i) {
                NotificationAlertingManager.this.showAlertingView(notificationEntry, i);
            }

            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onPostEntryUpdated(NotificationEntry notificationEntry) {
                NotificationAlertingManager.this.updateAlertState(notificationEntry);
            }

            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onEntryRemoved(NotificationEntry notificationEntry, NotificationVisibility notificationVisibility, boolean z) {
                NotificationAlertingManager.this.stopAlerting(notificationEntry.key);
            }
        });
    }

    public void setHeadsUpManager(HeadsUpManager headsUpManager) {
        this.mHeadsUpManager = headsUpManager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAlertingView(NotificationEntry notificationEntry, int i) {
        if ((i & 4) != 0) {
            if (this.mNotificationInterruptionStateProvider.shouldHeadsUp(notificationEntry)) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    if (!showDanmakuOrFullScreenBanner(notificationEntry)) {
                        this.mFullScreenBannerHelper.hideBanner();
                        this.mHeadsUpManager.showNotification(notificationEntry);
                        setNotificationShown(notificationEntry.notification);
                    }
                } else {
                    this.mHeadsUpManager.showNotification(notificationEntry);
                    setNotificationShown(notificationEntry.notification);
                }
            } else {
                notificationEntry.freeContentViewWhenSafe(4);
            }
        }
        if ((i & 8) != 0) {
            if (this.mNotificationInterruptionStateProvider.shouldPulse(notificationEntry)) {
                this.mAmbientPulseManager.showNotification(notificationEntry);
            } else {
                notificationEntry.freeContentViewWhenSafe(8);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAlertState(NotificationEntry notificationEntry) {
        AlertingNotificationManager alertingNotificationManager;
        boolean zShouldHeadsUp;
        boolean zAlertAgain = alertAgain(notificationEntry, notificationEntry.notification.getNotification());
        if (this.mShadeController.get().isDozing()) {
            alertingNotificationManager = this.mAmbientPulseManager;
            zShouldHeadsUp = this.mNotificationInterruptionStateProvider.shouldPulse(notificationEntry);
        } else {
            alertingNotificationManager = this.mHeadsUpManager;
            zShouldHeadsUp = this.mNotificationInterruptionStateProvider.shouldHeadsUp(notificationEntry);
        }
        if (alertingNotificationManager.isAlerting(notificationEntry.key)) {
            if (!zShouldHeadsUp || ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).suppressForGameSpaceOrSA(notificationEntry.notification.getPackageName(), notificationEntry.notification)) {
                alertingNotificationManager.removeNotification(notificationEntry.key, false);
                return;
            } else {
                alertingNotificationManager.updateNotification(notificationEntry.key, zAlertAgain);
                return;
            }
        }
        if (zShouldHeadsUp && zAlertAgain) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                if (this.mShadeController.get().isDozing() || showDanmakuOrFullScreenBanner(notificationEntry)) {
                    return;
                }
                this.mFullScreenBannerHelper.hideBanner();
                alertingNotificationManager.showNotification(notificationEntry);
                return;
            }
            alertingNotificationManager.showNotification(notificationEntry);
        }
    }

    public static boolean alertAgain(NotificationEntry notificationEntry, Notification notification) {
        return notificationEntry == null || !notificationEntry.hasInterrupted() || (notification.flags & 8) == 0;
    }

    private void setNotificationShown(StatusBarNotification statusBarNotification) {
        try {
            this.mNotificationListener.setNotificationsShown(new String[]{statusBarNotification.getKey()});
        } catch (RuntimeException e) {
            Log.d(TAG, "failed setNotificationsShown: ", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopAlerting(String str) {
        if (this.mHeadsUpManager.isAlerting(str)) {
            this.mHeadsUpManager.removeNotification(str, (this.mRemoteInputManager.getController().isSpinning(str) && !NotificationRemoteInputManager.FORCE_REMOTE_INPUT_HISTORY) || !this.mVisualStabilityManager.isReorderingAllowed());
        }
        if (this.mAmbientPulseManager.isAlerting(str)) {
            this.mAmbientPulseManager.removeNotification(str, false);
        }
    }

    private boolean showDanmakuOrFullScreenBanner(NotificationEntry notificationEntry) {
        this.mDanmakuHelper = (DanmakuHelper) NotificationCenterManager.getInstance().getHelper(DanmakuHelper.class);
        if (this.mDanmakuHelper.isDanmakuEnabled(notificationEntry)) {
            this.mDanmakuHelper.enqueueDanmaku(notificationEntry, this.mNotificationListener.mExtras.get(notificationEntry.key));
            return true;
        }
        if (this.mDanmakuHelper.isPreviewNotification(notificationEntry)) {
            this.mDanmakuHelper.showPreviewNotification(notificationEntry);
            return true;
        }
        if (((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).suppressForGameSpaceOrSA(notificationEntry.notification.getPackageName(), notificationEntry.notification)) {
            return true;
        }
        this.mFullScreenBannerHelper = (FullScreenBannerHelper) NotificationCenterManager.getInstance().getHelper(FullScreenBannerHelper.class);
        if (!this.mFullScreenBannerHelper.isSimpleBannerEnable(notificationEntry, this.mNotificationListener.mExtras.get(notificationEntry.key)) || this.mHeadsUpManager.isSnoozed(notificationEntry.notification)) {
            return false;
        }
        this.mFullScreenBannerHelper.showBanner(notificationEntry);
        return true;
    }
}
