package com.coloros.systemui.keyguard.settingsvalue;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class FaceUnlockSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int FACEUNLOCK_CUSTOMIZE_SWITCH_DISABLE = 0;
    public static final int FACEUNLOCK_CUSTOMIZE_SWITCH_ENABLE = 1;
    public static final int FACEUNLOCK_SCREEN_FILL_LIGHT_SWITCH_DISABLE = 0;
    public static final int FACEUNLOCK_SCREEN_FILL_LIGHT_SWITCH_ENABLE = 1;
    public static final int FACEUNLOCK_STAYON_SWITCH_DISABLE = 0;
    public static final int FACEUNLOCK_STAYON_SWITCH_ENABLE = 1;
    public static final int FACEUNLOCK_SWITCH_DISABLE = 0;
    public static final int FACEUNLOCK_SWITCH_ENABLE = 1;
    public static final String KEY_FACEUNLOCK_CUSTOMIZE_SWITCH = "oppo_settings_manager_facelock";
    public static final String KEY_FACEUNLOCK_SCREEN_FILL_LIGHT_SWITCH = "coloros_face_unlock_screen_fill_light";
    public static final String KEY_FACEUNLOCK_STAYON_SWITCH = "coloros_face_unlock_remain_unlock_switch";
    public static final String KEY_FACEUNLOCK_SWITCH = "coloros_face_unlock_switch";

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getFaceUnlockSwitchEnable(Context context) {
        return getSecureIntValue(context, KEY_FACEUNLOCK_SWITCH, -1);
    }

    public static int getFaceUnlockStayOnSwitchEnable(Context context) {
        return getSecureIntValue(context, KEY_FACEUNLOCK_STAYON_SWITCH, -1);
    }

    public static int getFaceUnlockFillLightSwitchEnable(Context context) {
        return getSecureIntValue(context, KEY_FACEUNLOCK_SCREEN_FILL_LIGHT_SWITCH, -1);
    }

    public static int getFaceunlockCustomizeSwitchEnable(Context context) {
        return getSecureIntValue(context, KEY_FACEUNLOCK_CUSTOMIZE_SWITCH, -1);
    }
}
