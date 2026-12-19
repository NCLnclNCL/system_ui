package com.coloros.systemui.common.util;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.view.View;
import android.view.Window;
import android.view.WindowManagerGlobal;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenUtils {
    private static final int DEFAULT_DENSITY_DPI = 480;
    private static final int DEFAULT_DENSITY_METRICS_DIVIDER = 160;
    private static final int INVALID_DENSITY_DPI = -1;
    private static final float OFFSET = 0.5f;
    private static final String PERSIST_SYS_DISPLAY_DENSITY = "persist.sys.display.density";
    public static final int SCREEN_CORNER_RADIUS_MAX_PX = 94;
    private static final String TAG = "ScreenUtils";

    public static float getDisplayDensity(int i) {
        return i / 160.0f;
    }

    public static float dip2pxFloat(Context context, float f) {
        return f * context.getResources().getDisplayMetrics().density;
    }

    public static int dip2px(Context context, float f) {
        return (int) (dip2pxFloat(context, f) + 0.5f);
    }

    public static int px2dip(Context context, float f) {
        return (int) ((f / context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static int getStatusBarHeight(Context context) {
        int identifier = context.getResources().getIdentifier("status_bar_height", "dimen", SystemMediaRouteProvider.PACKAGE_NAME);
        if (identifier > 0) {
            return context.getResources().getDimensionPixelSize(identifier);
        }
        return 0;
    }

    public static void initCommonBaseWindow(Activity activity) {
        Window window = activity.getWindow();
        window.addFlags(Integer.MIN_VALUE);
        window.getDecorView().setSystemUiVisibility(1280);
        window.setStatusBarColor(0);
        View decorView = window.getDecorView();
        decorView.setSystemUiVisibility(decorView.getSystemUiVisibility() | 16);
    }

    public static void setDefaultDisplay(Context context) {
        if (Build.VERSION.SDK_INT > 23) {
            Configuration configuration = context.getResources().getConfiguration();
            int fixedDisplayDensityDpi = getFixedDisplayDensityDpi();
            if (fixedDisplayDensityDpi != -1) {
                configuration.densityDpi = fixedDisplayDensityDpi;
                context.getResources().updateConfiguration(configuration, context.getResources().getDisplayMetrics());
            }
        }
    }

    public static int getFixedDisplayDensityDpi() {
        try {
            return WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(0);
        } catch (RemoteException e) {
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "getDefaultDisplayDensityDpi() e = " + e);
            return DEFAULT_DENSITY_DPI;
        }
    }

    public static int getVariableDisplayDensityDpi() {
        return SystemProperties.getInt(PERSIST_SYS_DISPLAY_DENSITY, -1);
    }

    public static float getFixedDisplayDensity() {
        return getDisplayDensity(getFixedDisplayDensityDpi());
    }

    public static float getVariableDisplayDensity() {
        int variableDisplayDensityDpi = getVariableDisplayDensityDpi();
        if (variableDisplayDensityDpi == -1) {
            variableDisplayDensityDpi = getFixedDisplayDensityDpi();
        }
        return getDisplayDensity(variableDisplayDensityDpi);
    }
}
