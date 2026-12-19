package com.coloros.common.util;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.Log;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.notification.util.NotificationUtil;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class LogUtil {
    private static final String LEVEL_DEBUG = "systemui_debug";
    private static final int LEVEL_INTERNAL_BIT = 16;
    private static final String LEVEL_INTERNAL_DEBUG = "systemui_internal_debug";
    private static final int LEVEL_INTERNAL_KEYGUARD_BIT = 16;
    private static final int LEVEL_INTERNAL_NOTIFICATION_BIT = 256;
    private static final int LEVEL_INTERNAL_OTHERS_BIT = 4096;
    private static final int LEVEL_INTERNAL_STATUSBAR_BIT = 1;
    private static final int LEVEL_NORMAL_BIT = 1;
    private static final int LEVEL_TRACE_BIT = 256;
    public static final String TAG = "SystemUi--";
    private static Context sContext = null;
    public static boolean sInternal = false;
    private static boolean sInternalKeyguard = false;
    private static boolean sInternalNotification = false;
    private static boolean sInternalOthers = false;
    private static boolean sInternalStatusBar = false;
    private static boolean sIsReleaseVersion = false;
    public static boolean sNormal = false;
    private static String sSeparator = "-->";
    public static boolean sTrace;
    private static Uri sUriDebug;
    private static Uri sUriDebugInternal;
    private static HashMap<String, Boolean> sTags = new HashMap<>();
    public static final String TAG_COMMON = "Common";
    public static final String TAG_KEYGUARD = "Keyguard";
    public static final String TAG_NOTIFICATION = "Notification";
    public static final String TAG_STATUSBAR = "Statusbar";
    public static final String TAG_NAVBAR = "NavBar";
    public static final String TAG_BACKUPRESTORE = "BackupRestore";
    public static final String TAG_RECOVERY = "Recovery";
    public static final String TAG_STACK_DIVIDER = "StackDivider";
    public static final String TAG_AOD = "Aod";
    public static final String TAG_EP = "EdgePanel";
    public static final String TAG_VOLUME = "Volume";
    public static final String TAG_AV = "AirView";
    private static String[] TAGS = {TAG_COMMON, TAG_KEYGUARD, TAG_NOTIFICATION, TAG_STATUSBAR, TAG_NAVBAR, TAG_BACKUPRESTORE, TAG_RECOVERY, TAG_STACK_DIVIDER, TAG_AOD, TAG_EP, TAG_VOLUME, TAG_AV};

    public interface IDebug {
        String debugInfo();
    }

    private static boolean isDebug(int i, int i2) {
        return (i & i2) != 0;
    }

    public static void init(Context context, Handler handler) {
        sContext = context.getApplicationContext();
        sUriDebug = Settings.Global.getUriFor(LEVEL_DEBUG);
        sUriDebugInternal = Settings.Global.getUriFor(LEVEL_INTERNAL_DEBUG);
        sIsReleaseVersion = SystemProperties.getBoolean("ro.build.release_type", false);
        updateLevel();
        updateInternalLevel();
        NotificationUtil.updateNotificationDebugLog();
        for (String str : TAGS) {
            sTags.put(str, true);
        }
        new LogObserver(handler).observer(context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateLevel() {
        int debugState = getDebugState(LEVEL_DEBUG);
        FeatureOption.updateisPanicVersion();
        boolean z = false;
        sNormal = FeatureOption.isPanicVersion() || isDebug(debugState, 1);
        sInternal = FeatureOption.isPanicVersion() && isDebug(debugState, 16);
        if (FeatureOption.isPanicVersion() && isDebug(debugState, 256)) {
            z = true;
        }
        sTrace = z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateInternalLevel() {
        int debugState = getDebugState(LEVEL_INTERNAL_DEBUG);
        boolean z = false;
        sInternalStatusBar = FeatureOption.isPanicVersion() && isDebug(debugState, 1);
        sInternalKeyguard = FeatureOption.isPanicVersion() && isDebug(debugState, 16);
        sInternalNotification = FeatureOption.isPanicVersion() && isDebug(debugState, 256);
        if (FeatureOption.isPanicVersion() && isDebug(debugState, 4096)) {
            z = true;
        }
        sInternalOthers = z;
    }

    private static boolean isInternalEnable(String str) {
        boolean z = sInternal || sTrace;
        if (z) {
            return z;
        }
        byte b = -1;
        int iHashCode = str.hashCode();
        if (iHashCode != -66228543) {
            if (iHashCode != 573179846) {
                if (iHashCode == 759553291 && str.equals(TAG_NOTIFICATION)) {
                    b = 2;
                }
            } else if (str.equals(TAG_KEYGUARD)) {
                b = 1;
            }
        } else if (str.equals(TAG_STATUSBAR)) {
            b = 0;
        }
        if (b == 0) {
            return sInternalStatusBar;
        }
        if (b == 1) {
            return sInternalKeyguard;
        }
        if (b == 2) {
            return sInternalNotification;
        }
        return sInternalOthers;
    }

    public static void setTag(String str, boolean z) {
        sTags.put(str, Boolean.valueOf(z));
    }

    private static boolean isTagEnable(String str) {
        if (sTags.containsKey(str)) {
            return sTags.get(str).booleanValue();
        }
        return false;
    }

    public static void normal(String str, String str2, String str3) {
        if (sNormal && isTagEnable(str)) {
            Log.d(TAG + str, str2 + sSeparator + str3);
        }
    }

    public static void normal(String str, String str2, IDebug iDebug) {
        if (sNormal && isTagEnable(str)) {
            Log.d(TAG + str, str2 + sSeparator + iDebug.debugInfo());
        }
    }

    public static void wraning(String str, String str2, String str3) {
        if (isTagEnable(str)) {
            Log.d(TAG + str, str2 + sSeparator + str3);
        }
    }

    public static void internal(String str, String str2, String str3) {
        if (isInternalEnable(str) && isTagEnable(str)) {
            Log.d(TAG + str, str2 + sSeparator + str3);
        }
    }

    public static void internal(String str, String str2, IDebug iDebug) {
        if (isInternalEnable(str) && isTagEnable(str)) {
            Log.d(TAG + str, str2 + sSeparator + iDebug.debugInfo());
        }
    }

    public static void trace(String str, String str2, String str3, Throwable th) {
        if (sTrace && isTagEnable(str)) {
            if (sIsReleaseVersion) {
                Log.e(TAG + str, str2 + sSeparator + str3);
                return;
            }
            Log.e(TAG + str, str2 + sSeparator + str3, th);
        }
    }

    public static String getSeparator() {
        return sSeparator;
    }

    public static void setSeparator(String str) {
        sSeparator = str;
    }

    private static String getCompleteMessage(String str, Throwable th) {
        StringBuilder sb = new StringBuilder();
        if (str != null) {
            sb.append(str);
            sb.append(": ");
        }
        sb.append(th.getMessage());
        while (true) {
            th = th.getCause();
            if (th != null) {
                sb.append(": ");
                sb.append(th.getMessage());
            } else {
                return sb.toString();
            }
        }
    }

    static class LogObserver extends ContentObserver {
        public LogObserver(Handler handler) {
            super(handler);
        }

        public void observer(Context context) {
            ContentResolver contentResolver = context.getContentResolver();
            contentResolver.registerContentObserver(LogUtil.sUriDebug, false, this);
            contentResolver.registerContentObserver(LogUtil.sUriDebugInternal, false, this);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            super.onChange(z, uri);
            if (LogUtil.sUriDebug == null || !LogUtil.sUriDebug.equals(uri)) {
                if (LogUtil.sUriDebugInternal == null || !LogUtil.sUriDebugInternal.equals(uri)) {
                    return;
                }
                LogUtil.updateInternalLevel();
                return;
            }
            LogUtil.updateLevel();
            NotificationUtil.updateNotificationDebugLog();
        }
    }

    public static void setNormalDebugState(boolean z) {
        setDebugState(LEVEL_DEBUG, 1, z);
    }

    public static boolean isNormalDebug() {
        return isDebug(LEVEL_DEBUG, 1);
    }

    public static void setInternalDebugState(boolean z) {
        setDebugState(LEVEL_DEBUG, 16, z);
    }

    public static boolean isInternalDebug() {
        return isDebug(LEVEL_DEBUG, 16);
    }

    public static void setTraceDebugState(boolean z) {
        setDebugState(LEVEL_DEBUG, 256, z);
    }

    public static boolean isTraceDebug() {
        return isDebug(LEVEL_DEBUG, 256);
    }

    public static void setInternalStatusbarDebugState(boolean z) {
        setDebugState(LEVEL_INTERNAL_DEBUG, 1, z);
    }

    public static boolean isInternalStatusbarDebug() {
        return isDebug(LEVEL_INTERNAL_DEBUG, 1);
    }

    public static void setInternalKeyguardDebugState(boolean z) {
        setDebugState(LEVEL_INTERNAL_DEBUG, 16, z);
    }

    public static boolean isInternalKeyguardDebug() {
        return isDebug(LEVEL_INTERNAL_DEBUG, 16);
    }

    public static void setInternalNotificationDebugState(boolean z) {
        setDebugState(LEVEL_INTERNAL_DEBUG, 256, z);
    }

    public static boolean isInternalNotificationDebug() {
        return isDebug(LEVEL_INTERNAL_DEBUG, 256);
    }

    public static void setInternalOthersDebugState(boolean z) {
        setDebugState(LEVEL_INTERNAL_DEBUG, 4096, z);
    }

    public static boolean isInternalOthersDebug() {
        return isDebug(LEVEL_INTERNAL_DEBUG, 4096);
    }

    private static boolean isDebug(String str, int i) {
        return (getDebugState(str) & i) != 0;
    }

    private static void setDebugState(String str, int i, boolean z) {
        int debugState = getDebugState(str);
        Settings.Global.putInt(sContext.getContentResolver(), str, z ? i | debugState : (~i) & debugState);
    }

    private static int getDebugState(String str) {
        try {
            return Settings.Global.getInt(sContext.getContentResolver(), str);
        } catch (Settings.SettingNotFoundException e) {
            Log.d(TAG, "getDebugState, e = " + e.toString());
            return 0;
        }
    }
}
