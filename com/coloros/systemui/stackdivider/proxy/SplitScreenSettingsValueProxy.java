package com.coloros.systemui.stackdivider.proxy;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenSettingsValueProxy extends AbsSettingsValueProxy {
    public static final String KEY_DEFAULT_LAUNCHER_MODE = "DEFAULT__LAUNCHER";
    public static final String KEY_SPLIT_SCREEN = "allow_resizeable_screen";
    public static final String KEY_SPLIT_SCREEN_FINGERS = "double_finger_split_screen_enable";
    public static final int MULTIPLE_LAUNCHER = 3;
    public static final int OPPO_LAUNCHER = 0;
    public static final String OPPO_SETTINGS_FORBID_SPLITSCREEN = "forbid_splitscreen_by_ep";
    public static final int OPPO_SETTINGS_FORBID_SPLITSCREEN_DEFAULT = 0;
    public static final int OPPO_SETTINGS_FORBID_SPLITSCREEN_DISABLE = 1;
    public static final int SPLIT_SCREEN_DISABLE = 0;
    public static final int SPLIT_SCREEN_ENABLE = 1;
    public static final int SPLIT_SCREEN_FINGERS_DISABLE = 0;
    public static final int SPLIT_SCREEN_FINGERS_ENABLE = 1;
    public static final int THIRD_PARTY_LAUNCHER = 1;

    public static void setSplitScreenEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SPLIT_SCREEN, i);
        }
    }

    public static int getSplitScreenEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SPLIT_SCREEN, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSplitScreenFingersEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SPLIT_SCREEN_FINGERS, i);
        }
    }

    public static int getSplitScreenFingersEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SPLIT_SCREEN_FINGERS, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static int getEnterpriseDevelopmentSplitScreenDisable(Context context) {
        return getSecureIntValue(context, OPPO_SETTINGS_FORBID_SPLITSCREEN, 0);
    }

    public static int getDefaultLauncherMode(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_DEFAULT_LAUNCHER_MODE, 0);
        if (secureIntValue == 0 || secureIntValue == 1 || secureIntValue == 3) {
            return secureIntValue;
        }
        return 0;
    }

    public static void setDefaultLauncherMode(Context context, int i) {
        if (i == 0 || i == 1 || i == 3) {
            setSecureIntValue(context, KEY_DEFAULT_LAUNCHER_MODE, i);
        }
    }

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
        if (getSplitScreenFingersEnable(context) == -1) {
            setSplitScreenFingersEnable(context, 1);
        }
        if (getSplitScreenEnable(context) == -1) {
            setSplitScreenEnable(context, 1);
        }
    }
}
