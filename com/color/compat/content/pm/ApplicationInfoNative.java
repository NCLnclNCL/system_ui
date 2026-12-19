package com.color.compat.content.pm;

import android.content.pm.ApplicationInfo;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.pm.ApplicationInfoWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefInt;

/* JADX INFO: loaded from: classes2.dex */
public class ApplicationInfoNative {
    private static final String TAG = "ApplicationInfoNative";

    private static class ReflectInfo {
        private static Class<?> TYPE = RefClass.load(ReflectInfo.class, (Class<?>) ApplicationInfo.class);
        private static RefInt oppoFreezeState;

        private ReflectInfo() {
        }
    }

    private ApplicationInfoNative() {
    }

    @RequiresApi(api = 21)
    public static int getVersionCode(ApplicationInfo applicationInfo) {
        try {
            if (VersionUtils.isQ()) {
                return ApplicationInfoWrapper.getVersionCode(applicationInfo);
            }
            if (VersionUtils.isL()) {
                return applicationInfo.versionCode;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 21)
    public static void setVersionCode(ApplicationInfo applicationInfo, int i) {
        try {
            if (VersionUtils.isQ()) {
                ApplicationInfoWrapper.setVersionCode(applicationInfo, i);
            } else {
                if (VersionUtils.isL()) {
                    applicationInfo.versionCode = i;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 28)
    public static long getLongVersionCode(ApplicationInfo applicationInfo) {
        try {
            if (VersionUtils.isQ()) {
                return ApplicationInfoWrapper.getLongVersionCode(applicationInfo);
            }
            if (VersionUtils.isP()) {
                return applicationInfo.longVersionCode;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1L;
        }
    }

    @RequiresApi(api = 28)
    public static void setLongVersionCode(ApplicationInfo applicationInfo, long j) {
        try {
            if (VersionUtils.isQ()) {
                ApplicationInfoWrapper.setLongVersionCode(applicationInfo, j);
            } else {
                if (VersionUtils.isP()) {
                    applicationInfo.setVersionCode(j);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 28)
    public static boolean isSystemApp(ApplicationInfo applicationInfo) {
        try {
            if (VersionUtils.isQ()) {
                return ApplicationInfoWrapper.isSystemApp(applicationInfo);
            }
            if (VersionUtils.isP()) {
                return applicationInfo.isSystemApp();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 28)
    public static String getBaseCodePath(ApplicationInfo applicationInfo) {
        try {
            if (VersionUtils.isQ()) {
                return ApplicationInfoWrapper.getBaseCodePath(applicationInfo);
            }
            if (VersionUtils.isP()) {
                return applicationInfo.getBaseCodePath();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 28)
    public static int getColorFreezeState(ApplicationInfo applicationInfo) {
        try {
            if (VersionUtils.isQ()) {
                return ApplicationInfoWrapper.getColorFreezeState(applicationInfo);
            }
            if (VersionUtils.isP()) {
                return ReflectInfo.oppoFreezeState.getWithException(applicationInfo);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 28)
    public static void setColorFreezeState(ApplicationInfo applicationInfo, int i) {
        try {
            if (VersionUtils.isQ()) {
                ApplicationInfoWrapper.setColorFreezeState(applicationInfo, i);
            } else {
                if (VersionUtils.isP()) {
                    ReflectInfo.oppoFreezeState.set(applicationInfo, i);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
