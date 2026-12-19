package com.coloros.systemui.navbar.proxy;

import android.content.Context;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.recovery.AbsRecoveryProxy;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.utils.NavBarDataCommon;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarRecoveryProxy extends AbsRecoveryProxy {
    @Override // com.coloros.systemui.common.recovery.AbsRecoveryProxy
    protected void doRecoveryOperation(Context context) {
        NavBarSettingsValueProxy.setNavState(context, FeatureOption.isOppoVersionExp() ? 0 : 3);
        NavBarSettingsValueProxy.setVirtualKeyCombinationType(context, CustomizeFeatureOption.isVirtualkeyRecentRightOfHome() ? 1 : 0);
        NavBarSettingsValueProxy.setVirtualKeyHideEnable(context, 0);
        NavBarSettingsValueProxy.setSwipeUpGestureKeysMode(context, 2);
        NavBarSettingsValueProxy.setSwipeUpGestureBarType(context, 0);
        NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(context, 1);
        NavBarSettingsValueProxy.setSwipeSideGestureBarType(context, 0);
        NavBarSettingsValueProxy.setSwipeSideGestureMistouchPreventionEnable(context, 1);
        NavBarSettingsValueProxy.setUpGestureEnterLandScapeTipsNumber(context, 3);
        NavBarSettingsValueProxy.setSwipeSideEnableSwitchApp(context, 0);
        NavBarSettingsValueProxy.setSwipeSideEnableBackVibrate(context, 0);
        NavBarSettingsValueProxy.setDisplayAutoHideVirtualKeyToastTimes(context, 5);
        if (FeatureOption.isGestureUpFollowScreenRotation()) {
            NavBarSettingsValueProxy.setSwipeUpGestureFollowScreenRotationType(context, 1);
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(context, 1);
            NavBarDataCommon.setInt(context, NavBarSettingsValueProxy.KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE, 1);
        }
    }
}
