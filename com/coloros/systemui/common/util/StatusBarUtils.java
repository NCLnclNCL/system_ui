package com.coloros.systemui.common.util;

import android.app.Activity;
import android.app.UiModeManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemProperties;
import android.util.Log;
import android.view.View;
import android.view.Window;
import com.android.settingslib.Utils;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.settings.others.ThemeBundleUtils;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import java.text.NumberFormat;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarUtils {
    private static final int CLICK_INTERVAL_THRESHOLD = 600;
    private static final float DEFAULT_COLOR_FILTER = 0.7f;
    private static final float MIDDLE_COLOR_LUMINANCE = 0.5f;
    private static final int RGBA_MAX = 255;
    private static final String TAG = "StatusBarUtils";
    public static final int TYPE_AIRPLANE_MODE = 4;
    public static final int TYPE_BLUETOOTH = 1;
    public static final int TYPE_CAMERA = 3;
    public static final int TYPE_CELLULAR = 2;
    public static final int TYPE_WIFI = 0;
    private static long[] sLasttimeArray = {0, 0, 0, 0, 0};

    public static String getCurRegion() {
        return SystemProperties.get("persist.sys.oppo.region", "CN");
    }

    public static String getOperator() {
        return SystemProperties.get("ro.oppo.operator", "CN");
    }

    public static String getRegionMark() {
        return SystemProperties.get("ro.oppo.regionmark", "CN");
    }

    public static void setContentDescription(View view, String str, String str2, String str3) {
        if (view == null) {
            return;
        }
        if (str == null) {
            str = "";
        }
        if (str2 == null) {
            str2 = "";
        }
        if (str3 == null) {
            str3 = "";
        }
        view.setContentDescription(str + " " + str2 + " " + str3);
    }

    public static Drawable compoundBitmap(Drawable drawable, Drawable drawable2, int i, int i2) {
        LayerDrawable layerDrawable = new LayerDrawable(new Drawable[]{drawable2, drawable});
        layerDrawable.setLayerSize(1, i, i2);
        layerDrawable.setLayerGravity(1, 17);
        return layerDrawable;
    }

    public static void setStatusBarVisibility(Activity activity) {
        int i;
        Window window = activity.getWindow();
        View decorView = window.getDecorView();
        decorView.setSystemUiVisibility(1024);
        window.setStatusBarColor(0);
        window.addFlags(Integer.MIN_VALUE);
        UiModeManager uiModeManager = (UiModeManager) activity.getSystemService("uimode");
        int systemUiVisibility = decorView.getSystemUiVisibility();
        if (uiModeManager == null || uiModeManager.getNightMode() != 2) {
            i = (ThemeBundleUtils.getStatusWhite() ? systemUiVisibility | 256 : systemUiVisibility | 8192) | 16;
            window.setNavigationBarColor(ThemeBundleUtils.getNavigationBarBackground());
        } else {
            i = systemUiVisibility & (-17) & (-8193);
        }
        decorView.setSystemUiVisibility(i);
    }

    public static void setStatusBarWhiteFont(Activity activity, boolean z) {
        View decorView = activity.getWindow().getDecorView();
        if (z) {
            decorView.setSystemUiVisibility(decorView.getSystemUiVisibility() | 8192);
        } else {
            decorView.setSystemUiVisibility(decorView.getSystemUiVisibility() | (-8193));
        }
    }

    public static boolean isNavBarBelow(Context context) {
        return (NavBarSettingsValueProxy.getNavBarHideState(context) == 0 && !Util.isLandscape(context)) || (NavBarSettingsValueProxy.getNavBarHideState(context) == -1 && FeatureOption.isOppoVersionExp() && !Util.isLandscape(context));
    }

    public static boolean isDarkColor(Context context, int i) {
        return Color.luminance(Utils.getColorStateListDefaultColor(context, i)) < 0.5f;
    }

    public static String convertNumberToLocal(long j) {
        try {
            return NumberFormat.getInstance(Locale.getDefault()).format(j).replaceAll(NavigationBarInflaterView.BUTTON_SEPARATOR, "");
        } catch (Exception unused) {
            return j + "";
        }
    }

    public static boolean isFastClick(int i) {
        String str;
        boolean z = false;
        if (i > sLasttimeArray.length - 1) {
            Log.e(TAG, "index out of range!");
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (Math.abs(jCurrentTimeMillis - sLasttimeArray[i]) < 600) {
            z = true;
        } else {
            sLasttimeArray[i] = jCurrentTimeMillis;
        }
        StringBuilder sb = new StringBuilder();
        if (i == 0) {
            str = "wifi";
        } else {
            str = i == 1 ? "bluetooth" : NotificationStatisticUtil.NOTIFICATION_POSITION_OTHER;
        }
        sb.append(str);
        sb.append("_isFastClick = ");
        sb.append(z);
        sb.append(", type = ");
        sb.append(i);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, sb.toString());
        return z;
    }

    public static int getDefaultColorWithAlpha(int i) {
        return getColorWithAlpha(0.7f, i);
    }

    public static int getColorWithAlpha(float f, int i) {
        return (Math.min(255, Math.max(0, (int) (f * 255.0f))) << 24) + (i & 16777215);
    }
}
