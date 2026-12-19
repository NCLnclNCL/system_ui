package com.color.compat.os;

import android.os.IBinder;
import android.os.ServiceManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.ServiceManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ServiceManagerNative {
    private static final String TAG = "ServiceManagerNative";

    private ServiceManagerNative() {
    }

    @RequiresApi(api = 21)
    public static IBinder getService(String str) {
        try {
            if (VersionUtils.isQ()) {
                return ServiceManagerWrapper.getService(str);
            }
            if (VersionUtils.isL()) {
                return ServiceManager.getService(str);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 26)
    public static IBinder checkService(String str) {
        try {
            if (VersionUtils.isQ()) {
                return ServiceManagerWrapper.checkService(str);
            }
            if (VersionUtils.isO()) {
                return ServiceManager.checkService(str);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 28)
    public static void addService(String str, IBinder iBinder) {
        try {
            if (VersionUtils.isQ()) {
                ServiceManagerWrapper.addService(str, iBinder);
            } else {
                if (VersionUtils.isP()) {
                    ServiceManager.addService(str, iBinder);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
