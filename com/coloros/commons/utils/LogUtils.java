package com.coloros.commons.utils;

import android.content.Context;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.Log;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import de.mindpipe.android.logging.log4j.LogConfigurator;
import org.apache.log4j.Level;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

/* JADX INFO: loaded from: classes2.dex */
public class LogUtils {
    private static final String DFLT_TAG = "LogUtils";
    private static final int LOG_LIMIT_NUM = 1;
    public static long LOG_LIMIT_SIZE = 104857600;
    public static long LOG_LIMIT_SIZE_SYSTEM = 209715200;
    private static boolean sIsDeleteFile = true;
    private static boolean sIsDevolopMode = false;
    private static int sLevel = 2;
    private static boolean sLogToSD = false;
    private static Logger sLogger = null;
    private static int sSDLevel = 4;
    private static String sTag = "LogUtils";

    static {
        String str = SystemProperties.get("persist.sys.assert.panic");
        String str2 = SystemProperties.get("persist.sys.assert.enable");
        if (!"true".equalsIgnoreCase(str) && !"true".equalsIgnoreCase(str2)) {
            sLevel = 5;
            sIsDevolopMode = false;
        } else {
            sLevel = 2;
            sIsDevolopMode = true;
        }
        Log.i(DFLT_TAG, "qeOff: [" + str + "], qeOffMtk: [" + str2 + "], isDevolopMode: [" + sIsDevolopMode + NavigationBarInflaterView.SIZE_MOD_END);
    }

    public static void configFileOutLogger(Context context, String str, String str2) {
        int i = Settings.System.getInt(context.getContentResolver(), "phoneclone_log", -1);
        int i2 = 4;
        if (i != 0 && i == 1) {
            i2 = 3;
        }
        configFileOutLogger(context, str, str2, i2);
    }

    public static void configFileOutLogger(Context context, String str, String str2, int i) {
        if (str != null) {
            sTag = str;
        }
        sSDLevel = i;
        try {
            LogConfigurator logConfigurator = new LogConfigurator();
            logConfigurator.setFileName(str2);
            logConfigurator.setRootLevel(Level.DEBUG);
            logConfigurator.setLevel("org.apache", Level.DEBUG);
            logConfigurator.setFilePattern("%d %-5p [%c{2}]-[%L] %m%n");
            logConfigurator.setMaxFileSize(LOG_LIMIT_SIZE);
            logConfigurator.setMaxBackupSize(1);
            logConfigurator.setImmediateFlush(true);
            logConfigurator.configure();
            sLogger = Logger.getLogger(sTag);
        } catch (Exception e) {
            Log.i(sTag, "initLogger Exception: " + e);
            sLogToSD = false;
        }
    }

    public static void setLogToSD(boolean z) {
        sLogToSD = z;
    }

    public static void closeLogger() {
        sLogToSD = false;
        LogManager.shutdown();
    }

    public static boolean isDevelopMode() {
        return sIsDevolopMode;
    }

    public static boolean isDeleteFile() {
        return sIsDeleteFile;
    }

    public static boolean isLogToSD() {
        return sLogToSD;
    }

    public static void v(String str) {
        v(sTag, str);
    }

    public static void v(String str, String str2) {
        if (sLevel <= 2) {
            Log.v(str, str2);
        }
        if (!isLogToSD() || sSDLevel > 2) {
            return;
        }
        sLogger.debug(str + " " + str2);
    }

    public static void d(String str) {
        d(sTag, str);
    }

    public static void d(String str, String str2) {
        d(str, str2, null);
    }

    public static void d(String str, String str2, Throwable th) {
        if (sLevel <= 3) {
            if (th == null) {
                Log.d(str, str2);
            } else {
                Log.d(str, str2, th);
            }
        }
        if (!isLogToSD() || sSDLevel > 3) {
            return;
        }
        if (th == null) {
            sLogger.debug(str + " " + str2);
            return;
        }
        sLogger.debug(str + " " + str2, th);
    }

    public static void i(String str) {
        i(sTag, str);
    }

    public static void i(String str, String str2) {
        if (sLevel <= 4) {
            Log.i(str, str2);
        }
        if (!isLogToSD() || sSDLevel > 4) {
            return;
        }
        sLogger.info(str + " " + str2);
    }

    public static void w(String str) {
        w(sTag, str);
    }

    public static void w(String str, String str2) {
        if (sLevel <= 5) {
            Log.w(str, str2);
        }
        if (!isLogToSD() || sSDLevel > 5) {
            return;
        }
        sLogger.warn(str + " " + str2);
    }

    public static void e(String str) {
        e(sTag, str, null);
    }

    public static void e(String str, String str2) {
        e(str, str2, null);
    }

    public static void e(String str, Throwable th) {
        e(sTag, str, th);
    }

    public static void e(String str, String str2, Throwable th) {
        if (sLevel <= 6) {
            if (th == null) {
                Log.e(str, str2);
            } else {
                Log.e(str, str2, th);
            }
        }
        if (!isLogToSD() || sSDLevel > 6) {
            return;
        }
        if (th == null) {
            sLogger.error(str + " " + str2);
            return;
        }
        sLogger.error(str + " " + str2, th);
    }
}
