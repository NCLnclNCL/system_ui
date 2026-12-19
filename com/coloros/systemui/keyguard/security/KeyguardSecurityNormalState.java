package com.coloros.systemui.keyguard.security;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import androidx.annotation.Nullable;
import com.android.keyguard.EmergencyButton;
import com.android.systemui.R;
import com.color.support.widget.ColorKeyboardView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardSecurityNormalState extends KeyguardSecurityAbsState {
    private PathInterpolator mTransInterpolator;

    KeyguardSecurityNormalState(View view, View view2, @Nullable View view3, @Nullable EmergencyButton emergencyButton, View view4, View view5, View view6, View view7) {
        super(view, view2, view3, emergencyButton, view4, view5, view6, view7);
        this.mTransInterpolator = new PathInterpolator(0.29f, 0.83f, 0.2f, 1.0f);
    }

    @Override // com.coloros.systemui.keyguard.security.KeyguardSecurityAbsState
    public Animator getAppearAnimator() {
        KeyguardSecurityAbsState.AnimatorWrapper animatorWrapper = new KeyguardSecurityAbsState.AnimatorWrapper(this.mContainerView, false, new KeyguardSecurityAbsState.AnimatorOption(this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_container_appear_translation), 0.0f, 0L, 500L, this.mTransInterpolator), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 167L, 167L, this.mAlphaInterpolator), null);
        ArrayList arrayList = new ArrayList();
        arrayList.add(animatorWrapper.getTranslationAlphaAnimator());
        final View[] viewArr = {this.mMessageView, this.mEditView, this.mEmergencyView, this.mKeyboardView, this.mNavigationView};
        int i = 0;
        int i2 = 0;
        for (int length = viewArr.length; i < length; length = length) {
            View view = viewArr[i];
            if (view != null && view.getVisibility() != 8 && !(view instanceof ColorKeyboardView)) {
                int i3 = i2 * 100;
                arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(view, false, new KeyguardSecurityAbsState.AnimatorOption(this.mChildAppearTranslationY, 0.0f, i3, 500L, this.mTransInterpolator), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, i3 + 167, 167L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
                i2++;
            }
            i++;
        }
        if (this.mEmergencyView != null) {
            arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(this.mKeyboardTranslationY, 0.0f, 0L, 250L, new PathInterpolator(0.0f, 0.0f, 0.1f, 1.0f)), new KeyguardSecurityAbsState.AnimatorOption(0.0f, 1.0f, 0L, 250L, this.mAlphaInterpolator), null).getTranslationAlphaAnimator());
        }
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.KeyguardSecurityNormalState.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                KeyguardSecurityNormalState.this.mContainerView.setAlpha(0.0f);
                for (View view2 : viewArr) {
                    if (view2 != null && view2.getVisibility() != 8) {
                        view2.setAlpha(0.0f);
                    }
                }
            }
        });
        animatorSet.playTogether(arrayList);
        return animatorSet;
    }

    @Override // com.coloros.systemui.keyguard.security.KeyguardSecurityAbsState
    public Animator getDisappearAnimator() {
        ArrayList arrayList = new ArrayList();
        int dimensionPixelOffset = this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_container_disappear_translation);
        int dimensionPixelOffset2 = this.mResources.getDimensionPixelOffset(R.dimen.kgd_security_lock_icon_disappear_translation);
        PathInterpolator pathInterpolator = new PathInterpolator(0.3f, 0.0f, 0.15f, 1.0f);
        PathInterpolator pathInterpolator2 = new PathInterpolator(0.0f, 0.0f, 0.15f, 1.0f);
        arrayList.add(getTranslationYAnimator(this.mContainerView, 0.0f, -dimensionPixelOffset, 0L, 350L, pathInterpolator));
        int i = 0;
        for (View view : new View[]{this.mMessageView, this.mEditView, this.mEmergencyView, this.mKeyboardView, this.mNavigationView}) {
            if (view != null && view.getVisibility() != 8 && !(view instanceof ColorKeyboardView)) {
                long j = (i * 30) + 30;
                arrayList.add(new KeyguardSecurityAbsState.AnimatorWrapper(view, false, new KeyguardSecurityAbsState.AnimatorOption(0.0f, -dimensionPixelOffset2, j, 250L, pathInterpolator), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, j, 250L, pathInterpolator2), null).getTranslationAlphaAnimator());
                i++;
            }
        }
        AnimatorSet animatorSet = new AnimatorSet();
        if (this.mEmergencyView != null) {
            LinearInterpolator linearInterpolator = new LinearInterpolator();
            KeyguardSecurityAbsState.AnimatorWrapper animatorWrapper = new KeyguardSecurityAbsState.AnimatorWrapper(this.mKeyboardView, false, new KeyguardSecurityAbsState.AnimatorOption(0.0f, this.mKeyboardTranslationY, 0L, 100L, linearInterpolator), new KeyguardSecurityAbsState.AnimatorOption(1.0f, 0.0f, 0L, 100L, linearInterpolator), null);
            AnimatorSet animatorSet2 = new AnimatorSet();
            animatorSet2.playTogether(arrayList);
            animatorSet.play(animatorWrapper.getTranslationAlphaAnimator()).before(animatorSet2);
        } else {
            animatorSet.playTogether(arrayList);
        }
        return animatorSet;
    }
}
