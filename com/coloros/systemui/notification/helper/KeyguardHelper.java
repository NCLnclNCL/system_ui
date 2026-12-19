package com.coloros.systemui.notification.helper;

import android.app.ActivityManager;
import android.app.KeyguardManager;
import android.app.NotificationChannel;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.view.WindowManagerGlobal;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.NotificationGroupManager;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.FocusModeSettingsObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.util.NotificationType;
import com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.notification.smallApp.SmallAppUtil;
import java.util.ArrayList;
import kotlin.jvm.internal.LongCompanionObject;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardHelper extends Helper {
    private static final int DEFAULT_DISPLAY_DENSITY_DPI = 480;
    private static final int DENSITY_DPI = 160;
    private static final float DENSITY_DPI_FLOAT = 160.0f;
    public static final String FOCUS_MODE_SWITCH_SETTINGS = "focusmode_switch";
    public static final int HIDE_NOTICATION_CONTENT = 3;
    private static final String KEYGUARD_HELPER_PREFS = "com.oppo.keyguard_helper_shared_prefs";
    public static final String KEYGUARD_NOTIFICATION_VISIBILITY = "keyguard_notification_visibility";
    private static final int LAST_GO_KEYGUARD_THRESHOLD = 1000;
    private static final String LAST_KEYGUARD_TIME_KEY = "last_keyguard_time";
    public static final long LOCK_SEPARATION_VALUE = 0;
    private static final int MIN_POWER_CLICK_THRESHOLD = 600;
    public static final int MODE_DEFAULT = 0;
    public static final int MODE_FOCUS = 1;
    private static final String OLD_LAST_KEYGUARD_TIME_KEY = "old_last_keyguard_time";
    private static final int RESET_CHARGE_STATE_DELAY = 5000;
    public static final int SHOW_NOTICATION_CONTENT = 1;
    public static final int SHOW_NOTICATION_HIDE_CONTENT = 2;
    private static final String TAG = "Notification--InCallHelper";
    public static final int ZEN_MODE_DEFAULT = 0;
    public static final int ZEN_MODE_KEYGUARD_ON = 2;
    public static final int ZEN_MODE_ON = 1;
    private static final String ZEN_SUPPRESSED_EFFECT_KEY_GARD = "zen_suppressed_effect_key_gard";
    public static final int ZEN_SUPPRESSED_EFFECT_KEY_GARD_DEFAULT = 1;
    private static int sInitialDisplayDensity;
    private Context mContext;
    private boolean mHideForCharge;
    private boolean mInMagazineGallery;
    private boolean mIsFocusMode;
    private KeyguardManager mKeyguardManager;
    private long mLastGoKeyguard;
    private boolean mLastKeyguardShowing;
    private final LockScreenNotificationObserver mLockScreenNotificationObserver;
    private int mLockScreenNotificationState;
    private final Handler mMainHandler;
    private NotificationMediaManager mNotificationMediaManager;
    private IObserverListener mObserverListener;
    private long mOldLastGoKeyguard;
    private final Runnable mResetChargeStateRunnable;
    private ContentResolver mResolver;
    private SharedPreferences mSharedPreferences;
    private StatusBar mStatusBar;
    private final StatusBarStateController mStatusBarStateController;
    private final ZenModeKeyguardSettingsObserver mZenModeKeyguardObserver;
    private int mZenModeKeyguardStatus;
    private final ZenModeSettingsObserver mZenModeObserver;
    private int mZenModeStatus;

    public KeyguardHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mZenModeObserver = new ZenModeSettingsObserver();
        this.mZenModeKeyguardObserver = new ZenModeKeyguardSettingsObserver();
        this.mLockScreenNotificationObserver = new LockScreenNotificationObserver();
        this.mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mMainHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        this.mResetChargeStateRunnable = new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$KeyguardHelper$qEKnVDgTEEaoAXPY7jp9p1pFFlA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$KeyguardHelper();
            }
        };
        this.mNotificationMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);
        this.mLastGoKeyguard = LongCompanionObject.MAX_VALUE;
        this.mOldLastGoKeyguard = LongCompanionObject.MAX_VALUE;
        this.mObserverListener = new IObserverListener() { // from class: com.coloros.systemui.notification.helper.KeyguardHelper.2
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public void onChange(boolean z) {
                KeyguardHelper.this.mIsFocusMode = FocusModeSettingsObserver.getsInstance().isFocusMode();
                ((NotificationEntryManager) Dependency.get(NotificationEntryManager.class)).updateNotifications();
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, KeyguardHelper.TAG, "mIsFocusMode = " + KeyguardHelper.this.mIsFocusMode);
            }
        };
        this.mContext = context;
        this.mKeyguardManager = (KeyguardManager) this.mContext.getSystemService("keyguard");
        this.mStatusBar = notificationCenterManager.getStatusBar();
        this.mLastKeyguardShowing = this.mStatusBar.isKeyguardShowing();
        this.mSharedPreferences = this.mContext.getSharedPreferences(KEYGUARD_HELPER_PREFS, 0);
        registerObeserver(this.mContext);
        updateNotificationZenModeKayGuardState();
        updateNotificationLockScreenState();
    }

    public boolean getLastKeyguardShowing() {
        return this.mLastKeyguardShowing;
    }

    public void setLastKeyguardShowing(boolean z) {
        this.mLastKeyguardShowing = z;
    }

    public long getLastGoKeyguard() {
        return this.mLastGoKeyguard;
    }

    public void setLastGoKeyguard(long j) {
        if (getLastKeyguardShowing()) {
            this.mOldLastGoKeyguard = this.mSharedPreferences.getLong(LAST_KEYGUARD_TIME_KEY, LongCompanionObject.MAX_VALUE);
            SharedPreferences.Editor editorEdit = this.mSharedPreferences.edit();
            editorEdit.putLong(OLD_LAST_KEYGUARD_TIME_KEY, this.mOldLastGoKeyguard);
            editorEdit.putLong(LAST_KEYGUARD_TIME_KEY, j);
            editorEdit.commit();
        }
        this.mLastGoKeyguard = j;
    }

    public boolean inMagazineGallery() {
        return this.mInMagazineGallery && this.mNotificationCenterManager.getStatusBar().isKeyguardShowing();
    }

    public void setInMagazineGallery(boolean z) {
        this.mInMagazineGallery = z;
    }

    public boolean getInMagazineGallery() {
        return this.mInMagazineGallery;
    }

    public boolean isShowing() {
        return this.mKeyguardManager.isKeyguardLocked();
    }

    public boolean shouldResetPostTime() {
        return !this.mStatusBar.isKeyguardShowing();
    }

    public boolean shouldShowOnKeguard(String str) {
        NotificationData notificationData;
        NotificationEntry notificationEntry;
        StatusBar statusBar = this.mNotificationCenterManager.getStatusBar();
        NotificationEntryManager notificationEntryManager = this.mNotificationCenterManager.getNotificationEntryManager();
        if (statusBar == null || notificationEntryManager == null || (notificationData = notificationEntryManager.getNotificationData()) == null || (notificationEntry = notificationData.get(str)) == null) {
            return false;
        }
        StatusBarNotification statusBarNotification = notificationEntry.notification;
        return false;
    }

    public boolean shouldShowOnKeguard(StatusBarNotification statusBarNotification) {
        final NotificationEntry notificationEntry;
        if (statusBarNotification == null) {
            return false;
        }
        if (!isLockScreenNotificationEnable()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "shouldShowOnKeguard updateNotificationLockScreenState :");
            return false;
        }
        NotificationData notificationData = this.mNotificationCenterManager.getNotificationEntryManager().getNotificationData();
        if (notificationData != null && (notificationEntry = notificationData.get(statusBarNotification.getKey())) != null) {
            NotificationChannel notificationChannel = notificationEntry.channel;
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, new LogUtil.IDebug() { // from class: com.coloros.systemui.notification.helper.KeyguardHelper.1
                @Override // com.coloros.common.util.LogUtil.IDebug
                public String debugInfo() {
                    StringBuilder sb = new StringBuilder();
                    sb.append("shouldShowOnKeguard: ");
                    sb.append(ActivityManager.getCurrentUser());
                    sb.append("  mZenModeStatus:");
                    sb.append(KeyguardHelper.this.mZenModeStatus);
                    sb.append("  !entry.shouldSuppressNotificationList():");
                    sb.append(!notificationEntry.shouldSuppressNotificationList());
                    sb.append("  mZenModeKeyguardStatus:");
                    sb.append(KeyguardHelper.this.mZenModeKeyguardStatus);
                    return sb.toString();
                }
            });
            if (this.mZenModeStatus == 1) {
                if (notificationEntry.shouldSuppressNotificationList()) {
                    return false;
                }
                if (this.mZenModeKeyguardStatus == 2 && notificationChannel != null && !notificationChannel.canBypassDnd()) {
                    LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "canBypassDnd" + notificationChannel.canBypassDnd());
                    return false;
                }
            }
        }
        if (isFocusModeHideNotification(statusBarNotification)) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--shouldShowOnKeguard sbn: " + statusBarNotification);
            return false;
        }
        if (((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).shouldStowed(statusBarNotification) || KeyguardCustomizeManager.getInstance().needDisableNotification()) {
            return false;
        }
        if (((EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class)).isEnvelopeNotification(statusBarNotification.getNotification())) {
            return true;
        }
        boolean z = statusBarNotification.getNotification().extras.getBoolean("small_app", false);
        String string = statusBarNotification.getNotification().extras.getString("small_app_package", "");
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--shouldShowOnKeguard sb: " + statusBarNotification + ",smallApp:" + z + ",smallAppPkg:" + string);
        }
        if (!z && findLockScreenState(statusBarNotification)) {
            return true;
        }
        SmallApp smallApp = SmallAppUtil.getSmallApp(this.mContext, string);
        return z && smallApp != null && smallApp.isNotify() && smallApp.isLockScreen();
    }

    public boolean needForceRefreshCausePowerOffOnTooFast() {
        return System.currentTimeMillis() - getLastGoKeyguard() < 600;
    }

    public void updateLastGoKeyguardTime() {
        boolean zIsShowing = isShowing();
        if (getLastKeyguardShowing() != zIsShowing) {
            setLastKeyguardShowing(zIsShowing);
            setLastGoKeyguard(zIsShowing ? System.currentTimeMillis() : LongCompanionObject.MAX_VALUE);
        }
    }

    public void updateGroupSummaryPostTime(NotificationEntry notificationEntry, NotificationGroupManager notificationGroupManager) {
        NotificationEntry groupSummary;
        if (notificationEntry.postTime <= 0 || !notificationEntry.getRow().isChildInGroup() || (groupSummary = notificationGroupManager.getGroupSummary(notificationEntry.getRow().getStatusBarNotification())) == null || groupSummary.postTime >= notificationEntry.postTime) {
            return;
        }
        groupSummary.postTime = notificationEntry.postTime;
    }

    public void updateOlderChildrenToSummaryPostTimeAndClose(ArrayList<NotificationEntry> arrayList, NotificationGroupManager notificationGroupManager) {
        NotificationEntry groupSummary;
        if (arrayList == null) {
            return;
        }
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            NotificationEntry notificationEntry = arrayList.get(i);
            if (notificationEntry.getRow().isChildInGroup() && (groupSummary = notificationGroupManager.getGroupSummary(notificationEntry.getRow().getStatusBarNotification())) != null && notificationEntry.postTime < groupSummary.postTime) {
                notificationEntry.postTime = groupSummary.postTime;
            }
        }
    }

    public void initEntryPostTime(StatusBarNotification statusBarNotification, NotificationEntry notificationEntry) {
        if (isExpNoClearable(statusBarNotification) || isWhiteListNotificationOnKeygurad(notificationEntry)) {
            notificationEntry.postTime = LongCompanionObject.MAX_VALUE;
        } else {
            notificationEntry.postTime = shouldResetPostTime() ? 0L : statusBarNotification.getPostTime();
        }
    }

    public boolean hideNotificationInLockState(NotificationEntry notificationEntry) {
        if (LockDeadUtil.isLockDeadState()) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "hideNotificationInLockState--is lock dead state");
            return true;
        }
        if (isFocusModeHideNotification(notificationEntry.notification)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "hideNotificationInLockState--is focus mode");
            return true;
        }
        if (NotificationType.isFocusModeNotification(notificationEntry.notification)) {
            return false;
        }
        if (this.mNotificationMediaManager.isMediaNotification(notificationEntry)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "showNotificationInLockState--media notification show on keyguard:" + notificationEntry.key);
            return false;
        }
        if (isNotificationPostOnKeyguard(notificationEntry)) {
            return false;
        }
        return !isExpNoClearable(notificationEntry.notification);
    }

    private boolean isNotificationPostOnKeyguard(NotificationEntry notificationEntry) {
        long j = notificationEntry.postTime;
        long j2 = this.mOldLastGoKeyguard - 1000;
        long initTime = ((WakeupScreenHelper) NotificationCenterManager.getInstance().getHelper(WakeupScreenHelper.class)).getInitTime();
        long j3 = this.mLastGoKeyguard - 1000;
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "isNotificationPostOnKeyguard, [key:" + notificationEntry.key + "],postTime:" + j + ",lastLockTime:" + j2 + ",initTime:" + initTime + ",currentLockTime:" + j3);
        if (j <= 0) {
            return false;
        }
        if (j >= initTime) {
            if (j < j3) {
                return false;
            }
        } else if (j < j2) {
            return false;
        }
        return true;
    }

    private boolean isExpNoClearable(StatusBarNotification statusBarNotification) {
        return FeatureOption.isOppoVersionExp() && !statusBarNotification.isClearable();
    }

    public boolean isWhiteListNotificationOnKeygurad(NotificationEntry notificationEntry) {
        return ((SmartDriverHelper) this.mNotificationCenterManager.getHelper(SmartDriverHelper.class)).isSmartDriveChannelNotification(notificationEntry) || ((DndAlertHelper) this.mNotificationCenterManager.getHelper(DndAlertHelper.class)).isDNDNoticeChannelNotification(notificationEntry) || ((RepairerModeAlertHelper) this.mNotificationCenterManager.getHelper(RepairerModeAlertHelper.class)).isRepairerModeNoticeChannelNotification(notificationEntry);
    }

    private boolean findLockScreenState(StatusBarNotification statusBarNotification) {
        int lockscreenVisibility = ((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).getLockscreenVisibility(statusBarNotification);
        return lockscreenVisibility == -1000 || lockscreenVisibility == 1 || lockscreenVisibility == 0;
    }

    public static Context updateDisplayConfiguration(Context context) {
        if (sInitialDisplayDensity <= 0) {
            try {
                sInitialDisplayDensity = WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(0);
            } catch (Exception e) {
                sInitialDisplayDensity = DEFAULT_DISPLAY_DENSITY_DPI;
                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "setDefaultDisplay getInitialDisplayDensity, e " + e.getMessage(), e);
            }
        }
        Configuration configuration = context.getResources().getConfiguration();
        configuration.densityDpi = sInitialDisplayDensity;
        long jCurrentTimeMillis = System.currentTimeMillis();
        Context contextCreateConfigurationContext = context.createConfigurationContext(configuration);
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateDisplayConfiguration " + (System.currentTimeMillis() - jCurrentTimeMillis));
        return contextCreateConfigurationContext;
    }

    private void registerObeserver(Context context) {
        this.mResolver = context.getContentResolver();
        this.mIsFocusMode = FocusModeSettingsObserver.getsInstance().isFocusMode();
        this.mZenModeStatus = Settings.Global.getInt(this.mResolver, "zen_mode", 0);
        this.mZenModeKeyguardStatus = Settings.Secure.getIntForUser(this.mResolver, ZEN_SUPPRESSED_EFFECT_KEY_GARD, 1, ActivityManager.getCurrentUser());
        Uri uriFor = Settings.Global.getUriFor("zen_mode");
        Uri uriFor2 = Settings.Secure.getUriFor(ZEN_SUPPRESSED_EFFECT_KEY_GARD);
        FocusModeSettingsObserver.getsInstance().addListener(this.mObserverListener);
        this.mResolver.registerContentObserver(uriFor, false, this.mZenModeObserver);
        this.mResolver.registerContentObserver(uriFor2, false, this.mZenModeKeyguardObserver, -1);
        this.mResolver.registerContentObserver(Settings.Secure.getUriFor(KEYGUARD_NOTIFICATION_VISIBILITY), false, this.mLockScreenNotificationObserver, -1);
    }

    private boolean isFocusModeHideNotification(StatusBarNotification statusBarNotification) {
        return this.mIsFocusMode && !NotificationType.isFocusModeNotification(statusBarNotification);
    }

    public boolean isFocusMode() {
        return this.mIsFocusMode;
    }

    public boolean isColorUIKeyguard() {
        return KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isColorKeyguardLoad();
    }

    public boolean isLockScreenShowLocalWallpaper() {
        return KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isLockScreenShowLocalWallpaper();
    }

    public boolean isKeyguardOccluded() {
        return KeyguardUpdateMonitor.getInstance(this.mContext).isKeyguardOccluded();
    }

    public boolean isNightMode() {
        return KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isNightMode();
    }

    public boolean isLockScreenNotificationEnable() {
        int i = this.mLockScreenNotificationState;
        return i == 2 || i == 1;
    }

    public boolean isHideContentSwitchEnable() {
        return this.mLockScreenNotificationState == 2;
    }

    private class ZenModeSettingsObserver extends ContentObserver {
        public ZenModeSettingsObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KeyguardHelper keyguardHelper = KeyguardHelper.this;
            keyguardHelper.mZenModeStatus = Settings.Global.getInt(keyguardHelper.mResolver, "zen_mode", 0);
        }
    }

    private class ZenModeKeyguardSettingsObserver extends ContentObserver {
        public ZenModeKeyguardSettingsObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KeyguardHelper.this.updateNotificationZenModeKayGuardState();
        }
    }

    public void updateNotificationSettingsState() {
        updateNotificationZenModeKayGuardState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNotificationZenModeKayGuardState() {
        Context context = this.mContext;
        if (context == null) {
            return;
        }
        this.mZenModeKeyguardStatus = Settings.Secure.getIntForUser(context.getContentResolver(), ZEN_SUPPRESSED_EFFECT_KEY_GARD, 1, ActivityManager.getCurrentUser());
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "updateNotificationZenModeKayGuardState :" + this.mZenModeKeyguardStatus);
    }

    private class LockScreenNotificationObserver extends ContentObserver {
        public LockScreenNotificationObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KeyguardHelper.this.updateNotificationLockScreenState();
        }
    }

    public void updateNotificationLockScreenState() {
        Context context = this.mContext;
        if (context == null) {
            return;
        }
        this.mLockScreenNotificationState = Settings.Secure.getIntForUser(context.getContentResolver(), KEYGUARD_NOTIFICATION_VISIBILITY, 1, ActivityManager.getCurrentUser());
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "updateNotificationLockScreenState :" + this.mLockScreenNotificationState);
    }

    public void hideNotificationForCharge() {
        if (this.mStatusBarStateController.getState() != 1 || this.mHideForCharge) {
            return;
        }
        this.mHideForCharge = true;
        this.mNotificationCenterManager.getNotificationEntryManager().updateNotificationsNoneFilter();
        if (this.mMainHandler.hasCallbacks(this.mResetChargeStateRunnable)) {
            this.mMainHandler.removeCallbacks(this.mResetChargeStateRunnable);
        }
        this.mMainHandler.postDelayed(this.mResetChargeStateRunnable, 5000L);
    }

    /* JADX INFO: renamed from: resetNotificationForCharge, reason: merged with bridge method [inline-methods] */
    public void lambda$new$0$KeyguardHelper() {
        if (this.mHideForCharge) {
            if (this.mMainHandler.hasCallbacks(this.mResetChargeStateRunnable)) {
                this.mMainHandler.removeCallbacks(this.mResetChargeStateRunnable);
            }
            this.mHideForCharge = false;
            if (this.mStatusBarStateController.getState() == 1) {
                this.mNotificationCenterManager.getNotificationEntryManager().updateNotificationsNoneFilter();
            }
        }
    }

    public boolean isHideForCharge() {
        return this.mHideForCharge;
    }
}
