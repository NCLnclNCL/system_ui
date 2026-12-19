package com.oppo.music.utils;

import android.os.SystemProperties;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public final class MyLog {
    private static final boolean LOGD = true;
    private static final boolean LOGE = true;
    private static final boolean LOGI = true;
    private static final boolean LOGV = true;
    private static final boolean LOGW = true;
    private static final String TAG = "MusicJar+";
    private static final boolean bLog = SystemProperties.getBoolean("persist.sys.assert.panic", false);

    public static int v(String str, String str2) {
        if (!bLog) {
            return -1;
        }
        return Log.v(TAG + str, str2);
    }

    public static int v(String str, String str2, Throwable th) {
        if (!bLog) {
            return -1;
        }
        return Log.v(TAG + str, str2, th);
    }

    public static int d(String str, String str2) {
        if (!bLog) {
            return -1;
        }
        return Log.d(TAG + str, str2);
    }

    public static int d(String str, String str2, Throwable th) {
        if (!bLog) {
            return -1;
        }
        return Log.d(TAG + str, str2, th);
    }

    public static int i(String str, String str2) {
        if (!bLog) {
            return -1;
        }
        return Log.i(TAG + str, str2);
    }

    public static int i(String str, String str2, Throwable th) {
        if (!bLog) {
            return -1;
        }
        return Log.i(TAG + str, str2, th);
    }

    public static int w(String str, String str2) {
        if (!bLog) {
            return -1;
        }
        return Log.w(TAG + str, str2);
    }

    public static int w(String str, String str2, Throwable th) {
        if (!bLog) {
            return -1;
        }
        return Log.w(TAG + str, str2, th);
    }

    public static int e(String str, String str2) {
        return Log.e(TAG + str, str2);
    }

    public static int e(String str, String str2, Throwable th) {
        return Log.e(TAG + str, str2, th);
    }
}
