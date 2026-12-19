package com.coloros.systemui.notification.proxy;

import android.content.Context;
import com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationSettingsValueProxy extends AbsSettingsValueProxy {
    public static final String GLOBAL_DELETE_SOUND = "global_delete_sound";
    public static final int GOLBAL_DELETE_SOUND_OFF = 0;
    public static final int GOLBAL_DELETE_SOUND_ON = 1;
    public static final String OPPO_STATUS_BAR_ENABLE_WHEN_LOCK = "oppo_status_bar_enable_when_lock";
    public static final int PANEL_PULL_DOWN_WHEN_LOCK_DISABLE = 0;
    public static final int PANEL_PULL_DOWN_WHEN_LOCK_ENABLE = 1;

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static boolean getPanelDisableWhenLock(Context context) {
        return getSystemIntValue(context, "oppo_status_bar_enable_when_lock", 1) == 0;
    }
}
