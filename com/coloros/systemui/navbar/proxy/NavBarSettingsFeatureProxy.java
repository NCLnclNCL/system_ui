package com.coloros.systemui.navbar.proxy;

import android.content.Context;
import androidx.annotation.NonNull;
import com.android.systemui.R;
import com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarSettingsFeatureProxy extends AbsSettingsFeatureProxy {
    private static final String ENTRANCE_PATH = "smart_convenient";
    public static final String MSG_ID = "nav_bar";
    private static final String TARGET_ACTION = "oppo.intent.action.NAVIGATION_BAR_SETTINGS";
    private static final String TITLE_RES_NAME = "oppo_navigation_gesture_guide_swipe_side_new_feature";

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    @NonNull
    public String getEntrancePath() {
        return ENTRANCE_PATH;
    }

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    @NonNull
    public String getMsgId() {
        return MSG_ID;
    }

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    @NonNull
    public String getTargetAction() {
        return TARGET_ACTION;
    }

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    @NonNull
    public String getTitleResName() {
        return TITLE_RES_NAME;
    }

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    public boolean isAvailable(Context context) {
        return false;
    }

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    @NonNull
    public String getPkgName(Context context) {
        return context.getPackageName();
    }

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    @NonNull
    public String getTitle(Context context) {
        return context.getString(R.string.oppo_navigation_gesture_guide_swipe_side_new_feature);
    }

    @Override // com.coloros.systemui.common.settingsfeature.AbsSettingsFeatureProxy
    @NonNull
    public String getTargetPkgName(Context context) {
        return context.getPackageName();
    }
}
