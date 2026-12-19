package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.LocaleList;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.systemui.aod.aodclock.helper.LunarHelper;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.ShadowController;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes2.dex */
public class HorizontalSingleClockView extends LinearLayout {
    private static final String AM_PM_FORMAT = "a";
    private static final int CLOCK_MODE_IMG = 1;
    private static final int CLOCK_MODE_TEXT = 0;
    private static final String HOUR_FORMAT_12 = "h";
    private static final String HOUR_FORMAT_24 = "H";
    private static final String MINUTE_FORMAT = "mm";
    private static final String TAG = "HorizontalSingleClockView";
    private static final String TEXT_FONT = "OPPOSANS_Number_Regular.ttf";
    private String mAmpm;
    private Calendar mCalendar;
    private int mClockMode;
    private String mFormat;
    private String mHour;
    private boolean mIs24HourFormat;
    private int mLastFont;
    private String mLastLocale;
    private String mMinute;
    private TimeZone mTimeZone;
    private TextView mTvDate;
    private TextView mTvExtraContent;
    private TextView mTvHorizontalClockHour;
    private TextView mTvHorizontalClockMinute;
    private TextView mTvHorizontalClockPoint;
    private LunarCalendarTextView mTvLunarCalendar;

    public HorizontalSingleClockView(Context context) {
        this(context, null);
    }

    public HorizontalSingleClockView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mClockMode = 0;
        LocaleList locales = this.mContext.getApplicationContext().getResources().getConfiguration().getLocales();
        Configuration configuration = this.mContext.getResources().getConfiguration();
        configuration.setLocales(locales);
        this.mContext = this.mContext.createConfigurationContext(configuration);
        this.mClockMode = this.mContext.getApplicationContext().getResources().getInteger(R.integer.keyguard_clock_mode);
        this.mLastLocale = this.mContext.getApplicationContext().getResources().getConfiguration().getLocales().toLanguageTags();
        this.mLastFont = ConfigurationNative.getFlipFont(getResources().getConfiguration());
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mTvHorizontalClockHour = (TextView) findViewById(R.id.tv_horizontal_clock_hour);
        this.mTvHorizontalClockPoint = (TextView) findViewById(R.id.tv_horizontal_clock_point);
        this.mTvHorizontalClockMinute = (TextView) findViewById(R.id.tv_horizontal_clock_minute);
        try {
            Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.mContext.getAssets(), TEXT_FONT);
            if (typefaceCreateFromAsset != null) {
                this.mTvHorizontalClockHour.setTypeface(typefaceCreateFromAsset);
                this.mTvHorizontalClockPoint.setTypeface(typefaceCreateFromAsset);
                this.mTvHorizontalClockMinute.setTypeface(typefaceCreateFromAsset);
            }
        } catch (Exception e) {
            KgdLogUtil.trace(TAG, "can't find the typeface:OPPOSANS_Number_Regular.ttf,", e);
        }
        this.mCalendar = Calendar.getInstance();
        this.mTvLunarCalendar = (LunarCalendarTextView) findViewById(R.id.tv_lunar_calendar);
        this.mTvExtraContent = (TextView) findViewById(R.id.tv_extra_content);
        this.mTvDate = (TextView) findViewById(R.id.tv_date);
        setTextColor(this.mContext.getApplicationContext().getResources().getColor(R.color.clock_text_color));
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        boolean z;
        super.onConfigurationChanged(configuration);
        int flipFont = ConfigurationNative.getFlipFont(configuration);
        String languageTags = configuration.getLocales().toLanguageTags();
        if (flipFont != this.mLastFont) {
            this.mLastFont = flipFont;
            Typeface sansMediumFont = KeyguardUtils.getSansMediumFont();
            this.mTvLunarCalendar.setTypeface(sansMediumFont);
            this.mTvDate.setTypeface(sansMediumFont);
            this.mTvExtraContent.setTypeface(sansMediumFont);
            z = true;
        } else {
            z = false;
        }
        if (!languageTags.equals(this.mLastLocale)) {
            this.mLastLocale = languageTags;
            z = true;
        }
        int integer = this.mContext.getApplicationContext().getResources().getInteger(R.integer.keyguard_clock_mode);
        if (this.mClockMode != integer) {
            this.mClockMode = integer;
            z = true;
        }
        if (z) {
            refresh();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateTime();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    public void refresh() {
        updateTime();
    }

    public void onTimeZoneChanged(TimeZone timeZone) {
        if (this.mTimeZone != timeZone) {
            this.mTimeZone = timeZone;
        }
        updateTime();
    }

    private void updateTime() {
        this.mIs24HourFormat = is24HoursFormat();
        long jCurrentTimeMillis = System.currentTimeMillis();
        this.mCalendar = Calendar.getInstance();
        this.mCalendar.setTimeInMillis(jCurrentTimeMillis);
        initDateFormat(this.mContext);
        updateStandardTime();
        updateDate();
    }

    private void updateStandardTime() {
        if (KeyguardFeatureOption.isClockGlobalThemeEnable()) {
            try {
                this.mMinute = String.format(Locale.US, "%02d", Integer.valueOf(this.mCalendar.get(12)));
                if (this.mIs24HourFormat) {
                    this.mHour = String.format(Locale.US, "%02d", Integer.valueOf(this.mCalendar.get(11)));
                    this.mAmpm = null;
                } else {
                    this.mHour = String.format(Locale.US, "%d", Integer.valueOf(this.mCalendar.get(10)));
                    this.mAmpm = (String) DateFormat.format(AM_PM_FORMAT, this.mCalendar);
                }
            } catch (Exception e) {
                KgdLogUtil.trace(TAG, "fail to parse time while global theme enable:", e);
            }
        } else {
            this.mMinute = (String) DateFormat.format(MINUTE_FORMAT, this.mCalendar);
            if (this.mIs24HourFormat) {
                this.mHour = (String) DateFormat.format(HOUR_FORMAT_24, this.mCalendar);
                try {
                    this.mHour = String.format("%02d", Integer.valueOf(Integer.parseInt(this.mHour)));
                } catch (Exception unused) {
                    KgdLogUtil.normal(TAG, "fail to parse hour string to int, mHour = " + this.mHour);
                }
                this.mAmpm = null;
            } else {
                this.mHour = (String) DateFormat.format(HOUR_FORMAT_12, this.mCalendar);
                this.mAmpm = (String) DateFormat.format(AM_PM_FORMAT, this.mCalendar);
            }
        }
        int i = this.mClockMode;
        if (i == 0) {
            this.mTvHorizontalClockHour.setCompoundDrawables(null, null, null, null);
            this.mTvHorizontalClockPoint.setBackground(null);
            this.mTvHorizontalClockMinute.setCompoundDrawables(null, null, null, null);
            this.mTvHorizontalClockHour.setText(this.mHour);
            this.mTvHorizontalClockPoint.setText(this.mContext.getApplicationContext().getResources().getText(R.string.keyguard_time_point));
            this.mTvHorizontalClockMinute.setText(this.mMinute);
            return;
        }
        if (i == 1) {
            ImageClockHelper.getInstance(this.mContext).setNumHeight(this.mContext.getResources().getDimension(R.dimen.horizontal_single_clock_text_height));
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTvHorizontalClockHour, this.mHour);
            ImageClockHelper.getInstance(this.mContext).setTextPoint(this.mTvHorizontalClockPoint);
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTvHorizontalClockMinute, this.mMinute);
        }
    }

    private void updateDate() {
        WeatherInfoParseHelper.TimeInfo localTimeInfo = WeatherInfoParseHelper.getInstance().getLocalTimeInfo(this.mContext);
        if (localTimeInfo != null) {
            this.mTvDate.setText(localTimeInfo.getDateInfo());
            this.mTvLunarCalendar.setText(LunarHelper.getInstance(this.mContext).getDateToString(System.currentTimeMillis()));
        }
    }

    private boolean is24HoursFormat() {
        return DateFormat.is24HourFormat(this.mContext, -2);
    }

    private void initDateFormat(Context context) {
        this.mFormat = DateFormat.getTimeFormatString(context);
        this.mFormat = this.mFormat.replace(AM_PM_FORMAT, "");
        this.mFormat = this.mFormat.replace(" ", "");
    }

    public void setTextColor(int i) {
        this.mTvHorizontalClockHour.setTextColor(i);
        this.mTvHorizontalClockPoint.setTextColor(i);
        this.mTvHorizontalClockMinute.setTextColor(i);
        this.mTvDate.setTextColor(i);
        this.mTvLunarCalendar.setTextColor(i);
        this.mTvExtraContent.setTextColor(i);
        ShadowController.setShadowLayer(this.mTvHorizontalClockHour, this.mTvHorizontalClockPoint, this.mTvHorizontalClockMinute, this.mTvDate, this.mTvLunarCalendar, this.mTvExtraContent);
    }
}
