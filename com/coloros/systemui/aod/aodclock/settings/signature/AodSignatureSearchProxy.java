package com.coloros.systemui.aod.aodclock.settings.signature;

import android.content.Context;
import com.android.systemui.R;
import com.color.settingslib.provider.ColorSearchIndexableResource;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.settings.AodSignatureSettingActivity;
import com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class AodSignatureSearchProxy extends AbsSettingsSearchProxy {
    private static final String TARGET_ACTION = "oppo.intent.action.AOD_SIGNATURE_SETTING_PREVIEW";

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
        return new int[]{R.string.aod_signature};
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public String getTargetClass() {
        return AodSignatureSettingActivity.class.getName();
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public ColorSearchIndexableResource getResData(int i) {
        return new ColorSearchIndexableResource(i, R.xml.aod_signature_settings, null, R.drawable.settings_brightness_ic);
    }

    @Override // com.coloros.systemui.common.settings.search.AbsSettingsSearchProxy
    public boolean isEnable(Context context) {
        return RealmeFeatureOption.isRealme() && AodFeatureOptions.isSupportAod() && !AodFeatureOptions.isSupportRamLessAod();
    }
}
