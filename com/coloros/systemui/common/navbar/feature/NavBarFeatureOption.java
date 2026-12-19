package com.coloros.systemui.common.navbar.feature;

import android.content.Context;
import android.os.RemoteException;
import android.view.WindowManagerGlobal;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarFeatureOption {
    private static boolean IS_GESTURE_FOLLOW_SUPPORT = false;
    private static final String IS_GESTURE_FOLLOW_SUPPORT_STRING = "oppo.common.gesture.follow.support";
    private static boolean IS_GESTURE_NAVIGATION_DISABLE = false;
    private static final String IS_GESTURE_NAVIGATION_DISABLE_STRING = "oppo.systemui.disable.gesturenavigation";
    private static boolean IS_NAV_SUPPORT = false;
    private static boolean IS_ORIGINAL_GESTURE_NAVIGATION_SUPPORT = true;

    @Deprecated
    private static final String IS_SUPPORT_EDGE_GESTURE_STRING = "oppo.common.support.edge.gesture";
    private static final String TAG = "NavBarFeatureOption";

    public static void loadFeatureOption(Context context) {
        IS_GESTURE_NAVIGATION_DISABLE = context.getPackageManager().hasSystemFeature(IS_GESTURE_NAVIGATION_DISABLE_STRING);
        IS_GESTURE_FOLLOW_SUPPORT = !IS_GESTURE_NAVIGATION_DISABLE;
        try {
            IS_NAV_SUPPORT = WindowManagerGlobal.getWindowManagerService().hasNavigationBar(context.getDisplayId());
        } catch (RemoteException e) {
            LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "hasSoftNavigationBar() " + e.toString());
        }
    }

    public static boolean isGestureNavigationDisable() {
        return IS_GESTURE_NAVIGATION_DISABLE;
    }

    public static boolean isOriginalGestureNavigationSupport() {
        return IS_ORIGINAL_GESTURE_NAVIGATION_SUPPORT;
    }

    public static boolean isGestureFollowSupport() {
        return IS_GESTURE_FOLLOW_SUPPORT;
    }

    public static boolean isNavSupport() {
        return IS_NAV_SUPPORT;
    }
}
