package com.color.compat.content;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.UserHandle;
import android.util.Log;
import android.view.Display;
import androidx.annotation.RequiresApi;
import com.color.inner.content.ContextWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.systemui.notification.smallApp.SmallApp;
import java.io.File;

/* JADX INFO: loaded from: classes2.dex */
public class ContextNative {

    @RequiresApi(api = 25)
    public static String STATUS_BAR_SERVICE = null;
    private static final String TAG = "ContextNative";

    static {
        try {
            if (VersionUtils.isQ()) {
                STATUS_BAR_SERVICE = SmallApp.SHOW_ICON;
            } else {
                if (VersionUtils.isN_MR1()) {
                    STATUS_BAR_SERVICE = SmallApp.SHOW_ICON;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private ContextNative() {
    }

    @RequiresApi(api = 21)
    public static void startActivityAsUser(Context context, Intent intent, UserHandle userHandle) {
        try {
            if (VersionUtils.isQ()) {
                ContextWrapper.startActivityAsUser(context, intent, userHandle);
            } else {
                if (VersionUtils.isL()) {
                    context.startActivityAsUser(intent, userHandle);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 21)
    public static void startActivityAsUser(Context context, Intent intent, Bundle bundle, UserHandle userHandle) {
        try {
            if (VersionUtils.isQ()) {
                ContextWrapper.startActivityAsUser(context, intent, bundle, userHandle);
            } else {
                if (VersionUtils.isL()) {
                    context.startActivityAsUser(intent, bundle, userHandle);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 24)
    public static Display getDisplay(Context context) {
        try {
            if (VersionUtils.isQ()) {
                return ContextWrapper.getDisplay(context);
            }
            if (VersionUtils.isN()) {
                return context.getDisplay();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 24)
    public static Context createCredentialProtectedStorageContext(Context context) {
        try {
            if (VersionUtils.isQ()) {
                return ContextWrapper.createCredentialProtectedStorageContext(context);
            }
            if (VersionUtils.isN()) {
                return context.createCredentialProtectedStorageContext();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 25)
    public static File getSharedPreferencesPath(Context context, String str) {
        try {
            if (VersionUtils.isQ()) {
                return ContextWrapper.getSharedPreferencesPath(context, str);
            }
            if (VersionUtils.isN_MR1()) {
                return context.getSharedPreferencesPath(str);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
