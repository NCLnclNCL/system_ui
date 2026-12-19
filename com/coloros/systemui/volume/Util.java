package com.coloros.systemui.volume;

import android.view.View;

/* JADX INFO: loaded from: classes2.dex */
class Util extends com.android.settingslib.volume.Util {
    Util() {
    }

    public static String logTag(Class<?> cls) {
        String str = "vol.";
        if (cls != null) {
            str = "vol." + cls.getSimpleName();
        }
        return str.length() < 23 ? str : str.substring(0, 23);
    }

    public static String ringerModeToString(int i) {
        if (i == 0) {
            return "RINGER_MODE_SILENT";
        }
        if (i == 1) {
            return "RINGER_MODE_VIBRATE";
        }
        if (i == 2) {
            return "RINGER_MODE_NORMAL";
        }
        return "RINGER_MODE_UNKNOWN_" + i;
    }

    public static final void setVisOrGone(View view, boolean z) {
        if (view != null) {
            if ((view.getVisibility() == 0) == z) {
                return;
            }
            view.setVisibility(z ? 0 : 8);
        }
    }
}
