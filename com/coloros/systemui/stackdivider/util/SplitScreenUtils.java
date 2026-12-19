package com.coloros.systemui.stackdivider.util;

import android.app.OppoActivityManager;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.DisplayMetrics;
import com.color.app.ColorAppInfo;
import com.coloros.common.util.LogUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenUtils {
    private static final String TAG = "SplitScreenUtils";

    public static List<ColorAppInfo> getAllTopAppInfo() {
        try {
            return new OppoActivityManager().getAllTopAppInfos();
        } catch (Throwable th) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getAllTopAppInfo t:" + th.getMessage(), th);
            return null;
        }
    }

    public static String getCurrentTopActivityNameInActivityStack(Context context) {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getCurrentTopActivityNameInActivityStack: " + e.getMessage(), e);
            topActivityComponentName = null;
        }
        return topActivityComponentName != null ? topActivityComponentName.getClassName() : "";
    }

    public static String getCurrentTopPackageName(Context context) {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getCurrentTopPackageName: " + e.getMessage(), e);
            topActivityComponentName = null;
        }
        return topActivityComponentName != null ? topActivityComponentName.getPackageName() : "";
    }

    public static boolean isUserSetup(Context context) {
        ContentResolver contentResolver = context.getContentResolver();
        return (Settings.Global.getInt(contentResolver, "device_provisioned", 0) == 0 || Settings.Secure.getInt(contentResolver, "user_setup_complete", 0) == 0) ? false : true;
    }

    public static Rect getScreenRect(Context context) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        return new Rect(0, 0, displayMetrics.widthPixels, displayMetrics.heightPixels);
    }

    public static String getCurrentTopAppLabel(Context context) {
        CharSequence applicationLabel;
        OppoActivityManager oppoActivityManager = new OppoActivityManager();
        try {
            PackageManager packageManager = context.getPackageManager();
            ApplicationInfo topApplicationInfo = oppoActivityManager.getTopApplicationInfo();
            if (topApplicationInfo != null && (applicationLabel = packageManager.getApplicationLabel(topApplicationInfo)) != null) {
                return applicationLabel.toString();
            }
            return "";
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getCurrentTopAppLa" + e.getMessage(), e);
            return "";
        }
    }
}
