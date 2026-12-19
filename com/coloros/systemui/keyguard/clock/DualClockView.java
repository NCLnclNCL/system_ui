package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.LocaleList;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.ShadowController;

/* JADX INFO: loaded from: classes2.dex */
public class DualClockView extends RelativeLayout {
    private static final int CLOCK_MODE_IMG = 1;
    private static final int CLOCK_MODE_TEXT = 0;
    private static final String TAG = "DualClockView";
    private TextView mChargingView;
    private int mClockMode;
    private int mLastFont;
    private String mLastLocale;
    private TextView mLocatedCity;
    private TextView mLocatedDate;
    private TextView mLocatedTimeAmpm;
    private TextView mLocatedTimeHour;
    private WeatherInfoParseHelper.TimeInfo mLocatedTimeInfo;
    private TextView mLocatedTimeMinute;
    private WeatherInfoParseHelper.WeatherInfo mLocatedWeatherInfo;
    private TextView mResidentCity;
    private TextView mResidentDate;
    private TextView mResidentTimeAmpm;
    private TextView mResidentTimeHour;
    private WeatherInfoParseHelper.TimeInfo mResidentTimeInfo;
    private TextView mResidentTimeMinute;
    private WeatherInfoParseHelper.WeatherInfo mResidentWeatherInfo;
    private final StatusBarStateController.StateListener mStateListener;
    private StatusBarStateController mStatusBarStateController;

    public DualClockView(Context context) {
        this(context, null);
    }

    public DualClockView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mClockMode = 0;
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.coloros.systemui.keyguard.clock.DualClockView.1
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i) {
                if (i == 1) {
                    try {
                        int[] locationOnScreen = DualClockView.this.getLocationOnScreen();
                        KgdLogUtil.normal(DualClockView.TAG, "visibility=" + DualClockView.this.getVisibility() + " color=" + Integer.toHexString(DualClockView.this.mLocatedTimeHour.getCurrentTextColor()) + " alpha=" + DualClockView.this.getAlpha() + " width=" + DualClockView.this.getMeasuredWidth() + " height=" + DualClockView.this.getMeasuredHeight() + " x=" + locationOnScreen[0] + " y=" + locationOnScreen[1] + " translationX=" + DualClockView.this.getTranslationX() + " translationY=" + DualClockView.this.getTranslationY());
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
        initView();
    }

    private void initView() {
        this.mResidentCity = (TextView) findViewById(R.id.dual_clock_resident_city);
        this.mResidentTimeHour = (TextView) findViewById(R.id.dual_clock_resident_time_hour_txt);
        this.mResidentTimeMinute = (TextView) findViewById(R.id.dual_clock_resident_time_minutes_txt);
        this.mResidentTimeAmpm = (TextView) findViewById(R.id.dual_clock_resident_time_ampm_txt);
        this.mResidentDate = (TextView) findViewById(R.id.dual_date_resident);
        this.mLocatedCity = (TextView) findViewById(R.id.dual_clock_located_city);
        this.mLocatedTimeHour = (TextView) findViewById(R.id.dual_clock_located_time_hour_txt);
        this.mLocatedTimeMinute = (TextView) findViewById(R.id.dual_clock_located_time_minutes_txt);
        this.mLocatedTimeAmpm = (TextView) findViewById(R.id.dual_clock_located_time_ampm_txt);
        this.mLocatedDate = (TextView) findViewById(R.id.dual_date_located);
        this.mChargingView = (TextView) findViewById(R.id.dual_clock_charging);
        try {
            Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.mContext.getAssets(), "OPPOSANS_Number_Regular.ttf");
            if (typefaceCreateFromAsset != null) {
                this.mResidentTimeHour.setTypeface(typefaceCreateFromAsset);
                this.mResidentTimeMinute.setTypeface(typefaceCreateFromAsset);
                this.mLocatedTimeHour.setTypeface(typefaceCreateFromAsset);
                this.mLocatedTimeMinute.setTypeface(typefaceCreateFromAsset);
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
            this.mResidentCity.setTypeface(sansMediumFont);
            this.mResidentTimeAmpm.setTypeface(sansMediumFont);
            this.mResidentDate.setTypeface(sansMediumFont);
            this.mLocatedCity.setTypeface(sansMediumFont);
            this.mLocatedTimeAmpm.setTypeface(sansMediumFont);
            this.mLocatedDate.setTypeface(sansMediumFont);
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
        updateLocatedTime();
        updateResidentTime();
        this.mStatusBarStateController.addCallback(this.mStateListener);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mStatusBarStateController.removeCallback(this.mStateListener);
    }

    public void refresh() {
        KgdLogUtil.normal(TAG, "refresh date and time");
        updateLocatedTime();
        updateResidentTime();
    }

    public void setTextColor(int i) {
        this.mResidentCity.setTextColor(i);
        this.mResidentTimeHour.setTextColor(i);
        this.mResidentTimeMinute.setTextColor(i);
        this.mResidentTimeAmpm.setTextColor(i);
        this.mResidentDate.setTextColor(i);
        this.mLocatedCity.setTextColor(i);
        this.mLocatedTimeHour.setTextColor(i);
        this.mLocatedTimeMinute.setTextColor(i);
        this.mLocatedTimeAmpm.setTextColor(i);
        this.mLocatedDate.setTextColor(i);
        this.mChargingView.setTextColor(i);
        ShadowController.setShadowLayer(this.mResidentCity, this.mResidentTimeHour, this.mResidentTimeMinute, this.mResidentTimeAmpm, this.mResidentDate, this.mLocatedCity, this.mLocatedTimeHour, this.mLocatedTimeMinute, this.mLocatedTimeAmpm, this.mLocatedDate, this.mChargingView);
    }

    private void updateResidentTime() {
        this.mResidentWeatherInfo = ClockSwitchHelper.getInstance(this.mContext).getResidentWeatherInfo();
        if (this.mResidentWeatherInfo == null) {
            return;
        }
        this.mResidentTimeInfo = WeatherInfoParseHelper.getInstance().getResidentTimeInfo(this.mContext, this.mResidentWeatherInfo.getTimeZone());
        if (this.mResidentTimeInfo == null) {
            return;
        }
        boolean zIs24HoursFormat = is24HoursFormat();
        this.mResidentCity.setText(this.mResidentWeatherInfo.getLocalCityName());
        if (zIs24HoursFormat) {
            this.mResidentTimeAmpm.setText((CharSequence) null);
        } else {
            this.mResidentTimeAmpm.setText(this.mResidentTimeInfo.getAmpm());
        }
        int i = this.mClockMode;
        if (i == 0) {
            this.mResidentTimeHour.setCompoundDrawables(null, null, null, null);
            this.mResidentTimeMinute.setCompoundDrawables(null, null, null, null);
            this.mResidentTimeHour.setText(this.mResidentTimeInfo.getHour());
            this.mResidentTimeMinute.setText(this.mResidentTimeInfo.getMinute());
        } else if (i == 1) {
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mResidentTimeHour, this.mResidentTimeInfo.getHour());
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mResidentTimeMinute, this.mResidentTimeInfo.getMinute());
        }
        this.mResidentDate.setText(this.mResidentTimeInfo.getDateInfo());
        KgdLogUtil.normal(TAG, "updateResidentTime, 24hfmt=" + zIs24HoursFormat + ", str=" + this.mResidentTimeInfo.getShortTime());
    }

    private void updateLocatedTime() {
        this.mLocatedWeatherInfo = ClockSwitchHelper.getInstance(this.mContext).getLocatedWeatherInfo();
        this.mLocatedTimeInfo = WeatherInfoParseHelper.getInstance().getLocalTimeInfo(this.mContext);
        if (this.mLocatedWeatherInfo == null || this.mLocatedTimeInfo == null) {
            return;
        }
        boolean zIs24HoursFormat = is24HoursFormat();
        this.mLocatedCity.setText(this.mLocatedWeatherInfo.getLocalCityName());
        if (zIs24HoursFormat) {
            this.mLocatedTimeAmpm.setText((CharSequence) null);
        } else {
            this.mLocatedTimeAmpm.setText(this.mLocatedTimeInfo.getAmpm());
        }
        int i = this.mClockMode;
        if (i == 0) {
            this.mLocatedTimeHour.setCompoundDrawables(null, null, null, null);
            this.mLocatedTimeMinute.setCompoundDrawables(null, null, null, null);
            this.mLocatedTimeHour.setText(this.mLocatedTimeInfo.getHour());
            this.mLocatedTimeMinute.setText(this.mLocatedTimeInfo.getMinute());
        } else if (i == 1) {
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mLocatedTimeHour, this.mLocatedTimeInfo.getHour());
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mLocatedTimeMinute, this.mLocatedTimeInfo.getMinute());
        }
        this.mLocatedDate.setText(this.mLocatedTimeInfo.getDateInfo());
        KgdLogUtil.normal(TAG, "updateLocatedTime, 24hfmt=" + zIs24HoursFormat + ", str=" + this.mLocatedTimeInfo.getShortTime());
    }

    private boolean is24HoursFormat() {
        return DateFormat.is24HourFormat(this.mContext, -2);
    }
}
