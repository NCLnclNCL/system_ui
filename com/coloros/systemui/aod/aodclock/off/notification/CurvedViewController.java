package com.coloros.systemui.aod.aodclock.off.notification;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.telecom.TelecomManager;
import android.text.TextUtils;
import android.view.Display;
import com.android.internal.statusbar.NotificationVisibility;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.helper.NotificationStateHelper;
import com.coloros.systemui.aod.aodclock.off.widget.ColorCurvedDisplayView;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.aod.common.DreamHelper;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class CurvedViewController implements NotificationEntryListener {
    private static final String TAG = "CurvedViewController";
    private Context mContext;
    private String mCurvedDisplayCallColor;
    private String mCurvedDisplayNotificationColor;
    private ColorCurvedDisplayView mCurvedDisplayView;
    private Handler mHandler;
    private boolean mIsNeedShowNotification;
    private HashMap<String, Integer> mNotiLightRecordMap;
    private StatusBarNotification mReceivedNotification;
    private ContentResolver mResolver;
    private TelecomManager mTelecomManager;
    private ArrayList<String> mPackages = new ArrayList<>();
    private int mCurvedDisplayNotificationSwitch = 0;
    private int mZenMode = 0;
    private int mZenModeNotification = 0;
    private int mZenModeCurveDisplay = 0;
    private final Runnable mShowCurvedNotification = new Runnable() { // from class: com.coloros.systemui.aod.aodclock.off.notification.CurvedViewController.1
        @Override // java.lang.Runnable
        public void run() {
            boolean zShouldShowOnKeguard = ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).shouldShowOnKeguard(CurvedViewController.this.mReceivedNotification);
            String packageName = CurvedViewController.this.mReceivedNotification.getPackageName();
            if (!zShouldShowOnKeguard || CurvedViewController.this.mReceivedNotification.isOngoing()) {
                return;
            }
            AodManager.getInstance(CurvedViewController.this.mContext).acquireWakeLock(10000L);
            CurvedViewController.this.showSideFlashWhenNotification(8000L, false);
            if (!CurvedViewController.this.mNotiLightRecordMap.containsKey(packageName)) {
                CurvedViewController.this.mNotiLightRecordMap.put(packageName, 1);
            } else {
                CurvedViewController.this.mNotiLightRecordMap.put(packageName, Integer.valueOf(((Integer) CurvedViewController.this.mNotiLightRecordMap.get(packageName)).intValue() + 1));
            }
        }
    };
    private Handler mDelayHandler = new Handler() { // from class: com.coloros.systemui.aod.aodclock.off.notification.CurvedViewController.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            LogUtil.normal(LogUtil.TAG_AOD, CurvedViewController.TAG, "removeCurvedDisplayView");
            DreamHelper.getInstance().removeCurvedDisplayView(CurvedViewController.this.mCurvedDisplayView);
        }
    };

    public CurvedViewController(Context context) {
        this.mContext = context;
        init();
    }

    private void init() {
        this.mHandler = new Handler();
        this.mResolver = this.mContext.getContentResolver();
        this.mTelecomManager = (TelecomManager) this.mContext.getSystemService("telecom");
        NotificationStateHelper.getInstance().addNotificationEntryListener(this);
        if (!AodFeatureOptions.isExpRegion()) {
            this.mPackages.addAll(Arrays.asList(this.mContext.getResources().getStringArray(R.array.aod_show_packages)));
        }
        this.mIsNeedShowNotification = AodFeatureOptions.isSupportAod() && !AodData.getInstance(this.mContext).isAodClose() && AodSignatureData.getInstance(this.mContext).isShowSignature();
        if (AodFeatureOptions.isSupportCurvedDisplay()) {
            this.mCurvedDisplayNotificationSwitch = Settings.Global.getInt(this.mResolver, AodConstants.CURVED_DISPLAY_NOTIFICATION_SWITCH, 0);
            this.mZenMode = Settings.Global.getInt(this.mResolver, "zen_mode", 0);
            this.mZenModeCurveDisplay = Settings.Secure.getIntForUser(this.mResolver, AodConstants.ZEN_SUPPRESSED_EFFECT_CURVED_DISPALY, 0, ActivityManager.getCurrentUser());
            AodData.getInstance(this.mContext).setCurvedDisplaySwitchOn(this.mCurvedDisplayNotificationSwitch == 1);
        }
        if (AodFeatureOptions.isSupportCurvedDisplay() && AodData.getInstance(this.mContext).isCurvedDisplaySwitchOn()) {
            initCurvedDisplayData();
        }
    }

    private void initWaveView(boolean z) {
        this.mCurvedDisplayView = new ColorCurvedDisplayView(this.mContext, z ? this.mCurvedDisplayCallColor : this.mCurvedDisplayNotificationColor);
    }

    private void initCurvedDisplayData() {
        this.mCurvedDisplayCallColor = Settings.Global.getString(this.mResolver, AodConstants.CURVED_DISPLAY_INCOMING_CALL_COLOR);
        if (this.mCurvedDisplayCallColor == null) {
            this.mCurvedDisplayCallColor = "red";
        }
        this.mCurvedDisplayNotificationColor = Settings.Global.getString(this.mResolver, AodConstants.CURVED_DISPLAY_NOTIFICATION_COLOR);
        if (this.mCurvedDisplayNotificationColor == null) {
            this.mCurvedDisplayNotificationColor = "red";
        }
        this.mNotiLightRecordMap = new HashMap<>();
    }

    public void onViewDestroy() {
        if (AodFeatureOptions.isSupportCurvedDisplay() && AodData.getInstance(this.mContext).isCurvedDisplaySwitchOn()) {
            CommonUtils.dcsOnShowCurvedDisplayForNotification(this.mContext, this.mNotiLightRecordMap);
        }
        NotificationStateHelper.getInstance().removeNotificationEntryListener(this);
        if (this.mDelayHandler.hasMessagesOrCallbacks()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "removeCurvedDisplayView");
            this.mDelayHandler.removeCallbacksAndMessages(null);
            DreamHelper.getInstance().removeCurvedDisplayView(this.mCurvedDisplayView);
        }
        AodData.getInstance(this.mContext).setShowingCurvedDisplay(false);
        if (this.mHandler.hasCallbacks(this.mShowCurvedNotification)) {
            this.mHandler.removeCallbacks(this.mShowCurvedNotification);
        }
        if (this.mCurvedDisplayView != null) {
            this.mCurvedDisplayView = null;
        }
    }

    @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
    public void onEntryReinflated(NotificationEntry notificationEntry) {
        updateNotification(notificationEntry);
    }

    @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
    public void onNotificationAdded(NotificationEntry notificationEntry) {
        updateNotification(notificationEntry);
    }

    private void updateNotification(NotificationEntry notificationEntry) {
        this.mReceivedNotification = notificationEntry.notification;
        String packageName = this.mReceivedNotification.getPackageName();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, " updateNotification = " + packageName);
        if (TextUtils.equals(AodConstants.PACKAGE_NAME_LOGCAT, packageName)) {
            return;
        }
        if (this.mReceivedNotification.getNotification().isForegroundService()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotification: return for foreground service");
            return;
        }
        if (this.mReceivedNotification.getUser().getIdentifier() == CommonUtils.getSystemUserId() || (CommonUtils.getSystemUserId() == 0 && this.mReceivedNotification.getUser().getIdentifier() == 999)) {
            showCurvedView(packageName, this.mReceivedNotification.getId());
        }
    }

    @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
    public void onEntryRemoved(NotificationEntry notificationEntry, NotificationVisibility notificationVisibility, boolean z) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, " onEntryRemoved = " + notificationEntry.notification.getPackageName());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSideFlashWhenNotification(long j, boolean z) {
        if (checkIfInCall()) {
            return;
        }
        this.mDelayHandler.removeCallbacksAndMessages(null);
        if (!AodData.getInstance(this.mContext).isShowingCurvedDisplay()) {
            AodData.getInstance(this.mContext).setShowingCurvedDisplay(true);
            addSideFlash(z);
        }
        this.mDelayHandler.sendEmptyMessageDelayed(0, j);
    }

    private void addSideFlash(boolean z) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "addSideFlash");
        initWaveView(z);
        Display display = this.mContext.getDisplay();
        if (display == null) {
            return;
        }
        if (display.getState() == 1) {
            AodClockHelper.getInstance().updateAodDozeStateAndStart(4);
            this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.off.notification.-$$Lambda$CurvedViewController$9acSsC60QvFiR2L7sS559IkAElk
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$addSideFlash$0$CurvedViewController();
                }
            }, 100L);
        } else {
            DreamHelper.getInstance().addCurvedDisplayView(this.mCurvedDisplayView);
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "addCurvedDisplayView");
    }

    public /* synthetic */ void lambda$addSideFlash$0$CurvedViewController() {
        DreamHelper.getInstance().addCurvedDisplayView(this.mCurvedDisplayView);
    }

    private boolean checkIfInCall() {
        TelecomManager telecomManager;
        return this.mContext.checkSelfPermission("android.permission.READ_PHONE_STATE") == 0 && (telecomManager = this.mTelecomManager) != null && telecomManager.isInCall();
    }

    private void showCurvedView(String str, int i) {
        if (TextUtils.isEmpty(str) || !AodFeatureOptions.isSupportCurvedDisplay() || this.mCurvedDisplayNotificationSwitch != 1 || str.equals(AodConstants.INCALLUI_PACKAGE_NAME) || str.equals(AodConstants.EXP_INCALLUI_PACKAGE_NAME)) {
            return;
        }
        if (this.mZenMode == 1 && (this.mZenModeNotification != 1 || this.mZenModeCurveDisplay != 1)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "is zenmode refuse curved display ");
            return;
        }
        if (str.equals(AodConstants.PACKAGE_NAME_MM) && i == 40) {
            return;
        }
        if (TextUtils.equals(str, AodConstants.PACKAGE_NAME_QQ) && (i == 2130840368 || i == 129)) {
            return;
        }
        if (AodData.getInstance(this.mContext).isShowingCurvedDisplay()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "is showing  notification anamation " + str);
            return;
        }
        if (checkIfInCall()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "isInCall,don't show notification curved display");
        } else {
            AodManager.getInstance(this.mContext).acquireWakeLock(3000L);
            this.mHandler.postDelayed(this.mShowCurvedNotification, 400L);
        }
    }
}
