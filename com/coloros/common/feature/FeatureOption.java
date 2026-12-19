package com.coloros.common.feature;

import android.content.Context;
import android.os.SystemProperties;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.StatusBarUtils;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class FeatureOption {
    private static Boolean CA_SUPPORT = null;
    private static boolean CHILDREN_MODE_SUPPORT = false;
    private static boolean DISABLE_APP_SUPPORT = false;
    private static boolean EAR_SCREEN = false;
    private static boolean EDGE_PANEL_SUPPORT = false;
    private static final String GESTURE_UP_RANGE_PINNING_SUPPORT = "coloros.gesture.range.pinning.support";
    private static boolean HAS_MORE_GESTURE_UP = false;
    private static final String HETEROMORPHISM_SCREEN_STRING = "com.oppo.feature.screen.heteromorphism";
    private static boolean IS_ATO_VERSION = false;
    private static final String IS_CA_SUPPORT_STRING = "gsm.lte.ca.support";
    private static final String IS_CHILDRENMODE_SUPPORT_STRING = "oppo.childspace.support";
    private static boolean IS_CTA_SUPPORT = false;
    private static final String IS_CTA_SUPPORT_STRING = "oppo.cta.support";
    private static boolean IS_CTS_SUPPORT = false;
    private static final String IS_CTS_SUPPORT_STRING = "persist.oppo.ctsversion";
    private static final String IS_DISABLE_APP_SUPPORT_STRING = "oppo.appdisable.support";
    private static final String IS_EDGE_PANEL_DISABLE_STRING = "oppo.systemui.disable.edgepanel";
    private static final String IS_LIGHT_OS_EXP_STRING = "oppo.sys.light.func.os7_ext";
    private static final String IS_LIGHT_OS_STRING = "oppo.sys.light.func";
    private static final String IS_LINEAR_MOTOR_SUPPORT_STRING = "oppo.hardware.linermotor.support";
    private static final String IS_LINEAR_VIBRATOR_SUPPORT_STRING = "oppo.feature.vibrator.waveform.support";
    private static final String IS_MULTIAPP_SUPPORT_STRING = "oppo.multiapp.support";
    private static final String IS_OPPO_ATO_STRING = "ro.oppo.factory_mode";
    private static boolean IS_OPPO_BUSINESS_CUSTOM_SUPPORT = false;
    private static final String IS_OPPO_BUSINESS_CUSTOM_SUPPORT_STRING = "oppo.business.custom";
    private static final String IS_OPPO_DEVICE_STRING = "oppo.sw.solution.device";
    private static boolean IS_OPPO_ROUNDED_CORNER = false;
    private static final String IS_PANIC_VERSION_STRING = "persist.sys.assert.panic";
    private static final String IS_RELEASE_VERSION_STRING = "ro.build.release_type";
    private static boolean IS_SUPPORT_GESTURE_UP_RANGE_PINNING = false;
    private static boolean IS_SUPPORT_NOTIFICATION_VOLUME = false;
    private static boolean IS_VERSION_SELL_MODE = false;
    private static final String IS_VERSION_SELL_MODE_STRING = "oppo.specialversion.exp.sellmode";
    private static boolean KEEP_MORE_GESTURE_UP = false;
    private static boolean LIGHT_OS = false;
    private static boolean LIGHT_OS_EXP = false;
    private static boolean LINEAR_MOTOR_SUPPORT = false;
    private static boolean LINEAR_VIBRATOR_SUPPORT = false;
    private static boolean LOWRAM_SUPPORT = false;
    private static final String LOWRAM_SUPPORT_STRING = "oppo.rom.lowram.support";
    private static boolean MULTIAPP_SUPPORT = false;
    private static boolean OPPO_DEVICE = true;
    private static final String OPPO_MORE_GESTURE_UP_STRING = "coloros.public.systemui.support_moregestureup";
    private static final String OPPO_NOTIFICATION_VOLUME_INDEPENDENT = "oppo.multimedia.notification.volume.independent";
    private static final String OPPO_REGION_MARK = "ro.oppo.regionmark";
    private static final String OPPO_ROUNDED_CORNER_STRING = "oppo.mmdisplay.origin.roundcorner.support";
    private static boolean OPPO_VERSION_EXP = false;
    private static final String OPPO_VERSION_EXP_STRING = "oppo.version.exp";
    private static boolean PANIC_VERSION = false;
    private static boolean PLATFORM_MTK = false;
    private static final String PLATFORM_MTK_STRING = "oppo.hw.manufacturer.mtk";
    private static boolean PLATFORM_QCOM = false;
    private static final String PLATFORM_QCOM_STRING = "oppo.hw.manufacturer.qualcomm";
    private static final String REALME_MORE_GESTURE_UP_STRING = "realme.moregestureup.support";
    private static boolean REGION_AUSTRALIA = false;
    private static boolean REGION_JAPAN = false;
    private static boolean REGION_TUNISIA = false;
    private static boolean REGION_WESTERN_EUROPE = false;
    private static boolean RELEASE_VERSION = true;
    private static final String TAG = "FeatureOption";

    public static void loadFeatureOption(Context context) {
        OPPO_VERSION_EXP = context.getPackageManager().hasSystemFeature(OPPO_VERSION_EXP_STRING);
        PLATFORM_QCOM = context.getPackageManager().hasSystemFeature(PLATFORM_QCOM_STRING);
        PLATFORM_MTK = context.getPackageManager().hasSystemFeature(PLATFORM_MTK_STRING);
        OPPO_DEVICE = context.getPackageManager().hasSystemFeature(IS_OPPO_DEVICE_STRING);
        IS_CTA_SUPPORT = context.getPackageManager().hasSystemFeature(IS_CTA_SUPPORT_STRING);
        IS_CTS_SUPPORT = context.getPackageManager().hasSystemFeature(IS_CTS_SUPPORT_STRING);
        RELEASE_VERSION = SystemProperties.getBoolean(IS_RELEASE_VERSION_STRING, false);
        PANIC_VERSION = SystemProperties.getBoolean(IS_PANIC_VERSION_STRING, true);
        CHILDREN_MODE_SUPPORT = context.getPackageManager().hasSystemFeature(IS_CHILDRENMODE_SUPPORT_STRING);
        LOWRAM_SUPPORT = context.getPackageManager().hasSystemFeature(LOWRAM_SUPPORT_STRING);
        CA_SUPPORT = Boolean.valueOf(isCaSupport());
        EAR_SCREEN = context.getPackageManager().hasSystemFeature(HETEROMORPHISM_SCREEN_STRING);
        LINEAR_MOTOR_SUPPORT = context.getPackageManager().hasSystemFeature(IS_LINEAR_MOTOR_SUPPORT_STRING);
        LINEAR_VIBRATOR_SUPPORT = context.getPackageManager().hasSystemFeature(IS_LINEAR_VIBRATOR_SUPPORT_STRING);
        LIGHT_OS = context.getPackageManager().hasSystemFeature(IS_LIGHT_OS_STRING);
        LIGHT_OS_EXP = context.getPackageManager().hasSystemFeature(IS_LIGHT_OS_EXP_STRING);
        DISABLE_APP_SUPPORT = context.getPackageManager().hasSystemFeature(IS_DISABLE_APP_SUPPORT_STRING);
        REGION_WESTERN_EUROPE = SystemProperties.get(OPPO_REGION_MARK, "").equalsIgnoreCase("EUEX");
        REGION_AUSTRALIA = SystemProperties.get(OPPO_REGION_MARK, "").equalsIgnoreCase("AU");
        REGION_JAPAN = SystemProperties.get(OPPO_REGION_MARK, "").equalsIgnoreCase("JP");
        REGION_TUNISIA = StatusBarUtils.getCurRegion().equalsIgnoreCase("TN");
        MULTIAPP_SUPPORT = context.getPackageManager().hasSystemFeature(IS_MULTIAPP_SUPPORT_STRING);
        EDGE_PANEL_SUPPORT = true ^ context.getPackageManager().hasSystemFeature(IS_EDGE_PANEL_DISABLE_STRING);
        IS_VERSION_SELL_MODE = context.getPackageManager().hasSystemFeature(IS_VERSION_SELL_MODE_STRING);
        IS_OPPO_BUSINESS_CUSTOM_SUPPORT = context.getPackageManager().hasSystemFeature("oppo.business.custom");
        IS_ATO_VERSION = SystemProperties.get(IS_OPPO_ATO_STRING, "-1").equals("1");
        HAS_MORE_GESTURE_UP = context.getPackageManager().hasSystemFeature(REALME_MORE_GESTURE_UP_STRING);
        KEEP_MORE_GESTURE_UP = context.getPackageManager().hasSystemFeature(OPPO_MORE_GESTURE_UP_STRING);
        IS_OPPO_ROUNDED_CORNER = context.getPackageManager().hasSystemFeature(OPPO_ROUNDED_CORNER_STRING);
        IS_SUPPORT_GESTURE_UP_RANGE_PINNING = context.getPackageManager().hasSystemFeature(GESTURE_UP_RANGE_PINNING_SUPPORT);
        IS_SUPPORT_NOTIFICATION_VOLUME = context.getPackageManager().hasSystemFeature(OPPO_NOTIFICATION_VOLUME_INDEPENDENT);
    }

    public static void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("Current FeatureOption state:");
        printWriter.println(getPrintableFeatureString());
    }

    private static String getPrintableFeatureString() {
        String property = System.getProperty(" line.separator", "\n");
        return "  PLATFORM_QCOM: " + PLATFORM_QCOM + property + "  PLATFORM_MTK: " + PLATFORM_MTK + property + "  OPPO_DEVICE: " + OPPO_DEVICE + property + "  IS_CTS_SUPPORT: " + IS_CTS_SUPPORT + property + "  IS_CTA_SUPPORT: " + IS_CTA_SUPPORT + property + "  RELEASE_VERSION: " + RELEASE_VERSION + property + "  PANIC_VERSION: " + PANIC_VERSION + property + "  CA_SUPPORT: " + CA_SUPPORT + property + "  TRACE: " + LogUtil.sTrace + property + "  INTERNAL_DEBUG: " + LogUtil.sInternal + property + "  NORMAL_DEBUG: " + LogUtil.sNormal + property;
    }

    public static boolean isCaSupport() {
        if (CA_SUPPORT == null) {
            String str = SystemProperties.get(IS_CA_SUPPORT_STRING, "-1");
            if (str == null || str.equals("-1")) {
                return false;
            }
            CA_SUPPORT = Boolean.valueOf(str.equals("1"));
        }
        return CA_SUPPORT.booleanValue();
    }

    public static boolean isCtaSupport() {
        return IS_CTA_SUPPORT;
    }

    public static boolean isCtsSupport() {
        return IS_CTS_SUPPORT;
    }

    public static boolean isPlatformQcom() {
        return PLATFORM_QCOM;
    }

    public static boolean isPlatformMtk() {
        return PLATFORM_MTK;
    }

    public static boolean isOppoDevice() {
        return OPPO_DEVICE;
    }

    public static boolean isReleaseVersion() {
        return RELEASE_VERSION;
    }

    public static boolean isPanicVersion() {
        return PANIC_VERSION;
    }

    public static boolean isChildrenModeSupport() {
        return CHILDREN_MODE_SUPPORT;
    }

    public static boolean isLowramSupport() {
        return LOWRAM_SUPPORT;
    }

    public static boolean isOppoVersionExp() {
        return OPPO_VERSION_EXP;
    }

    public static boolean isEarScreen() {
        return EAR_SCREEN;
    }

    public static boolean isLinearMotorSupport() {
        return LINEAR_MOTOR_SUPPORT;
    }

    public static boolean isLinearVibratorSupport() {
        return LINEAR_VIBRATOR_SUPPORT;
    }

    public static boolean isLightOs() {
        return LIGHT_OS;
    }

    public static boolean isLightOsExp() {
        return LIGHT_OS_EXP;
    }

    public static boolean isDisableAppSupport() {
        return DISABLE_APP_SUPPORT;
    }

    public static boolean isMultiappSupport() {
        return MULTIAPP_SUPPORT;
    }

    public static boolean isRegionWesternEurope() {
        return REGION_WESTERN_EUROPE;
    }

    public static boolean isRegionAustralia() {
        return REGION_AUSTRALIA;
    }

    public static boolean isRegionJapan() {
        return REGION_JAPAN;
    }

    public static boolean isRegionTunisia() {
        return REGION_TUNISIA;
    }

    public static boolean isEdgePanelSupport() {
        return EDGE_PANEL_SUPPORT;
    }

    public static boolean isVersionSellMode() {
        return IS_VERSION_SELL_MODE;
    }

    public static boolean isOppoBusinessCustomSupport() {
        return IS_OPPO_BUSINESS_CUSTOM_SUPPORT;
    }

    public static boolean isAtoVersion() {
        return IS_ATO_VERSION;
    }

    public static boolean isOppoRoundedCorner() {
        return IS_OPPO_ROUNDED_CORNER;
    }

    public static void updateIsTunisia() {
        REGION_TUNISIA = StatusBarUtils.getCurRegion().equalsIgnoreCase("TN");
    }

    public static void updateisPanicVersion() {
        PANIC_VERSION = SystemProperties.getBoolean(IS_PANIC_VERSION_STRING, true);
    }

    public static String getRegionMark() {
        return SystemProperties.get(OPPO_REGION_MARK, "");
    }

    public static boolean isGestureUpMore() {
        return HAS_MORE_GESTURE_UP || KEEP_MORE_GESTURE_UP;
    }

    public static boolean isGestureUpFollowScreenRotation() {
        return IS_SUPPORT_GESTURE_UP_RANGE_PINNING;
    }

    public static boolean isSupportNotificationVolume() {
        return IS_SUPPORT_NOTIFICATION_VOLUME;
    }
}
