package com.coloros.systemui.aod.aodclock.util;

import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.UserInfo;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.PowerManager;
import android.os.RemoteException;
import android.text.TextUtils;
import android.view.WindowManagerGlobal;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.color.support.util.ColorChangeTextUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.oppo.statistics.NearMeStatistics;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class CommonUtils {
    private static final String TAG = "CommonUtils";

    public static boolean isRtl(Context context) {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
    }

    private static int getDefaultDisplayDensity(int i) {
        try {
            return WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(i);
        } catch (RemoteException e) {
            LogUtil.wraning(LogUtil.TAG_AOD, TAG, "RemoteException : " + e.getMessage());
            return -1;
        }
    }

    public static void dcsOnShowCurvedDisplayForNotification(Context context, HashMap<String, Integer> map) {
        if (context == null || map == null || map.isEmpty()) {
            return;
        }
        HashMap map2 = new HashMap();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            map2.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        NearMeStatistics.onCommon(context, AodConstants.APP_CODE, AodConstants.DCS_EVENT_CURVED_NOTIFICATION, (Map<String, String>) map2, false);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "DCS : " + map2);
    }

    public static boolean isScreenOn(Context context) {
        PowerManager powerManager = (PowerManager) context.getSystemService("power");
        boolean zIsInteractive = powerManager != null ? powerManager.isInteractive() : false;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, " screen on: " + zIsInteractive);
        return zIsInteractive;
    }

    public static Drawable getApplicationIcon(Context context, String str) {
        try {
            PackageManager packageManager = context.getPackageManager();
            return packageManager.getApplicationIcon(packageManager.getApplicationInfoAsUser(str, 0, KeyguardUpdateMonitor.getCurrentUser()));
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "getApplicationIcon() Exception packageName: " + str);
            return null;
        } catch (OutOfMemoryError unused2) {
            System.gc();
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "getApplicationIcon() OutOfMemoryError packageName: " + str);
            return null;
        }
    }

    public static boolean checkInDuration(Context context) {
        int beginHour = AodData.getInstance(context).getBeginHour();
        int beginMin = AodData.getInstance(context).getBeginMin();
        int endHour = AodData.getInstance(context).getEndHour();
        int endMin = AodData.getInstance(context).getEndMin();
        long nowTimeInMinute = CalendarUtils.getNowTimeInMinute();
        long j = (beginHour * 60) + beginMin;
        long j2 = (endHour * 60) + endMin;
        boolean z = false;
        if (j2 <= j ? !(j2 >= j || (nowTimeInMinute >= j2 && nowTimeInMinute < j)) : !(nowTimeInMinute < j || nowTimeInMinute >= j2)) {
            z = true;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "checkInDuration: begin = " + beginHour + ":" + beginMin + ", end = " + endHour + ":" + endMin + ", now = " + nowTimeInMinute + ", beginTimeInMin = " + j + ", endTimeInMin = " + j2 + ", inDuration = " + z);
        return z;
    }

    public static long getMillisToBeginTime(Context context) {
        int i;
        int i2;
        Calendar calendar = Calendar.getInstance();
        int i3 = 0;
        if (calendar != null) {
            i3 = calendar.get(11);
            i2 = calendar.get(12);
            i = calendar.get(13);
        } else {
            i = 0;
            i2 = 0;
        }
        int beginHour = AodData.getInstance(context).getBeginHour();
        int beginMin = AodData.getInstance(context).getBeginMin();
        if (i3 > beginHour || (i3 == beginHour && i2 > beginMin)) {
            beginHour += 24;
        }
        long j = (((((long) ((beginHour * 60) + beginMin)) * 60) - (((long) ((i3 * 60) + i2)) * 60)) - ((long) i)) * 1000;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "getMillisToBeginTime  begin = " + beginHour + ":" + beginMin + ", beginReal=" + beginHour + ":" + beginMin + ", msToStart=" + j);
        return j;
    }

    public static Typeface getClockNumFont(Context context) {
        try {
            return Typeface.createFromAsset(context.getAssets(), "OPPOSANS_Number_Regular.ttf");
        } catch (Exception unused) {
            return Typeface.DEFAULT;
        }
    }

    public static Typeface getCommonNumFont(Context context) {
        try {
            return Typeface.createFromAsset(context.getAssets(), "OPPOSANS_Number_Medium.ttf");
        } catch (Exception unused) {
            return Typeface.DEFAULT;
        }
    }

    public static Typeface getCommonColorFont(Context context) {
        try {
            return Typeface.create(ColorChangeTextUtil.MEDIUM_FONT, 0);
        } catch (Exception unused) {
            return Typeface.DEFAULT;
        }
    }

    @TargetApi(24)
    public static boolean isMyMMLanguage() {
        return TextUtils.equals(Locale.getDefault().toLanguageTag(), "my-MM") || TextUtils.equals(Locale.getDefault().toLanguageTag(), "my-ZG");
    }

    public static float dpToPixels(Context context, float f) {
        return f * (context.getResources().getDisplayMetrics().densityDpi / 160.0f);
    }

    public static float pixelsToDp(Context context, float f) {
        return f / (context.getResources().getDisplayMetrics().densityDpi / 160.0f);
    }

    public static int getSystemUserId() {
        try {
            UserInfo currentUser = ActivityManager.getService().getCurrentUser();
            if (currentUser != null) {
                return currentUser.id;
            }
            return -100;
        } catch (Exception unused) {
            return -100;
        }
    }
}
