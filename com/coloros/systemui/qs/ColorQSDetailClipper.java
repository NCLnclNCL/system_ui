package com.coloros.systemui.qs;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.animation.AccelerateInterpolator;
import com.coloros.common.feature.ColorOSFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSDetailClipper {
    private static final float ANIM_DURATION_SCALE = 1.5f;
    private Animator mAnimator;
    private final View mDetail;
    private final AnimatorListenerAdapter mVisibleOnStart = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.qs.ColorQSDetailClipper.1
        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationStart(Animator animator) {
            ColorQSDetailClipper.this.mDetail.setVisibility(0);
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            ColorQSDetailClipper.this.mAnimator = null;
        }
    };
    private final AnimatorListenerAdapter mGoneOnEnd = new AnimatorListenerAdapter() { // from class: com.coloros.systemui.qs.ColorQSDetailClipper.2
        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            ColorQSDetailClipper.this.mDetail.setVisibility(8);
            ColorQSDetailClipper.this.mAnimator = null;
        }
    };

    public ColorQSDetailClipper(View view) {
        this.mDetail = view;
    }

    public void animateCircularClip(int i, int i2, boolean z, Animator.AnimatorListener animatorListener) {
        Animator animator = this.mAnimator;
        if (animator != null) {
            animator.cancel();
        }
        int measuredWidth = this.mDetail.getMeasuredWidth() - i;
        int measuredHeight = this.mDetail.getMeasuredHeight() - i2;
        int iMin = (i < 0 || measuredWidth < 0 || i2 < 0 || measuredHeight < 0) ? Math.min(Math.min(Math.min(Math.abs(i), Math.abs(i2)), Math.abs(measuredWidth)), Math.abs(measuredHeight)) : 0;
        int i3 = i * i;
        int i4 = i2 * i2;
        int i5 = measuredWidth * measuredWidth;
        int i6 = measuredHeight * measuredHeight;
        int iMax = (int) Math.max((int) Math.max((int) Math.max((int) Math.ceil(Math.sqrt(i3 + i4)), Math.ceil(Math.sqrt(i4 + i5))), Math.ceil(Math.sqrt(i5 + i6))), Math.ceil(Math.sqrt(i3 + i6)));
        if (z) {
            this.mAnimator = ViewAnimationUtils.createCircularReveal(this.mDetail, i, i2, iMin, iMax);
        } else {
            this.mAnimator = ViewAnimationUtils.createCircularReveal(this.mDetail, i, i2, iMax, iMin);
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mAnimator.setInterpolator(new AccelerateInterpolator());
        }
        Animator animator2 = this.mAnimator;
        animator2.setDuration((long) (animator2.getDuration() * 1.5f));
        if (animatorListener != null) {
            this.mAnimator.addListener(animatorListener);
        }
        if (z) {
            this.mAnimator.addListener(this.mVisibleOnStart);
        } else {
            this.mAnimator.addListener(this.mGoneOnEnd);
        }
        this.mAnimator.start();
    }

    public void cancelAnimator() {
        Animator animator = this.mAnimator;
        if (animator != null) {
            animator.cancel();
        }
    }
}
