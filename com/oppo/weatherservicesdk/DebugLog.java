package com.oppo.weatherservicesdk;

import android.os.SystemProperties;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class DebugLog {
    private static final String LOG_TAG = "WeatherS_";
    private static boolean sIsDevolopMode = true;
    private static int sLevel = 2;

    static {
        String str = SystemProperties.get("persist.sys.assert.panic");
        String str2 = SystemProperties.get("persist.sys.assert.enable");
        if ("true".equalsIgnoreCase(str) || "true".equalsIgnoreCase(str2)) {
            return;
        }
        sLevel = 4;
        sIsDevolopMode = false;
    }

    public static boolean isDevelopMode() {
        return sIsDevolopMode;
    }

    public static boolean isLoggable(String str) {
        return Log.isLoggable(LOG_TAG + str, 4);
    }

    public static void v(String str, String str2) {
        if (sLevel <= 2) {
            Log.v(LOG_TAG + str, str2);
        }
    }

    public static void d(String str, String str2) {
        if (sLevel <= 3) {
            Log.d(LOG_TAG + str, str2);
        }
    }

    public static void i(String str, String str2) {
        if (sLevel <= 4) {
            Log.i(LOG_TAG + str, str2);
        }
    }

    public static void w(String str, String str2, Throwable th) {
        if (sLevel <= 5) {
            Log.w(LOG_TAG + str, str2, th);
        }
    }

    public static void w(String str, String str2) {
        if (sLevel <= 5) {
            Log.w(LOG_TAG + str, str2);
        }
    }

    public static void e(String str, String str2) {
        if (sLevel <= 6) {
            Log.e(LOG_TAG + str, str2);
        }
    }

    public static void e(String str, String str2, Throwable th) {
        if (sLevel <= 6) {
            Log.e(LOG_TAG + str, str2, th);
        }
    }
}
