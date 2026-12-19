package com.coloros.systemui.keyguard.security.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.text.Editable;
import android.util.AttributeSet;
import com.aiunit.aon.AON.constants.AONEventInfo;
import com.android.keyguard.EmergencyButton;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher;
import com.coloros.systemui.keyguard.security.SecurityTouchListener;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardPasswordView extends ColorKeyguardAbsKeyInputView {
    private static final String DEFAULT_TEXTS = "********";
    private static final int MINIMUM_PASSWORD_LENGTH_BEFORE_REPORT = 3;
    private static final String TAG = "KeyguardPasswordView";
    private static final int UNLOCK_FAILED_ALPHA_DELAY_TIME = 150;
    private static final int UNLOCK_FAILED_ALPHA_DURATION = 200;
    private static final int UNLOCK_FAILED_ANIMATION_TIME = 450;
    private ObjectAnimator mAlphaAnim;
    private EmergencyButton mEmergencyButton;
    private ValueAnimator mTransAnim;

    private float translationValueForScale(float f) {
        double d = f;
        if (d >= 0.5d) {
            return d > 0.8d ? (f - 1.3f) * f : ((f - 0.6f) * (f - 3.7f)) + 0.18f;
        }
        float f2 = f - 0.5f;
        return ((-2.0f) * f2 * f2) + 0.5f;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected String getPasswordMode() {
        return KeyguardSecurityStatistic.CODE_SECURITY_MODE_PASSWORD;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected int getPasswordQuality() {
        return AONEventInfo.GESTURE_EVENT_BASE;
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView
    protected ColorKeyguardAbsKeyInputView.OkKeyGoState getDefaultOkKeyState() {
        return KeyguardUtils.isSystemFbeMode(this.mContext) ? ColorKeyguardAbsKeyInputView.OkKeyGoState.GO_DONE : ColorKeyguardAbsKeyInputView.OkKeyGoState.GO_BACK;
    }

    public ColorKeyguardPasswordView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        this.mCheckBox.requestLayout();
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.View
    @SuppressLint({"ClickableViewAccessibility"})
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mCheckBox.setVisibility(0);
        this.mEmergencyButton = (EmergencyButton) findViewById(R.id.password_view_emergency_call_button);
        EmergencyButton emergencyButton = this.mEmergencyButton;
        if (emergencyButton != null) {
            emergencyButton.setCallback(this);
            this.mEmergencyButton.setOnTouchListener(new SecurityTouchListener(null));
            setTextSizeWithoutScale(this.mEmergencyButton, 14.0f);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    public void setInputEnabled(boolean z) {
        super.setInputEnabled(z);
        this.mCheckBox.setEnabled(z);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void initKeyguardSecuritySwitcher() {
        this.mSwitcher = new KeyguardSecuritySwitcher(this, this.mMessageArea, this.mEditContainer, this.mEmergencyButton, this.mColorKeyboardView, this.mNavigationBar, this.mForgetPwBtn, this.mShowPwBtn);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void unLockFailedAnimation(int i) {
        if (this.mTransAnim == null) {
            this.mTransAnim = initTransAnim();
        }
        if (this.mAlphaAnim == null) {
            this.mAlphaAnim = ObjectAnimator.ofFloat(this.mEditText, "alpha", 1.0f, 0.0f);
            this.mAlphaAnim.setDuration(200L);
            this.mAlphaAnim.setStartDelay(150L);
            this.mAlphaAnim.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardPasswordView.1
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    ColorKeyguardPasswordView.this.fillTexts();
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    ColorKeyguardPasswordView.this.clearTexts();
                    ColorKeyguardPasswordView.this.mEditText.setAlpha(1.0f);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    ColorKeyguardPasswordView.this.clearTexts();
                    ColorKeyguardPasswordView.this.mEditText.setAlpha(1.0f);
                }
            });
        }
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(this.mTransAnim, this.mAlphaAnim);
        if (animatorSet.isRunning()) {
            return;
        }
        animatorSet.start();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void reset() {
        super.reset();
        this.mCheckBox.setChecked(false);
    }

    private ValueAnimator initTransAnim() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.3f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardPasswordView$u4UacQNnbHYFuy8JSK6Fuyt65cs
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$initTransAnim$0$ColorKeyguardPasswordView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardPasswordView.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                ColorKeyguardPasswordView.this.mEditTextBg.setScaleX(1.0f);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorKeyguardPasswordView.this.mEditTextBg.setScaleX(1.0f);
            }
        });
        valueAnimatorOfFloat.setDuration(450L);
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$initTransAnim$0$ColorKeyguardPasswordView(ValueAnimator valueAnimator) {
        this.mEditTextBg.setScaleX((translationValueForScale(((Float) valueAnimator.getAnimatedValue()).floatValue()) * 0.6f) + 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fillTexts() {
        this.mEditText.setText(DEFAULT_TEXTS);
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView
    protected void verifyPasswordAndUnlock() {
        if (this.mEditText.getText() == null) {
            KgdLogUtil.normal(TAG, "verifyPasswordAndUnlock(), getText null, return.");
            return;
        }
        String string = this.mEditText.getText().toString();
        clearPendingLockCheck();
        if (string.length() <= 3) {
            KgdLogUtil.normal(TAG, "verifyPasswordAndUnlock(), length < 4, return.");
        } else {
            setHypnusAction();
            startPendingLockCheck(string);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView, android.text.TextWatcher
    public void afterTextChanged(Editable editable) {
        if (KeyguardUtils.isSystemFbeMode(this.mContext)) {
            return;
        }
        if (editable.length() > 0) {
            if (DEFAULT_TEXTS.equals(editable.toString())) {
                return;
            }
            updateKeyboardOkKey(ColorKeyguardAbsKeyInputView.OkKeyGoState.GO_DONE, false);
            stopFaceChecking();
            return;
        }
        updateKeyboardOkKey(ColorKeyguardAbsKeyInputView.OkKeyGoState.GO_BACK, false);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher.OnStateChangedListener
    public void onStateChangeStart(int i) {
        super.onStateChangeStart(i);
        if (i != 0) {
            this.mEmergencyButton.setNeedUpdateToVisible(false);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher.OnStateChangedListener
    public void onStateChangeFinish(int i) {
        super.onStateChangeFinish(i);
        if (this.mSwitcher.isInNormalState()) {
            this.mEmergencyButton.setNeedUpdateToVisible(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    public void onPendingLockCheckedFailed(int i, int i2) {
        super.onPendingLockCheckedFailed(i, i2);
        if (i2 <= 0) {
            unLockFailedAnimation(1);
        }
        this.mKeyguardUtils.vibrateLongWhenVerifyFail();
    }
}
