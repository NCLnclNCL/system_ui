package com.coloros.systemui.qs.util;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class QsSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int BRIGHTNESS_MODE_AUTOMATIC = 1;
    public static final int BRIGHTNESS_MODE_MANUAL = 0;
    public static final String KEY_BRIGHTNESS = "screen_brightness";
    public static final String KEY_BRIGHTNESS_FOR_VR = "screen_brightness_for_vr";
    public static final String KEY_BRIGHTNESS_MODE = "screen_brightness_mode";
    public static final String KEY_FLASHLIGHT_AVAILABLE = "flashlight_hide_icon";
    public static final String KEY_THERMAL_HIGH = "settings_thermal_high";

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getBrightness(Context context, int i) {
        return getSystemIntValue(context, KEY_BRIGHTNESS, i);
    }

    public static String getBrightness(Context context) {
        return getSystemStringValue(context, KEY_BRIGHTNESS);
    }

    public static void setBrightness(Context context, int i) {
        setSystemIntValue(context, KEY_BRIGHTNESS, i);
    }

    public static void setBrightness(Context context, String str) {
        setSystemStringValue(context, KEY_BRIGHTNESS, str);
    }

    public static int getBrightnessMode(Context context) {
        return getSystemIntValue(context, KEY_BRIGHTNESS_MODE, 0);
    }

    public static void setBrightnessMode(Context context, int i) {
        setSystemIntValue(context, KEY_BRIGHTNESS_MODE, i);
    }

    public static int getBrightnessForVr(Context context, int i) {
        return getSystemIntValue(context, KEY_BRIGHTNESS_FOR_VR, i);
    }

    public static int getThermalHigh(Context context, int i) {
        return getSystemIntValue(context, KEY_THERMAL_HIGH, i);
    }

    public static int getFlashlightUnAvailable(Context context, int i) {
        return getSystemIntValue(context, KEY_FLASHLIGHT_AVAILABLE, i);
    }
}
