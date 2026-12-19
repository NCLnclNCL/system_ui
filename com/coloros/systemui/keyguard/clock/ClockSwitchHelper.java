package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.settingsvalue.ClockSettingsValueProxy;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ClockSwitchHelper {
    private static final String TAG = "ClockSwitchHelper";
    private static ClockSwitchHelper sClockSwitchHelper;
    private Context mContext;
    private boolean mDualClockMainSwitchOn;
    private boolean mDualClockOnScreenLock;
    private boolean mTimeZoneSame;
    private ContentObserver mDualClockOnScreenLockObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.clock.ClockSwitchHelper.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            ClockSwitchHelper clockSwitchHelper = ClockSwitchHelper.this;
            clockSwitchHelper.mDualClockOnScreenLock = clockSwitchHelper.isDualClockOnScreenLockSwitchOn();
            KgdLogUtil.normal(ClockSwitchHelper.TAG, "mDualClockOnScreenLockObserver switch change " + ClockSwitchHelper.this.mDualClockOnScreenLock);
            ClockSwitchHelper clockSwitchHelper2 = ClockSwitchHelper.this;
            clockSwitchHelper2.mTimeZoneSame = clockSwitchHelper2.isTimeZoneSame();
            ClockSwitchHelper.this.refreshClockType(false);
        }
    };
    private ContentObserver mDualClockMainSwitchObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.clock.ClockSwitchHelper.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            ClockSwitchHelper clockSwitchHelper = ClockSwitchHelper.this;
            clockSwitchHelper.mDualClockMainSwitchOn = clockSwitchHelper.isDualClockMainSwitchOn();
            KgdLogUtil.normal(ClockSwitchHelper.TAG, "mDualClockMainSwitchObserver switch change " + ClockSwitchHelper.this.mDualClockMainSwitchOn);
            ClockSwitchHelper clockSwitchHelper2 = ClockSwitchHelper.this;
            clockSwitchHelper2.mTimeZoneSame = clockSwitchHelper2.isTimeZoneSame();
            ClockSwitchHelper.this.refreshClockType(false);
        }
    };
    private ContentObserver mResidentCityChangeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.clock.ClockSwitchHelper.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KgdLogUtil.normal(ClockSwitchHelper.TAG, "mResidentCityChangeObserver switch change");
            ClockSwitchHelper clockSwitchHelper = ClockSwitchHelper.this;
            clockSwitchHelper.mTimeZoneSame = clockSwitchHelper.isTimeZoneSame();
            ClockSwitchHelper.this.refreshClockType(false);
        }
    };
    private ContentObserver mLocatedCityChangeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.clock.ClockSwitchHelper.4
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KgdLogUtil.normal(ClockSwitchHelper.TAG, "mLocatedCityChangeObserver change");
            ClockSwitchHelper clockSwitchHelper = ClockSwitchHelper.this;
            clockSwitchHelper.mTimeZoneSame = clockSwitchHelper.isTimeZoneSame();
            ClockSwitchHelper.this.refreshClockType(false);
        }
    };

    public static synchronized ClockSwitchHelper getInstance(Context context) {
        if (sClockSwitchHelper == null) {
            sClockSwitchHelper = new ClockSwitchHelper(context.getApplicationContext());
        }
        return sClockSwitchHelper;
    }

    private ClockSwitchHelper(Context context) {
        this.mContext = context;
        this.mDualClockMainSwitchOn = ClockSettingsValueProxy.getDualClockEnable(this.mContext) == 1;
        this.mDualClockOnScreenLock = ClockSettingsValueProxy.getDualClockOnScreenLock(this.mContext) == 1;
        this.mTimeZoneSame = isTimeZoneSame();
    }

    public boolean isDualClockMainSwitchOn() {
        return ClockSettingsValueProxy.getDualClockEnable(this.mContext) == 1;
    }

    public boolean isDualClockOnScreenLockSwitchOn() {
        return ClockSettingsValueProxy.getDualClockOnScreenLock(this.mContext) == 1;
    }

    public boolean shouldShowDualClock() {
        return shouldCheckDualClock() && !this.mTimeZoneSame;
    }

    public boolean shouldCheckDualClock() {
        return this.mDualClockMainSwitchOn && this.mDualClockOnScreenLock;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTimeZoneSame() {
        WeatherInfoParseHelper.WeatherInfo residentWeatherInfo = getResidentWeatherInfo();
        WeatherInfoParseHelper.WeatherInfo locatedWeatherInfo = getLocatedWeatherInfo();
        if (residentWeatherInfo == null || locatedWeatherInfo == null) {
            return true;
        }
        String timeZone = residentWeatherInfo.getTimeZone();
        String timeZone2 = locatedWeatherInfo.getTimeZone();
        if (timeZone == null || timeZone2 == null) {
            return true;
        }
        KgdLogUtil.normal(TAG, "resident = " + residentWeatherInfo.toString() + "\nlocated = " + locatedWeatherInfo.toString());
        return timeZone.trim().equals(timeZone2.trim());
    }

    public void refreshClockType(boolean z) {
        if (z) {
            this.mDualClockMainSwitchOn = ClockSettingsValueProxy.getDualClockEnable(this.mContext) == 1;
            this.mDualClockOnScreenLock = ClockSettingsValueProxy.getDualClockOnScreenLock(this.mContext) == 1;
            this.mTimeZoneSame = isTimeZoneSame();
        }
        if (RealmeFeatureOption.isRealme()) {
            if (shouldShowDualClock()) {
                ClockSettingsValueProxy.setCustomClockFace(this.mContext, HorizontalDualClockController.class.getName());
                return;
            } else {
                ClockSettingsValueProxy.setCustomClockFace(this.mContext, HorizontalSingleClockController.class.getName());
                return;
            }
        }
        if (shouldShowDualClock()) {
            ClockSettingsValueProxy.setCustomClockFace(this.mContext, DualClockController.class.getName());
        } else {
            ClockSettingsValueProxy.setCustomClockFace(this.mContext, SingleClockController.class.getName());
        }
    }

    public void startObserver() {
        Context context = this.mContext;
        if (context != null) {
            MultiUserContentHelper.registerForUserSwitch(context, MultiUserContentHelper.getSecureUri(ClockSettingsValueProxy.ENABLE_DUAL_CLOCK_SWITCH), false, this.mDualClockMainSwitchObserver, -2);
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(ClockSettingsValueProxy.ENABLE_DUAL_CLOCK_SCREEN_CLOCK_SWITCH), false, this.mDualClockOnScreenLockObserver, -2);
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(ClockSettingsValueProxy.OPPO_WEATHER_INFO), false, this.mLocatedCityChangeObserver, -2);
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(ClockSettingsValueProxy.OPPO_WEATHER_INFO_RESIDENT), false, this.mResidentCityChangeObserver, -2);
            KgdLogUtil.normal(TAG, "startObserver success");
        }
    }

    public void stopObserver() {
        Context context = this.mContext;
        if (context != null) {
            MultiUserContentHelper.unregister(context, this.mDualClockMainSwitchObserver);
            MultiUserContentHelper.unregister(this.mContext, this.mDualClockOnScreenLockObserver);
            MultiUserContentHelper.unregister(this.mContext, this.mLocatedCityChangeObserver);
            MultiUserContentHelper.unregister(this.mContext, this.mResidentCityChangeObserver);
            KgdLogUtil.normal(TAG, "stopObserver success");
        }
    }

    public WeatherInfoParseHelper.WeatherInfo getResidentWeatherInfo() {
        String residentWeatherInfo = ClockSettingsValueProxy.getResidentWeatherInfo(this.mContext);
        if (residentWeatherInfo == null) {
            KgdLogUtil.normal(TAG, "getResidentWeatherInfo  query  result = null");
            return null;
        }
        WeatherInfoParseHelper.WeatherInfo weatherInfo = WeatherInfoParseHelper.getInstance().parseWeatherInfo(residentWeatherInfo);
        KgdLogUtil.normal(TAG, "getResidentWeatherInfo  = " + weatherInfo + ", result = " + residentWeatherInfo);
        return weatherInfo;
    }

    public WeatherInfoParseHelper.WeatherInfo getLocatedWeatherInfo() {
        String locatedWeatherInfo = ClockSettingsValueProxy.getLocatedWeatherInfo(this.mContext);
        if (locatedWeatherInfo == null) {
            KgdLogUtil.normal(TAG, "getLocatedWeatherInfo  query  result = null");
            return null;
        }
        WeatherInfoParseHelper.WeatherInfo weatherInfo = WeatherInfoParseHelper.getInstance().parseWeatherInfo(locatedWeatherInfo);
        KgdLogUtil.normal(TAG, "getLocatedWeatherInfo  = " + weatherInfo + ", result = " + locatedWeatherInfo);
        return weatherInfo;
    }
}
