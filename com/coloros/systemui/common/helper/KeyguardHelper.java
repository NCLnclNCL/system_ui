package com.coloros.systemui.common.helper;

import android.content.Context;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.systemui.common.settingsvalue.LockDeadSettingsValueProxy;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardHelper {
    public static boolean isLockDeadState(Context context) {
        return LockDeadSettingsValueProxy.getLockDeadState(context) == 1;
    }

    public static boolean hasSecurityKeyguard() {
        return ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).isSecure();
    }

    public static boolean isDefaultKeyguardInSettings(Context context) {
        return KeyguardUtils.isDefaultKeyguardInSettings(context);
    }

    public static int getCurrentUserId() {
        return KeyguardUpdateMonitor.getCurrentUser();
    }
}
