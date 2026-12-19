package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.LocaleList;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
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
public class SingleClockView extends LinearLayout {
    private static final String AM_PM_FORMAT = "a";
    private static final int CLOCK_MODE_IMG = 1;
    private static final int CLOCK_MODE_TEXT = 0;
    private static final int DEFAULT_COLOR = -1;
    private static final int HOUR_12 = 12;
    private static final String HOUR_FORMAT_12 = "h";
    private static final String HOUR_FORMAT_24 = "H";
    private static final String MINUTE_FORMAT = "mm";
    private static final String TAG = "SingleClockView";
    private static final int TIME_VECTOR = 10;
    private static final int WHITE = -1;
    private String mAmpm;
    private Calendar mCalendar;
    private int mClockMode;
    private int mColor;
    private final String[] mCustomizeNumberLocales;
    private TextView mDate;
    private String mFormat;
    private String mHour;
    private boolean mIs24HourFormat;
    private int mLastFont;
    private String mLastLocale;
    private String mMinutes;
    private String mShortTime;
    private boolean mShowCustomNumber;
    private final StatusBarStateController.StateListener mStateListener;
    private StatusBarStateController mStatusBarStateController;
    private TextView mTimeAmPm;
    private TextView mTimeHour;
    private TextView mTimeMinute;
    private TimeZone mTimeZone;
    private TextView mTvExtraContent;
    private TextView mTvTraditionalCalendar;

    public SingleClockView(Context context) {
        this(context, null);
    }

    public SingleClockView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCustomizeNumberLocales = new String[]{"ar-EG", "as-IN", "bn-BD", "fa-IR", "mr-IN", "ne-NP"};
        this.mColor = -1;
        this.mClockMode = 0;
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.coloros.systemui.keyguard.clock.SingleClockView.1
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i) {
                if (i == 1) {
                    try {
                        int[] locationOnScreen = SingleClockView.this.getLocationOnScreen();
                        KgdLogUtil.normal(SingleClockView.TAG, "visibility=" + SingleClockView.this.getVisibility() + " color=" + Integer.toHexString(SingleClockView.this.mTimeHour.getCurrentTextColor()) + " alpha=" + SingleClockView.this.getAlpha() + " width=" + SingleClockView.this.getMeasuredWidth() + " height=" + SingleClockView.this.getMeasuredHeight() + " x=" + locationOnScreen[0] + " y=" + locationOnScreen[1] + " translationX=" + SingleClockView.this.getTranslationX() + " translationY=" + SingleClockView.this.getTranslationY());
                    } catch (Exception unused) {
                    }
                }
            }
        };
        LocaleList locales = this.mContext.getApplicationContext().getResources().getConfiguration().getLocales();
        Configuration configuration = this.mContext.getResources().getConfiguration();
        configuration.setLocales(locales);
        this.mContext = this.mContext.createConfigurationContext(configuration);
        this.mClockMode = this.mContext.getApplicationContext().getResources().getInteger(R.integer.keyguard_clock_mode);
        this.mLastLocale = this.mContext.getApplicationContext().getResources().getConfiguration().getLocales().toLanguageTags();
        this.mLastFont = ConfigurationNative.getFlipFont(getResources().getConfiguration());
        this.mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mCalendar = Calendar.getInstance();
        this.mTimeHour = (TextView) findViewById(R.id.clock_time_hour_txt);
        this.mTimeMinute = (TextView) findViewById(R.id.clock_time_minutes_txt);
        this.mTimeAmPm = (TextView) findViewById(R.id.clock_time_ampm_txt);
        this.mTvExtraContent = (TextView) findViewById(R.id.tv_extra_content);
        this.mDate = (TextView) findViewById(R.id.date);
        this.mTvTraditionalCalendar = (TextView) findViewById(R.id.tv_traditional_calendar);
        try {
            Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.mContext.getAssets(), "OPPOSANS_Number_Regular.ttf");
            if (typefaceCreateFromAsset != null) {
                this.mTimeHour.setTypeface(typefaceCreateFromAsset);
                this.mTimeMinute.setTypeface(typefaceCreateFromAsset);
            }
        } catch (Exception unused) {
            KgdLogUtil.normal(TAG, "can't find the typeface OPPOSANS_Number_Regular.ttf");
        }
        setTextColor(this.mContext.getApplicationContext().getResources().getColor(R.color.clock_text_color));
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        boolean z;
        super.onConfigurationChanged(configuration);
        int flipFont = ConfigurationNative.getFlipFont(configuration);
        String languageTags = configuration.getLocales().toLanguageTags();
        KgdLogUtil.normal(TAG, "mLastFont = " + this.mLastFont + " newFont = " + flipFont);
        if (flipFont != this.mLastFont) {
            this.mLastFont = flipFont;
            Typeface sansMediumFont = KeyguardUtils.getSansMediumFont();
            this.mTimeAmPm.setTypeface(sansMediumFont);
            this.mDate.setTypeface(sansMediumFont);
            z = true;
        } else {
            z = false;
        }
        KgdLogUtil.normal(TAG, "mLastLocale = " + this.mLastLocale + " newLocale = " + languageTags);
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
        this.mStatusBarStateController.addCallback(this.mStateListener);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mStatusBarStateController.removeCallback(this.mStateListener);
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
                this.mMinutes = String.format(Locale.US, "%02d", Integer.valueOf(this.mCalendar.get(12)));
                if (this.mIs24HourFormat) {
                    this.mHour = String.format(Locale.US, "%02d", Integer.valueOf(this.mCalendar.get(11)));
                    this.mAmpm = null;
                } else {
                    this.mHour = String.format(Locale.US, "%d", Integer.valueOf(this.mCalendar.get(10)));
                    this.mAmpm = (String) DateFormat.format(AM_PM_FORMAT, this.mCalendar);
                }
            } catch (Exception e) {
                KgdLogUtil.trace(TAG, "fail to parse time while global theme enable", e);
            }
        } else {
            this.mMinutes = (String) DateFormat.format(MINUTE_FORMAT, this.mCalendar);
            if (this.mIs24HourFormat) {
                this.mHour = (String) DateFormat.format(HOUR_FORMAT_24, this.mCalendar);
                try {
                    this.mHour = String.format("%02d", Integer.valueOf(Integer.parseInt(this.mHour)));
                } catch (Exception e2) {
                    KgdLogUtil.trace(TAG, "fail to parse hour string to int, mHour = " + this.mHour, e2);
                }
                this.mAmpm = null;
            } else {
                this.mHour = (String) DateFormat.format(HOUR_FORMAT_12, this.mCalendar);
                this.mAmpm = (String) DateFormat.format(AM_PM_FORMAT, this.mCalendar);
            }
        }
        int i = this.mClockMode;
        if (i == 0) {
            this.mTimeHour.setCompoundDrawables(null, null, null, null);
            this.mTimeMinute.setCompoundDrawables(null, null, null, null);
            this.mTimeHour.setText(this.mHour);
            this.mTimeMinute.setText(this.mMinutes);
        } else if (i == 1) {
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTimeHour, this.mHour);
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTimeMinute, this.mMinutes);
        }
        this.mTimeAmPm.setText(this.mAmpm);
        KgdLogUtil.normal(TAG, "updateTime,  24hfmt=" + this.mIs24HourFormat + ", h=" + this.mHour + ", m=" + this.mMinutes);
    }

    private void updateDate() {
        WeatherInfoParseHelper.TimeInfo localTimeInfo = WeatherInfoParseHelper.getInstance().getLocalTimeInfo(this.mContext);
        if (localTimeInfo != null) {
            this.mDate.setText(localTimeInfo.getDateInfo());
        }
        this.mTvTraditionalCalendar.setText(LunarHelper.getInstance(this.mContext).getDateToString(System.currentTimeMillis()));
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
        this.mTimeHour.setTextColor(i);
        this.mTimeMinute.setTextColor(i);
        this.mTimeAmPm.setTextColor(i);
        this.mDate.setTextColor(i);
        this.mTvExtraContent.setTextColor(i);
        this.mTvTraditionalCalendar.setTextColor(i);
        ShadowController.setShadowLayer(this.mTimeHour, this.mTimeMinute, this.mTimeAmPm, this.mDate, this.mTvExtraContent, this.mTvTraditionalCalendar);
    }
}
