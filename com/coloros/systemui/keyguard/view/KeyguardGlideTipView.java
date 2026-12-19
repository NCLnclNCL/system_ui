package com.coloros.systemui.keyguard.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.statusbar.phone.KeyguardBottomAreaView;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.helper.BiometricSwitchHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardGlideTipView extends LinearLayout implements ConfigurationController.ConfigurationListener {
    private static final int ANIM_DELAY = 500;
    private static final String DEBUG_SHOW_TIPS = "debug_show_tips";
    private static final int DURATION_DOWN = 500;
    private static final int DURATION_HIDE = 500;
    private static final int DURATION_SHOW = 1000;
    private static final int DURATION_UP = 1000;
    private static final String TAG = "KeyguardGlideTipView";
    private static final float TEXT_VIEW_ALPHA = 0.55f;
    private static final int Y_OFFSET = 13;
    private AnimatorSet mAnimatorSet;
    private DevicePolicyManager mDevicePolicyManager;
    private KeyguardBottomAreaView mKeyguardBottomAreaView;
    private KeyguardUpdateMonitorCallback mMonitorCallback;
    private boolean mOpenTips;
    private ScreenLifecycle.Observer mScreenObserver;
    private Runnable mSlideUpAnimatorRunnable;
    private StatusBar mStatusBar;
    private ImageView mTipImageView;
    private TextView mTipTextView;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private int mYOffset;
    private static final PathInterpolator DOWN_Y_INTERPOLATOR = new PathInterpolator(0.4f, 0.0f, 0.7f, 1.0f);
    private static final PathInterpolator UP_Y_INTERPOLATOR = new PathInterpolator(0.3f, 0.0f, 0.0f, 1.0f);
    private static final PathInterpolator ALPHA_SHOW = new PathInterpolator(0.5f, 0.0f, 0.0f, 1.0f);
    private static final PathInterpolator ALPHA_HIDE = new PathInterpolator(0.33f, 0.0f, 1.0f, 1.0f);

    public KeyguardGlideTipView(Context context) {
        this(context, null);
    }

    public KeyguardGlideTipView(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, -1);
    }

    public KeyguardGlideTipView(Context context, @Nullable AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, -1);
    }

    public KeyguardGlideTipView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.view.KeyguardGlideTipView.1
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                super.onKeyguardVisibilityChanged(z);
                KeyguardGlideTipView.this.stopAnimator();
                KeyguardGlideTipView.this.checkIfNeedHide();
            }
        };
        this.mScreenObserver = new ScreenLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.view.KeyguardGlideTipView.2
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOff() {
                KeyguardGlideTipView keyguardGlideTipView = KeyguardGlideTipView.this;
                keyguardGlideTipView.removeCallbacks(keyguardGlideTipView.mSlideUpAnimatorRunnable);
                KeyguardGlideTipView.this.stopAnimator();
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOn() {
                KeyguardGlideTipView.this.startTipsAnimator();
            }
        };
        this.mSlideUpAnimatorRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.view.-$$Lambda$KeyguardGlideTipView$iTt6tSAHP8YpyGLANzTgX7vnc2U
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$KeyguardGlideTipView();
            }
        };
        init(context);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mMonitorCallback);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenObserver);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mMonitorCallback);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).removeObserver(this.mScreenObserver);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
    }

    private void init(Context context) {
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(getContext());
        this.mYOffset = KeyguardUtils.dp2px(getContext(), 13.0f);
        this.mOpenTips = isOpenTips();
        this.mDevicePolicyManager = (DevicePolicyManager) context.getSystemService("device_policy");
    }

    private boolean isOpenTips() {
        boolean z = true;
        try {
            if (Settings.System.getIntForUser(getContext().getContentResolver(), DEBUG_SHOW_TIPS, 1, KeyguardUpdateMonitor.getCurrentUser()) != 1) {
                z = false;
            }
            KgdLogUtil.normal(TAG, "isOpenTips result = " + z);
        } catch (Exception unused) {
        }
        return z;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mTipTextView = (TextView) findViewById(R.id.tip_text);
        this.mTipTextView.setVisibility(8);
        this.mTipImageView = (ImageView) findViewById(R.id.tip_image);
        this.mTipImageView.setVisibility(8);
        updateTipImageViewColor();
        startTipsAnimator();
        checkIfNeedHide();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        updateTipImageViewColor();
    }

    private void updateTipImageViewColor() {
        if (this.mTipImageView == null || getContext().getTheme() == null) {
            return;
        }
        TypedArray typedArrayObtainStyledAttributes = getContext().getTheme().obtainStyledAttributes(null, new int[]{R.attr.wallpaperTextColor}, 0, 0);
        int color2 = typedArrayObtainStyledAttributes.getColor(0, -1);
        typedArrayObtainStyledAttributes.recycle();
        this.mTipImageView.setColorFilter(color2);
    }

    public void setStatusBar(StatusBar statusBar) {
        this.mStatusBar = statusBar;
    }

    public void setKeyguardBottomAreaView(KeyguardBottomAreaView keyguardBottomAreaView) {
        this.mKeyguardBottomAreaView = keyguardBottomAreaView;
    }

    public void destroy() {
        stopAnimator();
        this.mUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mMonitorCallback);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).removeObserver(this.mScreenObserver);
        setVisibility(8);
    }

    public void stop() {
        stopAnimator();
        resetViewWhenAnimatorEnd();
    }

    public void setExpansion(float f) {
        if (f < 0.0f) {
            f = 0.0f;
        }
        if (f < 1.0f && f > 0.0f) {
            stopAnimator();
            removeCallbacks(this.mSlideUpAnimatorRunnable);
        }
        setAlpha(f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkIfNeedHide() {
        DevicePolicyManager devicePolicyManager;
        setVisibility((BiometricSwitchHelper.getInstance(this.mContext).isFingerprintUnlockEnable() && KeyguardFeatureOption.isSupportOnScreenFingerprint()) || ((devicePolicyManager = this.mDevicePolicyManager) != null && devicePolicyManager.isDeviceManaged()) ? 8 : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTipsAnimator() {
        if (isShown() && this.mUpdateMonitor.getKeyguardUpdateMonitorExt().shouldShowKgdAnim() && this.mUpdateMonitor.isKeyguardVisible() && this.mUpdateMonitor.isScreenOn() && !isLaunchingAffordance() && this.mOpenTips) {
            postDelayed(this.mSlideUpAnimatorRunnable, 500L);
        }
    }

    private boolean isLaunchingAffordance() {
        KeyguardBottomAreaView keyguardBottomAreaView;
        KeyguardBottomAreaView keyguardBottomAreaView2;
        StatusBar statusBar = this.mStatusBar;
        return (statusBar != null && statusBar.isInLaunchTransition()) || ((keyguardBottomAreaView = this.mKeyguardBottomAreaView) != null && keyguardBottomAreaView.isLaunchingAffordance()) || !((keyguardBottomAreaView2 = this.mKeyguardBottomAreaView) == null || keyguardBottomAreaView2.getAffordanceHelper() == null || !this.mKeyguardBottomAreaView.getAffordanceHelper().isSwipingInProgress());
    }

    public /* synthetic */ void lambda$new$0$KeyguardGlideTipView() {
        KgdLogUtil.normal(TAG, "mSlideUpAnimatorRunnable start");
        if (isLaunchingAffordance()) {
            return;
        }
        startSlideUpTipsAnimator();
    }

    private void startSlideUpTipsAnimator() {
        stopAnimator();
        this.mAnimatorSet = new AnimatorSet();
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playSequentially(getDownTipsImageAnimator(false, false), getUpTipsImageAnimator(), getDownTipsImageAnimator(false, true), getUpTipsImageAnimator(), getDownTipsImageAnimator(true, true));
        AnimatorSet animatorSet2 = new AnimatorSet();
        animatorSet2.playSequentially(getAlphaShowTipsTextAnimator(true), getAlphaHideTipsTextAnimator(), getAlphaShowTipsTextAnimator(false), getAlphaHideTipsTextAnimator());
        this.mAnimatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.view.KeyguardGlideTipView.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                super.onAnimationStart(animator);
                KeyguardGlideTipView.this.resetViewWhenAnimatorStart();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                KeyguardGlideTipView.this.resetViewWhenAnimatorEnd();
            }
        });
        this.mAnimatorSet.playTogether(animatorSet, animatorSet2);
        this.mAnimatorSet.start();
    }

    private ValueAnimator getDownTipsImageAnimator(final boolean z, boolean z2) {
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(0, this.mYOffset);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.view.-$$Lambda$KeyguardGlideTipView$u9dofPwbWWX5EXiRFZBTx0MnyXs
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getDownTipsImageAnimator$1$KeyguardGlideTipView(z, valueAnimator);
            }
        });
        valueAnimatorOfInt.setDuration(500L);
        valueAnimatorOfInt.setInterpolator(DOWN_Y_INTERPOLATOR);
        if (z2) {
            valueAnimatorOfInt.setStartDelay(500L);
        }
        return valueAnimatorOfInt;
    }

    public /* synthetic */ void lambda$getDownTipsImageAnimator$1$KeyguardGlideTipView(boolean z, ValueAnimator valueAnimator) {
        this.mTipImageView.setTranslationY(((Integer) valueAnimator.getAnimatedValue()).intValue());
        if (z) {
            this.mTipImageView.setAlpha(1.0f - valueAnimator.getAnimatedFraction());
        }
    }

    private ValueAnimator getUpTipsImageAnimator() {
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(this.mYOffset, 0);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.view.-$$Lambda$KeyguardGlideTipView$oSZThAOJ6iSvM6rds5jdjOkraYc
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getUpTipsImageAnimator$2$KeyguardGlideTipView(valueAnimator);
            }
        });
        valueAnimatorOfInt.setDuration(1000L);
        valueAnimatorOfInt.setInterpolator(UP_Y_INTERPOLATOR);
        return valueAnimatorOfInt;
    }

    public /* synthetic */ void lambda$getUpTipsImageAnimator$2$KeyguardGlideTipView(ValueAnimator valueAnimator) {
        this.mTipImageView.setTranslationY(((Integer) valueAnimator.getAnimatedValue()).intValue());
    }

    private ValueAnimator getAlphaShowTipsTextAnimator(boolean z) {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, TEXT_VIEW_ALPHA);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.view.-$$Lambda$KeyguardGlideTipView$H8ROZAIHUWpDaFGc666DE6Bya3w
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getAlphaShowTipsTextAnimator$3$KeyguardGlideTipView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.setDuration(1000L);
        valueAnimatorOfFloat.setInterpolator(ALPHA_SHOW);
        if (z) {
            valueAnimatorOfFloat.setStartDelay(500L);
        }
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$getAlphaShowTipsTextAnimator$3$KeyguardGlideTipView(ValueAnimator valueAnimator) {
        this.mTipTextView.setAlpha(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    private ValueAnimator getAlphaHideTipsTextAnimator() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(TEXT_VIEW_ALPHA, 0.0f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.view.-$$Lambda$KeyguardGlideTipView$VmuYa10QtoC2TkFZd7B7C1f6aOI
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getAlphaHideTipsTextAnimator$4$KeyguardGlideTipView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.setDuration(500L);
        valueAnimatorOfFloat.setInterpolator(ALPHA_HIDE);
        valueAnimatorOfFloat.setStartDelay(500L);
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$getAlphaHideTipsTextAnimator$4$KeyguardGlideTipView(ValueAnimator valueAnimator) {
        this.mTipTextView.setAlpha(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetViewWhenAnimatorStart() {
        this.mTipImageView.setVisibility(0);
        this.mTipImageView.setAlpha(1.0f);
        this.mTipImageView.setTranslationY(0.0f);
        this.mTipTextView.setTypeface(Typeface.DEFAULT);
        this.mTipTextView.setText(R.string.unlockAuthor);
        this.mTipTextView.setVisibility(0);
        this.mTipTextView.setAlpha(0.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetViewWhenAnimatorEnd() {
        this.mTipImageView.setVisibility(8);
        this.mTipTextView.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopAnimator() {
        AnimatorSet animatorSet = this.mAnimatorSet;
        if (animatorSet != null) {
            if (animatorSet.isStarted() || this.mAnimatorSet.isRunning()) {
                this.mAnimatorSet.cancel();
                this.mAnimatorSet = null;
            }
        }
    }
}
