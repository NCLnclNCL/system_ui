package com.coloros.systemui.keyguard.security;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.hardware.biometrics.BiometricSourceType;
import android.util.AttributeSet;
import android.widget.RelativeLayout;
import com.android.internal.telephony.IccCardConstants;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.EmergencyButton;
import com.android.keyguard.KeyguardSecurityCallback;
import com.android.keyguard.KeyguardSecurityView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.helper.BiometricSwitchHelper;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardSecurityViewImpl extends RelativeLayout implements KeyguardSecurityView, EmergencyButton.EmergencyButtonCallback {
    private static final String TAG = "KeyguardSecurityViewImpl";
    private static final String UNLOCK_FAILED_ACTION = "oppo.intent.action.UNLOCK_FAILED";
    private static final String UNLOCK_SUCCESS_ACTION = "oppo.intent.action.UNLOCK_SUCCEEDED";
    protected KeyguardSecurityCallback mCallback;
    protected boolean mHasDismissAction;
    protected boolean mIsFaceDetectionRunning;
    protected LockPatternUtils mLockPatternUtils;
    private boolean mRegisterCallbackAlready;
    protected KeyguardUpdateMonitor mUpdateMonitor;
    private KeyguardUpdateMonitorCallback mUpdateMonitorCallback;
    protected KeyguardVerifyManager mVerifyManager;

    @Override // com.android.keyguard.KeyguardSecurityView
    public CharSequence getTitle() {
        return "";
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public boolean needsInput() {
        return false;
    }

    protected void onBiometricNoMatch(BiometricSourceType biometricSourceType, long j) {
    }

    protected void onFaceError() {
    }

    protected void onFaceRunningStateChanged() {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onFling(float f, float f2) {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onPause() {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
    }

    protected void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void reset() {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void showMessage(CharSequence charSequence, ColorStateList colorStateList) {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void showPromptReason(int i) {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void showUsabilityHint() {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void startAppearAnimation() {
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public boolean startDisappearAnimation(Runnable runnable) {
        return false;
    }

    protected void updateSecurityMessageDisplay(int i) {
    }

    public ColorKeyguardSecurityViewImpl(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mUpdateMonitorCallback = new AnonymousClass1();
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mVerifyManager = KeyguardVerifyManager.getInstance(context);
        this.mVerifyManager.setKeyguardDoneType(0, KeyguardUpdateMonitor.getCurrentUser());
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl$1, reason: invalid class name */
    class AnonymousClass1 extends KeyguardUpdateMonitorCallback {
        AnonymousClass1() {
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onBiometricRunningStateChanged(boolean z, BiometricSourceType biometricSourceType) {
            if (biometricSourceType == BiometricSourceType.FACE) {
                ColorKeyguardSecurityViewImpl colorKeyguardSecurityViewImpl = ColorKeyguardSecurityViewImpl.this;
                colorKeyguardSecurityViewImpl.mIsFaceDetectionRunning = z;
                colorKeyguardSecurityViewImpl.post(new Runnable() { // from class: com.coloros.systemui.keyguard.security.-$$Lambda$ColorKeyguardSecurityViewImpl$1$_k-YOoy9lnQcvCrCVDht-0yMGeg
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onBiometricRunningStateChanged$0$ColorKeyguardSecurityViewImpl$1();
                    }
                });
            } else {
                if (biometricSourceType != BiometricSourceType.FINGERPRINT || z || ColorKeyguardSecurityViewImpl.this.getBiometricDeadline(biometricSourceType) == 0 || !ColorKeyguardSecurityViewImpl.this.mUpdateMonitor.isBouncer()) {
                    return;
                }
                KgdLogUtil.normal(ColorKeyguardSecurityViewImpl.TAG, "onBiometricRunningStateChanged(), onBiometricNoMatch");
                ColorKeyguardSecurityViewImpl.this.post(new Runnable() { // from class: com.coloros.systemui.keyguard.security.-$$Lambda$ColorKeyguardSecurityViewImpl$1$3VEWxhePCvUe_q5-PfSh1EsMqmc
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onBiometricRunningStateChanged$1$ColorKeyguardSecurityViewImpl$1();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onBiometricRunningStateChanged$0$ColorKeyguardSecurityViewImpl$1() {
            ColorKeyguardSecurityViewImpl.this.onFaceRunningStateChanged();
        }

        public /* synthetic */ void lambda$onBiometricRunningStateChanged$1$ColorKeyguardSecurityViewImpl$1() {
            ColorKeyguardSecurityViewImpl.this.onBiometricNoMatch(BiometricSourceType.FINGERPRINT, ColorKeyguardSecurityViewImpl.this.getBiometricDeadline(BiometricSourceType.FINGERPRINT));
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        /* JADX INFO: renamed from: onBiometricAuthenticated */
        public void lambda$onFinishedGoingToSleep$1$BiometricUnlockController(int i, BiometricSourceType biometricSourceType) {
            ColorKeyguardSecurityViewImpl.this.mUpdateMonitor.updateIsShowFpWhenBouncer(false);
            ColorKeyguardSecurityViewImpl.this.mVerifyManager.setKeyguardDoneType(1, i);
            if (biometricSourceType == BiometricSourceType.FINGERPRINT) {
                KeyguardSecurityStatistic.sendOnUnlockByFingerprint(ColorKeyguardSecurityViewImpl.this.mContext);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onBiometricAuthFailed(BiometricSourceType biometricSourceType) {
            ColorKeyguardSecurityViewImpl.this.onBiometricNoMatch(biometricSourceType, 0L);
            if (biometricSourceType == BiometricSourceType.FINGERPRINT) {
                KeyguardSecurityStatistic.sendOnUnlockByFingerprint(ColorKeyguardSecurityViewImpl.this.mContext);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onBiometricError(int i, String str, BiometricSourceType biometricSourceType) {
            long biometricDeadline = ColorKeyguardSecurityViewImpl.this.getBiometricDeadline(biometricSourceType);
            if (biometricDeadline != 0) {
                ColorKeyguardSecurityViewImpl.this.onBiometricNoMatch(biometricSourceType, biometricDeadline);
                if (biometricSourceType == BiometricSourceType.FINGERPRINT) {
                    KeyguardSecurityStatistic.sendOnUnlockByFingerprint(ColorKeyguardSecurityViewImpl.this.mContext);
                    KeyguardSecurityStatistic.sendOnUnlockByFingerprintLockout(ColorKeyguardSecurityViewImpl.this.mContext);
                }
            }
            if (biometricSourceType == BiometricSourceType.FACE) {
                ColorKeyguardSecurityViewImpl.this.onFaceError();
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
            super.onSimStateChanged(i, i2, state);
            ColorKeyguardSecurityViewImpl.this.onSimStateChanged(i, i2, state);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void updateSecurityMessage(int i) {
            ColorKeyguardSecurityViewImpl.this.updateSecurityMessageDisplay(i);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onStrongAuthStateChanged(int i) {
            KgdLogUtil.normal(ColorKeyguardSecurityViewImpl.TAG, "onStrongAuthStateChanged(), updateMsg, uIndex=" + i);
            ColorKeyguardSecurityViewImpl.this.updateSecurityMessageDisplay(0);
        }
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void setKeyguardCallback(KeyguardSecurityCallback keyguardSecurityCallback) {
        this.mCallback = keyguardSecurityCallback;
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void setLockPatternUtils(LockPatternUtils lockPatternUtils) {
        this.mLockPatternUtils = lockPatternUtils;
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public KeyguardSecurityCallback getCallback() {
        return this.mCallback;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mRegisterCallbackAlready) {
            return;
        }
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        this.mRegisterCallbackAlready = true;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mRegisterCallbackAlready) {
            this.mUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
            this.mRegisterCallbackAlready = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isBiometricUnlockPossible(BiometricSourceType biometricSourceType) {
        if (this.mUpdateMonitor.isUnlockingWithBiometricAllowed()) {
            return isBiometricUnlockEnable(biometricSourceType);
        }
        return false;
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$android$hardware$biometrics$BiometricSourceType = new int[BiometricSourceType.values().length];

        static {
            try {
                $SwitchMap$android$hardware$biometrics$BiometricSourceType[BiometricSourceType.FINGERPRINT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$android$hardware$biometrics$BiometricSourceType[BiometricSourceType.FACE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    protected boolean isBiometricUnlockEnable(BiometricSourceType biometricSourceType) {
        int i = AnonymousClass2.$SwitchMap$android$hardware$biometrics$BiometricSourceType[biometricSourceType.ordinal()];
        if (i != 1) {
            return i == 2 && this.mUpdateMonitor.isUnlockWithFacePossible(KeyguardUpdateMonitor.getCurrentUser()) && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceUnlockEnable();
        }
        return this.mUpdateMonitor.isUnlockWithFingerprintPossible(KeyguardUpdateMonitor.getCurrentUser()) && BiometricSwitchHelper.getInstance(this.mContext).isFingerprintUnlockEnable();
    }

    protected boolean shouldBiometricLockout() {
        return this.mUpdateMonitor.shouldBiometricLockoutAttemptDeadline();
    }

    protected long getBiometricDeadline(BiometricSourceType biometricSourceType) {
        int i = AnonymousClass2.$SwitchMap$android$hardware$biometrics$BiometricSourceType[biometricSourceType.ordinal()];
        if (i == 1) {
            return this.mUpdateMonitor.getFpLockoutAttemptDeadline();
        }
        if (i != 2) {
            return 0L;
        }
        return this.mUpdateMonitor.getFaceLockoutAttemptDeadline();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stopFaceChecking() {
        this.mUpdateMonitor.stopListeningForFaceUnlock(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean shouldLockout() {
        return this.mLockPatternUtils.getLockoutAttemptDeadline(KeyguardUpdateMonitor.getCurrentUser()) != 0;
    }

    protected void onPendingLockCheckedSuccess(int i) {
        this.mVerifyManager.setKeyguardDoneType(2, i);
        this.mContext.sendBroadcast(new Intent(UNLOCK_SUCCESS_ACTION));
        KeyguardUpdateMonitor.getInstance(this.mContext).setPasswordLockCheckedSuccess(true);
        this.mCallback.reportUnlockAttempt(i, true, 0);
        this.mCallback.dismiss(true, i);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onPendingLockCheckedFailed(int i, int i2) {
        this.mContext.sendBroadcast(new Intent(UNLOCK_FAILED_ACTION));
        KeyguardUpdateMonitor.getInstance(this.mContext).setPasswordLockCheckedSuccess(false);
        this.mCallback.reportUnlockAttempt(i, false, 0);
        if (i2 > 0) {
            this.mLockPatternUtils.reportPasswordLockout(i2, i);
        }
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void setHasDismissAction(boolean z) {
        this.mHasDismissAction = z;
    }

    @Override // com.android.keyguard.EmergencyButton.EmergencyButtonCallback
    public void onEmergencyButtonClickedWhenInCall() {
        this.mCallback.reset();
    }
}
