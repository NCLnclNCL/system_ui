package com.coloros.systemui.qs.widget;

import android.content.ContentResolver;
import android.content.Context;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Handler;
import android.text.TextUtils;
import android.util.AttributeSet;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import com.android.systemui.R;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.ColorPrefs;
import com.coloros.systemui.common.helper.ColorConfigurationHelper;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.SuperPowerSaveHelper;
import com.oppo.servicesdk.WeatherRequest;
import com.oppo.weatherservicesdk.BaseCallBack;
import com.oppo.weatherservicesdk.Utils.WeatherServiceVersionUtils;
import com.oppo.weatherservicesdk.model.SecureSettingsData;
import com.oppo.weatherservicesdk.service.WeatherBaseDataTask;
import com.oppo.weatherservicesdk.service.WeatherServiceManager;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSWeather extends AppCompatTextView implements ColorConfigurationHelper.OnConfigChangeListener {
    private static final String COLOROS_NEW_LOCAL_CITY_INFO_URI = "content://com.coloros.weather.service.provider.data/attent_city";
    private static final String COLOROS_NEW_WEATHER_INFO_URI = "content://com.coloros.weather.service.provider.data/oppo_weather_info";
    private static final String METHOD_GET_LOCATION_CITY_WEATHER_INFO = "getLocationSecureSettingsData";
    private static final long REQUEST_DELAY_MILLS = 100;
    private static final String TAG = "ColorQSWeather";
    private ContentResolver mContentResolver;
    private Handler mHandler;
    private ContentObserver mNewWeatherInfoObserver;
    private Runnable mRequestRunnable;
    private WeatherBaseDataTask mWeatherBaseDataTask;
    private ContentObserver mWeatherCityInfoObserver;

    public ColorQSWeather(Context context) {
        this(context, null);
    }

    public ColorQSWeather(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorQSWeather(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mHandler = new Handler();
        this.mRequestRunnable = new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$8P7iTPnnmrU7MaTDw3eZD1Qdj28
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.requestNewLocalWeatherInfo();
            }
        };
        this.mContentResolver = context.getContentResolver();
        setTypeface(Util.getCommonColorFont());
        if (!ColorOSFeatureOption.isScreenStickingSupport() || ColorDarkModeUtil.isNightMode(this.mContext)) {
            return;
        }
        setTextColor(StatusBarUtils.getDefaultColorWithAlpha(getResources().getColor(R.color.quick_settings_normal_text_color, null)));
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ColorConfigurationHelper.INSTANCE.getInstance().addListener(this);
    }

    @Override // android.view.View
    public void onDetachedFromWindow() {
        unregisterWeatherCityObserver();
        unregisterWeatherObserver();
        WeatherBaseDataTask weatherBaseDataTask = this.mWeatherBaseDataTask;
        if (weatherBaseDataTask != null) {
            weatherBaseDataTask.unRegisterConnectCallback();
        }
        ColorConfigurationHelper.INSTANCE.getInstance().removeListener(this);
        super.onDetachedFromWindow();
    }

    public void setListening(boolean z) {
        if (!z || SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel()) {
            return;
        }
        requestNewLocalWeatherInfo();
        registerWeatherObserver();
        registerWeatherCityObserver();
    }

    private void registerWeatherCityObserver() {
        if (WeatherServiceVersionUtils.isCommonWeatherServiceExist(this.mContext)) {
            if (this.mWeatherCityInfoObserver == null) {
                this.mWeatherCityInfoObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.widget.ColorQSWeather.1
                    @Override // android.database.ContentObserver
                    public void onChange(boolean z) {
                        super.onChange(z);
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSWeather.TAG, "onChange, city info Change ");
                        ColorQSWeather.this.mHandler.removeCallbacks(ColorQSWeather.this.mRequestRunnable);
                        ColorQSWeather.this.mHandler.postDelayed(ColorQSWeather.this.mRequestRunnable, 100L);
                    }
                };
            }
            this.mContentResolver.registerContentObserver(Uri.parse(COLOROS_NEW_LOCAL_CITY_INFO_URI), false, this.mWeatherCityInfoObserver);
        }
    }

    private void registerWeatherObserver() {
        if (WeatherServiceVersionUtils.isCommonWeatherServiceExist(this.mContext)) {
            if (this.mNewWeatherInfoObserver == null) {
                this.mNewWeatherInfoObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.widget.ColorQSWeather.2
                    @Override // android.database.ContentObserver
                    public void onChange(boolean z) {
                        super.onChange(z);
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSWeather.TAG, "onChange, weather info data changed");
                        ColorQSWeather.this.mHandler.removeCallbacks(ColorQSWeather.this.mRequestRunnable);
                        ColorQSWeather.this.mHandler.postDelayed(ColorQSWeather.this.mRequestRunnable, 100L);
                    }
                };
            }
            this.mContentResolver.registerContentObserver(Uri.parse(COLOROS_NEW_WEATHER_INFO_URI), false, this.mNewWeatherInfoObserver);
        }
    }

    private void unregisterWeatherObserver() {
        ContentObserver contentObserver = this.mNewWeatherInfoObserver;
        if (contentObserver != null) {
            this.mContentResolver.unregisterContentObserver(contentObserver);
            this.mNewWeatherInfoObserver = null;
        }
    }

    private void unregisterWeatherCityObserver() {
        ContentObserver contentObserver = this.mWeatherCityInfoObserver;
        if (contentObserver != null) {
            this.mContentResolver.unregisterContentObserver(contentObserver);
            this.mWeatherCityInfoObserver = null;
        }
    }

    public void requestNewLocalWeatherInfo() {
        try {
            if (this.mWeatherBaseDataTask == null) {
                this.mWeatherBaseDataTask = new WeatherBaseDataTask(SecureSettingsData.class, this.mContext, new WeatherRequest().setRequestID(String.valueOf(System.currentTimeMillis())).setCallMethodName(METHOD_GET_LOCATION_CITY_WEATHER_INFO).setPackageName(this.mContext.getPackageName()).setParams(null), (BaseCallBack) new AnonymousClass3());
            }
            this.mWeatherBaseDataTask.startServiceRequest();
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "requestNewLocalWeatherInfo error");
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.qs.widget.ColorQSWeather$3, reason: invalid class name */
    class AnonymousClass3 implements BaseCallBack<SecureSettingsData> {
        AnonymousClass3() {
        }

        @Override // com.oppo.weatherservicesdk.BaseCallBack
        public void onSuccess(SecureSettingsData secureSettingsData) {
            final String str;
            if (secureSettingsData != null) {
                try {
                    int layoutDirection = ColorQSWeather.this.getLayoutDirection();
                    long j = TextUtils.isEmpty(secureSettingsData.temp) ? 0L : Long.parseLong(secureSettingsData.temp);
                    if (TextUtils.isEmpty(secureSettingsData.weatherDesc)) {
                        secureSettingsData.weatherDesc = "";
                    }
                    if (layoutDirection == 1) {
                        str = secureSettingsData.cityNameLocal + " " + secureSettingsData.weatherDesc + " " + secureSettingsData.tempUnit + StatusBarUtils.convertNumberToLocal(j);
                    } else {
                        str = secureSettingsData.cityNameLocal + " " + secureSettingsData.weatherDesc + " " + StatusBarUtils.convertNumberToLocal(j) + secureSettingsData.tempUnit;
                    }
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSWeather.TAG, "onSuccess weatherInfo = " + str);
                    if (!TextUtils.isEmpty(secureSettingsData.cityNameLocal) && !TextUtils.isEmpty(secureSettingsData.weatherDesc) && !TextUtils.isEmpty(secureSettingsData.temp) && !TextUtils.isEmpty(secureSettingsData.tempUnit)) {
                        if (!ColorQSWeather.this.isNetworkConnected()) {
                            final String string = ColorPrefs.getString(ColorQSWeather.this.mContext, ColorPrefs.Key.WEATHER_INFO, "");
                            ColorQSWeather.this.post(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSWeather$3$tX25Fofu2gzXeCq-RJ-Q-c-an0w
                                @Override // java.lang.Runnable
                                public final void run() {
                                    this.f$0.lambda$onSuccess$1$ColorQSWeather$3(string);
                                }
                            });
                        } else {
                            ColorQSWeather.this.post(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSWeather$3$pbrItOr53i3N6k3z6virgJgJUMI
                                @Override // java.lang.Runnable
                                public final void run() {
                                    this.f$0.lambda$onSuccess$0$ColorQSWeather$3(str);
                                }
                            });
                            ColorPrefs.putString(ColorQSWeather.this.mContext, ColorPrefs.Key.WEATHER_INFO, str);
                        }
                    }
                } catch (Exception unused) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSWeather.TAG, "requestNewLocalWeatherInfo, onWeatherInfoChanged error");
                }
            } else {
                ColorQSWeather.this.post(new Runnable() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSWeather$3$lVUuHYBucFvPoJFHEsBwkVX3oTc
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onSuccess$2$ColorQSWeather$3();
                    }
                });
            }
            WeatherServiceManager.getInstance().unregisterCallback(ColorQSWeather.this.mWeatherBaseDataTask);
        }

        public /* synthetic */ void lambda$onSuccess$0$ColorQSWeather$3(String str) {
            ColorQSWeather.this.setText(str);
        }

        public /* synthetic */ void lambda$onSuccess$1$ColorQSWeather$3(String str) {
            ColorQSWeather.this.setText(str);
        }

        public /* synthetic */ void lambda$onSuccess$2$ColorQSWeather$3() {
            ColorQSWeather.this.setText((CharSequence) null);
        }

        @Override // com.oppo.weatherservicesdk.BaseCallBack
        public void onFail(String str) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSWeather.TAG, "onFail " + str);
            WeatherServiceManager.getInstance().unregisterCallback(ColorQSWeather.this.mWeatherBaseDataTask);
        }
    }

    @Override // com.coloros.systemui.common.helper.ColorConfigurationHelper.OnConfigChangeListener
    public void onConfigChanged(@NonNull Configuration configuration, @NonNull ColorConfigurationHelper.ConfigChangeResult configChangeResult) {
        if (configChangeResult.getIsFlipFontChanged()) {
            setTypeface(Util.getCommonColorFont());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isNetworkConnected() {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) this.mContext.getSystemService("connectivity")).getActiveNetworkInfo();
        boolean z = activeNetworkInfo != null && activeNetworkInfo.isConnected();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isNetworkConnected = " + z);
        return z;
    }
}
