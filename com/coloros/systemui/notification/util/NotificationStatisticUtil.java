package com.coloros.systemui.notification.util;

import android.content.Context;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.Log;
import com.android.systemui.statusbar.StatusBarState;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.NotificationGroupManager;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.statistic.StatisticConfig;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.HeadsUpHelper;
import com.oppo.statistics.NearMeStatistics;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import oppo.util.OppoStatistics;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationStatisticUtil {
    private static final String ADD_MCS_NOTIFICATION_EVENT_ID = "notice_add_mcs_notification";
    private static final String AUTO_OPEN_STATUS = "auto_open_status";
    private static final String CLICK_BY_HEAD_UP = "click_by_head_up";
    private static final String CLICK_BY_NOTIFICATION_BAR = "click_by_notification_bar";
    private static final String CLICK_BY_OTHER_WAY = "click_by_other_way";
    private static final String CLICK_EVENT_ID = "notice_switch";
    private static final String CLICK_EVENT_NO_STASTUS_ID = "notice_no_status_switch";
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final boolean ENABLE_STATISTIC = true;
    private static final String ENVELOPE_OPTION = "envelope_option";
    private static final String EVENT_APP_STOPPED = "app_stopped";
    private static final String EVENT_BANNER_CLICKED = "banner_clicked";
    private static final String EVENT_CANCELED_BY_APP = "canceled_by_app";
    private static final String EVENT_CLEAR_ALL = "clear_all";
    private static final String EVENT_CLICK = "click";
    private static final String EVENT_DELETE_GROUP = "delete_group";
    private static final String EVENT_DELETE_SINGLE = "delete_single";
    private static final String EVENT_ID_CLEAR_ALL_NOTIFICATIONS = "clear_all_notifications";
    public static final String EVENT_ID_DROP_PUSH_HIGH_NOTIFICATION = "drop_push_high_notification";
    private static final String EVENT_ID_ENTER_FOLD_BOX = "fold_box_enter";
    private static final String EVENT_ID_ENVELOPE_SETTINGS_STATUS = "envelope_settings_status";
    private static final String EVENT_ID_LAUNCH_FREEFORM_APP = "launch_freeform_app";
    private static final String EVENT_ID_NOTIFICATION_FLOW = "notification_flow";
    private static final String EVENT_ID_RECEIVE_ENVELOPE_WITHOUT_AUTO_OPEN = "receive_envelope_without_auto_open";
    private static final String EVENT_ID_RECEIVE_ENVELOPE_WITH_AUTO_OPEN = "receive_envelope_with_auto_open";
    private static final String EVENT_ID_SA_FUNC_USAGE = "sa_function_usage";
    private static final String EVENT_ID_SA_SLIDE_OUT = "sa_slide_out";
    private static final String EVENT_ID_SA_STATIC_DATA = "sa_static_data";
    private static final String EVENT_ID_SA_TOGGLE_CHANGE = "sa_toggle_change";
    private static final String EVENT_OTHERS = "others";
    private static final String EVENT_SNOOZED = "snoozed";
    private static final String EXTRA_KEY_PUSH = "PushGlobalId";
    private static final String FAILED_REASON = "failed_reason";
    private static final String HANDLE_INTERRUPTION_EVENT_CLOSE_ID = "notice_handle_interruption_close";
    private static final String HANDLE_INTERRUPTION_EVENT_OPEN_ID = "notice_handle_interruption_open";
    private static final String HANDLE_INTERRUPTION_TOGGLE_FROM_ID = "notice_handle_interruption_toggle_from";
    private static final String HANDLE_NOTIFICATION_EVENT_ID = "notice_handle_notification";
    private static final String KEY_CHANNEL_ID = "channel_id";
    private static final String KEY_CHANNEL_NAME = "channel_name";
    private static final String KEY_DISPLAY_LOCATION = "display_location";
    private static final String KEY_DURATION = "duration";
    private static final String KEY_ENVELOPE_CLICK_FROM = "envelope_click_from";
    private static final String KEY_ENVELOPE_SOUND_ENABLE = "envelope_sound_enable";
    private static final String KEY_EVENT = "event";
    private static final String KEY_EVENT_LOCATION = "event_location";
    private static final String KEY_EVENT_SCREEN_ORIENTATION = "event_screen_orientation";
    private static final String KEY_EVENT_TIME = "event_time";
    private static final String KEY_FREEFORM_ENTRANCE = "entrance";
    private static final String KEY_FUNCTION_NAME = "function_name";
    private static final String KEY_GROUPED = "grouped";
    private static final String KEY_IS_CLONE_APP = "clone_app";
    private static final String KEY_IS_SUPPORT_FREEFORM = "support_freeform";
    private static final String KEY_LAUNCH_RESULT = "launch_result";
    private static final String KEY_LOCATION_CLEAR_ALL = "location_clear_all";
    private static final String KEY_NOTIFICATION_ID = "notification_id";
    private static final String KEY_NOTI_COUNT = "notifications_count";
    private static final String KEY_NOTI_UNIMPORTANT_COUNT = "noti_unimportant_count";
    private static final String KEY_OPPO_PUSH_ID = "push_id";
    private static final String KEY_PACKAGE = "pkg";
    private static final String KEY_PACKAGE_NAME = "package_name";
    private static final String KEY_POST_SCREEN_ORIENTATION = "post_screen_orientation";
    private static final String KEY_POST_TIME = "post_time";
    public static final String KEY_PUSH_MESSAGE_ID = "push_msg_id";
    public static final String KEY_PUSH_PRIORITY = "push_priority";
    public static final String KEY_PUSH_REG_ID = "push_reg_id";
    private static final String KEY_RESIDENT_NOTIFICATION = "resident_notification";
    private static final String KEY_ROOT_APP_NAME = "root_app_name";
    private static final String KEY_ROOT_APP_PKG = "root_app_pkg";
    private static final String KEY_SA_TOGGLE_STATE = "sa_toggle_state";
    private static final String KEY_SEQUENCE = "sequence";
    private static final String KEY_UPDATE_TIMES = "update_times";
    private static final String LOCATION_BANNER = "banner";
    private static final String LOCATION_CLEAR_ALL_FOLD_BOX = "fold_box";
    private static final String LOCATION_CLEAR_ALL_NOTIFICATION_CENTER = "notification_center";
    private static final String LOCATION_KEYGUARD = "keyguard";
    private static final String LOCATION_NOTIFICATION_BAR = "notification_bar";
    private static final String LOG_TAG = "20082";
    private static final String LONG_CLICK_EVENT_ID = "notice_long";
    private static final int MS_A_SECOND = 1000;
    private static final String NAVIATION_BAR_COLOR_TIME_ID = "navigation_bar_color_time";
    public static final String NOTIFICATION_BANNER = "banner";
    public static final String NOTIFICATION_CLEAR = "clear";
    public static final String NOTIFICATION_CLICK = "click";
    public static final String NOTIFICATION_POSITION_ABNORMAL = "abnormal";
    public static final String NOTIFICATION_POSITION_DRAWER = "drawer";
    public static final String NOTIFICATION_POSITION_NORMAL = "normal";
    public static final String NOTIFICATION_POSITION_OTHER = "other";
    public static final String NOTIFICATION_REMOVE = "remove";
    public static final String NOTI_EXT_MSG_ID = "msgId";
    public static final String NOTI_EXT_REG_ID = "regId";
    private static final String OPTION_STATUS = "option_status";
    private static final String PKG_MCS = "com.coloros.mcs";
    private static final String REMOVE_MCS_NOTIFICATION_EVENT_ID = "notice_remove_mcs_notification";
    private static final String REMOVE_NOTIFICATION_EVENT_ID = "notice_remove_notification";
    private static final String SCREEN_ORIENTATION_LANDSCAPE = "landscape";
    private static final String SCREEN_ORIENTATION_PORTRAIT = "portrait";
    public static final String SIMPLE_BANNER_EVENT_ID = "simple_full_banner_statistics";
    public static final String SIMPLE_BANNER_OPERATOR_EVENT = "operator_type";
    public static final String SIMPLE_BANNER_PACKAGE_NAME = "banner_package_name";
    public static final String SIMPLE_BANNER_TOP_PACKAGE_NAME = "top_package_name";
    private static final String SWITCH_EVENT_ID = "notification_switch";
    private static final String SWITCH_EVENT_STATUS = "0";
    private static final String SWITCH_EVENT_TYPE = "notification_user";
    private static final String TAG = "NotificationStatisticUtil";
    private static final String VALUE_PUSH_NO_ID = "PushGlobalId";
    private static Map<String, Map<String, String>> sNotifications = new HashMap();
    private static HandlerThread sThread = new HandlerThread("notification-statistics-thread");

    private static String convertSbState2Location(int i) {
        return i == 1 ? LOCATION_KEYGUARD : LOCATION_NOTIFICATION_BAR;
    }

    private static String decideEventParams(int i) {
        if (i == 1) {
            return "click";
        }
        if (i == 2) {
            return EVENT_DELETE_SINGLE;
        }
        if (i == 3) {
            return EVENT_CLEAR_ALL;
        }
        if (i == 6) {
            return EVENT_APP_STOPPED;
        }
        if (i == 12) {
            return EVENT_DELETE_GROUP;
        }
        if (i != 18) {
            return (i == 8 || i == 9) ? EVENT_CANCELED_BY_APP : EVENT_OTHERS;
        }
        return EVENT_SNOOZED;
    }

    static {
        sThread.start();
    }

    public static void onNotificationPosted(Context context, StatusBarNotification statusBarNotification, int i) {
        if (statusBarNotification != null) {
            if (getNotificationData(statusBarNotification) == null) {
                postNotification(context, statusBarNotification, i);
            } else {
                updateNotification(statusBarNotification);
            }
        }
    }

    public static void onBannerClicked(Context context, StatusBarNotification statusBarNotification, HeadsUpManager headsUpManager, NotificationGroupManager notificationGroupManager) {
        if (statusBarNotification == null || headsUpManager == null || !((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).isHeadsUp(statusBarNotification.getKey())) {
            return;
        }
        Map<String, String> mapCreateParams = createParams(context, statusBarNotification, "banner");
        addEventParam(mapCreateParams, EVENT_BANNER_CLICKED);
        addParamsAfterEvent(context, mapCreateParams, statusBarNotification.getPostTime(), notificationGroupManager.isChildInGroupWithSummary(statusBarNotification), "banner");
        if (LogUtil.sNormal) {
            Log.d(TAG, "Notification--statistics--report:banner click->" + mapCreateParams);
        }
        NearMeStatistics.onCommon(context, "20082", EVENT_ID_NOTIFICATION_FLOW, mapCreateParams);
    }

    public static void updateHeadsUs(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null || getNotificationData(statusBarNotification) == null || !((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).isHeadsUp(statusBarNotification.getKey())) {
            return;
        }
        getNotificationData(statusBarNotification).put(KEY_DISPLAY_LOCATION, "banner");
    }

    public static void onNotificationRemoved(final Context context, final StatusBarNotification statusBarNotification, final int i, final int i2, final NotificationGroupManager notificationGroupManager) {
        sThread.getThreadHandler().post(new Runnable() { // from class: com.coloros.systemui.notification.util.-$$Lambda$NotificationStatisticUtil$NqW1ZnWLy6pi3b4Ek0AjaStFDWg
            @Override // java.lang.Runnable
            public final void run() {
                NotificationStatisticUtil.lambda$onNotificationRemoved$0(statusBarNotification, notificationGroupManager, context, i, i2);
            }
        });
    }

    static /* synthetic */ void lambda$onNotificationRemoved$0(StatusBarNotification statusBarNotification, NotificationGroupManager notificationGroupManager, Context context, int i, int i2) {
        if (LogUtil.sNormal) {
            Log.d(TAG, "Notification--statistics--notification removed:" + getNotificationKey(statusBarNotification));
        }
        if (statusBarNotification != null) {
            removeNotification(context, statusBarNotification, i, i2, notificationGroupManager != null ? notificationGroupManager.isChildInGroupWithSummary(statusBarNotification) : false);
        }
    }

    private static void postNotification(Context context, StatusBarNotification statusBarNotification, int i) {
        if (LogUtil.sNormal) {
            Log.d(TAG, "Notification--statistics--notification post:" + getNotificationKey(statusBarNotification));
        }
        putNotificationData(statusBarNotification, createParams(context, statusBarNotification, convertSbState2Location(i)));
        if (statusBarNotification.getNotification().isGroupSummary()) {
            return;
        }
        HashMap map = new HashMap();
        map.put("action", "post");
        map.put("reason", statusBarNotification.getPackageName());
        map.put("currentMs", String.valueOf(System.currentTimeMillis()));
        map.put("elapsedTime", String.valueOf(SystemClock.elapsedRealtime()));
        map.put("upTime", String.valueOf(SystemClock.uptimeMillis()));
        OppoStatistics.onCommon(context, StatisticConfig.LOG_TAG_VOLUME, "notification_AI", map, false, 2);
    }

    private static Map<String, String> getNotificationData(StatusBarNotification statusBarNotification) {
        return sNotifications.get(getNotificationKey(statusBarNotification));
    }

    private static void putNotificationData(StatusBarNotification statusBarNotification, Map<String, String> map) {
        sNotifications.put(getNotificationKey(statusBarNotification), map);
    }

    private static void removeNotificationData(StatusBarNotification statusBarNotification) {
        sNotifications.remove(getNotificationKey(statusBarNotification));
    }

    private static String getNotificationKey(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null) {
            return null;
        }
        return statusBarNotification.getUser() + statusBarNotification.getPackageName() + statusBarNotification.getId();
    }

    private static void updateNotification(StatusBarNotification statusBarNotification) {
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--statistics--notification update:" + getNotificationKey(statusBarNotification));
        Map<String, String> notificationData = getNotificationData(statusBarNotification);
        if (notificationData != null) {
            try {
                notificationData.put(KEY_UPDATE_TIMES, String.valueOf(Integer.parseInt(notificationData.get(KEY_UPDATE_TIMES)) + 1));
                return;
            } catch (Exception e) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--statistics--update notification failed:" + getNotificationKey(statusBarNotification) + "->" + e.getMessage());
                return;
            }
        }
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--statistics--notification has not posted,or removed:" + getNotificationKey(statusBarNotification));
    }

    private static void removeNotification(Context context, StatusBarNotification statusBarNotification, int i, int i2, boolean z) {
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--statistics--remove::reason " + i + NavigationBarInflaterView.BUTTON_SEPARATOR + getNotificationKey(statusBarNotification));
        Map<String, String> notificationData = getNotificationData(statusBarNotification);
        if (notificationData != null) {
            addEventParam(notificationData, decideEventParams(i));
            addParamsAfterEvent(context, notificationData, statusBarNotification.getPostTime(), z, convertSbState2Location(i2));
            addPushSortParams(statusBarNotification, notificationData);
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--statistics--report:notification flow->" + notificationData);
            NearMeStatistics.onCommon(context, "20082", EVENT_ID_NOTIFICATION_FLOW, notificationData);
            removeNotificationData(statusBarNotification);
            return;
        }
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--statistics--notification to be removed does not exist");
    }

    private static void addEventParam(Map<String, String> map, String str) {
        map.put("event", str);
    }

    private static void addParamsAfterEvent(Context context, Map<String, String> map, long j, boolean z, String str) {
        map.put(KEY_GROUPED, String.valueOf(z));
        map.put(KEY_EVENT_LOCATION, str);
        map.put(KEY_EVENT_SCREEN_ORIENTATION, getScreenOrientation(context));
        map.put(KEY_EVENT_TIME, getEventTime());
        map.put("duration", evaluateDuration(j));
    }

    private static String getEventTime() {
        return formatDate(System.currentTimeMillis());
    }

    private static String evaluateDuration(long j) {
        return String.valueOf(((System.currentTimeMillis() - j) / 1000) + "s");
    }

    private static Map<String, String> createParams(Context context, StatusBarNotification statusBarNotification, String str) {
        HashMap map = new HashMap();
        map.put("pkg", statusBarNotification.getPackageName());
        map.put(KEY_CHANNEL_ID, statusBarNotification.getNotification().getChannelId());
        map.put(KEY_CHANNEL_NAME, NotificationUtil.getChannelName(statusBarNotification));
        map.put(KEY_POST_SCREEN_ORIENTATION, getScreenOrientation(context));
        map.put(KEY_NOTIFICATION_ID, String.valueOf(statusBarNotification.getId()));
        map.put(KEY_OPPO_PUSH_ID, getPushId(statusBarNotification));
        map.put(KEY_RESIDENT_NOTIFICATION, String.valueOf(!statusBarNotification.isClearable() || statusBarNotification.isOngoing()));
        map.put(KEY_POST_TIME, formatDate(statusBarNotification.getPostTime()));
        map.put(KEY_UPDATE_TIMES, "0");
        map.put(KEY_DISPLAY_LOCATION, str);
        return map;
    }

    private static String getPushId(StatusBarNotification statusBarNotification) {
        if (PKG_MCS.equals(statusBarNotification.getOpPkg())) {
            return statusBarNotification.getNotification().extras.getString("PushGlobalId", "PushGlobalId");
        }
        return null;
    }

    private static String getScreenOrientation(Context context) {
        int i = context.getResources().getConfiguration().orientation;
        return (i == 1 || i != 2) ? SCREEN_ORIENTATION_PORTRAIT : SCREEN_ORIENTATION_LANDSCAPE;
    }

    private static String formatDate(long j) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(j));
    }

    public static void collectClickEvent(Context context, String str, int i) {
        HashMap map = new HashMap();
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "collectClickEvent -- > " + str + "  : " + i);
        if (i == 1 || i == 0) {
            map.put("eventTag", str);
            map.put("msp", String.valueOf(i));
            NearMeStatistics.onKVEvent(context, CLICK_EVENT_ID, map);
        }
    }

    public static void collectAddMcsNotification(Context context, StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null || TextUtils.isEmpty(statusBarNotification.getNotification().extras.getString("appPackage", ""))) {
            return;
        }
        String packageName = statusBarNotification.getPackageName();
        String string = statusBarNotification.getNotification().extras.getString("PushGlobalId", " no_id");
        long postTime = statusBarNotification.getPostTime();
        HashMap map = new HashMap();
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "collectAddMcsNotification -- >\n packageName : " + packageName + "\n PushGlobalId : " + string);
        map.put("eventTag", packageName);
        map.put("postTime", Long.toString(postTime / ((long) 1000)));
        map.put("PushGlobalId", string);
        NearMeStatistics.onCommon(context, "20082", ADD_MCS_NOTIFICATION_EVENT_ID, (Map<String, String>) map, false);
    }

    public static void collectRemoveMcsNotification(Context context, StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null || TextUtils.isEmpty(statusBarNotification.getNotification().extras.getString("appPackage", ""))) {
            return;
        }
        String packageName = statusBarNotification.getPackageName();
        String string = statusBarNotification.getNotification().extras.getString("PushGlobalId", " no_id");
        long postTime = statusBarNotification.getPostTime();
        HashMap map = new HashMap();
        long jCurrentTimeMillis = (System.currentTimeMillis() - postTime) / 1000;
        if (LogUtil.sNormal) {
            Log.i(TAG, "collectRemoveMcsNotification -- >\n packageName : " + packageName + "\n PushGlobalId : " + string);
        }
        map.put("eventTag", packageName);
        map.put("duration", Long.toString(jCurrentTimeMillis));
        map.put("PushGlobalId", string);
        NearMeStatistics.onCommon(context, "20082", REMOVE_MCS_NOTIFICATION_EVENT_ID, (Map<String, String>) map, false);
    }

    public static void collectRemoveNotification(Context context, String str, long j, String str2) {
        HashMap map = new HashMap();
        long jCurrentTimeMillis = (System.currentTimeMillis() - j) / 1000;
        if (LogUtil.sNormal) {
            Log.i(TAG, "collectRemoveNotification -- >\n packageName : " + str + "\n PushGlobalId : " + str2);
        }
        map.put("eventTag", str);
        map.put("duration", Long.toString(jCurrentTimeMillis));
        map.put("PushGlobalId", str2);
        NearMeStatistics.onCommon(context, "20082", REMOVE_NOTIFICATION_EVENT_ID, (Map<String, String>) map, false);
    }

    public static void collectHandleNotificationEvent(Context context, StatusBarNotification statusBarNotification, String str, int i) {
        if (context == null || statusBarNotification == null) {
            return;
        }
        long postTime = statusBarNotification.getPostTime();
        boolean z = (statusBarNotification.getNotification().flags & 16) != 0;
        String string = statusBarNotification.getNotification().extras.getString("PushGlobalId", " no_id");
        HashMap map = new HashMap();
        long jCurrentTimeMillis = (System.currentTimeMillis() - postTime) / 1000;
        if (LogUtil.sNormal) {
            Log.i(TAG, "collectHandleNotificationEvent -- > \n packageName : " + statusBarNotification.getPackageName() + "\n wayOfHandle : " + str + "\n duration : " + jCurrentTimeMillis + "\n isCancel : " + z + "\n state : " + i + "\n PushGlobalId : " + string);
        }
        map.put("eventTag", statusBarNotification.getPackageName());
        map.put("wayOfHandle", str);
        map.put("duration", Long.toString(jCurrentTimeMillis));
        map.put("isClearable", Boolean.toString(z));
        map.put("PushGlobalId", string);
        map.put("state", StatusBarState.toShortString(i));
        NearMeStatistics.onKVEvent(context, HANDLE_NOTIFICATION_EVENT_ID, map);
        HashMap map2 = new HashMap();
        map2.put("action", str);
        map2.put("reason", statusBarNotification.getPackageName());
        map2.put("currentMs", String.valueOf(System.currentTimeMillis()));
        map2.put("elapsedTime", String.valueOf(SystemClock.elapsedRealtime()));
        map2.put("upTime", String.valueOf(SystemClock.uptimeMillis()));
        OppoStatistics.onCommon(context, StatisticConfig.LOG_TAG_VOLUME, "notification_AI", map2, false, 2);
    }

    public static void collectNotificationDisable(Context context, String str, String str2) {
        if (LogUtil.sNormal) {
            Log.d(TAG, "collectNotificationDisable pkg = " + str);
        }
        HashMap map = new HashMap();
        map.put("pkg", str);
        map.put("type", SWITCH_EVENT_TYPE);
        map.put("status", "0");
        map.put("PushGlobalId", str2);
        NearMeStatistics.onCommon(context, "20082", SWITCH_EVENT_ID, (Map<String, String>) map, false);
    }

    public static void collectEnvelopeStatusChanged(Context context, String str, int i) {
        HashMap map = new HashMap();
        map.put(ENVELOPE_OPTION, str);
        map.put(OPTION_STATUS, String.valueOf(i));
        if (LogUtil.sNormal) {
            for (Map.Entry entry : map.entrySet()) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "key =" + ((String) entry.getKey()) + " value = " + ((String) entry.getValue()));
            }
        }
        NearMeStatistics.onCommon(context, "20082", EVENT_ID_ENVELOPE_SETTINGS_STATUS, map);
    }

    public static void collectSimpleBannerUseStatus(Context context, String str, String str2, String str3) {
        HashMap map = new HashMap();
        map.put(SIMPLE_BANNER_PACKAGE_NAME, str);
        map.put(SIMPLE_BANNER_TOP_PACKAGE_NAME, str2);
        map.put(SIMPLE_BANNER_OPERATOR_EVENT, str3);
        NearMeStatistics.onCommon(context, "20082", SIMPLE_BANNER_EVENT_ID, (Map<String, String>) map, false);
    }

    public static void collectFreeformLaunchEvent(Context context, String str, boolean z, int i, String str2, String str3) {
        HashMap map = new HashMap();
        map.put("package_name", str);
        map.put(KEY_IS_CLONE_APP, String.valueOf(z));
        map.put(KEY_SEQUENCE, String.valueOf(i));
        map.put(KEY_LAUNCH_RESULT, str2);
        String topFullScreenApp = AppInfoUtil.getTopFullScreenApp(context);
        map.put(KEY_ROOT_APP_PKG, topFullScreenApp);
        map.put(KEY_ROOT_APP_NAME, AppInfoUtil.getAppNameByPkgName(context, topFullScreenApp));
        map.put(KEY_FREEFORM_ENTRANCE, str3);
        NearMeStatistics.onCommon(context, "20082", EVENT_ID_LAUNCH_FREEFORM_APP, map);
    }

    private static void addPushSortParams(StatusBarNotification statusBarNotification, Map<String, String> map) {
        int sortPriority = MCSUtil.getSortPriority(statusBarNotification);
        if (sortPriority == 2) {
            String string = statusBarNotification.getNotification().extras.getString(NOTI_EXT_MSG_ID, "");
            String string2 = statusBarNotification.getNotification().extras.getString(NOTI_EXT_REG_ID, "");
            map.put(KEY_PUSH_MESSAGE_ID, string);
            map.put(KEY_PUSH_REG_ID, string2);
            map.put(KEY_PUSH_PRIORITY, String.valueOf(sortPriority));
        }
    }

    public static void dropPushHighNotification(Context context, StatusBarNotification statusBarNotification) {
        HashMap map = new HashMap();
        addPushSortParams(statusBarNotification, map);
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--statistics--drop push high notification->" + map);
        NearMeStatistics.onCommon(context, "20082", EVENT_ID_DROP_PUSH_HIGH_NOTIFICATION, map);
    }
}
