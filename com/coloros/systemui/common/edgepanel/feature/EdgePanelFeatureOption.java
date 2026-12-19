package com.coloros.systemui.common.edgepanel.feature;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class EdgePanelFeatureOption {
    private static final String IS_EDGE_PANEL_DEFAULT_OFF_STRING = "oppo.systemui.edgepanel.default.off";
    private static final String IS_EDGE_PANEL_DISABLE = "oppo.systemui.disable.edgepanel";
    private static final String TAG = "EdgePanelFeatureOption";
    private static boolean sEdgePanelDefaultOff = false;
    private static boolean sEdgePanelDisable = false;

    public static void loadFeatureOption(Context context) {
        sEdgePanelDefaultOff = context.getPackageManager().hasSystemFeature(IS_EDGE_PANEL_DEFAULT_OFF_STRING);
        sEdgePanelDisable = context.getPackageManager().hasSystemFeature(IS_EDGE_PANEL_DISABLE);
    }

    public static boolean isEdgePanelDefaultOff() {
        return sEdgePanelDefaultOff;
    }

    public static boolean isEdgePanelDisable() {
        return sEdgePanelDisable;
    }
}
