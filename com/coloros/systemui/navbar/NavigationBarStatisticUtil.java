package com.coloros.systemui.navbar;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.oppo.statistics.NearMeStatistics;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarStatisticUtil {
    private static final String EVENT_ID_SIDE_GESTURE_SETTINGS_STATUS = "side_gesture_settings_status";
    private static final String EVENT_ID_SIDE_GESTURE_TRIGGER_BACK = "side_gesture_trigger_back";
    public static final String EVENT_SIDE_GESTURE_BACK = "side_gesture_back";
    public static final String EVENT_SIDE_GESTURE_SWITCH = "side_gesture_switch";
    public static final String EVENT_SIDE_GESTURE_TRIGGER = "side_gesture_trigger";
    private static final String KEY_NAV_BAR_TYPE = "navigation_bar_type";
    private static final String KEY_NAV_BAR_VIRTUAL_KEY_COMBINATION = "navigation_bar_virtual_key_combination";
    private static final String KEY_SWIPE_SIDE_GESTURE_BAR_TYPE = "hide_swipe_side_gesture_bar_enable";
    private static final String KEY_SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE = "swipe_side_gesture_mistouch_prevention_enable";
    private static final String KEY_SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE = "swipe_side_gesture_switch_app_enable";
    private static final String KEY_SWIPE_UP_GESTURE_BAR_TYPE = "hide_swipe_up_gesture_bar_enable";
    private static final String KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE = "swipe_up_gesture_mistouch_prevention_enable";
    private static final String LOG_TAG = "20082002";
    private static final int MAX_BACK_Count = 10;
    private static final String NAV_BAR_SETTING_EVENT_ID = "navigation_bar_setting";
    private static final String NAV_GESTURES_EVENT_ID = "navigation_gestures";
    private static final String NAV_GESTURES_KEY = "gestures_key";
    private static final String NAV_GESTURES_POINT = "gestures_event";
    public static final String NAV_KEY_BACK = "key_back";
    public static final String NAV_KEY_HOME = "key_home";
    public static final String NAV_KEY_MENU = "key_menu";
    private static final String SIDE_GESTURE_COUNT = "count";
    private static final String SIDE_GESTURE_EVENT = "side_gesture_event";
    private static final String SIDE_GESTURE_EVENT_ID = "side_gesture";
    private static final String SIDE_GESTURE_OPTION = "side_gesture_option";
    private static final String SIDE_GESTURE_OPTION_STATUS = "option_status";
    private static final String SIDE_GESTURE_SIDE = "side_gesture_side";
    private static final String SIDE_HIDE_GESTURE_OPTION = "side_gesture_hide_option";
    public static final String SIDE_LEFT = "left";
    public static final String SIDE_RIGHT = "right";
    private static final String TAG = "NavigationBarStatisticUtil";
    private static int sCurrentBackCount;

    public static void collectSideGestureUsage(Context context, int i) {
        HashMap map = new HashMap();
        map.put(SIDE_GESTURE_OPTION, SIDE_HIDE_GESTURE_OPTION);
        map.put(SIDE_GESTURE_OPTION_STATUS, String.valueOf(i));
        if (LogUtil.sInternal) {
            map.forEach(new BiConsumer() { // from class: com.coloros.systemui.navbar.-$$Lambda$NavigationBarStatisticUtil$YF9vMpJsMbzsQbRXGpeUzltt7Uc
                @Override // java.util.function.BiConsumer
                public final void accept(Object obj, Object obj2) {
                    LogUtil.normal(LogUtil.TAG_NAVBAR, NavigationBarStatisticUtil.TAG, "key =" + ((String) obj) + " value = " + ((String) obj2));
                }
            });
        }
        NearMeStatistics.onCommon(context, "20082002", EVENT_ID_SIDE_GESTURE_SETTINGS_STATUS, map);
    }

    public static void collectSideGestureTriggerBack(Context context) {
        sCurrentBackCount++;
        if (sCurrentBackCount < 10) {
            return;
        }
        HashMap map = new HashMap();
        map.put(SIDE_GESTURE_COUNT, String.valueOf(sCurrentBackCount));
        if (LogUtil.sInternal) {
            map.forEach(new BiConsumer() { // from class: com.coloros.systemui.navbar.-$$Lambda$NavigationBarStatisticUtil$1jPqmQiVUiL6-NFyPjpcDavngNk
                @Override // java.util.function.BiConsumer
                public final void accept(Object obj, Object obj2) {
                    LogUtil.normal(LogUtil.TAG_NAVBAR, NavigationBarStatisticUtil.TAG, "key =" + ((String) obj) + " value = " + ((String) obj2));
                }
            });
        }
        sCurrentBackCount = 0;
        NearMeStatistics.onCommon(context, "20082002", EVENT_ID_SIDE_GESTURE_TRIGGER_BACK, map);
    }

    public static void collectNavGestureState(Context context, String str, String str2) {
        HashMap map = new HashMap();
        map.put(NAV_GESTURES_KEY, str);
        map.put(NAV_GESTURES_POINT, str2);
        NearMeStatistics.onCommon(context, "20082002", NAV_GESTURES_EVENT_ID, (Map<String, String>) map, false);
    }

    public static void collectSideGestureState(Context context, String str, String str2) {
        HashMap map = new HashMap();
        map.put(SIDE_GESTURE_EVENT, str);
        map.put(SIDE_GESTURE_SIDE, str2);
        NearMeStatistics.onCommon(context, "20082002", SIDE_GESTURE_EVENT_ID, (Map<String, String>) map, false);
    }

    public static class NavBarClickHelper {
        private static final String BACK_CNT = "back_cnt";
        public static final int BACK_CODE = 4;
        private static final String BACK_LONG_CNT = "back_long_cnt";
        private static final String EVENT_ID = "nav_bar_click";
        private static final String HIDE_CNT = "hide_cnt";
        public static final int HIDE_CODE = 18577;
        private static final String HOME_CNT = "home_cnt";
        public static final int HOME_CODE = 3;
        private static final String HOME_LONG_CNT = "home_long_cnt";
        private static final int MAX_TOTAL_CNT = 20;
        private static final String MENU_CNT = "menu_cnt";
        public static final int MENU_CODE = 82;
        private static final String QUICK_SCRUB_CNT = "quick_scrub_cnt";
        public static final int QUICK_SCRUB_GESTURE_TYPE = 1;
        private static final String SWIPE_UP_CNT = "swipe_up_cnt";
        public static final int SWIPE_UP_GESTURE_TYPE = 0;
        private static final String SWITCH_CNT = "switch_cnt";
        public static final int SWITCH_CODE = 187;
        private static final String SWITCH_LONG_CNT = "switch_long_cnt";
        private static final long UPLOAD_INTERVAL = 7200000;
        private static NavBarClickHelper sInstance;
        private Context mContext;
        private int mHomeCnt = 0;
        private int mSwitchCnt = 0;
        private int mBackCnt = 0;
        private int mHomeLongCnt = 0;
        private int mSwitchLongCnt = 0;
        private int mBackLongCnt = 0;
        private int mMenuCnt = 0;
        private int mHideCnt = 0;
        private int mSwipeUpCnt = 0;
        private int mQuickScrubCnt = 0;
        private int mTotal = 0;
        private long mLastSendTime = System.currentTimeMillis();

        public static synchronized NavBarClickHelper getInstance(Context context) {
            if (sInstance == null) {
                sInstance = new NavBarClickHelper(context);
            }
            return sInstance;
        }

        private NavBarClickHelper(Context context) {
            this.mContext = context.getApplicationContext();
        }

        public void onReceive(int i, boolean z) {
            this.mTotal++;
            if (i != 3) {
                if (i != 4) {
                    if (i == 82) {
                        this.mMenuCnt++;
                    } else if (i != 187) {
                        if (i == 18577) {
                            this.mHideCnt++;
                        } else {
                            this.mTotal--;
                        }
                    } else if (z) {
                        this.mSwitchLongCnt++;
                    } else {
                        this.mSwitchCnt++;
                    }
                } else if (z) {
                    this.mBackLongCnt++;
                } else {
                    this.mBackCnt++;
                }
            } else if (z) {
                this.mHomeLongCnt++;
            } else {
                this.mHomeCnt++;
            }
            LogUtil.internal(LogUtil.TAG_NAVBAR, NavigationBarStatisticUtil.TAG, "NavBarClickHelper onReceive: code = " + i + ", isLongPress = " + z);
            checkForUploading();
        }

        public void onReceive(int i) {
            this.mTotal++;
            if (i == 0) {
                this.mSwipeUpCnt++;
            } else if (i == 1) {
                this.mQuickScrubCnt++;
            } else {
                this.mTotal--;
            }
            LogUtil.internal(LogUtil.TAG_NAVBAR, NavigationBarStatisticUtil.TAG, "NavBarClickHelper onReceive: gestureType = " + i);
            checkForUploading();
        }

        private void checkForUploading() {
            boolean z = System.currentTimeMillis() - this.mLastSendTime >= UPLOAD_INTERVAL;
            LogUtil.normal(LogUtil.TAG_NAVBAR, NavigationBarStatisticUtil.TAG, "mTotal = " + this.mTotal + ", isNeedUploadNow = " + z);
            if (this.mTotal >= 20 || z) {
                sendData();
            }
        }

        private void clearData() {
            this.mHomeCnt = 0;
            this.mSwitchCnt = 0;
            this.mBackCnt = 0;
            this.mHomeLongCnt = 0;
            this.mSwitchLongCnt = 0;
            this.mBackLongCnt = 0;
            this.mMenuCnt = 0;
            this.mHideCnt = 0;
            this.mSwipeUpCnt = 0;
            this.mQuickScrubCnt = 0;
            this.mTotal = 0;
        }

        private void sendData() {
            this.mLastSendTime = System.currentTimeMillis();
            if (this.mContext != null) {
                HashMap map = new HashMap();
                map.put(HOME_CNT, String.valueOf(this.mHomeCnt));
                map.put(SWITCH_CNT, String.valueOf(this.mSwitchCnt));
                map.put(BACK_CNT, String.valueOf(this.mBackCnt));
                map.put(HOME_LONG_CNT, String.valueOf(this.mHomeLongCnt));
                map.put(SWITCH_LONG_CNT, String.valueOf(this.mSwitchLongCnt));
                map.put(BACK_LONG_CNT, String.valueOf(this.mBackLongCnt));
                map.put(MENU_CNT, String.valueOf(this.mMenuCnt));
                map.put(HIDE_CNT, String.valueOf(this.mHideCnt));
                map.put(SWIPE_UP_CNT, String.valueOf(this.mSwipeUpCnt));
                map.put(QUICK_SCRUB_CNT, String.valueOf(this.mQuickScrubCnt));
                NearMeStatistics.onCommon(this.mContext, "20082002", EVENT_ID, map);
            } else {
                LogUtil.normal(LogUtil.TAG_NAVBAR, NavigationBarStatisticUtil.TAG, "NavBarClickHelper sendData error: context is null");
            }
            clearData();
        }
    }

    public static void collectNavSettingsState(Context context) {
        int navState = NavBarSettingsValueProxy.getNavState(context);
        HashMap map = new HashMap();
        map.put(KEY_NAV_BAR_TYPE, String.valueOf(navState));
        if (navState == 0 || navState == 1) {
            map.put(KEY_NAV_BAR_VIRTUAL_KEY_COMBINATION, String.valueOf(NavBarSettingsValueProxy.getVirtualKeyCombinationType(context)));
        } else if (navState == 2) {
            int swipeUpGestureBarType = NavBarSettingsValueProxy.getSwipeUpGestureBarType(context);
            int swipeUpGestureMistouchPreventionEnable = NavBarSettingsValueProxy.getSwipeUpGestureMistouchPreventionEnable(context);
            map.put(KEY_SWIPE_UP_GESTURE_BAR_TYPE, String.valueOf(swipeUpGestureBarType));
            map.put(KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE, String.valueOf(swipeUpGestureMistouchPreventionEnable));
        } else if (navState == 3) {
            int swipeSideGestureMistouchPreventionEnable = NavBarSettingsValueProxy.getSwipeSideGestureMistouchPreventionEnable(context);
            int swipeSideGestureBarType = NavBarSettingsValueProxy.getSwipeSideGestureBarType(context);
            int swipeSideEnableSwitchApp = NavBarSettingsValueProxy.getSwipeSideEnableSwitchApp(context);
            map.put(KEY_SWIPE_SIDE_GESTURE_BAR_TYPE, String.valueOf(swipeSideGestureBarType));
            map.put(KEY_SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE, String.valueOf(swipeSideGestureMistouchPreventionEnable));
            map.put(KEY_SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE, String.valueOf(swipeSideEnableSwitchApp));
        }
        NearMeStatistics.onCommon(context, "20082002", NAV_BAR_SETTING_EVENT_ID, map);
    }
}
