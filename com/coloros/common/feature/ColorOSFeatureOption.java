package com.coloros.common.feature;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class ColorOSFeatureOption {
    private static final String COLOROS_SYSTEMUI_EDGE_PANEL_UI_STRING = "coloros.systemui.edgepanel.ui";
    private static final String COLOROS_SYSTEMUI_QUICKSETTINGS_UI_STRING = "coloros.systemui.quicksettings.ui";
    private static final String COLOROS_SYSTEMUI_STYLE_STRING = "coloros_systemui_style";
    private static final boolean DEBUG = true;
    private static final String OPPO_DISPLAY_SCREEN_STICKING_SUPPORT = "oppo.display.screen.sticking.support";
    private static final String OPPO_SYSTEMUI_MEDIAPROJECTION_UI_STRING = "oppo.systemui.mediaprojection.ui";
    private static final String OPPO_SYSTEMUI_NAVIGATION_BAR_UI_STRING = "oppo.systemui.navigationbar.ui";
    private static final String OPPO_SYSTEMUI_NETWORCK_UI_STRING = "oppo.systemui.network.ui";
    private static final String OPPO_SYSTEMUI_STATUS_BAR_UI_STRING = "oppo.systemui.statusbar.ui";
    private static final String TAG = "ColorOSFeatureOption";
    private static boolean sColorOsSystemUiDump = true;
    private static boolean sColorOsSystemUiEdgePanelUi = true;
    private static boolean sColorOsSystemUiQuickSettingsUi = true;
    private static boolean sLoadColorOSFeature = false;
    private static boolean sOppoSystemUiMediaprojectionUi = true;
    private static boolean sOppoSystemUiNavigationBarUi = true;
    private static boolean sOppoSystemUiNetworkUi = true;
    private static boolean sOppoSystemUiStatusBarUi = true;
    private static boolean sOppoSystemUiVolumeUi = true;
    private static boolean sScreenStickingSupport = false;

    public static void loadFeatureOption(Context context) {
        context.getPackageManager().hasSystemFeature(COLOROS_SYSTEMUI_STYLE_STRING);
        sLoadColorOSFeature = true;
        sScreenStickingSupport = context.getPackageManager().hasSystemFeature(OPPO_DISPLAY_SCREEN_STICKING_SUPPORT);
    }

    private void openAllColorOSFeature() {
        sOppoSystemUiMediaprojectionUi = true;
        sOppoSystemUiNetworkUi = true;
        sOppoSystemUiStatusBarUi = true;
        sOppoSystemUiNavigationBarUi = true;
        sOppoSystemUiVolumeUi = true;
        sColorOsSystemUiEdgePanelUi = true;
    }

    private void closeAllColorOSFeature() {
        sOppoSystemUiMediaprojectionUi = false;
        sOppoSystemUiNetworkUi = false;
        sOppoSystemUiStatusBarUi = false;
        sOppoSystemUiNavigationBarUi = false;
        sOppoSystemUiVolumeUi = false;
        sColorOsSystemUiEdgePanelUi = false;
    }

    public static boolean isOppoSystemuiMediaprojectionUi() {
        return sOppoSystemUiMediaprojectionUi;
    }

    public static boolean isColorOSStyle() {
        return sLoadColorOSFeature;
    }

    public static boolean isOppoSystemuiNetworkUi() {
        return sOppoSystemUiNetworkUi && sLoadColorOSFeature;
    }

    public static boolean isOppoSystemuiStatusBarUi() {
        return sOppoSystemUiStatusBarUi;
    }

    public static boolean isOppoSystemuiNavigationBarUi() {
        return sOppoSystemUiNavigationBarUi;
    }

    public static boolean isColorOSQuickSettings() {
        return sColorOsSystemUiQuickSettingsUi && sLoadColorOSFeature;
    }

    public static boolean isColorOSEdgePanel() {
        return sColorOsSystemUiEdgePanelUi && sLoadColorOSFeature;
    }

    public static boolean isColorosSystemuiDump() {
        return sColorOsSystemUiDump;
    }

    public static boolean isOppoSystemuiVolumeUi() {
        return sOppoSystemUiVolumeUi;
    }

    public static boolean isScreenStickingSupport() {
        return sScreenStickingSupport;
    }
}
