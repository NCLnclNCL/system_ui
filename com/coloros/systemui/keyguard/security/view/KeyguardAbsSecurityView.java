package com.coloros.systemui.keyguard.security.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.hardware.biometrics.BiometricSourceType;
import android.os.AsyncTask;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.android.keyguard.EmergencyButton;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.color.compat.internal.widget.LockPatternCheckerNative;
import com.color.compat.internal.widget.LockPatternUtilsNative;
import com.color.support.widget.ColorButton;
import com.color.support.widget.ColorToolTips;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl;
import com.coloros.systemui.keyguard.security.ISecurityNavProxy;
import com.coloros.systemui.keyguard.security.KeyguardFlingDetector;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher;
import com.coloros.systemui.keyguard.security.SecurityTouchListener;
import com.coloros.systemui.keyguard.security.verify.RpmbCheckTask;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.oppo.hypnus.Hypnus;
import java.nio.charset.StandardCharsets;

/* JADX INFO: loaded from: classes2.dex */
public abstract class KeyguardAbsSecurityView extends ColorKeyguardSecurityViewImpl implements ISecurityNavProxy.OnNavClickListener, KeyguardSecuritySwitcher.OnStateChangedListener {
    protected static final int ANIM_FAILED_MODE_COMMOM = 1;
    protected static final int ANIM_FAILED_MODE_FACE = 3;
    protected static final int ANIM_FAILED_MODE_PWD = 2;
    protected static final int COUNT_DOWN_INTERVAL = 1000;
    private static final int HIGH_FINGER_PRINT_MARGIN_BOTTOM = 500;
    protected static final int HYPNUS_ACTION_TIME = 1000;
    protected static final int MESSAGE_VIEW_DEFAULT_TEXT_SIZE_DP = 20;
    protected static final int MSG_DISPLAY_STATE_ENTER_BIOMETRIC = 9;
    protected static final int MSG_DISPLAY_STATE_FACEUNLOCK_COUNTDOWN = 6;
    protected static final int MSG_DISPLAY_STATE_FACEUNLOCK_FAILED = 5;
    protected static final int MSG_DISPLAY_STATE_FP_COUNTDOWN = 4;
    protected static final int MSG_DISPLAY_STATE_FP_FAILED = 3;
    protected static final int MSG_DISPLAY_STATE_NEED_TO_CHECK_PWD_WHEN_REBOOTED = 7;
    public static final int MSG_DISPLAY_STATE_NEED_TO_VERIFY_DUE_TO_MANUALLY_LOCKED = 1001;
    protected static final int MSG_DISPLAY_STATE_NORMAL = 0;
    protected static final int MSG_DISPLAY_STATE_PWD_COUNTDOWN = 2;
    protected static final int MSG_DISPLAY_STATE_PWD_FAILED = 1;
    protected static final int MSG_DISPLAY_STATE_STRONG_AUTH_TIMEOUT = 8;
    protected static final int SECURITY_BUTTON_DEFAULT_TEXT_SIZE_DP = 14;
    private static final String TAG = "KeyguardAbsSecurityView";
    private CountDownTimer mCountdownTimer;
    private DisplayMetrics mDefaultDisplayMetrics;
    private KeyguardFlingDetector mFlingDetector;
    protected Button mForgetPwBtn;
    protected ColorToolTips mForgetTipsView;
    protected Hypnus mHypnus;
    protected boolean mIsClosedSuperFirewall;
    protected KeyguardUtils mKeyguardUtils;
    private LockPatternUtilsNative mLockPatternUtilsNative;
    protected ColorKeyguardMessageArea mMessageArea;
    protected KeyguardNavigationBar mNavigationBar;
    protected AsyncTask<?, ?, ?> mPendingLockCheck;
    private int mPendingLockCheckSeq;
    private RpmbCheckTask mRpmbCheckTask;
    private ScreenLifecycle.Observer mScreenObserver;
    protected ColorButton mShowPwBtn;
    protected KeyguardSecuritySwitcher mSwitcher;

    protected boolean canSwitchState() {
        return true;
    }

    protected abstract void clearTexts();

    protected String getPasswordMode() {
        return null;
    }

    protected int getPasswordQuality() {
        return 0;
    }

    protected void initKeyguardSecuritySwitcher() {
    }

    protected boolean isPattern() {
        return false;
    }

    protected boolean needShowNavigationBar() {
        return true;
    }

    protected abstract void setInputEnabled(boolean z);

    protected void unLockFailedAnimation(int i) {
    }

    protected void clearTextsNoAnimator() {
        clearTexts();
    }

    public KeyguardAbsSecurityView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mScreenObserver = new ScreenLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView.1
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOff() {
                if (KeyguardAbsSecurityView.this.mSwitcher != null) {
                    KeyguardAbsSecurityView.this.mSwitcher.reset(KeyguardAbsSecurityView.this.mLockPatternUtils.getLockoutAttemptDeadline(KeyguardUpdateMonitor.getCurrentUser()));
                }
                if (KeyguardAbsSecurityView.this.mNavigationBar != null) {
                    KeyguardAbsSecurityView.this.mNavigationBar.clearPressedAnimatorState();
                }
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOn() {
                boolean zIsBiometricUnlockPossible = KeyguardAbsSecurityView.this.isBiometricUnlockPossible(BiometricSourceType.FACE);
                boolean zShouldLockout = KeyguardAbsSecurityView.this.shouldLockout();
                KgdLogUtil.normal(KeyguardAbsSecurityView.TAG, "onScreenTurnedOn(), isFaceUnlockPossible=" + zIsBiometricUnlockPossible + ", shouldLockout=" + zShouldLockout);
                if (!zIsBiometricUnlockPossible) {
                    KeyguardAbsSecurityView keyguardAbsSecurityView = KeyguardAbsSecurityView.this;
                    keyguardAbsSecurityView.updateMessageDisplay(keyguardAbsSecurityView.getDisplayState(), new Object[0]);
                }
                if (KeyguardAbsSecurityView.this.mSwitcher == null || zShouldLockout) {
                    return;
                }
                KeyguardAbsSecurityView.this.mSwitcher.enterNormal();
            }
        };
        this.mKeyguardUtils = KeyguardUtils.getKeyguardUtils(context);
        this.mIsClosedSuperFirewall = this.mKeyguardUtils.isClosedSuperFirewall();
        this.mUpdateMonitor.updateIsShowFpWhenBouncer(false);
        this.mDefaultDisplayMetrics = KeyguardUtils.updateDisplayConfiguration(context).getResources().getDisplayMetrics();
        this.mLockPatternUtilsNative = new LockPatternUtilsNative(context);
    }

    @Override // android.view.View
    @SuppressLint({"ClickableViewAccessibility"})
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mMessageArea = (ColorKeyguardMessageArea) findViewById(R.id.coloros_keyguard_message_area);
        setTextSizeWithoutScale(this.mMessageArea, 20.0f);
        if (canSwitchState()) {
            this.mForgetPwBtn = (Button) findViewById(R.id.keyguard_forget_password_button);
            setTextSizeWithoutScale(this.mForgetPwBtn, 14.0f);
            this.mForgetPwBtn.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardAbsSecurityView$BF3Xn34Zeyxx9yTavXffRXmxXQ8
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$onFinishInflate$0$KeyguardAbsSecurityView(view);
                }
            });
            this.mForgetPwBtn.setOnTouchListener(new SecurityTouchListener(null));
            this.mForgetTipsView = new ColorToolTips(this.mContext, 1);
            this.mForgetTipsView.setDismissOnTouchOutside(true);
            this.mForgetTipsView.setContent(this.mContext.getString(R.string.keyguard_forget_password_button_tip));
            this.mShowPwBtn = (ColorButton) findViewById(R.id.keyguard_show_password_btn);
            if (OnScreenFingerprintControl.sIconMarginBottom > 500) {
                ((RelativeLayout.LayoutParams) this.mShowPwBtn.getLayoutParams()).bottomMargin = getResources().getDimensionPixelOffset(R.dimen.kgd_show_password_btn_margin_bottom_high);
            }
            setTextSizeWithoutScale(this.mShowPwBtn, 14.0f);
            this.mShowPwBtn.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardAbsSecurityView$3A5BTRG6vfsgI3ONGTzGO0JlRc0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$onFinishInflate$1$KeyguardAbsSecurityView(view);
                }
            });
            this.mFlingDetector = new KeyguardFlingDetector(this.mContext);
            this.mFlingDetector.setOnKeyguardFlingListener(new KeyguardFlingDetector.OnKeyguardFlingListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$kPYs4ik6pELKG2ffiqqYaWYla00
                @Override // com.coloros.systemui.keyguard.security.KeyguardFlingDetector.OnKeyguardFlingListener
                public final void onKeyguardFling(float f, float f2) {
                    this.f$0.onFling(f, f2);
                }
            });
        }
        if (needShowNavigationBar()) {
            this.mNavigationBar = (KeyguardNavigationBar) findViewById(R.id.keyguard_navigation_bar);
            if (this.mNavigationBar.getEmergencyButton() != null) {
                ((EmergencyButton) this.mNavigationBar.getEmergencyButton()).setCallback(this);
            }
            setTextSizeWithoutScale(this.mNavigationBar.getEmergencyButton(), 14.0f);
            setTextSizeWithoutScale(this.mNavigationBar.getBackButton(), 14.0f);
        }
    }

    public /* synthetic */ void lambda$onFinishInflate$0$KeyguardAbsSecurityView(View view) {
        this.mForgetTipsView.show(this.mForgetPwBtn);
    }

    public /* synthetic */ void lambda$onFinishInflate$1$KeyguardAbsSecurityView(View view) {
        this.mSwitcher.enterNormal();
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (canSwitchState() && this.mSwitcher == null) {
            initKeyguardSecuritySwitcher();
            this.mSwitcher.setOnStateChangedListener(this);
        }
        KeyguardNavigationBar keyguardNavigationBar = this.mNavigationBar;
        if (keyguardNavigationBar != null) {
            keyguardNavigationBar.registerNavActionListener(this);
        }
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenObserver);
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        KeyguardNavigationBar keyguardNavigationBar = this.mNavigationBar;
        if (keyguardNavigationBar != null) {
            keyguardNavigationBar.registerNavActionListener(null);
        }
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).removeObserver(this.mScreenObserver);
        this.mVerifyManager.postRpmbCheckTask(this.mRpmbCheckTask);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEventPreIme(KeyEvent keyEvent) {
        if (!KeyguardFeatureOption.isSupportKeyguardExpVersion()) {
            KgdLogUtil.normal(TAG, "dispatchKeyEventPreIme KeyCode = " + keyEvent.getKeyCode());
            if (keyEvent.getKeyCode() == 4 && keyEvent.getAction() == 1) {
                onBackActionClicked(1);
            }
        }
        return super.dispatchKeyEventPreIme(keyEvent);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        if (KeyguardFeatureOption.isSupportKeyguardExpVersion()) {
            KgdLogUtil.normal(TAG, "dispatchKeyEvent KeyCode = " + keyEvent.getKeyCode());
            if (keyEvent.getKeyCode() == 4) {
                onBackActionClicked(1);
                return false;
            }
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    protected void updateMessageDisplay(int i, Object... objArr) {
        String string;
        int i2;
        if (i != 1001) {
            int i3 = R.string.keyguard_fingerprint_face_failed_attempts_countdown;
            switch (i) {
                case 1:
                    if (shouldBiometricLockout()) {
                        KgdLogUtil.normal(TAG, "updateMessageDisplay msg can not be changed when lockout");
                        return;
                    }
                    string = getMessageInBiometric();
                    break;
                case 2:
                    if (objArr == null || objArr.length < 1 || !(objArr[0] instanceof Integer)) {
                        Log.e(TAG, "updateMessageDisplay MSG_DISPLAY_STATE_PWD_COUNTDOWN args number exception!");
                        return;
                    }
                    string = this.mContext.getString(R.string.keyguard_password_failed_attempts_countdown, (Integer) objArr[0]);
                    break;
                case 3:
                    string = getMessageInBiometric();
                    break;
                case 4:
                    if (objArr == null || objArr.length < 1 || !(objArr[0] instanceof Integer)) {
                        Log.e(TAG, "updateMessageDisplay MSG_DISPLAY_STATE_FP_COUNTDOWN args number exception!");
                        return;
                    }
                    Context context = this.mContext;
                    if (!isBiometricUnlockEnable(BiometricSourceType.FACE)) {
                        i3 = R.string.keyguard_fingerprint_failed_attempts_countdown;
                    }
                    string = context.getString(i3, (Integer) objArr[0]);
                    break;
                    break;
                case 5:
                    string = getMessageInBiometric();
                    break;
                case 6:
                    if (objArr == null || objArr.length < 1 || !(objArr[0] instanceof Integer)) {
                        Log.e(TAG, "updateMessageDisplay MSG_DISPLAY_STATE_FACEUNLOCK_COUNTDOWN args number exception!");
                        return;
                    }
                    Context context2 = this.mContext;
                    if (!isBiometricUnlockEnable(BiometricSourceType.FINGERPRINT)) {
                        i3 = R.string.keyguard_face_failed_attempts_countdown;
                    }
                    string = context2.getString(i3, (Integer) objArr[0]);
                    break;
                    break;
                case 7:
                    if (shouldLockout()) {
                        KgdLogUtil.normal(TAG, "updateMessageDisplay, lockout, why=" + i);
                        return;
                    }
                    string = this.mContext.getString(R.string.keyguard_verify_password_when_reboot);
                    break;
                    break;
                case 8:
                    if (shouldLockout()) {
                        KgdLogUtil.normal(TAG, "updateMessageDisplay, lockout, why=" + i);
                        return;
                    }
                    string = this.mContext.getString(R.string.keyguard_strong_auth_timeout_title);
                    break;
                    break;
                case 9:
                    if (isBiometricUnlockPossible(BiometricSourceType.FACE)) {
                        i2 = this.mIsFaceDetectionRunning ? R.string.keyguard_faceunlock_note_none : R.string.keyguard_unlock_with_fingerprint_face;
                    } else {
                        i2 = R.string.keyguard_unlock_with_fingerprint;
                    }
                    string = this.mContext.getString(i2);
                    break;
                default:
                    if (shouldLockout() || shouldBiometricLockout()) {
                        KgdLogUtil.normal(TAG, "updateMessageDisplay, lockout, why=" + i);
                        return;
                    }
                    string = getMessageInBiometric();
                    break;
                    break;
            }
        } else {
            string = this.mContext.getString(isPattern() ? R.string.keyguard_unlock_with_pattern : R.string.keyguard_unlock_with_password);
        }
        KgdLogUtil.normal(TAG, "updateMessageDisplay why = " + i);
        this.mMessageArea.setMessage(string);
    }

    /* JADX WARN: Code duplicated, block: B:34:0x00a8  */
    private String getMessageInBiometric() {
        int i;
        if (this.mVerifyManager.needVerifyPwdWhenSysRebooted()) {
            return this.mContext.getString(R.string.keyguard_verify_password_when_reboot);
        }
        if (this.mVerifyManager.isStrongAuthTimeOut()) {
            return this.mContext.getString(R.string.keyguard_strong_auth_timeout_title);
        }
        boolean zIsBiometricUnlockPossible = isBiometricUnlockPossible(BiometricSourceType.FINGERPRINT);
        boolean zIsBiometricUnlockPossible2 = isBiometricUnlockPossible(BiometricSourceType.FACE);
        boolean zIsSupportOnScreenFingerprint = KeyguardFeatureOption.isSupportOnScreenFingerprint();
        KeyguardSecuritySwitcher keyguardSecuritySwitcher = this.mSwitcher;
        boolean z = keyguardSecuritySwitcher != null && keyguardSecuritySwitcher.isInBiometricState();
        KgdLogUtil.normal(TAG, "getMessageInBiometric(), fpUnlockPossible=" + zIsBiometricUnlockPossible + ", faceUnlockPossible=" + zIsBiometricUnlockPossible2 + ", isFpOnScreen=" + zIsSupportOnScreenFingerprint + ", isFaceChecking=" + this.mIsFaceDetectionRunning + ", isInBiometricState=" + z);
        int i2 = isPattern() ? R.string.keyguard_unlock_with_pattern : R.string.keyguard_unlock_with_password;
        if (zIsBiometricUnlockPossible && zIsBiometricUnlockPossible2) {
            if (zIsSupportOnScreenFingerprint) {
                if (!this.mIsFaceDetectionRunning) {
                    i = z ? R.string.keyguard_unlock_with_fingerprint_face : R.string.keyguard_unlock_with_fingerprint_face_by_slide_up;
                    i2 = i;
                }
            } else if (!this.mIsFaceDetectionRunning) {
                i2 = R.string.keyguard_unlock_with_face_by_slide_up;
            }
            i2 = R.string.keyguard_faceunlock_note_none;
        } else if (zIsBiometricUnlockPossible && zIsSupportOnScreenFingerprint) {
            i = z ? R.string.keyguard_unlock_with_fingerprint : R.string.keyguard_unlock_with_fingerprint_by_slide_up;
            i2 = i;
        } else if (zIsBiometricUnlockPossible2) {
            if (this.mIsFaceDetectionRunning) {
                i2 = R.string.keyguard_faceunlock_note_none;
            } else {
                i2 = R.string.keyguard_unlock_with_face_by_slide_up;
            }
        }
        return this.mContext.getString(i2);
    }

    /* JADX WARN: Type inference failed for: r12v6, types: [com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView$2] */
    protected final void handleAttemptLockout(long j, final int i) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        long jCeil = (long) Math.ceil((j - jElapsedRealtime) / 1000.0d);
        KgdLogUtil.normal(TAG, "handleAttemptLockout(), deadline=" + j + ", elapsedRealtime=" + jElapsedRealtime + ", countDownSeconds=" + jCeil + ", type=" + i);
        cancelCountdown();
        clearTexts();
        if (i == 2) {
            setInputEnabled(false);
            KeyguardSecuritySwitcher keyguardSecuritySwitcher = this.mSwitcher;
            if (keyguardSecuritySwitcher != null) {
                keyguardSecuritySwitcher.enterLockout();
            }
            if (KeyguardCustomizeManager.getInstance().isCustomVersion()) {
                if (KeyguardCustomizeManager.getInstance().needDisableForgetPassword()) {
                    this.mForgetPwBtn.setText("");
                    this.mForgetPwBtn.setClickable(false);
                } else {
                    this.mForgetPwBtn.setText(this.mContext.getString(R.string.kg_forget_password));
                    this.mForgetPwBtn.setClickable(true);
                }
            }
        }
        this.mCountdownTimer = new CountDownTimer(jCeil * 1000, 1000L) { // from class: com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView.2
            private int mLastMillis = -1;

            @Override // android.os.CountDownTimer
            public void onTick(long j2) {
                int iRound = (int) Math.round(j2 / 1000.0d);
                if (iRound <= 0 || iRound == this.mLastMillis) {
                    return;
                }
                KeyguardAbsSecurityView.this.updateMessageDisplay(i, Integer.valueOf(iRound));
                this.mLastMillis = iRound;
            }

            @Override // android.os.CountDownTimer
            public void onFinish() {
                KgdLogUtil.normal(KeyguardAbsSecurityView.TAG, "handleAttemptLockout(), mCountdownTimer onFinish, type=" + i);
                KeyguardAbsSecurityView keyguardAbsSecurityView = KeyguardAbsSecurityView.this;
                keyguardAbsSecurityView.updateMessageDisplay(keyguardAbsSecurityView.getDisplayState(), new Object[0]);
                KeyguardAbsSecurityView.this.mCountdownTimer = null;
                if (i == 2) {
                    KeyguardAbsSecurityView.this.setInputEnabled(true);
                    KeyguardAbsSecurityView.this.shouldLockout();
                    if (KeyguardAbsSecurityView.this.mSwitcher != null) {
                        KeyguardAbsSecurityView.this.mSwitcher.enterNormal();
                    }
                }
                if (KeyguardAbsSecurityView.this.mVerifyManager.getIsVerifyRebootAfterLockout()) {
                    KgdLogUtil.normal(KeyguardAbsSecurityView.TAG, "need verify after lockout finish.");
                    KeyguardAbsSecurityView.this.mVerifyManager.setIsVerifyRebootAfterLockout(false);
                    KeyguardAbsSecurityView.this.mVerifyManager.checkRpmbWhenReboot();
                }
            }
        }.start();
        stopFaceChecking();
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void reset() {
        boolean zIsBouncer = this.mUpdateMonitor.isBouncer();
        long lockoutAttemptDeadline = this.mLockPatternUtils.getLockoutAttemptDeadline(KeyguardUpdateMonitor.getCurrentUser());
        KgdLogUtil.normal(TAG, "reset(), deadline=" + lockoutAttemptDeadline + ", isBouncer=" + zIsBouncer + ", mHasDismissAction=" + this.mHasDismissAction);
        if (!zIsBouncer) {
            KeyguardSecuritySwitcher keyguardSecuritySwitcher = this.mSwitcher;
            if (keyguardSecuritySwitcher != null) {
                keyguardSecuritySwitcher.reset(lockoutAttemptDeadline);
            }
            this.mUpdateMonitor.setExeDismiss(false);
        }
        KeyguardNavigationBar keyguardNavigationBar = this.mNavigationBar;
        if (keyguardNavigationBar != null) {
            keyguardNavigationBar.clearPressedAnimatorState();
        }
    }

    private void cancelCountdown() {
        if (this.mCountdownTimer != null) {
            KgdLogUtil.normal(TAG, "cancelCountdown");
            this.mCountdownTimer.cancel();
            this.mCountdownTimer = null;
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        boolean zShouldLockout = shouldLockout();
        KgdLogUtil.normal(TAG, "onResume(), why=" + i + ", shouldLockout=" + zShouldLockout);
        setFocusableInTouchMode(true);
        requestFocus();
        if (zShouldLockout) {
            handleAttemptLockout(this.mLockPatternUtils.getLockoutAttemptDeadline(KeyguardUpdateMonitor.getCurrentUser()), 2);
            return;
        }
        boolean zNeedVerify = this.mVerifyManager.needVerify();
        if (zNeedVerify) {
            cancelCountdown();
        }
        KeyguardSecuritySwitcher keyguardSecuritySwitcher = this.mSwitcher;
        if (keyguardSecuritySwitcher == null || keyguardSecuritySwitcher.isInNormalState()) {
            setInputEnabled(true);
        }
        if (shouldBiometricLockout() && !zNeedVerify) {
            long biometricDeadline = getBiometricDeadline(BiometricSourceType.FINGERPRINT);
            if (biometricDeadline != 0) {
                handleAttemptLockout(biometricDeadline, 4);
            } else {
                long biometricDeadline2 = getBiometricDeadline(BiometricSourceType.FACE);
                if (biometricDeadline2 != 0) {
                    handleAttemptLockout(biometricDeadline2, 6);
                }
            }
        }
        if (i == 2) {
            updateMessageDisplay(0, new Object[0]);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onPause() {
        KgdLogUtil.normal(TAG, "onPause");
        clearPendingLockCheck();
        clearTextsNoAnimator();
        clearFocus();
        setFocusableInTouchMode(false);
        ColorToolTips colorToolTips = this.mForgetTipsView;
        if (colorToolTips == null || !colorToolTips.isShowing()) {
            return;
        }
        this.mForgetTipsView.dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getDisplayState() {
        boolean zIsUnlockingWithBiometricsPossible = this.mUpdateMonitor.isUnlockingWithBiometricsPossible(KeyguardUpdateMonitor.getCurrentUser());
        if (this.mVerifyManager.needVerifyPwdWhenSysRebooted() && zIsUnlockingWithBiometricsPossible) {
            return 7;
        }
        if (this.mVerifyManager.isStrongAuthTimeOut()) {
            return 8;
        }
        return this.mUpdateMonitor.needVerifyPwdAfterManuallyLocked() ? 1001 : 0;
    }

    @Override // com.coloros.systemui.keyguard.security.ISecurityNavProxy.OnNavClickListener
    public void onBackActionClicked(int i) {
        stopFaceChecking();
        KeyguardSecurityStatistic.sendOnBackPressed(this.mContext, i);
        this.mCallback.onKeyguardBackPressed();
        ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).setLeaveOpenOnKeyguardHide(false);
    }

    protected void setHypnusAction() {
        if (this.mHypnus == null) {
            this.mHypnus = Hypnus.getHypnus();
        }
        this.mHypnus.hypnusSetAction(15, 1000);
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void onFaceRunningStateChanged() {
        boolean zIsBouncer = this.mUpdateMonitor.isBouncer();
        KgdLogUtil.normal(TAG, "onFaceRunningStateChanged(), isRunning=" + this.mIsFaceDetectionRunning + ", isBouncer=" + zIsBouncer);
        if (this.mIsFaceDetectionRunning) {
            this.mMessageArea.clearMsg();
            return;
        }
        if (this.mUpdateMonitor.isFaceAuthSucceed()) {
            return;
        }
        KeyguardSecuritySwitcher keyguardSecuritySwitcher = this.mSwitcher;
        if ((keyguardSecuritySwitcher == null || keyguardSecuritySwitcher.isInNormalState()) && zIsBouncer) {
            updateMessageDisplay(0, new Object[0]);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void onBiometricNoMatch(BiometricSourceType biometricSourceType, long j) {
        KeyguardSecuritySwitcher keyguardSecuritySwitcher;
        KeyguardSecuritySwitcher keyguardSecuritySwitcher2;
        KgdLogUtil.normal(TAG, "onBiometricNoMatch, type=" + biometricSourceType + ", deadline=" + j);
        if (shouldLockout()) {
            KgdLogUtil.normal(TAG, "onBiometricNoMatch, CountDownTimer is running and return");
            return;
        }
        int i = AnonymousClass4.$SwitchMap$android$hardware$biometrics$BiometricSourceType[biometricSourceType.ordinal()];
        if (i == 1) {
            if (!this.mIsFaceDetectionRunning && (keyguardSecuritySwitcher = this.mSwitcher) != null) {
                keyguardSecuritySwitcher.enterNormal();
            }
            if (j != 0) {
                handleAttemptLockout(j, 4);
                return;
            }
            KeyguardSecuritySwitcher keyguardSecuritySwitcher3 = this.mSwitcher;
            if (keyguardSecuritySwitcher3 == null || keyguardSecuritySwitcher3.isInNormalState()) {
                updateMessageDisplay(3, new Object[0]);
                return;
            }
            return;
        }
        if (i != 2) {
            return;
        }
        if (!OnScreenFingerprintControl.getInstanace(this.mContext).isTouchDownNow() && (keyguardSecuritySwitcher2 = this.mSwitcher) != null) {
            keyguardSecuritySwitcher2.enterNormal();
        }
        if (j != 0) {
            handleAttemptLockout(j, 6);
            return;
        }
        KeyguardSecuritySwitcher keyguardSecuritySwitcher4 = this.mSwitcher;
        if (keyguardSecuritySwitcher4 == null || keyguardSecuritySwitcher4.isInNormalState()) {
            updateMessageDisplay(5, new Object[0]);
            unLockFailedAnimation(3);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView$4, reason: invalid class name */
    static /* synthetic */ class AnonymousClass4 {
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

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void onFaceError() {
        if (shouldLockout() || shouldBiometricLockout()) {
            KgdLogUtil.normal(TAG, "onFaceError, CountDownTimer is running and return");
        } else if (this.mUpdateMonitor.isBouncer()) {
            this.mMessageArea.setErrorMsg(KeyguardFaceUnlockHelper.getInstance(this.mContext).getFaceErrorTips(), getMessageInBiometric());
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onFling(float f, float f2) {
        if ((f2 < 0.0f && (-f2) > f) && this.mUpdateMonitor.isBouncer()) {
            enterBiometric(true, false);
        }
    }

    private boolean enterBiometric(boolean z, boolean z2) {
        KeyguardSecuritySwitcher keyguardSecuritySwitcher = this.mSwitcher;
        if (keyguardSecuritySwitcher != null && !keyguardSecuritySwitcher.isInLockoutState() && !this.mVerifyManager.needVerify()) {
            boolean zIsBiometricUnlockPossible = isBiometricUnlockPossible(BiometricSourceType.FINGERPRINT);
            boolean zIsBiometricUnlockPossible2 = isBiometricUnlockPossible(BiometricSourceType.FACE);
            boolean zIsSupportOnScreenFingerprint = KeyguardFeatureOption.isSupportOnScreenFingerprint();
            if (z && zIsBiometricUnlockPossible2 && (!zIsBiometricUnlockPossible || !zIsSupportOnScreenFingerprint)) {
                this.mUpdateMonitor.startListeningForFaceUnlock(4);
                KgdLogUtil.normal(TAG, "enterBiometric(), just face enable, start detection.");
                return false;
            }
            if (zIsBiometricUnlockPossible && zIsSupportOnScreenFingerprint && !shouldLockout() && !shouldBiometricLockout()) {
                this.mSwitcher.enterBiometric(z2);
                return true;
            }
        }
        return false;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        this.mCallback.userActivity();
        KeyguardSecuritySwitcher keyguardSecuritySwitcher = this.mSwitcher;
        if (keyguardSecuritySwitcher != null && ((keyguardSecuritySwitcher.isInNormalState() && !isPattern()) || this.mSwitcher.isInBiometricState())) {
            this.mFlingDetector.onTouchEvent(motionEvent);
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void onPendingLockCheckedSuccess(int i) {
        super.onPendingLockCheckedSuccess(i);
        cancelCountdown();
    }

    protected void setTextSizeWithoutScale(TextView textView, float f) {
        if (textView == null || textView.getPaint() == null) {
            return;
        }
        float fApplyDimension = TypedValue.applyDimension(1, f, this.mDefaultDisplayMetrics);
        if (textView.getTextSize() == fApplyDimension) {
            return;
        }
        textView.getPaint().setTextSize(fApplyDimension);
    }

    public void onStateChangeStart(int i) {
        if (i == 1) {
            this.mNavigationBar.setClickable(false);
        } else if (i == 0 && this.mSwitcher.isInBiometricState()) {
            this.mUpdateMonitor.updateIsShowFpWhenBouncer(false);
            this.mUpdateMonitor.updateFingerprintListeningState();
        }
        if (this.mSwitcher.isInNormalState()) {
            setInputEnabled(false);
            clearTextsNoAnimator();
        }
        if (this.mForgetTipsView.isShowing()) {
            this.mForgetTipsView.dismiss();
        }
    }

    public void onStateChangeFinish(int i) {
        KeyguardNavigationBar keyguardNavigationBar;
        if (i == 0 && (keyguardNavigationBar = this.mNavigationBar) != null) {
            keyguardNavigationBar.clearPressedAnimatorState();
        }
        if (this.mSwitcher.isInNormalState()) {
            setInputEnabled(true);
            KeyguardNavigationBar keyguardNavigationBar2 = this.mNavigationBar;
            if (keyguardNavigationBar2 != null) {
                keyguardNavigationBar2.setClickable(true);
            }
            this.mShowPwBtn.setScaleX(1.0f);
            this.mShowPwBtn.setScaleY(1.0f);
            updateMessageDisplay(0, new Object[0]);
        } else if (this.mSwitcher.isInBiometricState()) {
            this.mUpdateMonitor.startListeningForFaceUnlock(4);
            this.mUpdateMonitor.updateIsShowFpWhenBouncer(true);
            this.mUpdateMonitor.updateFingerprintListeningState();
            updateMessageDisplay(9, new Object[0]);
        }
        if (this.mForgetTipsView.isShowing()) {
            this.mForgetTipsView.dismiss();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void startAppearAnimation() {
        boolean z = false;
        if (this.mSwitcher == null || this.mVerifyManager.isSystemReboot() || ((this.mHasDismissAction && enterBiometric(false, true)) || (this.mUpdateMonitor.isKeyguardOccluded() && KeyguardUtils.isVirtualNavBar(this.mContext)))) {
            z = true;
        }
        if (z) {
            return;
        }
        this.mSwitcher.startAppearAnimation();
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public boolean startDisappearAnimation(Runnable runnable) {
        if (this.mSwitcher == null || this.mVerifyManager.isSystemReboot() || this.mUpdateMonitor.isBiometricAuthenticationSucceeded()) {
            return false;
        }
        return this.mSwitcher.startDisappearAnimation(runnable);
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void updateSecurityMessageDisplay(int i) {
        updateMessageDisplay(i, new Object[0]);
    }

    protected void startPendingLockCheck(final String str) {
        final int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        this.mPendingLockCheckSeq++;
        KgdLogUtil.normal(TAG, "startPendingLockCheck, uIndex=" + currentUser + ", entry=" + str.hashCode() + ", seq=" + this.mPendingLockCheckSeq);
        setInputEnabled(false);
        LockPatternCheckerNative.OnCheckCallbackNative onCheckCallbackNative = new LockPatternCheckerNative.OnCheckCallbackNative() { // from class: com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView.3
            int mSeq;

            {
                this.mSeq = KeyguardAbsSecurityView.this.mPendingLockCheckSeq;
            }

            @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
            public void onEarlyMatched() {
                LogUtil.normal(LogUtil.TAG_COMMON, KeyguardAbsSecurityView.TAG, "onPendingLockCheckedSuccess(), uIndex=" + currentUser + ", seq=" + this.mSeq);
                KeyguardAbsSecurityView.this.onPendingLockCheckedSuccess(currentUser);
                KeyguardSecurityStatistic.sendOnPasswordChecked(KeyguardAbsSecurityView.this.mContext, true, KeyguardAbsSecurityView.this.getPasswordMode());
                KeyguardAbsSecurityView keyguardAbsSecurityView = KeyguardAbsSecurityView.this;
                keyguardAbsSecurityView.mRpmbCheckTask = new RpmbCheckTask(str, keyguardAbsSecurityView.getPasswordQuality(), KeyguardAbsSecurityView.this.isPattern(), currentUser, KeyguardAbsSecurityView.this.mUpdateMonitor.getLockPatternUtils());
            }

            @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
            public void onChecked(boolean z, int i) {
                KeyguardAbsSecurityView.this.setInputEnabled(true);
                if (!z) {
                    LogUtil.normal(LogUtil.TAG_COMMON, KeyguardAbsSecurityView.TAG, "onPendingLockCheckedFailed(), uIndex=" + currentUser + ", seq=" + this.mSeq + ", timeoutMs=" + i);
                    KeyguardAbsSecurityView.this.onPendingLockCheckedFailed(currentUser, i);
                    if (i > 0) {
                        KeyguardAbsSecurityView keyguardAbsSecurityView = KeyguardAbsSecurityView.this;
                        keyguardAbsSecurityView.handleAttemptLockout(keyguardAbsSecurityView.mLockPatternUtils.setLockoutAttemptDeadline(currentUser, i), 2);
                        KeyguardSecurityStatistic.sendOnPwdLockout(KeyguardAbsSecurityView.this.mContext);
                    } else {
                        KeyguardAbsSecurityView.this.updateMessageDisplay(1, new Object[0]);
                    }
                    KeyguardSecurityStatistic.sendOnPasswordChecked(KeyguardAbsSecurityView.this.mContext, false, KeyguardAbsSecurityView.this.getPasswordMode());
                }
                KeyguardAbsSecurityView.this.mPendingLockCheck = null;
            }

            @Override // com.color.compat.internal.widget.LockPatternCheckerNative.OnCheckCallbackNative
            public void onCancelled() {
                LogUtil.normal(LogUtil.TAG_COMMON, KeyguardAbsSecurityView.TAG, "mPendingLockCheck.onCancelled(), seq=" + this.mSeq);
                KeyguardAbsSecurityView.this.setInputEnabled(true);
                KeyguardAbsSecurityView.this.clearTexts();
            }
        };
        if (isPattern()) {
            this.mPendingLockCheck = LockPatternCheckerNative.checkPattern(this.mLockPatternUtilsNative, str.getBytes(StandardCharsets.UTF_8), currentUser, onCheckCallbackNative);
        } else {
            this.mPendingLockCheck = LockPatternCheckerNative.checkPassword(this.mLockPatternUtilsNative, str.getBytes(StandardCharsets.UTF_8), currentUser, onCheckCallbackNative);
        }
    }

    protected void clearPendingLockCheck() {
        AsyncTask<?, ?, ?> asyncTask = this.mPendingLockCheck;
        if (asyncTask == null) {
            return;
        }
        KgdLogUtil.normal(TAG, "clearPendingLockCheck, seq=" + this.mPendingLockCheckSeq + ", couldCancelled=" + asyncTask.cancel(false));
        this.mPendingLockCheck = null;
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onFullyHidden() {
        clearTextsNoAnimator();
        if (isBiometricUnlockPossible(BiometricSourceType.FACE)) {
            this.mMessageArea.clearMsg();
        }
    }
}
