package com.coloros.systemui.notification.envelope.settings;

import android.content.Context;
import com.android.systemui.R;
import com.color.settingslib.provider.ColorSearchIndexableResource;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeSettingsSearchProxy extends AbsSettingsSearchProxy {
    private static final String TARGET_ACTION = "oppo.intent.action.ENVELOP_SETTINGS";

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public Map<String, Boolean> getKeyMap(Context context) {
        return null;
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetAction() {
        return TARGET_ACTION;
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public int[] getScreenTitle() {
        return new int[]{R.string.envelope_settings_assit_name};
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetClass() {
        return EnvelopeSettingsActivity.class.getName();
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public ColorSearchIndexableResource getResData(int i) {
        return new ColorSearchIndexableResource(i, R.xml.envelope_settings_main, null, R.drawable.settings_smart_convenient);
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public boolean isEnable(Context context) {
        return !FeatureOption.isOppoVersionExp();
    }
}
