package com.coloros.systemui.qs.helper;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import com.oppo.statistics.NearMeStatistics;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class QsStatisticUtil {
    public static final String DEFAULT_KEY = "-1";
    public static final String EVENT_ADD_NEW_USER = "add_new_user";
    public static final String EVENT_CREATE_GUEST_USER = "create_guest_user";
    public static final String EVENT_REMOVE_GUEST_USER = "remove_guest_user";
    public static final String EVENT_SWITCH_TO_GUEST_TYPE = "switch_to_guest_type";
    public static final String EVENT_SWITCH_TO_USER = "switch_to_user";
    public static final String EVENT_SWITCH_USER = "switch_user";
    private static final String LOG_TAG = "20082";
    private static final String SHORTCUTS_EVENT_ID = "shortcuts_center_new";
    private static final String SHORTCUTS_KEY_ACTIVATE = "shortcuts_activate";
    private static final String SHORTCUTS_KEY_STATUS = "shortcuts_switch_status";
    private static final String TAG = "QsStatisticUtil";
    public static final String TYPE_SWITCH_AS_BEFORE = "1";
    public static final String TYPE_SWITCH_OVERLOAD = "0";
    public static final String TYPE_USER_GUEST = "2";
    public static final String TYPE_USER_NEW = "3";
    public static final String TYPE_USER_SYSTEM = "1";

    public static void collectShortcutsCenterEvent(Context context, String str) {
        collectShortcutsCenterEvent(context, str, "-1");
    }

    public static void collectShortcutsCenterEvent(Context context, String str, String str2) {
        HashMap map = new HashMap();
        map.put(SHORTCUTS_KEY_ACTIVATE, str);
        map.put(SHORTCUTS_KEY_STATUS, str2);
        NearMeStatistics.onCommon(context, "20082", SHORTCUTS_EVENT_ID, (Map<String, String>) map, false);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "collectShortcutsCenterEvent target " + str + " status " + str2);
    }

    public static void collectSwitchUserTimesEvent(Context context, String str) {
        NearMeStatistics.onCommon(context, "20082", str, (Map<String, String>) null, true);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "collectSwitchUserTimesEvent  target " + str);
    }

    public static void collectSwitchUserTypeEvent(Context context, String str, String str2) {
        HashMap map = new HashMap();
        map.put(EVENT_SWITCH_TO_USER, str);
        map.put(EVENT_SWITCH_TO_GUEST_TYPE, str2);
        NearMeStatistics.onCommon(context, "20082", EVENT_SWITCH_USER, (Map<String, String>) map, true);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "collectSwitchUserTypeEvent  userType " + str2);
    }
}
