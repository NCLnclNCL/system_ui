package com.coloros.systemui.common.settingsvalue;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class CommonSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int ACCESSIBLE_COLOR_SETTING_OFF = -1;
    public static final int ACCESSIBLE_COLOR_SETTING_ON = 1;
    public static final int CHILDREN_MODE_OFF = 0;
    public static final int CHILDREN_MODE_ON = 1;
    public static final int DEVELOPMENT_SETTINGS_DISABLE = 0;
    public static final int DEVELOPMENT_SETTINGS_ENABLE = 1;
    public static final int FOCUS_MODE_OFF = 0;
    public static final int FOCUS_MODE_ON = 1;
    public static final int HAPTIC_FEEDBACK_OFF = 0;
    public static final int HAPTIC_FEEDBACK_ON = 1;
    public static final int HIGH_PERFORMANCE_MODE_OFF = 0;
    public static final int HIGH_PERFORMANCE_MODE_ON = 1;
    public static final String KEY_CHILDREN_MODE = "children_mode_on";
    public static final String KEY_DEVELOPMENT_SETTINGS = "development_settings_enabled";
    public static final String KEY_FOCUS_MODE_SWITCH = "focusmode_switch";
    public static final String KEY_HAPTIC_FEEDBACK = "haptic_feedback_enabled";
    public static final String KEY_HIGH_PERFORMANCE_MODE = "high_performance_mode_on";
    public static final String KEY_LOCK_TASK_MODE = "lock_to_app_enabled";
    public static final String KEY_POWER_SAVING_MODE = "is_smart_enable";
    public static final String KEY_STATUSBAR_EXPAND_DISABLE = "statusbar_expand_disable";
    public static final int LOCK_TASK_MODE_OFF = 0;
    public static final int LOCK_TASK_MODE_ON = 1;
    public static final String PERSIST_SYS_ACCESSFLAG = "access_color_setting";
    public static final String PHONE_MUTE_STATE_FOR_CUSTOM = "phone_mute_state_for_custom";
    public static final int POWER_SAVING_MODE_OFF = 0;
    public static final int POWER_SAVING_MODE_ON = 1;
    public static final int STATUSBAR_EXPAND_DISABLE = 1;
    public static final int STATUSBAR_EXPAND_ENABLE = 0;
    public static final String SUPER_POWERSAVE_MODE_STATE = "super_powersave_mode_state";
    public static final int SUPER_POWERSAVE_OFF = 0;
    public static final int SUPER_POWERSAVE_ON = 1;
    public static final String SUPER_POWER_SAVE_DESKTOP_APP_LIST = "super_power_save_desktop_app_list";
    public static final String SUPER_POWER_SAVE_LAUNCHER_ENTER = "super_powersave_launcher_enter";
    public static final String WIFI_USE_TECHNICAL_STANDARD_ICONS_SWITCH_ON = "wifi_use_technical_standard_icons_switch_on";
    public static final int WIFI_USE_TECHNICAL_STANDARD_MODE_OFF = 0;
    public static final int WIFI_USE_TECHNICAL_STANDARD_MODE_ON = 1;

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getChildrenModeState(Context context) {
        return getGlobalIntValue(context, KEY_CHILDREN_MODE, 0);
    }

    public static int getDevelopmentSettingsState(Context context) {
        return getGlobalIntValue(context, KEY_DEVELOPMENT_SETTINGS, 0);
    }

    public static void setDevelopmentSettingsState(Context context, int i) {
        setGlobalIntValue(context, KEY_DEVELOPMENT_SETTINGS, i);
    }

    public static int getLockTaskModeState(Context context) {
        return getSystemIntValue(context, KEY_LOCK_TASK_MODE, 0);
    }

    public static void setLockTaskModeState(Context context, int i) {
        setSystemIntValue(context, KEY_LOCK_TASK_MODE, i);
    }

    public static int getPowerSavingModeState(Context context) {
        return getSystemIntValue(context, KEY_POWER_SAVING_MODE, 0, 0);
    }

    public static String getSuperPowerListState(Context context) {
        return getSystemStringValue(context, SUPER_POWER_SAVE_DESKTOP_APP_LIST, 0);
    }

    public static int getHighPerformanceModeState(Context context) {
        return getSystemIntValue(context, KEY_HIGH_PERFORMANCE_MODE, 0, 0);
    }

    public static void setPowerSavingModeState(Context context, int i) {
        setSystemIntValue(context, KEY_POWER_SAVING_MODE, i);
    }

    public static int getFocusModeState(Context context) {
        return getSecureIntValue(context, "focusmode_switch", 0);
    }

    public static int getWifiTechnicalStandardState(Context context) {
        return getSystemIntValue(context, WIFI_USE_TECHNICAL_STANDARD_ICONS_SWITCH_ON, 0);
    }

    public static int getHapticFeedbackState(Context context) {
        return getSystemIntValue(context, KEY_HAPTIC_FEEDBACK, 1);
    }

    public static int getStatusbarExpandDisable(Context context) {
        return getSecureIntValue(context, KEY_STATUSBAR_EXPAND_DISABLE, 0);
    }

    public static void setSuperPowerSaveEnterAction(Context context, int i) {
        setSystemIntValue(context, "super_powersave_launcher_enter", i);
    }

    public static int getSuperPowerSaveState(Context context) {
        return getSystemIntValue(context, SUPER_POWERSAVE_MODE_STATE, 0, 0);
    }

    public static int getAccessibleColorSettingOnState(Context context) {
        return getSystemIntValue(context, PERSIST_SYS_ACCESSFLAG, -1);
    }
}
