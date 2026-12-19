package com.color.compat.app;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.content.pm.IPackageDataObserver;
import android.content.res.Configuration;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.ActivityManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.MethodName;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class ActivityManagerNative {
    private static final String TAG = "ActivityManagerNative";
    private static HashMap<IProcessObserverNative, ActivityManagerWrapper.IProcessObserverWrapper> mIProcessObserverMap = new HashMap<>();

    public interface IPackageDataObserverNative {
        @RequiresApi(api = 22)
        void onRemoveCompleted(String str, boolean z);
    }

    public interface IProcessObserverNative {
        @RequiresApi(api = 29)
        void onForegroundActivitiesChanged(int i, int i2, boolean z);

        @RequiresApi(api = 29)
        void onForegroundServicesChanged(int i, int i2, int i3);

        @RequiresApi(api = 29)
        void onProcessDied(int i, int i2);
    }

    private static class ReflectInfo {
        private static Class<?> TYPE = RefClass.load(ReflectInfo.class, (Class<?>) IActivityManager.class);

        @MethodName(params = {String.class, IPackageDataObserver.class, int.class})
        private static RefMethod<Boolean> clearApplicationUserData;

        private ReflectInfo() {
        }
    }

    private ActivityManagerNative() {
    }

    @RequiresApi(api = 28)
    public static void forceStopPackage(ActivityManager activityManager, String str) {
        try {
            if (VersionUtils.isQ()) {
                ActivityManagerWrapper.forceStopPackage(activityManager, str);
            } else {
                if (VersionUtils.isP()) {
                    activityManager.forceStopPackage(str);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static Configuration getConfiguration() {
        try {
            return ActivityManagerWrapper.getConfiguration();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static boolean removeTask(int i) {
        try {
            return ActivityManagerWrapper.removeTask(i);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static void setProcessLimit(int i) {
        try {
            ActivityManagerWrapper.setProcessLimit(i);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 22)
    public static boolean clearApplicationUserData(ActivityManager activityManager, String str, IPackageDataObserverNative iPackageDataObserverNative) {
        try {
            if (VersionUtils.isQ()) {
                return clearAfterQ(activityManager, str, iPackageDataObserverNative);
            }
            if (VersionUtils.isL_MR1()) {
                return clearBeforeQ(activityManager, str, iPackageDataObserverNative);
            }
            throw new UnsupportedOperationException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    private static boolean clearAfterQ(ActivityManager activityManager, String str, final IPackageDataObserverNative iPackageDataObserverNative) {
        return ActivityManagerWrapper.clearApplicationUserData(activityManager, str, iPackageDataObserverNative != null ? new ActivityManagerWrapper.IPackageDataObserverWrapper() { // from class: com.color.compat.app.ActivityManagerNative.1
            public void onRemoveCompleted(String str2, boolean z) {
                iPackageDataObserverNative.onRemoveCompleted(str2, z);
            }
        } : null);
    }

    private static boolean clearBeforeQ(ActivityManager activityManager, String str, IPackageDataObserverNative iPackageDataObserverNative) throws Exception {
        return activityManager.clearApplicationUserData(str, new PackageDataObserver(iPackageDataObserverNative));
    }

    private static class PackageDataObserver extends IPackageDataObserver.Stub {
        private IPackageDataObserverNative mObserverNative;

        public PackageDataObserver(IPackageDataObserverNative iPackageDataObserverNative) {
            this.mObserverNative = iPackageDataObserverNative;
        }

        public void onRemoveCompleted(String str, boolean z) throws RemoteException {
            IPackageDataObserverNative iPackageDataObserverNative = this.mObserverNative;
            if (iPackageDataObserverNative != null) {
                iPackageDataObserverNative.onRemoveCompleted(str, z);
            }
        }
    }

    @RequiresApi(api = 22)
    public static boolean clearApplicationUserData(String str, boolean z, IPackageDataObserverNative iPackageDataObserverNative, int i) {
        try {
            if (VersionUtils.isQ()) {
                return clearAfterQ(str, z, iPackageDataObserverNative, i);
            }
            if (VersionUtils.isL_MR1()) {
                return clearBeforeQ(str, z, iPackageDataObserverNative, i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    private static boolean clearBeforeQ(String str, boolean z, IPackageDataObserverNative iPackageDataObserverNative, int i) throws Exception {
        if (VersionUtils.isP()) {
            return ActivityManager.getService().clearApplicationUserData(str, z, new PackageDataObserver(iPackageDataObserverNative), i);
        }
        return ((Boolean) ReflectInfo.clearApplicationUserData.call(android.app.ActivityManagerNative.getDefault(), str, new PackageDataObserver(iPackageDataObserverNative), Integer.valueOf(i))).booleanValue();
    }

    private static boolean clearAfterQ(String str, boolean z, final IPackageDataObserverNative iPackageDataObserverNative, int i) {
        return ActivityManagerWrapper.clearApplicationUserData(str, z, iPackageDataObserverNative != null ? new ActivityManagerWrapper.IPackageDataObserverWrapper() { // from class: com.color.compat.app.ActivityManagerNative.2
            public void onRemoveCompleted(String str2, boolean z2) {
                iPackageDataObserverNative.onRemoveCompleted(str2, z2);
            }
        } : null, i);
    }

    @RequiresApi(api = 29)
    public static long[] getProcessPss(int[] iArr) {
        try {
            return ActivityManagerWrapper.getProcessPss(iArr);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static void resumeAppSwitches() {
        try {
            ActivityManagerWrapper.resumeAppSwitches();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static boolean updateConfiguration(Configuration configuration) {
        try {
            return ActivityManagerWrapper.updateConfiguration(configuration);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static void registerProcessObserver(final IProcessObserverNative iProcessObserverNative) {
        if (iProcessObserverNative != null) {
            try {
                if (mIProcessObserverMap.get(iProcessObserverNative) != null) {
                    unregisterProcessObserver(iProcessObserverNative);
                }
                ActivityManagerWrapper.IProcessObserverWrapper iProcessObserverWrapper = new ActivityManagerWrapper.IProcessObserverWrapper() { // from class: com.color.compat.app.ActivityManagerNative.3
                    public void onForegroundActivitiesChanged(int i, int i2, boolean z) {
                        iProcessObserverNative.onForegroundActivitiesChanged(i, i2, z);
                    }

                    public void onForegroundServicesChanged(int i, int i2, int i3) {
                        iProcessObserverNative.onForegroundServicesChanged(i, i2, i3);
                    }

                    public void onProcessDied(int i, int i2) {
                        iProcessObserverNative.onProcessDied(i, i2);
                    }
                };
                ActivityManagerWrapper.registerProcessObserver(iProcessObserverWrapper);
                mIProcessObserverMap.put(iProcessObserverNative, iProcessObserverWrapper);
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
            }
        }
    }

    @RequiresApi(api = 29)
    public static void unregisterProcessObserver(IProcessObserverNative iProcessObserverNative) {
        if (iProcessObserverNative != null) {
            try {
                if (mIProcessObserverMap.get(iProcessObserverNative) != null) {
                    ActivityManagerWrapper.unregisterProcessObserver(mIProcessObserverMap.get(iProcessObserverNative));
                    mIProcessObserverMap.remove(iProcessObserverNative);
                }
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
            }
        }
    }

    @RequiresApi(api = 28)
    public static int getCurrentUser() {
        try {
            if (VersionUtils.isQ()) {
                return ActivityManagerWrapper.getCurrentUser();
            }
            if (VersionUtils.isP()) {
                return ActivityManager.getCurrentUser();
            }
            throw new UnSupportedApiVersionException();
        } catch (RuntimeException e) {
            if (e.getCause() instanceof RemoteException) {
                throw e;
            }
            Log.e(TAG, e.toString());
            return 0;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }
}
