package com.color.compat.os;

import android.os.PowerManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.PowerManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;

/* JADX INFO: loaded from: classes2.dex */
public class PowerManagerNative {
    private static final String TAG = "PowerManagerNative";

    private static class ReflectInfo {
        public static Class<?> TYPE = RefClass.load(ReflectInfo.class, (Class<?>) PowerManager.class);
        public static RefMethod<Boolean> getDisplayAodStatus;
        public static RefMethod<Integer> getMaximumScreenBrightnessSetting;
        public static RefMethod<Integer> getMinimumScreenBrightnessSetting;

        private ReflectInfo() {
        }
    }

    private PowerManagerNative() {
    }

    @RequiresApi(api = 24)
    public static int getMaximumScreenBrightnessSetting(PowerManager powerManager) {
        try {
            if (VersionUtils.isQ()) {
                return PowerManagerWrapper.getMaximumScreenBrightnessSetting(powerManager);
            }
            if (VersionUtils.isN()) {
                return ReflectInfo.getMaximumScreenBrightnessSetting.call(powerManager, new Object[0]).intValue();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 24)
    public static int getMinimumScreenBrightnessSetting(PowerManager powerManager) {
        try {
            if (VersionUtils.isQ()) {
                return PowerManagerWrapper.getMinimumScreenBrightnessSetting(powerManager);
            }
            if (VersionUtils.isN()) {
                return ReflectInfo.getMinimumScreenBrightnessSetting.call(powerManager, new Object[0]).intValue();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static void wakeUp(PowerManager powerManager, long j, String str) {
        try {
            if (VersionUtils.isQ()) {
                PowerManagerWrapper.wakeUp(powerManager, j, str);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 28)
    public static void goToSleep(PowerManager powerManager, long j) {
        try {
            if (VersionUtils.isQ()) {
                PowerManagerWrapper.goToSleep(powerManager, j);
            } else {
                if (VersionUtils.isP()) {
                    powerManager.goToSleep(j);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 24)
    public static boolean getDisplayAodStatus(PowerManager powerManager) {
        try {
            if (VersionUtils.isQ()) {
                return PowerManagerWrapper.getDisplayAodStatus(powerManager);
            }
            if (VersionUtils.isN()) {
                return ReflectInfo.getDisplayAodStatus.call(powerManager, new Object[0]).booleanValue();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static int getRealMaximumScreenBrightnessSetting() {
        try {
            if (VersionUtils.isQ()) {
                return PowerManagerWrapper.getRealMaximumScreenBrightnessSetting();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 255;
        }
    }

    @RequiresApi(api = 29)
    public static int getRealMinimumScreenBrightnessSetting() {
        try {
            if (VersionUtils.isQ()) {
                return PowerManagerWrapper.getRealMinimumScreenBrightnessSetting();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 255;
        }
    }

    @RequiresApi(api = 28)
    public static void shutdown(PowerManager powerManager, boolean z, String str, boolean z2) {
        try {
            if (VersionUtils.isQ()) {
                PowerManagerWrapper.shutdown(powerManager, z, str, z2);
            } else {
                if (VersionUtils.isP()) {
                    powerManager.shutdown(z, str, z2);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static int[] getWakeLockedUids(PowerManager powerManager) {
        try {
            if (VersionUtils.isQ()) {
                return PowerManagerWrapper.getWakeLockedUids(powerManager);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
