package com.coloros.common.util;

import android.app.ActivityManager;
import android.app.ColorStatusBarManager;
import android.app.OppoActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.RemoteException;
import android.os.UserHandle;
import android.util.Log;
import java.util.List;
import oppo.util.OppoMultiLauncherUtil;

/* JADX INFO: loaded from: classes2.dex */
public class AppInfoUtil {
    public static final String TAG = "ApkInfoUtil";

    public static boolean isSystemApk(String str, Context context) {
        try {
            return (context.getPackageManager().getApplicationInfo(str, 128).flags & 1) != 0;
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Exception: " + e.getMessage(), e);
            return false;
        }
    }

    public static boolean isAppAtTop(String str, int i) {
        if (OppoMultiLauncherUtil.getInstance().isMultiApp(str)) {
            ApplicationInfo currentTopAppPackageNameAndUid = getCurrentTopAppPackageNameAndUid();
            return currentTopAppPackageNameAndUid != null && currentTopAppPackageNameAndUid.packageName != null && currentTopAppPackageNameAndUid.packageName.equals(str) && UserHandle.getUserId(currentTopAppPackageNameAndUid.uid) == i;
        }
        return isAppAtTop(str);
    }

    public static boolean isAppAtTop(String str) {
        String currentTopAppPackageName = getCurrentTopAppPackageName();
        return currentTopAppPackageName != null && currentTopAppPackageName.equals(str);
    }

    public static ApplicationInfo getCurrentTopAppPackageNameAndUid() {
        try {
            return new OppoActivityManager().getTopApplicationInfo();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getCurrentTopAppPackageName:" + e.getMessage(), e);
            return null;
        }
    }

    public static String getCurrentTopAppPackageName() {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getCurrentTopAppPackageName() e = " + e.getMessage(), e);
            topActivityComponentName = null;
        }
        return topActivityComponentName != null ? topActivityComponentName.getPackageName() : "";
    }

    public static String getTopActivityComponentName() {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getCurrentTopAppPackageName() e = " + e.getMessage(), e);
            topActivityComponentName = null;
        }
        return topActivityComponentName != null ? topActivityComponentName.getClassName() : "";
    }

    public static String getTopFullScreenApp(Context context) {
        List allTopPkgName = new OppoActivityManager().getAllTopPkgName();
        return (allTopPkgName == null || allTopPkgName.size() <= 0) ? "" : (String) allTopPkgName.get(0);
    }

    public static String getAppNameByPkgName(Context context, String str) {
        PackageManager packageManager = context.getPackageManager();
        try {
            return packageManager.getApplicationInfo(str, 0).loadLabel(packageManager).toString();
        } catch (Exception unused) {
            return "";
        }
    }

    public static String getAppNameByPkgNameIncludeMutiApp(Context context, String str, int i) {
        if (UserHandle.getUserId(i) == 999) {
            return OppoMultiLauncherUtil.getInstance().getAliasByPackage(str);
        }
        return getAppNameByPkgName(context, str);
    }

    public static boolean compareVersion(String str, String str2) {
        Log.i(TAG, "A:" + str + " B:" + str2);
        if (str != null && !str.equals("") && str2 != null && !str2.equals("")) {
            if (str.equals(str2)) {
                return true;
            }
            String[] strArrSplit = str.split("\\.");
            String[] strArrSplit2 = str2.split("\\.");
            int length = strArrSplit.length < strArrSplit2.length ? strArrSplit.length : strArrSplit2.length;
            for (int i = 0; i < length; i++) {
                if (Integer.parseInt(strArrSplit2[i]) > Integer.parseInt(strArrSplit[i])) {
                    Log.i(TAG, "B:" + Integer.parseInt(strArrSplit2[i]) + " > A:" + Integer.parseInt(strArrSplit[i]));
                    return true;
                }
                if (Integer.parseInt(strArrSplit2[i]) < Integer.parseInt(strArrSplit[i])) {
                    Log.i(TAG, "B:" + Integer.parseInt(strArrSplit2[i]) + " < A:" + Integer.parseInt(strArrSplit[i]));
                    return false;
                }
            }
        }
        return false;
    }

    public static String getVersion(Context context, String str) {
        try {
            return context.getPackageManager().getPackageInfo(str, 0).versionName;
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "GetVersion failed! e:" + e.getMessage(), e);
            return null;
        }
    }

    public static String getAppName(PackageManager packageManager, String str, int i) {
        PackageInfo packageInfoAsUser;
        try {
            packageInfoAsUser = packageManager.getPackageInfoAsUser(str, 0, UserHandle.getUserId(i));
        } catch (PackageManager.NameNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getAppName: " + e.getMessage(), e);
            packageInfoAsUser = null;
        }
        if (packageInfoAsUser != null) {
            return isMultiAppUid(str, i) ? OppoMultiLauncherUtil.getInstance().getAliasByPackage(str) : packageInfoAsUser.applicationInfo.loadLabel(packageManager).toString();
        }
        return "";
    }

    public static boolean isMultiAppUid(String str, int i) {
        return OppoMultiLauncherUtil.getInstance().isMultiApp(str) && 999 == UserHandle.getUserId(i);
    }

    public static boolean getTopIsFullscreen() {
        try {
            return new ColorStatusBarManager().getTopIsFullscreen();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, " getTopIsFullscreen error e = " + e.getMessage(), e);
            return false;
        }
    }

    public static boolean isPackageExist(Context context, String str) {
        if (str != null && !"".equals(str)) {
            try {
                context.getPackageManager().getApplicationInfoAsUser(str, 8192, ActivityManager.getCurrentUser());
                return true;
            } catch (PackageManager.NameNotFoundException unused) {
            }
        }
        return false;
    }
}
