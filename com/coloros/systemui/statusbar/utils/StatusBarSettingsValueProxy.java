package com.coloros.systemui.statusbar.utils;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarSettingsValueProxy extends AbsSettingsValueProxy {
    public static final String KEY_NOTIFICATION_PROMPT_MODE = "notification_prompt_mode";
    public static final String KEY_PRIMARY_SLOT = "oppo_multi_sim_network_primary_slot";
    public static final int NOTIFICATION_PROMPT_MODE_OFF = 0;
    public static final int NOTIFICATION_PROMPT_MODE_ON = 1;
    public static final int PRIMARY_SLOT_MAIN = 0;
    public static final int PRIMARY_SLOT_SUB = 1;

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getNotificationPromptModeState(Context context) {
        return getSecureIntValue(context, KEY_NOTIFICATION_PROMPT_MODE, 0);
    }

    public static void setNotificationPromptModeState(Context context, int i) {
        setSecureIntValue(context, KEY_NOTIFICATION_PROMPT_MODE, i);
    }

    public static int getPrimarySlotState(Context context) {
        return getGlobalIntValue(context, KEY_PRIMARY_SLOT, 0);
    }

    public static void setPrimarySlotState(Context context, int i) {
        setGlobalIntValue(context, KEY_PRIMARY_SLOT, i);
    }
}
