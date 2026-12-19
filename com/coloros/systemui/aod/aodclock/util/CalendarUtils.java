package com.coloros.systemui.aod.aodclock.util;

import android.content.Context;
import android.text.format.DateUtils;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class CalendarUtils {
    private static final int NUM_60 = 60;
    private static final String TAG = "CalendarUtils";

    public static String getDate(Context context) {
        Date date = new Date();
        if (isChinese(context)) {
            return new SimpleDateFormat(context.getResources().getString(R.string.aod_abbrev_day_month_day_no_year_alarm)).format(date);
        }
        if (isUgChinese(context)) {
            return new SimpleDateFormat(context.getResources().getString(R.string.abbrev_chinese_ug_date)).format(date);
        }
        return DateUtils.formatDateTime(context, date.getTime(), 98330);
    }

    public static boolean isChinese(Context context) {
        String string = context.getResources().getConfiguration().locale.toString();
        return string != null && (string.equalsIgnoreCase("zh_CN") || string.equalsIgnoreCase("zh_TW") || string.equalsIgnoreCase("zh_HK"));
    }

    private static boolean isUgChinese(Context context) {
        String string = context.getResources().getConfiguration().locale.toString();
        return string != null && string.equalsIgnoreCase("ug_CN");
    }

    public static long getNextRtcTime() {
        Calendar calendar = Calendar.getInstance();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateTime: calendarNow " + calendar.getTimeInMillis());
        calendar.add(12, 1);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTimeInMillis();
    }

    public static int getNowTimeInMinute() {
        int i;
        Calendar calendar = Calendar.getInstance();
        int i2 = 0;
        if (calendar != null) {
            i2 = calendar.get(11);
            i = calendar.get(12);
        } else {
            i = 0;
        }
        return (i2 * 60) + i;
    }

    public static String getUserSetTime(int i, int i2, int i3, int i4) {
        return i + ":" + i2 + " --> " + i3 + ":" + i4;
    }
}
