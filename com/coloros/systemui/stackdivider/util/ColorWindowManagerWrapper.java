package com.coloros.systemui.stackdivider.util;

import android.content.Context;
import android.view.WindowManager;

/* JADX INFO: loaded from: classes2.dex */
public class ColorWindowManagerWrapper {
    private static final ColorWindowManagerWrapper sInstance = new ColorWindowManagerWrapper();

    private ColorWindowManagerWrapper() {
    }

    public static ColorWindowManagerWrapper getInstance() {
        return sInstance;
    }

    public int getRotation(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService(WindowManager.class);
        if (windowManager == null) {
            return -1;
        }
        return windowManager.getDefaultDisplay().getRotation();
    }
}
