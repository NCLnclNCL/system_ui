package com.coloros.systemui.aod.aodclock.feature;

import android.content.Context;
import android.os.SystemProperties;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;

/* JADX INFO: loaded from: classes2.dex */
public class AodFeatureOptions {
    private static final String AOD_FEATURE = "oppo.aod.support";
    private static final String AOD_PREVENT_SCREEN_BURN = "oppo.aod.prevent.burn.support";
    private static final String AOD_RAMLESS_FEATURE = "oppo.aod.ramless.support";
    private static final String AOD_TRANSPARENT = "oppo.aod.transparent";
    private static final String IS_DEVICE_17107 = "oppo.feature.17107";
    private static final String IS_DEVICE_17108 = "oppo.feature.17108";
    private static final String IS_DEVICE_17109 = "oppo.feature.17109";
    private static final String IS_DEVICE_17127 = "oppo.feature.17127";
    private static final String IS_DEVICE_17128 = "oppo.feature.17128";
    private static final String IS_DEVICE_17129 = "oppo.feature.17129";
    private static final String IS_LIGHT_OS_STRING = "oppo.sys.light.func";
    private static final String PLATFORM_MTK_STRING = "oppo.hw.manufacturer.mtk";
    private static final String SUPPORT_CURVED_DISPLAY_STRING = "oppo.common.support.curved.display";
    private static final String SUPPORT_EXPORT = "oppo.version.exp";
    private static final String SUPPORT_UNDER_SCREEN_PROXIMITY = "oppo.proximity.under.lcd";
    private static final String TP_PROXIMITY_SENSOR_DEVICE = "oppo.proximity.need.delay";
    private static boolean sIsAodTransparent = false;
    private static boolean sIsExpRegion = false;
    private static boolean sIsFindModel = false;
    private static boolean sIsMtkPlatform = false;
    private static boolean sIsPreventedScreenBurn = false;
    private static boolean sIsPreventedScreenBurnDevices = false;
    private static boolean sIsSupportAod = false;
    private static boolean sIsSupportCurvedDisplay = false;
    private static boolean sIsSupportRamlessAod = false;
    private static boolean sIsSupportUnderScreeNpSensor = false;
    private static boolean sIsTpProximitySensorDevice = false;
    private static boolean sLightOs = false;

    public static void loadFeatureOption(Context context) {
        sIsAodTransparent = context.getPackageManager().hasSystemFeature(AOD_TRANSPARENT);
        sIsSupportCurvedDisplay = context.getPackageManager().hasSystemFeature(SUPPORT_CURVED_DISPLAY_STRING);
        sIsTpProximitySensorDevice = context.getPackageManager().hasSystemFeature(TP_PROXIMITY_SENSOR_DEVICE);
        sIsMtkPlatform = context.getPackageManager().hasSystemFeature(PLATFORM_MTK_STRING);
        sIsSupportUnderScreeNpSensor = context.getPackageManager().hasSystemFeature(SUPPORT_UNDER_SCREEN_PROXIMITY);
        sIsSupportAod = context.getPackageManager().hasSystemFeature(AOD_FEATURE);
        sIsSupportRamlessAod = context.getPackageManager().hasSystemFeature(AOD_RAMLESS_FEATURE);
        sIsExpRegion = context.getPackageManager().hasSystemFeature(SUPPORT_EXPORT);
        sIsPreventedScreenBurn = context.getPackageManager().hasSystemFeature(AOD_PREVENT_SCREEN_BURN);
        sLightOs = context.getPackageManager().hasSystemFeature(IS_LIGHT_OS_STRING);
        sIsFindModel = context.getPackageManager().hasSystemFeature(IS_DEVICE_17107) || context.getPackageManager().hasSystemFeature(IS_DEVICE_17108) || context.getPackageManager().hasSystemFeature(IS_DEVICE_17109) || context.getPackageManager().hasSystemFeature(IS_DEVICE_17127) || context.getPackageManager().hasSystemFeature(IS_DEVICE_17128) || context.getPackageManager().hasSystemFeature(IS_DEVICE_17129);
        String str = SystemProperties.get(AodConstants.OPPO_SEPARATE_SOFT, "");
        sIsPreventedScreenBurnDevices = str.equals("19063") || str.equals("19065") || str.equals("19066") || str.equals("19067") || str.equals("19361") || str.equals("19362") || "19191".equals(str) || "19192".equals(str) || "19591".equals(str) || "19015".equals(str) || "19016".equals(str) || "19525".equals(str);
    }

    public static boolean isAodTransparent() {
        return sIsAodTransparent;
    }

    public static boolean isSupportCurvedDisplay() {
        return sIsSupportCurvedDisplay;
    }

    public static boolean isTpProximitySensorDevice() {
        return sIsTpProximitySensorDevice;
    }

    public static boolean isMtkPlatform() {
        return sIsMtkPlatform;
    }

    public static boolean isSupportUnderScreeNpSensor() {
        return sIsSupportUnderScreeNpSensor;
    }

    public static boolean isSupportAod() {
        return sIsSupportAod;
    }

    public static boolean isSupportRamLessAod() {
        return sIsSupportRamlessAod || sLightOs;
    }

    public static boolean isLightOs() {
        return sLightOs;
    }

    public static boolean isExpRegion() {
        return sIsExpRegion;
    }

    public static boolean isIsPreventedScreenBurn() {
        return sIsPreventedScreenBurn;
    }

    public static boolean isPreventedScreenBurnDevices() {
        return sIsPreventedScreenBurnDevices;
    }

    public static boolean isFindModel() {
        return sIsFindModel;
    }
}
