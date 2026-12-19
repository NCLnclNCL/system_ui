package com.coloros.systemui.navbar.proxy;

import android.content.Context;
import com.android.systemui.R;
import com.color.settingslib.provider.ColorSearchIndexableResource;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.settings.MoreNavigationModeSettingActivity;
import com.coloros.systemui.navbar.settings.NavigationBarSettingsFragment;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarSettingsSearchMoreProxy extends AbsSettingsSearchProxy {
    private static final String KEY_GESTURE_UP_HIDE_GUIDE_BAR = "gesture_up_hide_guide_bar_key";
    private static final String KEY_GESTURE_UP_MISTOUCH_PREVENTION = "gesture_up_mistouch_prevention_key";
    private static final String KEY_NAV_TYPE_GESTURE_UP = "nav_type_gesture_up_key";
    private static final String[] NonSearch = {NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_PREF};
    private static final String TARGET_ACTION = "oppo.intent.action.NAVIGATION_BAR_SETTINGS_MORE";

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetAction() {
        return TARGET_ACTION;
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public int[] getScreenTitle() {
        return new int[]{R.string.oppo_navigation_bar_settings_title, R.string.oppo_navigation_bar_settings_more_nav_mode_title};
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetClass() {
        return MoreNavigationModeSettingActivity.class.getName();
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public ColorSearchIndexableResource getResData(int i) {
        return new ColorSearchIndexableResource(i, R.xml.navbar_more_nav_mode_settings, null, R.drawable.settings_smart_convenient);
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public Map<String, Boolean> getKeyMap(Context context) {
        HashMap map = new HashMap();
        boolean z = false;
        for (String str : NonSearch) {
            map.put(str, false);
        }
        boolean zIsGestureUpFollowScreenRotation = FeatureOption.isGestureUpFollowScreenRotation();
        boolean z2 = NavBarSettingsValueProxy.getSwipeUpGestureFollowScreenRotationType(context) == 1;
        boolean z3 = !NavBarFeatureOption.isGestureNavigationDisable();
        if (RealmeFeatureOption.isGestureUpRemoved()) {
            map.put("nav_type_gesture_up_key", false);
        } else {
            map.put("nav_type_gesture_up_key", Boolean.valueOf(z3));
        }
        int navType = NavBarSettingsValueProxy.getNavType(context);
        map.put(NavigationBarSettingsFragment.KEY_GESTURE_UP_FOLLOW_SCREEN_ROTATION, Boolean.valueOf(zIsGestureUpFollowScreenRotation && navType == 1));
        map.put("gesture_up_hide_guide_bar_key", Boolean.valueOf(navType == 1));
        if (z2 && navType == 1) {
            z = true;
        }
        map.put("gesture_up_mistouch_prevention_key", Boolean.valueOf(z));
        return map;
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public boolean isEnable(Context context) {
        return !RealmeFeatureOption.isGestureUpRemoved() && NavBarFeatureOption.isNavSupport() && FeatureOption.isOppoVersionExp();
    }
}
