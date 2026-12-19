package com.coloros.systemui.aod.aodclock.util;

import android.content.Context;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class AodUploadStatistic {
    private static final String EVENT_AOD_CLOCK_MODE = "aod_clock_mode";
    private static final String EVENT_AOD_CLOCK_ONLY_STATIC = "aod_clock_only_static";
    private static final String EVENT_AOD_DATE_MODE_STATIC = "aod_date_mode_static";
    private static final String EVENT_AOD_ENABLE = "aod_enable";
    private static final String EVENT_AOD_ENABLE_BATTERY = "aod_enable_battery";
    private static final String EVENT_AOD_ENABLE_CLOCK_ONLY = "aod_enable_clock_only";
    private static final String EVENT_AOD_ENABLE_DATE_MODE = "aod_enable_date_mode";
    private static final String EVENT_AOD_ENABLE_IMMEDIATE = "aod_enable_immediate";
    private static final String EVENT_AOD_ENABLE_NOTIFICATION = "aod_enable_notification";
    private static final String EVENT_AOD_FORCE_DISAPPEAR_COUNT_STATIC = "aod_force_disappear_count_static";
    private static final String EVENT_AOD_FORCE_DISAPPEAR_TIME_STATIC = "aod_force_disappear_time_static";
    private static final String EVENT_AOD_MOBILE_DISPLAY_COUNT_STATIC = "aod_mobile_display_count_static";
    private static final String EVENT_AOD_SWITCH_STATIC = "aod_switch_static";
    private static final String EVENT_AOD_TIME_SETTINGS = "aod_time_settings";
    private static final String EVENT_AOD_TIME_SETTING_STATIC = "aod_time_setting_static";
    private static final String EVENT_AOD_TODAY_TOTAL_DISPLAY_TIME_STATIC = "aod_today_total_display_time_static";
    private static final String EVENT_AOD_TODAY_TOTAL_HIDE_TIME_STATIC = "aod_today_total_hide_time_static";
    private static final String EVENT_AOD_USER_SET_TIME = "aod_user_set_time";
    private static final String EVENT_AOD_USER_SET_TIME_STATIC = "aod_user_set_time_static";
    private static final String EVENT_CURVED_DISPLAY_NOTIFICATION_SWITCH = "curved_display_notification_switch";
    public static final String STATUS_OFF = "OFF";
    public static final String STATUS_ON = "ON";

    public static void uploadAodStatic(Context context) {
        uploadAodSwitchStatic(context);
        uploadAodUserSetTimeStatic(context);
        uploadAodTimeSettingsStatic(context);
        uploadAodClockOnlyStatic(context);
        uploadAodDateModeStatic(context);
        if (AodFeatureOptions.isIsPreventedScreenBurn()) {
            if (AodData.getInstance(context).isAodEnableImmediateOpen()) {
                AodData.getInstance(context).updateAodUploadPreventData();
                uploadTodayTotalHideTimeStatic(context);
                uploadTodayTotalDisplayTimeStatic(context);
                uploadForceDisappearTimesStatic(context);
                uploadForceDisappearCountStatic(context);
                uploadMobileDisplayCountStatic(context);
            }
            AodData.getInstance(context).resetUploadData();
        }
    }

    private static void uploadAodSwitchStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_SWITCH_STATIC, MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_ENABLE_IMMEDIATE, 0) == 1 ? STATUS_ON : STATUS_OFF);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_SWITCH_STATIC, map);
    }

    private static void uploadAodUserSetTimeStatic(Context context) {
        HashMap map = new HashMap();
        boolean z = MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_USER_SET_TIME, 0) == 1;
        map.put(EVENT_AOD_USER_SET_TIME_STATIC, z ? STATUS_ON : STATUS_OFF);
        if (z) {
            uploadAodTimeSettingsStatic(context);
        }
        KeyguardStatistic.sendEventData(context, EVENT_AOD_USER_SET_TIME_STATIC, map);
    }

    private static void uploadAodTimeSettingsStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_TIME_SETTING_STATIC, CalendarUtils.getUserSetTime(MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_SET_TIME_BEGIN_HOUR, 0), MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_SET_TIME_BEGIN_MIN, 0), MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_SET_TIME_END_HOUR, 0), MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_SET_TIME_END_MIN, 0)));
        KeyguardStatistic.sendEventData(context, EVENT_AOD_TIME_SETTING_STATIC, map);
    }

    private static void uploadAodClockOnlyStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_CLOCK_ONLY_STATIC, MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_ENABLE_CLOCK_ONLY, 0) == 1 ? STATUS_ON : STATUS_OFF);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_CLOCK_ONLY_STATIC, map);
    }

    private static void uploadAodDateModeStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_DATE_MODE_STATIC, String.valueOf(MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_ENABLE_DATE_MODE, 0)));
        KeyguardStatistic.sendEventData(context, EVENT_AOD_DATE_MODE_STATIC, map);
    }

    private static void uploadTodayTotalHideTimeStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_TODAY_TOTAL_HIDE_TIME_STATIC, String.valueOf(AodData.getInstance(context).getCurrentDayTotalHideTime()));
        KeyguardStatistic.sendEventData(context, EVENT_AOD_TODAY_TOTAL_HIDE_TIME_STATIC, map);
    }

    private static void uploadTodayTotalDisplayTimeStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_TODAY_TOTAL_DISPLAY_TIME_STATIC, String.valueOf(AodData.getInstance(context).getCurrentDayTotalDisplayTime()));
        KeyguardStatistic.sendEventData(context, EVENT_AOD_TODAY_TOTAL_DISPLAY_TIME_STATIC, map);
    }

    private static void uploadForceDisappearTimesStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_FORCE_DISAPPEAR_TIME_STATIC, String.valueOf(AodData.getInstance(context).getForceDisappearTime()));
        KeyguardStatistic.sendEventData(context, EVENT_AOD_FORCE_DISAPPEAR_TIME_STATIC, map);
    }

    private static void uploadForceDisappearCountStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_FORCE_DISAPPEAR_COUNT_STATIC, String.valueOf(AodData.getInstance(context).getForceDisappearCount()));
        KeyguardStatistic.sendEventData(context, EVENT_AOD_FORCE_DISAPPEAR_COUNT_STATIC, map);
    }

    private static void uploadMobileDisplayCountStatic(Context context) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_MOBILE_DISPLAY_COUNT_STATIC, String.valueOf(AodData.getInstance(context).getMobileDisplayCount()));
        KeyguardStatistic.sendEventData(context, EVENT_AOD_MOBILE_DISPLAY_COUNT_STATIC, map);
    }

    public static void uploadAodEnable(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_ENABLE, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_ENABLE, map);
    }

    public static void uploadAodUserSetTime(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_USER_SET_TIME, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_USER_SET_TIME, map);
    }

    public static void uploadAodEnableImmediate(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_ENABLE_IMMEDIATE, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_ENABLE_IMMEDIATE, map);
    }

    public static void uploadAodEnableDateMode(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_ENABLE_DATE_MODE, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_ENABLE_DATE_MODE, map);
    }

    public static void uploadAodEnableBattery(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_ENABLE_BATTERY, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_ENABLE_BATTERY, map);
    }

    public static void uploadAodEnableNotification(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_ENABLE_NOTIFICATION, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_ENABLE_NOTIFICATION, map);
    }

    public static void uploadAodEnableClockOnly(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_ENABLE_CLOCK_ONLY, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_ENABLE_CLOCK_ONLY, map);
    }

    public static void uploadAodClockMode(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_CLOCK_MODE, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_CLOCK_MODE, map);
    }

    public static void uploadAodTimeSettings(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_AOD_TIME_SETTINGS, str);
        KeyguardStatistic.sendEventData(context, EVENT_AOD_TIME_SETTINGS, map);
    }

    public static void uploadCurvedDisplayNotificationSwitch(Context context, String str) {
        HashMap map = new HashMap();
        map.put(EVENT_CURVED_DISPLAY_NOTIFICATION_SWITCH, str);
        KeyguardStatistic.sendEventData(context, EVENT_CURVED_DISPLAY_NOTIFICATION_SWITCH, map);
    }
}
