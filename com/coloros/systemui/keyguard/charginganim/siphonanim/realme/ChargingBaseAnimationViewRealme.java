package com.coloros.systemui.keyguard.charginganim.siphonanim.realme;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.ViewParent;
import androidx.appcompat.widget.AppCompatImageView;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class ChargingBaseAnimationViewRealme extends AppCompatImageView {
    public String TAG;
    private ColorAnimationDrawable mFadeinAnimationDrawable;
    private final ColorAnimationDrawable.OnAnimationDrawableListener mFadeinListener;
    private ColorAnimationDrawable mFadeoutAnimationDrawable;
    private final ColorAnimationDrawable.OnAnimationDrawableListener mFadeoutListener;
    private ColorAnimationDrawable mLoopAnimationDrawable;
    private final ColorAnimationDrawable.OnAnimationDrawableListener mLoopListener;
    private boolean mMayStartFadeinAnimation;

    public ColorAnimationDrawable.Options getFadeinAnimationOptions() {
        return null;
    }

    public ColorAnimationDrawable.Options getFadeoutAnimationOptions() {
        return null;
    }

    public ColorAnimationDrawable.Options getLoopAnimationOptions() {
        return null;
    }

    @Override // androidx.appcompat.widget.AppCompatImageView, android.widget.ImageView, android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public ChargingBaseAnimationViewRealme(Context context) {
        this(context, null);
    }

    public ChargingBaseAnimationViewRealme(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "ChargingBaseAnimationViewRealme";
        this.mMayStartFadeinAnimation = true;
        this.mFadeinListener = new ColorAnimationDrawable.OnAnimationDrawableListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme.1
            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void onAnimationDrawableStop() {
            }

            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void oAnimationDrawableStart() {
                KgdLogUtil.normal(ChargingBaseAnimationViewRealme.this.TAG, "FadeinListener, oAnimationDrawableStart");
                ViewParent parent = ChargingBaseAnimationViewRealme.this.getParent();
                if (parent instanceof ChargingSiphonAnimLayoutRealme) {
                    ((ChargingSiphonAnimLayoutRealme) parent).showChargingAnimLayout();
                }
            }

            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void onAnimationDrawableEnd() {
                KgdLogUtil.normal(ChargingBaseAnimationViewRealme.this.TAG, "FadeinListener, onAnimationDrawableEnd");
                ChargingBaseAnimationViewRealme.this.stopFadeinAnimation(true);
                ChargingBaseAnimationViewRealme.this.startLoopAnimation();
            }
        };
        this.mLoopListener = new ColorAnimationDrawable.OnAnimationDrawableListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme.2
            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void onAnimationDrawableEnd() {
            }

            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void onAnimationDrawableStop() {
            }

            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void oAnimationDrawableStart() {
                KgdLogUtil.normal(ChargingBaseAnimationViewRealme.this.TAG, "LoopListener, oAnimationDrawableStart");
                ViewParent parent = ChargingBaseAnimationViewRealme.this.getParent();
                if (parent instanceof ChargingSiphonAnimLayoutRealme) {
                    ((ChargingSiphonAnimLayoutRealme) parent).showChargingAnimLayout();
                }
            }
        };
        this.mFadeoutListener = new ColorAnimationDrawable.OnAnimationDrawableListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.ChargingBaseAnimationViewRealme.3
            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void oAnimationDrawableStart() {
            }

            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void onAnimationDrawableStop() {
            }

            @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
            public void onAnimationDrawableEnd() {
                KgdLogUtil.normal(ChargingBaseAnimationViewRealme.this.TAG, "FadeoutListener, onAnimationDrawableEnd");
                ChargingBaseAnimationViewRealme.this.onFadeoutAnimationEnd();
            }
        };
    }

    @Override // android.widget.ImageView, android.view.View
    public void setVisibility(int i) {
        if (getVisibility() != i) {
            super.setVisibility(i);
        }
    }

    public void startAnimation() {
        KgdLogUtil.normal(this.TAG, "startAnimation");
        setVisibility(0);
        if (this.mMayStartFadeinAnimation || RealmeFeatureOption.isRealme()) {
            startFadeinAnimation();
        } else {
            startLoopAnimation();
        }
    }

    public void pauseAnimation(boolean z) {
        KgdLogUtil.normal(this.TAG, "pauseAnimation, releaseDrawable=" + z);
        stopAllAnimation(z);
    }

    public void cancelAnimation() {
        ColorAnimationDrawable colorAnimationDrawable = this.mLoopAnimationDrawable;
        boolean z = colorAnimationDrawable != null && colorAnimationDrawable.isRunning();
        KgdLogUtil.normal(this.TAG, "cancelAnimation isLoopAnimRunning=" + z);
        if (z) {
            startFadeoutAnimation();
        } else {
            onFadeoutAnimationEnd();
        }
    }

    private void startFadeinAnimation() {
        KgdLogUtil.normal(this.TAG, "startFadeinAnimation");
        ColorAnimationDrawable.Options fadeinAnimationOptions = getFadeinAnimationOptions();
        if (fadeinAnimationOptions != null) {
            this.mFadeinAnimationDrawable = new ColorAnimationDrawable(getContext(), fadeinAnimationOptions);
            this.mFadeinAnimationDrawable.setOnAnimationDrawableListener(this.mFadeinListener);
            setImageDrawable(this.mFadeinAnimationDrawable);
            this.mFadeinAnimationDrawable.start();
        } else {
            startLoopAnimation();
        }
        this.mMayStartFadeinAnimation = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startLoopAnimation() {
        KgdLogUtil.normal(this.TAG, "startLoopAnimation");
        ColorAnimationDrawable.Options loopAnimationOptions = getLoopAnimationOptions();
        if (loopAnimationOptions != null && this.mLoopAnimationDrawable == null) {
            this.mLoopAnimationDrawable = new ColorAnimationDrawable(getContext(), loopAnimationOptions);
            this.mLoopAnimationDrawable.setOnAnimationDrawableListener(this.mLoopListener);
        }
        ColorAnimationDrawable colorAnimationDrawable = this.mLoopAnimationDrawable;
        if (colorAnimationDrawable != null) {
            setImageDrawable(colorAnimationDrawable);
            this.mLoopAnimationDrawable.start();
        }
    }

    private void startFadeoutAnimation() {
        KgdLogUtil.normal(this.TAG, "startFadeoutAnimation");
        ColorAnimationDrawable.Options fadeoutAnimationOptions = getFadeoutAnimationOptions();
        if (fadeoutAnimationOptions != null && this.mFadeoutAnimationDrawable == null) {
            String str = this.TAG;
            StringBuilder sb = new StringBuilder();
            sb.append("mFadeoutAnimationDrawable is not null = ");
            sb.append(this.mFadeoutAnimationDrawable != null);
            Log.d(str, sb.toString());
            this.mFadeoutAnimationDrawable = new ColorAnimationDrawable(getContext(), fadeoutAnimationOptions);
            this.mFadeoutAnimationDrawable.setOnAnimationDrawableListener(this.mFadeoutListener);
            setImageDrawable(this.mFadeoutAnimationDrawable);
            this.mFadeoutAnimationDrawable.start();
            return;
        }
        onFadeoutAnimationEnd();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onFadeoutAnimationEnd() {
        KgdLogUtil.normal(this.TAG, "onFadeoutAnimationEnd");
        setVisibility(8);
        stopAllAnimation(true);
        ViewParent parent = getParent();
        if (parent instanceof ChargingSiphonAnimLayoutRealme) {
            ((ChargingSiphonAnimLayoutRealme) parent).hideChargingAnimLayout();
        }
    }

    public void stopAllAnimation(boolean z) {
        KgdLogUtil.normal(this.TAG, "stopAllAnimation");
        stopFadeinAnimation(z);
        stopLoopAnimation(z);
        stopFadeoutAnimation(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopFadeinAnimation(boolean z) {
        KgdLogUtil.normal(this.TAG, "stopFadeinAnimation");
        ColorAnimationDrawable colorAnimationDrawable = this.mFadeinAnimationDrawable;
        if (colorAnimationDrawable != null) {
            colorAnimationDrawable.stop();
            setImageDrawable(null);
            if (z) {
                this.mFadeinAnimationDrawable = null;
            }
        }
    }

    private void stopLoopAnimation(boolean z) {
        KgdLogUtil.normal(this.TAG, "stopLoopAnimation");
        ColorAnimationDrawable colorAnimationDrawable = this.mLoopAnimationDrawable;
        if (colorAnimationDrawable != null) {
            colorAnimationDrawable.stop();
            setImageDrawable(null);
            if (z) {
                this.mLoopAnimationDrawable = null;
            }
        }
    }

    private void stopFadeoutAnimation(boolean z) {
        KgdLogUtil.normal(this.TAG, "stopFadeoutAnimation");
        ColorAnimationDrawable colorAnimationDrawable = this.mFadeoutAnimationDrawable;
        if (colorAnimationDrawable != null) {
            colorAnimationDrawable.stop();
            setImageDrawable(null);
            if (z) {
                this.mFadeoutAnimationDrawable = null;
            }
        }
    }
}
