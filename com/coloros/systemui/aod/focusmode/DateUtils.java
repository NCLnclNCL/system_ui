package com.coloros.systemui.aod.focusmode;

import android.content.Context;
import com.android.systemui.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class DateUtils {
    public static String dateFormat(Context context) {
        Date date = new Date();
        if (isChinese()) {
            return new SimpleDateFormat(context.getResources().getString(R.string.month_day_no_year), Locale.getDefault()).format(date);
        }
        if (isUgChinese()) {
            return new SimpleDateFormat(context.getResources().getString(R.string.chinese_ug_date), Locale.getDefault()).format(date);
        }
        return android.text.format.DateUtils.formatDateTime(context, date.getTime(), 65560);
    }

    private static boolean isChinese() {
        String string = Locale.getDefault().toString();
        return string != null && (string.equalsIgnoreCase("zh_CN") || string.equalsIgnoreCase("zh_TW") || string.equalsIgnoreCase("zh_HK"));
    }

    private static boolean isUgChinese() {
        String string = Locale.getDefault().toString();
        return string != null && string.equalsIgnoreCase("ug_CN");
    }
}
