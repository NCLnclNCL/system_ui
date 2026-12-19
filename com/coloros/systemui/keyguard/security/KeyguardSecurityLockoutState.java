package com.coloros.systemui.keyguard.security;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import androidx.annotation.Nullable;
import com.android.keyguard.EmergencyButton;
import com.android.systemui.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardSecurityLockoutState extends KeyguardSecurityAbsState {
    private int mChildDisappearTranslationY;
    private PathInterpolator mTransInterpolator1;
    private PathInterpolator mTransInterpolator2;

    KeyguardSecurityLockoutState(View view, View view2, @Nullable View view3, @Nullable EmergencyButton emergencyButton, View view4, View view5, View view6, View view7) {
        super(view, view2, view3, emergencyButton, view4, view5, view6, view7);
        this.mTransInterpolator1 = new PathInterpolator(0.29f, 0.83f, 0.2f, 1.0f);
        this.mTransInterpolator2 = new PathInterpolator(0.3f, 0.0f, 0.1f, 1.0f);
        this.mChildDisappearTranslationY = this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_child_disappear_translation);
    }

    @Override // com.coloros.systemui.keyguard.security.KeyguardSecurityAbsState
    public Animator getAppearAnimator() {
        ArrayList arrayList = new ArrayList();
        if (this.mEditView != null) {
            arrayList.add(getAlphaAnimator(this.mEditView, 1.0f, 0.0f, 0L, 100L, this.mAlphaInterpolator, false));
        }
        if (this.mEmergencyView != null) {
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mEmergencyView, true, new KeyguardSecurityAbsState.AnimatorOption(0.0f, this.mChildDisappearTranslationY, 0L, 333L, this.mTransInterpolator2), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 0L, 167L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
            LinearInterpolator linearInterpolator = new LinearInterpolator();
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(0.0f, this.mKeyboardTranslationY, 0L, 100L, linearInterpolator), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 0L, 100L, linearInterpolator), null).getTranslationAlphaAnimator());
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mNavigationView, true, new KeyguardSecurityAbsState.AnimatorOption(this.mChildAppearTranslationY, 0.0f, 0L, 333L, this.mTransInterpolator1), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 183L, 367L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
        } else {
            arrayList.add(getAlphaAnimator(this.mKeyboardView, 1.0f, 0.0f, 0L, 167L, this.mAlphaInterpolator, false));
        }
        arrayList.add(getAlphaAnimator(this.mForgetPasswordView, 0.0f, 1.0f, 133L, 367L, this.mAlphaInterpolator, true));
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(arrayList);
        return animatorSet;
    }

    @Override // com.coloros.systemui.keyguard.security.KeyguardSecurityAbsState
    public Animator getDisappearAnimator() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(getAlphaAnimator(this.mForgetPasswordView, 1.0f, 0.0f, 0L, 167L, this.mAlphaInterpolator, true));
        if (this.mEditView != null) {
            arrayList.add(getAlphaAnimator(this.mEditView, 0.0f, 1.0f, 133L, 167L, this.mAlphaInterpolator, true));
        }
        if (this.mEmergencyView != null) {
            KeyguardSecurityAbsState.AnimatorWrapper animatorWrapper = new KeyguardSecurityAbsState.AnimatorWrapper(this.mEmergencyView, true, new KeyguardSecurityAbsState.AnimatorOption(this.mChildDisappearTranslationY, 0.0f, 0L, 333L, this.mTransInterpolator2), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 0L, 167L, this.mAlphaInterpolator), null);
            KeyguardSecurityAbsState.AnimatorWrapper animatorWrapper2 = new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(this.mKeyboardTranslationY, 0.0f, 0L, 250L, new PathInterpolator(0.0f, 0.0f, 0.1f, 1.0f)), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 0L, 250L, this.mAlphaInterpolator), null);
            KeyguardSecurityAbsState.AnimatorWrapper animatorWrapper3 = new KeyguardSecurityAbsState.AnimatorWrapper(this.mNavigationView, true, new KeyguardSecurityAbsState.AnimatorOption(0.0f, this.mChildAppearTranslationY, 0L, 333L, this.mTransInterpolator1), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 183L, 367L, this.mAlphaInterpolator), null);
            arrayList.add(animatorWrapper.getTranslationAlphaAnimator());
            arrayList.add(animatorWrapper2.getTranslationAlphaAnimator());
            arrayList.add(animatorWrapper3.getTranslationAlphaAnimator());
        } else {
            arrayList.add(getAlphaAnimator(this.mKeyboardView, 0.0f, 1.0f, 133L, 167L, this.mAlphaInterpolator, false));
        }
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(arrayList);
        return animatorSet;
    }
}
