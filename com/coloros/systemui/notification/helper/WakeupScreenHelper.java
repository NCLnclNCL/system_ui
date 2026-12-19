package com.coloros.systemui.notification.helper;

import android.app.ActivityManager;
import android.app.NotificationChannel;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Handler;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.statusbar.NotificationLockscreenUserManagerImpl;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.color.compat.os.PowerManagerNative;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.helper.StatusBarStateHelper;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.TimeReceiver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.NotificationFeatureOption;
import com.coloros.systemui.notification.util.NotificationConstants;

/* JADX INFO: loaded from: classes2.dex */
public class WakeupScreenHelper extends Helper {
    private static final String KEYGUARD_NOTICE_WAKELOCK_STATE = "keyguard_notice_wakelock_state";
    private static final String TAG = "Notification--SensorHelper";
    private static final int ZEN_MODE_DEFAULT = 0;
    private static final int ZEN_MODE_ON = 1;
    private static final int ZEN_MODE_SCREEN_ON = 0;
    private static final String ZEN_SUPPRESSED_EFFECT_KEY_GARD = "zen_suppressed_effect_key_gard";
    private static final int ZEN_SUPPRESSED_EFFECT_KEY_GARD_DEFAULT = 1;
    private long mCurrentTimeMillis;
    private boolean mHasRegisteredSensor;
    private long mInitTime;
    private ContentResolver mResolver;
    private SensorEventListener mSensorListener;
    private SensorManager mSensorManager;
    private final ZenModeKeyguardSettingsObserver mZenModeKeyguardSettingsObserver;
    private int mZenModeKeyguardStatus;
    private final ZenModeSettingsObserver mZenModeSettingsObserver;
    private int mZenModeStatus;

    public WakeupScreenHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mZenModeSettingsObserver = new ZenModeSettingsObserver();
        this.mZenModeKeyguardSettingsObserver = new ZenModeKeyguardSettingsObserver();
        this.mHasRegisteredSensor = false;
        this.mSensorListener = new SensorEventListener() { // from class: com.coloros.systemui.notification.helper.WakeupScreenHelper.1
            @Override // android.hardware.SensorEventListener
            public void onAccuracyChanged(Sensor sensor, int i) {
            }

            @Override // android.hardware.SensorEventListener
            public void onSensorChanged(SensorEvent sensorEvent) {
                float[] fArr = sensorEvent.values;
                if (fArr != null && 8 == sensorEvent.sensor.getType()) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, WakeupScreenHelper.TAG, "Notification--onSensorChanged sensorValues[0] = " + fArr[0]);
                    if (fArr[0] > 0.0d) {
                        WakeupScreenHelper.this.powerOnScreen();
                    }
                }
                WakeupScreenHelper.this.unregisterSensor();
            }
        };
        this.mInitTime = System.currentTimeMillis();
        this.mCurrentTimeMillis = this.mInitTime;
        this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        this.mResolver = context.getContentResolver();
        this.mZenModeStatus = Settings.Global.getInt(this.mResolver, "zen_mode", 0);
        this.mZenModeKeyguardStatus = Settings.Secure.getIntForUser(this.mResolver, ZEN_SUPPRESSED_EFFECT_KEY_GARD, 1, ActivityManager.getCurrentUser());
        Uri uriFor = Settings.Global.getUriFor("zen_mode");
        Uri uriFor2 = Settings.Secure.getUriFor(ZEN_SUPPRESSED_EFFECT_KEY_GARD);
        this.mResolver.registerContentObserver(uriFor, false, this.mZenModeSettingsObserver);
        this.mResolver.registerContentObserver(uriFor2, false, this.mZenModeKeyguardSettingsObserver, -1);
        TimeReceiver.getInstance().addListener(new IReceiverListener() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$WakeupScreenHelper$vGW9lS0IA5-grubpof8G7TTDrEs
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context2, Intent intent) {
                this.f$0.lambda$new$0$WakeupScreenHelper(context2, intent);
            }
        });
    }

    public /* synthetic */ void lambda$new$0$WakeupScreenHelper(Context context, Intent intent) {
        String action = intent.getAction();
        long jCurrentTimeMillis = System.currentTimeMillis();
        if ("android.intent.action.TIMEZONE_CHANGED".equals(action) || "android.intent.action.TIME_SET".equals(action)) {
            this.mInitTime += jCurrentTimeMillis - this.mCurrentTimeMillis;
        }
        this.mCurrentTimeMillis = jCurrentTimeMillis;
    }

    public void powerOnScreen() {
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (powerManager.isScreenOn()) {
            powerManager.userActivity(SystemClock.uptimeMillis(), false);
        } else {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--powerOnScreen, powerManager.wakeUp");
            powerManager.wakeUp(SystemClock.uptimeMillis());
        }
    }

    private void registerSensor() {
        synchronized (this) {
            if (!this.mHasRegisteredSensor) {
                this.mHasRegisteredSensor = this.mSensorManager.registerListener(this.mSensorListener, this.mSensorManager.getDefaultSensor(8), 3);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterSensor() {
        synchronized (this) {
            if (this.mHasRegisteredSensor) {
                this.mSensorManager.unregisterListener(this.mSensorListener);
                this.mHasRegisteredSensor = false;
            }
        }
    }

    public void pokeWakeLock(final StatusBarNotification statusBarNotification) {
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--pokeWakeLock sbn:" + statusBarNotification);
        ScreenLifecycle screenLifecycle = (ScreenLifecycle) Dependency.get(ScreenLifecycle.class);
        if (screenLifecycle.getScreenState() == 2 || screenLifecycle.getScreenState() == 1) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--pokeWakeLock screenLifecycle not pass");
            return;
        }
        NotificationData notificationData = this.mNotificationCenterManager.getNotificationEntryManager().getNotificationData();
        if (notificationData == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--pokeWakeLock mNotificationData null");
            return;
        }
        final NotificationEntry notificationEntry = notificationData.get(statusBarNotification.getKey());
        if (notificationEntry == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--pokeWakeLock entry null");
            return;
        }
        NotificationChannel notificationChannel = notificationEntry.channel;
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, new LogUtil.IDebug() { // from class: com.coloros.systemui.notification.helper.WakeupScreenHelper.2
            @Override // com.coloros.common.util.LogUtil.IDebug
            public String debugInfo() {
                StringBuilder sb = new StringBuilder();
                sb.append("pokeWakeLock: ");
                sb.append(ActivityManager.getCurrentUser());
                sb.append("  mZenModeStatus:");
                sb.append(WakeupScreenHelper.this.mZenModeStatus);
                sb.append("  !entry.shouldSuppressNotificationList():");
                sb.append(!notificationEntry.shouldSuppressNotificationList());
                sb.append("  mZenModeKeyguardStatus:");
                sb.append(WakeupScreenHelper.this.mZenModeKeyguardStatus);
                return sb.toString();
            }
        });
        if (this.mZenModeStatus == 1) {
            if (notificationEntry.shouldSuppressNotificationList()) {
                return;
            }
            if (this.mZenModeKeyguardStatus != 0 && notificationChannel != null && !notificationChannel.canBypassDnd()) {
                return;
            }
        }
        if (NotificationLockscreenUserManagerImpl.isNoCurrentUser(notificationEntry) || (KeyguardUpdateMonitor.getCurrentUser() != 0 && notificationEntry.notification.getUserId() == 999)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--pokeWakeLock not pass not current user or not avatar");
            return;
        }
        if (isNoticeWakeUpSwitchTurnedOn(this.mContext) && !statusBarNotification.isOngoing() && statusBarNotification.getNotification().extras.getInt(NotificationConstants.KEY_OPTION_STOW) != -1 && ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).shouldShowOnKeguard(statusBarNotification) && !com.coloros.systemui.common.helper.KeyguardHelper.isLockDeadState(this.mContext) && !ChildrenModeObserver.getInstance().isChildrenMode() && isArrivedAfterInit(statusBarNotification)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--pokeWakeLock pass");
            if (NotificationFeatureOption.isSupportUnderScreenProximity() && displayAod()) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--wake up directly when proximate sensor under screen and AOD working");
                powerOnScreen();
                return;
            } else {
                registerSensor();
                return;
            }
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--pokeWakeLock not pass");
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, new LogUtil.IDebug() { // from class: com.coloros.systemui.notification.helper.WakeupScreenHelper.3
            @Override // com.coloros.common.util.LogUtil.IDebug
            public String debugInfo() {
                return "Notification--pokeWakeLock not pass--switch:" + WakeupScreenHelper.isNoticeWakeUpSwitchTurnedOn(WakeupScreenHelper.this.mContext) + ",state:" + StatusBarStateHelper.getBarState() + ",ongoing:" + statusBarNotification.isOngoing();
            }
        });
    }

    private boolean isArrivedAfterInit(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null) {
            return true;
        }
        long postTime = statusBarNotification.getPostTime();
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--isArrivedAfterStartup postTime = " + postTime + " mInitTime = " + this.mInitTime);
        return postTime > this.mInitTime;
    }

    public long getInitTime() {
        return this.mInitTime;
    }

    public static boolean isNoticeWakeUpSwitchTurnedOn(Context context) {
        int intForUser = Settings.System.getIntForUser(context.getContentResolver(), "keyguard_notice_wakelock_state", 0, -2);
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--isNoticeWakeUpSwitchTurnedOn value = " + intForUser);
        return intForUser == 1;
    }

    private boolean displayAod() {
        boolean displayAodStatus;
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (!NotificationFeatureOption.isOppoAodSupport() || powerManager == null) {
            displayAodStatus = false;
        } else {
            try {
                displayAodStatus = PowerManagerNative.getDisplayAodStatus(powerManager);
            } catch (Exception e) {
                LogUtil.wraning(LogUtil.TAG_NOTIFICATION, TAG, "Exception = " + e.getMessage());
                displayAodStatus = false;
            }
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--isDisplayAod  = " + displayAodStatus);
        return displayAodStatus;
    }

    private class ZenModeSettingsObserver extends ContentObserver {
        public ZenModeSettingsObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            WakeupScreenHelper wakeupScreenHelper = WakeupScreenHelper.this;
            wakeupScreenHelper.mZenModeStatus = Settings.Global.getInt(wakeupScreenHelper.mResolver, "zen_mode", 0);
        }
    }

    private class ZenModeKeyguardSettingsObserver extends ContentObserver {
        public ZenModeKeyguardSettingsObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            WakeupScreenHelper.this.updateNotificationZenModeWakeupScreenState();
        }
    }

    public void updateNotificationZenModeWakeupScreenState() {
        if (this.mContext == null) {
            return;
        }
        this.mZenModeKeyguardStatus = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), ZEN_SUPPRESSED_EFFECT_KEY_GARD, 1, ActivityManager.getCurrentUser());
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "updateNotificationZenModeWakeupScreenState :" + this.mZenModeKeyguardStatus);
    }
}
