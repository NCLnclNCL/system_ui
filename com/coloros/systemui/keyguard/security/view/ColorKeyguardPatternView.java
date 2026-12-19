package com.coloros.systemui.keyguard.security.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.Log;
import com.android.systemui.R;
import com.color.support.widget.ColorLockPatternUtils;
import com.color.support.widget.ColorLockPatternView;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardPatternView extends KeyguardAbsSecurityView {
    private static final int PATTERN_CLEAR_TIMEOUT_MS = 1200;
    private static final String TAG = "KeyguardPatternView";
    private final Runnable mCancelPatternRunnable;
    private boolean mIsDrawingPattern;
    private ColorLockPatternView mLockPatternView;

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected String getPasswordMode() {
        return KeyguardSecurityStatistic.CODE_SECURITY_MODE_PATTERN;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected int getPasswordQuality() {
        return 65536;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected boolean isPattern() {
        return true;
    }

    public ColorKeyguardPatternView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCancelPatternRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$t31z0YzfTBejtu3-rzxEhBAK4Ec
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.clearTexts();
            }
        };
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mLockPatternView = (ColorLockPatternView) findViewById(R.id.lock_pattern_view);
        this.mLockPatternView.setSaveEnabled(false);
        this.mLockPatternView.setFocusable(false);
        this.mLockPatternView.setOnPatternListener(new UnlockPatternListener());
        setDefaultFocusHighlightEnabled(false);
    }

    @Override // android.view.ViewGroup
    protected boolean onRequestFocusInDescendants(int i, Rect rect) {
        return this.mLockPatternView.requestFocus(i, rect);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        ColorLockPatternView colorLockPatternView = this.mLockPatternView;
        if (colorLockPatternView != null) {
            colorLockPatternView.setTactileFeedbackEnabled(this.mLockPatternUtils.isTactileFeedbackEnabled());
        }
        if (i == 1) {
            this.mNavigationBar.updateNavStateToBack();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    public void setInputEnabled(boolean z) {
        KgdLogUtil.normal(TAG, " setInputEnabled = " + z);
        if (z) {
            this.mLockPatternView.setEnabled(true);
            this.mLockPatternView.enableInput();
        } else {
            this.mLockPatternView.disableInput();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void clearTexts() {
        this.mLockPatternView.clearPattern();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void initKeyguardSecuritySwitcher() {
        this.mSwitcher = new KeyguardSecuritySwitcher(this, this.mMessageArea, null, null, this.mLockPatternView, this.mNavigationBar, this.mForgetPwBtn, this.mShowPwBtn);
    }

    private class UnlockPatternListener implements ColorLockPatternView.OnPatternListener {
        private UnlockPatternListener() {
        }

        @Override // com.color.support.widget.ColorLockPatternView.OnPatternListener
        public void onPatternStart() {
            KgdLogUtil.normal(ColorKeyguardPatternView.TAG, "onPatternStart()");
            ColorKeyguardPatternView.this.mIsDrawingPattern = true;
            ColorKeyguardPatternView.this.mLockPatternView.removeCallbacks(ColorKeyguardPatternView.this.mCancelPatternRunnable);
            ColorKeyguardPatternView.this.stopFaceChecking();
        }

        @Override // com.color.support.widget.ColorLockPatternView.OnPatternListener
        public void onPatternCleared() {
            KgdLogUtil.normal(ColorKeyguardPatternView.TAG, "onPatternCleared()");
            ColorKeyguardPatternView.this.mIsDrawingPattern = false;
        }

        @Override // com.color.support.widget.ColorLockPatternView.OnPatternListener
        public void onPatternCellAdded(List<ColorLockPatternView.Cell> list) {
            ColorKeyguardPatternView.this.mCallback.userActivity();
        }

        @Override // com.color.support.widget.ColorLockPatternView.OnPatternListener
        public void onPatternDetected(List<ColorLockPatternView.Cell> list) {
            ColorKeyguardPatternView.this.mIsDrawingPattern = false;
            int size = list.size();
            KgdLogUtil.normal(ColorKeyguardPatternView.TAG, "onPatternDetected(), pattern.size() = " + size);
            ColorKeyguardPatternView.this.setInputEnabled(false);
            ColorKeyguardPatternView.this.clearPendingLockCheck();
            if (size < 4) {
                KgdLogUtil.normal(ColorKeyguardPatternView.TAG, "onPatternDetected(), size < 4, wrong.");
                ColorKeyguardPatternView.this.mLockPatternView.setTactileFeedbackEnabled(true);
                ColorKeyguardPatternView.this.doWrongAnim();
                return;
            }
            ColorKeyguardPatternView.this.setHypnusAction();
            String strPatternToString = ColorLockPatternUtils.patternToString(list);
            if (strPatternToString.isEmpty()) {
                Log.e(ColorKeyguardPatternView.TAG, "onPatternDetected(), patternStr empty.");
                ColorKeyguardPatternView.this.doWrongAnim();
            } else {
                ColorKeyguardPatternView.this.startPendingLockCheck(strPatternToString);
            }
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void unLockFailedAnimation(int i) {
        if (this.mIsDrawingPattern) {
            return;
        }
        this.mLockPatternView.setDisplayMode(ColorLockPatternView.DisplayMode.FingerprintNoMatch);
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(1000L);
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardPatternView.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                ColorKeyguardPatternView.this.setInputEnabled(false);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorKeyguardPatternView.this.setInputEnabled(true);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                ColorKeyguardPatternView.this.setInputEnabled(true);
            }
        });
        valueAnimatorOfFloat.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doWrongAnim() {
        setInputEnabled(true);
        this.mLockPatternView.setDisplayMode(ColorLockPatternView.DisplayMode.Wrong);
        this.mLockPatternView.postDelayed(this.mCancelPatternRunnable, 1200L);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void onPendingLockCheckedSuccess(int i) {
        this.mLockPatternView.setDisplayMode(ColorLockPatternView.DisplayMode.Correct);
        super.onPendingLockCheckedSuccess(i);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    public void onPendingLockCheckedFailed(int i, int i2) {
        super.onPendingLockCheckedFailed(i, i2);
        this.mKeyguardUtils.vibrateLongWhenVerifyFail();
        if (i2 <= 0) {
            this.mLockPatternView.setTactileFeedbackEnabled(false);
            doWrongAnim();
            this.mLockPatternView.setTactileFeedbackEnabled(true);
        }
    }
}
