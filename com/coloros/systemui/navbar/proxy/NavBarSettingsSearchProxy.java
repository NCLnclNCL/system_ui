package com.coloros.systemui.navbar.proxy;

import android.content.Context;
import com.android.systemui.R;
import com.color.settingslib.provider.ColorSearchIndexableResource;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.settings.NavigationBarSettingsActivity;
import com.coloros.systemui.navbar.settings.NavigationBarSettingsFragment;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarSettingsSearchProxy extends AbsSettingsSearchProxy {
    private static final String KEY_GESTURE_SIDE_ENABLE_BACK_VIBRATE = "gesture_side_enable_back_vibrate";
    private static final String KEY_GESTURE_SIDE_ENABLE_SWITCH_APP = "gesture_side_enable_switch_app_key";
    private static final String KEY_GESTURE_SIDE_HIDE_GUIDE_BAR = "gesture_side_hide_guide_bar_key";
    private static final String KEY_GESTURE_SIDE_MISTOUCH_PREVENTION = "gesture_side_mistouch_prevention_key";
    private static final String KEY_GESTURE_UP_HIDE_GUIDE_BAR = "gesture_up_hide_guide_bar_key";
    private static final String KEY_GESTURE_UP_MISTOUCH_PREVENTION = "gesture_up_mistouch_prevention_key";
    private static final String KEY_NAV_TYPE_GESTURE_SIDE = "nav_type_gesture_side_key";
    private static final String KEY_NAV_TYPE_GESTURE_UP = "nav_type_gesture_up_key";
    private static final String KEY_NAV_TYPE_MORE = "nav_type_more_key";
    private static final String KEY_NAV_TYPE_VIRTUAL_KEY = "nav_type_nav_virtual_key";
    private static final String KEY_VIRTUAL_KEY_HIDE_VIRTUAL_KEY = "virtual_key_hide_virtual_key_key";
    private static final String[] NonSearch = {NavigationBarSettingsFragment.KEY_NAV_TYPE_PREF, NavigationBarSettingsFragment.KEY_VIRTUAL_KEY_COMBINATION_PREF, NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_PREF};
    private static final String TARGET_ACTION = "oppo.intent.action.NAVIGATION_BAR_SETTINGS";

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetAction() {
        return TARGET_ACTION;
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public int[] getScreenTitle() {
        return new int[]{R.string.oppo_navigation_bar_settings_title};
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetClass() {
        return NavigationBarSettingsActivity.class.getName();
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public ColorSearchIndexableResource getResData(int i) {
        return new ColorSearchIndexableResource(i, R.xml.navbar_navigation_bar_settings_main, null, R.drawable.settings_smart_convenient);
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public Map<String, Boolean> getKeyMap(Context context) {
        HashMap map = new HashMap();
        boolean z = false;
        for (String str : NonSearch) {
            map.put(str, false);
        }
        map.put("singlehand_enable_switch_app_key", Boolean.valueOf(RealmeFeatureOption.isRealme()));
        boolean zIsGestureUpFollowScreenRotation = FeatureOption.isGestureUpFollowScreenRotation();
        boolean z2 = NavBarSettingsValueProxy.getSwipeUpGestureFollowScreenRotationType(context) == 1;
        boolean z3 = !NavBarFeatureOption.isGestureNavigationDisable();
        map.put("nav_type_nav_virtual_key", Boolean.valueOf(z3));
        map.put("nav_type_gesture_side_key", Boolean.valueOf(z3));
        if (RealmeFeatureOption.isGestureUpRemoved() || !FeatureOption.isOppoVersionExp()) {
            map.put("nav_type_more_key", false);
        } else {
            map.put("nav_type_more_key", Boolean.valueOf(z3));
        }
        if (RealmeFeatureOption.isGestureUpRemoved()) {
            map.put("nav_type_gesture_up_key", false);
        } else {
            map.put("nav_type_gesture_up_key", Boolean.valueOf(z3));
        }
        int navType = NavBarSettingsValueProxy.getNavType(context);
        map.put("virtual_key_hide_virtual_key_key", Boolean.valueOf(navType == 0));
        map.put("gesture_up_hide_guide_bar_key", Boolean.valueOf(navType == 1));
        map.put("gesture_up_mistouch_prevention_key", Boolean.valueOf(z2 && navType == 1));
        map.put("gesture_side_hide_guide_bar_key", Boolean.valueOf(navType == 2));
        map.put("gesture_side_mistouch_prevention_key", Boolean.valueOf(navType == 2));
        map.put("gesture_side_enable_switch_app_key", Boolean.valueOf(navType == 2));
        map.put(NavigationBarSettingsFragment.KEY_GESTURE_UP_FOLLOW_SCREEN_ROTATION, Boolean.valueOf(zIsGestureUpFollowScreenRotation && navType == 2));
        if (RealmeFeatureOption.isGestureUpRemoved()) {
            map.put("gesture_up_hide_guide_bar_key", false);
            map.put("gesture_up_mistouch_prevention_key", false);
        } else {
            map.put("gesture_up_hide_guide_bar_key", Boolean.valueOf(navType == 1));
            map.put("gesture_up_mistouch_prevention_key", Boolean.valueOf(navType == 1));
        }
        int hapticFeedbackState = CommonSettingsValueProxy.getHapticFeedbackState(context);
        if (navType == 2 && hapticFeedbackState == 1) {
            z = true;
        }
        map.put("gesture_side_enable_back_vibrate", Boolean.valueOf(z));
        return map;
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public boolean isEnable(Context context) {
        return NavBarFeatureOption.isNavSupport();
    }
}
