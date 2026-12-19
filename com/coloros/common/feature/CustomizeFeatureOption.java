package com.coloros.common.feature;

import android.content.Context;
import android.os.SystemProperties;

/* JADX INFO: loaded from: classes2.dex */
public class CustomizeFeatureOption {
    private static final String IS_AIRPLANEMODE_CONFIRM_STRING = "coloros.customize.systemui.airplanemode.confirm";
    private static final String IS_ATT_SIGNAL_VIEW_LAYOUT = "coloros.customize.systemui.signal_layout_att";
    private static final String IS_GPS_TILE_SHOW_VOWIFI_DIALOG = "coloros.customize.systemui.tile.gps_show_vowifi_dialog";
    private static final String IS_LTE_INSTEAD_4G_FEATURE = "coloros.customize.statusbar.lte_instead_4g";
    private static final String IS_OPPO_BUSINESS_CUSTOM_SUPPORT_STRING = "oppo.business.custom";
    private static final String IS_SUPPORT_JAPAN_FELICA_STRING = "nfc.support_japan_felica";
    private static final String IS_SUPPORT_SHOW_G_IN_GPRS_STRING = "coloros.customize.statusbar.g_in_gprs";
    private static final String KEYGUARD_HIDE_PUK_INPUT_FEATURE = "coloros.customize.keyguard.hide_puk_input";
    private static final String KEYGUARD_SHOW_GOOGLE_EMERGENCYDIALE_FEATURE = "oppo.phone.show.google.emergencydialer";
    private static final String KEYGUARD_SHOW_NETWORKSTATUS_FEATURE = "oppo.keyguard.show.networkstatus";
    private static final String KEYGUARD_SHOW_OPERATOR_NOTICE_FEATURE = "oppo.keyguard.show.operator.notice";
    private static final String KEYGUARD_SHOW_PINPUK_REMAINS_FEATURE = "oppo.keyguard.show.pinpukremains";
    private static final String LETTER_VOWIFI_ICON_STRING = "oppo.letter.vowifi.icon";
    private static final String OPPO_FORBID_SPLITSCREEN_FEATURE = "coloros.customize.splitscreen.disable";
    private static final String PERSIST_SYS_CUSTOMIZE_FORBCAP = "persist.sys.customize.forbcap";
    private static final String SPAIN_TELECOM_TILE_ORDER_STRING = "oppo.systemui.tile.order.movistar";
    private static final String STATUSBAR_SHOW_VOWIFI_NAME_FEATURE = "coloros.customize.statusbar.show.vowifi";
    private static final String TAG = "CustomizeFeatureOption";
    private static final String VIRTUALKEY_RECENT_RIGHT_OF_HOME_STRING = "coloros.customize.systemui.virtualkey_recent_right_of_home";
    private static final String VOWIFI_TILE_FIRST_FEATURE = "coloros.customize.systemui.vowifi.tile.first";
    private static boolean sIsAirplanemodeConfirm = false;
    private static boolean sIsAttSignalViewLayout = false;
    private static boolean sIsForbidSplitscreen = false;
    private static boolean sIsLetterVowifiIcon = false;
    private static boolean sIsLteInstead4G = false;
    private static boolean sIsOppoBusinessCustomSupport = false;
    private static boolean sIsSpainTelecomTileOrder = false;
    private static boolean sIsSupportHidePukInput = false;
    private static boolean sIsSupportJapanFelica = false;
    private static boolean sIsSupportNetworkStatus = false;
    private static boolean sIsSupportShowGInGPRS = false;
    private static boolean sIsSupportShowGoogleEmergencydiale = false;
    private static boolean sIsSupportShowOperatorNotice = false;
    private static boolean sIsSupportShowPinpukRemains = false;
    private static boolean sIsSupportShowVowifiName = false;
    private static boolean sIsVirtualkeyRecentRightOfHome = false;
    private static boolean sIsVowifiTileFirst = false;

    public static void loadFeatureOption(Context context) {
        sIsOppoBusinessCustomSupport = context.getPackageManager().hasSystemFeature("oppo.business.custom");
        sIsSupportNetworkStatus = context.getPackageManager().hasSystemFeature(KEYGUARD_SHOW_NETWORKSTATUS_FEATURE);
        sIsSupportShowGoogleEmergencydiale = context.getPackageManager().hasSystemFeature(KEYGUARD_SHOW_GOOGLE_EMERGENCYDIALE_FEATURE);
        sIsSupportShowVowifiName = context.getPackageManager().hasSystemFeature(STATUSBAR_SHOW_VOWIFI_NAME_FEATURE);
        sIsLetterVowifiIcon = context.getPackageManager().hasSystemFeature(LETTER_VOWIFI_ICON_STRING);
        sIsSupportJapanFelica = SystemProperties.getBoolean(IS_SUPPORT_JAPAN_FELICA_STRING, false);
        sIsSupportShowPinpukRemains = context.getPackageManager().hasSystemFeature(KEYGUARD_SHOW_PINPUK_REMAINS_FEATURE);
        sIsSupportShowOperatorNotice = context.getPackageManager().hasSystemFeature(KEYGUARD_SHOW_OPERATOR_NOTICE_FEATURE);
        sIsLteInstead4G = context.getPackageManager().hasSystemFeature(IS_LTE_INSTEAD_4G_FEATURE);
        sIsAirplanemodeConfirm = context.getPackageManager().hasSystemFeature(IS_AIRPLANEMODE_CONFIRM_STRING);
        sIsSpainTelecomTileOrder = context.getPackageManager().hasSystemFeature(SPAIN_TELECOM_TILE_ORDER_STRING);
        sIsVowifiTileFirst = context.getPackageManager().hasSystemFeature(VOWIFI_TILE_FIRST_FEATURE);
        sIsSupportShowGInGPRS = context.getPackageManager().hasSystemFeature(IS_SUPPORT_SHOW_G_IN_GPRS_STRING);
        sIsVirtualkeyRecentRightOfHome = context.getPackageManager().hasSystemFeature(VIRTUALKEY_RECENT_RIGHT_OF_HOME_STRING);
        sIsAttSignalViewLayout = context.getPackageManager().hasSystemFeature(IS_ATT_SIGNAL_VIEW_LAYOUT);
        sIsForbidSplitscreen = context.getPackageManager().hasSystemFeature(OPPO_FORBID_SPLITSCREEN_FEATURE);
        sIsSupportHidePukInput = context.getPackageManager().hasSystemFeature(KEYGUARD_HIDE_PUK_INPUT_FEATURE);
    }

    public static boolean isOppoBusinessCustomSupport() {
        return sIsOppoBusinessCustomSupport;
    }

    public static boolean isSupportNetworkStatus() {
        return sIsSupportNetworkStatus;
    }

    public static boolean isSupportShowGoogleEmergencydiale() {
        return sIsSupportShowGoogleEmergencydiale;
    }

    public static boolean hasSupportShowVowifiName(Context context) {
        return context != null && context.getPackageManager().hasSystemFeature(STATUSBAR_SHOW_VOWIFI_NAME_FEATURE);
    }

    public static boolean isLetterVowifiIcon() {
        return sIsLetterVowifiIcon;
    }

    public static boolean isSupportShowPinpukRemains() {
        return sIsSupportShowPinpukRemains;
    }

    public static boolean isSupportJapanFelica() {
        return sIsSupportJapanFelica;
    }

    public static boolean isSupportShowOperatorNotice() {
        return sIsSupportShowOperatorNotice;
    }

    public static boolean isSpainTelecomTileOrder() {
        return sIsSpainTelecomTileOrder;
    }

    public static boolean isVowifiTileFirst() {
        return sIsVowifiTileFirst;
    }

    public static boolean isSupportShowGInGPRS() {
        return sIsSupportShowGInGPRS;
    }

    public static boolean hasSupportShowGInGPRS(Context context) {
        sIsSupportShowGInGPRS = context != null && context.getPackageManager().hasSystemFeature(IS_SUPPORT_SHOW_G_IN_GPRS_STRING);
        return sIsSupportShowGInGPRS;
    }

    public static boolean isVirtualkeyRecentRightOfHome() {
        return sIsVirtualkeyRecentRightOfHome;
    }

    public static boolean isLteInstead4G() {
        return sIsLteInstead4G;
    }

    public static boolean isAirplanemodeConfirm() {
        return sIsAirplanemodeConfirm;
    }

    public static boolean isAttSignalViewLayout() {
        return sIsAttSignalViewLayout;
    }

    public static boolean isForbidSplitscreen() {
        return sIsForbidSplitscreen;
    }

    public static boolean isSupportHidePukInput() {
        return sIsSupportHidePukInput;
    }

    public static boolean isForbidScreenRecord() {
        return FeatureOption.isOppoBusinessCustomSupport() && SystemProperties.getBoolean(PERSIST_SYS_CUSTOMIZE_FORBCAP, false);
    }

    public static boolean isShowGPSTipForVoWifi(Context context) {
        return context != null && context.getPackageManager().hasSystemFeature(IS_GPS_TILE_SHOW_VOWIFI_DIALOG);
    }
}
