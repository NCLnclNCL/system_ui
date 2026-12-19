package com.android.systemui.statusbar.notification;

import android.app.Notification;
import android.content.Context;
import android.database.ContentObserver;
import android.hardware.display.AmbientDisplayConfiguration;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.provider.Settings;
import android.service.dreams.IDreamManager;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.NotificationPresenter;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.HeadsUpHelper;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationInterruptionStateProvider {
    private static final boolean DEBUG = false;
    private static final boolean ENABLE_HEADS_UP = true;
    private static final String SETTING_HEADS_UP_TICKER = "ticker_gets_heads_up";
    private static final String TAG = "InterruptionStateProvider";
    private final AmbientDisplayConfiguration mAmbientDisplayConfiguration;
    private final Context mContext;
    private boolean mDisableNotificationAlerts;
    private final IDreamManager mDreamManager;
    private HeadsUpManager mHeadsUpManager;
    private ContentObserver mHeadsUpObserver;
    private HeadsUpSuppressor mHeadsUpSuppressor;
    private final NotificationFilter mNotificationFilter;
    private final PowerManager mPowerManager;
    private NotificationPresenter mPresenter;
    private ShadeController mShadeController;
    private final StatusBarStateController mStatusBarStateController;

    @VisibleForTesting
    protected boolean mUseHeadsUp;

    public interface HeadsUpSuppressor {
        boolean canHeadsUp(NotificationEntry notificationEntry, StatusBarNotification statusBarNotification);
    }

    public NotificationInterruptionStateProvider(Context context) {
        this(context, (PowerManager) context.getSystemService("power"), IDreamManager.Stub.asInterface(ServiceManager.checkService("dreams")), new AmbientDisplayConfiguration(context));
    }

    @VisibleForTesting
    protected NotificationInterruptionStateProvider(Context context, PowerManager powerManager, IDreamManager iDreamManager, AmbientDisplayConfiguration ambientDisplayConfiguration) {
        this.mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mNotificationFilter = (NotificationFilter) Dependency.get(NotificationFilter.class);
        this.mUseHeadsUp = false;
        this.mContext = context;
        this.mPowerManager = powerManager;
        this.mDreamManager = iDreamManager;
        this.mAmbientDisplayConfiguration = ambientDisplayConfiguration;
    }

    public void setUpWithPresenter(NotificationPresenter notificationPresenter, HeadsUpManager headsUpManager, HeadsUpSuppressor headsUpSuppressor) {
        this.mPresenter = notificationPresenter;
        this.mHeadsUpManager = headsUpManager;
        this.mHeadsUpSuppressor = headsUpSuppressor;
        this.mHeadsUpObserver = new ContentObserver((Handler) Dependency.get(Dependency.MAIN_HANDLER)) { // from class: com.android.systemui.statusbar.notification.NotificationInterruptionStateProvider.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                boolean z2 = NotificationInterruptionStateProvider.this.mUseHeadsUp;
                NotificationInterruptionStateProvider notificationInterruptionStateProvider = NotificationInterruptionStateProvider.this;
                boolean z3 = false;
                if (!notificationInterruptionStateProvider.mDisableNotificationAlerts && Settings.Global.getInt(NotificationInterruptionStateProvider.this.mContext.getContentResolver(), "heads_up_notifications_enabled", 0) != 0) {
                    z3 = true;
                }
                notificationInterruptionStateProvider.mUseHeadsUp = z3;
                StringBuilder sb = new StringBuilder();
                sb.append("heads up is ");
                sb.append(NotificationInterruptionStateProvider.this.mUseHeadsUp ? "enabled" : "disabled");
                Log.d(NotificationInterruptionStateProvider.TAG, sb.toString());
                if (z2 == NotificationInterruptionStateProvider.this.mUseHeadsUp || NotificationInterruptionStateProvider.this.mUseHeadsUp) {
                    return;
                }
                Log.d(NotificationInterruptionStateProvider.TAG, "dismissing any existing heads up notification on disable event");
                NotificationInterruptionStateProvider.this.mHeadsUpManager.releaseAllImmediately();
            }
        };
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor("heads_up_notifications_enabled"), true, this.mHeadsUpObserver);
        this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor(SETTING_HEADS_UP_TICKER), true, this.mHeadsUpObserver);
        this.mHeadsUpObserver.onChange(true);
    }

    private ShadeController getShadeController() {
        if (this.mShadeController == null) {
            this.mShadeController = (ShadeController) Dependency.get(ShadeController.class);
        }
        return this.mShadeController;
    }

    public boolean shouldBubbleUp(NotificationEntry notificationEntry) {
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        if (!notificationEntry.canBubble || !notificationEntry.isBubble()) {
            return false;
        }
        Notification notification = statusBarNotification.getNotification();
        return (notification.getBubbleMetadata() == null || notification.getBubbleMetadata().getIntent() == null || !canHeadsUpCommon(notificationEntry)) ? false : true;
    }

    public boolean shouldHeadsUp(NotificationEntry notificationEntry) {
        boolean zIsDreaming;
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        if (getShadeController().isDozing()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: device is dozing: " + statusBarNotification.getKey());
            return false;
        }
        boolean z = this.mStatusBarStateController.getState() == 0;
        if (notificationEntry.isBubble() && z) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: in unlocked shade where notification is shown as a bubble: " + statusBarNotification.getKey());
            return false;
        }
        if (!canAlertCommon(notificationEntry)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: notification shouldn't alert: " + statusBarNotification.getKey());
            return false;
        }
        if (!canHeadsUpCommon(notificationEntry)) {
            return false;
        }
        if (notificationEntry.importance < 4) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: unimportant notification: " + statusBarNotification.getKey());
            return false;
        }
        try {
            zIsDreaming = this.mDreamManager.isDreaming();
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to query dream manager.", e);
            zIsDreaming = false;
        }
        if (!(this.mPowerManager.isScreenOn() && !zIsDreaming)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: not in use: " + statusBarNotification.getKey());
            return false;
        }
        if (!this.mHeadsUpSuppressor.canHeadsUp(notificationEntry, statusBarNotification)) {
            return false;
        }
        if (ColorOSFeatureOption.isColorOSStyle() && NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class) != null && !((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).shouldPeekByColoros(statusBarNotification)) {
            return false;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            HeadsUpHelper headsUpHelper = (HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class);
            if (headsUpHelper.isSmallApp(statusBarNotification)) {
                if (headsUpHelper.getImportanceOfSmallApp(statusBarNotification, 3) < 4) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "shouldHeadsUp:unimportant notification: " + statusBarNotification.getKey() + ",smallAppImportance: " + headsUpHelper.getImportanceOfSmallApp(statusBarNotification, 3) + ",sbn-importance:" + notificationEntry.importance + ",priority:" + statusBarNotification.getNotification().priority);
                    return false;
                }
            } else if (((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).getImportance(statusBarNotification, notificationEntry.importance) < 4) {
                return false;
            }
        }
        return true;
    }

    public boolean shouldHeadsUp(String str, int i) {
        boolean zIsDreaming;
        if (!this.mUseHeadsUp || this.mPresenter.isDeviceInVrMode()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--No peeking: no huns or vr mode");
            return false;
        }
        try {
            zIsDreaming = this.mDreamManager.isDreaming();
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--No peeking:Failed to query dream manager:" + e.toString());
            zIsDreaming = false;
        }
        if ((this.mPowerManager.isScreenOn() && !zIsDreaming) || getShadeController().isDozing()) {
            return true;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--No peeking: not in use: ");
        return false;
    }

    public boolean shouldPulse(NotificationEntry notificationEntry) {
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        if (!this.mAmbientDisplayConfiguration.pulseOnNotificationEnabled(-2) || !getShadeController().isDozing() || !canAlertCommon(notificationEntry) || notificationEntry.shouldSuppressAmbient() || notificationEntry.importance < 3) {
            return false;
        }
        Bundle bundle = statusBarNotification.getNotification().extras;
        return (TextUtils.isEmpty(bundle.getCharSequence(NotificationCompat.EXTRA_TITLE)) && TextUtils.isEmpty(bundle.getCharSequence(NotificationCompat.EXTRA_TEXT))) ? false : true;
    }

    protected boolean canAlertCommon(NotificationEntry notificationEntry) {
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        if (this.mNotificationFilter.shouldFilterOut(notificationEntry)) {
            return false;
        }
        return (statusBarNotification.isGroup() && statusBarNotification.getNotification().suppressAlertingDueToGrouping()) ? false : true;
    }

    public boolean canHeadsUpCommon(NotificationEntry notificationEntry) {
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        if (!this.mUseHeadsUp || this.mPresenter.isDeviceInVrMode()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: no huns or vr mode");
            return false;
        }
        if (notificationEntry.shouldSuppressPeek()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: suppressed by DND: " + statusBarNotification.getKey());
            return false;
        }
        if (isSnoozedPackage(statusBarNotification)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: snoozed package: " + statusBarNotification.getKey());
            return false;
        }
        if (!notificationEntry.hasJustLaunchedFullScreenIntent()) {
            return true;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "No heads up: recent fullscreen: " + statusBarNotification.getKey());
        return false;
    }

    private boolean isSnoozedPackage(StatusBarNotification statusBarNotification) {
        return this.mHeadsUpManager.isSnoozed(statusBarNotification);
    }

    public void setDisableNotificationAlerts(boolean z) {
        this.mDisableNotificationAlerts = z;
        this.mHeadsUpObserver.onChange(true);
    }

    protected NotificationPresenter getPresenter() {
        return this.mPresenter;
    }
}
