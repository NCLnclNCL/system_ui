package com.coloros.systemui.edgepanel;

import android.content.Context;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.edgepanel.feature.EdgePanelFeatureOption;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class EdgePanelSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int EDGE_PANEL_TOGGLE_OFF = 0;
    public static final int EDGE_PANEL_TOGGLE_ON = 1;
    public static final String KEY_EDGE_PANEL_TOGGLE = "edge_panel_toggle";

    public static int getEdgePanelToggleState(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_EDGE_PANEL_TOGGLE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setEdgePanelToggleState(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_EDGE_PANEL_TOGGLE, i);
        }
    }

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
        if (getEdgePanelToggleState(context) == -1) {
            if (EdgePanelFeatureOption.isEdgePanelDefaultOff() || FeatureOption.isLightOsExp()) {
                LogUtil.normal(LogUtil.TAG_EP, this.TAG, "checkValidity() disable function default.");
            } else {
                setEdgePanelToggleState(context, 1);
            }
        }
    }
}
