package com.coloros.systemui.keyguard.biometric;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.animation.LinearInterpolator;
import android.widget.TextView;

/* JADX INFO: loaded from: classes2.dex */
public class ColorBiometricFailedTextView extends TextView {
    private Animator mFailedAnimator;

    public ColorBiometricFailedTextView(Context context) {
        this(context, null);
    }

    public ColorBiometricFailedTextView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorBiometricFailedTextView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    public void startShake() {
        this.mFailedAnimator = createFailedAnimator();
        if (this.mFailedAnimator.isRunning()) {
            return;
        }
        this.mFailedAnimator.start();
    }

    private Animator createFailedAnimator() {
        Animator animator = this.mFailedAnimator;
        if (animator != null) {
            return animator;
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 30.0f, -28.0f, 14.0f, -8.0f, 4.0f, -3.0f, 0.0f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorBiometricFailedTextView$nQk8DfSH66Um3__qKdseGVgyhno
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$createFailedAnimator$0$ColorBiometricFailedTextView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
        valueAnimatorOfFloat.setDuration(800L);
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$createFailedAnimator$0$ColorBiometricFailedTextView(ValueAnimator valueAnimator) {
        setTranslationX(((Float) valueAnimator.getAnimatedValue()).floatValue());
        invalidate();
    }
}
