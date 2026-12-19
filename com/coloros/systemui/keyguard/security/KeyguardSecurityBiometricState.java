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
public class KeyguardSecurityBiometricState extends KeyguardSecurityAbsState {
    private PathInterpolator mScaleInterpolator;
    private PathInterpolator mTransInterpolator;

    KeyguardSecurityBiometricState(View view, View view2, @Nullable View view3, @Nullable EmergencyButton emergencyButton, View view4, View view5, View view6, View view7) {
        super(view, view2, view3, emergencyButton, view4, view5, view6, view7);
        this.mTransInterpolator = new PathInterpolator(0.28f, 0.0f, 0.61f, 0.89f);
        this.mScaleInterpolator = new PathInterpolator(0.3f, 0.0f, 0.1f, 1.0f);
    }

    @Override // com.coloros.systemui.keyguard.security.KeyguardSecurityAbsState
    public Animator getAppearAnimator() {
        long j;
        ArrayList arrayList = new ArrayList();
        if (this.mEditView != null) {
            arrayList.add(getAlphaAnimator(this.mEditView, 1.0f, 0.0f, 0L, 200L, this.mAlphaInterpolator, false));
        }
        if (this.mEmergencyView == null) {
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(0.0f, -this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_biometric_keyboard_disappear_translation), 0L, 250L, new PathInterpolator(0.3f, 0.0f, 1.0f, 1.0f)), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 0L, 250L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
            arrayList.add(getAlphaAnimator(this.mNavigationView, 1.0f, 0.0f, 0L, 250L, this.mAlphaInterpolator, false));
            j = 250;
        } else {
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mEmergencyView, true, new KeyguardSecurityAbsState.AnimatorOption(0.0f, -this.mChildAppearTranslationY, 0L, 500L, this.mTransInterpolator), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 0L, 167L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
            LinearInterpolator linearInterpolator = new LinearInterpolator();
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(0.0f, this.mKeyboardTranslationY, 0L, 100L, linearInterpolator), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 0L, 100L, linearInterpolator), null).getTranslationAlphaAnimator());
            j = 333;
        }
        long j2 = j;
        KeyguardSecurityAbsState.AnimatorWrapper animatorWrapper = new KeyguardSecurityAbsState.AnimatorWrapper(this.mShowPasswordView, true, null, new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, j2, 200L, new LinearInterpolator()), new KeyguardSecurityAbsState.AnimatorOption(0.9f, 1.0f, j2, 200L, this.mScaleInterpolator));
        AnimatorSet animatorSet = new AnimatorSet();
        arrayList.add(animatorWrapper.getScaleAlphaAnimator());
        animatorSet.playTogether(arrayList);
        return animatorSet;
    }

    @Override // com.coloros.systemui.keyguard.security.KeyguardSecurityAbsState
    public Animator getDisappearAnimator() {
        ArrayList arrayList = new ArrayList();
        if (this.mEditView != null) {
            arrayList.add(getAlphaAnimator(this.mEditView, 0.0f, 1.0f, 0L, 200L, this.mAlphaInterpolator, false));
        }
        if (this.mEmergencyView == null) {
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_biometric_keyboard_appear_translation), 0.0f, 0L, 330L, new PathInterpolator(0.0f, 0.0f, 0.1f, 1.0f)), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 0L, 330L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
            arrayList.add(getAlphaAnimator(this.mNavigationView, 0.0f, 1.0f, 0L, 250L, this.mAlphaInterpolator, false));
        } else {
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mEmergencyView, true, new KeyguardSecurityAbsState.AnimatorOption(-this.mContainerView.getResources().getDimensionPixelOffset(R.dimen.kgd_security_emergency_button_disappear_translation), 0.0f, 0L, 250L, this.mTransInterpolator), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 0L, 250L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(this.mKeyboardTranslationY, 0.0f, 0L, 250L, new PathInterpolator(0.0f, 0.0f, 0.1f, 1.0f)), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 0L, 250L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
        }
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(arrayList);
        KeyguardSecurityAbsState.AnimatorWrapper animatorWrapper = new KeyguardSecurityAbsState.AnimatorWrapper(this.mShowPasswordView, true, null, new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 0L, 200L, new LinearInterpolator()), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.9f, 0L, 200L, this.mScaleInterpolator));
        AnimatorSet animatorSet2 = new AnimatorSet();
        animatorSet2.play(animatorSet).after(animatorWrapper.getScaleAlphaAnimator());
        return animatorSet2;
    }
}
