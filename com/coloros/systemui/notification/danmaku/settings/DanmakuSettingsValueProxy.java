package com.coloros.systemui.notification.danmaku.settings;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class DanmakuSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int BARRAGE_BACKGROUND_SWITCH_OFF = 0;
    public static final int BARRAGE_BACKGROUND_SWITCH_ON = 1;
    public static final int BARRAGE_SWITCH_OFF = 0;
    public static final int BARRAGE_SWITCH_ON = 1;
    public static final int DEFAULT_ALPHA = 90;
    public static final int DEFAULT_COUNT = 3;
    public static final int DEFAULT_SPEED = 6;
    public static final String KEY_BARRAGE_ALPHA = "barrage_alpha";
    public static final String KEY_BARRAGE_APPLICATION = "barrage_application";
    public static final String KEY_BARRAGE_BACKGROUND_SWITCH = "barrage_background_switch";
    public static final String KEY_BARRAGE_COUNT = "barrage_count";
    public static final String KEY_BARRAGE_SPEED = "barrage_speed";
    public static final String KEY_BARRAGE_SWITCH = "barrage_switch";

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getBarrageSwitch(Context context) {
        return getSecureIntValue(context, KEY_BARRAGE_SWITCH, 0);
    }

    public static int getBarrageSpeed(Context context) {
        return getSecureIntValue(context, KEY_BARRAGE_SPEED, 6);
    }

    public static int getBarrageAlpha(Context context) {
        return getSecureIntValue(context, KEY_BARRAGE_ALPHA, 90);
    }

    public static int getBarrageCount(Context context) {
        return getSecureIntValue(context, KEY_BARRAGE_COUNT, 3);
    }

    public static int getBarrageBg(Context context) {
        return getSecureIntValue(context, KEY_BARRAGE_BACKGROUND_SWITCH, 0);
    }

    public static String getBarrageApplication(Context context) {
        return getSecureStringValue(context, KEY_BARRAGE_APPLICATION);
    }
}
