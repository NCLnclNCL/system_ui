package com.nearme.platform.opensdk.pay;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Base64;
import android.util.Log;
import com.color.commons.io.FileUtils;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class Utils {
    public static int getVersionCode(Context context, String str) {
        try {
            return context.getPackageManager().getPackageInfo(str, 0).versionCode;
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }

    public static int getApkVersionCode(Context context, String str) {
        try {
            return context.getPackageManager().getPackageArchiveInfo(str, 1).versionCode;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static boolean isAppInstalled(Context context, String str) {
        try {
            List<PackageInfo> installedPackages = context.getPackageManager().getInstalledPackages(0);
            ArrayList arrayList = new ArrayList();
            if (installedPackages != null) {
                for (int i = 0; i < installedPackages.size(); i++) {
                    arrayList.add(installedPackages.get(i).packageName);
                }
            }
            return arrayList.contains(str);
        } catch (Exception e) {
            Log.i("isAppInstalled", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean hasInstalledFinShellPayApk(Context context) {
        return isAppInstalled(context, Constants.FIN_SHELL_PAY_PKG_NAME);
    }

    public static boolean hasInstalledNearMePayApk(Context context) {
        return isAppInstalled(context, Constants.NEAR_ME_PAY_PKG_NAME);
    }

    public static boolean hasInstalledPayApk(Context context) {
        return hasInstalledFinShellPayApk(context) || hasInstalledNearMePayApk(context);
    }

    public static int getPayApkVersionCode(Context context) {
        if (hasInstalledNearMePayApk(context)) {
            return getVersionCode(context, Constants.NEAR_ME_PAY_PKG_NAME);
        }
        if (hasInstalledFinShellPayApk(context)) {
            return getVersionCode(context, Constants.FIN_SHELL_PAY_PKG_NAME);
        }
        return 0;
    }

    public static boolean isWifi(Context context) {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.getType() == 1;
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager;
        NetworkInfo activeNetworkInfo;
        return (((ConnectivityManager) context.getSystemService("connectivity")) == null || (connectivityManager = (ConnectivityManager) context.getSystemService("connectivity")) == null || (activeNetworkInfo = connectivityManager.getActiveNetworkInfo()) == null || !activeNetworkInfo.isConnected() || activeNetworkInfo.getState() != NetworkInfo.State.CONNECTED) ? false : true;
    }

    public static int getMMApiLevel(Context context) {
        try {
            ApplicationInfo applicationInfo = context.getPackageManager().getApplicationInfo(AodConstants.PACKAGE_NAME_MM, 128);
            int i = applicationInfo.metaData.getInt("wechat_ext_api_level", 0);
            if (i > 0) {
                return i;
            }
            String string = applicationInfo.metaData.getString("wechat_fun_support");
            return (string == null || string.length() <= 0) ? 0 : 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static int yuanToFen(double d) {
        double dDoubleValue = d * 100.0d;
        try {
            dDoubleValue = Double.valueOf(new DecimalFormat(FileUtils.SIZE_FORMAT_STR, new DecimalFormatSymbols(Locale.CHINA)).format(dDoubleValue).toString()).doubleValue();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return (int) dDoubleValue;
    }

    public static String getDecodeString(String str) {
        return new String(Base64.decode(str, 0));
    }
}
