package com.coloros.systemui.notification.helper;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.SystemProperties;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.NotificationListener;
import com.android.systemui.statusbar.notification.NotificationInterruptionStateProvider;
import com.android.systemui.statusbar.phone.StatusBar;
import com.color.screenshot.ColorLongshotUtils;
import com.color.screenshot.ColorScreenshotManager;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.power.ColorosPowerUI;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.notification.smallApp.SmallAppUtil;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class HeadsUpHelper extends Helper implements KeyListenerController<String, HeadsUpListener> {
    private static final String[] GAME_SPACE_WHITELIST = {"com.android.calendar", "com.google.android.calendar", "com.android.incallui", "com.coloros.alarmclock", "com.coloros.gamespace", "com.coloros.gamespaceui", "com.coloros.screenshot", "com.google.android.dialer"};
    private static final String GOOGLE_INCOMING_CALL_PKG = "com.google.android.dialer";
    private static final String NAME_GAME_SPACE_MODE = "disturb_for_game_space_mode_flag";
    private static final String OPPO_INCALLUI_FLOATING_WINDOW_STATE = "oppo_common_center_incallui_floating_window_state";
    private static final String ORIGINAL_INCOMING_CALL_PKG = "com.android.incallui";
    private static final String QS_NO_DISTURB = "qs_no_disturb";
    private static final String SETTING_KEY_BLOCK_BANNER = "edge_panel_block_banner";
    private static final String SUPPRESSOR_EDGEPANEL = "EdgePanel";
    private static final String SUPPRESSOR_GAME = "Game";
    private static final String TAG = "HeadsUpHelper";
    private boolean mClockRinging;
    private DanmakuHelper mDanmakuHelper;
    private boolean mEnvelopeShow;
    private GameSpaceObserver mGameSpaceObserver;
    private boolean mGameSpaceVolume;
    private HashMap<String, HeadsUpListener> mHeadsUpListenerMap;
    private boolean mInGameSpace;
    private boolean mIsBlockBannerByQS;
    private PhoneStateListener mPhoneStateListener;
    private QSNoDisturbObserver mQSNoDisturbObserver;
    private TelephonyManager mTelephonyManager;
    private String mThirdPartTelAppPkg;

    public interface HeadsUpListener<T> {
        boolean shouldSuppress(T t);
    }

    public boolean isHeadsUp(String str) {
        return false;
    }

    public void simpleBannerSnooze(String str) {
    }

    public HeadsUpHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mClockRinging = false;
        this.mEnvelopeShow = false;
        this.mGameSpaceVolume = false;
        this.mHeadsUpListenerMap = new HashMap<>();
        this.mPhoneStateListener = new PhoneStateListener() { // from class: com.coloros.systemui.notification.helper.HeadsUpHelper.1
            @Override // android.telephony.PhoneStateListener
            public void onCallStateChanged(int i, String str) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, HeadsUpHelper.TAG, "Notification--onCallStateChanged state = " + i);
                if (i == 0 || HeadsUpHelper.this.mNotificationCenterManager.getHeadsUpManager() == null) {
                    return;
                }
                HeadsUpHelper.this.mNotificationCenterManager.getHeadsUpManager().releaseAllImmediately();
            }
        };
    }

    @Override // com.coloros.systemui.notification.helper.Helper
    public void initHelper(Handler handler) {
        this.mDanmakuHelper = (DanmakuHelper) NotificationCenterManager.getInstance().getHelper(DanmakuHelper.class);
        this.mGameSpaceObserver = new GameSpaceObserver(new Handler());
        this.mGameSpaceObserver.observer();
        this.mInGameSpace = inGameSpace();
        this.mTelephonyManager = (TelephonyManager) this.mContext.getSystemService("phone");
        this.mTelephonyManager.listen(this.mPhoneStateListener, 32);
        this.mQSNoDisturbObserver = new QSNoDisturbObserver(new Handler());
        this.mQSNoDisturbObserver.observer();
        initStatus();
    }

    @Override // com.coloros.systemui.notification.helper.KeyListenerController
    public void addListener(String str, HeadsUpListener headsUpListener) {
        if (str == null || headsUpListener == null) {
            return;
        }
        this.mHeadsUpListenerMap.put(str, headsUpListener);
    }

    @Override // com.coloros.systemui.notification.helper.KeyListenerController
    public <T> void removeListener(String str) {
        this.mHeadsUpListenerMap.remove(str);
    }

    public boolean shouldPeekByColoros(StatusBarNotification statusBarNotification) {
        StatusBar statusBar = this.mNotificationCenterManager.getStatusBar();
        if (com.coloros.systemui.common.helper.KeyguardHelper.isLockDeadState(this.mContext) || ChildrenModeObserver.getInstance().isChildrenMode() || suppress(statusBarNotification) || statusBar.isKeyguardShowing() || suppressForCall() || suppressForClock() || suppressForLongScreenShot() || suppressForEnvelope() || suppressForThirdPartInCall(statusBarNotification)) {
            if (LogUtil.sNormal) {
                Log.d(TAG, "Notification--No peeking: suppress by color os policy--lockDeadState:" + com.coloros.systemui.common.helper.KeyguardHelper.isLockDeadState(this.mContext) + ",mIsChildrenMode:" + ChildrenModeObserver.getInstance().isChildrenMode() + ",headsUpPolicy:" + suppress(statusBarNotification) + ",isKeyguardShowing():" + statusBar.isKeyguardShowing() + ",suppressForCall:" + suppressForCall() + ",suppressForClock:" + suppressForClock() + ",suppressForScreenShot:" + suppressForLongScreenShot() + ",suppressForEnvelope:" + suppressForEnvelope() + ",suppressForThirdPartInCall:" + suppressForThirdPartInCall(statusBarNotification));
            }
            return false;
        }
        if (!((EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class)).suppressByTag(statusBarNotification.getNotification())) {
            return true;
        }
        Log.d(TAG, "suppress by envelope assistant");
        return false;
    }

    public boolean shouldPeekByColoros(String str, int i) {
        StatusBar statusBar = this.mNotificationCenterManager.getStatusBar();
        if (com.coloros.systemui.common.helper.KeyguardHelper.isLockDeadState(this.mContext) || ChildrenModeObserver.getInstance().isChildrenMode() || statusBar.isKeyguardShowing() || suppressForCall() || suppressForClock() || suppressForLongScreenShot() || suppressForEnvelope()) {
            if (LogUtil.sNormal) {
                Log.d(TAG, "Notification--No peeking: suppress by color os policy--lockDeadState:" + com.coloros.systemui.common.helper.KeyguardHelper.isLockDeadState(this.mContext) + ",mIsChildrenMode:" + ChildrenModeObserver.getInstance().isChildrenMode() + ",isKeyguardShowing():" + statusBar.isKeyguardShowing() + ",suppressForCall:" + suppressForCall() + ",suppressForClock:" + suppressForClock() + ",suppressForScreenShot:" + suppressForLongScreenShot() + ",suppressForEnvelope:" + suppressForEnvelope());
            }
            return false;
        }
        if (suppressForGameSpaceOrSA(str)) {
            if (LogUtil.sNormal) {
                Log.i(TAG, "Notification--shouldPeekByColoros-suppress banner!!! remind in screen assistant instead");
            }
            return false;
        }
        if (!((SmartDriverHelper) this.mNotificationCenterManager.getHelper(SmartDriverHelper.class)).getSmartDriverBannerBlocked(str)) {
            return true;
        }
        if (LogUtil.sNormal) {
            Log.d(TAG, "Notification--shouldPeekByColoros-suppressForSmartDrive");
        }
        return false;
    }

    public boolean isAwakenNotification(StatusBarNotification statusBarNotification) {
        if (!suppressForClock() && !suppressForEnvelope() && (statusBarNotification == null || !"call".equals(statusBarNotification.getNotification().category) || statusBarNotification.getUser().getIdentifier() != CommonUtils.getSystemUserId())) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification-isAwakenNotificationFullScreenIntent");
        return true;
    }

    public boolean isSmallApp(StatusBarNotification statusBarNotification) {
        return SmallAppHelper.isSmallApp(statusBarNotification);
    }

    public int getImportanceOfSmallApp(StatusBarNotification statusBarNotification, int i) {
        SmallApp smallApp = SmallAppUtil.getSmallApp(this.mContext, SmallAppHelper.getSmallAppPkg(statusBarNotification));
        if (smallApp == null || !smallApp.isBanner()) {
            return i;
        }
        return 4;
    }

    public int getImportance(StatusBarNotification statusBarNotification, int i) {
        if (SmallAppHelper.isSmallApp(statusBarNotification)) {
            SmallApp smallApp = SmallAppUtil.getSmallApp(this.mContext, SmallAppHelper.getSmallAppPkg(statusBarNotification));
            if (smallApp == null || !smallApp.isBanner()) {
                return i;
            }
            return 4;
        }
        if (i != 0 && isPreChannelsNotification(statusBarNotification)) {
            boolean z = (statusBarNotification.getNotification().vibrate == null && statusBarNotification.getNotification().sound == null && (statusBarNotification.getNotification().defaults & 2) == 0 && (statusBarNotification.getNotification().defaults & 1) == 0) ? false : true;
            boolean z2 = statusBarNotification.getNotification().priority >= 1;
            boolean z3 = AodConstants.PACKAGE_NAME_MM.equals(statusBarNotification.getPackageName()) && !statusBarNotification.isOngoing() && statusBarNotification.getNotification().priority >= 0;
            int i2 = 3;
            if ((z && z2) || z3) {
                i2 = 4;
            } else if (!z2 && !z && i > 2) {
                i2 = 2;
            } else if ((!z2 || z || i <= 3) && (z2 || i <= 3)) {
                i2 = i;
            }
            i = statusBarNotification.getNotification().fullScreenIntent != null ? 4 : i2;
            if (LogUtil.sNormal) {
                StringBuilder sb = new StringBuilder();
                sb.append("Notification--getImportance oriImportance = ");
                sb.append(i);
                sb.append(",isNoisy:");
                sb.append(z);
                sb.append(",isHigh:");
                sb.append(z2);
                sb.append(",fullIntent:");
                sb.append(statusBarNotification.getNotification().fullScreenIntent != null);
                Log.d(TAG, sb.toString());
            }
        } else if (LogUtil.sNormal) {
            Log.d(TAG, "Notification--getImportance oriImportance = " + i + ",vibrate:" + Arrays.toString(statusBarNotification.getNotification().vibrate) + ",sound:" + statusBarNotification.getNotification().sound);
        }
        return i;
    }

    private boolean isPreChannelsNotification(StatusBarNotification statusBarNotification) {
        return statusBarNotification.getNotification().getChannelId() == null || "miscellaneous".equals(statusBarNotification.getNotification().getChannelId());
    }

    public boolean shouldShowHeadsup(String str, int i) {
        NotificationCenterManager notificationCenterManager = NotificationCenterManager.getInstance();
        if (notificationCenterManager.getStatusBar() == null || notificationCenterManager.getNotificationEntryManager() == null || !notificationCenterManager.getStatusBar().panelsEnabled()) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "shouldShowHeadsup--pkg:" + str + ",uid:" + i);
        if (((PanelPullHelper) this.mNotificationCenterManager.getHelper(PanelPullHelper.class)).panelsEnabled()) {
            return ((NotificationInterruptionStateProvider) Dependency.get(NotificationInterruptionStateProvider.class)).shouldHeadsUp(str, i) && shouldPeekByColoros(str, i);
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "shouldShowHeadsup--panelsEnabled false");
        return false;
    }

    public void onHighPriorityHeadsUpStateChange(boolean z) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onHighPriorityHeadsUpStateChange:" + z);
        setClockRing(z);
        if (this.mNotificationCenterManager.getHeadsUpManager() != null) {
            this.mNotificationCenterManager.getHeadsUpManager().releaseAllImmediately();
        }
    }

    public boolean isBannerBlockedByQS(Context context) {
        return Settings.Secure.getIntForUser(context.getContentResolver(), "qs_no_disturb", -1, -2) == 1;
    }

    public boolean compatibleWithTicker(Context context, StatusBarNotification statusBarNotification) {
        if (statusBarNotification.getNotification().tickerText != null) {
            return (!AppInfoUtil.isAppAtTop(statusBarNotification.getPackageName(), statusBarNotification.getUserId()) && AppInfoUtil.isSystemApk(statusBarNotification.getPackageName(), context)) || statusBarNotification.getNotification().extras.getBoolean("oppo_banner", false);
        }
        return false;
    }

    public boolean suppress(StatusBarNotification statusBarNotification) {
        String packageName = statusBarNotification.getPackageName();
        boolean z = statusBarNotification.getNotification().extras.getBoolean("small_app", false);
        String string = statusBarNotification.getNotification().extras.getString("small_app_package", "");
        if (z && suppressForSmallApp(string)) {
            if (LogUtil.sNormal) {
                Log.d(TAG, "Notification--suppress-smallApp:" + z + ",smallAppPkg:" + string);
            }
            return true;
        }
        if (((SmartDriverHelper) NotificationCenterManager.getInstance().getHelper(SmartDriverHelper.class)).getSmartDriverBannerBlocked(packageName)) {
            if (LogUtil.sNormal) {
                Log.d(TAG, "Notification--suppressForSmartDrive");
            }
            return true;
        }
        if (!((NotificationCenterHelper) this.mNotificationCenterManager.getHelper(NotificationCenterHelper.class)).shouldStowed(statusBarNotification)) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--suppressFor stowed");
        return true;
    }

    public boolean suppressForGameSpaceOrSA(String str) {
        return suppressForGameSpaceOrSA(str, null);
    }

    public boolean suppressForGameSpaceOrSA(String str, StatusBarNotification statusBarNotification) {
        boolean z;
        if (Arrays.asList(GAME_SPACE_WHITELIST).contains(str)) {
            return false;
        }
        final boolean z2 = SystemProperties.getBoolean("debug.gamemode.value", false);
        if (z2) {
            z = this.mInGameSpace && !((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).isThirdPartInCallNotification(statusBarNotification);
        } else {
            z = this.mIsBlockBannerByQS;
        }
        NotificationListener notificationListener = (NotificationListener) Dependency.get(NotificationListener.class);
        if (statusBarNotification != null && statusBarNotification.getKey() != null && notificationListener.mExtras.get(statusBarNotification.getKey()) != null) {
            if (ColorosPowerUI.VOLUME_ALLOWED.equals(notificationListener.mExtras.get(statusBarNotification.getKey()).getString(ColorosPowerUI.GAME_VOLUME_VOID, statusBarNotification.getKey()))) {
                this.mGameSpaceVolume = true;
            } else {
                this.mGameSpaceVolume = false;
            }
        }
        if (!z || (statusBarNotification != null && statusBarNotification.getKey() != null && this.mGameSpaceVolume)) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, new LogUtil.IDebug() { // from class: com.coloros.systemui.notification.helper.HeadsUpHelper.2
            @Override // com.coloros.common.util.LogUtil.IDebug
            public String debugInfo() {
                return "Notification--suppressForGameSpaceOrSA isSuppress:true isGameMode:" + z2 + " IS_EDGE_PANEL_SUPPORT:" + FeatureOption.isEdgePanelSupport() + " mIsBlockBannerByQS:" + HeadsUpHelper.this.mIsBlockBannerByQS;
            }
        });
        return true;
    }

    public boolean suppressForLongScreenShot() {
        try {
            ColorScreenshotManager screenshotManager = ColorLongshotUtils.getScreenshotManager(this.mContext);
            if (screenshotManager != null) {
                return screenshotManager.isLongshotMode();
            }
            return false;
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "suppressForLongScreenShot: " + e.getMessage());
            return false;
        }
    }

    private boolean suppressForGameSpace(String str) {
        boolean z = this.mInGameSpace && !Arrays.asList(GAME_SPACE_WHITELIST).contains(str);
        if (z) {
            Log.d(TAG, "Notification--" + str + " notification suppressed for GameSpace");
        }
        return z;
    }

    private boolean suppressForSmallApp(String str) {
        SmallApp smallApp;
        return TextUtils.isEmpty(str) || (smallApp = SmallAppUtil.getSmallApp(this.mContext, str)) == null || !smallApp.isNotify() || !smallApp.isBanner();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean inGameSpace() {
        int i = Settings.Global.getInt(this.mContext.getContentResolver(), NAME_GAME_SPACE_MODE, 0);
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--gameSpaceMode" + i);
        return (i & 1) != 0;
    }

    public boolean suppressForCall() {
        int i = Settings.Secure.getInt(this.mContext.getContentResolver(), OPPO_INCALLUI_FLOATING_WINDOW_STATE, 0);
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--suppressForCall show = " + i);
        return i == 1;
    }

    public void setClockRing(boolean z) {
        this.mClockRinging = z;
    }

    public boolean suppressForClock() {
        return this.mClockRinging;
    }

    public void setEnvelopeShow(boolean z) {
        this.mEnvelopeShow = z;
    }

    public boolean suppressForEnvelope() {
        return this.mEnvelopeShow;
    }

    private class GameSpaceObserver extends ContentObserver {
        GameSpaceObserver(Handler handler) {
            super(handler);
        }

        public void observer() {
            HeadsUpHelper.this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor(HeadsUpHelper.NAME_GAME_SPACE_MODE), false, this, -1);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            boolean zInGameSpace = HeadsUpHelper.this.inGameSpace();
            if (HeadsUpHelper.this.mInGameSpace != zInGameSpace) {
                HeadsUpHelper.this.mInGameSpace = zInGameSpace;
            }
            if (HeadsUpHelper.this.mDanmakuHelper == null || HeadsUpHelper.this.mInGameSpace) {
                return;
            }
            HeadsUpHelper.this.mDanmakuHelper.removeDanmakuLayout();
        }
    }

    private class QSNoDisturbObserver extends ContentObserver {
        QSNoDisturbObserver(Handler handler) {
            super(handler);
        }

        public void observer() {
            HeadsUpHelper.this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor("qs_no_disturb"), false, this, -1);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            HeadsUpHelper headsUpHelper = HeadsUpHelper.this;
            headsUpHelper.mIsBlockBannerByQS = headsUpHelper.isBannerBlockedByQS(headsUpHelper.mContext);
        }
    }

    public boolean isThirdPartInCallNotification(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null || statusBarNotification.getNotification().fullScreenIntent == null || !"call".equals(statusBarNotification.getNotification().category) || "com.android.incallui".equals(statusBarNotification.getPackageName()) || "com.google.android.dialer".equals(statusBarNotification.getPackageName())) {
            return false;
        }
        this.mThirdPartTelAppPkg = statusBarNotification.getPackageName();
        return true;
    }

    public String getThirdPartTelAppPkg() {
        return this.mThirdPartTelAppPkg;
    }

    public boolean suppressForThirdPartInCall(StatusBarNotification statusBarNotification) {
        if (statusBarNotification.getNotification().category == null && statusBarNotification.getNotification().fullScreenIntent == null && statusBarNotification.getPackageName().equals(getThirdPartTelAppPkg()) && statusBarNotification.getPackageName().equals(AppInfoUtil.getCurrentTopAppPackageName())) {
            return true;
        }
        return AodConstants.PACKAGE_NAME_MM.equals(statusBarNotification.getPackageName()) && isThirdPartInCallNotification(statusBarNotification) && !AppInfoUtil.getTopIsFullscreen();
    }

    public void initStatus() {
        if (this.mContext != null) {
            this.mIsBlockBannerByQS = isBannerBlockedByQS(this.mContext);
        }
    }
}
