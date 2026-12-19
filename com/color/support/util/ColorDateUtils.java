package com.color.support.util;

import android.content.Context;
import android.text.format.DateUtils;
import color.support.v7.appcompat.R;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDateUtils {
    public static String getYMDWDate(Context context, Date date) {
        if (!isSimplifiedChinese(context)) {
            return DateFormat.getDateInstance(0, Locale.getDefault()).format(date);
        }
        return new SimpleDateFormat(context.getResources().getString(R.string.ymdw), Locale.getDefault()).format(date);
    }

    public static String getYMDWHMDate(Context context, Date date) {
        if (!isSimplifiedChinese(context)) {
            return DateFormat.getDateTimeInstance(0, 3, Locale.getDefault()).format(date);
        }
        return new SimpleDateFormat(context.getResources().getString(R.string.ymdwhm), Locale.getDefault()).format(date);
    }

    public static String getYMDWsHMDate(Context context, Date date) {
        if (!isSimplifiedChinese(context)) {
            return DateUtils.formatDateTime(context, date.getTime(), 32791);
        }
        return new SimpleDateFormat(context.getResources().getString(R.string.ymdwshm), Locale.getDefault()).format(date);
    }

    private static boolean isSimplifiedChinese(Context context) {
        String string = context.getResources().getConfiguration().locale.toString();
        return string != null && string.equalsIgnoreCase("zh_CN");
    }
}
