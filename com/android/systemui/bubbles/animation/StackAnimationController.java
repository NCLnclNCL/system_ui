package com.android.systemui.bubbles.animation;

import android.content.res.Resources;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FlingAnimation;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import com.android.systemui.R;
import com.google.android.collect.Sets;
import java.util.HashMap;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class StackAnimationController extends PhysicsAnimationLayout.PhysicsAnimationController {
    private static final float ANIMATE_IN_STARTING_SCALE = 1.15f;
    private static final int ANIMATE_TRANSLATION_FACTOR = 4;
    private static final float DEFAULT_BOUNCINESS = 0.9f;
    private static final int DEFAULT_STIFFNESS = 12000;
    private static final float ESCAPE_VELOCITY = 750.0f;
    private static final int FLING_FOLLOW_STIFFNESS = 20000;
    private static final float FLING_FRICTION_X = 2.2f;
    private static final float FLING_FRICTION_Y = 2.2f;
    private static final float SPRING_AFTER_FLING_DAMPING_RATIO = 0.85f;
    private static final int SPRING_AFTER_FLING_STIFFNESS = 750;
    private static final String TAG = "Bubbs.StackCtrl";
    private int mBubbleOffscreen;
    private int mBubblePadding;
    private int mIndividualBubbleSize;
    private PointF mRestingStackPosition;
    private float mStackOffset;
    private int mStackStartingVerticalOffset;
    private float mStatusBarHeight;
    private PointF mStackPosition = new PointF(-1.0f, -1.0f);
    private boolean mStackMovedToStartPosition = false;
    private float mImeHeight = 0.0f;
    private float mPreImeY = Float.MIN_VALUE;
    private HashMap<DynamicAnimation.ViewProperty, DynamicAnimation> mStackPositionAnimations = new HashMap<>();
    private boolean mIsMovingFromFlinging = false;
    private boolean mWithinDismissTarget = false;
    private boolean mFirstBubbleSpringingToTouch = false;

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onChildReordered(View view, int i, int i2) {
    }

    public void moveFirstBubbleWithStackFollowing(float f, float f2) {
        this.mPreImeY = Float.MIN_VALUE;
        moveFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_X, f);
        moveFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_Y, f2);
        this.mIsMovingFromFlinging = false;
    }

    public PointF getStackPosition() {
        return this.mStackPosition;
    }

    public boolean isStackOnLeftSide() {
        return this.mLayout != null && isStackPositionSet() && this.mStackPosition.x + ((float) (this.mIndividualBubbleSize / 2)) < ((float) (this.mLayout.getWidth() / 2));
    }

    public void springStack(float f, float f2) {
        springFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_X, new SpringForce().setStiffness(ESCAPE_VELOCITY).setDampingRatio(SPRING_AFTER_FLING_DAMPING_RATIO), 0.0f, f);
        springFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_Y, new SpringForce().setStiffness(ESCAPE_VELOCITY).setDampingRatio(SPRING_AFTER_FLING_DAMPING_RATIO), 0.0f, f2);
    }

    public float flingStackThenSpringToEdge(float f, float f2, float f3) {
        float fMax;
        boolean z = !(((f - ((float) (this.mIndividualBubbleSize / 2))) > ((float) (this.mLayout.getWidth() / 2)) ? 1 : ((f - ((float) (this.mIndividualBubbleSize / 2))) == ((float) (this.mLayout.getWidth() / 2)) ? 0 : -1)) < 0) ? f2 >= -750.0f : f2 >= ESCAPE_VELOCITY;
        RectF allowableStackPositionRegion = getAllowableStackPositionRegion();
        float f4 = z ? allowableStackPositionRegion.left : allowableStackPositionRegion.right;
        float f5 = (f4 - f) * 9.24f;
        if (z) {
            fMax = Math.min(f5, f2);
        } else {
            fMax = Math.max(f5, f2);
        }
        flingThenSpringFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_X, fMax, 2.2f, new SpringForce().setStiffness(ESCAPE_VELOCITY).setDampingRatio(SPRING_AFTER_FLING_DAMPING_RATIO), Float.valueOf(f4));
        flingThenSpringFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_Y, f3, 2.2f, new SpringForce().setStiffness(ESCAPE_VELOCITY).setDampingRatio(SPRING_AFTER_FLING_DAMPING_RATIO), null);
        this.mLayout.setEndActionForMultipleProperties(new Runnable() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$StackAnimationController$r09AdUNi3rdK2kIz3kY9l7SCyu8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$flingStackThenSpringToEdge$0$StackAnimationController();
            }
        }, DynamicAnimation.TRANSLATION_X, DynamicAnimation.TRANSLATION_Y);
        this.mFirstBubbleSpringingToTouch = false;
        this.mIsMovingFromFlinging = true;
        return f4;
    }

    public /* synthetic */ void lambda$flingStackThenSpringToEdge$0$StackAnimationController() {
        this.mRestingStackPosition = new PointF();
        this.mRestingStackPosition.set(this.mStackPosition);
        this.mLayout.removeEndActionForProperty(DynamicAnimation.TRANSLATION_X);
        this.mLayout.removeEndActionForProperty(DynamicAnimation.TRANSLATION_Y);
    }

    public PointF getStackPositionAlongNearestHorizontalEdge() {
        PointF stackPosition = getStackPosition();
        boolean zIsFirstChildXLeftOfCenter = this.mLayout.isFirstChildXLeftOfCenter(stackPosition.x);
        RectF allowableStackPositionRegion = getAllowableStackPositionRegion();
        stackPosition.x = zIsFirstChildXLeftOfCenter ? allowableStackPositionRegion.left : allowableStackPositionRegion.right;
        return stackPosition;
    }

    public void moveStackToSimilarPositionAfterRotation(boolean z, float f) {
        RectF allowableStackPositionRegion = getAllowableStackPositionRegion();
        setStackPosition(new PointF(z ? allowableStackPositionRegion.left : allowableStackPositionRegion.right, ((allowableStackPositionRegion.bottom - allowableStackPositionRegion.top) * f) + allowableStackPositionRegion.top));
    }

    protected void flingThenSpringFirstBubbleWithStackFollowing(final DynamicAnimation.ViewProperty viewProperty, float f, float f2, final SpringForce springForce, final Float f3) {
        Log.d(TAG, String.format("Flinging %s.", PhysicsAnimationLayout.getReadablePropertyName(viewProperty)));
        StackPositionProperty stackPositionProperty = new StackPositionProperty(viewProperty);
        float value = stackPositionProperty.getValue(this);
        RectF allowableStackPositionRegion = getAllowableStackPositionRegion();
        final float f4 = viewProperty.equals(DynamicAnimation.TRANSLATION_X) ? allowableStackPositionRegion.left : allowableStackPositionRegion.top;
        final float f5 = viewProperty.equals(DynamicAnimation.TRANSLATION_X) ? allowableStackPositionRegion.right : allowableStackPositionRegion.bottom;
        FlingAnimation flingAnimation = new FlingAnimation(this, stackPositionProperty);
        flingAnimation.setFriction(f2).setStartVelocity(f).setMinValue(Math.min(value, f4)).setMaxValue(Math.max(value, f5)).addEndListener(new DynamicAnimation.OnAnimationEndListener() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$StackAnimationController$RhB8H-puZAhRpI0Km19AlqvKSuI
            @Override // androidx.dynamicanimation.animation.DynamicAnimation.OnAnimationEndListener
            public final void onAnimationEnd(DynamicAnimation dynamicAnimation, boolean z, float f6, float f7) {
                this.f$0.lambda$flingThenSpringFirstBubbleWithStackFollowing$1$StackAnimationController(viewProperty, springForce, f3, f4, f5, dynamicAnimation, z, f6, f7);
            }
        });
        cancelStackPositionAnimation(viewProperty);
        this.mStackPositionAnimations.put(viewProperty, flingAnimation);
        flingAnimation.start();
    }

    public /* synthetic */ void lambda$flingThenSpringFirstBubbleWithStackFollowing$1$StackAnimationController(DynamicAnimation.ViewProperty viewProperty, SpringForce springForce, Float f, float f2, float f3, DynamicAnimation dynamicAnimation, boolean z, float f4, float f5) {
        float fMax;
        if (z) {
            return;
        }
        if (f != null) {
            fMax = f.floatValue();
        } else {
            fMax = Math.max(f2, Math.min(f3, f4));
        }
        springFirstBubbleWithStackFollowing(viewProperty, springForce, f5, fMax);
    }

    public void cancelStackPositionAnimations() {
        cancelStackPositionAnimation(DynamicAnimation.TRANSLATION_X);
        cancelStackPositionAnimation(DynamicAnimation.TRANSLATION_Y);
        this.mLayout.removeEndActionForProperty(DynamicAnimation.TRANSLATION_X);
        this.mLayout.removeEndActionForProperty(DynamicAnimation.TRANSLATION_Y);
    }

    public void setImeHeight(int i) {
        this.mImeHeight = i;
    }

    /* JADX WARN: Code duplicated, block: B:12:0x0027  */
    public void animateForImeVisibility(boolean z) {
        float f = getAllowableStackPositionRegion().bottom;
        if (!z) {
            f = this.mPreImeY;
            if (f > Float.MIN_VALUE) {
                this.mPreImeY = Float.MIN_VALUE;
            } else {
                f = Float.MIN_VALUE;
            }
        } else if (this.mStackPosition.y <= f || this.mPreImeY != Float.MIN_VALUE) {
            f = Float.MIN_VALUE;
        } else {
            this.mPreImeY = this.mStackPosition.y;
        }
        if (f > Float.MIN_VALUE) {
            springFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_Y, getSpringForce(DynamicAnimation.TRANSLATION_Y, null).setStiffness(200.0f), 0.0f, f);
        }
    }

    public RectF getAllowableStackPositionRegion() {
        WindowInsets rootWindowInsets = this.mLayout.getRootWindowInsets();
        RectF rectF = new RectF();
        if (rootWindowInsets != null) {
            rectF.left = (-this.mBubbleOffscreen) + Math.max(rootWindowInsets.getSystemWindowInsetLeft(), rootWindowInsets.getDisplayCutout() != null ? rootWindowInsets.getDisplayCutout().getSafeInsetLeft() : 0);
            rectF.right = ((this.mLayout.getWidth() - this.mIndividualBubbleSize) + this.mBubbleOffscreen) - Math.max(rootWindowInsets.getSystemWindowInsetRight(), rootWindowInsets.getDisplayCutout() != null ? rootWindowInsets.getDisplayCutout().getSafeInsetRight() : 0);
            rectF.top = this.mBubblePadding + Math.max(this.mStatusBarHeight, rootWindowInsets.getDisplayCutout() != null ? rootWindowInsets.getDisplayCutout().getSafeInsetTop() : 0.0f);
            int height = this.mLayout.getHeight() - this.mIndividualBubbleSize;
            int i = this.mBubblePadding;
            float f = height - i;
            float f2 = this.mImeHeight;
            rectF.bottom = (f - (f2 > Float.MIN_VALUE ? f2 + i : 0.0f)) - Math.max(rootWindowInsets.getSystemWindowInsetBottom(), rootWindowInsets.getDisplayCutout() != null ? rootWindowInsets.getDisplayCutout().getSafeInsetBottom() : 0);
        }
        return rectF;
    }

    public void moveStackFromTouch(float f, float f2) {
        if (this.mFirstBubbleSpringingToTouch) {
            SpringAnimation springAnimation = (SpringAnimation) this.mStackPositionAnimations.get(DynamicAnimation.TRANSLATION_X);
            SpringAnimation springAnimation2 = (SpringAnimation) this.mStackPositionAnimations.get(DynamicAnimation.TRANSLATION_Y);
            if (springAnimation.isRunning() || springAnimation2.isRunning()) {
                springAnimation.animateToFinalPosition(f);
                springAnimation2.animateToFinalPosition(f2);
            } else {
                this.mFirstBubbleSpringingToTouch = false;
            }
        }
        if (this.mFirstBubbleSpringingToTouch || this.mWithinDismissTarget) {
            return;
        }
        moveFirstBubbleWithStackFollowing(f, f2);
    }

    public void demagnetizeFromDismissToPoint(float f, float f2, float f3, float f4) {
        this.mWithinDismissTarget = false;
        this.mFirstBubbleSpringingToTouch = true;
        springFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_X, new SpringForce().setDampingRatio(0.9f).setStiffness(12000.0f), f3, f);
        springFirstBubbleWithStackFollowing(DynamicAnimation.TRANSLATION_Y, new SpringForce().setDampingRatio(0.9f).setStiffness(12000.0f), f4, f2);
    }

    public void magnetToDismiss(float f, float f2, float f3, Runnable runnable) {
        this.mWithinDismissTarget = true;
        this.mFirstBubbleSpringingToTouch = false;
        animationForChildAtIndex(0).translationX((this.mLayout.getWidth() / 2.0f) - (this.mIndividualBubbleSize / 2.0f), new Runnable[0]).translationY(f3, runnable).withPositionStartVelocities(f, f2).withStiffness(1500.0f).withDampingRatio(0.75f).start(new Runnable[0]);
    }

    public void implodeStack(final Runnable runnable) {
        animationForChildAtIndex(0).scaleX(0.5f, new Runnable[0]).scaleY(0.5f, new Runnable[0]).alpha(0.0f, new Runnable[0]).withDampingRatio(1.0f).withStiffness(10000.0f).start(new Runnable() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$StackAnimationController$3xtD_OohF5aBDcaoQpEWOaywnRc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$implodeStack$2$StackAnimationController(runnable);
            }
        });
    }

    public /* synthetic */ void lambda$implodeStack$2$StackAnimationController(Runnable runnable) {
        runnable.run();
        this.mWithinDismissTarget = false;
    }

    protected void springFirstBubbleWithStackFollowing(DynamicAnimation.ViewProperty viewProperty, SpringForce springForce, float f, float f2) {
        if (this.mLayout.getChildCount() == 0) {
            return;
        }
        Log.d(TAG, String.format("Springing %s to final position %f.", PhysicsAnimationLayout.getReadablePropertyName(viewProperty), Float.valueOf(f2)));
        SpringAnimation startVelocity = new SpringAnimation(this, new StackPositionProperty(viewProperty)).setSpring(springForce).setStartVelocity(f);
        cancelStackPositionAnimation(viewProperty);
        this.mStackPositionAnimations.put(viewProperty, startVelocity);
        startVelocity.animateToFinalPosition(f2);
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    Set<DynamicAnimation.ViewProperty> getAnimatedProperties() {
        return Sets.newHashSet(new DynamicAnimation.ViewProperty[]{DynamicAnimation.TRANSLATION_X, DynamicAnimation.TRANSLATION_Y, DynamicAnimation.ALPHA, DynamicAnimation.SCALE_X, DynamicAnimation.SCALE_Y});
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    int getNextAnimationInChain(DynamicAnimation.ViewProperty viewProperty, int i) {
        if (viewProperty.equals(DynamicAnimation.TRANSLATION_X) || viewProperty.equals(DynamicAnimation.TRANSLATION_Y)) {
            return i + 1;
        }
        if (this.mWithinDismissTarget) {
            return i + 1;
        }
        return -1;
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    float getOffsetForChainedPropertyAnimation(DynamicAnimation.ViewProperty viewProperty) {
        if (!viewProperty.equals(DynamicAnimation.TRANSLATION_X) || this.mWithinDismissTarget) {
            return 0.0f;
        }
        return this.mLayout.isFirstChildXLeftOfCenter(this.mStackPosition.x) ? -this.mStackOffset : this.mStackOffset;
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    SpringForce getSpringForce(DynamicAnimation.ViewProperty viewProperty, View view) {
        return new SpringForce().setDampingRatio(0.9f).setStiffness(this.mIsMovingFromFlinging ? 20000.0f : 12000.0f);
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onChildAdded(View view, int i) {
        if (this.mLayout.getChildCount() == 1) {
            moveStackToStartPosition();
        } else if (isStackPositionSet() && this.mLayout.indexOfChild(view) == 0) {
            animateInBubble(view);
        }
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onChildRemoved(View view, int i, Runnable runnable) {
        animationForChild(view).alpha(0.0f, runnable).scaleX(ANIMATE_IN_STARTING_SCALE, new Runnable[0]).scaleY(ANIMATE_IN_STARTING_SCALE, new Runnable[0]).translationX(this.mStackPosition.x - ((-getOffsetForChainedPropertyAnimation(DynamicAnimation.TRANSLATION_X)) * 4.0f), new Runnable[0]).start(new Runnable[0]);
        if (this.mLayout.getChildCount() > 0) {
            animationForChildAtIndex(0).translationX(this.mStackPosition.x, new Runnable[0]).start(new Runnable[0]);
        } else {
            this.mStackPosition = getDefaultStartPosition();
        }
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onActiveControllerForLayout(PhysicsAnimationLayout physicsAnimationLayout) {
        Resources resources = physicsAnimationLayout.getResources();
        this.mStackOffset = resources.getDimensionPixelSize(R.dimen.bubble_stack_offset);
        this.mIndividualBubbleSize = resources.getDimensionPixelSize(R.dimen.individual_bubble_size);
        this.mBubblePadding = resources.getDimensionPixelSize(R.dimen.bubble_padding);
        this.mBubbleOffscreen = resources.getDimensionPixelSize(R.dimen.bubble_stack_offscreen);
        this.mStackStartingVerticalOffset = resources.getDimensionPixelSize(R.dimen.bubble_stack_starting_offset_y);
        this.mStatusBarHeight = resources.getDimensionPixelSize(R.dimen.status_bar_height);
    }

    private void moveStackToStartPosition() {
        this.mLayout.setVisibility(4);
        this.mLayout.post(new Runnable() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$StackAnimationController$XG5dbVvx6CTopXCQV48uovjmoQo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$moveStackToStartPosition$3$StackAnimationController();
            }
        });
    }

    public /* synthetic */ void lambda$moveStackToStartPosition$3$StackAnimationController() {
        PointF defaultStartPosition = this.mRestingStackPosition;
        if (defaultStartPosition == null) {
            defaultStartPosition = getDefaultStartPosition();
        }
        setStackPosition(defaultStartPosition);
        this.mStackMovedToStartPosition = true;
        this.mLayout.setVisibility(0);
        if (this.mLayout.getChildCount() > 0) {
            animateInBubble(this.mLayout.getChildAt(0));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moveFirstBubbleWithStackFollowing(DynamicAnimation.ViewProperty viewProperty, float f) {
        if (viewProperty.equals(DynamicAnimation.TRANSLATION_X)) {
            this.mStackPosition.x = f;
        } else if (viewProperty.equals(DynamicAnimation.TRANSLATION_Y)) {
            this.mStackPosition.y = f;
        }
        if (this.mLayout.getChildCount() > 0) {
            viewProperty.setValue(this.mLayout.getChildAt(0), f);
            if (this.mLayout.getChildCount() > 1) {
                animationForChildAtIndex(1).property(viewProperty, f + getOffsetForChainedPropertyAnimation(viewProperty), new Runnable[0]).start(new Runnable[0]);
            }
        }
    }

    private void setStackPosition(PointF pointF) {
        Log.d(TAG, String.format("Setting position to (%f, %f).", Float.valueOf(pointF.x), Float.valueOf(pointF.y)));
        this.mStackPosition.set(pointF.x, pointF.y);
        if (isActiveController()) {
            this.mLayout.cancelAllAnimations();
            cancelStackPositionAnimations();
            float offsetForChainedPropertyAnimation = getOffsetForChainedPropertyAnimation(DynamicAnimation.TRANSLATION_X);
            float offsetForChainedPropertyAnimation2 = getOffsetForChainedPropertyAnimation(DynamicAnimation.TRANSLATION_Y);
            for (int i = 0; i < this.mLayout.getChildCount(); i++) {
                float f = i;
                this.mLayout.getChildAt(i).setTranslationX(pointF.x + (f * offsetForChainedPropertyAnimation));
                this.mLayout.getChildAt(i).setTranslationY(pointF.y + (f * offsetForChainedPropertyAnimation2));
            }
        }
    }

    private PointF getDefaultStartPosition() {
        return new PointF(getAllowableStackPositionRegion().right, getAllowableStackPositionRegion().top + this.mStackStartingVerticalOffset);
    }

    private boolean isStackPositionSet() {
        return this.mStackMovedToStartPosition;
    }

    private void animateInBubble(View view) {
        if (isActiveController()) {
            view.setTranslationY(this.mStackPosition.y);
            animationForChild(view).scaleX(ANIMATE_IN_STARTING_SCALE, 1.0f, new Runnable[0]).scaleY(ANIMATE_IN_STARTING_SCALE, 1.0f, new Runnable[0]).alpha(0.0f, 1.0f, new Runnable[0]).translationX(this.mStackPosition.x - (getOffsetForChainedPropertyAnimation(DynamicAnimation.TRANSLATION_X) * 4.0f), this.mStackPosition.x, new Runnable[0]).start(new Runnable[0]);
        }
    }

    private void cancelStackPositionAnimation(DynamicAnimation.ViewProperty viewProperty) {
        if (this.mStackPositionAnimations.containsKey(viewProperty)) {
            this.mStackPositionAnimations.get(viewProperty).cancel();
        }
    }

    private class StackPositionProperty extends FloatPropertyCompat<StackAnimationController> {
        private final DynamicAnimation.ViewProperty mProperty;

        private StackPositionProperty(DynamicAnimation.ViewProperty viewProperty) {
            super(viewProperty.toString());
            this.mProperty = viewProperty;
        }

        @Override // androidx.dynamicanimation.animation.FloatPropertyCompat
        public float getValue(StackAnimationController stackAnimationController) {
            if (StackAnimationController.this.mLayout.getChildCount() > 0) {
                return this.mProperty.getValue(StackAnimationController.this.mLayout.getChildAt(0));
            }
            return 0.0f;
        }

        @Override // androidx.dynamicanimation.animation.FloatPropertyCompat
        public void setValue(StackAnimationController stackAnimationController, float f) {
            StackAnimationController.this.moveFirstBubbleWithStackFollowing(this.mProperty, f);
        }
    }
}
