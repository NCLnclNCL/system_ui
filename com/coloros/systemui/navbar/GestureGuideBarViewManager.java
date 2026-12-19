package com.coloros.systemui.navbar;

import android.animation.ValueAnimator;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.android.systemui.Interpolators;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class GestureGuideBarViewManager {
    private static final float ALPHA_OPAQUE = 1.0f;
    private static final float ALPHA_TRANSLUCENT = 0.5f;
    private static final float ALPHA_TRANSPARENT = 0.0f;
    public static final int DELAY_CANCEL_HIGH_LIGHT = 2600;
    public static final int DELAY_CHANGE_DARK = 200;
    public static final int DURATION_HIDE_ANIM = 500;
    public static final int DURATION_HIGH_LIGHT_ANIM = 500;
    private static String sCurrentTopAppTitle = "";
    private View mView;
    public final String TAG = "GestureGuideBarViewManager";
    private boolean mHideInLauncher = false;
    private ValueAnimator mValueAnimator = null;
    private Handler mUIHandler = new Handler(Looper.getMainLooper());
    private Runnable mSetHighlightRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureGuideBarViewManager$soc-X0T7_RsXr6knTMcsPQvhrKY
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$GestureGuideBarViewManager();
        }
    };
    private Runnable mCancelHighlightRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureGuideBarViewManager$RBbkknWwh6oR2kSAPEmZ5KZqS8M
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$1$GestureGuideBarViewManager();
        }
    };
    private Runnable mHideInLauncherRunnable = new Runnable() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureGuideBarViewManager$jLRZ-9tIHajq0xvhW3qSVwh9RmU
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$2$GestureGuideBarViewManager();
        }
    };

    public /* synthetic */ void lambda$new$0$GestureGuideBarViewManager() {
        setHighlightWithAnim(true);
    }

    public /* synthetic */ void lambda$new$1$GestureGuideBarViewManager() {
        setHighlightWithAnim(false);
    }

    public GestureGuideBarViewManager(View view) {
        this.mView = view;
    }

    public void removeAllAnimation() {
        if (this.mUIHandler.hasCallbacks(this.mSetHighlightRunnable)) {
            this.mUIHandler.removeCallbacks(this.mSetHighlightRunnable);
        }
        if (this.mUIHandler.hasCallbacks(this.mCancelHighlightRunnable)) {
            this.mUIHandler.removeCallbacks(this.mCancelHighlightRunnable);
        }
        if (this.mUIHandler.hasCallbacks(this.mHideInLauncherRunnable)) {
            this.mUIHandler.removeCallbacks(this.mHideInLauncherRunnable);
        }
    }

    public void startHighLightAnim() {
        removeAllAnimation();
        setHighlightWithAnim(true);
        delaySetHighlight(false, DELAY_CANCEL_HIGH_LIGHT);
    }

    public void delayHideInLauncherWithAnim() {
        if (isHiddenInLauncher()) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, "GestureGuideBarViewManager", "delayHideInLauncherWithAnim fail: is hidden in launcher");
            return;
        }
        this.mHideInLauncher = true;
        removeAllAnimation();
        this.mUIHandler.postDelayed(this.mHideInLauncherRunnable, 200L);
    }

    public void delaySetHighlight(boolean z, int i) {
        this.mUIHandler.postDelayed(z ? this.mSetHighlightRunnable : this.mCancelHighlightRunnable, i);
    }

    public void setHighlightWithAnim(boolean z) {
        float alpha = this.mView.getAlpha();
        float f = z ? 1.0f : 0.5f;
        ValueAnimator valueAnimator = this.mValueAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        this.mValueAnimator = ValueAnimator.ofFloat(alpha, f);
        this.mValueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureGuideBarViewManager$xN3J1fNDf_9sz9GOWZn0N8dpSmQ
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                this.f$0.lambda$setHighlightWithAnim$3$GestureGuideBarViewManager(valueAnimator2);
            }
        });
        this.mValueAnimator.setInterpolator(Interpolators.LINEAR);
        this.mValueAnimator.setDuration(500L);
        this.mValueAnimator.start();
        this.mHideInLauncher = false;
    }

    public /* synthetic */ void lambda$setHighlightWithAnim$3$GestureGuideBarViewManager(ValueAnimator valueAnimator) {
        this.mView.setAlpha(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    /* JADX INFO: renamed from: hideViewWithAnim, reason: merged with bridge method [inline-methods] */
    public void lambda$new$2$GestureGuideBarViewManager() {
        removeAllAnimation();
        float alpha = this.mView.getAlpha();
        ValueAnimator valueAnimator = this.mValueAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        this.mValueAnimator = ValueAnimator.ofFloat(alpha, 0.0f);
        this.mValueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.navbar.-$$Lambda$GestureGuideBarViewManager$HTvimA5fvsmI9__OgZzl5cQoVC8
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                this.f$0.lambda$hideViewWithAnim$4$GestureGuideBarViewManager(valueAnimator2);
            }
        });
        this.mValueAnimator.setInterpolator(Interpolators.LINEAR);
        this.mValueAnimator.setDuration(500L);
        this.mValueAnimator.start();
    }

    public /* synthetic */ void lambda$hideViewWithAnim$4$GestureGuideBarViewManager(ValueAnimator valueAnimator) {
        this.mView.setAlpha(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    public boolean isHiddenInLauncher() {
        return this.mHideInLauncher;
    }

    public boolean isInAnim() {
        return (this.mView.getAlpha() == 0.0f || this.mView.getAlpha() == 0.5f || this.mView.getAlpha() == 1.0f) ? false : true;
    }

    public void showViewWhenExitLauncher() {
        if (isHiddenInLauncher() || isInAnim()) {
            startHighLightAnim();
        }
    }

    public static void setCurrentTopAppTitleName(String str) {
        sCurrentTopAppTitle = str;
    }

    public static String getCurrentTopAppTitleName() {
        return sCurrentTopAppTitle;
    }
}
