package com.coloros.systemui.statusbar.phone;

import android.content.Context;
import android.util.Log;
import androidx.slice.core.SliceHints;
import com.oppo.statistics.NearMeStatistics;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarStatistic {
    public static final String CLICK_STATUS_BAR_ID = "click_status_bar";
    private static final boolean ENABLE_STATISTIC = true;
    public static final String HEADSET_PLUGGED_IN_ID = "user_mode_headset_plugged_in";
    private static final String LOG_TAG = "20082";
    public static final String STATUSBAR_ICON_LOCATION = "icon_location";
    public static final String STATUSBAR_ICON_TYPE = "icon_type";
    public static final String STATUSBAR_ICON_VISIBILITY = "icon_status";
    private static final String TAG = "StatusBarStatistic";
    public static final String TYPE_INCALL_MODE = "incall";
    public static final String TYPE_NORMAL_MODE = "normal";
    public static final String TYPE_RECORDER_MODE = "recorder";
    public static final String TYPE_THIRD_RECORDER_MODE = "thirdrecorder";
    private static List<Map<String, String>> sStatusBarIconStatus = new ArrayList();
    private static final Boolean DEBUG = false;

    public static void collectStatusBarIconStatus(Context context, String str, String str2, String str3) {
        for (Map<String, String> map : sStatusBarIconStatus) {
            if (map.get(STATUSBAR_ICON_TYPE).equals(str)) {
                map.put(STATUSBAR_ICON_TYPE, str);
                map.put(STATUSBAR_ICON_LOCATION, str2);
                map.put(STATUSBAR_ICON_VISIBILITY, str3);
                return;
            }
        }
        HashMap map2 = new HashMap();
        map2.put(STATUSBAR_ICON_TYPE, str);
        map2.put(STATUSBAR_ICON_LOCATION, str2);
        map2.put(STATUSBAR_ICON_VISIBILITY, str3);
        sStatusBarIconStatus.add(map2);
    }

    public static void collectHeadSetPluggedInEvent(Context context, String str, String str2, long j, boolean z) {
        if (DEBUG.booleanValue()) {
            Log.i(TAG, "collectHeadSetPluggedInEvent -- > \n eventID : " + str + "\n startTime : " + str2 + "\n duration = " + j);
        }
        HashMap map = new HashMap();
        map.put("startTime", str2);
        map.put("duration", String.valueOf(j));
        map.put("withMic", String.valueOf(z));
        NearMeStatistics.onCommon(context, "20082", str, (Map<String, String>) map, false);
    }

    public static void collectStatusBarClickEvent(Context context, String str, String str2, String str3) {
        if (DEBUG.booleanValue()) {
            Log.i(TAG, "collectStatusBarClickEvent -- > \n eventID : " + str + "\n eventType : " + str2 + "\n topActivity = " + str3);
        }
        HashMap map = new HashMap();
        map.put("type", str2);
        map.put(SliceHints.HINT_ACTIVITY, str3);
        NearMeStatistics.onCommon(context, "20082", str, (Map<String, String>) map, false);
    }
}
