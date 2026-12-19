package com.color.support.widget;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import androidx.core.view.animation.PathInterpolatorCompat;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ColorSlideDeleteAnimation {
    private static final int ANIMATION_DELAY = 10;
    private static final int ITEM_VIEW_DURATION = 400;
    private static final int SLIDE_VIEW_DURATION = 330;
    private AnimatorSet mAnimatorSet;
    private ObjectAnimator mItemViewAnimator;
    private View mSlideView;
    private ValueAnimator mSlideViewAnimator;
    private ViewWrapper mWrapper;

    public abstract void itemViewDelete();

    public ColorSlideDeleteAnimation(View view, View view2, int i, int i2, int i3, int i4) {
        this.mSlideView = view;
        this.mSlideViewAnimator = ValueAnimator.ofInt(i, i2);
        this.mSlideViewAnimator.setDuration(330L);
        this.mSlideViewAnimator.setInterpolator(PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f));
        this.mSlideViewAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorSlideDeleteAnimation.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSlideDeleteAnimation.this.mSlideView.scrollTo(((Integer) valueAnimator.getAnimatedValue()).intValue(), 0);
            }
        });
        this.mWrapper = new ViewWrapper(this.mSlideView);
        this.mItemViewAnimator = ObjectAnimator.ofInt(this.mWrapper, "height", i3, i4);
        this.mItemViewAnimator.setInterpolator(PathInterpolatorCompat.create(0.3f, 0.0f, 0.1f, 1.0f));
        this.mItemViewAnimator.setDuration(400L);
        this.mItemViewAnimator.setStartDelay(10L);
        this.mItemViewAnimator.addListener(new Animator.AnimatorListener() { // from class: com.color.support.widget.ColorSlideDeleteAnimation.2
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorSlideDeleteAnimation.this.itemViewDelete();
            }
        });
        this.mAnimatorSet = new AnimatorSet();
        this.mAnimatorSet.play(this.mSlideViewAnimator).with(this.mItemViewAnimator);
    }

    public void startAnimation() {
        this.mAnimatorSet.start();
    }

    private static class ViewWrapper {
        View mTarget;

        public ViewWrapper(View view) {
            this.mTarget = view;
        }

        public int getHeight() {
            return this.mTarget.getLayoutParams().height;
        }

        public void setHeight(int i) {
            this.mTarget.getLayoutParams().height = i;
            this.mTarget.requestLayout();
        }
    }
}
