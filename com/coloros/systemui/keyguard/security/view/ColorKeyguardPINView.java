package com.coloros.systemui.keyguard.security.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.Log;
import com.android.systemui.R;
import com.color.support.widget.ColorNumericKeyboard;
import com.color.support.widget.ColorSimpleLock;
import com.coloros.systemui.keyguard.security.ISecurityNavProxy;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardPINView extends KeyguardAbsSecurityView {
    protected static final String[] DIGIT = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
    protected String TAG;
    protected int mBeforeReportLength;
    protected ColorNumericKeyboard mColorNumericKeyboard;
    protected ColorSimpleLock mColorSimpleLock;
    protected Animator mFailedAnimatorOfCircle;
    protected int mInputPsdNum;
    protected ColorNumericKeyboard.OnClickItemListener mKeyboardClickItemListener;
    protected int mMaxLength;
    protected String[] mPwds;

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected String getPasswordMode() {
        return KeyguardSecurityStatistic.CODE_SECURITY_MODE_PIN;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected int getPasswordQuality() {
        return 131072;
    }

    public ColorKeyguardPINView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "KeyguardPINView";
        this.mBeforeReportLength = 3;
        this.mMaxLength = this.mBeforeReportLength + 1;
        this.mKeyboardClickItemListener = new ColorNumericKeyboard.OnClickItemListener() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardPINView.1
            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickNumber(int i) {
                boolean z = i >= 0 && i < ColorKeyguardPINView.DIGIT.length;
                KgdLogUtil.normal(ColorKeyguardPINView.this.TAG, "onClickNumber, index=" + ColorKeyguardPINView.this.mInputPsdNum + ", isValid=" + z);
                if (z) {
                    ColorKeyguardPINView.this.mInputPsdNum++;
                    if (ColorKeyguardPINView.this.mInputPsdNum > ColorKeyguardPINView.this.mMaxLength) {
                        KgdLogUtil.normal(ColorKeyguardPINView.this.TAG, "OnItemTouch, length > " + ColorKeyguardPINView.this.mMaxLength + ", return.");
                        ColorKeyguardPINView.this.setInputEnabled(false);
                    }
                    if (ColorKeyguardPINView.this.mInputPsdNum <= ColorKeyguardPINView.this.mMaxLength && ColorKeyguardPINView.this.mInputPsdNum > 0) {
                        ColorKeyguardPINView.this.mColorSimpleLock.setOneCode(ColorKeyguardPINView.this.mInputPsdNum - 1);
                        ColorKeyguardPINView.this.mPwds[ColorKeyguardPINView.this.mInputPsdNum - 1] = ColorKeyguardPINView.DIGIT[i];
                        ColorKeyguardPINView.this.mNavigationBar.updateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT);
                    }
                }
                ColorKeyguardPINView.this.stopFaceChecking();
                if (ColorKeyguardPINView.this.mInputPsdNum >= ColorKeyguardPINView.this.mMaxLength) {
                    ColorKeyguardPINView.this.setInputEnabled(false);
                    ColorKeyguardPINView.this.verifyPasswordAndUnlock();
                }
            }

            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickLeft() {
                KgdLogUtil.normal(ColorKeyguardPINView.this.TAG, "onClickLeft");
            }

            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickRight() {
                KgdLogUtil.normal(ColorKeyguardPINView.this.TAG, "onClickRight");
            }
        };
    }

    protected void resetCurAnimations() {
        Animator animator = this.mFailedAnimatorOfCircle;
        if (animator == null || !animator.isStarted()) {
            return;
        }
        this.mFailedAnimatorOfCircle.cancel();
    }

    protected void resetPwdArray() {
        this.mPwds = new String[this.mMaxLength];
    }

    protected String getPwdsArray() {
        return this.mPwds[0] + this.mPwds[1] + this.mPwds[2] + this.mPwds[3];
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void setInputEnabled(boolean z) {
        KgdLogUtil.normal(this.TAG, " setInputEnabled = " + z);
        this.mColorNumericKeyboard.setEnabled(z);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mColorSimpleLock = (ColorSimpleLock) findViewById(R.id.coloros_keyguard_simple_lock);
        this.mColorNumericKeyboard = (ColorNumericKeyboard) findViewById(R.id.coloros_keyguard_numeric_keyboard);
        resetPwdArray();
        this.mColorNumericKeyboard.setOnClickItemListener(this.mKeyboardClickItemListener);
        setDefaultFocusHighlightEnabled(false);
    }

    @Override // android.view.ViewGroup
    protected boolean onRequestFocusInDescendants(int i, Rect rect) {
        return this.mColorNumericKeyboard.requestFocus(i, rect);
    }

    @Override // com.coloros.systemui.keyguard.security.ISecurityNavProxy.OnNavClickListener
    public void onDeleteActionLongClickRepeated() {
        changeFocusToPre();
    }

    private void changeFocusToPre() {
        if (this.mInputPsdNum == this.mMaxLength) {
            return;
        }
        KgdLogUtil.normal(this.TAG, "changeFocusToPre(), before index=" + this.mInputPsdNum);
        int i = this.mInputPsdNum;
        if (i > this.mMaxLength || i <= 0) {
            return;
        }
        this.mColorSimpleLock.setDeleteLast(true);
        String[] strArr = this.mPwds;
        int i2 = this.mInputPsdNum;
        strArr[i2 - 1] = "";
        this.mInputPsdNum = i2 - 1;
        KgdLogUtil.normal(this.TAG, "changeFocusToPre(), after index=" + this.mInputPsdNum);
        if (this.mInputPsdNum < 0) {
            this.mInputPsdNum = 0;
        }
        if (this.mInputPsdNum == 0) {
            updateNavStateToBack();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void clearTexts() {
        this.mColorSimpleLock.setClearAll(true);
        resetPwdArray();
        this.mInputPsdNum = 0;
        updateNavStateToBack();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void clearTextsNoAnimator() {
        this.mColorSimpleLock.reset();
        resetPwdArray();
        this.mInputPsdNum = 0;
        updateNavStateToBack();
    }

    protected void verifyPasswordAndUnlock() {
        String pwdsArray = getPwdsArray();
        KgdLogUtil.normal(this.TAG, "verifyPasswordAndUnlock  entry = " + pwdsArray.hashCode());
        if (pwdsArray.trim().length() != this.mMaxLength) {
            Log.e(this.TAG, "Attention:the PIN password is illegal!!!!");
            clearTexts();
            setInputEnabled(true);
            return;
        }
        clearPendingLockCheck();
        if (pwdsArray.length() <= this.mBeforeReportLength) {
            clearTexts();
            setInputEnabled(true);
        } else {
            setHypnusAction();
            startPendingLockCheck(pwdsArray);
            resetPwdArray();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void unLockFailedAnimation(int i) {
        if (this.mFailedAnimatorOfCircle == null) {
            this.mFailedAnimatorOfCircle = this.mColorSimpleLock.getFailedAnimator();
            this.mFailedAnimatorOfCircle.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardPINView.2
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    ColorKeyguardPINView.this.clearTexts();
                }
            });
        }
        Log.i(this.TAG, "unLockFailedAnimation, mode=" + i);
        this.mColorSimpleLock.setFingerprintRecognition(true);
        if (i == 2) {
            resetCurAnimations();
            this.mFailedAnimatorOfCircle.start();
        } else if (i == 3) {
            resetCurAnimations();
            if (this.mInputPsdNum == this.mMaxLength) {
                this.mFailedAnimatorOfCircle.start();
            } else {
                this.mColorSimpleLock.setAllCode(true);
                this.mColorSimpleLock.setFailed(true);
            }
        }
        this.mInputPsdNum = 0;
        updateNavStateToBack();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        this.mColorNumericKeyboard.setTactileFeedbackEnabled(this.mLockPatternUtils.isTactileFeedbackEnabled());
        if (i == 1) {
            updateNavStateToBack();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void initKeyguardSecuritySwitcher() {
        this.mSwitcher = new KeyguardSecuritySwitcher(this, this.mMessageArea, this.mColorSimpleLock, null, this.mColorNumericKeyboard, this.mNavigationBar, this.mForgetPwBtn, this.mShowPwBtn);
    }

    private void updateNavStateToBack() {
        this.mNavigationBar.updateNavStateToBack();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    public void onPendingLockCheckedFailed(int i, int i2) {
        super.onPendingLockCheckedFailed(i, i2);
        this.mKeyguardUtils.vibrateLongWhenVerifyFail();
        if (i2 <= 0) {
            unLockFailedAnimation(2);
        } else {
            resetCurAnimations();
        }
    }
}
