package com.coloros.systemui.keyguard.lockdead;

import android.content.Context;
import android.provider.Settings;
import com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager;

/* JADX INFO: loaded from: classes2.dex */
public final class LockDeadUtil {
    private static final String LOCK_DEAD_STATE = "lock_dead_state";
    private static final String SETTINGS_FIND_PHONE_LEAVE_NUM = "find_phone_leave_num";
    private static boolean sIsLockDeadState = false;

    private LockDeadUtil() {
    }

    public static void closeLockDeadState(Context context) {
        Settings.Secure.putInt(context.getContentResolver(), LOCK_DEAD_STATE, 0);
        sIsLockDeadState = false;
    }

    public static void updateLockDeadState(Context context) {
        try {
            boolean z = true;
            if (1 != Settings.Secure.getInt(context.getContentResolver(), LOCK_DEAD_STATE, 0)) {
                z = false;
            }
            sIsLockDeadState = z;
        } catch (Exception unused) {
            sIsLockDeadState = false;
        }
    }

    public static boolean isLockDeadState() {
        return sIsLockDeadState || KeyguardCustomizeManager.getInstance().needLockDeadByMdm();
    }

    public static String getLockDeadPhone(Context context) {
        try {
            return Settings.Secure.getString(context.getContentResolver(), SETTINGS_FIND_PHONE_LEAVE_NUM);
        } catch (Exception unused) {
            return null;
        }
    }
}
