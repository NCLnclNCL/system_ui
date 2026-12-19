package com.coloros.systemui.common.settingsvalue;

import android.content.Context;
import android.os.UserManager;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.navbar.NavigationBarStatisticUtil;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarSettingsValueProxy extends AbsSettingsValueProxy {
    public static final int DISPLAY_AUTO_HIDE_VIRTUAL_KEY_TOAST_TIMES = 5;
    public static final int GESTURE_UP_ENTER_LANDSCAPE_TIPS_NUMBER_INIT = 3;
    public static final int GESTURE_UP_ENTER_LANDSCAPE_TIPS_NUMBER_ZERO = 0;
    private static final String IMMERSIVE_MODE_CONFIRMED = "confirmed";
    public static final int IN_FINGER_PRINT_LOCK_PAGE = 1;
    public static final String KEY_DISPLAY_AUTO_HIDE_VIRTUAL_KEY_TOAST_TIMES = "display_auto_hide_virtual_key_toast_times";
    public static final String KEY_ENTER_FINGER_PRINT_LOCK_PAGE = "enter_finger_print_lock_page";
    public static final String KEY_GESTURE_UP_ENTER_LANDSCAPE_TIPS_NUMBER = "up_gesture_enter_landscape_tips_num";
    private static final String KEY_IMMERSIVE_MODE = "immersive_mode_confirmations";
    public static final String KEY_NAV_BAR_HIDE_STATE = "manual_hide_navigationbar";
    public static final String KEY_NAV_BAR_IMMERSIVE = "nav_bar_immersive";
    public static final String KEY_NAV_STATE = "hide_navigationbar_enable";
    public static final String KEY_SWIPE_SIDE_GESTURE_BACK_VIBRATE_ENABLE = "gesture_side_back_vibrate_enable";
    public static final String KEY_SWIPE_SIDE_GESTURE_BAR_TYPE = "gesture_side_hide_bar_prevention_enable";
    public static final String KEY_SWIPE_SIDE_GESTURE_HAS_FEATURE = "has_feature_gesture_side";
    public static final String KEY_SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE = "gesture_mistouch_prevention_side_enable";
    public static final String KEY_SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE = "gesture_mistouch_switch_app_enable";
    public static final String KEY_SWIPE_UP_GESTURE_BAR_SUSPENDED_ENABLE = "gesture_bar_mode_suspended";
    public static final String KEY_SWIPE_UP_GESTURE_BAR_TYPE = "hide_gesture_bar_enable";
    public static final String KEY_SWIPE_UP_GESTURE_KEYS_MODE = "settings_gesture_keys_mode";
    public static final String KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE = "gesture_mistouch_prevention_enable";
    public static final String KEY_SWIPE_UP_GESTURE_ROTATION_TYPE = "follow_rotation_gesture_bar_enable";
    public static final String KEY_VIRTUAL_KEY_COMBINATION_TYPE = "settings_navigation_bar_combination";
    public static final String KEY_VIRTUAL_KEY_HIDE_ENABLE = "nav_bar_hide_enable";
    public static final int NAV_BAR_HIDE_STATE_HIDE = 1;
    public static final int NAV_BAR_HIDE_STATE_SHOW = 0;
    public static final int NAV_BAR_IMMERSIVE_DISABLE = 0;
    public static final int NAV_BAR_IMMERSIVE_ENABLE = 1;
    public static final int NAV_STATE_SWIPE_SIDE_GESTURE = 3;
    public static final int NAV_STATE_SWIPE_UP_GESTURE = 2;
    public static final int NAV_STATE_VIRTUAL_KEY = 0;
    public static final int NAV_STATE_VIRTUAL_KEY_AND_HIDE = 1;
    public static final int NAV_TYPE_SWIPE_SIDE_GESTURE = 2;
    public static final int NAV_TYPE_SWIPE_UP_GESTURE = 1;
    public static final int NAV_TYPE_VIRTUAL_KEY = 0;
    public static final int NOT_IN_FINGER_PRINT_LOCK_PAGE = 0;
    public static final int POSITION_LEFT = 0;
    public static final int POSITION_NONE = -1;
    public static final int POSITION_RIGHT = 1;
    public static final int SWIPE_SIDE_GESTURE_BACK_VIBRATE_DISABLE = 0;
    public static final int SWIPE_SIDE_GESTURE_BACK_VIBRATE_ENABLE = 1;
    public static final int SWIPE_SIDE_GESTURE_BAR_TYPE_HIDE = 1;
    public static final int SWIPE_SIDE_GESTURE_BAR_TYPE_SUSPEND = 0;
    public static final int SWIPE_SIDE_GESTURE_HAS_FEATURE = 1;
    public static final int SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_DISABLE = 0;
    public static final int SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE = 1;
    public static final int SWIPE_SIDE_GESTURE_SWITCH_APP_DISABLE = 0;
    public static final int SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE = 1;
    public static final int SWIPE_UP_GESTURE_BAR_HIDE = 1;
    public static final int SWIPE_UP_GESTURE_BAR_OCCUPY = 2;
    public static final int SWIPE_UP_GESTURE_BAR_SUSPEND = 0;
    public static final int SWIPE_UP_GESTURE_BAR_SUSPENDED_DISABLE = 1;
    public static final int SWIPE_UP_GESTURE_BAR_SUSPENDED_ENABLE = 0;
    public static final int SWIPE_UP_GESTURE_FOLLOW_ROTATION_DISABLE = 0;
    public static final int SWIPE_UP_GESTURE_FOLLOW_ROTATION_ENBALE = 1;
    public static final int SWIPE_UP_GESTURE_KEYS_MODE_BACK_HOME_BACK = 2;
    public static final int SWIPE_UP_GESTURE_KEYS_MODE_BACK_HOME_RECENT = 3;
    public static final int SWIPE_UP_GESTURE_KEYS_MODE_ONLY_HOME_RECENT = 1;
    public static final int SWIPE_UP_GESTURE_KEYS_MODE_RECENT_HOME_BACK = 0;
    public static final int SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_DISABLE = 0;
    public static final int SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE = 1;
    private static final String TAG = "NavBarSettingsValueProxy";
    public static final int VIRTUAL_KEY_COMBINATION_TYPE_ORIGINAL_GESTURE_LEFT = 2;
    public static final int VIRTUAL_KEY_COMBINATION_TYPE_ORIGINAL_GESTURE_RIGHT = 3;
    public static final int VIRTUAL_KEY_COMBINATION_TYPE_RECENT_LEFT_OF_HOME = 0;
    public static final int VIRTUAL_KEY_COMBINATION_TYPE_RECENT_RIGHT_OF_HOME = 1;
    public static final int VIRTUAL_KEY_ENABLE = 1;
    public static final int VIRTUAL_KEY_HIDE_DISABLE = 0;

    public static int getNavType(Context context) {
        int navState = getNavState(context);
        if (navState == 0 || navState == 1) {
            return 0;
        }
        if (navState != 2) {
            return navState != 3 ? -1 : 2;
        }
        return 1;
    }

    public static void setNavState(Context context, int i) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "setNavState:" + i);
        if (i == 0 || i == 1 || i == 2 || i == 3) {
            setSecureIntValue(context, KEY_NAV_STATE, i);
            NavigationBarStatisticUtil.collectSideGestureUsage(context, i);
        }
    }

    public static int getNavState(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_NAV_STATE, -1);
        if (secureIntValue == 0 || secureIntValue == 1 || secureIntValue == 2 || secureIntValue == 3) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setNavBarHideState(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_NAV_BAR_HIDE_STATE, i);
        }
    }

    public static int getNavBarHideState(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_NAV_BAR_HIDE_STATE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setNavBarImmersiveEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_NAV_BAR_IMMERSIVE, i);
        }
    }

    public static int getNavBarImmersiveEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_NAV_BAR_IMMERSIVE, 0);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setVirtualKeyCombinationType(Context context, int i) {
        if (i == 0 || i == 1 || i == 2 || i == 3) {
            setSecureIntValue(context, KEY_VIRTUAL_KEY_COMBINATION_TYPE, i);
        }
    }

    public static int getVirtualKeyCombinationType(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_VIRTUAL_KEY_COMBINATION_TYPE, -1);
        if (secureIntValue == 0 || secureIntValue == 1 || secureIntValue == 2 || secureIntValue == 3) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setVirtualKeyHideEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_VIRTUAL_KEY_HIDE_ENABLE, i);
        }
    }

    public static int getVirtualKeyHideEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_VIRTUAL_KEY_HIDE_ENABLE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSwipeUpGestureKeysMode(Context context, int i) {
        if (i == 0 || i == 1 || i == 2 || i == 3) {
            setSecureIntValue(context, KEY_SWIPE_UP_GESTURE_KEYS_MODE, i);
        }
    }

    public static int getSwipeUpGestureKeysMode(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_UP_GESTURE_KEYS_MODE, -1);
        if (secureIntValue == 0 || secureIntValue == 1 || secureIntValue == 2 || secureIntValue == 3) {
            return secureIntValue;
        }
        return 2;
    }

    public static void setSwipeUpGestureBarType(Context context, int i) {
        if (i == 0 || i == 1 || i == 2) {
            setSecureIntValue(context, KEY_SWIPE_UP_GESTURE_BAR_TYPE, i);
        }
    }

    public static int getSwipeUpGestureBarType(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_UP_GESTURE_BAR_TYPE, -1);
        if (secureIntValue == 0 || secureIntValue == 1 || secureIntValue == 2) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSwipeUpGestureBarSuspendEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SWIPE_UP_GESTURE_BAR_SUSPENDED_ENABLE, i);
        }
    }

    public static int getSwipeUpGestureBarSuspendEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_UP_GESTURE_BAR_SUSPENDED_ENABLE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSwipeUpGestureMistouchPreventionEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE, i);
        }
    }

    public static int getSwipeUpGestureMistouchPreventionEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSwipeSideGestureMistouchPreventionEnable(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE, i);
        }
    }

    public static int getSwipeSideGestureMistouchPreventionEnable(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_MISTOUCH_PREVENTION_ENABLE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSwipeSideGestureBarType(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_BAR_TYPE, i);
        }
    }

    public static int getSwipeSideEnableSwitchApp(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSwipeSideEnableSwitchApp(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_SWITCH_APP_ENABLE, i);
        }
    }

    public static int getSwipeSideEnableBackVibrate(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_BACK_VIBRATE_ENABLE, 0);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setSwipeSideEnableBackVibrate(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_BACK_VIBRATE_ENABLE, i);
        }
    }

    public static int getSwipeSideGestureBarType(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_SIDE_GESTURE_BAR_TYPE, -1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    public static void setUpGestureEnterLandScapeTipsNumber(Context context, int i) {
        setSecureIntValue(context, KEY_GESTURE_UP_ENTER_LANDSCAPE_TIPS_NUMBER, i);
    }

    public static int getUpGestureEnterLandScapeTipsNumber(Context context) {
        return getSecureIntValue(context, KEY_GESTURE_UP_ENTER_LANDSCAPE_TIPS_NUMBER, -1);
    }

    public static void setDisplayAutoHideVirtualKeyToastTimes(Context context, int i) {
        setSecureIntValue(context, KEY_DISPLAY_AUTO_HIDE_VIRTUAL_KEY_TOAST_TIMES, i);
    }

    public static int getDisplayAutoHideVirtualKeyToastTimes(Context context) {
        return getSecureIntValue(context, KEY_DISPLAY_AUTO_HIDE_VIRTUAL_KEY_TOAST_TIMES, -1);
    }

    public static int getEnterFingerPrintLockPageState(Context context) {
        int systemIntValue = getSystemIntValue(context, KEY_ENTER_FINGER_PRINT_LOCK_PAGE, -1);
        if (systemIntValue == 0 || systemIntValue == 1) {
            return systemIntValue;
        }
        return -1;
    }

    public static void setSwipeUpGestureFollowScreenRotationType(Context context, int i) {
        if (i == 0 || i == 1) {
            setSecureIntValue(context, KEY_SWIPE_UP_GESTURE_ROTATION_TYPE, i);
            setUpGestureEnterLandScapeTipsNumber(context, 3);
        }
    }

    public static int getSwipeUpGestureFollowScreenRotationType(Context context) {
        int secureIntValue = getSecureIntValue(context, KEY_SWIPE_UP_GESTURE_ROTATION_TYPE, 1);
        if (secureIntValue == 0 || secureIntValue == 1) {
            return secureIntValue;
        }
        return -1;
    }

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
        if (getNavState(context) == -1) {
            if (context.getUserId() != 0 && !FeatureOption.isOppoVersionExp() && (UserManager.get(context).getUserInfo(context.getUserId()).isGuest() || ColorOSSystemUiManager.getInstance().getStatusBar().getUserSetup())) {
                setNavState(context, 3);
            } else {
                setNavState(context, 0);
                if (getVirtualKeyCombinationType(context) == -1) {
                    setVirtualKeyCombinationType(context, CustomizeFeatureOption.isVirtualkeyRecentRightOfHome() ? 1 : 0);
                }
            }
        }
        if (getVirtualKeyCombinationType(context) == -1) {
            setVirtualKeyCombinationType(context, CustomizeFeatureOption.isVirtualkeyRecentRightOfHome() ? 1 : 0);
        }
        if (getVirtualKeyCombinationType(context) == 2) {
            setVirtualKeyCombinationType(context, 0);
        } else if (getVirtualKeyCombinationType(context) == 3) {
            setVirtualKeyCombinationType(context, 1);
        }
        if (getVirtualKeyHideEnable(context) == -1) {
            setVirtualKeyHideEnable(context, 0);
        }
        if (getNavBarHideState(context) == -1) {
            if (FeatureOption.isOppoVersionExp()) {
                setNavBarHideState(context, 0);
            } else {
                setNavBarHideState(context, 1);
            }
        }
        if (getNavState(context) == 2) {
            if (getSwipeUpGestureKeysMode(context) == -1 || getSwipeUpGestureKeysMode(context) == 1) {
                setSwipeUpGestureKeysMode(context, 2);
                setNavState(context, 3);
            } else if (!FeatureOption.isGestureUpMore() && (getSwipeUpGestureKeysMode(context) == 0 || getSwipeUpGestureKeysMode(context) == 3)) {
                setSwipeUpGestureKeysMode(context, 2);
                setNavState(context, 0);
                if (getVirtualKeyHideEnable(context) == 0) {
                    setNavState(context, 0);
                } else {
                    setNavState(context, 1);
                }
            }
        }
        if (RealmeFeatureOption.isGestureUpRemoved() && getNavState(context) == 2) {
            if (getVirtualKeyHideEnable(context) == 0) {
                setNavState(context, 0);
            } else {
                setNavState(context, 1);
            }
        }
        if (getSwipeUpGestureBarType(context) == -1) {
            setSwipeUpGestureBarType(context, 0);
        }
        if (getSwipeUpGestureBarSuspendEnable(context) == -1) {
            setSwipeUpGestureBarSuspendEnable(context, 0);
        }
        if (getSwipeUpGestureMistouchPreventionEnable(context) == -1) {
            setSwipeUpGestureMistouchPreventionEnable(context, 1);
        }
        if (getSwipeSideGestureBarType(context) == -1) {
            setSwipeSideGestureBarType(context, 0);
        }
        if (getSwipeSideGestureMistouchPreventionEnable(context) == -1) {
            setSwipeSideGestureMistouchPreventionEnable(context, 1);
        }
        if (getSwipeSideEnableSwitchApp(context) == -1) {
            setSwipeSideEnableSwitchApp(context, 0);
        }
        if (getSwipeSideEnableBackVibrate(context) == -1) {
            setSwipeSideEnableBackVibrate(context, 0);
        }
        if (getUpGestureEnterLandScapeTipsNumber(context) == -1) {
            setUpGestureEnterLandScapeTipsNumber(context, 3);
        }
        if (getDisplayAutoHideVirtualKeyToastTimes(context) == -1) {
            setDisplayAutoHideVirtualKeyToastTimes(context, 5);
        }
        if (IMMERSIVE_MODE_CONFIRMED.equals(getSecureStringValue(context, KEY_IMMERSIVE_MODE))) {
            return;
        }
        setSecureStringValue(context, KEY_IMMERSIVE_MODE, IMMERSIVE_MODE_CONFIRMED);
    }
}
