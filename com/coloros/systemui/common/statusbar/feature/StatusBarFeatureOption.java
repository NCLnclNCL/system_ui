package com.coloros.systemui.common.statusbar.feature;

import android.content.Context;
import android.os.SystemProperties;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarFeatureOption {
    private static final String CMCC_VOLTE_ICON_STR = "oppo.systemui.cmcc.icon.hd";
    private static final String CU_SIGNAL_LAYOUT_STRING = "oppo.systemui.signal_layout.cu";
    private static final String HIGHLIGHT_NO_DEVELOPER_STR = "oppo.systemui.highlight.nodeveloper";
    private static final String IS_AIRPLANEMODE_DISABLE_STRING = "oppo.common.airplane_mode.disable";
    private static final String IS_CAST_TILE_NOT_SUPPORT_STRING = "oppo.multiuser.wfd.notsupport";
    private static final String IS_CA_SUPPORT_STRING = "gsm.lte.ca.support";
    private static final String IS_CELLUAR_DISABLED_BY_CUSTOMIZE_STRING = "oppo.customize.mobile.data.disable";
    private static final String IS_CHILDREN_MODE_SUPPORT_HIDE_STRING = "oppo.customize.childspace.support.hide";
    private static final String IS_CHILDREN_MODE_SUPPORT_STRING = "oppo.childspace.support";
    private static final String IS_CIRCLE_BATTERY_VIEW_STRING = "oppo.systemui.statusbar.circle_power_view";
    private static final String IS_CLEAR_TILE_DISABLE_STRING = "oppo.phonemanager.disable.clean";
    private static final String IS_CTA_SUPPORT_STRING = "oppo.cta.support";
    private static final String IS_DISABLE_CALL_RECORD_HIGHLIGHT_STRING = "oppo.phone.record.for.third-party";
    private static final String IS_IGNORE_DATA_SETTING_STRING = "oppo.softsim.ignore_data_setting";
    private static final String IS_NIGHT_MODE_DISABLE_STRING = "oppo.settings.disable.display.nightmode";
    private static final String IS_REMOVE_AUTO_BRIGHTNESS_STRING = "oppo.autobrightness.remove.statusbar.switch.support";
    private static final String IS_SCREEN_HOVERING_SUPPORT_STRING = "oppo.screen.hovering.support";
    private static final String IS_SMART_DRIVE_DISABLE_STRING = "oppo.smartdrive.disable.smartdrive";
    private static final String IS_SYSTEM_IRIS5_SUPPORT_STRING = "oppo.pixelworks.feature.support";
    private static final String IS_SYSTEM_OSIE_DISABLE_STRING = "persist.sys.dpp.feature";
    private static final String IS_SYSTEM_SUPER_POWER_DISABLED_STRING = "oppo.superpowersave.disable";
    private static final String IS_TEMPERATURE_SUPPORT_STRING = "oppo.intelligent.color.temperature.support";
    private static final String IS_WIFI_DISPLAY_ENABLED_STRING = "oppo.wirelesssetting.wifi.show.wfd.menu";
    private static final String IS_WIRELESS_CHARGE_SUPPORT_STRING = "oppo.power.onwirelesscharger.support";
    private static final String MTK_GEMINI_SUPPORT_STRING = "mtk.gemini.support";
    private static final String OPPO_CTCC_HD_SUPPORT = "oppo.statusbar.ct.hd.support";
    private static final String OPPO_SYSTEMUI_MEDIAPROJECTION_UI_STRING = "oppo.systemui.mediaprojection.ui";
    private static final String OPPO_SYSTEMUI_NETWORCK_UI_STRING = "oppo.systemui.network.ui";
    private static final String OPPO_SYSTEMUI_SHIFT_IMS_ICON_RIGHT = "oppo.systemui.shift.ims.icon.right";
    private static final String OPPO_SYSTEMUI_STATUSBAR_FIVEG_ANIM = "oppo.systemui.statusbar.fiveg.anim";
    private static final String PROPERT_OSIE_ON = "1";
    private static final String QCOM_GEMINI_SUPPORT_STRING = "oppo.qualcomm.gemini.support";
    private static final String SHOW_OPERATOR_NAME_STRING = "systemui.statusbar.show.operator.name";
    private static final String TAG = "StatusBarFeatureOption";
    private static boolean sIsAirplanemodeDisable = false;
    private static boolean sIsCTASupport = false;
    private static boolean sIsCaSupport = false;
    private static boolean sIsCastTileNotSupport = false;
    private static boolean sIsCeSupport = false;
    private static boolean sIsCelluarDisabledByCustomize = false;
    private static boolean sIsChildrenModeSupport = false;
    private static boolean sIsChildrenModeSupportHide = false;
    private static boolean sIsCircleBatteryView = false;
    private static boolean sIsClearTileDisable = false;
    private static boolean sIsCmccVolteIcon = false;
    private static boolean sIsCtHdSupport = false;
    private static boolean sIsCuSignalViewLayout = false;
    private static boolean sIsDisableCallRecordHighlight = true;
    private static boolean sIsHighlightNoDeveloper = false;
    private static boolean sIsIgnoreDataSetting = false;
    private static boolean sIsIris5ModeSupport = false;
    private static boolean sIsNightModeDisable = false;
    private static boolean sIsOSIEModeSupport = false;
    private static boolean sIsRemoveAutoBrightness = false;
    private static boolean sIsScreenHoveringSupport = false;
    private static boolean sIsSmartDriveDisable = false;
    private static boolean sIsStatusbar5gAnimEnable = false;
    private static boolean sIsSuperPowerModeSupport = true;
    private static boolean sIsTemperatureSupport = false;
    private static boolean sIsWifiDisplayEnabled = false;
    private static boolean sIsWirelessChargeSupport = false;
    private static boolean sMtkGeminiSupport = true;
    private static boolean sOppoSystemuiMediaprojectionUi = true;
    private static boolean sOppoSystemuiNetworkUi = true;
    private static boolean sQcomGeminiSupport = true;
    private static boolean sShiftImsIconToRight = false;
    private static boolean sShowOperatorName = false;

    public static void loadFeatureOption(Context context) {
        sOppoSystemuiMediaprojectionUi = context.getPackageManager().hasSystemFeature(OPPO_SYSTEMUI_MEDIAPROJECTION_UI_STRING);
        sOppoSystemuiNetworkUi = context.getPackageManager().hasSystemFeature(OPPO_SYSTEMUI_NETWORCK_UI_STRING);
        sShiftImsIconToRight = context.getPackageManager().hasSystemFeature(OPPO_SYSTEMUI_SHIFT_IMS_ICON_RIGHT);
        sIsCuSignalViewLayout = context.getPackageManager().hasSystemFeature(CU_SIGNAL_LAYOUT_STRING);
        sIsCTASupport = context.getPackageManager().hasSystemFeature(IS_CTA_SUPPORT_STRING);
        sMtkGeminiSupport = context.getPackageManager().hasSystemFeature(MTK_GEMINI_SUPPORT_STRING);
        sQcomGeminiSupport = context.getPackageManager().hasSystemFeature(QCOM_GEMINI_SUPPORT_STRING);
        sShowOperatorName = context.getPackageManager().hasSystemFeature(SHOW_OPERATOR_NAME_STRING);
        sIsScreenHoveringSupport = context.getPackageManager().hasSystemFeature(IS_SCREEN_HOVERING_SUPPORT_STRING);
        sIsChildrenModeSupport = context.getPackageManager().hasSystemFeature(IS_CHILDREN_MODE_SUPPORT_STRING);
        sIsChildrenModeSupportHide = context.getPackageManager().hasSystemFeature(IS_CHILDREN_MODE_SUPPORT_HIDE_STRING);
        sIsIgnoreDataSetting = context.getPackageManager().hasSystemFeature(IS_IGNORE_DATA_SETTING_STRING);
        sIsCelluarDisabledByCustomize = context.getPackageManager().hasSystemFeature(IS_CELLUAR_DISABLED_BY_CUSTOMIZE_STRING);
        sIsAirplanemodeDisable = context.getPackageManager().hasSystemFeature(IS_AIRPLANEMODE_DISABLE_STRING);
        sIsNightModeDisable = context.getPackageManager().hasSystemFeature(IS_NIGHT_MODE_DISABLE_STRING);
        sIsClearTileDisable = context.getPackageManager().hasSystemFeature(IS_CLEAR_TILE_DISABLE_STRING);
        sIsHighlightNoDeveloper = context.getPackageManager().hasSystemFeature(HIGHLIGHT_NO_DEVELOPER_STR);
        sIsCeSupport = SystemProperties.getBoolean("persist.sys.ce.version", false);
        sIsDisableCallRecordHighlight = context.getPackageManager().hasSystemFeature(IS_DISABLE_CALL_RECORD_HIGHLIGHT_STRING);
        sIsCmccVolteIcon = context.getPackageManager().hasSystemFeature(CMCC_VOLTE_ICON_STR);
        sIsCtHdSupport = context.getPackageManager().hasSystemFeature(OPPO_CTCC_HD_SUPPORT);
        sIsStatusbar5gAnimEnable = context.getPackageManager().hasSystemFeature(OPPO_SYSTEMUI_STATUSBAR_FIVEG_ANIM);
        sIsRemoveAutoBrightness = context.getPackageManager().hasSystemFeature(IS_REMOVE_AUTO_BRIGHTNESS_STRING);
        sIsCircleBatteryView = context.getPackageManager().hasSystemFeature(IS_CIRCLE_BATTERY_VIEW_STRING);
        sIsSmartDriveDisable = context.getPackageManager().hasSystemFeature(IS_SMART_DRIVE_DISABLE_STRING);
        sIsTemperatureSupport = context.getPackageManager().hasSystemFeature(IS_TEMPERATURE_SUPPORT_STRING);
        sIsWirelessChargeSupport = context.getPackageManager().hasSystemFeature(IS_WIRELESS_CHARGE_SUPPORT_STRING);
        sIsCastTileNotSupport = context.getPackageManager().hasSystemFeature(IS_CAST_TILE_NOT_SUPPORT_STRING);
        sIsIris5ModeSupport = context.getPackageManager().hasSystemFeature(IS_SYSTEM_IRIS5_SUPPORT_STRING);
        sIsOSIEModeSupport = "1".equals(SystemProperties.get(IS_SYSTEM_OSIE_DISABLE_STRING));
        sIsWifiDisplayEnabled = context.getPackageManager().hasSystemFeature(IS_WIFI_DISPLAY_ENABLED_STRING);
        sIsSuperPowerModeSupport = !context.getPackageManager().hasSystemFeature(IS_SYSTEM_SUPER_POWER_DISABLED_STRING);
    }

    public static boolean isOppoSystemuiMediaprojectionUi() {
        return sOppoSystemuiMediaprojectionUi;
    }

    public static boolean isOppoSystemuiNetworkUi() {
        return sOppoSystemuiNetworkUi;
    }

    public static boolean isShiftImsIconToRight() {
        return sShiftImsIconToRight;
    }

    public static boolean isCuSignalViewLayout() {
        return sIsCuSignalViewLayout;
    }

    public static boolean isCtaSupport() {
        return sIsCTASupport;
    }

    public static boolean isMtkGeminiSupport() {
        return sMtkGeminiSupport;
    }

    public static boolean isShowOperatorName() {
        return sShowOperatorName;
    }

    public static boolean isScreenHoveringSupport() {
        return sIsScreenHoveringSupport;
    }

    public static boolean isChildrenModeSupport() {
        return sIsChildrenModeSupport;
    }

    public static boolean isChildrenModeSupportHide() {
        return sIsChildrenModeSupportHide;
    }

    public static boolean isIgnoreDataSetting() {
        return sIsIgnoreDataSetting;
    }

    public static boolean isCelluarDisabledByCustomize() {
        return sIsCelluarDisabledByCustomize;
    }

    public static boolean isAirplanemodeDisable() {
        return sIsAirplanemodeDisable;
    }

    public static boolean isNightModeDisable() {
        return sIsNightModeDisable;
    }

    public static boolean isClearTileDisable() {
        return sIsClearTileDisable;
    }

    public static boolean isHighlightNoDeveloper() {
        return sIsHighlightNoDeveloper;
    }

    public static boolean isCeSupport() {
        return sIsCeSupport;
    }

    public static boolean isDisableCallRecordHighlight() {
        return sIsDisableCallRecordHighlight;
    }

    public static boolean isCmccVolteIcon() {
        return sIsCmccVolteIcon;
    }

    public static boolean isIris5Support() {
        return sIsIris5ModeSupport;
    }

    public static boolean isOsieSupport() {
        return sIsOSIEModeSupport;
    }

    public static boolean isCaSupport() {
        String str = SystemProperties.get(IS_CA_SUPPORT_STRING, "-1");
        if (str == null || str.equals("-1")) {
            return false;
        }
        sIsCaSupport = str.equals("1");
        return sIsCaSupport;
    }

    public static boolean isCtHdSupport() {
        return sIsCtHdSupport;
    }

    public static boolean isStatusbar5gAnimEnable() {
        return sIsStatusbar5gAnimEnable;
    }

    public static boolean isRemoveAutoBrightness() {
        return sIsRemoveAutoBrightness;
    }

    public static boolean isCircleBatteryView() {
        return sIsCircleBatteryView;
    }

    public static boolean isSmartDriveDisable() {
        return sIsSmartDriveDisable;
    }

    public static boolean isTemperatureSupport() {
        return sIsTemperatureSupport;
    }

    public static boolean isWirelessChargeSupport() {
        return sIsWirelessChargeSupport;
    }

    public static boolean isCastTileNotSupport() {
        return sIsCastTileNotSupport;
    }

    public static boolean isWifiDisplayEnabled() {
        return sIsWifiDisplayEnabled;
    }

    public static boolean isSuperPowerModeSupport() {
        return sIsSuperPowerModeSupport;
    }
}
