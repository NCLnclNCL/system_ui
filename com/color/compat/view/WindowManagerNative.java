package com.color.compat.view;

import android.graphics.Region;
import android.hardware.display.DisplayManagerGlobal;
import android.util.Log;
import android.view.IWindowManager;
import android.view.InputEvent;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import androidx.annotation.RequiresApi;
import com.color.inner.view.WindowManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes2.dex */
public class WindowManagerNative {
    private static final String TAG = "WindowManagerNative";

    private WindowManagerNative() {
    }

    @RequiresApi(api = 21)
    public static int getInitialDisplayDensity(int i) {
        try {
            if (VersionUtils.isQ()) {
                return WindowManagerWrapper.getInitialDisplayDensity(i);
            }
            if (VersionUtils.isL()) {
                return WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 28)
    public static int getBaseDisplayDensity(int i) {
        try {
            if (VersionUtils.isQ()) {
                return WindowManagerWrapper.getBaseDisplayDensity(i);
            }
            if (VersionUtils.isP()) {
                return WindowManagerGlobal.getWindowManagerService().getBaseDisplayDensity(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 24)
    public static boolean hasNavigationBar(int i) {
        try {
            if (VersionUtils.isQ()) {
                return WindowManagerWrapper.hasNavigationBar(i);
            }
            if (VersionUtils.isN()) {
                if (containsDisplayId(DisplayManagerGlobal.getInstance().getDisplayIds(), i)) {
                    return ((Boolean) IWindowManager.class.getDeclaredMethod("hasNavigationBar", new Class[0]).invoke(WindowManagerGlobal.getWindowManagerService(), new Object[0])).booleanValue();
                }
                return false;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private static boolean containsDisplayId(int[] iArr, int i) {
        if (iArr == null) {
            return false;
        }
        for (int i2 : iArr) {
            if (i2 == i) {
                return true;
            }
        }
        return false;
    }

    @RequiresApi(api = 25)
    public static int getDockedStackSide() {
        try {
            if (VersionUtils.isQ()) {
                return WindowManagerWrapper.getDockedStackSide();
            }
            if (VersionUtils.isN_MR1()) {
                return WindowManagerGlobal.getWindowManagerService().getDockedStackSide();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static Region getCurrentImeTouchRegion() {
        try {
            return WindowManagerWrapper.getCurrentImeTouchRegion();
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static boolean injectInputAfterTransactionsApplied(InputEvent inputEvent, int i) {
        try {
            return WindowManagerWrapper.injectInputAfterTransactionsApplied(inputEvent, i);
        } catch (Throwable th) {
            Log.w(TAG, th.toString());
            return false;
        }
    }

    public static class LayoutParamsNative {

        @RequiresApi(api = 23)
        public static int DEFAULT_STATUS_BAR;

        @RequiresApi(api = 23)
        public static int DISABLE_STATUS_BAR;

        @RequiresApi(api = 23)
        public static int ENABLE_STATUS_BAR;

        @RequiresApi(api = 24)
        public static int IGNORE_HOME_KEY;

        @RequiresApi(api = 24)
        public static int IGNORE_HOME_MENU_KEY;

        @RequiresApi(api = 24)
        public static int IGNORE_MENU_KEY;

        @RequiresApi(api = 24)
        public static int UNSET_ANY_KEY;

        private LayoutParamsNative() {
        }

        static {
            try {
                if (VersionUtils.isQ()) {
                    UNSET_ANY_KEY = 0;
                    IGNORE_HOME_MENU_KEY = 1;
                    IGNORE_HOME_KEY = 2;
                    IGNORE_MENU_KEY = 3;
                    DEFAULT_STATUS_BAR = 0;
                    DISABLE_STATUS_BAR = 1;
                    ENABLE_STATUS_BAR = 2;
                    return;
                }
                if (VersionUtils.isM()) {
                    if (VersionUtils.isN()) {
                        IGNORE_HOME_MENU_KEY = getLayoutParamsConstField("IGNORE_HOME_MENU_KEY").getInt(null);
                        UNSET_ANY_KEY = getLayoutParamsConstField("UNSET_ANY_KEY").getInt(null);
                        IGNORE_HOME_KEY = getLayoutParamsConstField("IGNORE_HOME_KEY").getInt(null);
                        IGNORE_MENU_KEY = getLayoutParamsConstField("IGNORE_MENU_KEY").getInt(null);
                    }
                    DEFAULT_STATUS_BAR = getLayoutParamsConstField("DEFAULT_STATUS_BAR").getInt(null);
                    DISABLE_STATUS_BAR = getLayoutParamsConstField("DISABLE_STATUS_BAR").getInt(null);
                    ENABLE_STATUS_BAR = getLayoutParamsConstField("ENABLE_STATUS_BAR").getInt(null);
                    return;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(WindowManagerNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 23)
        public static int getStatusBarStateByWindowManager(WindowManager.LayoutParams layoutParams) {
            try {
                if (VersionUtils.isQ()) {
                    return WindowManagerWrapper.LayoutParamsWrapper.getStatusBarStateByWindowManager(layoutParams);
                }
                if (VersionUtils.isM()) {
                    return getIsDisableStatusBarField(layoutParams).getInt(layoutParams);
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(WindowManagerNative.TAG, th.toString());
                return -1;
            }
        }

        @RequiresApi(api = 23)
        public static void setStatusBarStateByWindowManager(WindowManager.LayoutParams layoutParams, int i) {
            try {
                if (VersionUtils.isQ()) {
                    WindowManagerWrapper.LayoutParamsWrapper.setStatusBarStateByWindowManager(layoutParams, i);
                } else {
                    if (VersionUtils.isM()) {
                        getIsDisableStatusBarField(layoutParams).setInt(layoutParams, i);
                        return;
                    }
                    throw new UnSupportedApiVersionException();
                }
            } catch (Throwable th) {
                Log.e(WindowManagerNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 24)
        public static int getHomeAndMenuKeyState(WindowManager.LayoutParams layoutParams) {
            try {
                if (VersionUtils.isQ()) {
                    return WindowManagerWrapper.LayoutParamsWrapper.getHomeAndMenuKeyState(layoutParams);
                }
                if (VersionUtils.isN()) {
                    return getIgnoreHomeMenuKeyField(layoutParams).getInt(layoutParams);
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(WindowManagerNative.TAG, th.toString());
                return -1;
            }
        }

        @RequiresApi(api = 24)
        public static void setHomeAndMenuKeyState(WindowManager.LayoutParams layoutParams, int i) {
            try {
                if (VersionUtils.isQ()) {
                    WindowManagerWrapper.LayoutParamsWrapper.setHomeAndMenuKeyState(layoutParams, i);
                } else {
                    if (VersionUtils.isN()) {
                        getIgnoreHomeMenuKeyField(layoutParams).setInt(layoutParams, i);
                        return;
                    }
                    throw new UnSupportedApiVersionException();
                }
            } catch (Throwable th) {
                Log.e(WindowManagerNative.TAG, th.toString());
            }
        }

        private static Field getIsDisableStatusBarField(WindowManager.LayoutParams layoutParams) throws NoSuchFieldException {
            return layoutParams.getClass().getDeclaredField("isDisableStatusBar");
        }

        private static Field getIgnoreHomeMenuKeyField(WindowManager.LayoutParams layoutParams) throws NoSuchFieldException {
            return layoutParams.getClass().getDeclaredField("ignoreHomeMenuKey");
        }

        private static Field getLayoutParamsConstField(String str) throws NoSuchFieldException {
            return WindowManager.LayoutParams.class.getDeclaredField(str);
        }
    }
}
