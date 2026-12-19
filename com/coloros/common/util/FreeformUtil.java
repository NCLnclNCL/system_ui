package com.coloros.common.util;

import android.app.ActivityManager;
import android.app.OppoActivityManager;
import android.content.Context;
import android.os.RemoteException;
import android.view.WindowManagerGlobal;
import androidx.slice.core.SliceHints;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class FreeformUtil {
    private static final String TAG = "FreeformUtil";

    public static boolean inFreeForm(Context context) {
        try {
            return new OppoActivityManager().getFreeFormAppInfo() != null;
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG, TAG, "inFreeForm： " + e.getMessage());
            return false;
        }
    }

    public static boolean inMultiWindow() {
        int dockedStackSide;
        try {
            dockedStackSide = WindowManagerGlobal.getWindowManagerService().getDockedStackSide();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "Failed to get multiWindow state: ", e);
            dockedStackSide = -1;
        }
        return dockedStackSide != -1;
    }

    public static boolean foregroundAppNotSupportMultiWindow(Context context) {
        ActivityManager.RunningTaskInfo runningTaskInfo;
        List<ActivityManager.RunningTaskInfo> runningTasks = ((ActivityManager) context.getSystemService(SliceHints.HINT_ACTIVITY)).getRunningTasks(1);
        return runningTasks == null || runningTasks.isEmpty() || (runningTaskInfo = runningTasks.get(0)) == null || !runningTaskInfo.supportsSplitScreenMultiWindow;
    }
}
