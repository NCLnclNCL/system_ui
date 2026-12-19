package com.color.compat.content.pm;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageStats;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.pm.PackageManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.MethodName;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PackageManagerNative {

    @RequiresApi(api = 29)
    public static int COLOR_STATE_FREEZE_FREEZED = 2;

    @RequiresApi(api = 29)
    public static int COLOR_UNFREEZE_FLAG_NORMAL = 1;

    @RequiresApi(api = 29)
    public static int FLAG_PERMISSION_REVIEW_REQUIRED = 64;

    @RequiresApi(api = 29)
    public static int INSTALL_FAILED_INVALID_URI = -3;

    @RequiresApi(api = 21)
    public static int INSTALL_REPLACE_EXISTING = 0;
    private static final String TAG = "PackageManagerNative";

    public interface IPackageDataObserverNative {
        @RequiresApi(api = 21)
        void onRemoveCompleted(String str, boolean z);
    }

    public interface IPackageDeleteObserverNative {
        @RequiresApi(api = 29)
        void packageDeleted(String str, int i);
    }

    public interface IPackageStatsObserverNative {
        @RequiresApi(api = 21)
        void onGetStatsCompleted(PackageStats packageStats, boolean z);
    }

    private static class ReflectInfo {
        private static Class<?> TYPE = RefClass.load(ReflectInfo.class, (Class<?>) PackageManager.class);

        @MethodName(name = "getHomeActivities", params = {List.class})
        private static RefMethod<ComponentName> mGetHomeActivities;

        private ReflectInfo() {
        }
    }

    static {
        try {
            if (VersionUtils.isQ()) {
                INSTALL_REPLACE_EXISTING = 2;
            } else {
                if (VersionUtils.isL()) {
                    INSTALL_REPLACE_EXISTING = 2;
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private PackageManagerNative() {
    }

    @RequiresApi(api = 29)
    public static void deletePackageAsUser(Context context, String str, final IPackageDeleteObserverNative iPackageDeleteObserverNative, int i, int i2) {
        PackageManagerWrapper.IPackageDeleteObserverWrapper iPackageDeleteObserverWrapper = null;
        if (iPackageDeleteObserverNative != null) {
            try {
                iPackageDeleteObserverWrapper = new PackageManagerWrapper.IPackageDeleteObserverWrapper() { // from class: com.color.compat.content.pm.PackageManagerNative.1
                    public void packageDeleted(String str2, int i3) {
                        iPackageDeleteObserverNative.packageDeleted(str2, i3);
                    }
                };
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
                return;
            }
        }
        PackageManagerWrapper.deletePackageAsUser(context, str, iPackageDeleteObserverWrapper, i, i2);
    }

    @RequiresApi(api = 29)
    public static void deletePackage(Context context, String str, final IPackageDeleteObserverNative iPackageDeleteObserverNative, int i) {
        PackageManagerWrapper.IPackageDeleteObserverWrapper iPackageDeleteObserverWrapper = null;
        if (iPackageDeleteObserverNative != null) {
            try {
                iPackageDeleteObserverWrapper = new PackageManagerWrapper.IPackageDeleteObserverWrapper() { // from class: com.color.compat.content.pm.PackageManagerNative.2
                    public void packageDeleted(String str2, int i2) {
                        iPackageDeleteObserverNative.packageDeleted(str2, i2);
                    }
                };
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
                return;
            }
        }
        PackageManagerWrapper.deletePackage(context, str, iPackageDeleteObserverWrapper, i);
    }

    @RequiresApi(api = 23)
    public static void grantRuntimePermission(PackageManager packageManager, String str, String str2, UserHandle userHandle) {
        try {
            if (VersionUtils.isQ()) {
                PackageManagerWrapper.grantRuntimePermission(packageManager, str, str2, userHandle);
            } else {
                if (VersionUtils.isM()) {
                    packageManager.grantRuntimePermission(str, str2, userHandle);
                    return;
                }
                throw new UnsupportedOperationException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static int installExistingPackageAsUser(String str, int i, int i2) {
        try {
            return PackageManagerWrapper.installExistingPackageAsUser(str, i, i2);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return INSTALL_FAILED_INVALID_URI;
        }
    }

    @RequiresApi(api = 29)
    public static List<ApplicationInfo> getInstalledApplicationsAsUser(PackageManager packageManager, int i, int i2) {
        return PackageManagerWrapper.getInstalledApplicationsAsUser(packageManager, i, i2);
    }

    @RequiresApi(api = 29)
    public static void deleteApplicationCacheFiles(Context context, String str, final IPackageDataObserverNative iPackageDataObserverNative) {
        try {
            PackageManagerWrapper.deleteApplicationCacheFiles(context, str, iPackageDataObserverNative != null ? new PackageManagerWrapper.IPackageDataObserverWrapper() { // from class: com.color.compat.content.pm.PackageManagerNative.3
                public void onRemoveCompleted(String str2, boolean z) {
                    iPackageDataObserverNative.onRemoveCompleted(str2, z);
                }
            } : null);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void deleteApplicationCacheFilesAsUser(Context context, String str, int i, final IPackageDataObserverNative iPackageDataObserverNative) {
        try {
            PackageManagerWrapper.deleteApplicationCacheFilesAsUser(context, str, i, iPackageDataObserverNative != null ? new PackageManagerWrapper.IPackageDataObserverWrapper() { // from class: com.color.compat.content.pm.PackageManagerNative.4
                public void onRemoveCompleted(String str2, boolean z) {
                    iPackageDataObserverNative.onRemoveCompleted(str2, z);
                }
            } : null);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 28)
    public static ComponentName getHomeActivities(PackageManager packageManager, List<ResolveInfo> list) {
        try {
            if (VersionUtils.isQ()) {
                return PackageManagerWrapper.getHomeActivities(packageManager, list);
            }
            if (VersionUtils.isP()) {
                return (ComponentName) ReflectInfo.mGetHomeActivities.callWithException(packageManager, list);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static void clearCachedIconForActivity(PackageManager packageManager, ComponentName componentName) {
        try {
            PackageManagerWrapper.clearCachedIconForActivity(packageManager, componentName);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 29)
    public static Drawable getUxIconDrawable(PackageManager packageManager, Drawable drawable, boolean z) {
        try {
            return PackageManagerWrapper.getUxIconDrawable(packageManager, drawable, z);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static Drawable getUxIconDrawable(PackageManager packageManager, String str, Drawable drawable, boolean z) {
        try {
            return PackageManagerWrapper.getUxIconDrawable(packageManager, str, drawable, z);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return drawable;
        }
    }
}
