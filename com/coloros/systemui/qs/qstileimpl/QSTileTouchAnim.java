package com.coloros.systemui.qs.qstileimpl;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/* JADX INFO: loaded from: classes2.dex */
public class QSTileTouchAnim {
    private static final Interpolator QS_ITEM_TOUCH_DOWN = new PathInterpolator(0.33f, 0.0f, 0.66f, 1.0f);
    private static final Interpolator QS_ITEM_TOUCH_UP = new PathInterpolator(0.4f, 0.0f, 0.2f, 1.0f);
    private ValueAnimator mAnimDown;
    private ValueAnimator mAnimUp;
    private boolean mDownAnimEnd = false;
    private boolean mNeedDoUpAnim = false;

    public void initTouchAnim(View view) {
        view.setOnTouchListener(new View.OnTouchListener() { // from class: com.coloros.systemui.qs.qstileimpl.QSTileTouchAnim.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                int action = motionEvent.getAction();
                if (action == 0) {
                    QSTileTouchAnim.this.doTouchDownAnim(view2);
                    return false;
                }
                if (action != 1 && action != 3) {
                    return false;
                }
                QSTileTouchAnim.this.doTouchUpAnim(view2);
                return false;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doTouchDownAnim(final View view) {
        ValueAnimator valueAnimator = this.mAnimUp;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            view.setScaleX(1.0f);
            view.setScaleY(1.0f);
        }
        if (this.mAnimDown == null) {
            this.mAnimDown = ValueAnimator.ofFloat(1.0f, 1.025f);
        }
        if (this.mAnimDown.isRunning()) {
            return;
        }
        this.mAnimDown.setDuration(200L);
        this.mAnimDown.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.qs.qstileimpl.QSTileTouchAnim.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                QSTileTouchAnim.this.mDownAnimEnd = true;
                if (QSTileTouchAnim.this.mNeedDoUpAnim) {
                    QSTileTouchAnim.this.doTouchUpAnim(view);
                }
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                QSTileTouchAnim.this.mDownAnimEnd = true;
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
            }
        });
        this.mAnimDown.setInterpolator(QS_ITEM_TOUCH_DOWN);
        this.mAnimDown.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.qs.qstileimpl.-$$Lambda$QSTileTouchAnim$Uxl7Bgp8OK8c0H-POHjQYSyBs6M
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                this.f$0.lambda$doTouchDownAnim$0$QSTileTouchAnim(view, valueAnimator2);
            }
        });
        this.mDownAnimEnd = false;
        this.mAnimDown.start();
    }

    public /* synthetic */ void lambda$doTouchDownAnim$0$QSTileTouchAnim(View view, ValueAnimator valueAnimator) {
        view.setScaleX(((Float) this.mAnimDown.getAnimatedValue()).floatValue());
        view.setScaleY(((Float) this.mAnimDown.getAnimatedValue()).floatValue());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doTouchUpAnim(final View view) {
        if (!this.mDownAnimEnd) {
            this.mNeedDoUpAnim = true;
            return;
        }
        this.mNeedDoUpAnim = false;
        if (this.mAnimUp == null) {
            this.mAnimUp = ValueAnimator.ofFloat(1.025f, 1.0f);
        }
        this.mAnimUp.cancel();
        this.mAnimUp.setDuration(125L);
        this.mAnimUp.setInterpolator(QS_ITEM_TOUCH_UP);
        this.mAnimUp.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.qs.qstileimpl.QSTileTouchAnim.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
            }
        });
        this.mAnimUp.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.qs.qstileimpl.-$$Lambda$QSTileTouchAnim$Seql7Z536jGooPuajiDSYZqipT8
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$doTouchUpAnim$1$QSTileTouchAnim(view, valueAnimator);
            }
        });
        this.mAnimUp.start();
    }

    public /* synthetic */ void lambda$doTouchUpAnim$1$QSTileTouchAnim(View view, ValueAnimator valueAnimator) {
        view.setScaleX(((Float) this.mAnimUp.getAnimatedValue()).floatValue());
        view.setScaleY(((Float) this.mAnimUp.getAnimatedValue()).floatValue());
    }
}
