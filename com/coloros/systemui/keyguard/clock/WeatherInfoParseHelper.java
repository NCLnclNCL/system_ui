package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Log;
import com.android.systemui.R;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.oppo.weatherservicesdk.model.SecureSettingsData;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes2.dex */
public class WeatherInfoParseHelper {
    private static final String AM_PM_FORMAT = "a";
    private static final String HOUR_FORMAT_12 = "h";
    private static final String HOUR_FORMAT_24 = "H";
    private static final int INDEX_CITY_CODE = 4;
    private static final int INDEX_DEGREE = 0;
    private static final int INDEX_ENGLISH_NAME = 6;
    private static final int INDEX_LOCAL_NAME = 5;
    private static final int INDEX_TIME_ZONE = 7;
    private static final int INDEX_TYPE = 1;
    private static final int INDEX_UNIT = 3;
    private static final int INDEX_WEATHER = 2;
    private static final String MINUTE_FORMAT = "mm";
    private static final int NUM_10 = 10;
    private static final int NUM_60 = 60;
    private static final String TAG = "WeatherInfoParseHelper";
    private static final int WEATHER_INFO_UNITS = 8;
    private Calendar mCalendar;
    private String mFormat;

    private static class HolderInnerClass {
        private static final WeatherInfoParseHelper INSTANCE = new WeatherInfoParseHelper();

        private HolderInnerClass() {
        }
    }

    public static class WeatherInfo {
        private String mCityCode;
        private String mDegree;
        private String mEnglishCityName;
        private String mLocalCityName;
        private String mTimeZone;
        private String mUnit;
        private String mWeather;
        private String mWeatherType;

        public String getDegree() {
            return this.mDegree;
        }

        public String getWeatherType() {
            return this.mWeatherType;
        }

        public String getWeather() {
            return this.mWeather;
        }

        public String getUnit() {
            return this.mUnit;
        }

        public String getCityCode() {
            return this.mCityCode;
        }

        public String getLocalCityName() {
            return this.mLocalCityName;
        }

        public String getEnglishCityName() {
            return this.mEnglishCityName;
        }

        public String getTimeZone() {
            return this.mTimeZone;
        }

        public String toString() {
            return "WeatherInfo{ mDegree= " + this.mDegree + ", mWeatherType=" + this.mWeatherType + ", mWeather=" + this.mWeather + ", mUnit=" + this.mUnit + ", mCityCode=" + this.mCityCode + ", mLocalCityName=" + this.mLocalCityName + ",mEnglishCityName=" + this.mEnglishCityName + ", mTimeZone=" + this.mTimeZone + "}";
        }

        public boolean isWeatherInfoValid() {
            if (!isValid(this.mTimeZone)) {
                return false;
            }
            if (isValid(this.mLocalCityName)) {
                return true;
            }
            if (!isValid(this.mEnglishCityName)) {
                return false;
            }
            this.mLocalCityName = this.mEnglishCityName;
            return true;
        }

        private boolean isValid(String str) {
            return (str == null || str.isEmpty() || PictorialWallpaperInfo.NULL.equals(str)) ? false : true;
        }
    }

    public static class TimeInfo {
        private String mAmpm;
        private String mDateInfo;
        private String mHour;
        private String mMinute;
        private String mShortTime;
        private String mTimeZone;

        public String getHour() {
            return this.mHour;
        }

        public void setHour(String str) {
            this.mHour = str;
        }

        public String getMinute() {
            return this.mMinute;
        }

        public void setMinute(String str) {
            this.mMinute = str;
        }

        public String getAmpm() {
            return this.mAmpm;
        }

        public void setAmpm(String str) {
            this.mAmpm = str;
        }

        public String getDate() {
            return this.mDateInfo;
        }

        public void setDate(String str) {
            this.mDateInfo = str;
        }

        public String getShortTime() {
            return this.mShortTime;
        }

        public void setShortTime(String str) {
            this.mShortTime = str;
        }

        public String getDateInfo() {
            return this.mDateInfo;
        }

        public void setDateInfo(String str) {
            this.mDateInfo = str;
        }

        public void setTimeZone(String str) {
            this.mTimeZone = str;
        }

        public String getTimeZone() {
            return this.mTimeZone;
        }

        public String toString() {
            return "TimeInfo{mHour='" + this.mHour + "', mMinutes='" + this.mMinute + "', mAmpm='" + this.mAmpm + "', mDateInfo='" + this.mDateInfo + "', mShortTime='" + this.mShortTime + "', mTimeZone='" + this.mTimeZone + '}';
        }
    }

    private WeatherInfoParseHelper() {
    }

    public static WeatherInfoParseHelper getInstance() {
        return HolderInnerClass.INSTANCE;
    }

    public WeatherInfo parseWeatherInfo(String str) {
        if (str == null) {
            KgdLogUtil.normal(TAG, "weatherStr = null, return");
            return null;
        }
        WeatherInfo weatherInfo = new WeatherInfo();
        String[] strArrSplit = str.split(SecureSettingsData.SEPARATOR);
        if (strArrSplit.length >= 8) {
            weatherInfo.mDegree = strArrSplit[0];
            weatherInfo.mWeatherType = strArrSplit[1];
            weatherInfo.mWeather = strArrSplit[2];
            weatherInfo.mUnit = strArrSplit[3];
            weatherInfo.mCityCode = strArrSplit[4];
            weatherInfo.mLocalCityName = strArrSplit[5];
            weatherInfo.mEnglishCityName = strArrSplit[6];
            weatherInfo.mTimeZone = strArrSplit[7];
            if (weatherInfo.isWeatherInfoValid()) {
                return weatherInfo;
            }
            return null;
        }
        KgdLogUtil.normal(TAG, "units.length = " + strArrSplit.length + "  weatherStr = " + str + " and return null");
        return null;
    }

    private void initDateFormat(Context context) {
        this.mFormat = DateFormat.getTimeFormatString(context);
        this.mFormat = this.mFormat.replace(AM_PM_FORMAT, "");
        this.mFormat = this.mFormat.replace(" ", "");
    }

    public TimeInfo getLocalTimeInfo(Context context) {
        if (context == null) {
            return null;
        }
        this.mCalendar = Calendar.getInstance();
        this.mCalendar.setTimeInMillis(System.currentTimeMillis());
        return packageTimeInfo(context, this.mCalendar.getTimeZone().getDisplayName());
    }

    public TimeInfo getResidentTimeInfo(Context context, String str) {
        String str2;
        if (context == null || (str2 = formateTimeZone(str)) == null) {
            return null;
        }
        this.mCalendar = Calendar.getInstance(TimeZone.getTimeZone(str2));
        return packageTimeInfo(context, str2);
    }

    private static String getDateFormat(Context context) {
        return DateFormat.getBestDateTimePattern(Locale.getDefault(), context.getString(R.string.abbrev_wday_month_day_no_year_alarm));
    }

    private String getChineseDateInfo(Calendar calendar, Context context) {
        String string = context.getString(R.string.abbrev_week);
        return ((String) DateFormat.format(context.getString(R.string.abbrev_chinese_date), calendar)) + "  " + ((String) DateFormat.format(string, calendar));
    }

    public static boolean isZh(Context context) {
        return context.getResources().getConfiguration().locale.getLanguage().endsWith("zh");
    }

    private TimeInfo packageTimeInfo(Context context, String str) {
        String str2;
        String str3;
        initDateFormat(context);
        String str4 = (String) DateFormat.format(this.mFormat, this.mCalendar);
        if (KeyguardFeatureOption.isClockGlobalThemeEnable()) {
            try {
                if (DateFormat.is24HourFormat(context, -2)) {
                    str2 = String.format(Locale.US, "%02d", Integer.valueOf(this.mCalendar.get(11)));
                } else {
                    str2 = String.format(Locale.US, "%d", Integer.valueOf(this.mCalendar.get(10)));
                }
                try {
                    str3 = String.format(Locale.US, "%02d", Integer.valueOf(this.mCalendar.get(12)));
                } catch (Exception unused) {
                    KgdLogUtil.normal(TAG, "fail to parse time while global theme enable");
                    str3 = "";
                }
            } catch (Exception unused2) {
                str2 = "";
            }
        } else {
            if (DateFormat.is24HourFormat(context, -2)) {
                str2 = (String) DateFormat.format(HOUR_FORMAT_24, this.mCalendar);
                try {
                    str2 = String.format("%02d", Integer.valueOf(Integer.parseInt(str2)));
                } catch (Exception unused3) {
                    KgdLogUtil.normal(TAG, "fail to parse hour string to int, hour = " + str2);
                }
            } else {
                str2 = (String) DateFormat.format(HOUR_FORMAT_12, this.mCalendar);
            }
            str3 = (String) DateFormat.format(MINUTE_FORMAT, this.mCalendar);
        }
        String str5 = (String) DateFormat.format(AM_PM_FORMAT, this.mCalendar);
        String str6 = (String) DateFormat.format(getDateFormat(context), this.mCalendar);
        TimeInfo timeInfo = new TimeInfo();
        timeInfo.setShortTime(TextUtils.isEmpty(str4) ? "0" : str4.trim());
        timeInfo.setHour(TextUtils.isEmpty(str2) ? "0" : str2.trim());
        timeInfo.setMinute(TextUtils.isEmpty(str3) ? "0" : str3.trim());
        timeInfo.setAmpm(TextUtils.isEmpty(str5) ? "" : str5.trim());
        if (isZh(context.getApplicationContext())) {
            timeInfo.setDateInfo(getChineseDateInfo(this.mCalendar, context));
        } else {
            timeInfo.setDateInfo(TextUtils.isEmpty(str6) ? "" : str6.trim());
        }
        timeInfo.setTimeZone(str);
        KgdLogUtil.normal(TAG, "packageTimeInfo " + timeInfo.toString());
        return timeInfo;
    }

    private String formateTimeZone(String str) {
        float fFloatValue;
        int iCeil;
        int iAbs;
        String strTrim = TextUtils.isEmpty(str) ? "" : str.trim();
        if (TextUtils.isEmpty(strTrim)) {
            return null;
        }
        try {
            fFloatValue = Float.valueOf(strTrim).floatValue();
        } catch (Exception unused) {
            Log.e(TAG, "formateTimeZone error, timeZone=" + str + "   zone=" + strTrim);
            fFloatValue = 0.0f;
        }
        if (fFloatValue > 0.0f) {
            iCeil = (int) Math.floor(fFloatValue);
            iAbs = (int) ((fFloatValue - iCeil) * 60.0f);
        } else {
            iCeil = (int) Math.ceil(fFloatValue);
            iAbs = (int) Math.abs((fFloatValue - iCeil) * 60.0f);
        }
        String str2 = "00";
        if (iAbs != 0) {
            if (iAbs < 10) {
                str2 = "0" + iAbs;
            } else if (iAbs < 60) {
                str2 = "" + iAbs;
            }
        }
        String str3 = fFloatValue >= 0.0f ? "+" : "";
        String str4 = "GMT" + str3 + iCeil + ":" + str2;
        KgdLogUtil.normal(TAG, "formateTimeZone  hour = " + iCeil + " -- minutes:" + iAbs + " -- mun =" + str2 + "  symbol:" + str3 + ",fullTime:" + str4 + " time:" + fFloatValue);
        return str4;
    }
}
