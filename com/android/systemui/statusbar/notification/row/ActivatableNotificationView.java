package com.android.systemui.statusbar.notification.row;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.MathUtils;
import android.util.Property;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.NotificationShelf;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.notification.FakeShadowView;
import com.android.systemui.statusbar.notification.NotificationUtils;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.DoubleTapHelper;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;
import com.coloros.systemui.notification.helper.PanelPullHelper;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ActivatableNotificationView extends ExpandableOutlineView {
    private static final int ACTIVATE_ANIMATION_LENGTH = 220;
    private static final float ALPHA_ANIMATION_END = 0.0f;
    private static final int BACKGROUND_ANIMATION_LENGTH_MS = 220;
    private static final long DARK_ANIMATION_LENGTH = 500;
    private static final float DARK_EXIT_SCALE_START = 0.93f;
    private static final float HORIZONTAL_ANIMATION_END = 0.2f;
    private static final float HORIZONTAL_ANIMATION_START = 1.0f;
    private static final float HORIZONTAL_COLLAPSED_REST_PARTIAL = 0.05f;
    protected static final int NO_COLOR = 0;
    public static final String TAG = "ActivatableNotificationView";
    private static final float VERTICAL_ANIMATION_START = 1.0f;
    private final AccessibilityManager mAccessibilityManager;
    protected boolean mActivated;
    private float mAnimationTranslationY;
    private float mAppearAnimationFraction;
    private RectF mAppearAnimationRect;
    private float mAppearAnimationTranslation;
    private ValueAnimator mAppearAnimator;
    private ObjectAnimator mBackgroundAnimator;
    private ValueAnimator mBackgroundColorAnimator;
    protected NotificationBackgroundView mBackgroundDimmed;
    protected NotificationBackgroundView mBackgroundNormal;
    private ValueAnimator.AnimatorUpdateListener mBackgroundVisibilityUpdater;
    private float mBgAlpha;
    protected int mBgTint;
    private boolean mBlockNextTouch;
    private Interpolator mCurrentAlphaInterpolator;
    private Interpolator mCurrentAppearInterpolator;
    private int mCurrentBackgroundTint;
    protected boolean mDark;
    protected boolean mDimmed;
    private int mDimmedAlpha;
    private float mDimmedBackgroundFadeInAmount;
    private final DoubleTapHelper mDoubleTapHelper;
    private boolean mDrawingAppearAnimation;
    private FakeShadowView mFakeShadow;
    private FalsingManager mFalsingManager;
    private boolean mFirstInSection;
    private int mHeadsUpAddStartLocation;
    private float mHeadsUpLocation;
    private boolean mIsAppearing;
    private boolean mIsBelowSpeedBump;
    private boolean mIsHeadsUpAnimation;
    private boolean mLastInSection;
    private boolean mNeedsDimming;
    private float mNormalBackgroundVisibilityAmount;
    private int mNormalColor;
    protected int mNormalRippleColor;
    private OnActivatedListener mOnActivatedListener;
    private float mOverrideAmount;
    private int mOverrideTint;
    private boolean mShadowHidden;
    private final Interpolator mSlowOutFastInInterpolator;
    private final Interpolator mSlowOutLinearInInterpolator;
    private int mStartTint;
    private final SysuiStatusBarStateController mStateController;
    protected final Runnable mTapTimeoutRunnable;
    private int mTargetTint;
    private int mTintedRippleColor;
    private static final Interpolator ACTIVATE_INVERSE_INTERPOLATOR = new PathInterpolator(0.6f, 0.0f, 0.5f, 1.0f);
    private static final Interpolator ACTIVATE_INVERSE_ALPHA_INTERPOLATOR = new PathInterpolator(0.0f, 0.0f, 0.5f, 1.0f);

    public interface OnActivatedListener {
        void onActivated(ActivatableNotificationView activatableNotificationView);

        void onActivationReset(ActivatableNotificationView activatableNotificationView);
    }

    protected boolean disallowSingleClick(MotionEvent motionEvent) {
        return false;
    }

    protected abstract View getContentView();

    protected boolean handleSlideBack() {
        return false;
    }

    public boolean isDimmable() {
        return true;
    }

    @Override // com.coloros.systemui.notification.base.ExpandableViewBase
    public boolean isHeadsUpAnimatingAway() {
        return false;
    }

    protected boolean isInteractive() {
        return true;
    }

    @Override // com.coloros.systemui.notification.base.ExpandableViewBase
    public boolean isPinned() {
        return false;
    }

    protected void onAppearAnimationFinished(boolean z) {
    }

    protected void onBelowSpeedBumpChanged() {
    }

    protected boolean shouldHideBackground() {
        return false;
    }

    public ActivatableNotificationView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mBgTint = 0;
        this.mBgAlpha = 1.0f;
        this.mAppearAnimationRect = new RectF();
        this.mAppearAnimationFraction = -1.0f;
        this.mDimmedBackgroundFadeInAmount = -1.0f;
        this.mBackgroundVisibilityUpdater = new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ActivatableNotificationView activatableNotificationView = ActivatableNotificationView.this;
                activatableNotificationView.setNormalBackgroundVisibilityAmount(activatableNotificationView.mBackgroundNormal.getAlpha());
                ActivatableNotificationView activatableNotificationView2 = ActivatableNotificationView.this;
                activatableNotificationView2.mDimmedBackgroundFadeInAmount = activatableNotificationView2.mBackgroundDimmed.getAlpha();
            }
        };
        this.mTapTimeoutRunnable = new Runnable() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.2
            @Override // java.lang.Runnable
            public void run() {
                ActivatableNotificationView.this.makeInactive(true);
            }
        };
        this.mSlowOutFastInInterpolator = new PathInterpolator(0.8f, 0.0f, 0.6f, 1.0f);
        this.mSlowOutLinearInInterpolator = new PathInterpolator(0.8f, 0.0f, 1.0f, 1.0f);
        setClipChildren(false);
        setClipToPadding(false);
        updateColors();
        this.mFalsingManager = FalsingManagerFactory.getInstance(context);
        this.mAccessibilityManager = AccessibilityManager.getInstance(this.mContext);
        DoubleTapHelper.ActivationListener activationListener = new DoubleTapHelper.ActivationListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$ActivatableNotificationView$raBogtwUDgGzree3QaRWS5kgw_g
            @Override // com.android.systemui.statusbar.phone.DoubleTapHelper.ActivationListener
            public final void onActiveChanged(boolean z) {
                this.f$0.lambda$new$0$ActivatableNotificationView(z);
            }
        };
        DoubleTapHelper.DoubleTapListener doubleTapListener = new DoubleTapHelper.DoubleTapListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$ActivatableNotificationView$fZ3qu4yQQcyUWjUQZMAyhFN3cZI
            @Override // com.android.systemui.statusbar.phone.DoubleTapHelper.DoubleTapListener
            public final boolean onDoubleTap() {
                return this.f$0.lambda$new$1$ActivatableNotificationView();
            }
        };
        DoubleTapHelper.SlideBackListener slideBackListener = new DoubleTapHelper.SlideBackListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$ELE-e-9GisA3PeCbD7mpobFwmaM
            @Override // com.android.systemui.statusbar.phone.DoubleTapHelper.SlideBackListener
            public final boolean onSlideBack() {
                return this.f$0.handleSlideBack();
            }
        };
        final FalsingManager falsingManager = this.mFalsingManager;
        falsingManager.getClass();
        this.mDoubleTapHelper = new DoubleTapHelper(this, activationListener, doubleTapListener, slideBackListener, new DoubleTapHelper.DoubleTapLogListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$PkPBcaaRR8KHImTlnKW995Xmvx8
            @Override // com.android.systemui.statusbar.phone.DoubleTapHelper.DoubleTapLogListener
            public final void onDoubleTapLog(boolean z, float f, float f2) {
                falsingManager.onNotificationDoubleTap(z, f, f2);
            }
        });
        initDimens();
    }

    public /* synthetic */ void lambda$new$0$ActivatableNotificationView(boolean z) {
        PanelPullHelper panelPullHelper;
        if (ColorOSFeatureOption.isColorOSStyle() && (this instanceof NotificationShelf) && (panelPullHelper = (PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)) != null && panelPullHelper.getDisablePullStatusBar()) {
            return;
        }
        if (z) {
            makeActive();
        } else {
            makeInactive(true);
        }
    }

    public /* synthetic */ boolean lambda$new$1$ActivatableNotificationView() {
        return super.performClick();
    }

    private void updateColors() {
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
            this.mNormalColor = getContext().getColor(R.color.notification_material_background_color_compass);
        } else {
            this.mNormalColor = this.mContext.getColor(R.color.notification_material_background_color);
        }
        this.mTintedRippleColor = this.mContext.getColor(R.color.notification_ripple_tinted_color);
        this.mNormalRippleColor = this.mContext.getColor(R.color.notification_ripple_untinted_color);
        this.mDimmedAlpha = Color.alpha(this.mContext.getColor(R.color.notification_material_background_dimmed_color));
    }

    private void initDimens() {
        this.mHeadsUpAddStartLocation = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_notification_content_margin_start);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView
    public void onDensityOrFontScaleChanged() {
        super.onDensityOrFontScaleChanged();
        initDimens();
    }

    protected void updateBackgroundColors() {
        updateColors();
        initBackground();
        updateBackgroundTint();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mBackgroundNormal = (NotificationBackgroundView) findViewById(R.id.backgroundNormal);
        this.mFakeShadow = (FakeShadowView) findViewById(R.id.fake_shadow);
        this.mShadowHidden = this.mFakeShadow.getVisibility() != 0;
        this.mBackgroundDimmed = (NotificationBackgroundView) findViewById(R.id.backgroundDimmed);
        initBackground();
        updateBackground();
        updateBackgroundTint();
        updateOutlineAlpha();
    }

    protected void initBackground() {
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
            this.mBackgroundNormal.setCustomBackground(R.drawable.notification_material_bg_compass);
            this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim_compass);
        } else {
            this.mBackgroundNormal.setCustomBackground(R.drawable.notification_material_bg);
            this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim);
        }
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--mNeedsDimming: " + this.mNeedsDimming + "--disallowSingleClick(ev): " + disallowSingleClick(motionEvent) + "--isTouchExplorationEnabled(): " + isTouchExplorationEnabled() + "--mActivated: " + this.mActivated + "--ev: " + motionEvent);
        }
        if (this.mNeedsDimming && motionEvent.getActionMasked() == 0 && disallowSingleClick(motionEvent) && !isTouchExplorationEnabled()) {
            if (!this.mActivated) {
                return true;
            }
            if (!this.mDoubleTapHelper.isWithinDoubleTapSlop(motionEvent)) {
                this.mBlockNextTouch = true;
                makeInactive(true);
                return true;
            }
        }
        return super.onInterceptTouchEvent(motionEvent);
    }

    private boolean isTouchExplorationEnabled() {
        return this.mAccessibilityManager.isTouchExplorationEnabled();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--mBlockNextTouch: " + this.mBlockNextTouch + "--mNeedsDimming: " + this.mNeedsDimming + "--isTouchExplorationEnabled(): " + isTouchExplorationEnabled() + "--isInteractive(): " + isInteractive() + "--event: " + motionEvent);
        }
        if (this.mBlockNextTouch) {
            this.mBlockNextTouch = false;
            return false;
        }
        if (this.mNeedsDimming && !isTouchExplorationEnabled() && isInteractive()) {
            boolean z = this.mActivated;
            boolean zHandleTouchEventDimmed = handleTouchEventDimmed(motionEvent);
            if (!z || !zHandleTouchEventDimmed || motionEvent.getAction() != 1) {
                return zHandleTouchEventDimmed;
            }
            removeCallbacks(this.mTapTimeoutRunnable);
            return zHandleTouchEventDimmed;
        }
        return super.onTouchEvent(motionEvent);
    }

    @Override // android.view.View
    public void drawableHotspotChanged(float f, float f2) {
        if (this.mDimmed) {
            return;
        }
        this.mBackgroundNormal.drawableHotspotChanged(f, f2);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if (this.mDimmed) {
            this.mBackgroundDimmed.setState(getDrawableState());
        } else {
            this.mBackgroundNormal.setState(getDrawableState());
        }
    }

    public void setRippleAllowed(boolean z) {
        this.mBackgroundNormal.setPressedAllowed(z);
    }

    private boolean handleTouchEventDimmed(MotionEvent motionEvent) {
        if (this.mNeedsDimming && !this.mDimmed) {
            super.onTouchEvent(motionEvent);
        }
        return this.mDoubleTapHelper.onTouchEvent(motionEvent, getActualHeight());
    }

    @Override // android.view.View
    public boolean performClick() {
        if (!this.mNeedsDimming || isTouchExplorationEnabled()) {
            return super.performClick();
        }
        return false;
    }

    private void makeActive() {
        this.mFalsingManager.onNotificationActive();
        startActivateAnimation(false);
        this.mActivated = true;
        OnActivatedListener onActivatedListener = this.mOnActivatedListener;
        if (onActivatedListener != null) {
            onActivatedListener.onActivated(this);
        }
    }

    private void startActivateAnimation(final boolean z) {
        Animator animatorCreateCircularReveal;
        Interpolator interpolator;
        Interpolator interpolator2;
        if (isAttachedToWindow() && isDimmable()) {
            int width = this.mBackgroundNormal.getWidth() / 2;
            int actualHeight = this.mBackgroundNormal.getActualHeight() / 2;
            float fSqrt = (float) Math.sqrt((width * width) + (actualHeight * actualHeight));
            if (z) {
                animatorCreateCircularReveal = ViewAnimationUtils.createCircularReveal(this.mBackgroundNormal, width, actualHeight, fSqrt, 0.0f);
            } else {
                animatorCreateCircularReveal = ViewAnimationUtils.createCircularReveal(this.mBackgroundNormal, width, actualHeight, 0.0f, fSqrt);
            }
            this.mBackgroundNormal.setVisibility(0);
            if (!z) {
                interpolator = Interpolators.LINEAR_OUT_SLOW_IN;
                interpolator2 = Interpolators.LINEAR_OUT_SLOW_IN;
            } else {
                interpolator = ACTIVATE_INVERSE_INTERPOLATOR;
                interpolator2 = ACTIVATE_INVERSE_ALPHA_INTERPOLATOR;
            }
            animatorCreateCircularReveal.setInterpolator(interpolator);
            animatorCreateCircularReveal.setDuration(220L);
            if (z) {
                this.mBackgroundNormal.setAlpha(1.0f);
                animatorCreateCircularReveal.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.3
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(ActivatableNotificationView.this.getContext())) {
                            ActivatableNotificationView.this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim_compass);
                        } else {
                            ActivatableNotificationView.this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim);
                        }
                        ActivatableNotificationView.this.updateBackground();
                    }
                });
                animatorCreateCircularReveal.start();
            } else {
                if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
                    this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim_active_compass);
                } else {
                    this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim_active);
                }
                this.mBackgroundNormal.setAlpha(0.4f);
                animatorCreateCircularReveal.start();
            }
            this.mBackgroundNormal.animate().alpha(z ? 0.0f : 1.0f).setInterpolator(interpolator2).setUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.4
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    float animatedFraction = valueAnimator.getAnimatedFraction();
                    if (z) {
                        animatedFraction = 1.0f - animatedFraction;
                    }
                    ActivatableNotificationView.this.setNormalBackgroundVisibilityAmount(animatedFraction);
                }
            }).setDuration(220L);
        }
    }

    public void makeInactive(boolean z) {
        if (this.mActivated) {
            this.mActivated = false;
            if (this.mDimmed) {
                if (z) {
                    startActivateAnimation(true);
                } else {
                    updateBackground();
                    if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
                        this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim_compass);
                    } else {
                        this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_bg_dim);
                    }
                }
            }
        }
        OnActivatedListener onActivatedListener = this.mOnActivatedListener;
        if (onActivatedListener != null) {
            onActivatedListener.onActivationReset(this);
        }
        removeCallbacks(this.mTapTimeoutRunnable);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public void setDimmed(boolean z, boolean z2) {
        this.mNeedsDimming = z;
        boolean zIsDimmable = z & isDimmable();
        if (this.mDimmed != zIsDimmable) {
            this.mDimmed = zIsDimmable;
            resetBackgroundAlpha();
            if (z2) {
                fadeDimmedBackground();
            } else {
                updateBackground();
            }
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public void setDark(boolean z, boolean z2, long j) {
        super.setDark(z, z2, j);
        if (this.mDark == z) {
            return;
        }
        this.mDark = z;
        updateBackground();
        updateBackgroundTint(false);
    }

    private void updateOutlineAlpha() {
        setOutlineAlpha((0.3f * this.mNormalBackgroundVisibilityAmount) + 0.7f);
    }

    public void setNormalBackgroundVisibilityAmount(float f) {
        this.mNormalBackgroundVisibilityAmount = f;
        updateOutlineAlpha();
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public void setBelowSpeedBump(boolean z) {
        super.setBelowSpeedBump(z);
        if (z != this.mIsBelowSpeedBump) {
            this.mIsBelowSpeedBump = z;
            updateBackgroundTint();
            onBelowSpeedBumpChanged();
        }
    }

    public boolean isBelowSpeedBump() {
        return this.mIsBelowSpeedBump;
    }

    public void setTintColor(int i) {
        setTintColor(i, false);
    }

    public void setTintColor(int i, boolean z) {
        if (i != this.mBgTint) {
            this.mBgTint = i;
            updateBackgroundTint(z);
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView, com.android.systemui.statusbar.notification.row.ExpandableView
    public void setDistanceToTopRoundness(float f) {
        super.setDistanceToTopRoundness(f);
        this.mBackgroundNormal.setDistanceToTopRoundness(f);
        this.mBackgroundDimmed.setDistanceToTopRoundness(f);
    }

    public boolean isLastInSection() {
        return this.mLastInSection;
    }

    public boolean isFirstInSection() {
        return this.mFirstInSection;
    }

    public void setLastInSection(boolean z) {
        if (z != this.mLastInSection) {
            this.mLastInSection = z;
            this.mBackgroundNormal.setLastInSection(z);
            this.mBackgroundDimmed.setLastInSection(z);
        }
    }

    public void setFirstInSection(boolean z) {
        if (z != this.mFirstInSection) {
            this.mFirstInSection = z;
            this.mBackgroundNormal.setFirstInSection(z);
            this.mBackgroundDimmed.setFirstInSection(z);
        }
    }

    public void setOverrideTintColor(int i, float f) {
        if (this.mDark) {
            i = 0;
            f = 0.0f;
        }
        this.mOverrideTint = i;
        this.mOverrideAmount = f;
        setBackgroundTintColor(calculateBgColor());
        if (!isDimmable() && this.mNeedsDimming) {
            this.mBackgroundNormal.setDrawableAlpha((int) NotificationUtils.interpolate(255.0f, this.mDimmedAlpha, f));
        } else {
            this.mBackgroundNormal.setDrawableAlpha(255);
        }
    }

    protected void updateBackgroundTint() {
        updateBackgroundTint(false);
    }

    private void updateBackgroundTint(boolean z) {
        ValueAnimator valueAnimator = this.mBackgroundColorAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        int rippleColor = getRippleColor();
        this.mBackgroundDimmed.setRippleColor(rippleColor);
        this.mBackgroundNormal.setRippleColor(rippleColor);
        int iCalculateBgColor = calculateBgColor();
        if (!z) {
            setBackgroundTintColor(iCalculateBgColor);
            return;
        }
        int i = this.mCurrentBackgroundTint;
        if (iCalculateBgColor != i) {
            this.mStartTint = i;
            this.mTargetTint = iCalculateBgColor;
            this.mBackgroundColorAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.mBackgroundColorAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.5
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    ActivatableNotificationView.this.setBackgroundTintColor(NotificationUtils.interpolateColors(ActivatableNotificationView.this.mStartTint, ActivatableNotificationView.this.mTargetTint, valueAnimator2.getAnimatedFraction()));
                }
            });
            this.mBackgroundColorAnimator.setDuration(360L);
            this.mBackgroundColorAnimator.setInterpolator(Interpolators.LINEAR);
            this.mBackgroundColorAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.6
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    ActivatableNotificationView.this.mBackgroundColorAnimator = null;
                }
            });
            this.mBackgroundColorAnimator.start();
        }
    }

    protected void setBackgroundTintColor(int i) {
        if (i != this.mCurrentBackgroundTint) {
            this.mCurrentBackgroundTint = i;
            if (i == this.mNormalColor) {
                i = 0;
            }
            this.mBackgroundDimmed.setTint(i);
            this.mBackgroundNormal.setTint(i);
        }
    }

    private void fadeDimmedBackground() {
        this.mBackgroundDimmed.animate().cancel();
        this.mBackgroundNormal.animate().cancel();
        if (this.mActivated) {
            updateBackground();
            return;
        }
        if (!shouldHideBackground()) {
            if (this.mDimmed) {
                this.mBackgroundDimmed.setVisibility(0);
            } else {
                this.mBackgroundNormal.setVisibility(0);
            }
        }
        float fFloatValue = this.mDimmed ? 1.0f : 0.0f;
        float f = this.mDimmed ? 0.0f : 1.0f;
        int currentPlayTime = 220;
        ObjectAnimator objectAnimator = this.mBackgroundAnimator;
        if (objectAnimator != null) {
            fFloatValue = ((Float) objectAnimator.getAnimatedValue()).floatValue();
            currentPlayTime = (int) this.mBackgroundAnimator.getCurrentPlayTime();
            this.mBackgroundAnimator.removeAllListeners();
            this.mBackgroundAnimator.cancel();
            if (currentPlayTime <= 0) {
                updateBackground();
                return;
            }
        }
        this.mBackgroundNormal.setAlpha(fFloatValue);
        this.mBackgroundAnimator = ObjectAnimator.ofFloat(this.mBackgroundNormal, (Property<NotificationBackgroundView, Float>) View.ALPHA, fFloatValue, f);
        this.mBackgroundAnimator.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        this.mBackgroundAnimator.setDuration(currentPlayTime);
        this.mBackgroundAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.7
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ActivatableNotificationView.this.updateBackground();
                ActivatableNotificationView.this.mBackgroundAnimator = null;
                ActivatableNotificationView.this.mDimmedBackgroundFadeInAmount = -1.0f;
            }
        });
        this.mBackgroundAnimator.addUpdateListener(this.mBackgroundVisibilityUpdater);
        this.mBackgroundAnimator.start();
    }

    protected void updateBackgroundAlpha(float f) {
        if (!isChildInGroup() || !this.mDimmed) {
            f = 1.0f;
        }
        this.mBgAlpha = f;
        float f2 = this.mDimmedBackgroundFadeInAmount;
        if (f2 != -1.0f) {
            this.mBgAlpha *= f2;
        }
        this.mBackgroundDimmed.setAlpha(this.mBgAlpha);
    }

    protected void resetBackgroundAlpha() {
        updateBackgroundAlpha(0.0f);
    }

    protected void updateBackground() {
        cancelFadeAnimations();
        if (shouldHideBackground()) {
            this.mBackgroundDimmed.setVisibility(4);
            this.mBackgroundNormal.setVisibility(this.mActivated ? 0 : 4);
        } else if (this.mDimmed) {
            boolean z = isGroupExpansionChanging() && isChildInGroup();
            this.mBackgroundDimmed.setVisibility(z ? 4 : 0);
            this.mBackgroundNormal.setVisibility((this.mActivated || z) ? 0 : 4);
        } else {
            this.mBackgroundDimmed.setVisibility(4);
            this.mBackgroundNormal.setVisibility(0);
            this.mBackgroundNormal.setAlpha(1.0f);
            removeCallbacks(this.mTapTimeoutRunnable);
            makeInactive(false);
        }
        setNormalBackgroundVisibilityAmount(this.mBackgroundNormal.getVisibility() != 0 ? 0.0f : 1.0f);
    }

    protected void updateBackgroundClipping() {
        this.mBackgroundNormal.setBottomAmountClips(!isChildInGroup());
        this.mBackgroundDimmed.setBottomAmountClips(!isChildInGroup());
    }

    protected void cancelFadeAnimations() {
        ObjectAnimator objectAnimator = this.mBackgroundAnimator;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        this.mBackgroundDimmed.animate().cancel();
        this.mBackgroundNormal.animate().cancel();
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView, android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        setPivotX(getWidth() / 2);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView, com.android.systemui.statusbar.notification.row.ExpandableView
    public void setActualHeight(int i, boolean z) {
        super.setActualHeight(i, z);
        setPivotY(i / 2);
        this.mBackgroundNormal.setActualHeight(i);
        this.mBackgroundDimmed.setActualHeight(i);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView, com.android.systemui.statusbar.notification.row.ExpandableView
    public void setClipTopAmount(int i) {
        super.setClipTopAmount(i);
        this.mBackgroundNormal.setClipTopAmount(i);
        this.mBackgroundDimmed.setClipTopAmount(i);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView, com.android.systemui.statusbar.notification.row.ExpandableView
    public void setClipBottomAmount(int i) {
        super.setClipBottomAmount(i);
        this.mBackgroundNormal.setClipBottomAmount(i);
        this.mBackgroundDimmed.setClipBottomAmount(i);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public long performRemoveAnimation(long j, long j2, float f, boolean z, float f2, Runnable runnable, AnimatorListenerAdapter animatorListenerAdapter) {
        enableAppearDrawing(true);
        this.mIsHeadsUpAnimation = z;
        this.mHeadsUpLocation = f2;
        if (this.mDrawingAppearAnimation) {
            startAppearAnimation(false, f, j2, j, runnable, animatorListenerAdapter);
            return 0L;
        }
        if (runnable == null) {
            return 0L;
        }
        runnable.run();
        return 0L;
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public void performAddAnimation(long j, long j2, boolean z) {
        enableAppearDrawing(true);
        this.mIsHeadsUpAnimation = z;
        this.mHeadsUpLocation = this.mHeadsUpAddStartLocation;
        if (this.mDrawingAppearAnimation) {
            startAppearAnimation(true, z ? 0.0f : -1.0f, j, j2, null, null);
        }
    }

    private void startAppearAnimation(final boolean z, float f, long j, long j2, final Runnable runnable, AnimatorListenerAdapter animatorListenerAdapter) {
        cancelAppearAnimation();
        this.mAnimationTranslationY = f * getActualHeight();
        float f2 = 1.0f;
        if (this.mAppearAnimationFraction == -1.0f) {
            if (z) {
                this.mAppearAnimationFraction = 0.0f;
                this.mAppearAnimationTranslation = this.mAnimationTranslationY;
            } else {
                this.mAppearAnimationFraction = 1.0f;
                this.mAppearAnimationTranslation = 0.0f;
            }
        }
        this.mIsAppearing = z;
        if (z) {
            this.mCurrentAppearInterpolator = this.mSlowOutFastInInterpolator;
            this.mCurrentAlphaInterpolator = Interpolators.LINEAR_OUT_SLOW_IN;
        } else {
            this.mCurrentAppearInterpolator = Interpolators.FAST_OUT_SLOW_IN;
            this.mCurrentAlphaInterpolator = this.mSlowOutLinearInInterpolator;
            f2 = 0.0f;
        }
        this.mAppearAnimator = ValueAnimator.ofFloat(this.mAppearAnimationFraction, f2);
        this.mAppearAnimator.setInterpolator(Interpolators.LINEAR);
        this.mAppearAnimator.setDuration((long) (j2 * Math.abs(this.mAppearAnimationFraction - f2)));
        this.mAppearAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.8
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ActivatableNotificationView.this.mAppearAnimationFraction = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                ActivatableNotificationView.this.updateAppearAnimationAlpha();
                ActivatableNotificationView.this.updateAppearRect();
                ActivatableNotificationView.this.invalidate();
            }
        });
        if (animatorListenerAdapter != null) {
            this.mAppearAnimator.addListener(animatorListenerAdapter);
        }
        if (j > 0) {
            updateAppearAnimationAlpha();
            updateAppearRect();
            this.mAppearAnimator.setStartDelay(j);
        }
        this.mAppearAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.notification.row.ActivatableNotificationView.9
            private boolean mWasCancelled;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                Runnable runnable2 = runnable;
                if (runnable2 != null) {
                    runnable2.run();
                }
                if (this.mWasCancelled) {
                    return;
                }
                ActivatableNotificationView.this.enableAppearDrawing(false);
                ActivatableNotificationView.this.onAppearAnimationFinished(z);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                ActivatableNotificationView activatableNotificationView = ActivatableNotificationView.this;
                if (activatableNotificationView instanceof ExpandableNotificationRow) {
                    AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
                    NotificationEntry entry = ((ExpandableNotificationRow) activatableNotificationView).getEntry();
                    if (aonHelper != null && entry != null && ActivatableNotificationView.this.mStateController.getState() == 0 && !SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState() && aonHelper.isNotificationAonEnable(entry.notification.getPackageName(), entry.notification.getUserId())) {
                        aonHelper.openCamera();
                    }
                }
                this.mWasCancelled = false;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                this.mWasCancelled = true;
            }
        });
        this.mAppearAnimator.start();
    }

    private void cancelAppearAnimation() {
        ValueAnimator valueAnimator = this.mAppearAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.mAppearAnimator = null;
        }
    }

    public void cancelAppearDrawing() {
        cancelAppearAnimation();
        enableAppearDrawing(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAppearRect() {
        float width;
        float width2;
        float f;
        float f2;
        float f3 = 1.0f - this.mAppearAnimationFraction;
        float interpolation = this.mCurrentAppearInterpolator.getInterpolation(f3) * this.mAnimationTranslationY;
        this.mAppearAnimationTranslation = interpolation;
        float f4 = f3 - 0.0f;
        float interpolation2 = 1.0f - this.mCurrentAppearInterpolator.getInterpolation(Math.min(1.0f, Math.max(0.0f, f4 / 0.8f)));
        float fLerp = MathUtils.lerp((!this.mIsHeadsUpAnimation || this.mIsAppearing) ? HORIZONTAL_COLLAPSED_REST_PARTIAL : 0.0f, 1.0f, interpolation2) * getWidth();
        if (this.mIsHeadsUpAnimation) {
            width = MathUtils.lerp(this.mHeadsUpLocation, 0.0f, interpolation2);
            width2 = fLerp + width;
        } else {
            width = (getWidth() * 0.5f) - (fLerp / 2.0f);
            width2 = getWidth() - width;
        }
        float interpolation3 = this.mCurrentAppearInterpolator.getInterpolation(Math.max(0.0f, f4 / 1.0f));
        int actualHeight = getActualHeight();
        float f5 = this.mAnimationTranslationY;
        if (f5 > 0.0f) {
            f = (actualHeight - ((f5 * interpolation3) * 0.1f)) - interpolation;
            f2 = interpolation3 * f;
        } else {
            float f6 = actualHeight;
            float f7 = (((f5 + f6) * interpolation3) * 0.1f) - interpolation;
            f = (f6 * (1.0f - interpolation3)) + (interpolation3 * f7);
            f2 = f7;
        }
        this.mAppearAnimationRect.set(width, f2, width2, f);
        float f8 = this.mAppearAnimationTranslation;
        setOutlineRect(width, f2 + f8, width2, f + f8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAppearAnimationAlpha() {
        setContentAlpha(this.mCurrentAlphaInterpolator.getInterpolation(Math.min(1.0f, this.mAppearAnimationFraction / 1.0f)));
    }

    private void setContentAlpha(float f) {
        View contentView = getContentView();
        if (contentView.hasOverlappingRendering()) {
            int i = (f == 0.0f || f == 1.0f) ? 0 : 2;
            if (contentView.getLayerType() != i) {
                contentView.setLayerType(i, null);
            }
        }
        contentView.setAlpha(f);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView
    protected void applyRoundness() {
        super.applyRoundness();
        applyBackgroundRoundness(getCurrentBackgroundRadiusTop(), getCurrentBackgroundRadiusBottom());
    }

    protected void applyBackgroundRoundness(float f, float f2) {
        this.mBackgroundDimmed.setRoundness(f, f2);
        this.mBackgroundNormal.setRoundness(f, f2);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView
    protected void setBackgroundTop(int i) {
        this.mBackgroundDimmed.setBackgroundTop(i);
        this.mBackgroundNormal.setBackgroundTop(i);
    }

    public int calculateBgColor() {
        return calculateBgColor(true, true);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableOutlineView
    protected boolean childNeedsClipping(View view) {
        if ((view instanceof NotificationBackgroundView) && isClippingNeeded()) {
            return true;
        }
        return super.childNeedsClipping(view);
    }

    private int calculateBgColor(boolean z, boolean z2) {
        int i;
        if (!z2 || this.mOverrideTint == 0) {
            return (!z || (i = this.mBgTint) == 0) ? this.mNormalColor : i;
        }
        return NotificationUtils.interpolateColors(calculateBgColor(z, false), this.mOverrideTint, this.mOverrideAmount);
    }

    protected int getRippleColor() {
        if (this.mBgTint != 0) {
            return this.mTintedRippleColor;
        }
        return this.mNormalRippleColor;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableAppearDrawing(boolean z) {
        if (z != this.mDrawingAppearAnimation) {
            this.mDrawingAppearAnimation = z;
            if (!z) {
                setContentAlpha(1.0f);
                this.mAppearAnimationFraction = -1.0f;
                setOutlineRect(null);
            }
            invalidate();
        }
    }

    public boolean isDrawingAppearAnimation() {
        return this.mDrawingAppearAnimation;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        if (this.mDrawingAppearAnimation) {
            canvas.save();
            canvas.translate(0.0f, this.mAppearAnimationTranslation);
        }
        super.dispatchDraw(canvas);
        if (this.mDrawingAppearAnimation) {
            canvas.restore();
        }
    }

    public void setOnActivatedListener(OnActivatedListener onActivatedListener) {
        this.mOnActivatedListener = onActivatedListener;
    }

    public boolean hasSameBgColor(ActivatableNotificationView activatableNotificationView) {
        return calculateBgColor() == activatableNotificationView.calculateBgColor();
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public void setFakeShadowIntensity(float f, float f2, int i, int i2) {
        boolean z = this.mShadowHidden;
        this.mShadowHidden = f == 0.0f;
        if (this.mShadowHidden && z) {
            return;
        }
        this.mFakeShadow.setFakeShadowTranslationZ(f * (getTranslationZ() + 0.1f), f2, i, i2);
    }

    public int getBackgroundColorWithoutTint() {
        return calculateBgColor(false, false);
    }

    public int getCurrentBackgroundTint() {
        return this.mCurrentBackgroundTint;
    }

    public boolean isDimmed() {
        return this.mDimmed;
    }
}
