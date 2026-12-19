package com.coloros.systemui.keyguard.statistic;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.oppo.statistics.NearMeStatistics;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardStatistic {
    public static final String CODE_FINGERPRINT_WAKEUP_ONSCREEN_FP = "2";
    public static final String CODE_FINGERPRINT_WAKEUP_TOUCH_FP = "1";
    public static final String CODE_KEYGUARD_FINGERPRINT_WAKEUP = "fingerprint_unlock_wakeup";
    public static final String CODE_KEYGUARD_LOCK_WALLPAPER_STATE = "lock_wallpaper";
    public static final String CODE_KEYGUARD_LOCK_WALLPAPER_STATE_SET = "0";
    public static final String CODE_KEYGUARD_LOCK_WALLPAPER_STATE_UN_SET = "1";
    public static final String CODE_KEYGUARD_PIC_TYPE = "pictype";
    public static final String CODE_KEYGUARD_SCREEN_STATE_COLOR_KEYGUARD = "2";
    public static final String CODE_KEYGUARD_SCREEN_STATE_OTHER = "3";
    public static final String CODE_KEYGUARD_SCREEN_STATE_PICTORIAL = "0";
    public static final String CODE_KEYGUARD_SCREEN_STATE_TYPE = "type";
    public static final String CODE_KEYGUARD_SCREEN_STATE_WALLPAPER = "1";
    public static final String CODE_KEYGUARD_SWITCH_MAGAZINE = "switch_magazine";
    public static final String CODE_KEYGUARD_SWITCH_MAGAZINE_CLOSE = "0";
    public static final String CODE_KEYGUARD_SWITCH_MAGAZINE_OPEN = "1";
    public static final String CODE_PICTORIAL_IMAGE_GROUP_ID = "group_id";
    public static final String CODE_PICTORIAL_IMAGE_ID = "id";
    public static final String CODE_PICTORIAL_SEND_TIME = "time";
    private static final boolean DEBUG_DATA_COLLECTION = false;
    public static final String EVENT_CHECK_FP_ATTEMPT_LOCKOUT = "check_fp_attempt_lockout";
    public static final String EVENT_CHECK_FP_IN_SECURITY_VIEW = "check_fp_in_security_view";
    public static final String EVENT_CHECK_INPUTED_PWD_IN_SECURITY_VIEW = "check_inputed_pwd_in_security_view";
    public static final String EVENT_COMBINE_UNLOCK = "combine_unlock";
    public static final String EVENT_COUNTS_CAMERA_UNLOCK = "counts_camera_unlock";
    public static final String EVENT_COUNTS_CLICK_ENTER_SLIDE_PAGE = "counts_click_enter_slide_page";
    public static final String EVENT_COUNTS_CLICK_LOCK = "counts_click_lock";
    public static final String EVENT_COUNTS_PULL_DOWN_LOCK = "counts_pull_down_lock";
    public static final String EVENT_COUNTS_SLIDE_ENTER_SLIDE_PAGE = "counts_slide_enter_slide_page";
    public static final String EVENT_EMERGENCY_BUTTON_IN_SECURITY_VIEW = "emergency_button_in_security_view";
    public static final String EVENT_FACEVERIFY_UNLOCK = "faceverify_unlock";
    public static final String EVENT_FACE_FILLLIGHT = "face_filllight";
    public static final String EVENT_FINGERPRINT_THEME_STYLE = "fingerprint_theme_style";
    public static final String EVENT_FINGERPRINT_UNLOCK = "fingerprint_unlock";
    public static final String EVENT_FP_TOTAL_SCREEN_OFF_SHOW_COUNTS = "fingerprint_total_screen_off_show_counts";
    public static final String EVENT_FP_TOTAL_SCREEN_OFF_SHOW_TIME = "fingerprint_total_screen_off_show_time";
    public static final String EVENT_KEYBOARD_BACK_BUTTON_IN_SECURITY_VIEW = "keyboard_back_button_in_security_view";
    public static final String EVENT_KEYGUARD_REBOOT_STATE = "keyguard_reboot_state";
    public static final String EVENT_MOVE_TO_NORMAL_VIEW_IN_SECURITY_VIEW = "move_to_normal_view_in_security_view";
    public static final String EVENT_NEEDS_VERIFY_PWD_BEYOND_72_HOURS = "needs_verify_pwd_beyond_72_hours";
    public static final String EVENT_NEEDS_VERIFY_PWD_WHEN_REBOOTED = "needs_verify_pwd_when_rebooted";
    public static final String EVENT_PHYSICAL_BACK_BUTTON_IN_SECURITY_VIEW = "physical_back_button_in_security_view";
    public static final String EVENT_PICTORIAL_STATIC_SWITCH_OS = "static_switch_os";
    public static final String EVENT_SCREEN_SHOW = "screen_show";
    public static final String EVENT_SMARTLOCK_STATUS = "smartlock_status";
    public static final String EVENT_SMARTLOCK_UNLOCK = "smartlock_unlock";
    public static final String EVENT_UNLOCK_WITH_DEFAULT = "unlock_with_default_keyguard";
    public static final String EVENT_UNLOCK_WITH_NOT_DEFAULT = "unlock_with_not_default_keyguard";
    public static final String EVENT_VERIFY_PWD_ATTEMPT_LOCKOUT = "verify_pwd_attempt_lockout";
    public static final String EVENT_VIRTUAL_BACK_BUTTON_IN_SECURITY_VIEW = "virtual_back_button_in_security_view";
    public static final String KEY_KEYGUARD_SMARTLOCK_MODE = "smartlock_mode";
    private static final String LAST_SEND_DURABLE_COUNT_TIME = "last_send_durable_count_time";
    private static final String LOG_TAG = "20082003";
    public static final int SEND_DURABLE_INTERVAL = 10800000;
    public static final int SEND_DURABLE_INTERVAL_ONE_DAY = 86400000;
    private static final String TAG = "KeyguardStatistic";
    private static final String USER_DATA_COLLECTION_INFO = "user_data_collection_info";
    public static final HashMap<String, Integer> NEED_DURABLE_COUNT_EVENTS = new HashMap<>();
    public static final Integer FLAG_USE_DURABLE_COUNT = 1;
    public static DurableCounter sDurableCounter = null;

    static {
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_UNLOCK_WITH_DEFAULT, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_UNLOCK_WITH_NOT_DEFAULT, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_FP_TOTAL_SCREEN_OFF_SHOW_COUNTS, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_COUNTS_CAMERA_UNLOCK, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_VERIFY_PWD_ATTEMPT_LOCKOUT, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_CHECK_FP_ATTEMPT_LOCKOUT, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_PHYSICAL_BACK_BUTTON_IN_SECURITY_VIEW, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_MOVE_TO_NORMAL_VIEW_IN_SECURITY_VIEW, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_VIRTUAL_BACK_BUTTON_IN_SECURITY_VIEW, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_KEYBOARD_BACK_BUTTON_IN_SECURITY_VIEW, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_EMERGENCY_BUTTON_IN_SECURITY_VIEW, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_CHECK_FP_IN_SECURITY_VIEW, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_COUNTS_PULL_DOWN_LOCK, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_COUNTS_CLICK_LOCK, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_COUNTS_CLICK_ENTER_SLIDE_PAGE, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_COUNTS_SLIDE_ENTER_SLIDE_PAGE, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_NEEDS_VERIFY_PWD_WHEN_REBOOTED, FLAG_USE_DURABLE_COUNT);
        NEED_DURABLE_COUNT_EVENTS.put(EVENT_NEEDS_VERIFY_PWD_BEYOND_72_HOURS, FLAG_USE_DURABLE_COUNT);
    }

    private static void nearMeStatisticsCollect(Context context, String str, Map<String, String> map) {
        nearMeStatisticsCollect(context, str, map, false);
    }

    private static void nearMeStatisticsCollect(Context context, String str, Map<String, String> map, boolean z) {
        NearMeStatistics.onCommon(context, "20082003", str, map, z);
    }

    public static void sendEventData(Context context, String str) {
        sendEventData(context, str, null);
    }

    public static void sendEventData(Context context, String str, Map<String, String> map) {
        sendEventData(context, str, 1, map);
    }

    public static void sendEventData(Context context, String str, int i, Map<String, String> map) {
        if (NEED_DURABLE_COUNT_EVENTS.containsKey(str)) {
            if (sDurableCounter == null) {
                sDurableCounter = new DurableCounter(context, TAG);
            }
            sDurableCounter.count(str, i);
        } else if (context != null) {
            nearMeStatisticsCollect(context, str, map);
        } else {
            Log.e(TAG, "sendDynamicEventData error, context is null");
        }
    }

    public static void saveDurableCount() {
        DurableCounter durableCounter = sDurableCounter;
        if (durableCounter != null) {
            durableCounter.save();
        }
    }

    public static void sendDurableCountEvent(Context context) {
        DurableCounter durableCounter = sDurableCounter;
        if (durableCounter == null || context == null) {
            return;
        }
        List<String> recordsList = durableCounter.getRecordsList();
        for (int i = 0; i < recordsList.size(); i += 2) {
            int i2 = i + 1;
            if (i2 < recordsList.size()) {
                String str = recordsList.get(i);
                String str2 = recordsList.get(i2);
                if (str2 != null && KeyguardUtils.isNumeric(str2)) {
                    HashMap map = new HashMap();
                    map.put("event_count", Integer.valueOf(Integer.parseInt(str2)));
                    nearMeStatisticsCollect(context, str, map, true);
                }
            }
        }
        sDurableCounter.clear();
        writeLastSendingDurableCountTime(context);
    }

    public static void writeLastSendingDurableCountTime(Context context) {
        if (context != null) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            SharedPreferences.Editor editorEdit = context.getSharedPreferences(USER_DATA_COLLECTION_INFO, 0).edit();
            editorEdit.putLong(LAST_SEND_DURABLE_COUNT_TIME, jCurrentTimeMillis);
            editorEdit.apply();
            KgdLogUtil.normal(TAG, "writeLastSendingDurableCountTime, write time " + jCurrentTimeMillis);
        }
    }

    public static long readLastSendingDurableCountTime(Context context) {
        if (context != null) {
            return context.getSharedPreferences(USER_DATA_COLLECTION_INFO, 0).getLong(LAST_SEND_DURABLE_COUNT_TIME, 0L);
        }
        return -1L;
    }

    public static void onTimeChanged(final Context context) {
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.statistic.-$$Lambda$KeyguardStatistic$62L8gZ9jYSt_adKT1JhT-0yprRc
            @Override // java.lang.Runnable
            public final void run() {
                KeyguardStatistic.lambda$onTimeChanged$0(context);
            }
        });
    }

    static /* synthetic */ void lambda$onTimeChanged$0(Context context) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        long lastSendingDurableCountTime = readLastSendingDurableCountTime(context);
        if (jCurrentTimeMillis - lastSendingDurableCountTime > 10800000) {
            saveDurableCount();
            sendDurableCountEvent(context);
        } else if (lastSendingDurableCountTime - jCurrentTimeMillis > 10800000) {
            writeLastSendingDurableCountTime(context);
        }
    }
}
