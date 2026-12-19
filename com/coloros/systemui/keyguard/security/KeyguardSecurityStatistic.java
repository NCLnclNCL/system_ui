package com.coloros.systemui.keyguard.security;

import android.content.Context;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardSecurityStatistic {
    private static final String CODE_KEYGUARD_PWD_CHECK_RESULT = "check_result";
    private static final String CODE_KEYGUARD_PWD_SECURITY_MODE = "security_mode";
    public static final String CODE_SECURITY_MODE_LOCKDEAD = "lock_dead";
    public static final String CODE_SECURITY_MODE_NUMERIC = "numeric";
    public static final String CODE_SECURITY_MODE_PASSWORD = "password";
    public static final String CODE_SECURITY_MODE_PATTERN = "pattern";
    public static final String CODE_SECURITY_MODE_PIN = "pin";
    public static final String CODE_SECURITY_MODE_PIN_SIX = "pin_six";
    public static final String CODE_SECURITY_MODE_SIM_PIN = "sim_pin";
    public static final String CODE_SECURITY_MODE_SIM_PUK = "sim_puk";
    private static final float EXPANSION_HIDDEN = 1.0f;
    private static final float EXPANSION_VISIBLE = 0.0f;

    public static void sendOnKeyguardUnlock(Context context) {
        if (KeyguardUtils.isDefaultKeyguardInSettings(context)) {
            KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_UNLOCK_WITH_DEFAULT);
        } else {
            KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_UNLOCK_WITH_NOT_DEFAULT);
        }
    }

    public static void sendOnBackPressed(Context context, int i) {
        String str;
        if (i != 1) {
            str = i != 3 ? KeyguardStatistic.EVENT_VIRTUAL_BACK_BUTTON_IN_SECURITY_VIEW : KeyguardStatistic.EVENT_KEYBOARD_BACK_BUTTON_IN_SECURITY_VIEW;
        } else {
            str = KeyguardStatistic.EVENT_PHYSICAL_BACK_BUTTON_IN_SECURITY_VIEW;
        }
        KeyguardStatistic.sendEventData(context, str);
    }

    public static void sendOnPasswordChecked(Context context, boolean z, String str) {
        HashMap map = new HashMap();
        map.put(CODE_KEYGUARD_PWD_CHECK_RESULT, z ? "true" : "false");
        map.put(CODE_KEYGUARD_PWD_SECURITY_MODE, str);
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_CHECK_INPUTED_PWD_IN_SECURITY_VIEW, map);
    }

    public static void sendOnClickEmergencyButton(Context context) {
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_EMERGENCY_BUTTON_IN_SECURITY_VIEW);
    }

    public static void sendOnPwdLockout(Context context) {
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_VERIFY_PWD_ATTEMPT_LOCKOUT);
    }

    public static void sendOnNeedVerifyWhenReboot(Context context) {
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_NEEDS_VERIFY_PWD_WHEN_REBOOTED);
    }

    public static void sendOnNeedVerifyWhenTimeout(Context context) {
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_NEEDS_VERIFY_PWD_BEYOND_72_HOURS);
    }

    public static void sendOnUnlockByFingerprint(Context context) {
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_CHECK_FP_IN_SECURITY_VIEW);
    }

    public static void sendOnUnlockByFingerprintLockout(Context context) {
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_CHECK_FP_ATTEMPT_LOCKOUT);
    }

    public static void sendOnMoveToNormalView(Context context, float f, float f2) {
        if (f != 1.0f || f2 <= 0.0f || f2 >= 1.0f) {
            return;
        }
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_MOVE_TO_NORMAL_VIEW_IN_SECURITY_VIEW);
    }

    public static void sendRebootState(Context context, Map<String, String> map) {
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_KEYGUARD_REBOOT_STATE, map);
    }
}
