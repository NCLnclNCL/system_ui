package com.color.compat.os;

import android.os.Environment;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.EnvironmentWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.io.File;

/* JADX INFO: loaded from: classes2.dex */
public class EnvironmentNative {
    private static final String TAG = "EnvironmentNative";

    private EnvironmentNative() {
    }

    public static class UserEnvironmentNative {
        private Environment.UserEnvironment mUserEnvironment;
        private EnvironmentWrapper.UserEnvironmentWrapper mUserEnvironmentWrapper;

        @RequiresApi(api = 21)
        public UserEnvironmentNative(int i) {
            try {
                if (VersionUtils.isQ()) {
                    this.mUserEnvironmentWrapper = new EnvironmentWrapper.UserEnvironmentWrapper(i);
                } else {
                    if (VersionUtils.isL()) {
                        this.mUserEnvironment = new Environment.UserEnvironment(i);
                        return;
                    }
                    throw new UnSupportedApiVersionException();
                }
            } catch (Throwable th) {
                Log.e(EnvironmentNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 21)
        public File getExternalStorageDirectory() {
            try {
                if (VersionUtils.isQ()) {
                    return this.mUserEnvironmentWrapper.getExternalStorageDirectory();
                }
                if (VersionUtils.isL()) {
                    return this.mUserEnvironment.getExternalStorageDirectory();
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.w(EnvironmentNative.TAG, th.toString());
                return null;
            }
        }
    }

    @RequiresApi(api = 29)
    public static File getOppoCustomDirectory() {
        try {
            if (VersionUtils.isQ()) {
                return (File) Environment.class.getMethod("getOppoCustomDirectory", new Class[0]).invoke(null, new Object[0]);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static File getOppoProductDirectory() {
        try {
            if (VersionUtils.isQ()) {
                return (File) Environment.class.getMethod("getOppoProductDirectory", new Class[0]).invoke(null, new Object[0]);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static File getOppoEngineerDirectory() {
        try {
            if (VersionUtils.isQ()) {
                return (File) Environment.class.getMethod("getOppoEngineerDirectory", new Class[0]).invoke(null, new Object[0]);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static File getOppoVersionDirectory() {
        try {
            if (VersionUtils.isQ()) {
                return (File) Environment.class.getMethod("getOppoVersionDirectory", new Class[0]).invoke(null, new Object[0]);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
