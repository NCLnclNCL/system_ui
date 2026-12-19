package com.android.systemui;

import android.view.View;
import android.widget.TextView;

/* JADX INFO: loaded from: classes2.dex */
public class FontSizeUtils {
    public static final float LARGE_TEXT_SCALE = 1.3f;

    public static void updateFontSize(View view, int i, int i2) {
        updateFontSize((TextView) view.findViewById(i), i2);
    }

    public static void updateFontSize(TextView textView, int i) {
        if (textView != null) {
            textView.setTextSize(0, textView.getResources().getDimensionPixelSize(i));
        }
    }
}
