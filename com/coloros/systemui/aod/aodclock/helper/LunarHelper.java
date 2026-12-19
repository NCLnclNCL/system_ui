package com.coloros.systemui.aod.aodclock.helper;

import android.content.Context;
import android.content.res.Resources;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.oppo.util.OppoChineseDateAndSolarDate;
import java.text.SimpleDateFormat;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class LunarHelper {
    private static final int MAX_MONTHS = 12;
    private static final String TAG = "LunarHelper";
    private static LunarHelper sLunarHelper;
    private String[] mAnimals;
    private String[] mChineseDayTable;
    private String[] mChineseMonthTable;
    private Context mContext;
    private String[] mGan;
    private String[] mLeapMonth;
    private String[] mZhi;

    public static int adjustLunarMonth(int i, int i2) {
        if (i2 <= 0 || i2 >= 13) {
            return i;
        }
        int i3 = i2 + 1;
        if (i3 == i) {
            return i2 + 12;
        }
        return i > i3 ? i - 1 : i;
    }

    public static LunarHelper getInstance(Context context) {
        if (sLunarHelper == null) {
            sLunarHelper = new LunarHelper(context);
        }
        return sLunarHelper;
    }

    private LunarHelper(Context context) {
        this.mContext = context;
        Resources resources = context.getResources();
        this.mLeapMonth = resources.getStringArray(R.array.aod_chinese_leap_month);
        this.mAnimals = resources.getStringArray(R.array.aod_chinese_animal_year);
        this.mGan = resources.getStringArray(R.array.aod_chinese_tiangan);
        this.mZhi = resources.getStringArray(R.array.aod_chinese_dizhi);
        this.mChineseMonthTable = resources.getStringArray(R.array.aod_chinese_month_number);
        this.mChineseDayTable = resources.getStringArray(R.array.aod_chinese_day_number);
    }

    private String getLunarDate(int i, int i2, int i3) {
        int iGetChLeapMonth;
        int[] iArrSunDateToChineseDate = new int[3];
        try {
            iArrSunDateToChineseDate = OppoChineseDateAndSolarDate.SunDateToChineseDate(i, i2, i3);
            iGetChLeapMonth = OppoChineseDateAndSolarDate.GetChLeapMonth(iArrSunDateToChineseDate[0]);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_AOD, TAG, "LunarHelper#getLunarDate get an exception", e);
            iGetChLeapMonth = 0;
        }
        iArrSunDateToChineseDate[1] = adjustLunarMonth(iArrSunDateToChineseDate[1], iGetChLeapMonth);
        StringBuilder sb = new StringBuilder();
        sb.append(getCyclical(iArrSunDateToChineseDate[0]));
        sb.append(getAnimalsYear(iArrSunDateToChineseDate[0]));
        sb.append(getLeapLunarMonthString(iArrSunDateToChineseDate[1], iGetChLeapMonth));
        sb.append(getChineseLunarDayString(iArrSunDateToChineseDate[2]));
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "lunar Data :" + sb.toString());
        return sb.toString();
    }

    public String getDateToString(long j) {
        Date date = new Date(j);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(this.mContext.getResources().getString(R.string.aod_abbrev_chinese_year));
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat(this.mContext.getResources().getString(R.string.aod_abbrev_chinese_month));
        SimpleDateFormat simpleDateFormat3 = new SimpleDateFormat(this.mContext.getResources().getString(R.string.aod_abbrev_chinese_day));
        int i = Integer.parseInt(simpleDateFormat.format(date));
        int i2 = Integer.parseInt(simpleDateFormat2.format(date));
        int i3 = Integer.parseInt(simpleDateFormat3.format(date));
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "year :" + i + " month :" + i2 + " day :" + i3);
        return getLunarDate(i, i2, i3);
    }

    private String getAnimalsYear(int i) {
        return this.mAnimals[(i - 4) % 12];
    }

    private String getCyclical(int i) {
        int i2 = (i - 1900) + 36;
        return this.mGan[i2 % 10] + this.mZhi[i2 % 12];
    }

    private String getChineseLunarDayString(int i) {
        return this.mChineseDayTable[i - 1];
    }

    private String getChineseLunarMonthString(int i) {
        if (i > 12) {
            i -= 12;
        }
        return this.mChineseMonthTable[i] + this.mLeapMonth[1];
    }

    private String getLeapLunarMonthString(int i, int i2) {
        if (i2 > 0 && i2 < 13 && i - 12 == i2) {
            return this.mLeapMonth[0] + getChineseLunarMonthString(i2);
        }
        return getChineseLunarMonthString(i);
    }
}
