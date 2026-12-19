package com.coloros.systemui.keyguard.security;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.TimeInterpolator;
import android.content.res.Resources;
import android.view.View;
import android.view.animation.PathInterpolator;
import androidx.annotation.Nullable;
import com.android.keyguard.EmergencyButton;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public abstract class KeyguardSecurityAbsState {
    PathInterpolator mAlphaInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
    int mChildAppearTranslationY;
    View mContainerView;
    View mEditView;
    View mEmergencyView;
    View mForgetPasswordView;
    int mKeyboardTranslationY;
    View mKeyboardView;
    View mMessageView;
    View mNavigationView;
    Resources mResources;
    View mShowPasswordView;

    public abstract Animator getAppearAnimator();

    public abstract Animator getDisappearAnimator();

    KeyguardSecurityAbsState(View view, View view2, @Nullable View view3, @Nullable View view4, View view5, View view6, View view7, View view8) {
        this.mContainerView = view;
        this.mMessageView = view2;
        this.mEditView = view3;
        this.mEmergencyView = view4;
        this.mKeyboardView = view5;
        this.mNavigationView = view6;
        this.mForgetPasswordView = view7;
        this.mShowPasswordView = view8;
        this.mResources = this.mContainerView.getResources();
        this.mChildAppearTranslationY = this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_child_appear_translation);
        this.mKeyboardTranslationY = this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_keyboard_appear_translation);
    }

    class AnimatorWrapper {
        private AnimatorOption alphaOp;
        private boolean isForceHide;
        private AnimatorOption scaleOp;
        private AnimatorOption transOp;
        private View view;

        AnimatorWrapper(View view, boolean z, AnimatorOption animatorOption, AnimatorOption animatorOption2, AnimatorOption animatorOption3) {
            this.view = view;
            this.isForceHide = z;
            this.transOp = animatorOption;
            this.alphaOp = animatorOption2;
            this.scaleOp = animatorOption3;
        }

        Animator getTranslationAlphaAnimator() {
            AnimatorOption animatorOption = this.transOp;
            if (animatorOption == null || this.alphaOp == null) {
                return null;
            }
            Animator translationYAnimator = KeyguardSecurityAbsState.this.getTranslationYAnimator(this.view, animatorOption.startValue, this.transOp.endValue, this.transOp.delay, this.transOp.duration, this.transOp.interpolator);
            Animator alphaAnimator = KeyguardSecurityAbsState.this.getAlphaAnimator(this.view, this.alphaOp.startValue, this.alphaOp.endValue, this.alphaOp.delay, this.alphaOp.duration, this.alphaOp.interpolator, this.isForceHide);
            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.playTogether(translationYAnimator, alphaAnimator);
            return animatorSet;
        }

        Animator getScaleAlphaAnimator() {
            AnimatorOption animatorOption = this.scaleOp;
            if (animatorOption == null || this.alphaOp == null) {
                return null;
            }
            Animator scaleAnimator = KeyguardSecurityAbsState.this.getScaleAnimator(this.view, animatorOption.startValue, this.scaleOp.endValue, this.scaleOp.delay, this.scaleOp.duration, this.scaleOp.interpolator);
            Animator alphaAnimator = KeyguardSecurityAbsState.this.getAlphaAnimator(this.view, this.alphaOp.startValue, this.alphaOp.endValue, this.alphaOp.delay, this.alphaOp.duration, this.alphaOp.interpolator, this.isForceHide);
            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.playTogether(scaleAnimator, alphaAnimator);
            return animatorSet;
        }
    }

    Animator getAlphaAnimator(final View view, float f, float f2, long j, long j2, TimeInterpolator timeInterpolator, final boolean z) {
        final boolean z2 = f == 0.0f && f2 == 1.0f;
        float[] fArr = new float[2];
        fArr[0] = z2 ? 0.0f : 1.0f;
        fArr[1] = z2 ? 1.0f : 0.0f;
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(view, "Alpha", fArr);
        objectAnimatorOfFloat.setStartDelay(j);
        objectAnimatorOfFloat.setDuration(j2);
        objectAnimatorOfFloat.setInterpolator(timeInterpolator);
        objectAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.KeyguardSecurityAbsState.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                if (!z2) {
                    View view2 = view;
                    if (view2 instanceof EmergencyButton) {
                        ((EmergencyButton) view2).setNeedUpdateToVisible(false);
                    }
                }
                if (z && z2) {
                    view.setVisibility(0);
                }
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                if (z2) {
                    View view2 = view;
                    if (view2 instanceof EmergencyButton) {
                        ((EmergencyButton) view2).setNeedUpdateToVisible(true);
                    }
                }
                if (!z || z2) {
                    return;
                }
                view.setVisibility(8);
            }
        });
        return objectAnimatorOfFloat;
    }

    Animator getTranslationYAnimator(View view, float f, float f2, long j, long j2, TimeInterpolator timeInterpolator) {
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(view, "TranslationY", f, f2);
        objectAnimatorOfFloat.setStartDelay(j);
        objectAnimatorOfFloat.setDuration(j2);
        objectAnimatorOfFloat.setInterpolator(timeInterpolator);
        return objectAnimatorOfFloat;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Animator getScaleAnimator(View view, float f, float f2, long j, long j2, TimeInterpolator timeInterpolator) {
        ObjectAnimator objectAnimatorOfPropertyValuesHolder = ObjectAnimator.ofPropertyValuesHolder(view, PropertyValuesHolder.ofFloat("ScaleX", f, f2), PropertyValuesHolder.ofFloat("ScaleY", f, f2));
        objectAnimatorOfPropertyValuesHolder.setStartDelay(j);
        objectAnimatorOfPropertyValuesHolder.setDuration(j2);
        objectAnimatorOfPropertyValuesHolder.setInterpolator(timeInterpolator);
        return objectAnimatorOfPropertyValuesHolder;
    }

    class AnimatorOption {
        long delay;
        long duration;
        float endValue;
        TimeInterpolator interpolator;
        float startValue;

        AnimatorOption(float f, float f2, long j, long j2, TimeInterpolator timeInterpolator) {
            this.startValue = f;
            this.endValue = f2;
            this.delay = j;
            this.duration = j2;
            this.interpolator = timeInterpolator;
        }
    }
}
