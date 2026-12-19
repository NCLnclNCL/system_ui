package com.coloros.systemui.navbar.proxy;

import android.content.Context;
import android.util.ArraySet;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarBackupRestoreProxy extends AbsBackupRestoreProxy {
    private static final String NAV_STATE = "navigate_mode";
    private static final String SWIPE_SIDE_GESTURE_BACK_VIBRATE_ENABLE = "gesture_side_back_vibrate_enable";
    private static final String SWIPE_SIDE_GESTURE_HAS_FEATURE = "has_feature_gesture_side";
    private static final String SWIPE_SIDE_GESTURE_HIDE_BAR_ENABLE = "hide_gesture_side_bar_enable";
    private static final String SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE = "mistouch_prevetion_side_enable";
    private static final String SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE = "gesture_mistouch_switch_app_enable";
    private static final String SWIPE_UP_GESTURE_BAR_SUSPEND_ENABLE = "gesture_bar_suspend_enable";
    private static final String SWIPE_UP_GESTURE_BAR_TYPE = "hide_gesture_bar_enable";
    private static final String SWIPE_UP_GESTURE_KEYS_MODE = "navigate_gesture_mode";
    private static final String SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE = "mistouch_prevetion_enable";
    private static final String SWIPE_UP__FOLLOW_SCREEN_ROTATION = "gesture_up_follow_screen_rotation";
    private static final String VIRTUAL_KEY_COMBINATION_TYPE = "navigate_botton_combination";
    private static final String VIRTUAL_KEY_HIDE_ENABLE = "navigate_hide_enable";

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected ArraySet<String> loadKeys() {
        ArraySet<String> arraySet = new ArraySet<>();
        arraySet.add(NAV_STATE);
        arraySet.add(VIRTUAL_KEY_COMBINATION_TYPE);
        arraySet.add(VIRTUAL_KEY_HIDE_ENABLE);
        arraySet.add(SWIPE_UP_GESTURE_BAR_SUSPEND_ENABLE);
        arraySet.add(SWIPE_UP_GESTURE_KEYS_MODE);
        arraySet.add("hide_gesture_bar_enable");
        arraySet.add(SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE);
        arraySet.add(SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE);
        arraySet.add(SWIPE_SIDE_GESTURE_HIDE_BAR_ENABLE);
        arraySet.add("gesture_mistouch_switch_app_enable");
        arraySet.add("gesture_side_back_vibrate_enable");
        arraySet.add("has_feature_gesture_side");
        if (FeatureOption.isGestureUpFollowScreenRotation()) {
            arraySet.add("gesture_up_follow_screen_rotation");
        }
        return arraySet;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected HashMap<String, String> onBackup(Context context) {
        HashMap<String, String> map = new HashMap<>();
        String string = Integer.toString(NavBarSettingsValueProxy.getNavState(context));
        String string2 = Integer.toString(NavBarSettingsValueProxy.getVirtualKeyCombinationType(context));
        String string3 = Integer.toString(NavBarSettingsValueProxy.getVirtualKeyHideEnable(context));
        String string4 = Integer.toString(NavBarSettingsValueProxy.getSwipeUpGestureKeysMode(context));
        String string5 = Integer.toString(NavBarSettingsValueProxy.getSwipeUpGestureBarType(context));
        String string6 = Integer.toString(NavBarSettingsValueProxy.getSwipeUpGestureBarSuspendEnable(context));
        String string7 = Integer.toString(NavBarSettingsValueProxy.getSwipeUpGestureMistouchPreventionEnable(context));
        String string8 = Integer.toString(NavBarSettingsValueProxy.getSwipeSideGestureMistouchPreventionEnable(context));
        String string9 = Integer.toString(NavBarSettingsValueProxy.getSwipeSideGestureBarType(context));
        String string10 = Integer.toString(NavBarSettingsValueProxy.getSwipeSideEnableSwitchApp(context));
        String string11 = Integer.toString(NavBarSettingsValueProxy.getSwipeSideEnableBackVibrate(context));
        String string12 = Integer.toString(NavBarSettingsValueProxy.getSwipeUpGestureFollowScreenRotationType(context));
        if (NavBarSettingsValueProxy.getNavState(context) == 3) {
            map.put(NAV_STATE, Integer.toString(2));
            map.put(SWIPE_UP_GESTURE_KEYS_MODE, Integer.toString(2));
            map.put("has_feature_gesture_side", Integer.toString(1));
        } else {
            map.put(NAV_STATE, string);
            map.put(SWIPE_UP_GESTURE_KEYS_MODE, string4);
        }
        map.put(VIRTUAL_KEY_COMBINATION_TYPE, string2);
        map.put(VIRTUAL_KEY_HIDE_ENABLE, string3);
        map.put("hide_gesture_bar_enable", string5);
        map.put(SWIPE_UP_GESTURE_BAR_SUSPEND_ENABLE, string6);
        map.put(SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE, string7);
        map.put(SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE, string8);
        map.put(SWIPE_SIDE_GESTURE_HIDE_BAR_ENABLE, string9);
        map.put("gesture_mistouch_switch_app_enable", string10);
        map.put("gesture_side_back_vibrate_enable", string11);
        if (FeatureOption.isGestureUpFollowScreenRotation()) {
            map.put("gesture_up_follow_screen_rotation", string12);
        }
        return map;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected void onRestore(Context context, HashMap<String, String> map) {
        int i;
        int i2;
        int safeIntValue = getSafeIntValue(map, "has_feature_gesture_side");
        int safeIntValue2 = getSafeIntValue(map, NAV_STATE);
        int safeIntValue3 = getSafeIntValue(map, VIRTUAL_KEY_COMBINATION_TYPE);
        int safeIntValue4 = getSafeIntValue(map, VIRTUAL_KEY_HIDE_ENABLE);
        int safeIntValue5 = getSafeIntValue(map, SWIPE_UP_GESTURE_KEYS_MODE);
        int safeIntValue6 = getSafeIntValue(map, "hide_gesture_bar_enable");
        int safeIntValue7 = getSafeIntValue(map, SWIPE_UP_GESTURE_BAR_SUSPEND_ENABLE);
        int safeIntValue8 = getSafeIntValue(map, SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE);
        int safeIntValue9 = getSafeIntValue(map, SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE);
        int safeIntValue10 = getSafeIntValue(map, SWIPE_SIDE_GESTURE_HIDE_BAR_ENABLE);
        int safeIntValue11 = getSafeIntValue(map, "gesture_mistouch_switch_app_enable");
        int safeIntValue12 = getSafeIntValue(map, "gesture_side_back_vibrate_enable");
        int safeIntValue13 = getSafeIntValue(map, "gesture_up_follow_screen_rotation");
        if (safeIntValue2 != 2 || safeIntValue5 == -1) {
            i = 0;
        } else {
            if (safeIntValue5 == 1) {
                NavBarSettingsValueProxy.setNavState(context, 3);
                safeIntValue2 = 3;
                i2 = 1;
                i = 0;
            } else if (!FeatureOption.isGestureUpMore() && (safeIntValue5 == 3 || safeIntValue5 == 0)) {
                NavBarSettingsValueProxy.setSwipeUpGestureKeysMode(context, 2);
                NavBarSettingsValueProxy.setVirtualKeyHideEnable(context, safeIntValue4);
                if (safeIntValue4 == 0) {
                    i = 0;
                    NavBarSettingsValueProxy.setNavState(context, 0);
                    safeIntValue2 = 0;
                    i2 = 1;
                } else {
                    safeIntValue2 = 1;
                    i = 0;
                    NavBarSettingsValueProxy.setNavState(context, 1);
                    i2 = 1;
                }
            } else {
                i2 = 1;
                i = 0;
                NavBarSettingsValueProxy.setSwipeUpGestureKeysMode(context, safeIntValue5);
            }
            if (RealmeFeatureOption.isGestureUpRemoved()) {
                if (safeIntValue4 == 0) {
                    NavBarSettingsValueProxy.setNavState(context, i);
                } else {
                    NavBarSettingsValueProxy.setNavState(context, i2);
                }
            }
        }
        if (safeIntValue3 != -1) {
            if (safeIntValue3 == 2) {
                NavBarSettingsValueProxy.setVirtualKeyCombinationType(context, i);
            } else if (safeIntValue3 == 3) {
                NavBarSettingsValueProxy.setVirtualKeyCombinationType(context, 1);
            } else {
                NavBarSettingsValueProxy.setVirtualKeyCombinationType(context, safeIntValue3);
            }
        }
        if (safeIntValue7 != -1) {
            NavBarSettingsValueProxy.setSwipeUpGestureBarSuspendEnable(context, safeIntValue7);
        }
        if (safeIntValue4 != -1) {
            NavBarSettingsValueProxy.setVirtualKeyHideEnable(context, safeIntValue4);
            if (NavBarFeatureOption.isGestureNavigationDisable()) {
                if (safeIntValue4 == 0) {
                    NavBarSettingsValueProxy.setNavState(context, 0);
                } else {
                    NavBarSettingsValueProxy.setNavState(context, 1);
                }
            }
        }
        if (safeIntValue8 != -1) {
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(context, safeIntValue8);
        }
        if (safeIntValue9 != -1) {
            NavBarSettingsValueProxy.setSwipeSideGestureMistouchPreventionEnable(context, safeIntValue9);
        }
        if (safeIntValue6 != -1) {
            NavBarSettingsValueProxy.setSwipeUpGestureBarType(context, safeIntValue6);
        }
        if (safeIntValue2 != -1) {
            NavBarSettingsValueProxy.setNavState(context, safeIntValue2);
        }
        if (safeIntValue10 != -1) {
            NavBarSettingsValueProxy.setSwipeSideGestureBarType(context, safeIntValue10);
        }
        if (safeIntValue11 != -1) {
            NavBarSettingsValueProxy.setSwipeSideEnableSwitchApp(context, safeIntValue11);
        }
        if (safeIntValue12 != -1) {
            NavBarSettingsValueProxy.setSwipeSideEnableBackVibrate(context, safeIntValue12);
        }
        if (safeIntValue != -1 && safeIntValue == 1) {
            NavBarSettingsValueProxy.setNavState(context, 3);
        }
        if (!FeatureOption.isGestureUpFollowScreenRotation() || safeIntValue13 == -1) {
            return;
        }
        NavBarSettingsValueProxy.setSwipeUpGestureFollowScreenRotationType(context, safeIntValue13);
    }
}
