package com.android.settingslib.location;

import android.app.AppOpsManager;
import android.content.Context;
import android.content.PermissionChecker;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.IconDrawableFactory;
import android.util.Log;
import androidx.annotation.VisibleForTesting;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class RecentLocationApps {

    @VisibleForTesting
    static final String ANDROID_SYSTEM_PACKAGE_NAME = "android";
    private static final long RECENT_TIME_INTERVAL_MILLIS = 86400000;
    private static final String TAG = "RecentLocationApps";
    private final Context mContext;
    private final IconDrawableFactory mDrawableFactory;
    private final PackageManager mPackageManager;

    @VisibleForTesting
    static final int[] LOCATION_REQUEST_OPS = {41, 42};

    @VisibleForTesting
    static final int[] LOCATION_PERMISSION_OPS = {1, 0};

    public RecentLocationApps(Context context) {
        this.mContext = context;
        this.mPackageManager = context.getPackageManager();
        this.mDrawableFactory = IconDrawableFactory.newInstance(context);
    }

    /* JADX WARN: Code duplicated, block: B:48:0x012c  */
    /* JADX WARN: Code duplicated, block: B:51:0x0131  */
    /* JADX WARN: Code duplicated, block: B:59:0x0156  */
    /* JADX WARN: Code duplicated, block: B:77:0x015f A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:80:0x0135 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:81:0x0135 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:82:0x0138 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:83:0x0138 A[SYNTHETIC] */
    public List<Request> getAppList(boolean z) {
        PackageManager packageManager;
        List list;
        int i;
        List<UserHandle> list2;
        boolean z2;
        Request requestFromOps;
        UserHandle userHandle;
        boolean z3;
        boolean z4;
        boolean z5;
        PackageManager packageManager2 = this.mContext.getPackageManager();
        List packagesForOps = ((AppOpsManager) this.mContext.getSystemService("appops")).getPackagesForOps(LOCATION_REQUEST_OPS);
        int size = packagesForOps != null ? packagesForOps.size() : 0;
        ArrayList arrayList = new ArrayList(size);
        long jCurrentTimeMillis = System.currentTimeMillis();
        List<UserHandle> userProfiles = ((UserManager) this.mContext.getSystemService("user")).getUserProfiles();
        int i2 = 0;
        while (i2 < size) {
            AppOpsManager.PackageOps packageOps = (AppOpsManager.PackageOps) packagesForOps.get(i2);
            String packageName = packageOps.getPackageName();
            int uid = packageOps.getUid();
            UserHandle userHandleForUid = UserHandle.getUserHandleForUid(uid);
            if (userProfiles.contains(userHandleForUid)) {
                if (z) {
                    packageManager = packageManager2;
                    list = packagesForOps;
                } else {
                    int[] iArr = LOCATION_PERMISSION_OPS;
                    int length = iArr.length;
                    list = packagesForOps;
                    int i3 = 0;
                    while (true) {
                        if (i3 < length) {
                            int i4 = length;
                            String strOpToPermission = AppOpsManager.opToPermission(iArr[i3]);
                            i = size;
                            int permissionFlags = packageManager2.getPermissionFlags(strOpToPermission, packageName, userHandleForUid);
                            packageManager = packageManager2;
                            try {
                                z5 = PermissionChecker.checkPermission(this.mContext, strOpToPermission, -1, uid, packageName) == 0;
                                list2 = userProfiles;
                                userHandle = userHandleForUid;
                                z4 = false;
                            } catch (Error e) {
                                String str = TAG;
                                list2 = userProfiles;
                                StringBuilder sb = new StringBuilder();
                                userHandle = userHandleForUid;
                                sb.append("no such method error:");
                                sb.append(e.getMessage());
                                Log.e(str, sb.toString());
                                try {
                                    Class[] clsArr = new Class[5];
                                    z4 = false;
                                    try {
                                        clsArr[0] = Context.class;
                                        try {
                                            clsArr[1] = String.class;
                                            clsArr[2] = Integer.TYPE;
                                            clsArr[3] = Integer.TYPE;
                                            clsArr[4] = String.class;
                                            Method method = PermissionChecker.class.getMethod("checkPermissionForDataDelivery", clsArr);
                                            Object[] objArr = new Object[5];
                                            z4 = false;
                                            objArr[0] = this.mContext;
                                            z3 = true;
                                            try {
                                                objArr[1] = strOpToPermission;
                                                objArr[2] = -1;
                                                objArr[3] = Integer.valueOf(uid);
                                                objArr[4] = packageName;
                                                z5 = ((Integer) method.invoke(null, objArr)).intValue() == 0 ? z3 : false;
                                            } catch (Exception e2) {
                                                e = e2;
                                                Log.e(TAG, "exception:" + e.getMessage());
                                                if (z5) {
                                                    if ((permissionFlags & 256) == 0) {
                                                        z2 = z4;
                                                    } else {
                                                        i3++;
                                                        length = i4;
                                                        size = i;
                                                        packageManager2 = packageManager;
                                                        userProfiles = list2;
                                                        userHandleForUid = userHandle;
                                                    }
                                                } else if ((permissionFlags & 512) == 0) {
                                                    z2 = z4;
                                                } else {
                                                    i3++;
                                                    length = i4;
                                                    size = i;
                                                    packageManager2 = packageManager;
                                                    userProfiles = list2;
                                                    userHandleForUid = userHandle;
                                                }
                                                if (!z2) {
                                                }
                                                i2++;
                                                packagesForOps = list;
                                                size = i;
                                                packageManager2 = packageManager;
                                                userProfiles = list2;
                                            }
                                        } catch (Exception e3) {
                                            e = e3;
                                            z3 = true;
                                            z4 = false;
                                            Log.e(TAG, "exception:" + e.getMessage());
                                            if (z5) {
                                                if ((permissionFlags & 256) == 0) {
                                                    z2 = z4;
                                                } else {
                                                    i3++;
                                                    length = i4;
                                                    size = i;
                                                    packageManager2 = packageManager;
                                                    userProfiles = list2;
                                                    userHandleForUid = userHandle;
                                                }
                                            } else if ((permissionFlags & 512) == 0) {
                                                z2 = z4;
                                            } else {
                                                i3++;
                                                length = i4;
                                                size = i;
                                                packageManager2 = packageManager;
                                                userProfiles = list2;
                                                userHandleForUid = userHandle;
                                            }
                                            if (!z2) {
                                            }
                                            i2++;
                                            packagesForOps = list;
                                            size = i;
                                            packageManager2 = packageManager;
                                            userProfiles = list2;
                                        }
                                    } catch (Exception e4) {
                                        e = e4;
                                        z3 = true;
                                    }
                                } catch (Exception e5) {
                                    e = e5;
                                    z3 = true;
                                }
                            }
                            if (z5) {
                                if ((permissionFlags & 256) == 0) {
                                    z2 = z4;
                                } else {
                                    i3++;
                                    length = i4;
                                    size = i;
                                    packageManager2 = packageManager;
                                    userProfiles = list2;
                                    userHandleForUid = userHandle;
                                }
                            } else if ((permissionFlags & 512) == 0) {
                                z2 = z4;
                            } else {
                                i3++;
                                length = i4;
                                size = i;
                                packageManager2 = packageManager;
                                userProfiles = list2;
                                userHandleForUid = userHandle;
                            }
                        } else {
                            packageManager = packageManager2;
                        }
                        if (!z2 && (requestFromOps = getRequestFromOps(jCurrentTimeMillis, packageOps)) != null) {
                            arrayList.add(requestFromOps);
                        }
                    }
                }
                i = size;
                list2 = userProfiles;
                z2 = true;
                if (!z2) {
                }
            } else {
                packageManager = packageManager2;
                list = packagesForOps;
                i = size;
                list2 = userProfiles;
            }
            i2++;
            packagesForOps = list;
            size = i;
            packageManager2 = packageManager;
            userProfiles = list2;
        }
        return arrayList;
    }

    public List<Request> getAppListSorted(boolean z) {
        List<Request> appList = getAppList(z);
        Collections.sort(appList, Collections.reverseOrder(new Comparator<Request>() { // from class: com.android.settingslib.location.RecentLocationApps.1
            @Override // java.util.Comparator
            public int compare(Request request, Request request2) {
                return Long.compare(request.requestFinishTime, request2.requestFinishTime);
            }
        }));
        return appList;
    }

    private Request getRequestFromOps(long j, AppOpsManager.PackageOps packageOps) {
        String packageName = packageOps.getPackageName();
        long j2 = j - 86400000;
        boolean z = false;
        long time = 0;
        boolean z2 = false;
        for (AppOpsManager.OpEntry opEntry : packageOps.getOps()) {
            if (opEntry.isRunning() || opEntry.getTime() >= j2) {
                time = opEntry.getTime() + opEntry.getDuration();
                int op = opEntry.getOp();
                if (op == 41) {
                    z = true;
                } else if (op == 42) {
                    z2 = true;
                }
            }
        }
        if (!z2 && !z) {
            if (Log.isLoggable(TAG, 2)) {
                Log.v(TAG, packageName + " hadn't used location within the time interval.");
            }
            return null;
        }
        int userId = UserHandle.getUserId(packageOps.getUid());
        try {
            ApplicationInfo applicationInfoAsUser = this.mPackageManager.getApplicationInfoAsUser(packageName, 128, userId);
            if (applicationInfoAsUser == null) {
                Log.w(TAG, "Null application info retrieved for package " + packageName + ", userId " + userId);
                return null;
            }
            UserHandle userHandle = new UserHandle(userId);
            Drawable badgedIcon = this.mDrawableFactory.getBadgedIcon(applicationInfoAsUser, userId);
            CharSequence applicationLabel = this.mPackageManager.getApplicationLabel(applicationInfoAsUser);
            CharSequence userBadgedLabel = this.mPackageManager.getUserBadgedLabel(applicationLabel, userHandle);
            return new Request(packageName, userHandle, badgedIcon, applicationLabel, z2, applicationLabel.toString().contentEquals(userBadgedLabel) ? null : userBadgedLabel, time);
        } catch (PackageManager.NameNotFoundException unused) {
            Log.w(TAG, "package name not found for " + packageName + ", userId " + userId);
            return null;
        }
    }

    public static class Request {
        public final CharSequence contentDescription;
        public final Drawable icon;
        public final boolean isHighBattery;
        public final CharSequence label;
        public final String packageName;
        public final long requestFinishTime;
        public final UserHandle userHandle;

        private Request(String str, UserHandle userHandle, Drawable drawable, CharSequence charSequence, boolean z, CharSequence charSequence2, long j) {
            this.packageName = str;
            this.userHandle = userHandle;
            this.icon = drawable;
            this.label = charSequence;
            this.isHighBattery = z;
            this.contentDescription = charSequence2;
            this.requestFinishTime = j;
        }
    }
}
