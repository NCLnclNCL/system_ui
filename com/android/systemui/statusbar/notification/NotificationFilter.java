package com.android.systemui.statusbar.notification;

import android.app.AppGlobals;
import android.content.pm.IPackageManager;
import android.os.RemoteException;
import android.service.notification.StatusBarNotification;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.ForegroundServiceController;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.NotificationGroupManager;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.SuperPowerNotificationHelper;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class NotificationFilter {
    private NotificationData.KeyguardEnvironment mEnvironment;
    private ForegroundServiceController mFsc;
    private final NotificationGroupManager mGroupManager = (NotificationGroupManager) Dependency.get(NotificationGroupManager.class);
    private ShadeController mShadeController;
    private NotificationLockscreenUserManager mUserManager;

    @Inject
    public NotificationFilter() {
    }

    private NotificationData.KeyguardEnvironment getEnvironment() {
        if (this.mEnvironment == null) {
            this.mEnvironment = (NotificationData.KeyguardEnvironment) Dependency.get(NotificationData.KeyguardEnvironment.class);
        }
        return this.mEnvironment;
    }

    private ShadeController getShadeController() {
        if (this.mShadeController == null) {
            this.mShadeController = (ShadeController) Dependency.get(ShadeController.class);
        }
        return this.mShadeController;
    }

    private ForegroundServiceController getFsc() {
        if (this.mFsc == null) {
            this.mFsc = (ForegroundServiceController) Dependency.get(ForegroundServiceController.class);
        }
        return this.mFsc;
    }

    private NotificationLockscreenUserManager getUserManager() {
        if (this.mUserManager == null) {
            this.mUserManager = (NotificationLockscreenUserManager) Dependency.get(NotificationLockscreenUserManager.class);
        }
        return this.mUserManager;
    }

    public boolean shouldFilterOut(NotificationEntry notificationEntry) {
        String[] stringArray;
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        if (!getEnvironment().isDeviceProvisioned() && !showNotificationEvenIfUnprovisioned(statusBarNotification)) {
            return true;
        }
        if (ColorOSFeatureOption.isColorOSStyle() && ((SuperPowerNotificationHelper) NotificationCenterManager.getInstance().getHelper(SuperPowerNotificationHelper.class)).isNeedToBlockInSuperPowerMode(statusBarNotification.getPackageName(), statusBarNotification.getUserId())) {
            return true;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            boolean z = !getEnvironment().isNotificationForCurrentProfiles(statusBarNotification);
            boolean z2 = !notificationSendByMultiApp(statusBarNotification);
            boolean z3 = getUserManager().getCurrentUserId() != 0;
            if (z && (z2 || z3)) {
                return true;
            }
        } else if (!getEnvironment().isNotificationForCurrentProfiles(statusBarNotification)) {
            return true;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (getUserManager().isLockscreenPublicMode(statusBarNotification.getUserId()) && !notificationEntry.isMediaNotification() && (statusBarNotification.getNotification().visibility == -1 || getUserManager().shouldHideNotifications(statusBarNotification.getUserId()) || getUserManager().shouldHideNotifications(statusBarNotification.getKey()))) {
                return true;
            }
        } else if (getUserManager().isLockscreenPublicMode(statusBarNotification.getUserId()) && (statusBarNotification.getNotification().visibility == -1 || getUserManager().shouldHideNotifications(statusBarNotification.getUserId()) || getUserManager().shouldHideNotifications(statusBarNotification.getKey()))) {
            return true;
        }
        if (getShadeController().isDozing() && notificationEntry.shouldSuppressAmbient()) {
            return true;
        }
        if ((!getShadeController().isDozing() && notificationEntry.shouldSuppressNotificationList()) || notificationEntry.suspended) {
            return true;
        }
        if (!StatusBar.ENABLE_CHILD_NOTIFICATIONS && this.mGroupManager.isChildInGroupWithSummary(statusBarNotification)) {
            return true;
        }
        if (getFsc().isDisclosureNotification(statusBarNotification) && !getFsc().isDisclosureNeededForUser(statusBarNotification.getUserId())) {
            return true;
        }
        if (!getFsc().isSystemAlertNotification(statusBarNotification) || (stringArray = statusBarNotification.getNotification().extras.getStringArray("android.foregroundApps")) == null || stringArray.length < 1 || getFsc().isSystemAlertWarningNeeded(statusBarNotification.getUserId(), stringArray[0])) {
            return notificationEntry.isBubble() && !notificationEntry.showInShadeWhenBubble();
        }
        return true;
    }

    private static boolean showNotificationEvenIfUnprovisioned(StatusBarNotification statusBarNotification) {
        return showNotificationEvenIfUnprovisioned(AppGlobals.getPackageManager(), statusBarNotification);
    }

    @VisibleForTesting
    static boolean showNotificationEvenIfUnprovisioned(IPackageManager iPackageManager, StatusBarNotification statusBarNotification) {
        return checkUidPermission(iPackageManager, "android.permission.NOTIFICATION_DURING_SETUP", statusBarNotification.getUid()) == 0 && statusBarNotification.getNotification().extras.getBoolean("android.allowDuringSetup");
    }

    private static int checkUidPermission(IPackageManager iPackageManager, String str, int i) {
        try {
            return iPackageManager.checkUidPermission(str, i);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean notificationSendByMultiApp(StatusBarNotification statusBarNotification) {
        try {
            return statusBarNotification.getUser().getIdentifier() == 999;
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG, LogUtil.TAG_NOTIFICATION, "notificationSendByMultiApp failed");
            return false;
        }
    }
}
