package com.coloros.systemui.keyguard.wallpaper;

import android.widget.TextView;

/* JADX INFO: loaded from: classes2.dex */
public class ShadowController {
    public static final int SHADOW_COLOR_BLACK = 855638016;
    public static final int SHADOW_COLOR_WHITE = -855638017;
    public static final float TEXT_SHADOW_DX = 0.0f;
    public static final float TEXT_SHADOW_DY = 0.0f;
    public static final float TEXT_SHADOW_RADIUS = 6.0f;
    private static boolean sSupportsDarkText;

    public static void updateTextShadowColor(boolean z) {
        sSupportsDarkText = z;
    }

    public static void setShadowLayer(TextView... textViewArr) {
        for (TextView textView : textViewArr) {
            if (textView != null) {
                if (sSupportsDarkText) {
                    textView.setShadowLayer(6.0f, 0.0f, 0.0f, SHADOW_COLOR_WHITE);
                } else {
                    textView.setShadowLayer(6.0f, 0.0f, 0.0f, SHADOW_COLOR_BLACK);
                }
            }
        }
    }
}
