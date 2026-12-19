package com.coloros.systemui.volume;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/* JADX INFO: loaded from: classes2.dex */
public class VolumeAnimator {
    private static final Interpolator VOLUME_MAIN_INTERPOLATOR = new PathInterpolator(0.3f, 0.0f, 0.1f, 1.0f);
    private Context context;
    private float scale = 0.0f;
    private ObjectAnimator scaleX;
    private ObjectAnimator scaleY;
    private int time;
    private View view;

    public VolumeAnimator(Context context) {
        this.context = context;
    }

    public VolumeAnimator setView(View view) {
        this.view = view;
        return this;
    }

    public ObjectAnimator getScaleX() {
        return this.scaleX;
    }

    public VolumeAnimator setChangeWidthAnim(float f, float f2, int i) {
        int iDp2Px = dp2Px(f);
        final int iDp2Px2 = dp2Px(f2);
        this.time = i;
        final VolumeAnimationFactory volumeAnimationFactory = new VolumeAnimationFactory();
        volumeAnimationFactory.setView(this.view);
        this.scaleX = ObjectAnimator.ofInt(volumeAnimationFactory, "width", iDp2Px, iDp2Px2);
        this.scaleX.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.volume.VolumeAnimator.1
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                if (VolumeAnimator.this.view != null) {
                    int i2 = VolumeAnimator.this.view.getLayoutParams().width;
                    int i3 = iDp2Px2;
                    if (i2 != i3) {
                        volumeAnimationFactory.setWidth(i3);
                    }
                }
            }
        });
        this.scaleX.setInterpolator(VOLUME_MAIN_INTERPOLATOR);
        return this;
    }

    public VolumeAnimator setChangeHeightAnim(float f, float f2, int i) {
        int iDp2Px = dp2Px(f);
        int iDp2Px2 = dp2Px(f2);
        this.time = i;
        VolumeAnimationFactory volumeAnimationFactory = new VolumeAnimationFactory();
        volumeAnimationFactory.setView(this.view);
        this.scaleY = ObjectAnimator.ofInt(volumeAnimationFactory, "height", iDp2Px, iDp2Px2);
        this.scaleY.setInterpolator(VOLUME_MAIN_INTERPOLATOR);
        return this;
    }

    public void start() {
        ObjectAnimator objectAnimator = this.scaleX;
        if (objectAnimator != null) {
            objectAnimator.setDuration(this.time);
            this.scaleX.start();
        }
        ObjectAnimator objectAnimator2 = this.scaleY;
        if (objectAnimator2 != null) {
            objectAnimator2.setDuration(this.time);
            this.scaleY.start();
        }
    }

    public void cancel() {
        ObjectAnimator objectAnimator = this.scaleX;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        ObjectAnimator objectAnimator2 = this.scaleY;
        if (objectAnimator2 != null) {
            objectAnimator2.cancel();
        }
    }

    private int dp2Px(float f) {
        if (this.scale == 0.0f) {
            this.scale = this.context.getResources().getDisplayMetrics().density;
        }
        return (int) ((f * this.scale) + 0.5f);
    }
}
