package com.coloros.systemui.stackdivider.proxy;

import android.content.Context;
import com.android.systemui.R;
import com.color.settingslib.provider.ColorSearchIndexableResource;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy;
import com.coloros.systemui.stackdivider.setting.SplitScreenSettingActivity;
import com.coloros.systemui.stackdivider.setting.SplitScreenSettingFragment;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenSettingSearchProxy extends AbsSettingsSearchProxy {
    private static final String TARGET_ACTION = "oppo.intent.action.SPLIT_SCREEN_SETTINGS";

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetAction() {
        return TARGET_ACTION;
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public int[] getScreenTitle() {
        return new int[]{R.string.oppo_setting_split_screen_title};
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetClass() {
        return SplitScreenSettingActivity.class.getName();
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public ColorSearchIndexableResource getResData(int i) {
        return new ColorSearchIndexableResource(i, R.xml.stack_divider_settings_main, null, R.drawable.oppo_split_screen_search_icon);
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public Map<String, Boolean> getKeyMap(Context context) {
        HashMap map = new HashMap();
        if (!(1 == SplitScreenSettingsValueProxy.getSplitScreenEnable(context))) {
            map.put(SplitScreenSettingFragment.KEY_DOUBLE_FINGER_SPLIT_SCREEN_SWITCH, false);
        }
        if (CustomizeFeatureOption.isOppoBusinessCustomSupport()) {
            boolean z = SplitScreenSettingsValueProxy.getEnterpriseDevelopmentSplitScreenDisable(context) == 1;
            map.put(SplitScreenSettingFragment.KEY_PREFERENCE_SCREEN, Boolean.valueOf(!z));
            map.put(SplitScreenSettingFragment.KEY_SPLIT_SCREEN_GUIDE, Boolean.valueOf(!z));
            map.put(SplitScreenSettingFragment.KEY_SPLIT_SCREEN_SWITCH, Boolean.valueOf(!z));
            map.put(SplitScreenSettingFragment.KEY_DOUBLE_FINGER_SPLIT_SCREEN_SWITCH, Boolean.valueOf(!z));
        }
        if (CustomizeFeatureOption.isForbidSplitscreen()) {
            map.put(SplitScreenSettingFragment.KEY_PREFERENCE_SCREEN, false);
            map.put(SplitScreenSettingFragment.KEY_SPLIT_SCREEN_GUIDE, false);
            map.put(SplitScreenSettingFragment.KEY_SPLIT_SCREEN_SWITCH, false);
            map.put(SplitScreenSettingFragment.KEY_DOUBLE_FINGER_SPLIT_SCREEN_SWITCH, false);
        }
        return map;
    }
}
