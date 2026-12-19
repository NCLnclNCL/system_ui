package com.coloros.systemui.aod.aodclock.off.notification;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.telecom.TelecomManager;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Display;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.android.internal.statusbar.NotificationVisibility;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.color.support.util.ColorTintUtil;
import com.coloros.common.feature.RealmeFeatureOption;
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
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationLayout extends LinearLayout implements NotificationEntryListener {
    private static final String TAG = "NotificationLayout";
    private List<String> mBlackList;
    private ColorMatrixColorFilter mColorMatrixColorFilter;
    private Context mContext;
    private String mCurvedDisplayCallColor;
    private int mCurvedDisplayCallSwitch;
    private String mCurvedDisplayNotificationColor;
    private int mCurvedDisplayNotificationSwitch;
    private ColorCurvedDisplayView mCurvedDisplayView;
    private Handler mDelayHandler;
    private Handler mHandler;
    private ArrayList<String> mHasShowNotificationList;
    private int mIconColor;
    private int mIconSize;
    private boolean mIsNeedShowNotification;
    private HashMap<String, Integer> mNotiLightRecordMap;
    private int mNotificationIconMargin;
    private ArrayList<String> mPackages;
    private StatusBarNotification mReceivedNotification;
    private ContentResolver mResolver;
    private final Runnable mShowCurvedNotification;
    private TelecomManager mTelecomManager;
    private HashMap<String, View> mViewMap;
    private int mZenMode;
    private int mZenModeCurveDisplay;
    private int mZenModeNotification;

    public NotificationLayout(Context context) {
        this(context, null);
    }

    public NotificationLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public NotificationLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mPackages = new ArrayList<>();
        this.mCurvedDisplayCallSwitch = 0;
        this.mCurvedDisplayNotificationSwitch = 0;
        this.mZenMode = 0;
        this.mZenModeNotification = 0;
        this.mZenModeCurveDisplay = 0;
        this.mIconColor = -1;
        this.mBlackList = null;
        this.mShowCurvedNotification = new Runnable() { // from class: com.coloros.systemui.aod.aodclock.off.notification.NotificationLayout.1
            @Override // java.lang.Runnable
            public void run() {
                boolean zShouldShowOnKeguard = ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).shouldShowOnKeguard(NotificationLayout.this.mReceivedNotification);
                String packageName = NotificationLayout.this.mReceivedNotification.getPackageName();
                LogUtil.normal(LogUtil.TAG_AOD, NotificationLayout.TAG, "CurvedDisplay notification package : " + packageName + " show on keyguard : " + zShouldShowOnKeguard + " ongoing : " + NotificationLayout.this.mReceivedNotification.isOngoing());
                if (!zShouldShowOnKeguard || NotificationLayout.this.mReceivedNotification.isOngoing()) {
                    return;
                }
                AodManager.getInstance(NotificationLayout.this.mContext).acquireWakeLock(10000L);
                NotificationLayout.this.showSideFlashWhenNotification(8000L, false);
                if (!NotificationLayout.this.mNotiLightRecordMap.containsKey(packageName)) {
                    NotificationLayout.this.mNotiLightRecordMap.put(packageName, 1);
                } else {
                    NotificationLayout.this.mNotiLightRecordMap.put(packageName, Integer.valueOf(((Integer) NotificationLayout.this.mNotiLightRecordMap.get(packageName)).intValue() + 1));
                }
            }
        };
        this.mDelayHandler = new Handler() { // from class: com.coloros.systemui.aod.aodclock.off.notification.NotificationLayout.2
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                super.handleMessage(message);
                LogUtil.normal(LogUtil.TAG_AOD, NotificationLayout.TAG, "removeCurvedDisplayView");
                DreamHelper.getInstance().removeCurvedDisplayView(NotificationLayout.this.mCurvedDisplayView);
            }
        };
        this.mContext = context;
        setOrientation(0);
        init();
    }

    private void init() {
        this.mHandler = new Handler();
        this.mResolver = this.mContext.getContentResolver();
        this.mTelecomManager = (TelecomManager) this.mContext.getSystemService("telecom");
        NotificationStateHelper.getInstance().addNotificationEntryListener(this);
        if (!AodFeatureOptions.isExpRegion()) {
            this.mPackages.addAll(Arrays.asList(getResources().getStringArray(R.array.aod_show_packages)));
        }
        if (RealmeFeatureOption.isRealme()) {
            this.mIsNeedShowNotification = AodFeatureOptions.isSupportAod() && !AodData.getInstance(this.mContext).isAodClose() && AodSignatureData.getInstance(getContext()).isShowNotification() && AodData.getInstance(this.mContext).getAodEnableClockOnly() == 0;
        } else {
            this.mIsNeedShowNotification = AodFeatureOptions.isSupportAod() && !AodData.getInstance(this.mContext).isAodClose() && AodData.getInstance(this.mContext).getAodEnableNotification() == 1 && AodData.getInstance(this.mContext).getAodEnableClockOnly() == 0;
        }
        if (this.mIsNeedShowNotification) {
            this.mIconSize = getContext().getResources().getDimensionPixelSize(R.dimen.aod_notification_icon_size);
            this.mNotificationIconMargin = getResources().getDimensionPixelOffset(R.dimen.aod_notification_icon_margin);
            this.mHasShowNotificationList = new ArrayList<>();
            ColorMatrix colorMatrix = new ColorMatrix();
            colorMatrix.setSaturation(0.0f);
            this.mColorMatrixColorFilter = new ColorMatrixColorFilter(colorMatrix);
            this.mViewMap = new HashMap<>();
            this.mIconColor = AodClockHelper.getInstance().getTextColorForLockScreen(this.mContext);
            setVisibility(0);
            LogUtil.normal(LogUtil.TAG_AOD, TAG, " expRegion = " + AodFeatureOptions.isExpRegion());
        } else {
            setVisibility(8);
        }
        if (AodFeatureOptions.isSupportCurvedDisplay()) {
            this.mCurvedDisplayNotificationSwitch = Settings.Global.getInt(this.mResolver, AodConstants.CURVED_DISPLAY_NOTIFICATION_SWITCH, 0);
            this.mZenMode = Settings.Global.getInt(this.mResolver, "zen_mode", 0);
            this.mZenModeNotification = Settings.Secure.getIntForUser(this.mResolver, AodConstants.ZEN_SUPPRESSED_EFFECT_NOTIFICATION_LIST, 0, ActivityManager.getCurrentUser());
            this.mZenModeCurveDisplay = Settings.Secure.getIntForUser(this.mResolver, AodConstants.ZEN_SUPPRESSED_EFFECT_CURVED_DISPALY, 0, ActivityManager.getCurrentUser());
            AodData.getInstance(this.mContext).setCurvedDisplaySwitchOn(this.mCurvedDisplayNotificationSwitch == 1);
        }
        if (AodFeatureOptions.isSupportCurvedDisplay() && AodData.getInstance(this.mContext).isCurvedDisplaySwitchOn()) {
            initCurvedDisplayData();
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "CurvedDisplay switch: inCall : " + this.mCurvedDisplayCallSwitch + " notification : " + this.mCurvedDisplayNotificationSwitch + " CurvedDisplay color: inCall : " + this.mCurvedDisplayCallColor + " notification : " + this.mCurvedDisplayNotificationColor);
        }
        if (RealmeFeatureOption.isRealme()) {
            this.mBlackList = AodSignatureData.getInstance(getContext()).getBlackList();
        }
    }

    private boolean isShowNotificationOnRealmeWithBlacklist(String str) {
        List<String> list = this.mBlackList;
        return list == null || !list.contains(str);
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

    public void onNotificationLayoutDestroy() {
        if (AodFeatureOptions.isSupportCurvedDisplay() && AodData.getInstance(this.mContext).isCurvedDisplaySwitchOn()) {
            CommonUtils.dcsOnShowCurvedDisplayForNotification(this.mContext, this.mNotiLightRecordMap);
        }
        NotificationStateHelper.getInstance().removeNotificationEntryListener(this);
        AodData.getInstance(this.mContext).setShowingCurvedDisplay(false);
        if (this.mHandler.hasCallbacks(this.mShowCurvedNotification)) {
            this.mHandler.removeCallbacks(this.mShowCurvedNotification);
        }
        if (this.mCurvedDisplayView != null) {
            this.mCurvedDisplayView = null;
        }
    }

    public void clearNotificationView() {
        removeAllViews();
        ArrayList<String> arrayList = this.mHasShowNotificationList;
        if (arrayList != null) {
            arrayList.clear();
        }
        HashMap<String, View> map = this.mViewMap;
        if (map != null) {
            map.clear();
        }
    }

    public void updateCurrentNotification() {
        List<NotificationEntry> notificationsForCurrentUser;
        if (checkStatus() || (notificationsForCurrentUser = NotificationStateHelper.getInstance().getNotificationsForCurrentUser()) == null || notificationsForCurrentUser.size() == 0 || !this.mIsNeedShowNotification) {
            return;
        }
        AodManager.getInstance(this.mContext).acquireWakeLock(3000L);
        AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
        for (NotificationEntry notificationEntry : notificationsForCurrentUser) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "has notification when screen off  package: " + notificationEntry.notification.getPackageName() + " id: " + notificationEntry.notification.getId() + " ongoing: " + notificationEntry.notification.isOngoing());
            if (RealmeFeatureOption.isRealme()) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "AOD updateNotification = " + notificationEntry.notification.getPackageName());
                if (isShowNotificationOnRealmeWithBlacklist(notificationEntry.notification.getPackageName()) && isNeedUpdate(notificationEntry.notification)) {
                    updateNotificationView(notificationEntry.notification);
                }
            } else if (AodFeatureOptions.isExpRegion()) {
                if (isNeedUpdate(notificationEntry.notification)) {
                    updateNotificationView(notificationEntry.notification);
                }
            } else if (this.mPackages.contains(notificationEntry.notification.getPackageName()) && isNeedUpdate(notificationEntry.notification)) {
                updateNotificationView(notificationEntry.notification);
            }
        }
        if (AodData.getInstance(this.mContext).isFirstTimeInAod()) {
            return;
        }
        AodClockHelper.getInstance().setAodSuspendState();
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
        if (TextUtils.equals(AodConstants.PACKAGE_NAME_LOGCAT, packageName)) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "receive notification  package: " + this.mReceivedNotification.getPackageName() + " id: " + this.mReceivedNotification.getId() + " isForegroundService: " + this.mReceivedNotification.getNotification().isForegroundService() + " ongoing: " + this.mReceivedNotification.isOngoing());
        if (this.mReceivedNotification.getNotification().isForegroundService()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotification: return for foreground service");
            return;
        }
        if (this.mReceivedNotification.getUser().getIdentifier() == CommonUtils.getSystemUserId() || (CommonUtils.getSystemUserId() == 0 && this.mReceivedNotification.getUser().getIdentifier() == 999)) {
            showCurvedView(packageName, this.mReceivedNotification.getId());
        }
        if (checkStatus()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "onReceiveNotification: checkStatus return");
            return;
        }
        ArrayList<String> arrayList = this.mHasShowNotificationList;
        if (arrayList == null) {
            return;
        }
        if (arrayList.contains(packageName)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotificationView: " + packageName + " is already show, return!");
            return;
        }
        if (RealmeFeatureOption.isRealme()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotification: don't need to update for realme");
            if (!isShowNotificationOnRealmeWithBlacklist(packageName) || !isNeedUpdate(this.mReceivedNotification)) {
                return;
            }
        } else if (AodFeatureOptions.isExpRegion()) {
            if (!isNeedUpdate(this.mReceivedNotification)) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotification: don't need to update for exp");
                return;
            }
        } else if (!this.mPackages.contains(packageName) || !isNeedUpdate(this.mReceivedNotification)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotification: don't need to update");
            return;
        }
        List<NotificationEntry> notificationsForCurrentUser = NotificationStateHelper.getInstance().getNotificationsForCurrentUser();
        if (notificationsForCurrentUser == null || notificationsForCurrentUser.size() == 0 || !this.mIsNeedShowNotification || AodData.getInstance(this.mContext).isAodDelayState()) {
            return;
        }
        this.mHasShowNotificationList.clear();
        this.mViewMap.clear();
        removeAllViews();
        AodManager.getInstance(this.mContext).acquireWakeLock(3000L);
        AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
        for (NotificationEntry notificationEntry2 : notificationsForCurrentUser) {
            if (RealmeFeatureOption.isRealme()) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "AOD updateNotification : " + notificationEntry2.notification.getPackageName());
                if (isShowNotificationOnRealmeWithBlacklist(notificationEntry2.notification.getPackageName()) && isNeedUpdate(notificationEntry2.notification)) {
                    updateNotificationView(notificationEntry2.notification);
                }
            } else if (AodFeatureOptions.isExpRegion()) {
                if (isNeedUpdate(notificationEntry2.notification)) {
                    updateNotificationView(notificationEntry2.notification);
                }
            } else if (this.mPackages.contains(notificationEntry2.notification.getPackageName()) && isNeedUpdate(notificationEntry2.notification)) {
                updateNotificationView(notificationEntry2.notification);
            }
        }
        if (AodData.getInstance(this.mContext).isFirstTimeInAod()) {
            return;
        }
        AodClockHelper.getInstance().setAodSuspendState();
    }

    @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
    public void onEntryRemoved(NotificationEntry notificationEntry, NotificationVisibility notificationVisibility, boolean z) {
        if (this.mHasShowNotificationList == null) {
            return;
        }
        String packageName = notificationEntry.notification.getPackageName();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onRemoveNotification: notification is " + packageName);
        if (!this.mHasShowNotificationList.contains(packageName)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "onRemoveNotification: can't remove because this notification has not show");
            return;
        }
        List<NotificationEntry> notificationsForCurrentUser = NotificationStateHelper.getInstance().getNotificationsForCurrentUser();
        if (notificationsForCurrentUser != null && notificationsForCurrentUser.size() > 0) {
            Iterator<NotificationEntry> it = notificationsForCurrentUser.iterator();
            while (it.hasNext()) {
                if (TextUtils.equals(it.next().notification.getPackageName(), packageName)) {
                    return;
                }
            }
        }
        if (this.mHasShowNotificationList.size() < 6) {
            removeNotificationView(packageName);
            return;
        }
        this.mHasShowNotificationList.clear();
        this.mViewMap.clear();
        removeAllViews();
        if (!this.mIsNeedShowNotification || AodData.getInstance(this.mContext).isAodDelayState()) {
            return;
        }
        AodManager.getInstance(this.mContext).acquireWakeLock(3000L);
        AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
        if (notificationsForCurrentUser != null) {
            for (NotificationEntry notificationEntry2 : notificationsForCurrentUser) {
                if (isNeedUpdate(notificationEntry2.notification)) {
                    updateNotificationView(notificationEntry2.notification);
                }
            }
        }
        if (AodData.getInstance(this.mContext).isFirstTimeInAod()) {
            return;
        }
        AodClockHelper.getInstance().setAodSuspendState();
    }

    private boolean isNeedUpdate(StatusBarNotification statusBarNotification) {
        if (!AodData.getInstance(this.mContext).isAodIsInShow() || this.mHasShowNotificationList == null) {
            return false;
        }
        String packageName = statusBarNotification.getPackageName();
        if (TextUtils.equals(AodConstants.PACKAGE_NAME_LOGCAT, packageName)) {
            return false;
        }
        if (!this.mHasShowNotificationList.contains(packageName)) {
            return true;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotificationView: " + packageName + " is already show, return!");
        return false;
    }

    private boolean checkStatus() {
        return !AodData.getInstance(this.mContext).isAodIsInShow() || checkIfInCall();
    }

    private void updateNotificationView(StatusBarNotification statusBarNotification) {
        Drawable drawableForCustomizeApp;
        String packageName = statusBarNotification.getPackageName();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotificationView: packageName is " + packageName);
        ImageView imageView = new ImageView(this.mContext);
        int i = this.mIconSize;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i, i);
        layoutParams.gravity = 16;
        if (this.mHasShowNotificationList.size() != 0) {
            layoutParams.setMarginStart(this.mNotificationIconMargin);
        }
        this.mHasShowNotificationList.add(packageName);
        if (this.mHasShowNotificationList.size() >= 6) {
            drawableForCustomizeApp = this.mContext.getDrawable(R.drawable.aod_clock_ellipsis_icon);
        } else if (TextUtils.equals(packageName, AodConstants.PACKAGE_NAME_CONTACTS)) {
            drawableForCustomizeApp = getDrawableForCustomizeApp(packageName);
            if (drawableForCustomizeApp == null) {
                drawableForCustomizeApp = CommonUtils.getApplicationIcon(this.mContext, AodConstants.PACKAGE_NAME_PHONE);
            }
        } else if (TextUtils.equals(packageName, AodConstants.PACKAGE_NAME_PHONE) && KeyguardUtils.isSystemFbeMode(this.mContext)) {
            drawableForCustomizeApp = null;
        } else {
            drawableForCustomizeApp = getDrawableForCustomizeApp(packageName);
            if (drawableForCustomizeApp == null) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotificationView: get desktop icon drawable");
                drawableForCustomizeApp = CommonUtils.getApplicationIcon(this.mContext, packageName);
            }
        }
        if (drawableForCustomizeApp == null) {
            this.mHasShowNotificationList.remove(packageName);
            return;
        }
        if (AodFeatureOptions.isSupportRamLessAod()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNotificationView: this screen is support ramless");
            drawableForCustomizeApp.setColorFilter(this.mColorMatrixColorFilter);
        }
        imageView.setImageDrawable(drawableForCustomizeApp);
        if (this.mHasShowNotificationList.size() <= 6) {
            addView(imageView, layoutParams);
        }
        if (this.mViewMap.containsKey(packageName)) {
            return;
        }
        this.mViewMap.put(packageName, imageView);
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    private Drawable getDrawableForCustomizeApp(String str) {
        Drawable drawable;
        if (AodFeatureOptions.isExpRegion()) {
            return null;
        }
        byte b = -1;
        switch (str.hashCode()) {
            case -973170826:
                if (str.equals(AodConstants.PACKAGE_NAME_MM)) {
                    b = 2;
                }
                break;
            case -845193793:
                if (str.equals(AodConstants.PACKAGE_NAME_CONTACTS)) {
                    b = 0;
                }
                break;
            case -695601689:
                if (str.equals(AodConstants.PACKAGE_NAME_MMS)) {
                    b = 3;
                }
                break;
            case 361910168:
                if (str.equals(AodConstants.PACKAGE_NAME_QQ)) {
                    b = 1;
                }
                break;
        }
        if (b == 0) {
            drawable = getResources().getDrawable(R.drawable.aod_notification_tel, null);
        } else if (b == 1) {
            drawable = getResources().getDrawable(R.drawable.aod_notification_qq, null);
        } else if (b == 2) {
            drawable = getResources().getDrawable(R.drawable.aod_notification_wechat, null);
        } else if (b == 3) {
            drawable = getResources().getDrawable(R.drawable.aod_notification_message, null);
        } else {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "getDrawableForCustomizeApp: pacekageName is others");
            drawable = null;
        }
        if (drawable == null) {
            return null;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "getDrawableForCustomizeApp: start tint drawable");
        return ColorTintUtil.tintDrawable(drawable, this.mIconColor);
    }

    private void removeNotificationView(String str) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "removeNotificationView: packageName is " + str);
        if (TextUtils.isEmpty(str) || checkStatus()) {
            return;
        }
        AodManager.getInstance(this.mContext).acquireWakeLock(500L);
        AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
        this.mHasShowNotificationList.remove(str);
        removeView(this.mViewMap.get(str));
        this.mViewMap.remove(str);
        AodClockHelper.getInstance().setAodSuspendState();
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
        Display display = getDisplay();
        if (display == null) {
            return;
        }
        if (display.getState() == 1) {
            AodClockHelper.getInstance().updateAodDozeStateAndStart(4);
            this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.off.notification.-$$Lambda$NotificationLayout$9vtmLIly6xvOj5O7SmSQHu43V2Y
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$addSideFlash$0$NotificationLayout();
                }
            }, 100L);
        } else {
            DreamHelper.getInstance().addCurvedDisplayView(this.mCurvedDisplayView);
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "addCurvedDisplayView");
    }

    public /* synthetic */ void lambda$addSideFlash$0$NotificationLayout() {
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
        if (RealmeFeatureOption.isRealme() && !isShowNotificationOnRealmeWithBlacklist(str)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "showCurvedView: don't need to show curved view with blackList");
            return;
        }
        if (!AodFeatureOptions.isExpRegion() && !this.mPackages.contains(str)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "showCurvedView: don't need to show curved view");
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
            this.mHandler.postDelayed(this.mShowCurvedNotification, 400L);
        }
    }
}
