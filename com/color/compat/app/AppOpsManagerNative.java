package com.color.compat.app;

import android.app.AppOpsManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.AppOpsManagerWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class AppOpsManagerNative {

    @RequiresApi(api = 29)
    public static int OP_GET_USAGE_STATS = 43;

    @RequiresApi(api = 29)
    public static int OP_WRITE_SETTINGS = 23;
    private static final String TAG = "AppOpsManagerNative";

    private AppOpsManagerNative() {
    }

    @RequiresApi(api = 29)
    public static void setMode(AppOpsManager appOpsManager, int i, int i2, String str, int i3) {
        try {
            AppOpsManagerWrapper.setMode(appOpsManager, i, i2, str, i3);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setUidMode(AppOpsManager appOpsManager, String str, int i, int i2) {
        try {
            AppOpsManagerWrapper.setUidMode(appOpsManager, str, i, i2);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
