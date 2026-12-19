package com.coloros.systemui.common.settings.others;

import android.content.Context;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class ThemeBundleUtils {
    private static boolean sImmersiveTheme = false;
    private static boolean sNavSettingBackgroundWhite = true;
    private static int sNavigationBarBackground = 0;
    private static boolean sStatusWhite = false;

    public static void init(Context context) {
        sImmersiveTheme = context.getResources().getBoolean(R.bool.is_immersive_theme);
        sStatusWhite = context.getResources().getBoolean(R.bool.is_status_white);
        sNavigationBarBackground = context.getResources().getColor(R.color.color_nav_bar_background);
        sNavSettingBackgroundWhite = context.getResources().getBoolean(R.bool.color_navbar_setting_background_white);
    }

    public static boolean getImmersiveTheme() {
        return sImmersiveTheme;
    }

    public static boolean getStatusWhite() {
        return sStatusWhite;
    }

    public static int getNavigationBarBackground() {
        return sNavigationBarBackground;
    }

    public static boolean getNavSettingBackgroundWhite() {
        return sNavSettingBackgroundWhite;
    }
}
