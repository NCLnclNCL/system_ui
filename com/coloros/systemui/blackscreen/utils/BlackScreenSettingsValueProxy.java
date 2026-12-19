package com.coloros.systemui.blackscreen.utils;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int BLACK_SCREEN_MODE_OFF = 0;
    public static final int BLACK_SCREEN_MODE_ON = 1;
    public static final int HIGH_TEMP_PROTECT_OFF = 0;
    public static final int HIGH_TEMP_PROTECT_ON = 1;
    public static final String KEY_BLACK_SCREEN_MODE = "black_screen_mode";
    public static final String KEY_HIGH_TEMPE_PROTECT = "oppo_high_temperature_protection_status";

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static void setBlackScreenModeState(Context context, int i) {
        if (i == 0 || i == 1) {
            setGlobalIntValue(context, KEY_BLACK_SCREEN_MODE, i);
        }
    }

    public static int getBlackScreenModeState(Context context) {
        int globalIntValue = getGlobalIntValue(context, KEY_BLACK_SCREEN_MODE, 0);
        if (globalIntValue == 0 || globalIntValue == 1) {
            return globalIntValue;
        }
        return -1;
    }

    public static int getHighTempProtectState(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_HIGH_TEMPE_PROTECT, 0);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }
}
