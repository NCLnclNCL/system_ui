package com.coloros.systemui.keyguard.customize.logic;

import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.UserHandle;
import android.provider.Settings;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardUpdateMonitor;

/* JADX INFO: loaded from: classes2.dex */
public class PasswordPolicyManager {
    private static final String ACTION_CHANGE_PASSWORD = "oppo.intent.action.SCREEN_LOCK";
    private static final String ACTION_RESET_FINGERPRINT = "oppo.intent.action.FINGERPRINT";
    private static final String ACTIVITY_CHANGE_PASSWORD = "com.coloros.settings.feature.password.ColorScreenLockSettings";
    private static final String ACTIVITY_RESET_FINGERPRINT = "com.coloros.settings.feature.fingerprint.ColorFingerprintSettings";
    private static final int DEFAULT_ENFORCE_ENROLL_VALUE = 0;
    private static final long DURATION_REMINDE = 10000;
    private static final String EXTRA_LOCK_SCREEN = "from_lock_screen";
    private static final String IS_MDM_ENFORCE_FINGERPRINT_ENROLLING = "is_mdm_enforce_finger_enrolling";
    private static final String IS_MDM_ENFORCE_PASSWORD_ENROLLING = "is_mdm_enforce_password_enrolling";
    private static final String KEY_USER_PASSWORD_POLICY = "oppo_custom_settings_policy_user_password";
    private static final String PKG_SETTINGS = "com.android.settings";
    private static final int POLICY_FORCE_CHANGE_PASSWORD_TO_COMPLEX = 0;
    private static final int POLICY_FORCE_CHANGE_PASSWORD_TO_NUMERIC_COMPLEX = 1;
    private static final int POLICY_FORCE_ENROLL_FINGERPRINT = 2;
    private static final int POLICY_USER_DEFINE = 3;
    private static final String TAG = "PasswordPolicyManager";
    private static PasswordPolicyManager sInstance;
    private Context mContext;
    private boolean mShouldShow = true;
    private boolean mAllowFingerprint = true;
    private Runnable mCheckShowTask = new Runnable() { // from class: com.coloros.systemui.keyguard.customize.logic.-$$Lambda$PasswordPolicyManager$MzJkp-MQ_IwGVLVgkG2HSQsMBkM
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$PasswordPolicyManager();
        }
    };
    private Handler mHandler = new Handler();

    public /* synthetic */ void lambda$new$0$PasswordPolicyManager() {
        checkNeedShow(this.mAllowFingerprint);
    }

    public static PasswordPolicyManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PasswordPolicyManager(context);
        }
        return sInstance;
    }

    public PasswordPolicyManager(Context context) {
        this.mContext = context;
    }

    public void setShowWhenUnlock(boolean z) {
        this.mShouldShow = z;
    }

    public void checkNeedShow(boolean z) {
        if (this.mShouldShow) {
            this.mAllowFingerprint = z;
            int i = Settings.Secure.getInt(this.mContext.getContentResolver(), KEY_USER_PASSWORD_POLICY, 3);
            if (i == 3) {
                return;
            }
            if (i == 2) {
                checkNeedEnforceFingerprint();
            } else {
                checkNeedChangePassword();
            }
        }
    }

    private void checkNeedEnforceFingerprint() {
        if (this.mAllowFingerprint) {
            if (KeyguardUpdateMonitor.getInstance(this.mContext).isUnlockWithFingerprintPossible(KeyguardUpdateMonitor.getCurrentUser())) {
                Handler handler = this.mHandler;
                if (handler == null || !handler.hasCallbacks(this.mCheckShowTask)) {
                    return;
                }
                this.mHandler.removeCallbacks(this.mCheckShowTask);
                return;
            }
            int intForUser = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), IS_MDM_ENFORCE_FINGERPRINT_ENROLLING, 0, ActivityManager.getCurrentUser());
            Handler handler2 = this.mHandler;
            if (handler2 != null) {
                if (handler2.hasCallbacks(this.mCheckShowTask)) {
                    this.mHandler.removeCallbacks(this.mCheckShowTask);
                }
                this.mHandler.postDelayed(this.mCheckShowTask, DURATION_REMINDE);
            }
            if (intForUser == 0) {
                startSettingsToEnforceEnrollFingerprint();
            }
        }
    }

    private void checkNeedChangePassword() {
        if (needChangePassword(this.mContext)) {
            int intForUser = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), IS_MDM_ENFORCE_PASSWORD_ENROLLING, 0, ActivityManager.getCurrentUser());
            Handler handler = this.mHandler;
            if (handler != null) {
                if (handler.hasCallbacks(this.mCheckShowTask)) {
                    this.mHandler.removeCallbacks(this.mCheckShowTask);
                }
                this.mHandler.postDelayed(this.mCheckShowTask, DURATION_REMINDE);
            }
            if (intForUser == 0) {
                startSettingsToChangePassword();
            }
        }
    }

    public boolean needChangePassword(Context context) {
        LockPatternUtils lockPatternUtils = new LockPatternUtils(context);
        int i = Settings.Secure.getInt(this.mContext.getContentResolver(), KEY_USER_PASSWORD_POLICY, 3);
        if (!lockPatternUtils.isSecure(ActivityManager.getCurrentUser())) {
            return i == 1 || i == 0;
        }
        int keyguardStoredPasswordQuality = lockPatternUtils.getKeyguardStoredPasswordQuality(ActivityManager.getCurrentUser());
        if (keyguardStoredPasswordQuality == 131072 || keyguardStoredPasswordQuality == 196608) {
            return i != 1;
        }
        return ((keyguardStoredPasswordQuality == 327680 || keyguardStoredPasswordQuality == 393216) && i == 0) ? false : true;
    }

    private void startSettingsToEnforceEnrollFingerprint() {
        try {
            Intent intent = new Intent(ACTION_RESET_FINGERPRINT);
            intent.setClassName(PKG_SETTINGS, ACTIVITY_RESET_FINGERPRINT);
            intent.putExtra(EXTRA_LOCK_SCREEN, true);
            intent.setFlags(276856832);
            this.mContext.startActivityAsUser(intent, ActivityOptions.makeCustomAnimation(this.mContext, 0, 0).toBundle(), UserHandle.CURRENT);
        } catch (Exception unused) {
        }
    }

    private void startSettingsToChangePassword() {
        try {
            Intent intent = new Intent(ACTION_CHANGE_PASSWORD);
            intent.setClassName(PKG_SETTINGS, ACTIVITY_CHANGE_PASSWORD);
            intent.putExtra(EXTRA_LOCK_SCREEN, true);
            intent.setFlags(276856832);
            this.mContext.startActivityAsUser(intent, ActivityOptions.makeCustomAnimation(this.mContext, 0, 0).toBundle(), UserHandle.CURRENT);
        } catch (Exception unused) {
        }
    }
}
