package com.coloros.systemui.notification.aon;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class AonAppListSettingsValueProxy extends AbsSettingsValueProxy {
    public static final String SMART_ANTI_VOYEUR_APP_LIST = "smart_anti_voyeur_app_list";

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static String getAonAppList(Context context) {
        return getSecureStringValue(context, SMART_ANTI_VOYEUR_APP_LIST);
    }
}
