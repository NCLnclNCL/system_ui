package com.coloros.systemui.keyguard.security;

import android.content.Context;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import com.android.internal.telephony.IccCardConstants;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardSecurityModel;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardSecurityModel {
    private static final int LENGTH_FOUR = 4;
    private static final int LENGTH_SIX = 6;
    private static final String TAG = "ColorKeyguardSecurityModel";

    public static KeyguardSecurityModel.SecurityMode getSecurityMode(Context context, LockPatternUtils lockPatternUtils) {
        KeyguardSecurityModel.SecurityMode securityModeInSimCard = getSecurityModeInSimCard(context);
        return securityModeInSimCard != KeyguardSecurityModel.SecurityMode.None ? securityModeInSimCard : getSecurityModeInSettings(context, lockPatternUtils);
    }

    private static KeyguardSecurityModel.SecurityMode getSecurityModeInSimCard(Context context) {
        SimStateHelper simStateHelper = SimStateHelper.getInstance(context);
        for (int i = 0; i < SimStateHelper.getPhoneCount(); i++) {
            int[] subId = SubscriptionManager.getSubId(i);
            if (subId != null && subId.length >= 1) {
                IccCardConstants.State simState = simStateHelper.getSimState(subId[0]);
                if (simState == IccCardConstants.State.PIN_REQUIRED) {
                    return KeyguardSecurityModel.SecurityMode.SimPin;
                }
                if (simState == IccCardConstants.State.PUK_REQUIRED && SimStateHelper.isPukUnlockEnable()) {
                    return KeyguardSecurityModel.SecurityMode.SimPuk;
                }
            }
        }
        return KeyguardSecurityModel.SecurityMode.None;
    }

    private static KeyguardSecurityModel.SecurityMode getSecurityModeInSettings(Context context, LockPatternUtils lockPatternUtils) {
        if (LockDeadUtil.isLockDeadState()) {
            return KeyguardSecurityModel.SecurityMode.LockDead;
        }
        if (ChildrenModeObserver.getInstance().isChildrenMode() && !KeyguardUtils.isSystemFbeMode(context)) {
            return KeyguardSecurityModel.SecurityMode.None;
        }
        KeyguardSecurityModel.SecurityMode securityMode = KeyguardSecurityModel.SecurityMode.None;
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        int keyguardStoredPasswordQuality = lockPatternUtils.getKeyguardStoredPasswordQuality(currentUser);
        KgdLogUtil.normal(TAG, "getSecurityModeInSettings(), security=" + keyguardStoredPasswordQuality);
        if (keyguardStoredPasswordQuality == 0 || keyguardStoredPasswordQuality == 65536) {
            return lockPatternUtils.isLockPatternEnabled(currentUser) ? KeyguardSecurityModel.SecurityMode.Pattern : securityMode;
        }
        if (keyguardStoredPasswordQuality == 131072 || keyguardStoredPasswordQuality == 196608) {
            if (lockPatternUtils.isLockPasswordEnabled(currentUser)) {
                int numericPwdLength = getNumericPwdLength(context, currentUser);
                if (numericPwdLength == 4) {
                    return KeyguardSecurityModel.SecurityMode.PIN;
                }
                if (numericPwdLength == 6) {
                    return KeyguardSecurityModel.SecurityMode.PINSix;
                }
                return KeyguardSecurityModel.SecurityMode.Numeric;
            }
            return KeyguardSecurityModel.SecurityMode.None;
        }
        if (keyguardStoredPasswordQuality == 262144 || keyguardStoredPasswordQuality == 327680 || keyguardStoredPasswordQuality == 393216) {
            return lockPatternUtils.isLockPasswordEnabled(currentUser) ? KeyguardSecurityModel.SecurityMode.Password : KeyguardSecurityModel.SecurityMode.None;
        }
        KgdLogUtil.normal(TAG, "Unknown unlock mode:" + securityMode);
        return securityMode;
    }

    private static int getNumericPwdLength(Context context, int i) {
        int intForUser = 0;
        try {
            intForUser = Settings.System.getIntForUser(context.getContentResolver(), "PASSWORD_LENGTH", i);
            KgdLogUtil.normal(TAG, "getNumericPwdLength(), length=" + intForUser);
            return intForUser;
        } catch (Settings.SettingNotFoundException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getNumericPwdLength(), e=" + e.getMessage(), e);
            return intForUser;
        }
    }

    public static int getViewIdForMode(KeyguardSecurityModel.SecurityMode securityMode) {
        switch (securityMode) {
            case Pattern:
                return R.id.coloros_keyguard_pattern_view;
            case PIN:
                return R.id.coloros_keyguard_pin_view;
            case Password:
                return R.id.coloros_keyguard_password_view;
            case SimPin:
                return SimStateHelper.isMultiSimEnable() ? R.id.msim_keyguard_sim_pin_view : R.id.coloros_keyguard_sim_pin_view;
            case SimPuk:
                return SimStateHelper.isMultiSimEnable() ? R.id.msim_keyguard_sim_puk_view : R.id.coloros_keyguard_sim_puk_view;
            case PINSix:
                return R.id.coloros_keyguard_pin_six_view;
            case Numeric:
                return R.id.coloros_keyguard_numeric_view;
            case LockDead:
                return R.id.keyguard_lock_dead_view;
            default:
                return 0;
        }
    }

    public static int getLayoutIdForMode(KeyguardSecurityModel.SecurityMode securityMode) {
        switch (securityMode) {
            case Pattern:
                return R.layout.coloros_keyguard_pattern_view;
            case PIN:
                return R.layout.coloros_keyguard_pin_view;
            case Password:
                return R.layout.coloros_keyguard_password_view;
            case SimPin:
                return SimStateHelper.isMultiSimEnable() ? R.layout.msim_keyguard_sim_pin_view : R.layout.coloros_keyguard_sim_pin_view;
            case SimPuk:
                return SimStateHelper.isMultiSimEnable() ? R.layout.msim_keyguard_sim_puk_view : R.layout.coloros_keyguard_sim_puk_view;
            case PINSix:
                return R.layout.coloros_keyguard_pin_six_view;
            case Numeric:
                return R.layout.coloros_keyguard_numeric_view;
            case LockDead:
                return R.layout.coloros_keyguard_lock_dead_view;
            default:
                return 0;
        }
    }
}
