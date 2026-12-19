package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.LocaleList;
import android.util.AttributeSet;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.ShadowController;

/* JADX INFO: loaded from: classes2.dex */
public class HorizontalDualClockView extends RelativeLayout {
    private static final int CLOCK_MODE_IMG = 1;
    private static final int CLOCK_MODE_TEXT = 0;
    private static final String SYMBOL_DIRECTION = " \u200e";
    private static final String TAG = "HorizontalDualClockView";
    private static final String TEXT_FONT = "OPPOSANS_Number_Regular.ttf";
    private int mClockMode;
    private int mLastFont;
    private String mLastLocale;
    private TextView mTvDualExtraContent;
    private TextView mTvHorizontalLocateClockHour;
    private TextView mTvHorizontalLocateClockMinute;
    private TextView mTvHorizontalLocateClockPoint;
    private TextView mTvHorizontalResidentClockHour;
    private TextView mTvHorizontalResidentClockMinute;
    private TextView mTvHorizontalResidentClockPoint;
    private TextView mTvLocateCity;
    private TextView mTvLocateDate;
    private TextView mTvLocateWeather;
    private TextView mTvResidentCity;
    private TextView mTvResidentDate;
    private TextView mTvresidentWeather;

    public HorizontalDualClockView(Context context) {
        this(context, null);
    }

    public HorizontalDualClockView(Context context, AttributeSet attributeSet) {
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
        initView();
    }

    private void initView() {
        this.mTvHorizontalLocateClockHour = (TextView) findViewById(R.id.tv_horizontal_locate_clock_hour);
        this.mTvHorizontalLocateClockPoint = (TextView) findViewById(R.id.tv_horizontal_locate_clock_point);
        this.mTvHorizontalLocateClockMinute = (TextView) findViewById(R.id.tv_horizontal_locate_clock_minute);
        this.mTvLocateCity = (TextView) findViewById(R.id.tv_locate_city);
        this.mTvLocateDate = (TextView) findViewById(R.id.tv_locate_date);
        this.mTvLocateWeather = (TextView) findViewById(R.id.tv_locate_weather);
        this.mTvHorizontalResidentClockHour = (TextView) findViewById(R.id.tv_horizontal_resident_clock_hour);
        this.mTvHorizontalResidentClockPoint = (TextView) findViewById(R.id.tv_horizontal_resident_clock_point);
        this.mTvHorizontalResidentClockMinute = (TextView) findViewById(R.id.tv_horizontal_resident_clock_minute);
        this.mTvResidentCity = (TextView) findViewById(R.id.tv_resident_city);
        this.mTvResidentDate = (TextView) findViewById(R.id.tv_resident_date);
        this.mTvresidentWeather = (TextView) findViewById(R.id.tv_resident_weather);
        this.mTvDualExtraContent = (TextView) findViewById(R.id.tv_dual_extra_content);
        try {
            Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.mContext.getAssets(), TEXT_FONT);
            if (typefaceCreateFromAsset != null) {
                this.mTvHorizontalLocateClockHour.setTypeface(typefaceCreateFromAsset);
                this.mTvHorizontalLocateClockPoint.setTypeface(typefaceCreateFromAsset);
                this.mTvHorizontalLocateClockMinute.setTypeface(typefaceCreateFromAsset);
                this.mTvHorizontalResidentClockHour.setTypeface(typefaceCreateFromAsset);
                this.mTvHorizontalResidentClockPoint.setTypeface(typefaceCreateFromAsset);
                this.mTvHorizontalResidentClockMinute.setTypeface(typefaceCreateFromAsset);
            }
        } catch (Exception e) {
            KgdLogUtil.trace(TAG, "can't find the typeface:OPPOSANS_Number_Regular.ttf,", e);
        }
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
            this.mTvLocateCity.setTypeface(sansMediumFont);
            this.mTvLocateDate.setTypeface(sansMediumFont);
            this.mTvResidentCity.setTypeface(sansMediumFont);
            this.mTvResidentDate.setTypeface(sansMediumFont);
            z = true;
        } else {
            z = false;
        }
        if (!languageTags.equals(this.mLastLocale)) {
            this.mLastLocale = languageTags;
            z = true;
        }
        if (z) {
            refresh();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateLocateTime();
        updateResidentTime();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    public void refresh() {
        KgdLogUtil.normal(TAG, "refresh date and time");
        updateLocateTime();
        updateResidentTime();
    }

    public void setTextColor(int i) {
        this.mTvHorizontalLocateClockHour.setTextColor(i);
        this.mTvHorizontalLocateClockPoint.setTextColor(i);
        this.mTvHorizontalLocateClockMinute.setTextColor(i);
        this.mTvLocateCity.setTextColor(i);
        this.mTvLocateDate.setTextColor(i);
        this.mTvLocateWeather.setTextColor(i);
        this.mTvHorizontalResidentClockHour.setTextColor(i);
        this.mTvHorizontalResidentClockPoint.setTextColor(i);
        this.mTvHorizontalResidentClockMinute.setTextColor(i);
        this.mTvResidentCity.setTextColor(i);
        this.mTvResidentDate.setTextColor(i);
        this.mTvresidentWeather.setTextColor(i);
        this.mTvDualExtraContent.setTextColor(i);
        ShadowController.setShadowLayer(this.mTvHorizontalLocateClockHour, this.mTvHorizontalLocateClockPoint, this.mTvHorizontalLocateClockMinute, this.mTvLocateCity, this.mTvLocateDate, this.mTvLocateWeather, this.mTvHorizontalResidentClockHour, this.mTvHorizontalResidentClockPoint, this.mTvHorizontalResidentClockMinute, this.mTvResidentCity, this.mTvResidentDate, this.mTvresidentWeather, this.mTvDualExtraContent);
    }

    private void updateLocateTime() {
        WeatherInfoParseHelper.WeatherInfo locatedWeatherInfo = ClockSwitchHelper.getInstance(this.mContext).getLocatedWeatherInfo();
        WeatherInfoParseHelper.TimeInfo localTimeInfo = WeatherInfoParseHelper.getInstance().getLocalTimeInfo(this.mContext);
        if (locatedWeatherInfo == null || localTimeInfo == null) {
            return;
        }
        this.mTvLocateCity.setText(locatedWeatherInfo.getLocalCityName());
        int i = this.mClockMode;
        if (i == 0) {
            this.mTvHorizontalLocateClockHour.setCompoundDrawables(null, null, null, null);
            this.mTvHorizontalLocateClockPoint.setBackground(null);
            this.mTvHorizontalLocateClockMinute.setCompoundDrawables(null, null, null, null);
            this.mTvHorizontalLocateClockHour.setText(localTimeInfo.getHour());
            this.mTvHorizontalLocateClockPoint.setText(this.mContext.getApplicationContext().getResources().getText(R.string.keyguard_time_point));
            this.mTvHorizontalLocateClockMinute.setText(localTimeInfo.getMinute());
        } else if (i == 1) {
            ImageClockHelper.getInstance(this.mContext).setNumHeight(this.mContext.getResources().getDimension(R.dimen.horizontal_dual_time_text_height));
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTvHorizontalLocateClockHour, localTimeInfo.getHour());
            ImageClockHelper.getInstance(this.mContext).setTextPoint(this.mTvHorizontalLocateClockPoint);
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTvHorizontalLocateClockMinute, localTimeInfo.getMinute());
        }
        this.mTvLocateDate.setText(localTimeInfo.getDateInfo());
        this.mTvLocateWeather.setText(locatedWeatherInfo.getWeather() + SYMBOL_DIRECTION + locatedWeatherInfo.getDegree() + locatedWeatherInfo.getUnit() + SYMBOL_DIRECTION);
    }

    private void updateResidentTime() {
        WeatherInfoParseHelper.TimeInfo residentTimeInfo;
        WeatherInfoParseHelper.WeatherInfo residentWeatherInfo = ClockSwitchHelper.getInstance(this.mContext).getResidentWeatherInfo();
        if (residentWeatherInfo == null || (residentTimeInfo = WeatherInfoParseHelper.getInstance().getResidentTimeInfo(this.mContext, residentWeatherInfo.getTimeZone())) == null) {
            return;
        }
        this.mTvResidentCity.setText(residentWeatherInfo.getLocalCityName());
        int i = this.mClockMode;
        if (i == 0) {
            this.mTvHorizontalResidentClockHour.setCompoundDrawables(null, null, null, null);
            this.mTvHorizontalResidentClockPoint.setBackground(null);
            this.mTvHorizontalResidentClockMinute.setCompoundDrawables(null, null, null, null);
            this.mTvHorizontalResidentClockHour.setText(residentTimeInfo.getHour());
            this.mTvHorizontalResidentClockPoint.setText(this.mContext.getApplicationContext().getResources().getText(R.string.keyguard_time_point));
            this.mTvHorizontalResidentClockMinute.setText(residentTimeInfo.getMinute());
        } else if (i == 1) {
            ImageClockHelper.getInstance(this.mContext).setNumHeight(this.mContext.getResources().getDimension(R.dimen.horizontal_dual_time_text_height));
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTvHorizontalResidentClockHour, residentTimeInfo.getHour());
            ImageClockHelper.getInstance(this.mContext).setTextPoint(this.mTvHorizontalResidentClockPoint);
            ImageClockHelper.getInstance(this.mContext).setTextImg(this.mTvHorizontalResidentClockMinute, residentTimeInfo.getMinute());
        }
        this.mTvResidentDate.setText(residentTimeInfo.getDateInfo());
        this.mTvresidentWeather.setText(residentWeatherInfo.getWeather() + SYMBOL_DIRECTION + residentWeatherInfo.getDegree() + residentWeatherInfo.getUnit() + SYMBOL_DIRECTION);
    }
}
