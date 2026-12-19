package com.android.systemui.statusbar.policy;

import com.android.systemui.R;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
class TelephonyIcons {
    static final MobileSignalController.MobileIconGroup CARRIER_NETWORK_CHANGE;
    static final MobileSignalController.MobileIconGroup DATA_DISABLED;
    static final MobileSignalController.MobileIconGroup E;
    static final MobileSignalController.MobileIconGroup FIVE_G;
    static final MobileSignalController.MobileIconGroup FIVE_G_BASIC;
    static final MobileSignalController.MobileIconGroup FIVE_G_SA;
    static final MobileSignalController.MobileIconGroup FIVE_G_UWB;
    static final int FLIGHT_MODE_ICON = 2131234652;
    static final MobileSignalController.MobileIconGroup FOUR_G;
    static final MobileSignalController.MobileIconGroup FOUR_G_PLUS;
    static final MobileSignalController.MobileIconGroup G;
    static final MobileSignalController.MobileIconGroup H;
    static final MobileSignalController.MobileIconGroup H_PLUS;
    static final int ICON_1X = 2131232673;
    static final int ICON_3G = 2131232674;
    static final int ICON_4G = 2131232675;
    static final int ICON_4G_PLUS = 2131232676;
    static final int ICON_5G = 2131232678;
    static final int ICON_5G_BASIC = 2131232678;
    static final int ICON_5G_E = 2131232677;
    static final int ICON_5G_PLUS = 2131232679;
    static final int ICON_5G_SA = 2131232678;
    static final int ICON_5G_UWB = 2131232680;
    static final int ICON_E = 2131232715;
    static final int ICON_G = 2131232718;
    static final int ICON_H = 2131232751;
    static final int ICON_H_PLUS = 2131232752;
    static final int ICON_LTE = 2131232779;
    static final int ICON_LTE_PLUS = 2131232780;
    static final Map<String, MobileSignalController.MobileIconGroup> ICON_NAME_TO_ICON = new HashMap();
    static final MobileSignalController.MobileIconGroup LTE;
    static final MobileSignalController.MobileIconGroup LTE_CA_5G_E;
    static final MobileSignalController.MobileIconGroup LTE_PLUS;
    static final MobileSignalController.MobileIconGroup NOT_DEFAULT_DATA;
    static final MobileSignalController.MobileIconGroup NR_5G;
    static final MobileSignalController.MobileIconGroup NR_5G_PLUS;
    static final MobileSignalController.MobileIconGroup ONE_X;
    static final MobileSignalController.MobileIconGroup THREE_G;
    static final MobileSignalController.MobileIconGroup UNKNOWN;
    static final MobileSignalController.MobileIconGroup WFC;

    TelephonyIcons() {
    }

    static {
        int[][] iArr = (int[][]) null;
        CARRIER_NETWORK_CHANGE = new MobileSignalController.MobileIconGroup("CARRIER_NETWORK_CHANGE", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.carrier_network_change_mode, 0, false);
        THREE_G = new MobileSignalController.MobileIconGroup("3G", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_3g, R.drawable.ic_3g_mobiledata, true);
        WFC = new MobileSignalController.MobileIconGroup("WFC", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], 0, 0, false);
        UNKNOWN = new MobileSignalController.MobileIconGroup("Unknown", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], 0, 0, false);
        E = new MobileSignalController.MobileIconGroup("E", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_edge, R.drawable.ic_e_mobiledata, false);
        ONE_X = new MobileSignalController.MobileIconGroup("1X", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_cdma, R.drawable.ic_1x_mobiledata, true);
        G = new MobileSignalController.MobileIconGroup("G", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_gprs, R.drawable.ic_g_mobiledata, false);
        H = new MobileSignalController.MobileIconGroup("H", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_3_5g, R.drawable.ic_h_mobiledata, false);
        H_PLUS = new MobileSignalController.MobileIconGroup("H+", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_3_5g_plus, R.drawable.ic_h_plus_mobiledata, false);
        FOUR_G = new MobileSignalController.MobileIconGroup("4G", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_4g, R.drawable.ic_4g_mobiledata, true);
        FOUR_G_PLUS = new MobileSignalController.MobileIconGroup("4G+", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_4g_plus, R.drawable.ic_4g_plus_mobiledata, true);
        LTE = new MobileSignalController.MobileIconGroup("LTE", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_lte, R.drawable.ic_lte_mobiledata, true);
        LTE_PLUS = new MobileSignalController.MobileIconGroup("LTE+", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_lte_plus, R.drawable.ic_lte_plus_mobiledata, true);
        LTE_CA_5G_E = new MobileSignalController.MobileIconGroup("5Ge", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_5ge, R.drawable.ic_5g_e_mobiledata, true);
        NR_5G = new MobileSignalController.MobileIconGroup("5G", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_5g, R.drawable.ic_5g_mobiledata, true);
        NR_5G_PLUS = new MobileSignalController.MobileIconGroup("5G_PLUS", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_5g_plus, R.drawable.ic_5g_plus_mobiledata, true);
        DATA_DISABLED = new MobileSignalController.MobileIconGroup("DataDisabled", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.cell_data_off_content_description, 0, false);
        NOT_DEFAULT_DATA = new MobileSignalController.MobileIconGroup("NotDefaultData", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.not_default_data_content_description, 0, false);
        FIVE_G = new MobileSignalController.MobileIconGroup("5G", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_5g, R.drawable.ic_5g_mobiledata, false);
        FIVE_G_BASIC = new MobileSignalController.MobileIconGroup("5GBasic", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_5g_basic, R.drawable.ic_5g_mobiledata, false);
        FIVE_G_UWB = new MobileSignalController.MobileIconGroup("5GUWB", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_5g_uwb, R.drawable.ic_5g_uwb_mobiledata, false);
        FIVE_G_SA = new MobileSignalController.MobileIconGroup("5GSA", iArr, iArr, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH, 0, 0, 0, 0, AccessibilityContentDescriptions.PHONE_SIGNAL_STRENGTH[0], R.string.data_connection_5g_sa, R.drawable.ic_5g_mobiledata, false);
        ICON_NAME_TO_ICON.put("carrier_network_change", CARRIER_NETWORK_CHANGE);
        ICON_NAME_TO_ICON.put("3g", THREE_G);
        ICON_NAME_TO_ICON.put("wfc", WFC);
        ICON_NAME_TO_ICON.put("unknown", UNKNOWN);
        ICON_NAME_TO_ICON.put("e", E);
        ICON_NAME_TO_ICON.put("1x", ONE_X);
        ICON_NAME_TO_ICON.put("g", G);
        ICON_NAME_TO_ICON.put("h", H);
        ICON_NAME_TO_ICON.put("h+", H_PLUS);
        ICON_NAME_TO_ICON.put("4g", FOUR_G);
        ICON_NAME_TO_ICON.put("4g+", FOUR_G_PLUS);
        ICON_NAME_TO_ICON.put("5ge", LTE_CA_5G_E);
        ICON_NAME_TO_ICON.put("lte", LTE);
        ICON_NAME_TO_ICON.put("lte+", LTE_PLUS);
        ICON_NAME_TO_ICON.put("5g", NR_5G);
        ICON_NAME_TO_ICON.put("5g_plus", NR_5G_PLUS);
        ICON_NAME_TO_ICON.put("5guwb", FIVE_G_UWB);
        ICON_NAME_TO_ICON.put("datadisable", DATA_DISABLED);
        ICON_NAME_TO_ICON.put("notdefaultdata", NOT_DEFAULT_DATA);
    }
}
