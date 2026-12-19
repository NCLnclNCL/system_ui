package com.coloros.systemui.airview;

import android.content.Context;
import com.color.compat.view.WindowManagerNative;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class AirViewSettingsValueProxy extends AbsSettingsValueProxy {
    public static final String KEY_GLOBAL_TOGGLE = "air_view_toggle";
    public static final String KEY_SPLIT_SCREEN_TOGGLE = "air_view_split_screen_toggle";
    public static final int TOGGLE_OFF = 0;
    public static final int TOGGLE_ON = 1;

    public static void setGlobalToggleState(Context context, int i) {
        setSecureIntValue(context, KEY_GLOBAL_TOGGLE, i);
    }

    public static int getGlobalToggleState(Context context) {
        return getSecureIntValue(context, KEY_GLOBAL_TOGGLE, -1);
    }

    public static void setSplitScreenToggleState(Context context, int i) {
        setSecureIntValue(context, KEY_SPLIT_SCREEN_TOGGLE, i);
    }

    public static int getSplitScreenToggleState(Context context) {
        return getSecureIntValue(context, KEY_SPLIT_SCREEN_TOGGLE, -1);
    }

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
        if (getGlobalToggleState(context) == -1) {
            setGlobalToggleState(context, 1);
        }
        if (getSplitScreenToggleState(context) == -1) {
            setSplitScreenToggleState(context, WindowManagerNative.getDockedStackSide() == -1 ? 0 : 1);
        }
    }
}
