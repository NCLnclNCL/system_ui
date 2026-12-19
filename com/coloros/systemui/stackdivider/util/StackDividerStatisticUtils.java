package com.coloros.systemui.stackdivider.util;

import android.content.Context;
import android.os.Handler;
import android.util.Log;
import com.color.app.ColorAppInfo;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.stackdivider.SplitToggleHelper;
import com.oppo.statistics.NearMeStatistics;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class StackDividerStatisticUtils {
    private static final String APPID_SPLIT_SCREEN_TAG = "20232";
    private static final String APPLICATION_SPLIT_SCREEN_TAG = "20232001";
    private static final int APP_USAGE_INFO_LIMIT = 3000;
    private static final String EVENT_ID_LAUNCH_MULTI_WINDOW = "launch_multi_window";
    private static final String EVENT_ID_MULTI_WINDOW_STATIC_EVENT = "multi_window_static_event";
    public static final String EVENT_ID_SPLIT_CHOOSER_ACTIVITY = "split_chooser_activity";
    private static final String EVENT_ID_SPLIT_SCREEN_EXIT = "split_screen_exit";
    private static final String EVENT_ID_SPLIT_SCREEN_LAUNCH = "split_screen_launch";
    private static final String EVENT_ID_SPLIT_SCREEN_MENU_OPERATION = "split_screen_menu_operation";
    private static final String EVENT_ID_SPLIT_SCREEN_SETTING = "split_screen_setting";
    private static final String EVENT_ID_SPLIT_SCREEN_UNDOCK_INFO = "split_screen_undock_info";
    private static final String EVENT_ID_SPLIT_SCREEN_USAGES_INFO = "split_screen_usages_info";
    public static final String EVENT_ID_SPLIT_SETTING_ACTIVITY = "split_setting_activity";
    public static final String EVENT_ID_SPLIT_SETTING_JUMP_ACTIVITY = "split_setting_jump_activity";
    private static final String EVENT_ID_UNDOCKABLE_PKG = "undockable_pkg";
    private static final int EXIT_WITH_DRAGGING_SPLIT_LINE = 3;
    private static final int EXIT_WITH_ENTER_UNDOCK_APP = 4;
    private static final int EXIT_WITH_LONG_PRESS_TASK_BUTTON = 1;
    private static final int EXIT_WITH_OTHER_TYPES = 5;
    private static final int EXIT_WITH_SPLIT_SCREEN_MENU_CLOSE = 2;
    private static final int EXIT_WITH_THREE_FINGERS = 0;
    public static final int FULL_SCREEN_LAUNCH = 1;
    private static final String KEY_APP_SPLIT_SCREEN_SWITCHER = "application_split_screen_switcher";
    private static final String KEY_APP_USAGES = "app_usages";
    private static final String KEY_BOTTOM_WINDOW_USAGE = "bottom_window_usage";
    private static final String KEY_CLOSE_SPLIT_MENU = "close_split_menu";
    private static final String KEY_DOCKED_DURATION = "docked_duration";
    private static final String KEY_DOCKED_PKG = "docked_pkg";
    private static final String KEY_DRAG_SPLIT_LINE = "drag_split_line";
    private static final String KEY_EXIT_MODE = "exit_mode";
    private static final String KEY_EXIT_STYLE = "exit_style";
    public static final String KEY_ID_ACTIVITY_NAME = "activityName";
    private static final String KEY_LAUNCHED_MULTI_WINDOW = "launched_multi_window";
    private static final String KEY_LAUNCH_STYLE = "start_style";
    private static final String KEY_MULTI_WINDOW_GESTURE_TOGGLE = "multi_window_gesture_toggle";
    private static final String KEY_MULTI_WINDOW_TOGGLE = "multi_window_toggle";
    private static final String KEY_OPEN_SPLIT_MENU = "open_split_menu";
    private static final String KEY_PKG_NAME = "pkg_name";
    private static final String KEY_SPLIT_ENTRANCE = "entrance";
    private static final String KEY_SPLIT_WINDOW_TOTAL_DURATION = "split_window_total_duration";
    private static final String KEY_START_STYLE = "start_style";
    private static final String KEY_SWITCH_SPLIT_SCREEN = "switch_split_screen";
    private static final String KEY_THREE_FINGERS_SWITCHER = "three_fingers_switcher";
    private static final String KEY_UNDOCKABLE_PKG = "key_undockable_pkg";
    private static final String KEY_UNDOCKABLE_START_TYPE = "key_undockable_start_type";
    private static final String KEY_UP_WINDOW_USAGE = "up_window_usage";
    private static final int LAUNCH_ILLEGAL = -1;
    private static final int LAUNCH_WITH_LONG_PRESS_TASK_BUTTON = 2;
    private static final int LAUNCH_WITH_MULTI_TASK_CARD_CLICK = 3;
    private static final int LAUNCH_WITH_SIDEBAR_DRAGGING = 4;
    private static final int LAUNCH_WITH_THREE_FINGERS = 1;
    private static final long LOCK_INTERVAL_TIME = 86400000;
    private static final String MULTI_WINDOW_STATIC_EVENT_UPLOAD_TIME = "multi_window_static_event_upload_time";
    public static final int NO_LAUNCH = 0;
    private static final int OPERATION_NO_TRIGGERED = 0;
    private static final int OPERATION_TRIGGERED = 1;
    private static final String RECENTS_LOG_TAG = "20110";
    private static final String SEPARATOR_ELEMENT = "&&";
    private static final String SEPARATOR_KV = "##";
    private static final String SPLIT_SCREEN_SEPERATE_ELE = "##";
    private static final String SPLIT_SCREEN_SEPERATE_KV = "&&";
    public static final String SPLIT_SCREEN_STATICS_TAG = "SplitScreeenStaticsUtils";
    private static final int SWITCHER_FROM_OFF_TO_ON = 1;
    private static final int SWITCHER_FROM_ON_TO_OFF = 0;
    public static final String TAG = "StackDividerStatisticUtils";
    private static SplitScreenMenuOperationInfo mSplitScreenMenuOperationInfo = new SplitScreenMenuOperationInfo();
    private static SplitScreenUsagesInfo mSplitScreenUsagesInfo = new SplitScreenUsagesInfo();
    private static long sAppLaunchTimeLower = -1;
    private static long sAppLaunchTimeUpper = -1;
    private static StringBuilder sAppUsagesLower = null;
    private static StringBuilder sAppUsagesUpper = null;
    private static String sDockedPkgLower = "";
    private static String sDockedPkgUpper = "";
    private static long sDockedStartTime = -1;

    public static SplitScreenMenuOperationInfo getmSplitScreenMenuOperationInfo() {
        return mSplitScreenMenuOperationInfo;
    }

    public static class SplitScreenMenuOperationInfo {
        private int mOpenSplitMenu = 0;
        private int mCloseSplitMenu = 0;
        private int mSwitchSplitScreen = 0;
        private int mDragSplitLine = 0;

        public void setOpenSplitMenuTriggered() {
            this.mOpenSplitMenu = 1;
        }

        public void setCloseSplitMenuTriggered() {
            this.mCloseSplitMenu = 1;
        }

        public void setSwitchSplitScreenTriggered() {
            this.mSwitchSplitScreen = 1;
        }

        public void setDragSplitLineTriggered() {
            this.mDragSplitLine = 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void initStatus() {
            this.mOpenSplitMenu = 0;
            this.mCloseSplitMenu = 0;
            this.mSwitchSplitScreen = 0;
            this.mDragSplitLine = 0;
        }
    }

    public static SplitScreenUsagesInfo getSplitScreenUsagesInfo() {
        return mSplitScreenUsagesInfo;
    }

    public static class SplitScreenUsagesInfo {
        private Map<String, Long> mUpAppUsagesInfoMap = new HashMap();
        private Map<String, Long> mBottomAppUsagesInfoMap = new HashMap();
        private long mSplitWindowTotalDuration = 0;
        private long mSplitWindowStartTime = 0;
        private long mUpAppUsageStartTime = 0;
        private long mBottomUsageStartTime = 0;
        private String mUpAppUsagePkgName = "";
        private String mBottomUsagePkgName = "";

        public String getUpAppUsagesInfo() {
            String str = "";
            for (Map.Entry<String, Long> entry : this.mUpAppUsagesInfoMap.entrySet()) {
                long jLongValue = entry.getValue().longValue();
                if (jLongValue >= 1) {
                    str = ((str + entry.getKey()) + "##" + jLongValue) + "&&";
                }
            }
            return str.length() > 0 ? str.substring(0, str.length() - 2) : str;
        }

        public void setUpAppUsagesInfo(long j) {
            if (this.mUpAppUsageStartTime == 0 || !this.mUpAppUsagesInfoMap.containsKey(this.mUpAppUsagePkgName)) {
                return;
            }
            Map<String, Long> map = this.mUpAppUsagesInfoMap;
            String str = this.mUpAppUsagePkgName;
            map.put(str, Long.valueOf((map.get(str).longValue() + j) - this.mUpAppUsageStartTime));
            this.mUpAppUsageStartTime = 0L;
        }

        public String getBottomAppUsagesInfo() {
            String str = "";
            for (Map.Entry<String, Long> entry : this.mBottomAppUsagesInfoMap.entrySet()) {
                long jLongValue = entry.getValue().longValue();
                if (jLongValue >= 1) {
                    str = ((str + entry.getKey()) + "##" + jLongValue) + "&&";
                }
            }
            return str.length() > 0 ? str.substring(0, str.length() - 2) : str;
        }

        public void setBottomAppUsagesInfo(long j) {
            if (this.mBottomUsageStartTime == 0 || !this.mBottomAppUsagesInfoMap.containsKey(this.mBottomUsagePkgName)) {
                return;
            }
            Map<String, Long> map = this.mBottomAppUsagesInfoMap;
            String str = this.mBottomUsagePkgName;
            map.put(str, Long.valueOf((map.get(str).longValue() + j) - this.mBottomUsageStartTime));
            this.mBottomUsageStartTime = 0L;
        }

        public void setSplitWindowTotalDuration(long j) {
            long j2 = this.mSplitWindowStartTime;
            if (j2 == 0) {
                return;
            }
            this.mSplitWindowTotalDuration = j - j2;
        }

        public void setSplitWindowStartTime(long j) {
            this.mSplitWindowStartTime = j;
        }

        public void setUpAppUsageStartTimeAndPkgName(String str, long j) {
            if (!this.mUpAppUsagesInfoMap.containsKey(str)) {
                this.mUpAppUsagesInfoMap.put(str, 0L);
            }
            this.mUpAppUsageStartTime = j;
            this.mUpAppUsagePkgName = str;
        }

        public void setBottomAppUsagesStartTimeAndPkgName(String str, long j) {
            if (!this.mBottomAppUsagesInfoMap.containsKey(str)) {
                this.mBottomAppUsagesInfoMap.put(str, 0L);
            }
            this.mBottomUsageStartTime = j;
            this.mBottomUsagePkgName = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clear() {
            this.mUpAppUsagesInfoMap.clear();
            this.mBottomAppUsagesInfoMap.clear();
            this.mSplitWindowTotalDuration = 0L;
            this.mSplitWindowStartTime = 0L;
            this.mUpAppUsageStartTime = 0L;
            this.mBottomUsageStartTime = 0L;
            this.mUpAppUsagePkgName = "";
            this.mBottomUsagePkgName = "";
        }
    }

    public static void onSplitScreenLaunched(Context context, int i) {
        String str;
        HashMap map = new HashMap();
        if (i != 1) {
            str = i != 2 ? "-1" : "2";
        } else {
            str = "1";
        }
        map.put("start_style", str);
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SPLIT_SCREEN_STATICS_TAG, "onSplitScreenLaunched(), eventID:split_screen_launch,logMap:" + map);
        try {
            NearMeStatistics.onCommon(context, APPID_SPLIT_SCREEN_TAG, APPLICATION_SPLIT_SCREEN_TAG, EVENT_ID_SPLIT_SCREEN_LAUNCH, map, false);
        } catch (NoSuchMethodError unused) {
            Log.e(TAG, "NearMeStatistics no method onCommon!!");
        }
    }

    public static void onSplitScreenExited(Context context) {
        String str;
        HashMap map = new HashMap();
        int exitType = SplitToggleHelper.getInstance().getExitType();
        if (exitType == 1) {
            str = "0";
        } else if (exitType == 2) {
            str = "1";
        } else if (exitType == 3) {
            str = "2";
        } else if (exitType != 5) {
            str = exitType != 8 ? "5" : "4";
        } else {
            str = "3";
        }
        map.put(KEY_EXIT_STYLE, str);
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SPLIT_SCREEN_STATICS_TAG, "onSplitScreenExited(), eventID:split_screen_exit,logMap:" + map);
        try {
            NearMeStatistics.onCommon(context, APPID_SPLIT_SCREEN_TAG, APPLICATION_SPLIT_SCREEN_TAG, EVENT_ID_SPLIT_SCREEN_EXIT, map, false);
        } catch (NoSuchMethodError unused) {
            Log.e(TAG, "NearMeStatistics no method onCommon!!");
        }
        SplitToggleHelper.getInstance().setExitType(0);
    }

    public static void onSplitScreenSwitcherSetting(Context context, boolean z) {
        HashMap map = new HashMap();
        if (!z) {
            map.put(KEY_APP_SPLIT_SCREEN_SWITCHER, "0");
        } else {
            map.put(KEY_APP_SPLIT_SCREEN_SWITCHER, "1");
        }
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SPLIT_SCREEN_STATICS_TAG, "onSplitScreenSwitcherSetting(), eventID:split_screen_setting,logMap" + map);
        try {
            NearMeStatistics.onCommon(context, APPID_SPLIT_SCREEN_TAG, APPLICATION_SPLIT_SCREEN_TAG, EVENT_ID_SPLIT_SCREEN_SETTING, map, false);
        } catch (NoSuchMethodError unused) {
            Log.e(TAG, "NearMeStatistics no method onCommon!!");
        }
    }

    public static void onFingersSwitcherSetting(Context context, boolean z) {
        HashMap map = new HashMap();
        if (!z) {
            map.put(KEY_THREE_FINGERS_SWITCHER, "0");
        } else {
            map.put(KEY_THREE_FINGERS_SWITCHER, "1");
        }
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SPLIT_SCREEN_STATICS_TAG, "onFingersSwitcherSetting(), eventID:split_screen_setting,logMap" + map);
        try {
            NearMeStatistics.onCommon(context, APPID_SPLIT_SCREEN_TAG, APPLICATION_SPLIT_SCREEN_TAG, EVENT_ID_SPLIT_SCREEN_SETTING, map, false);
        } catch (NoSuchMethodError unused) {
            Log.e(TAG, "NearMeStatistics no method onCommon!!");
        }
    }

    public static void onSplitScreenMenuOperation(Context context) {
        int i = mSplitScreenMenuOperationInfo.mOpenSplitMenu;
        int i2 = mSplitScreenMenuOperationInfo.mCloseSplitMenu;
        int i3 = mSplitScreenMenuOperationInfo.mSwitchSplitScreen;
        int i4 = mSplitScreenMenuOperationInfo.mDragSplitLine;
        if (i == 0 && i2 == 0 && i3 == 0 && i4 == 0) {
            return;
        }
        HashMap map = new HashMap();
        map.put(KEY_OPEN_SPLIT_MENU, i + "");
        map.put(KEY_CLOSE_SPLIT_MENU, i2 + "");
        map.put(KEY_SWITCH_SPLIT_SCREEN, i3 + "");
        map.put(KEY_DRAG_SPLIT_LINE, i4 + "");
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SPLIT_SCREEN_STATICS_TAG, "onSplitScreenMenuOperation(), eventID:split_screen_menu_operation,logMap" + map);
        try {
            NearMeStatistics.onCommon(context, APPID_SPLIT_SCREEN_TAG, APPLICATION_SPLIT_SCREEN_TAG, EVENT_ID_SPLIT_SCREEN_MENU_OPERATION, map, false);
        } catch (NoSuchMethodError unused) {
            Log.e(TAG, "NearMeStatistics no method onCommon!!");
        }
        mSplitScreenMenuOperationInfo.initStatus();
    }

    public static void onSplitScreenUndockInfo(Context context, String str, int i) {
        HashMap map = new HashMap();
        map.put(KEY_PKG_NAME, str);
        map.put("start_style", i + "");
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SPLIT_SCREEN_STATICS_TAG, "onSplitScreenUndockInfo(), eventID:split_screen_undock_info,logMap" + map);
        try {
            NearMeStatistics.onCommon(context, APPID_SPLIT_SCREEN_TAG, APPLICATION_SPLIT_SCREEN_TAG, EVENT_ID_SPLIT_SCREEN_UNDOCK_INFO, map, false);
        } catch (NoSuchMethodError unused) {
            Log.e(TAG, "NearMeStatistics no method onCommon!!");
        }
    }

    public static void onSplitScreenUsagesInfo(Context context) {
        HashMap map = new HashMap();
        String upAppUsagesInfo = mSplitScreenUsagesInfo.getUpAppUsagesInfo();
        String bottomAppUsagesInfo = mSplitScreenUsagesInfo.getBottomAppUsagesInfo();
        long j = mSplitScreenUsagesInfo.mSplitWindowTotalDuration;
        if (j == 0 && upAppUsagesInfo.equals("") && bottomAppUsagesInfo.equals("")) {
            return;
        }
        map.put(KEY_UP_WINDOW_USAGE, upAppUsagesInfo);
        map.put(KEY_BOTTOM_WINDOW_USAGE, bottomAppUsagesInfo);
        map.put(KEY_SPLIT_WINDOW_TOTAL_DURATION, j + "");
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SPLIT_SCREEN_STATICS_TAG, "onSplitScreenUsagesInfo(), eventID:split_screen_usages_info,logMap" + map);
        try {
            NearMeStatistics.onCommon(context, APPID_SPLIT_SCREEN_TAG, APPLICATION_SPLIT_SCREEN_TAG, EVENT_ID_SPLIT_SCREEN_USAGES_INFO, map, false);
        } catch (NoSuchMethodError unused) {
            Log.e(TAG, "NearMeStatistics no method onCommon!!");
        }
        mSplitScreenUsagesInfo.clear();
    }

    public static void onDockedStackExistsChanged(Context context, boolean z, Handler handler, int i) {
        if (!z) {
            if (handler.hasMessages(i)) {
                handler.removeMessages(i);
            }
            handler.sendEmptyMessageDelayed(i, i);
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            mSplitScreenUsagesInfo.setUpAppUsagesInfo(jCurrentTimeMillis);
            mSplitScreenUsagesInfo.setBottomAppUsagesInfo(jCurrentTimeMillis);
            mSplitScreenUsagesInfo.setSplitWindowTotalDuration(jCurrentTimeMillis);
            onSplitScreenUsagesInfo(context);
            return;
        }
        long jCurrentTimeMillis2 = System.currentTimeMillis() / 1000;
        mSplitScreenUsagesInfo.setSplitWindowStartTime(jCurrentTimeMillis2);
        List<ColorAppInfo> allTopAppInfo = SplitScreenUtils.getAllTopAppInfo();
        if (allTopAppInfo == null) {
            return;
        }
        for (ColorAppInfo colorAppInfo : allTopAppInfo) {
            if (colorAppInfo.windowingMode == 3 && colorAppInfo.appInfo != null && colorAppInfo.appInfo.packageName != null) {
                mSplitScreenUsagesInfo.setUpAppUsageStartTimeAndPkgName(colorAppInfo.appInfo.packageName, jCurrentTimeMillis2);
            }
        }
    }

    public static void onDockedStackMinimizedChanged(Context context, boolean z) {
        if (!z) {
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            List<ColorAppInfo> allTopAppInfo = SplitScreenUtils.getAllTopAppInfo();
            if (allTopAppInfo == null) {
                return;
            }
            for (ColorAppInfo colorAppInfo : allTopAppInfo) {
                if (colorAppInfo.windowingMode == 4 && colorAppInfo.appInfo != null && colorAppInfo.appInfo.packageName != null) {
                    mSplitScreenUsagesInfo.setBottomAppUsagesStartTimeAndPkgName(colorAppInfo.appInfo.packageName, jCurrentTimeMillis);
                }
            }
            return;
        }
        List<ColorAppInfo> allTopAppInfo2 = SplitScreenUtils.getAllTopAppInfo();
        if (allTopAppInfo2 == null) {
            return;
        }
        for (ColorAppInfo colorAppInfo2 : allTopAppInfo2) {
            if (colorAppInfo2.windowingMode == 3 && colorAppInfo2.appInfo != null && colorAppInfo2.appInfo.packageName != null && !mSplitScreenUsagesInfo.mUpAppUsagesInfoMap.containsKey(colorAppInfo2.appInfo.packageName)) {
                mSplitScreenUsagesInfo.setUpAppUsageStartTimeAndPkgName(colorAppInfo2.appInfo.packageName, mSplitScreenUsagesInfo.mSplitWindowStartTime);
            }
        }
        mSplitScreenUsagesInfo.setBottomAppUsagesInfo(System.currentTimeMillis() / 1000);
    }

    public static void swapDockedStack(Context context) {
        mSplitScreenMenuOperationInfo.setSwitchSplitScreenTriggered();
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        mSplitScreenUsagesInfo.setUpAppUsagesInfo(jCurrentTimeMillis);
        mSplitScreenUsagesInfo.setBottomAppUsagesInfo(jCurrentTimeMillis);
        String str = mSplitScreenUsagesInfo.mUpAppUsagePkgName;
        SplitScreenUsagesInfo splitScreenUsagesInfo = mSplitScreenUsagesInfo;
        splitScreenUsagesInfo.setUpAppUsageStartTimeAndPkgName(splitScreenUsagesInfo.mBottomUsagePkgName, jCurrentTimeMillis);
        mSplitScreenUsagesInfo.setBottomAppUsagesStartTimeAndPkgName(str, jCurrentTimeMillis);
    }

    public static void activityDismissingDockedStack(Context context) {
        SplitToggleHelper.getInstance().setExitType(8);
        onSplitScreenUndockInfo(context, SplitScreenUtils.getCurrentTopPackageName(context), 1);
    }
}
