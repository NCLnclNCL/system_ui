package com.android.systemui.appops;

import android.app.AppOpsManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.util.ArrayMap;
import android.util.ArraySet;
import com.android.internal.annotations.GuardedBy;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class AppOpsControllerImpl implements AppOpsController, AppOpsManager.OnOpActiveChangedListener, AppOpsManager.OnOpNotedListener, Dumpable {
    private static final boolean DEBUG = false;
    private static final long NOTED_OP_TIME_DELAY_MS = 5000;
    protected static final int[] OPS = {26, 24, 27, 0, 1};
    private static final String TAG = "AppOpsControllerImpl";
    private final AppOpsManager mAppOps;
    private H mBGHandler;
    private final Context mContext;
    private final List<AppOpsController.Callback> mCallbacks = new ArrayList();
    private final ArrayMap<Integer, Set<AppOpsController.Callback>> mCallbacksByCode = new ArrayMap<>();

    @GuardedBy({"mActiveItems"})
    private final List<AppOpItem> mActiveItems = new ArrayList();

    @GuardedBy({"mNotedItems"})
    private final List<AppOpItem> mNotedItems = new ArrayList();

    @Inject
    public AppOpsControllerImpl(Context context, @Named(Dependency.BG_LOOPER_NAME) Looper looper) {
        this.mContext = context;
        this.mAppOps = (AppOpsManager) context.getSystemService("appops");
        this.mBGHandler = new H(looper);
        int length = OPS.length;
        for (int i = 0; i < length; i++) {
            this.mCallbacksByCode.put(Integer.valueOf(OPS[i]), new ArraySet());
        }
    }

    @VisibleForTesting
    protected void setBGHandler(H h) {
        this.mBGHandler = h;
    }

    @VisibleForTesting
    protected void setListening(boolean z) {
        if (z) {
            this.mAppOps.startWatchingActive(OPS, this);
            this.mAppOps.startWatchingNoted(OPS, this);
            return;
        }
        this.mAppOps.stopWatchingActive(this);
        this.mAppOps.stopWatchingNoted(this);
        this.mBGHandler.removeCallbacksAndMessages(null);
        synchronized (this.mActiveItems) {
            this.mActiveItems.clear();
        }
        synchronized (this.mNotedItems) {
            this.mNotedItems.clear();
        }
    }

    @Override // com.android.systemui.appops.AppOpsController
    public void addCallback(int[] iArr, AppOpsController.Callback callback) {
        int length = iArr.length;
        boolean z = false;
        for (int i = 0; i < length; i++) {
            if (this.mCallbacksByCode.containsKey(Integer.valueOf(iArr[i]))) {
                this.mCallbacksByCode.get(Integer.valueOf(iArr[i])).add(callback);
                z = true;
            }
        }
        if (z) {
            this.mCallbacks.add(callback);
        }
        if (this.mCallbacks.isEmpty()) {
            return;
        }
        setListening(true);
    }

    @Override // com.android.systemui.appops.AppOpsController
    public void removeCallback(int[] iArr, AppOpsController.Callback callback) {
        int length = iArr.length;
        for (int i = 0; i < length; i++) {
            if (this.mCallbacksByCode.containsKey(Integer.valueOf(iArr[i]))) {
                this.mCallbacksByCode.get(Integer.valueOf(iArr[i])).remove(callback);
            }
        }
        this.mCallbacks.remove(callback);
        if (this.mCallbacks.isEmpty()) {
            setListening(false);
        }
    }

    private AppOpItem getAppOpItem(List<AppOpItem> list, int i, int i2, String str) {
        int size = list.size();
        for (int i3 = 0; i3 < size; i3++) {
            AppOpItem appOpItem = list.get(i3);
            if (appOpItem.getCode() == i && appOpItem.getUid() == i2 && appOpItem.getPackageName().equals(str)) {
                return appOpItem;
            }
        }
        return null;
    }

    private boolean updateActives(int i, int i2, String str, boolean z) {
        synchronized (this.mActiveItems) {
            AppOpItem appOpItem = getAppOpItem(this.mActiveItems, i, i2, str);
            if (appOpItem == null && z) {
                AppOpItem appOpItem2 = new AppOpItem(i, i2, str, System.currentTimeMillis());
                this.mActiveItems.add(appOpItem2);
                LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "Added item: " + appOpItem2.toString());
                return true;
            }
            if (appOpItem == null || z) {
                return false;
            }
            this.mActiveItems.remove(appOpItem);
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "Removed item: " + appOpItem.toString());
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeNoted(int i, int i2, String str) {
        synchronized (this.mNotedItems) {
            AppOpItem appOpItem = getAppOpItem(this.mNotedItems, i, i2, str);
            if (appOpItem == null) {
                return;
            }
            this.mNotedItems.remove(appOpItem);
            notifySuscribers(i, i2, str, false);
        }
    }

    private void addNoted(int i, int i2, String str) {
        AppOpItem appOpItem;
        synchronized (this.mNotedItems) {
            appOpItem = getAppOpItem(this.mNotedItems, i, i2, str);
            if (appOpItem == null) {
                appOpItem = new AppOpItem(i, i2, str, System.currentTimeMillis());
                this.mNotedItems.add(appOpItem);
            }
        }
        this.mBGHandler.scheduleRemoval(appOpItem, NOTED_OP_TIME_DELAY_MS);
    }

    @Override // com.android.systemui.appops.AppOpsController
    public List<AppOpItem> getActiveAppOps() {
        return getActiveAppOpsForUser(-1);
    }

    @Override // com.android.systemui.appops.AppOpsController
    public List<AppOpItem> getActiveAppOpsForUser(int i) {
        int i2;
        ArrayList arrayList = new ArrayList();
        synchronized (this.mActiveItems) {
            int size = this.mActiveItems.size();
            for (int i3 = 0; i3 < size; i3++) {
                AppOpItem appOpItem = this.mActiveItems.get(i3);
                if (i == -1 || UserHandle.getUserId(appOpItem.getUid()) == i) {
                    arrayList.add(appOpItem);
                }
            }
        }
        synchronized (this.mNotedItems) {
            int size2 = this.mNotedItems.size();
            for (i2 = 0; i2 < size2; i2++) {
                AppOpItem appOpItem2 = this.mNotedItems.get(i2);
                if (i == -1 || UserHandle.getUserId(appOpItem2.getUid()) == i) {
                    arrayList.add(appOpItem2);
                }
            }
        }
        return arrayList;
    }

    public void onOpActiveChanged(int i, int i2, String str, boolean z) {
        if (FeatureOption.isOppoVersionExp()) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onOpActiveChanged: code = " + i + ", packageName = " + str + ", active = " + z);
        if (updateActives(i, i2, str, z)) {
            notifySuscribers(i, i2, str, z);
        }
    }

    public void onOpNoted(int i, int i2, String str, int i3) {
        if (FeatureOption.isOppoVersionExp()) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onOpNoted: code = " + i + ", packageName = " + str + ", with result " + AppOpsManager.MODE_NAMES[i3]);
        if (i3 != 0) {
            return;
        }
        addNoted(i, i2, str);
        notifySuscribers(i, i2, str, true);
    }

    private void notifySuscribers(int i, int i2, String str, boolean z) {
        if (this.mCallbacksByCode.containsKey(Integer.valueOf(i))) {
            for (AppOpsController.Callback callback : this.mCallbacksByCode.get(Integer.valueOf(i))) {
                if (callback != null) {
                    callback.onActiveStateChanged(i, i2, str, z);
                }
            }
        }
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("AppOpsController state:");
        printWriter.println("  Active Items:");
        for (int i = 0; i < this.mActiveItems.size(); i++) {
            AppOpItem appOpItem = this.mActiveItems.get(i);
            printWriter.print("    ");
            printWriter.println(appOpItem.toString());
        }
        printWriter.println("  Noted Items:");
        for (int i2 = 0; i2 < this.mNotedItems.size(); i2++) {
            AppOpItem appOpItem2 = this.mNotedItems.get(i2);
            printWriter.print("    ");
            printWriter.println(appOpItem2.toString());
        }
    }

    protected final class H extends Handler {
        H(Looper looper) {
            super(looper);
        }

        public void scheduleRemoval(final AppOpItem appOpItem, long j) {
            removeCallbacksAndMessages(appOpItem);
            postDelayed(new Runnable() { // from class: com.android.systemui.appops.AppOpsControllerImpl.H.1
                @Override // java.lang.Runnable
                public void run() {
                    AppOpsControllerImpl.this.removeNoted(appOpItem.getCode(), appOpItem.getUid(), appOpItem.getPackageName());
                }
            }, appOpItem, j);
        }
    }
}
