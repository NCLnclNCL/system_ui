package com.coloros.systemui.volume;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class VolumeSettingsValueProxy extends AbsSettingsValueProxy {
    public static final String KEY_VIBRATE_WHEN_SILENT_TOGGLE = "vibrate_when_silent";
    public static final int VIBRATE_WHEN_SILENT_OFF = 0;
    public static final int VIBRATE_WHEN_SILENT_ON = 1;

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getVibrateWhenSilentToggleState(Context context) {
        return getSystemIntValue(context, KEY_VIBRATE_WHEN_SILENT_TOGGLE, 0);
    }
}
