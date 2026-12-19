package com.android.systemui.statusbar;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarState {
    public static final int FULLSCREEN_USER_SWITCHER = 3;
    public static final int KEYGUARD = 1;
    public static final int SHADE = 0;
    public static final int SHADE_LOCKED = 2;

    public static String toShortString(int i) {
        if (i == 0) {
            return "SHD";
        }
        if (i == 1) {
            return "KGRD";
        }
        if (i == 2) {
            return "SHD_LCK";
        }
        if (i == 3) {
            return "FS_USRSW";
        }
        return "bad_value_" + i;
    }
}
