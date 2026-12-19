package com.color.support.util;

import android.app.Activity;
import android.content.Context;
import android.graphics.Point;
import android.os.Build;
import android.view.WindowManager;

/* JADX INFO: loaded from: classes2.dex */
public class ColorOrientationUtil {
    public static final int ORIENTATION_LANDSCAPE = 2;
    public static final int ORIENTATION_PORTRAIT = 1;

    public static boolean isPortrait(int i) {
        return i == 1;
    }

    public static boolean isPortrait(Context context) {
        return getRealOrientation(context) == 1;
    }

    public static int getRealOrientation(Context context) {
        Point screenSize = getScreenSize(context);
        return (screenSize.x <= screenSize.y || isInMultiWindowMode(context)) ? 1 : 2;
    }

    public static Point getScreenSize(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        Point point = new Point();
        windowManager.getDefaultDisplay().getRealSize(point);
        return point;
    }

    public static boolean isInMultiWindowMode(Context context) {
        if (!(context instanceof Activity) || Build.VERSION.SDK_INT < 24) {
            return false;
        }
        return ((Activity) context).isInMultiWindowMode();
    }
}
