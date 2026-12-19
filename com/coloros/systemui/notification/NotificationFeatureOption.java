package com.coloros.systemui.notification;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.SystemProperties;
import com.coloros.common.util.LogUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationFeatureOption {
    private static final String ADB_NEED_SIM_AUTO_STR = "oppo.adb.needsimcard.auto";
    private static final String ADB_NEED_SIM_MANUAL_STR = "oppo.adb.needsimcard.manual";
    private static boolean BATT_WARNING_ALLOWED = true;
    private static final String CHARGING_ERROR_NO_ALERT_STR = "oppo.systemui.chargingerror.noalert";
    private static boolean CMCC_CUSTOMIZED_VERSION = false;
    private static final String CMCC_CUSTOMIZED_VERSION_STRING = "oppo.operationmanual.cmcc.support";
    private static boolean CMCC_STRATEGY_VERSION = false;
    private static final String CTA_VERSION = "oppo.cta.support";
    private static boolean DISABLE_POWER_SAVE = false;
    private static boolean GAUSSIANBLUR_DISABLE = false;
    private static final String IS_CTS_SUPPORT_STRING = "persist.oppo.ctsversion";
    private static final String IS_GAUSSIANBLUR_DISABLE_STRING = "oppo.statusbar.gaussianblur.disable";
    private static final String IS_LINEAR_VIBRATOR_SUPPORT_STRING = "oppo.feature.vibrator.waveform.support";
    private static final String IS_OPPO_AOD_SUPPORT_STRING = "oppo.aod.support";
    private static final String IS_OPPO_BUSINESS_CUSTOM_SUPPORT_STRING = "oppo.business.custom";
    private static final String IS_OPPO_DEVICE_STRING = "oppo.sw.solution.device";
    private static final String IS_SUPPORT_UNDER_SCREEN_PROXIMITY_STRING = "oppo.proximity.under.lcd";
    private static final String LOW_BATTERY_NO_SOUND_STR = "oppo.systemui.lowbattery.nosound";
    private static final String MTK_GEMINI_SUPPORT_STRING = "mtk.gemini.support";
    private static boolean OPPO_AOD_SUPPORT = false;
    private static boolean OPPO_BUSINESS_CUSTOM_SUPPORT = false;
    private static final String OPPO_DISABLE_POWER_SAVE_STRING = "oppo.disable.power.save";
    private static final String OPPO_SYSTEM_CMCC_POWERSAVE = "oppo.system.cmcc.powersave";
    private static final String PLATFORM_MTK_STRING = "oppo.hw.manufacturer.mtk";
    private static final String PLATFORM_QCOM_STRING = "oppo.hw.manufacturer.qualcomm";
    public static final String PROP_ALLOW_BATTERY_WARNING = "oppo.battery.warning.allow";
    private static final String QCOM_GEMINI_SUPPORT_STRING = "oppo.qualcomm.gemini.support";
    private static boolean SUPPORT_UNDER_SCREEN_PROXIMITY = false;
    private static final String TAG = "UsbService_FeatureOp";
    public static final boolean isDebugMode = SystemProperties.getBoolean("persist.sys.assert.panic", true);
    private static boolean MTK_GEMINI_SUPPORT = true;
    private static boolean QCOM_GEMINI_SUPPORT = true;
    private static boolean IS_ADB_NEED_SIM_AUTO = false;
    private static boolean IS_ADB_NEED_SIM_MANUAL = false;
    private static boolean IS_MTK_PLATFORM = false;
    private static boolean IS_CTA_SUPPORT = false;
    private static boolean IS_OPPO_DEVICE = true;
    private static boolean PLATFORM_QCOM = false;
    private static boolean IS_CTS_SUPPORT = false;
    private static boolean IS_LOW_BATTERY_NO_SOUND = false;
    private static boolean IS_CHARGING_ERROR_NO_ALERT = false;
    private static boolean IS_LINEAR_VIBRATOR_SUPPORT = false;

    public static void loadFeatureOption(Context context) {
        BATT_WARNING_ALLOWED = SystemProperties.getBoolean(PROP_ALLOW_BATTERY_WARNING, true);
        CMCC_STRATEGY_VERSION = context.getPackageManager().hasSystemFeature(OPPO_SYSTEM_CMCC_POWERSAVE);
        CMCC_CUSTOMIZED_VERSION = context.getPackageManager().hasSystemFeature(CMCC_CUSTOMIZED_VERSION_STRING);
        DISABLE_POWER_SAVE = context.getPackageManager().hasSystemFeature(OPPO_DISABLE_POWER_SAVE_STRING);
        OPPO_BUSINESS_CUSTOM_SUPPORT = context.getPackageManager().hasSystemFeature("oppo.business.custom");
        GAUSSIANBLUR_DISABLE = context.getPackageManager().hasSystemFeature(IS_GAUSSIANBLUR_DISABLE_STRING);
        SUPPORT_UNDER_SCREEN_PROXIMITY = context.getPackageManager().hasSystemFeature(IS_SUPPORT_UNDER_SCREEN_PROXIMITY_STRING);
        OPPO_AOD_SUPPORT = context.getPackageManager().hasSystemFeature(IS_OPPO_AOD_SUPPORT_STRING);
        IS_LINEAR_VIBRATOR_SUPPORT = context.getPackageManager().hasSystemFeature(IS_LINEAR_VIBRATOR_SUPPORT_STRING);
        MTK_GEMINI_SUPPORT = context.getPackageManager().hasSystemFeature(MTK_GEMINI_SUPPORT_STRING);
        QCOM_GEMINI_SUPPORT = context.getPackageManager().hasSystemFeature(QCOM_GEMINI_SUPPORT_STRING);
        IS_ADB_NEED_SIM_AUTO = context.getPackageManager().hasSystemFeature(ADB_NEED_SIM_AUTO_STR);
        IS_ADB_NEED_SIM_MANUAL = context.getPackageManager().hasSystemFeature(ADB_NEED_SIM_MANUAL_STR);
        IS_MTK_PLATFORM = context.getPackageManager().hasSystemFeature(PLATFORM_MTK_STRING);
        IS_CTA_SUPPORT = context.getPackageManager().hasSystemFeature(CTA_VERSION);
        PLATFORM_QCOM = context.getPackageManager().hasSystemFeature(PLATFORM_QCOM_STRING);
        IS_OPPO_DEVICE = context.getPackageManager().hasSystemFeature(IS_OPPO_DEVICE_STRING);
        IS_LOW_BATTERY_NO_SOUND = context.getPackageManager().hasSystemFeature(LOW_BATTERY_NO_SOUND_STR);
        IS_CTS_SUPPORT = context.getPackageManager().hasSystemFeature(IS_CTS_SUPPORT_STRING);
        IS_CHARGING_ERROR_NO_ALERT = context.getPackageManager().hasSystemFeature(CHARGING_ERROR_NO_ALERT_STR);
    }

    public static boolean isBattWarningAllowed() {
        return BATT_WARNING_ALLOWED;
    }

    public static void setBattWarningAllowed(boolean z) {
        BATT_WARNING_ALLOWED = z;
    }

    public static boolean isCmccStrategyVersion() {
        return CMCC_STRATEGY_VERSION;
    }

    public static boolean isCmccCustomizedVersion() {
        return CMCC_CUSTOMIZED_VERSION;
    }

    public static boolean isDisablePowerSave() {
        return DISABLE_POWER_SAVE;
    }

    public static boolean isOppoBusinessCustomSupport() {
        return OPPO_BUSINESS_CUSTOM_SUPPORT;
    }

    public static boolean isGaussianblurDisable() {
        return GAUSSIANBLUR_DISABLE;
    }

    public static boolean isSupportUnderScreenProximity() {
        return SUPPORT_UNDER_SCREEN_PROXIMITY;
    }

    public static boolean isOppoAodSupport() {
        return OPPO_AOD_SUPPORT;
    }

    public static boolean isPlatformQcom() {
        return PLATFORM_QCOM;
    }

    public static boolean isOppoDevice() {
        return IS_OPPO_DEVICE;
    }

    public static boolean isLowBatteryNoSound() {
        return IS_LOW_BATTERY_NO_SOUND;
    }

    public static boolean isCtsSupport() {
        return IS_CTS_SUPPORT;
    }

    public static boolean isChargingErrorNoAlert() {
        return IS_CHARGING_ERROR_NO_ALERT;
    }

    public static boolean isLinearVibratorSupport() {
        return IS_LINEAR_VIBRATOR_SUPPORT;
    }

    public static boolean isAdbNeedSimAuto() {
        return IS_ADB_NEED_SIM_AUTO;
    }

    public static boolean isAdbNeedSimManual() {
        return IS_ADB_NEED_SIM_MANUAL;
    }

    public static boolean getMtkGeminiSupport() {
        return MTK_GEMINI_SUPPORT;
    }

    public static boolean getQcomGeminiSupport() {
        return QCOM_GEMINI_SUPPORT;
    }

    public static boolean isCtaSupport() {
        return IS_CTA_SUPPORT;
    }

    public static boolean isSpecificIntentExist(Context context, Intent intent) {
        if (intent == null) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "intent == null");
            return false;
        }
        List<ResolveInfo> listQueryIntentActivities = context.getPackageManager().queryIntentActivities(intent, 0);
        boolean z = !listQueryIntentActivities.isEmpty();
        if (isDebugMode) {
            StringBuilder sb = new StringBuilder();
            sb.append(intent);
            sb.append(" is ");
            sb.append(z ? "" : "not");
            sb.append(" exist");
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, sb.toString());
        }
        return !listQueryIntentActivities.isEmpty();
    }

    public static boolean isMtkPlatform() {
        return IS_MTK_PLATFORM;
    }
}
