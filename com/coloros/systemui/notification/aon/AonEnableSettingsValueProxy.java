package com.coloros.systemui.notification.aon;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class AonEnableSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int AON_SWITCH_OFF = 0;
    public static final int AON_SWITCH_ON = 1;
    public static final String SMART_ANTI_VOYEUR_ENABLE = "smart_anti_voyeur_enable";

    public static boolean getAonSwitchState(Context context) {
        return getSecureIntValue(context, SMART_ANTI_VOYEUR_ENABLE, -1) == 1;
    }

    public static void setAonSwitchState(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, SMART_ANTI_VOYEUR_ENABLE, i);
        }
    }

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
        if (getSecureIntValue(context, SMART_ANTI_VOYEUR_ENABLE, -1) == -1) {
            setAonSwitchState(context, 0);
        }
    }
}
