package com.coloros.systemui.statusbar.utils;

import android.content.Context;
import android.content.res.Resources;
import android.os.SystemProperties;
import android.view.View;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarUtils {
    private static String TAG = "StatusBarUtils";

    public static String getCurRegion() {
        return SystemProperties.get("persist.sys.oppo.region", "CN");
    }

    public static String getOperator() {
        return SystemProperties.get("ro.oppo.operator", "CN");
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

    public static String getResourceName(int i, Context context) {
        if (i == 0) {
            return "(null)";
        }
        try {
            return context.getResources().getResourceName(i);
        } catch (Resources.NotFoundException unused) {
            return "(unknown)";
        }
    }

    public static int getScreenHoleWidth() {
        String str = SystemProperties.get("ro.oppo.screenhole.positon", "");
        if ("".equals(str) || str.split(":") == null || str.split(NavigationBarInflaterView.BUTTON_SEPARATOR) == null) {
            return -1;
        }
        return Integer.valueOf(str.split(":")[1].split(NavigationBarInflaterView.BUTTON_SEPARATOR)[0]).intValue() - Integer.valueOf(str.split(":")[0].split(NavigationBarInflaterView.BUTTON_SEPARATOR)[0]).intValue();
    }

    public static int getScreenHoleLeft() {
        String str = SystemProperties.get("ro.oppo.screenhole.positon", "");
        if ("".equals(str) || str.split(":") == null || str.split(NavigationBarInflaterView.BUTTON_SEPARATOR) == null) {
            return -1;
        }
        return Integer.valueOf(str.split(":")[0].split(NavigationBarInflaterView.BUTTON_SEPARATOR)[0]).intValue();
    }

    public static int getScreenHoleRight() {
        String str = SystemProperties.get("ro.oppo.screenhole.positon", "");
        if ("".equals(str) || str.split(":") == null || str.split(NavigationBarInflaterView.BUTTON_SEPARATOR) == null) {
            return -1;
        }
        return Integer.valueOf(str.split(":")[1].split(NavigationBarInflaterView.BUTTON_SEPARATOR)[0]).intValue();
    }

    public static int getScreenHoleTop() {
        String str = SystemProperties.get("ro.oppo.screenhole.positon", "");
        if ("".equals(str) || str.split(":") == null || str.split(NavigationBarInflaterView.BUTTON_SEPARATOR) == null) {
            return -1;
        }
        return Integer.valueOf(str.split(":")[0].split(NavigationBarInflaterView.BUTTON_SEPARATOR)[1]).intValue();
    }

    public static int getScreenHoleHeight() {
        String str = SystemProperties.get("ro.oppo.screenhole.positon", "");
        if ("".equals(str) || str.split(":") == null || str.split(NavigationBarInflaterView.BUTTON_SEPARATOR) == null) {
            return -1;
        }
        return Integer.valueOf(str.split(":")[1].split(NavigationBarInflaterView.BUTTON_SEPARATOR)[1]).intValue() - Integer.valueOf(str.split(":")[0].split(NavigationBarInflaterView.BUTTON_SEPARATOR)[1]).intValue();
    }
}
