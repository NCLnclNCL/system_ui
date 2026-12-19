package com.coloros.systemui.common.settingsvalue;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class LockDeadSettingsValueProxy extends AbsSettingsValueProxy {
    private static final String LOCK_DEAD_STATE = "lock_dead_state";
    public static final int SWITCH_STATE_OFF = 0;
    public static final int SWITCH_STATE_ON = 1;

    @Override // com.coloros.systemui.common.settingsvalue.AbsSettingsValueProxy
    protected void checkValidity(Context context) {
    }

    public static int getLockDeadState(Context context) {
        return getSecureIntValue(context, LOCK_DEAD_STATE, 0);
    }
}
