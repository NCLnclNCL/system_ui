package com.coloros.systemui.aod.aodclock.helper;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Trace;
import android.text.TextUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureConstants;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.util.AodThreadUtil;
import com.coloros.systemui.aod.aodclock.util.AodUploadStatistic;
import com.coloros.systemui.aod.aodclock.util.CalendarUtils;
import com.coloros.systemui.aod.focusmode.FocusConstants;
import com.coloros.systemui.aod.focusmode.FocusUtils;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class AodStateHelper {
    private static final int DELAY_MILLIS = 100;
    private static final String TAG = "AodStateHelper";
    private static AodStateHelper sAodStateHelper;
    private Context mContext;
    private KeyguardUpdateMonitorCallback mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.1
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onResolutionChanged() {
            if (AodThreadUtil.hasCallbacksInWorkThread(AodStateHelper.this.mAodRegionRunnable)) {
                AodThreadUtil.removeCallbacksInWorkThread(AodStateHelper.this.mAodRegionRunnable);
            }
            AodThreadUtil.runOnWorkThreadDelay(AodStateHelper.this.mAodRegionRunnable, 100L);
        }
    };
    private Runnable mAodRegionRunnable = new Runnable() { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.2
        @Override // java.lang.Runnable
        public void run() {
            AodData.getInstance(AodStateHelper.this.mContext).initAodRegion();
        }
    };
    private ContentObserver mAodTimeSetBeginHourObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mAodTimeSetBeginHourObserver: ");
            AodData.getInstance(AodStateHelper.this.mContext).setBeginHour(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_SET_TIME_BEGIN_HOUR, 0));
            AodStateHelper.this.uploadAodTimeSettings();
        }
    };
    private ContentObserver mAodTimeSetBeginMinObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.4
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mAodTimeSetBeginMinObserver: ");
            AodData.getInstance(AodStateHelper.this.mContext).setBeginMin(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_SET_TIME_BEGIN_MIN, 0));
            AodStateHelper.this.uploadAodTimeSettings();
        }
    };
    private ContentObserver mAodTimeSetEndHourObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.5
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mAodTimeSetEndHourObserver: ");
            AodData.getInstance(AodStateHelper.this.mContext).setEndHour(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_SET_TIME_END_HOUR, 0));
            AodStateHelper.this.uploadAodTimeSettings();
        }
    };
    private ContentObserver mAodTimeSetEndMinObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.6
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mAodTimeSetEndMinObserver: ");
            AodData.getInstance(AodStateHelper.this.mContext).setEndMin(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_SET_TIME_END_MIN, 0));
            AodStateHelper.this.uploadAodTimeSettings();
        }
    };
    private ContentObserver mAodTimeSetObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.7
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mAodTimeSetObserver: ");
            int secureIntValue = MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_USER_SET_TIME, 0);
            AodUploadStatistic.uploadAodUserSetTime(AodStateHelper.this.mContext, secureIntValue == 1 ? AodUploadStatistic.STATUS_ON : AodUploadStatistic.STATUS_OFF);
            AodData.getInstance(AodStateHelper.this.mContext).setAodEnableTime(secureIntValue);
        }
    };
    private ContentObserver mFocusSetObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.8
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mFocusSetObserver: ");
            AodStateHelper.this.setAodEnableState();
        }
    };
    private ContentObserver mAodImmediateObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.9
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int secureIntValue = MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_ENABLE_IMMEDIATE, 0);
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mAodImmediateObserver: immediate " + secureIntValue);
            AodUploadStatistic.uploadAodEnableImmediate(AodStateHelper.this.mContext, secureIntValue == 1 ? AodUploadStatistic.STATUS_ON : AodUploadStatistic.STATUS_OFF);
            AodData.getInstance(AodStateHelper.this.mContext).setAodEnableImmediate(secureIntValue);
            AodStateHelper.this.setAodEnableState();
        }
    };
    private ContentObserver mAodClockModeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.10
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int secureIntValue = MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_CLOCK_MODE, 16);
            AodUploadStatistic.uploadAodClockMode(AodStateHelper.this.mContext, String.valueOf(secureIntValue));
            AodData.getInstance(AodStateHelper.this.mContext).setAodClockMode(secureIntValue);
        }
    };
    private ContentObserver mAodClockOnlyObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.11
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int secureIntValue = MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_ENABLE_CLOCK_ONLY, 0);
            AodUploadStatistic.uploadAodEnableClockOnly(AodStateHelper.this.mContext, secureIntValue == 1 ? AodUploadStatistic.STATUS_ON : AodUploadStatistic.STATUS_OFF);
            AodData.getInstance(AodStateHelper.this.mContext).setAodEnableClockOnly(secureIntValue);
        }
    };
    private ContentObserver mAodDateModeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.12
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int secureIntValue = MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodConstants.AOD_ENABLE_DATE_MODE, 0);
            AodUploadStatistic.uploadAodEnableDateMode(AodStateHelper.this.mContext, String.valueOf(secureIntValue));
            AodData.getInstance(AodStateHelper.this.mContext).setAodEnableDateMode(secureIntValue);
        }
    };
    private ContentObserver mAodCurvedDisplayNotificationObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.13
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            LogUtil.normal(LogUtil.TAG_AOD, AodStateHelper.TAG, "mAodCurvedDisplayNotificationObserver: ");
            int globalIntValue = MultiUserContentHelper.getGlobalIntValue(AodStateHelper.this.mContext, AodConstants.CURVED_DISPLAY_NOTIFICATION_SWITCH, 0);
            AodUploadStatistic.uploadCurvedDisplayNotificationSwitch(AodStateHelper.this.mContext, globalIntValue == 1 ? AodUploadStatistic.STATUS_ON : AodUploadStatistic.STATUS_OFF);
            AodData.getInstance(AodStateHelper.this.mContext).setCurvedDisplaySwitchOn(globalIntValue == 1);
            AodStateHelper.this.setAodEnableState();
        }
    };
    private ContentObserver mAodRealmeClockObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.14
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).enableShowClock(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_CLOCK_SETTING, 1) == 1);
        }
    };
    private ContentObserver mAodRealmeDateObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.15
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).enableShowDate(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_DATE_SETTING, 1) == 1);
        }
    };
    private ContentObserver mAodRealmeDateWayObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.16
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).setShowDateWay(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_DATE_SELECT_SETTING, 0));
        }
    };
    private ContentObserver mAodRealmeNotificationObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.17
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).enableShowNotification(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_NOTIFICATION_SETTING, 1) == 1);
        }
    };
    private ContentObserver mAodRealmeBatteryObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.18
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).enableShowBattery(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_BETTERY_SETTING, 1) == 1);
        }
    };
    private ContentObserver mAodSignatureTextObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.19
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).setSignatureText(MultiUserContentHelper.getSecureStringValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_TEXT, -2));
        }
    };
    private ContentObserver mAodBlackListObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.20
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            String[] strArrSplit;
            String secureStringValue = MultiUserContentHelper.getSecureStringValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_NOTIFICATION_PACKAGE_SETTING, -2);
            ArrayList arrayList = new ArrayList();
            if (!TextUtils.isEmpty(secureStringValue) && secureStringValue.length() > 0 && (strArrSplit = secureStringValue.split(NavigationBarInflaterView.BUTTON_SEPARATOR)) != null && strArrSplit.length > 0) {
                for (String str : strArrSplit) {
                    arrayList.add(str);
                }
            }
            AodSignatureData.getInstance(AodStateHelper.this.mContext).setBlackList(arrayList);
        }
    };
    private ContentObserver mAodSignatureObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.21
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).enableShowSignature(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_SETTING, 0) == 1);
        }
    };
    private ContentObserver mAodColorObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.22
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).setSignatureColorIndex(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_COLOR_INDEX, 9));
        }
    };
    private ContentObserver mAodAlignTypeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.23
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).setAlignType(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_ALIGN_TYPE_INDEX, 3));
        }
    };
    private ContentObserver mAodFontSizeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.24
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).setSignatureTextSizeIndex(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_FONT_SZIE_INDEX, 4));
        }
    };
    private ContentObserver mAodFontTypeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.helper.AodStateHelper.25
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AodSignatureData.getInstance(AodStateHelper.this.mContext).setFontTypeface(MultiUserContentHelper.getSecureIntValue(AodStateHelper.this.mContext, AodSignatureConstants.KEY_AOD_REALME_TYPE_FACE_INDEX, 0));
        }
    };

    public static AodStateHelper getInstance(Context context) {
        if (sAodStateHelper == null) {
            sAodStateHelper = new AodStateHelper(context);
        }
        return sAodStateHelper;
    }

    private AodStateHelper(Context context) {
        this.mContext = context;
        AodThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.helper.-$$Lambda$AodStateHelper$EwEsgwCIrg_NC7z_Gls8FYt6v9w
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.init();
            }
        });
        if (AodFeatureOptions.isSupportAod()) {
            KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void init() {
        Trace.traceBegin(8L, "AodStateHelper init ");
        AodData.getInstance(this.mContext).initAodData();
        registerAodState();
        if (RealmeFeatureOption.isRealme()) {
            AodSignatureData.getInstance(this.mContext).initAodData();
            registerAodSignatureState();
        }
        AodData.getInstance(this.mContext).setAodEnableImmediate(MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_IMMEDIATE, 0));
        setAodEnableState();
        Trace.traceEnd(8L);
    }

    private void registerAodState() {
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_ENABLE_IMMEDIATE), false, this.mAodImmediateObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_USER_SET_TIME), false, this.mAodTimeSetObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(FocusConstants.SETTINGS_FOCUS_CLOCK_SWITCH), false, this.mFocusSetObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_CLOCK_MODE), false, this.mAodClockModeObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_ENABLE_CLOCK_ONLY), false, this.mAodClockOnlyObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_ENABLE_DATE_MODE), false, this.mAodDateModeObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_SET_TIME_BEGIN_HOUR), false, this.mAodTimeSetBeginHourObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_SET_TIME_BEGIN_MIN), false, this.mAodTimeSetBeginMinObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_SET_TIME_END_HOUR), false, this.mAodTimeSetEndHourObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodConstants.AOD_SET_TIME_END_MIN), false, this.mAodTimeSetEndMinObserver, -2);
        if (AodFeatureOptions.isSupportCurvedDisplay()) {
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getGlobalUri(AodConstants.CURVED_DISPLAY_NOTIFICATION_SWITCH), false, this.mAodCurvedDisplayNotificationObserver, -2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uploadAodTimeSettings() {
        AodUploadStatistic.uploadAodTimeSettings(this.mContext, CalendarUtils.getUserSetTime(MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_BEGIN_HOUR, 0), MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_BEGIN_MIN, 0), MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_END_HOUR, 0), MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_END_MIN, 0)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAodEnableState() {
        boolean z = AodFeatureOptions.isSupportCurvedDisplay() && MultiUserContentHelper.getGlobalIntValue(this.mContext, AodConstants.CURVED_DISPLAY_NOTIFICATION_SWITCH, 0) == 1;
        if (FocusUtils.isShowFocusClock(this.mContext) || MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_IMMEDIATE, 0) == 1 || z) {
            AodUploadStatistic.uploadAodEnable(this.mContext, AodUploadStatistic.STATUS_ON);
            AodData.getInstance(this.mContext).setAodEnable(1);
            MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_ENABLE, 1);
        } else {
            AodUploadStatistic.uploadAodEnable(this.mContext, AodUploadStatistic.STATUS_OFF);
            AodData.getInstance(this.mContext).setAodEnable(0);
            MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_ENABLE, 0);
        }
    }

    private void registerAodSignatureState() {
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_CLOCK_SETTING), false, this.mAodRealmeClockObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_DATE_SETTING), false, this.mAodRealmeDateObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_DATE_SELECT_SETTING), false, this.mAodRealmeDateWayObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_NOTIFICATION_SETTING), false, this.mAodRealmeNotificationObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_BETTERY_SETTING), false, this.mAodRealmeBatteryObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_TEXT), false, this.mAodSignatureTextObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_NOTIFICATION_PACKAGE_SETTING), false, this.mAodBlackListObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_SIGNATURE_SETTING), false, this.mAodSignatureObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_COLOR_INDEX), false, this.mAodColorObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_ALIGN_TYPE_INDEX), false, this.mAodAlignTypeObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_FONT_SZIE_INDEX), false, this.mAodFontSizeObserver, -2);
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(AodSignatureConstants.KEY_AOD_REALME_TYPE_FACE_INDEX), false, this.mAodFontTypeObserver, -2);
    }
}
