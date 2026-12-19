package com.coloros.systemui.keyguard.security;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.os.Trace;
import android.view.View;
import androidx.annotation.Nullable;
import com.android.keyguard.EmergencyButton;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardSecuritySwitcher {
    public static final int STATE_BIOMETRIC = 1;
    private static final int STATE_LOCKOUT = 2;
    public static final int STATE_NORMAL = 0;
    private static final String TAG = "KeyguardSecuritySwitcher";
    private Animator mAppearSet;
    private View mContainerView;
    private int mCurrentState = 0;
    private Runnable mDisappearFinishRunnable;
    private Animator mDisappearSet;
    private View mEditView;
    private EmergencyButton mEmergencyView;
    private Animator mEnterBiometricSet;
    private Animator mEnterLockoutSet;
    private Animator mExitBiometricSet;
    private Animator mExitLockoutSet;
    private View mForgetPasswordView;
    private boolean mIsAnimRunning;
    private View mKeyboardView;
    private OnStateChangedListener mListener;
    private View mMessageView;
    private View mNavigationView;
    private View mShowPasswordView;

    public interface OnStateChangedListener {
        void onStateChangeFinish(int i);

        void onStateChangeStart(int i);
    }

    public KeyguardSecuritySwitcher(View view, View view2, @Nullable View view3, @Nullable EmergencyButton emergencyButton, View view4, View view5, View view6, View view7) {
        this.mContainerView = view;
        this.mMessageView = view2;
        this.mEditView = view3;
        this.mEmergencyView = emergencyButton;
        this.mKeyboardView = view4;
        this.mNavigationView = view5;
        this.mForgetPasswordView = view6;
        this.mShowPasswordView = view7;
    }

    public void startAppearAnimation() {
        if (!this.mIsAnimRunning && this.mCurrentState == 0 && ValueAnimator.areAnimatorsEnabled()) {
            KgdLogUtil.normal(TAG, "startAppearAnimation()");
            this.mIsAnimRunning = true;
            Trace.traceBegin(8L, "KeyguardSecuritySwitcher#startAppearAnimation");
            initAppearAnimator();
            this.mAppearSet.start();
            Trace.traceEnd(8L);
        }
    }

    public boolean startDisappearAnimation(Runnable runnable) {
        if (this.mIsAnimRunning || this.mCurrentState != 0 || !ValueAnimator.areAnimatorsEnabled()) {
            return false;
        }
        KgdLogUtil.normal(TAG, "startDisappearAnimation()");
        this.mDisappearFinishRunnable = runnable;
        this.mIsAnimRunning = true;
        Trace.traceBegin(8L, "KeyguardSecuritySwitcher#startDisappearAnimation");
        initAppearAnimator();
        this.mDisappearSet.start();
        Trace.traceEnd(8L);
        return true;
    }

    private void initAppearAnimator() {
        if (this.mAppearSet == null || this.mDisappearSet == null) {
            KeyguardSecurityNormalState keyguardSecurityNormalState = new KeyguardSecurityNormalState(this.mContainerView, this.mMessageView, this.mEditView, this.mEmergencyView, this.mKeyboardView, this.mNavigationView, this.mForgetPasswordView, this.mShowPasswordView);
            this.mAppearSet = keyguardSecurityNormalState.getAppearAnimator();
            this.mDisappearSet = keyguardSecurityNormalState.getDisappearAnimator();
            AnimatorListenerAdapter animatorListenerAdapter = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher.1
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    KeyguardSecuritySwitcher.this.mIsAnimRunning = false;
                    KeyguardSecuritySwitcher.this.mDisappearFinishRunnable = null;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    KeyguardSecuritySwitcher.this.mIsAnimRunning = false;
                    if (KeyguardSecuritySwitcher.this.mDisappearFinishRunnable != null) {
                        KeyguardSecuritySwitcher.this.mDisappearFinishRunnable.run();
                        KeyguardSecuritySwitcher.this.mDisappearFinishRunnable = null;
                    }
                }
            };
            this.mAppearSet.addListener(animatorListenerAdapter);
            this.mDisappearSet.addListener(animatorListenerAdapter);
        }
    }

    private void initBiometricAnimator() {
        if (this.mEnterBiometricSet == null || this.mExitBiometricSet == null) {
            KeyguardSecurityBiometricState keyguardSecurityBiometricState = new KeyguardSecurityBiometricState(this.mContainerView, this.mMessageView, this.mEditView, this.mEmergencyView, this.mKeyboardView, this.mNavigationView, this.mForgetPasswordView, this.mShowPasswordView);
            this.mEnterBiometricSet = keyguardSecurityBiometricState.getAppearAnimator();
            this.mEnterBiometricSet.addListener(new StateAnimatorListener(1));
            this.mExitBiometricSet = keyguardSecurityBiometricState.getDisappearAnimator();
            this.mExitBiometricSet.addListener(new StateAnimatorListener(0));
        }
    }

    private void initLockoutAnimator() {
        if (this.mEnterLockoutSet == null || this.mExitLockoutSet == null) {
            KeyguardSecurityLockoutState keyguardSecurityLockoutState = new KeyguardSecurityLockoutState(this.mContainerView, this.mMessageView, this.mEditView, this.mEmergencyView, this.mKeyboardView, this.mNavigationView, this.mForgetPasswordView, this.mShowPasswordView);
            this.mEnterLockoutSet = keyguardSecurityLockoutState.getAppearAnimator();
            this.mEnterLockoutSet.addListener(new StateAnimatorListener(2));
            this.mExitLockoutSet = keyguardSecurityLockoutState.getDisappearAnimator();
            this.mExitLockoutSet.addListener(new StateAnimatorListener(0));
        }
    }

    class StateAnimatorListener extends AnimatorListenerAdapter {
        private int mToState;

        StateAnimatorListener(int i) {
            this.mToState = i;
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationStart(Animator animator) {
            KeyguardSecuritySwitcher.this.mListener.onStateChangeStart(this.mToState);
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            int i = KeyguardSecuritySwitcher.this.mCurrentState;
            KeyguardSecuritySwitcher.this.mCurrentState = this.mToState;
            KeyguardSecuritySwitcher.this.mListener.onStateChangeFinish(i);
            KeyguardSecuritySwitcher.this.mIsAnimRunning = false;
        }
    }

    public void setOnStateChangedListener(OnStateChangedListener onStateChangedListener) {
        this.mListener = onStateChangedListener;
    }

    public int getCurrentState() {
        return this.mCurrentState;
    }

    public boolean isInNormalState() {
        return this.mCurrentState == 0;
    }

    public boolean isInBiometricState() {
        return this.mCurrentState == 1;
    }

    public boolean isInLockoutState() {
        return this.mCurrentState == 2;
    }

    public void enterNormal() {
        if (isInNormalState() || this.mIsAnimRunning) {
            return;
        }
        KgdLogUtil.normal(TAG, "enterNormal(), mCurrentState=" + this.mCurrentState);
        this.mIsAnimRunning = true;
        if (isInBiometricState()) {
            initBiometricAnimator();
            this.mExitBiometricSet.start();
        } else {
            initLockoutAnimator();
            this.mExitLockoutSet.start();
        }
    }

    public void enterLockout() {
        if (isInLockoutState() || this.mIsAnimRunning) {
            return;
        }
        KgdLogUtil.normal(TAG, "enterLockout(), mCurrentState=" + this.mCurrentState);
        this.mIsAnimRunning = true;
        initLockoutAnimator();
        this.mEnterLockoutSet.start();
    }

    public void enterBiometric(boolean z) {
        if (isInBiometricState()) {
            enterNormal();
            return;
        }
        if (this.mIsAnimRunning) {
            return;
        }
        KgdLogUtil.normal(TAG, "enterBiometric(), mCurrentState=" + this.mCurrentState + ", isImmediately=" + z);
        this.mIsAnimRunning = true;
        if (z) {
            enterImmediately(1);
        } else {
            initBiometricAnimator();
            this.mEnterBiometricSet.start();
        }
    }

    private void enterImmediately(int i) {
        boolean z = i == 0;
        this.mListener.onStateChangeStart(i);
        this.mContainerView.setAlpha(1.0f);
        this.mMessageView.setAlpha(1.0f);
        showOrHideImmediately(z, false, this.mEditView);
        showOrHideImmediately(z, false, this.mKeyboardView);
        if (z) {
            showOrHideImmediately(false, true, this.mShowPasswordView, this.mForgetPasswordView);
        } else if (i == 1) {
            showOrHideImmediately(true, true, this.mShowPasswordView);
        } else {
            showOrHideImmediately(true, true, this.mForgetPasswordView);
        }
        showOrHideImmediately(z, true, this.mEmergencyView);
        showOrHideImmediately((this.mEmergencyView == null && z) || (this.mEmergencyView != null && isInNormalState() && i == 2), false, this.mNavigationView);
        resetViewTranslationY(this.mContainerView, this.mMessageView, this.mEditView, this.mEmergencyView, this.mKeyboardView, this.mNavigationView, this.mForgetPasswordView, this.mShowPasswordView);
        int i2 = this.mCurrentState;
        this.mCurrentState = i;
        this.mListener.onStateChangeFinish(i2);
        this.mIsAnimRunning = false;
    }

    public void reset(long j) {
        KgdLogUtil.normal(TAG, "reset(), mCurrentState=" + this.mCurrentState + ", deadline=" + j);
        if (isInNormalState()) {
            return;
        }
        if (!isInLockoutState() || j == 0) {
            this.mIsAnimRunning = true;
            Animator[] animatorArr = {this.mEnterBiometricSet, this.mExitBiometricSet, this.mEnterLockoutSet, this.mExitLockoutSet};
            for (int i = 0; i < animatorArr.length; i++) {
                Animator animator = animatorArr[i];
                if (animator != null && animator.isRunning()) {
                    KgdLogUtil.normal(TAG, "reset(), cancel animSet, index=" + i);
                    animator.cancel();
                }
            }
            enterImmediately(0);
        }
    }

    private void showOrHideImmediately(boolean z, boolean z2, View... viewArr) {
        if (viewArr == null || viewArr.length <= 0) {
            return;
        }
        for (View view : viewArr) {
            if (view != null) {
                view.setAlpha(z ? 1.0f : 0.0f);
                if (z2) {
                    view.setVisibility(z ? 0 : 8);
                } else {
                    view.setClickable(z);
                }
            }
        }
    }

    private void resetViewTranslationY(View... viewArr) {
        if (viewArr == null || viewArr.length <= 0) {
            return;
        }
        for (View view : viewArr) {
            if (view != null && view.getTranslationY() != 0.0f) {
                view.setTranslationY(0.0f);
            }
        }
    }
}
