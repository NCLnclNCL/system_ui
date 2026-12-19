package com.coloros.systemui.gesture;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class GestureSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int ALL_APPS_STATE_ORDINAL = 5;
    public static final int BACKGROUND_APP_STATE_ORDINAL = 6;
    public static final int GESTURE_SLIDE_AREA_BOTTOM = 101;
    public static final int GESTURE_SLIDE_AREA_INVALID = 100;
    public static final int GESTURE_SLIDE_AREA_LEFT = 103;
    public static final int GESTURE_SLIDE_AREA_RIGHT = 104;
    public static final int GESTURE_SLIDE_AREA_TOP = 102;
    public static final int GESTURE_SLIDE_DIRECTION_FROM_DOWN_TO_UP = 1002;
    public static final int GESTURE_SLIDE_DIRECTION_FROM_LEFT_TO_RIGHT = 1003;
    public static final int GESTURE_SLIDE_DIRECTION_FROM_RIGHT_TO_LEFT = 1004;
    public static final int GESTURE_SLIDE_DIRECTION_FROM_UP_TO_DOWN = 1001;
    public static final int GESTURE_SLIDE_DIRECTION_NONE = 1000;
    public static final String KEY_LAUNCHER_ALL_APP_VIEW_STATE = "launcher_all_app_view_state";
    public static final String KEY_LAUNCHER_FOLDER_STATE = "launcher_folder_state";
    public static final String KEY_LAUNCHER_SLID_SLIP_ENABLE = "launcher_slid_slip_enable_state";
    public static final String KEY_LAUNCHER_STATE = "launcher_state";
    public static final int LAUNCHER_ALL_APP_VIEW_HIDE = 0;
    public static final int LAUNCHER_ALL_APP_VIEW_SHOW = 1;
    public static final int LAUNCHER_FOLDER_CLOSE = 0;
    public static final int LAUNCHER_FOLDER_OPEN = 1;
    public static final int NORMAL_STATE_ORDINAL = 0;
    public static final int OVERVIEW_PEEK_STATE_ORDINAL = 3;
    public static final int OVERVIEW_STATE_ORDINAL = 2;
    public static final int PAGE_PREVIEW_STATE_ORDINAL = 8;
    public static final int QUICK_SWITCH_STATE_ORDINAL = 4;
    public static final int SLID_SLIP_DISABLE = 1;
    public static final int SLID_SLIP_ENABLE = 0;
    public static final int SPRING_LOADED_STATE_ORDINAL = 1;
    public static final int TOGGLE_BAR_STATE_ORDINAL = 7;

    public static void setLauncherFolderState(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_LAUNCHER_FOLDER_STATE, i);
        }
    }

    public static int getLauncherFolderState(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_LAUNCHER_FOLDER_STATE, 0);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setLauncherAllAppViewState(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_LAUNCHER_ALL_APP_VIEW_STATE, i);
        }
    }

    public static int getLauncherAllAppViewState(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_LAUNCHER_ALL_APP_VIEW_STATE, 0);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setLauncherSlidSlipEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_LAUNCHER_SLID_SLIP_ENABLE, i);
        }
    }

    public static int getLauncherSlidSlipEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_LAUNCHER_SLID_SLIP_ENABLE, 1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static int getLauncherState(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_LAUNCHER_STATE, -1);
        switch (secureIntValue) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
                return secureIntValue;
            default:
                return -1;
        }
    }

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
        if (getLauncherFolderState(context) == -1) {
            setLauncherFolderState(context, 0);
        }
        if (getLauncherAllAppViewState(context) == -1) {
            setLauncherAllAppViewState(context, 0);
        }
        if (getLauncherSlidSlipEnable(context) == -1) {
            setLauncherSlidSlipEnable(context, 1);
        }
    }
}
