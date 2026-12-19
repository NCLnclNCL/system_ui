package com.coloros.systemui.stackdivider;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.Button;

/* JADX INFO: loaded from: classes2.dex */
public class DividerOperationButton extends Button {
    private static final int TOUCH_END_DURATION = 300;
    public static final Interpolator TOUCH_INTERPOLATOR = new PathInterpolator(0.4f, 0.0f, 0.2f, 1.0f);
    private ValueAnimator mAnimator;
    private float mCurrentScaleX;
    private float mCurrentScaleY;
    private boolean mIsClicking;
    private boolean mIsTouching;
    private long mLastClickedTime;
    private onDividerOperationClickListener mListener;
    private PropertyValuesHolder mScaleXHolder;
    private PropertyValuesHolder mScaleYHolder;

    public interface onDividerOperationClickListener {
        void onClick(View view);
    }

    public void setDividerOperationClick(onDividerOperationClickListener ondivideroperationclicklistener) {
        this.mListener = ondivideroperationclicklistener;
    }

    public DividerOperationButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCurrentScaleX = 1.0f;
        this.mCurrentScaleY = 1.0f;
        this.mScaleXHolder = PropertyValuesHolder.ofFloat("ScaleXHolder", 1.0f, 1.06f);
        this.mScaleYHolder = PropertyValuesHolder.ofFloat("ScaleYHolder", 1.0f, 1.06f);
        setDividerTouchListener();
        setAccessibilityDelegate();
    }

    private void setDividerTouchListener() {
        setOnTouchListener(new View.OnTouchListener() { // from class: com.coloros.systemui.stackdivider.DividerOperationButton.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                int action = motionEvent.getAction();
                if (action == 0) {
                    DividerOperationButton.this.setTouching(true);
                } else if (action == 1 || action == 3) {
                    DividerOperationButton.this.setTouching(false);
                }
                return false;
            }
        });
    }

    private void setAccessibilityDelegate() {
        setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.coloros.systemui.stackdivider.DividerOperationButton.2
            @Override // android.view.View.AccessibilityDelegate
            public boolean performAccessibilityAction(View view, int i, Bundle bundle) {
                if (16 == i) {
                    DividerOperationButton.this.setTouching(false);
                }
                return super.performAccessibilityAction(view, i, bundle);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTouching(boolean z) {
        ValueAnimator valueAnimator;
        onDividerOperationClickListener ondivideroperationclicklistener;
        if (!z && (valueAnimator = this.mAnimator) != null && !valueAnimator.isRunning() && (ondivideroperationclicklistener = this.mListener) != null) {
            ondivideroperationclicklistener.onClick(this);
            return;
        }
        ValueAnimator valueAnimator2 = this.mAnimator;
        if (valueAnimator2 != null && valueAnimator2.isRunning() && !z && this.mIsTouching != z) {
            this.mIsTouching = z;
            return;
        }
        this.mIsTouching = z;
        setPivotX(getWidth() / 2);
        setPivotY(getHeight() / 2);
        if (z) {
            this.mScaleXHolder.setFloatValues(this.mCurrentScaleX, 1.06f);
            this.mScaleYHolder.setFloatValues(this.mCurrentScaleX, 1.06f);
        } else {
            ValueAnimator valueAnimator3 = this.mAnimator;
            if (valueAnimator3 != null && valueAnimator3.isRunning()) {
                this.mScaleXHolder.setFloatValues(this.mCurrentScaleX, 1.06f, 1.0f);
                this.mScaleYHolder.setFloatValues(this.mCurrentScaleX, 1.06f, 1.0f);
            } else {
                this.mScaleXHolder.setFloatValues(this.mCurrentScaleX, 1.0f);
                this.mScaleYHolder.setFloatValues(this.mCurrentScaleX, 1.0f);
            }
        }
        this.mAnimator = ValueAnimator.ofPropertyValuesHolder(this.mScaleXHolder, this.mScaleYHolder);
        this.mAnimator.setInterpolator(TOUCH_INTERPOLATOR);
        this.mAnimator.setDuration(300L);
        this.mAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.stackdivider.DividerOperationButton.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator4) {
                DividerOperationButton.this.mCurrentScaleX = ((Float) valueAnimator4.getAnimatedValue("ScaleXHolder")).floatValue();
                DividerOperationButton.this.mCurrentScaleY = ((Float) valueAnimator4.getAnimatedValue("ScaleYHolder")).floatValue();
                DividerOperationButton dividerOperationButton = DividerOperationButton.this;
                dividerOperationButton.setScaleX(dividerOperationButton.mCurrentScaleX);
                DividerOperationButton dividerOperationButton2 = DividerOperationButton.this;
                dividerOperationButton2.setScaleY(dividerOperationButton2.mCurrentScaleY);
            }
        });
        this.mAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.stackdivider.DividerOperationButton.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (DividerOperationButton.this.mListener == null || DividerOperationButton.this.mIsTouching) {
                    return;
                }
                DividerOperationButton.this.mListener.onClick(DividerOperationButton.this);
            }
        });
        this.mAnimator.start();
    }

    private boolean isQuickClick() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.mLastClickedTime >= 300) {
            this.mLastClickedTime = jCurrentTimeMillis;
            return false;
        }
        this.mLastClickedTime = jCurrentTimeMillis;
        return true;
    }
}
