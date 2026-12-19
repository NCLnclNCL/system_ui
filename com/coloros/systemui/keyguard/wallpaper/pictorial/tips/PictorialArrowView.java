package com.coloros.systemui.keyguard.wallpaper.pictorial.tips;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMessageViewInfo;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialArrowView extends PictorialTipsView {
    private static final float ALPHA_ONE = 1.0f;
    private static final int ARROW_ANIM_DURATION = 1330;
    private static final int ARROW_ANIM_TRAN_PROCESS = 20;
    private static final int ARROW_DELAY = 500;
    private static final int ARROW_DISMISS_DURATION = 680;
    private static final float[] ARROW_LEFT = {0.25f, 0.0f, 0.58f, 1.0f};
    private static final float[] ARROW_RIGHT = {0.42f, 0.0f, 0.75f, 1.0f};
    private static final int DELAY_SHOW = 1000;
    private static final String TAG = "TipsView-PictorialArrowView";
    private static final int TRAN_LEFT_DURATION = 510;
    private static final int TRAN_LEFT_RIGHT_PROCESS = 104;
    private static final float TRAN_LEFT_RIGHT_X1 = 0.18f;
    private static final float TRAN_LEFT_RIGHT_X2 = 0.18f;
    private static final float TRAN_LEFT_RIGHT_Y1 = 0.55f;
    private static final float TRAN_LEFT_RIGHT_Y2 = 1.0f;
    private static final int TRAN_RIGHT_DELAY = 530;
    private static final int TRAN_RIGHT_DURATION = 540;
    private boolean mHasStartSlideAnimator;
    private ScreenLifecycle.Observer mScreenObserver;
    private AnimatorSet mTipsAnimator;
    private KeyguardUpdateMonitor mUpdateMonitor;

    private boolean isRTL() {
        return false;
    }

    public PictorialArrowView(Context context) {
        super(context);
        this.mScreenObserver = new AnonymousClass4();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    protected void init(Context context) {
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void updateMessageViewInfo(PictorialMessageViewInfo pictorialMessageViewInfo) {
        super.updateMessageViewInfo(pictorialMessageViewInfo);
        this.mHasStartSlideAnimator = false;
        updateTipsState();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void updateTipsState() {
        if (isNeedShow()) {
            show();
        } else {
            hide();
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    protected boolean isNeedShow() {
        return this.mViewInfo != null && this.mCreate && this.mAllowState && this.mUpdateMonitor.isKeyguardVisible() && this.mUpdateMonitor.isScreenOn() && this.mUpdateMonitor.isUserUnlock() && this.mUpdateMonitor.isDeviceProvisioned() && (this.mViewInfo.isFirstAnimationShow() || this.mViewInfo.isPromptAnimationShow()) && (this.mOnTipsListener == null || !this.mOnTipsListener.otherProcessForbidTips());
    }

    private void show() {
        if (this.mShow) {
            return;
        }
        boolean zIsFirstAnimationShow = this.mViewInfo.isFirstAnimationShow();
        boolean zIsPromptAnimationShow = this.mViewInfo.isPromptAnimationShow();
        KgdLogUtil.normal(TAG, "isFirstAnimationShow = " + zIsFirstAnimationShow + ", isPromptAnimationShow = " + zIsPromptAnimationShow + ", mHasStartSlideAnimator = " + this.mHasStartSlideAnimator);
        if (zIsFirstAnimationShow && !this.mHasStartSlideAnimator) {
            startSlideAnimator();
            this.mHasStartSlideAnimator = true;
        } else if (zIsPromptAnimationShow) {
            startLeftArrowAnimator();
        }
        this.mShow = true;
    }

    private void hide() {
        if (this.mShow) {
            KgdLogUtil.normal(TAG, NavigationBarInflaterView.NAV_HIDE);
            removeCallbacks(null);
            stopTipsAnimator();
            setVisibility(8);
            this.mShow = false;
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void create() {
        super.create();
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenObserver);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void destroy() {
        super.destroy();
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).removeObserver(this.mScreenObserver);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void setAllowStates(boolean z) {
        this.mAllowState = z;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void markShow() {
        AnimatorSet animatorSet;
        if (getTranslationX() >= 0.0f || (animatorSet = this.mTipsAnimator) == null) {
            return;
        }
        if (animatorSet.isStarted() || this.mTipsAnimator.isRunning()) {
            KgdLogUtil.normal(TAG, "markShow");
            stopTipsAnimator();
            PictorialMediator.getInstance(this.mContext).notifyFirstAnimationAlreadyShow();
            PictorialMediator.getInstance(this.mContext).notifyPromptAnimationAlreadyShow();
        }
    }

    private boolean isAnimatorRunning() {
        AnimatorSet animatorSet = this.mTipsAnimator;
        return animatorSet != null && (animatorSet.isRunning() || this.mTipsAnimator.isStarted());
    }

    private void startSlideAnimator() {
        KgdLogUtil.normal(TAG, "startSlideAnimator");
        if (isAnimatorRunning()) {
            this.mTipsAnimator.cancel();
        }
        this.mTipsAnimator = new AnimatorSet();
        this.mTipsAnimator.playSequentially(getFirstSlideAnimator(), getSecondSlideAnimator(), getArrowDismissAnimator());
        this.mTipsAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialArrowView.1
            private boolean mCancel;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                KgdLogUtil.normal(PictorialArrowView.TAG, "startSlideAnimator onAnimationEnd");
                if (PictorialArrowView.this.mOnTipsListener != null) {
                    PictorialArrowView.this.mOnTipsListener.onSlideEnd(this.mCancel);
                }
                if (!this.mCancel) {
                    PictorialArrowView.this.startLeftArrowAnimator();
                }
                PictorialMediator.getInstance(PictorialArrowView.this.getContext()).notifyFirstAnimationAlreadyShow();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                super.onAnimationCancel(animator);
                this.mCancel = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                PictorialArrowView.this.setVisibility(0);
                PictorialArrowView.this.setAlpha(1.0f);
                this.mCancel = false;
                if (PictorialArrowView.this.mOnTipsListener != null) {
                    PictorialArrowView.this.mOnTipsListener.onSlideStart();
                }
            }
        });
        PictorialMediator.getInstance(this.mContext).statisticSlideAnimatorUsers();
        this.mTipsAnimator.start();
    }

    private ValueAnimator getFirstSlideAnimator() {
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, 104);
        PathInterpolator pathInterpolator = new PathInterpolator(0.18f, TRAN_LEFT_RIGHT_Y1, 0.18f, 1.0f);
        valueAnimatorOfInt.setDuration(510L);
        valueAnimatorOfInt.setInterpolator(pathInterpolator);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.-$$Lambda$PictorialArrowView$b-ioi99GQiIVfiEF48D7y5MpaNE
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getFirstSlideAnimator$0$PictorialArrowView(valueAnimator);
            }
        });
        return valueAnimatorOfInt;
    }

    public /* synthetic */ void lambda$getFirstSlideAnimator$0$PictorialArrowView(ValueAnimator valueAnimator) {
        int iIntValue = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        float animatedFraction = valueAnimator.getAnimatedFraction();
        if (this.mOnTipsListener != null) {
            if (!isRTL()) {
                iIntValue = -iIntValue;
            }
            if (!isRTL()) {
                animatedFraction = -animatedFraction;
            }
            this.mOnTipsListener.onSlideUpdate(iIntValue, animatedFraction);
        }
    }

    private ValueAnimator getSecondSlideAnimator() {
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(104, 0);
        PathInterpolator pathInterpolator = new PathInterpolator(0.18f, TRAN_LEFT_RIGHT_Y1, 0.18f, 1.0f);
        valueAnimatorOfInt.setDuration(540L);
        valueAnimatorOfInt.setInterpolator(pathInterpolator);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.-$$Lambda$PictorialArrowView$vPh7m26SN-obA_zQjkCJFLEnL4g
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getSecondSlideAnimator$1$PictorialArrowView(valueAnimator);
            }
        });
        valueAnimatorOfInt.setStartDelay(530L);
        return valueAnimatorOfInt;
    }

    public /* synthetic */ void lambda$getSecondSlideAnimator$1$PictorialArrowView(ValueAnimator valueAnimator) {
        int iIntValue = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        float animatedFraction = valueAnimator.getAnimatedFraction();
        if (this.mOnTipsListener != null) {
            if (!isRTL()) {
                iIntValue = -iIntValue;
            }
            if (!isRTL()) {
                animatedFraction = -animatedFraction;
            }
            this.mOnTipsListener.onSlideUpdate(iIntValue, animatedFraction);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startLeftArrowAnimator() {
        if (isNeedShow()) {
            this.mTipsAnimator = new AnimatorSet();
            ValueAnimator firstArrowAnimator = getFirstArrowAnimator();
            this.mTipsAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialArrowView.2
                private boolean mCancel;

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    super.onAnimationStart(animator);
                    PictorialArrowView.this.setVisibility(0);
                    PictorialArrowView.this.setTranslationX(0.0f);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    KgdLogUtil.normal(PictorialArrowView.TAG, "startLeftArrowAnimator : onAnimationCancel");
                    this.mCancel = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    super.onAnimationEnd(animator);
                    KgdLogUtil.normal(PictorialArrowView.TAG, "startLeftArrowAnimator onAnimationEnd mCancel = " + this.mCancel);
                    if (!this.mCancel) {
                        PictorialArrowView.this.startRightArrowAnimator();
                    } else {
                        PictorialArrowView.this.setAlpha(1.0f);
                        PictorialArrowView.this.setTranslationX(0.0f);
                    }
                }
            });
            this.mTipsAnimator.play(firstArrowAnimator);
            this.mTipsAnimator.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRightArrowAnimator() {
        if (isNeedShow()) {
            this.mTipsAnimator = new AnimatorSet();
            ValueAnimator secondArrowAnimator = getSecondArrowAnimator();
            this.mTipsAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialArrowView.3
                private boolean mCancel;

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    KgdLogUtil.normal(PictorialArrowView.TAG, "startRightArrowAnimator : onAnimationCancel");
                    this.mCancel = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    KgdLogUtil.normal(PictorialArrowView.TAG, "startRightArrowAnimator onAnimationEnd mCancel = " + this.mCancel);
                    if (!this.mCancel) {
                        PictorialArrowView.this.startLeftArrowAnimator();
                    } else {
                        PictorialArrowView.this.setAlpha(1.0f);
                        PictorialArrowView.this.setTranslationX(0.0f);
                    }
                }
            });
            this.mTipsAnimator.play(secondArrowAnimator);
            this.mTipsAnimator.start();
        }
    }

    private ValueAnimator getArrowDismissAnimator() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(1.0f, 0.0f);
        valueAnimatorOfFloat.setDuration(680L);
        valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.-$$Lambda$PictorialArrowView$mCrv7XBkNgdKSh_G-ifRe4-ez8E
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getArrowDismissAnimator$2$PictorialArrowView(valueAnimator);
            }
        });
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$getArrowDismissAnimator$2$PictorialArrowView(ValueAnimator valueAnimator) {
        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        setTranslationX((isRTL() ? -20 : 20) * (1.0f - fFloatValue));
        setAlpha(fFloatValue);
    }

    private ValueAnimator getFirstArrowAnimator() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(1.0f, 0.0f);
        valueAnimatorOfFloat.setDuration(1330L);
        float[] fArr = ARROW_LEFT;
        valueAnimatorOfFloat.setInterpolator(new PathInterpolator(fArr[0], fArr[1], fArr[2], fArr[3]));
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.-$$Lambda$PictorialArrowView$UYdzdy_-SpfQh9chHHrJSaRz23M
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getFirstArrowAnimator$3$PictorialArrowView(valueAnimator);
            }
        });
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$getFirstArrowAnimator$3$PictorialArrowView(ValueAnimator valueAnimator) {
        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        setTranslationX((isRTL() ? -20 : 20) * (fFloatValue - 1.0f));
        setAlpha(1.0f - fFloatValue);
    }

    private ValueAnimator getSecondArrowAnimator() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(1330L);
        float[] fArr = ARROW_RIGHT;
        valueAnimatorOfFloat.setInterpolator(new PathInterpolator(fArr[0], fArr[1], fArr[2], fArr[3]));
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.-$$Lambda$PictorialArrowView$BDzRDgtCNzRWVze1U2pFsngsp2M
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getSecondArrowAnimator$4$PictorialArrowView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.setStartDelay(500L);
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$getSecondArrowAnimator$4$PictorialArrowView(ValueAnimator valueAnimator) {
        float fFloatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        setTranslationX((isRTL() ? -20 : 20) * (fFloatValue - 1.0f));
        setAlpha(1.0f - fFloatValue);
    }

    private void stopTipsAnimator() {
        if (isAnimatorRunning()) {
            KgdLogUtil.normal(TAG, "stopTipsAnimator");
            this.mTipsAnimator.cancel();
            this.mTipsAnimator = null;
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialArrowView$4, reason: invalid class name */
    class AnonymousClass4 implements ScreenLifecycle.Observer {
        AnonymousClass4() {
        }

        @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
        public void onScreenTurningOff() {
            PictorialArrowView.this.removeCallbacks(null);
            PictorialArrowView.this.updateTipsState();
        }

        @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
        public void onScreenTurningOn() {
            PictorialArrowView.this.removeCallbacks(null);
            PictorialArrowView.this.postDelayed(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.-$$Lambda$PictorialArrowView$4$KWsSMmWziVzkgdEy95dtX06BJio
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onScreenTurningOn$0$PictorialArrowView$4();
                }
            }, 1000L);
        }

        public /* synthetic */ void lambda$onScreenTurningOn$0$PictorialArrowView$4() {
            PictorialArrowView.this.updateTipsState();
        }
    }
}
