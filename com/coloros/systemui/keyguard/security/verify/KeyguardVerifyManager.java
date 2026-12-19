package com.coloros.systemui.keyguard.security.verify;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Message;
import android.os.SystemProperties;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import androidx.annotation.Nullable;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardHostView;
import com.android.keyguard.KeyguardSecurityModel;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.color.compat.internal.widget.LockPatternCheckerNative;
import com.color.compat.internal.widget.LockPatternUtilsNative;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.helper.LauncherMessenger;
import com.coloros.systemui.keyguard.security.ColorKeyguardSecurityModel;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardVerifyManager {
    private static final int CORE_POOL_SIZE = 0;
    private static final String IS_SILIENT_REBOOT = "is_silent_reboot";
    private static final int KEEP_ALIVE_MINUTES = 5;
    public static final int KEYGUARD_DONE_BIOMETRIC = 1;
    public static final int KEYGUARD_DONE_NONE = 0;
    public static final int KEYGUARD_DONE_STRONG_AUTH = 2;
    private static final String KEYGUARD_RESTART_MODE = "oppo.restart.mode";
    private static final int MAXIMUM_POOL_SIZE = 1;
    private static final int MAX_PIN_PASSWORD_LENGTH = 8;
    private static final int MSG_RETRY_CHECK = 100;
    private static final int RETRY_CHECK_DELAYED = 500;
    private static final int RETRY_MAX_TIMES = 3;
    private static final String RO_BOOT_MODE = "ro.boot.mode";
    private static final String SHARED_PREFERENCES_NAME = "sp_keyguard_update_monitor";
    private static final int SILENT_REBOOT_INIT_TIME = -1;
    private static final String SILENT_REBOOT_TIME = "silent_reboot";
    private static final String SP_KEY_IS_DISABLE_FBE_MODE = "sp_key_is_disable_fbe_mode";
    private static final String SP_KEY_IS_STRONG_AUTH_TIMEOUT = "sp_key_is_strong_auth_timeout_user_";
    private static final String SP_KEY_IS_SYSTEM_REBOOTED = "sp_key_is_system_rebooted";
    private static final String SP_KEY_NEED_VERIFY_ON_SYS_REBOOT = "sp_key_need_verify_on_sys_reboot";
    private static final String SYS_OPPO_REBOOT = "sys.oppo.reboot";
    private static final String TAG = "KeyguardVerifyManager";
    public static final int UNLOCK_DELAY = 2000;

    @SuppressLint({"StaticFieldLeak"})
    private static KeyguardVerifyManager sInstance;
    static String sRpmbCheckFailedReason;
    private Context mContext;
    private boolean mIsVerifyRebootAfterLockout;
    private int mKeyguardDoneType;
    private LockPatternUtils mLockPatternUtils;
    private AsyncTask<?, ?, ?> mPendingLockCheck;
    private int mRebootMode;
    private int mRebootRetryTimes;
    private RpmbCheckTask mRpmbCheckTaskCache;
    private SharedPreferences mSp;
    private boolean mSystemRebootAndInFbeMode;
    private Handler mRetryHandler = new Handler(KeyguardThreadUtil.getMainLooper(), null, true) { // from class: com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what != 100) {
                return;
            }
            if (KeyguardVerifyManager.this.mRebootRetryTimes < 3) {
                KgdLogUtil.normal(KeyguardVerifyManager.TAG, "retry to checkRpmbWhenReboot, retryTimes=" + KeyguardVerifyManager.this.mRebootRetryTimes);
                KeyguardVerifyManager.this.checkRpmbWhenReboot();
                return;
            }
            KgdLogUtil.normal(KeyguardVerifyManager.TAG, "already retry 3 times, need verify.");
            KeyguardVerifyManager.this.setNeedVerifyPwdWhenSysRebooted(true);
            KeyguardSecurityStatistic.sendRebootState(KeyguardVerifyManager.this.mContext, KeyguardVerifyManager.this.mVerifyState.getInfoMap());
        }
    };
    private long mSilentRebootTime = -1;
    private int mSysRebootIntProp = -1;
    private String mInputKey = "";
    private KeyguardVerifyState mVerifyState = new KeyguardVerifyState();
    private ThreadPoolExecutor mRpmbCheckExecutor = new ThreadPoolExecutor(0, 1, 5, TimeUnit.MINUTES, new LinkedBlockingQueue());

    private KeyguardVerifyManager(Context context) {
        this.mContext = context;
        this.mLockPatternUtils = KeyguardUpdateMonitor.getInstance(context).getLockPatternUtils();
        this.mSp = context.getSharedPreferences(SHARED_PREFERENCES_NAME, 0);
    }

    public static KeyguardVerifyManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new KeyguardVerifyManager(context);
        }
        return sInstance;
    }

    public void handleSystemRebooted() {
        setIsSystemRebooted(true);
        ContentResolver contentResolver = this.mContext.getContentResolver();
        readRebootSystemProperties(contentResolver);
        if (this.mSilentRebootTime > 0) {
            Settings.Global.putLong(contentResolver, SILENT_REBOOT_TIME, -1L);
            Settings.Secure.putInt(contentResolver, IS_SILIENT_REBOOT, 1);
        } else {
            Settings.Secure.putInt(contentResolver, IS_SILIENT_REBOOT, 0);
        }
        boolean z = this.mSysRebootIntProp > 0 && this.mSilentRebootTime <= 0 && this.mRebootMode != 1;
        if (z) {
            try {
                SystemProperties.set(KEYGUARD_RESTART_MODE, "1");
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_KEYGUARD, TAG, "handleSystemRebooted(), set rebootMode to SystemProperties as 1 error: " + e.getMessage(), e);
            }
        }
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        boolean zIsUnlockWithFingerprintPossible = keyguardUpdateMonitor.isUnlockWithFingerprintPossible(currentUser);
        boolean zIsUnlockWithFacePossible = keyguardUpdateMonitor.isUnlockWithFacePossible(currentUser);
        LockPatternUtils lockPatternUtils = this.mLockPatternUtils;
        boolean z2 = lockPatternUtils != null && lockPatternUtils.isSecure(currentUser);
        boolean zIsDeviceProvisioned = keyguardUpdateMonitor.isDeviceProvisioned();
        if (!needVerifyPwdWhenSysRebooted()) {
            setNeedVerifyPwdWhenSysRebooted((zIsDeviceProvisioned || z2) && z);
        } else {
            KgdLogUtil.normal(TAG, "handleSystemRebooted(), last reboot needVerify true, keep it.");
        }
        KgdLogUtil.normal(TAG, "handleSystemRebooted(), isFpUnlockEnable=" + zIsUnlockWithFingerprintPossible + ", isFaceUnlockEnable=" + zIsUnlockWithFacePossible + ", isNormalReboot=" + z + ", isDeviceProvisioned=" + zIsDeviceProvisioned + ", isSecure=" + z2);
        boolean z3 = z2;
        this.mVerifyState.handleSystemRebooted(this.mRebootMode, this.mSilentRebootTime, this.mSysRebootIntProp, zIsUnlockWithFingerprintPossible, zIsUnlockWithFacePossible);
        if (!needVerifyPwdWhenSysRebooted() && z3 && (zIsUnlockWithFingerprintPossible || zIsUnlockWithFacePossible || !z)) {
            boolean z4 = this.mLockPatternUtils.getLockoutAttemptDeadline(currentUser) != 0;
            KgdLogUtil.normal(TAG, "handleSystemRebooted(), shouldLockout=" + z4);
            if (z4) {
                this.mIsVerifyRebootAfterLockout = true;
                return;
            } else {
                checkRpmbWhenReboot();
                return;
            }
        }
        KeyguardSecurityStatistic.sendRebootState(this.mContext, this.mVerifyState.getInfoMap());
    }

    public void handleKeyguardDone() {
        KgdLogUtil.normal(TAG, "handleKeyguardDone()");
        setIsSystemRebooted(false);
        KeyguardSecurityStatistic.sendOnKeyguardUnlock(this.mContext);
    }

    public boolean isSystemReboot() {
        return this.mSp.getBoolean(SP_KEY_IS_SYSTEM_REBOOTED, false);
    }

    public void setSystemRebootWhenSetupWizardFinish() {
        KgdLogUtil.normal(TAG, "Set isSystemRboot value true when SetupWizard finish");
        setIsSystemRebooted(false);
    }

    private void setIsSystemRebooted(boolean z) {
        SharedPreferences.Editor editorPutBoolean = this.mSp.edit().putBoolean(SP_KEY_IS_SYSTEM_REBOOTED, z);
        if (!z) {
            editorPutBoolean.putBoolean(SP_KEY_NEED_VERIFY_ON_SYS_REBOOT, false);
        } else {
            editorPutBoolean.putBoolean(SP_KEY_IS_DISABLE_FBE_MODE, false);
        }
        editorPutBoolean.apply();
    }

    public boolean needVerify() {
        return needVerifyPwdWhenSysRebooted() || isStrongAuthTimeOut();
    }

    public boolean needVerifyPwdWhenSysRebooted() {
        return this.mSp.getBoolean(SP_KEY_NEED_VERIFY_ON_SYS_REBOOT, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setNeedVerifyPwdWhenSysRebooted(boolean z) {
        this.mVerifyState.addNeedVerifyPwd(z);
        if (z) {
            KeyguardSecurityStatistic.sendOnNeedVerifyWhenReboot(this.mContext);
        }
        this.mSp.edit().putBoolean(SP_KEY_NEED_VERIFY_ON_SYS_REBOOT, z).apply();
    }

    public boolean hasDisableFbeMode() {
        return this.mSp.getBoolean(SP_KEY_IS_DISABLE_FBE_MODE, false);
    }

    public void disableFbeMode() {
        this.mSp.edit().putBoolean(SP_KEY_IS_DISABLE_FBE_MODE, true).apply();
    }

    public boolean isStrongAuthTimeOut() {
        return this.mSp.getBoolean(SP_KEY_IS_STRONG_AUTH_TIMEOUT + KeyguardUpdateMonitor.getCurrentUser(), false);
    }

    private void setIsStrongAuthTimeOut(boolean z, boolean z2, int i) {
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        if (!z2 && this.mKeyguardDoneType == 1 && i == currentUser && isStrongAuthTimeOut() && !z) {
            KgdLogUtil.normal(TAG, "setIsStrongAuthTimeOut(), biometric unlock, already timeout, return, uIndex=" + i);
            return;
        }
        KgdLogUtil.normal(TAG, "setIsStrongAuthTimeOut(), isTimeout=" + z + ", userId=" + i + ", currentUserId=" + currentUser);
        SharedPreferences.Editor editorEdit = this.mSp.edit();
        StringBuilder sb = new StringBuilder();
        sb.append(SP_KEY_IS_STRONG_AUTH_TIMEOUT);
        sb.append(i);
        editorEdit.putBoolean(sb.toString(), z).apply();
    }

    public void onStrongAuthStateChanged(int i) {
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        int strongAuthForUser = keyguardUpdateMonitor.getStrongAuthTracker().getStrongAuthForUser(i);
        boolean zIsTrustUsuallyManaged = keyguardUpdateMonitor.getTrustManager().isTrustUsuallyManaged(i);
        boolean zIsUnlockingWithBiometricsPossible = keyguardUpdateMonitor.isUnlockingWithBiometricsPossible(i);
        KgdLogUtil.normal(TAG, "onStrongAuthStateChanged(), uIndex=" + i + ", strongAuth=" + strongAuthForUser + ", isTrust=" + zIsTrustUsuallyManaged + ", biometricEnable=" + zIsUnlockingWithBiometricsPossible);
        if (zIsTrustUsuallyManaged || zIsUnlockingWithBiometricsPossible) {
            if ((strongAuthForUser & 16) != 0) {
                KeyguardSecurityStatistic.sendOnNeedVerifyWhenTimeout(this.mContext);
                setIsStrongAuthTimeOut(true, false, i);
            } else if (strongAuthForUser == 0) {
                setIsStrongAuthTimeOut(false, false, i);
            }
        }
    }

    public void setKeyguardDoneType(int i, int i2) {
        KgdLogUtil.normal(TAG, "setKeyguardDoneType(), type=" + i);
        this.mKeyguardDoneType = i;
        if (i == 2) {
            LauncherMessenger.getInstance(this.mContext).sendMessage(1, false);
            setIsStrongAuthTimeOut(false, true, i2);
        }
    }

    private void readRebootSystemProperties(ContentResolver contentResolver) {
        try {
            this.mSilentRebootTime = Settings.Global.getLong(contentResolver, SILENT_REBOOT_TIME);
        } catch (Settings.SettingNotFoundException unused) {
            KgdLogUtil.normal(TAG, "readRebootSysProperties, settings:silent_reboot not found!");
        }
        this.mSysRebootIntProp = SystemProperties.getInt(SYS_OPPO_REBOOT, -1);
        this.mRebootMode = SystemProperties.getInt(KEYGUARD_RESTART_MODE, 0);
        Log.i(TAG, "readRebootSysProperties, mSysRebootIntPropertie=" + this.mSysRebootIntProp + ", mSilentRebootTime=" + this.mSilentRebootTime + ", mRebootMode=" + this.mRebootMode + ", bootMode=" + SystemProperties.get(RO_BOOT_MODE));
    }

    public void checkRpmbWhenReboot() {
        boolean z;
        KeyguardSecurityModel.SecurityMode securityMode = ColorKeyguardSecurityModel.getSecurityMode(this.mContext, this.mLockPatternUtils);
        KgdLogUtil.normal(TAG, "checkRpmbWhenReboot(), securityMode=" + securityMode);
        this.mVerifyState.addSecurityModeInfo(securityMode);
        if (securityMode == KeyguardSecurityModel.SecurityMode.None) {
            KeyguardSecurityStatistic.sendRebootState(this.mContext, this.mVerifyState.getInfoMap());
            return;
        }
        switch (securityMode) {
            case Pattern:
            case Password:
            case PIN:
            case LockDead:
            case PINSix:
            case Numeric:
            case SimPin:
            case SimPuk:
                z = true;
                break;
            default:
                z = false;
                break;
        }
        if (z) {
            this.mRebootRetryTimes++;
            final boolean z2 = securityMode == KeyguardSecurityModel.SecurityMode.Pattern;
            this.mRpmbCheckExecutor.execute(new Runnable() { // from class: com.coloros.systemui.keyguard.security.verify.-$$Lambda$KeyguardVerifyManager$5yru5T4ps98b1ZM4QWnbXs_b-5c
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$checkRpmbWhenReboot$1$KeyguardVerifyManager(z2);
                }
            });
        }
    }

    public /* synthetic */ void lambda$checkRpmbWhenReboot$1$KeyguardVerifyManager(final boolean z) {
        KgdLogUtil.normal(TAG, "checkRpmbWhenReboot(), start check.");
        sRpmbCheckFailedReason = "";
        RpmbChecker.checkPassword(null, true, new RpmbChecker.OnCheckPasswordCallback() { // from class: com.coloros.systemui.keyguard.security.verify.-$$Lambda$KeyguardVerifyManager$YVmvYCFdxKB1HRBBKj0FHstiuV0
            @Override // com.coloros.systemui.keyguard.security.verify.RpmbChecker.OnCheckPasswordCallback
            public final void onChecked(boolean z2, byte[] bArr, String str) {
                this.f$0.lambda$null$0$KeyguardVerifyManager(z, z2, bArr, str);
            }
        });
    }

    public /* synthetic */ void lambda$null$0$KeyguardVerifyManager(boolean z, boolean z2, byte[] bArr, String str) {
        KgdLogUtil.normal(TAG, "checkRpmbWhenReboot(), onCheck, matched=" + z2);
        this.mVerifyState.addGetRpmbResult(z2, sRpmbCheckFailedReason);
        if (z2 && !TextUtils.isEmpty(str)) {
            disableFbeMode();
            this.mLockPatternUtils.userPresent(KeyguardUpdateMonitor.getCurrentUser());
            checkFromLockPatternChecker(z, str);
            return;
        }
        this.mRetryHandler.sendEmptyMessageDelayed(100, 500L);
    }

    public void postRpmbCheckTask(@Nullable RpmbCheckTask rpmbCheckTask) {
        if (rpmbCheckTask == null || !rpmbCheckTask.isSystemUserTask()) {
            return;
        }
        RpmbCheckTask rpmbCheckTask2 = this.mRpmbCheckTaskCache;
        if (rpmbCheckTask2 == null || !rpmbCheckTask2.isSameAs(rpmbCheckTask)) {
            this.mRpmbCheckTaskCache = rpmbCheckTask;
            KgdLogUtil.normal(TAG, "postRpmbCheckTask(), " + rpmbCheckTask.toString());
            this.mRpmbCheckExecutor.execute(this.mRpmbCheckTaskCache);
        }
    }

    private void clearPendingLockCheck() {
        AsyncTask<?, ?, ?> asyncTask = this.mPendingLockCheck;
        if (asyncTask != null) {
            asyncTask.cancel(false);
            this.mPendingLockCheck = null;
        }
    }

    private void checkFromLockPatternChecker(boolean z, String str) {
        KgdLogUtil.normal(TAG, "checkFromLockPatternChecker(), isPattern=" + z + ", entry=" + str.hashCode());
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        LockPatternCheckerNative.OnCheckCallbackNative onCheckCallbackNative = new LockPatternCheckerNative.OnCheckCallbackNative() { // from class: com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager.2
            @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
            public void onEarlyMatched() {
                KeyguardSecurityStatistic.sendRebootState(KeyguardVerifyManager.this.mContext, KeyguardVerifyManager.this.mVerifyState.getInfoMap());
            }

            @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
            public void onChecked(boolean z2, int i) {
                KgdLogUtil.normal(KeyguardVerifyManager.TAG, "checkFromLockPatternChecker()--onChecked(), matched=" + z2 + ", timeoutMs=" + i);
                KeyguardVerifyManager.this.mVerifyState.addRPMBVerifyResult(z2, KeyguardVerifyManager.this.mRebootRetryTimes);
                if (!z2) {
                    KeyguardVerifyManager.this.mRetryHandler.sendEmptyMessageDelayed(100, 500L);
                }
                KeyguardVerifyManager.this.mPendingLockCheck = null;
            }

            @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
            public void onCancelled() {
                KgdLogUtil.normal(KeyguardVerifyManager.TAG, "onCancelled()");
            }
        };
        clearPendingLockCheck();
        LockPatternUtilsNative lockPatternUtilsNative = KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().getLockPatternUtilsNative();
        if (z) {
            this.mPendingLockCheck = LockPatternCheckerNative.checkPattern(lockPatternUtilsNative, str.getBytes(StandardCharsets.UTF_8), currentUser, onCheckCallbackNative);
        } else {
            this.mPendingLockCheck = LockPatternCheckerNative.checkPassword(lockPatternUtilsNative, str.getBytes(StandardCharsets.UTF_8), currentUser, onCheckCallbackNative);
        }
    }

    public boolean getIsVerifyRebootAfterLockout() {
        return this.mIsVerifyRebootAfterLockout;
    }

    public void setIsVerifyRebootAfterLockout(boolean z) {
        this.mIsVerifyRebootAfterLockout = z;
    }

    public void dispatchKeyEvent(KeyEvent keyEvent, final KeyguardHostView keyguardHostView, KeyguardSecurityModel.SecurityMode securityMode) {
        if (keyEvent.getAction() != 0) {
            return;
        }
        int keyCode = keyEvent.getKeyCode();
        if (keyCode >= 7 && keyCode <= 16) {
            if (this.mInputKey.length() < 8) {
                this.mInputKey += (keyCode - 7);
                return;
            }
            return;
        }
        if (keyCode != 66 || this.mInputKey.isEmpty()) {
            return;
        }
        if (securityMode == KeyguardSecurityModel.SecurityMode.PIN || securityMode == KeyguardSecurityModel.SecurityMode.PINSix) {
            KgdLogUtil.normal(TAG, "dispatchKeyEvent(), KEYCODE_ENTER, securityMode=" + securityMode);
            byte[] bytes = this.mInputKey.getBytes(StandardCharsets.UTF_8);
            final int currentUser = KeyguardUpdateMonitor.getCurrentUser();
            LockPatternCheckerNative.checkPassword(KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().getLockPatternUtilsNative(), bytes, currentUser, new LockPatternCheckerNative.OnCheckCallbackNative() { // from class: com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager.3
                @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
                public void onEarlyMatched() {
                }

                @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
                public void onChecked(boolean z, int i) {
                    KgdLogUtil.normal(KeyguardVerifyManager.TAG, "dispatchKeyEvent(), matched=" + z + ", timeoutMs=" + i);
                    KeyguardVerifyManager.this.mInputKey = "";
                    if (z) {
                        KeyguardVerifyManager.this.setKeyguardDoneType(2, currentUser);
                        KeyguardVerifyManager.this.mLockPatternUtils.reportSuccessfulPasswordAttempt(currentUser);
                        keyguardHostView.dismiss(true, currentUser);
                    }
                }

                @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
                public void onCancelled() {
                    KgdLogUtil.normal(KeyguardVerifyManager.TAG, "dispatchKeyEvent()--onCancelled()");
                    KeyguardVerifyManager.this.mInputKey = "";
                }
            });
        }
    }

    public boolean isNeedDelayUnlock() {
        return this.mSystemRebootAndInFbeMode && KeyguardUpdateMonitor.getInstance(this.mContext).isKeyguardShowing();
    }

    public void handleKeyguardVisibilityChanged(boolean z) {
        if (z) {
            boolean zIsSystemReboot = isSystemReboot();
            boolean zIsSystemFbeMode = KeyguardUtils.isSystemFbeMode(this.mContext);
            KgdLogUtil.normal(TAG, "handleKeyguardVisibilityChanged , isSystemReboot = " + zIsSystemReboot + ", isSystemFbeMode = " + zIsSystemFbeMode);
            this.mSystemRebootAndInFbeMode = ColorOSFeatureOption.isColorOSStyle() && zIsSystemReboot && zIsSystemFbeMode;
        }
    }
}
