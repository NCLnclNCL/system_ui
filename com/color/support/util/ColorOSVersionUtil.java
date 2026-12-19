package com.color.support.util;

import android.content.Context;
import android.util.Log;

/* JADX INFO: loaded from: classes2.dex */
public class ColorOSVersionUtil {
    public static final int COLOR_OS_1_0 = 1;
    public static final int COLOR_OS_1_2 = 2;
    public static final int COLOR_OS_1_4 = 3;
    public static final int COLOR_OS_2_0 = 4;
    public static final int COLOR_OS_2_1 = 5;
    public static final int COLOR_OS_3_0 = 6;
    public static final int COLOR_OS_3_1 = 7;
    public static final int COLOR_OS_3_2 = 8;
    public static final int COLOR_OS_5_0 = 9;
    public static final int COLOR_OS_5_1 = 10;
    public static final int COLOR_OS_5_2 = 11;
    public static final int COLOR_OS_6_0 = 12;
    public static final int COLOR_OS_6_1 = 13;
    public static final int COLOR_OS_6_2 = 14;
    public static final int COLOR_OS_6_7 = 15;
    public static final int COLOR_OS_7_0 = 16;
    public static final int COLOR_OS_7_1 = 17;
    public static final int COLOR_OS_7_2 = 18;
    private static final String TAG = "ColorOSVersionUtil";
    public static final int UNKNOWN = 0;

    public static int getColorOSVersionCode() {
        try {
            Class<?> cls = Class.forName("com.color.os.ColorBuild");
            if (cls == null) {
                return 0;
            }
            return ((Integer) cls.getDeclaredMethod("getColorOSVERSION", new Class[0]).invoke(cls, new Object[0])).intValue();
        } catch (Exception e) {
            Log.e(TAG, "getColorOSVersionCode failed. error = " + e.getMessage());
            return 0;
        }
    }

    public static String getDeviceName(Context context) {
        try {
            Class<?> cls = Class.forName("com.color.os.ColorBuild");
            return cls == null ? "" : (String) cls.getDeclaredMethod("getDeviceName", Context.class).invoke(cls, context);
        } catch (Exception e) {
            Log.e(TAG, "getDeviceName failed. error = " + e.getMessage());
            return "";
        }
    }
}
