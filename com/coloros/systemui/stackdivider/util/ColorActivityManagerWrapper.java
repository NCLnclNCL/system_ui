package com.coloros.systemui.stackdivider.util;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.AppGlobals;
import android.app.OppoActivityManager;
import android.content.pm.UserInfo;
import android.os.RemoteException;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorActivityManagerWrapper {
    private static final String TAG = "ColorActivityManagerWrapper";
    public static final int USER_MULTIAPP = 999;
    private static final ColorActivityManagerWrapper sInstance = new ColorActivityManagerWrapper();

    public boolean isSystemUser(int i) {
        return i == 0;
    }

    private ColorActivityManagerWrapper() {
        AppGlobals.getInitialApplication();
    }

    public static ColorActivityManagerWrapper getInstance() {
        return sInstance;
    }

    public void swapDockedAndFullscreen() {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "swapDockedAndFullscreen");
        try {
            new OppoActivityManager().swapDockedFullscreenStack();
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "swapDockedAndFullscreen" + e.getMessage(), e);
        }
    }

    public ActivityManager.StackInfo getSplitScreenPrimaryStack() {
        try {
            return ActivityTaskManager.getService().getStackInfo(3, 0);
        } catch (RemoteException unused) {
            return null;
        }
    }

    public boolean hasDockedTask() {
        ActivityManager.StackInfo splitScreenPrimaryStack;
        if (ActivityTaskManager.getService() == null || (splitScreenPrimaryStack = getSplitScreenPrimaryStack()) == null) {
            return false;
        }
        int currentUserId = getCurrentUserId();
        boolean z = false;
        for (int length = splitScreenPrimaryStack.taskUserIds.length - 1; length >= 0 && !z; length--) {
            z = splitScreenPrimaryStack.taskUserIds[length] == currentUserId || splitScreenPrimaryStack.taskUserIds[length] == 999;
        }
        return z;
    }

    public int getCurrentUserId() {
        try {
            UserInfo currentUser = ActivityManager.getService().getCurrentUser();
            if (currentUser != null) {
                return currentUser.id;
            }
            return 0;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }
}
