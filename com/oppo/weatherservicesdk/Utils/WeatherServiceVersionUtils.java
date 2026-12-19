package com.oppo.weatherservicesdk.Utils;

import android.content.Context;
import android.content.pm.PackageManager;
import com.oppo.weatherservicesdk.DebugLog;

/* JADX INFO: loaded from: classes.dex */
public class WeatherServiceVersionUtils {
    private static final int COMMON_VERSION_CODE = 40700;
    private static final String SERVICE_PACKAGE_NAME = "com.coloros.weather.service";
    private static final String TAG = "WeatherServiceVersionUtils";

    public static long getWeatherServiceVersionCode(Context context) {
        long j = 0;
        try {
            j = context.getPackageManager().getPackageInfo(SERVICE_PACKAGE_NAME, 0).versionCode;
            DebugLog.d(TAG, "serviceVersionCode" + j);
            return j;
        } catch (PackageManager.NameNotFoundException unused) {
            DebugLog.w(TAG, "No WeatherService");
            return j;
        }
    }

    public static boolean isCommonWeatherServiceExist(Context context) {
        return getWeatherServiceVersionCode(context) >= 40700;
    }
}
