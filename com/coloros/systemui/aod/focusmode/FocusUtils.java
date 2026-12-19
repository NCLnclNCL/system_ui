package com.coloros.systemui.aod.focusmode;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import androidx.slice.core.SliceHints;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;

/* JADX INFO: loaded from: classes2.dex */
public class FocusUtils {
    private static final float DISPLAY_SCALE_VALUE = 0.5f;

    public static boolean isShowFocusClock(Context context) {
        return MultiUserContentHelper.getSecureIntValue(context, FocusConstants.SETTINGS_FOCUS_CLOCK_SWITCH, 0) == 1;
    }

    public static void resetFocusClock(Context context) {
        MultiUserContentHelper.setSecureIntValue(context, FocusConstants.SETTINGS_FOCUS_CLOCK_SWITCH, 0);
    }

    public static boolean isInFocus(Context context) {
        if (context == null) {
            return false;
        }
        return isFocusModeNew(context) || isFocusMode(context);
    }

    private static boolean isFocusModeNew(Context context) {
        return MultiUserContentHelper.getSecureIntValue(context, FocusConstants.FOCUS_MODE_SWITCH_NEW, 0) == 1;
    }

    private static boolean isFocusMode(Context context) {
        return isInLockTask(context) && MultiUserContentHelper.getSecureIntValue(context, "focusmode_switch", 0) == 1;
    }

    @SuppressLint({"NewApi"})
    public static boolean isInLockTask(Context context) {
        ActivityManager activityManager;
        if (context == null || (activityManager = (ActivityManager) context.getSystemService(SliceHints.HINT_ACTIVITY)) == null) {
            return false;
        }
        int lockTaskModeState = activityManager.getLockTaskModeState();
        return lockTaskModeState == 1 || lockTaskModeState == 2;
    }

    public static int dip2pixel(Context context, float f) {
        return (int) ((f * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static boolean isInFocusMode(Context context) {
        return isInFocus(context);
    }
}
