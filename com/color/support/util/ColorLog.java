package com.color.support.util;

import android.util.Log;

/* JADX INFO: loaded from: classes2.dex */
public class ColorLog {
    private static final String STACK_TAG = "StackTrace";
    private static final boolean STACK_TRACE = false;

    public static void printStackTrace(StackTraceElement[] stackTraceElementArr, String str, boolean z) {
    }

    public static void v(String str, String str2) {
        Log.v(str, str2);
    }

    public static void v(boolean z, String str, String str2) {
        if (z) {
            Log.v(str, str2);
        }
    }

    public static void v(String str, String str2, Throwable th) {
        Log.v(str, str2, th);
    }

    public static void v(boolean z, String str, String str2, Throwable th) {
        if (z) {
            Log.v(str, str2, th);
        }
    }

    public static void d(String str, String str2) {
        Log.d(str, str2);
    }

    public static void d(boolean z, String str, String str2) {
        if (z) {
            Log.d(str, str2);
        }
    }

    public static void d(String str, String str2, Throwable th) {
        Log.d(str, str2, th);
    }

    public static void d(boolean z, String str, String str2, Throwable th) {
        if (z) {
            Log.d(str, str2, th);
        }
    }

    public static void i(String str, String str2) {
        Log.i(str, str2);
    }

    public static void i(boolean z, String str, String str2) {
        if (z) {
            Log.i(str, str2);
        }
    }

    public static void i(String str, String str2, Throwable th) {
        Log.i(str, str2, th);
    }

    public static void i(boolean z, String str, String str2, Throwable th) {
        if (z) {
            Log.i(str, str2, th);
        }
    }

    public static void w(String str, String str2) {
        Log.w(str, str2);
    }

    public static void w(boolean z, String str, String str2) {
        if (z) {
            Log.w(str, str2);
        }
    }

    public static void w(String str, String str2, Throwable th) {
        Log.w(str, str2, th);
    }

    public static void w(boolean z, String str, String str2, Throwable th) {
        if (z) {
            Log.w(str, str2, th);
        }
    }

    public static void e(String str, String str2) {
        Log.e(str, str2);
    }

    public static void e(boolean z, String str, String str2) {
        if (z) {
            Log.e(str, str2);
        }
    }

    public static void e(String str, String str2, Throwable th) {
        Log.e(str, str2, th);
    }

    public static void e(boolean z, String str, String str2, Throwable th) {
        if (z) {
            Log.e(str, str2, th);
        }
    }

    public static void wtf(String str, String str2) {
        Log.wtf(str, str2);
    }

    public static void wtf(boolean z, String str, String str2) {
        if (z) {
            Log.wtf(str, str2);
        }
    }

    public static void wtf(String str, Throwable th) {
        Log.wtf(str, th);
    }

    public static void wtf(boolean z, String str, Throwable th) {
        if (z) {
            Log.wtf(str, th);
        }
    }
}
