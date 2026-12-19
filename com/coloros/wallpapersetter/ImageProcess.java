package com.coloros.wallpapersetter;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;

/* JADX INFO: loaded from: classes2.dex */
public class ImageProcess {
    public static final int BLACK = -10000537;
    public static final int BRIGHT_WALLPAPER_BRIGHTNESS = 600;
    private static final boolean DEBUG = BaseUtils.DEBUG;
    public static final int POSITION_B = 2;
    public static final int POSITION_G = 1;
    public static final int POSITION_R = 0;
    private static final String TAG = "WS.ImageProcess";
    private static final int VALIDITY_B = 180;
    private static final int VALIDITY_G = 180;
    private static final int VALIDITY_R = 180;
    public static final int WHITE = -1;

    public static native int[] calculateTextColorNative(Bitmap bitmap, int i, int i2, int i3, int i4, int i5);

    public static native int getBitmapBrightnessValue(Bitmap bitmap);

    public static native int getBitmapBrightnessValue(Bitmap bitmap, int i, int i2, int i3, int i4);

    public static native int getBitmapBrightnessValue(int[] iArr, int i, int i2, int i3, int i4, int i5, int i6);

    public static native boolean saveBitmap(Bitmap bitmap, String str);

    static {
        System.loadLibrary("coloros_image_process");
    }

    public static int calculateTextColor(Bitmap bitmap, Rect rect, int i) {
        if (!checkArguments(bitmap, rect)) {
            return -1;
        }
        int[] iArr = {255, 255, 255};
        if (checkWhite(calculateTextColorNative(bitmap, rect.left, rect.top, rect.right, rect.bottom, i))) {
            return -1;
        }
        return BLACK;
    }

    private static boolean checkArguments(Bitmap bitmap, Rect rect) {
        boolean z = false;
        if (bitmap == null || bitmap.isRecycled() || rect == null) {
            if (DEBUG) {
                Log.w(TAG, "Arguments illegal, bitmap or rect useless.");
            }
        } else if (new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight()).contains(rect)) {
            z = true;
        } else if (DEBUG) {
            Log.w(TAG, "Arguments illegal, rect isn't in bitmap's region.");
        }
        if (!z && DEBUG) {
            Log.w(TAG, "Arguments illegal, do nothing about calculate, we will return Default Color.");
        }
        return z;
    }

    private static boolean checkWhite(int[] iArr) {
        return (iArr[0] < 180 && iArr[1] < 180) || (iArr[0] + iArr[1]) + iArr[2] < 600;
    }
}
