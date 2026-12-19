package com.coloros.systemui.keyguard.settingsvalue;

import android.content.Context;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class ClockSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int DUAL_CLOCK_SCREEN_LOCK_DEFAULT_STATE = 1;
    public static final int DUAL_CLOCK_SWITCH_DEFAULT_STATE = !RealmeFeatureOption.isRealme() ? 1 : 0;
    public static final String ENABLE_DUAL_CLOCK_SCREEN_CLOCK_SWITCH = "enable_dual_clock_screen_clock_switch";
    public static final String ENABLE_DUAL_CLOCK_SWITCH = "enable_dual_clock_switch";
    public static final String OPPO_WEATHER_INFO = "oppo_weather_info";
    public static final String OPPO_WEATHER_INFO_RESIDENT = "oppo_weather_info_resident";
    public static final int SWITCH_STATE_ON = 1;

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getDualClockEnable(Context context) {
        return getSecureIntValue(context, ENABLE_DUAL_CLOCK_SWITCH, DUAL_CLOCK_SWITCH_DEFAULT_STATE);
    }

    public static int getDualClockOnScreenLock(Context context) {
        return getSecureIntValue(context, ENABLE_DUAL_CLOCK_SCREEN_CLOCK_SWITCH, 1);
    }

    public static String getLocatedWeatherInfo(Context context) {
        return getSecureStringValue(context, OPPO_WEATHER_INFO);
    }

    public static String getResidentWeatherInfo(Context context) {
        return getSecureStringValue(context, OPPO_WEATHER_INFO_RESIDENT);
    }

    public static void setCustomClockFace(Context context, String str) {
        setSecureStringValue(context, "lock_screen_custom_clock_face", str);
    }
}
