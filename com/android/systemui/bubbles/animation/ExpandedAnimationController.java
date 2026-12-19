package com.android.systemui.bubbles.animation;

import android.content.res.Resources;
import android.graphics.Point;
import android.graphics.PointF;
import android.view.View;
import android.view.WindowInsets;
import androidx.annotation.Nullable;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import com.android.systemui.R;
import com.google.android.collect.Sets;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class ExpandedAnimationController extends PhysicsAnimationLayout.PhysicsAnimationController {
    private static final float ANIMATE_SCALE_PERCENT = 0.5f;
    private static final int ANIMATE_TRANSLATION_FACTOR = 4;
    private Runnable mAfterCollapse;
    private Runnable mAfterExpand;
    private View mBubbleDraggingOut;
    private float mBubblePaddingPx;
    private float mBubbleSizePx;
    private PointF mCollapsePoint;
    private PointF mCollapseToPoint;
    private Point mDisplaySize;
    private int mExpandedViewPadding;
    private float mPipDismissHeight;
    private float mStackOffsetPx;
    private float mStatusBarHeight;
    private boolean mIndividualBubbleWithinDismissTarget = false;
    private boolean mAnimatingExpand = false;
    private boolean mAnimatingCollapse = false;
    private boolean mSpringingBubbleToTouch = false;
    private boolean mBubbleDraggedOutEnough = false;

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    int getNextAnimationInChain(DynamicAnimation.ViewProperty viewProperty, int i) {
        return -1;
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    float getOffsetForChainedPropertyAnimation(DynamicAnimation.ViewProperty viewProperty) {
        return 0.0f;
    }

    public ExpandedAnimationController(Point point, int i) {
        this.mDisplaySize = point;
        this.mExpandedViewPadding = i;
    }

    public void expandFromStack(Runnable runnable) {
        this.mAnimatingCollapse = false;
        this.mAnimatingExpand = true;
        this.mAfterExpand = runnable;
        startOrUpdateExpandAnimation();
    }

    public void collapseBackToStack(PointF pointF, Runnable runnable) {
        this.mAnimatingExpand = false;
        this.mAnimatingCollapse = true;
        this.mAfterCollapse = runnable;
        this.mCollapsePoint = pointF;
        startOrUpdateCollapseAnimation();
    }

    private void startOrUpdateExpandAnimation() {
        animationsForChildrenFromIndex(0, new PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$_bAKyIb2jwklYUuYKNOzMyBbmlQ
            @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator
            public final void configureAnimationForChildAtIndex(int i, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
                this.f$0.lambda$startOrUpdateExpandAnimation$0$ExpandedAnimationController(i, physicsPropertyAnimator);
            }
        }).startAll(new Runnable() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$-EZFn_NvDV71tFTo7Iiwoss1HYE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startOrUpdateExpandAnimation$1$ExpandedAnimationController();
            }
        });
    }

    public /* synthetic */ void lambda$startOrUpdateExpandAnimation$0$ExpandedAnimationController(int i, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
        physicsPropertyAnimator.position(getBubbleLeft(i), getExpandedY(), new Runnable[0]);
    }

    public /* synthetic */ void lambda$startOrUpdateExpandAnimation$1$ExpandedAnimationController() {
        this.mAnimatingExpand = false;
        Runnable runnable = this.mAfterExpand;
        if (runnable != null) {
            runnable.run();
        }
        this.mAfterExpand = null;
    }

    private void startOrUpdateCollapseAnimation() {
        final float f = this.mLayout.isFirstChildXLeftOfCenter(this.mCollapsePoint.x) ? -1.0f : 1.0f;
        animationsForChildrenFromIndex(0, new PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$ptlDXRKES6qHH1g5Lesavl1BSOo
            @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator
            public final void configureAnimationForChildAtIndex(int i, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
                this.f$0.lambda$startOrUpdateCollapseAnimation$2$ExpandedAnimationController(f, i, physicsPropertyAnimator);
            }
        }).startAll(new Runnable() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$JwqN2wkWyA41gYXti2vwoLMs7Gw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startOrUpdateCollapseAnimation$3$ExpandedAnimationController();
            }
        });
    }

    public /* synthetic */ void lambda$startOrUpdateCollapseAnimation$2$ExpandedAnimationController(float f, int i, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
        physicsPropertyAnimator.position(this.mCollapsePoint.x + (f * i * this.mStackOffsetPx), this.mCollapsePoint.y, new Runnable[0]);
    }

    public /* synthetic */ void lambda$startOrUpdateCollapseAnimation$3$ExpandedAnimationController() {
        this.mAnimatingCollapse = false;
        Runnable runnable = this.mAfterCollapse;
        if (runnable != null) {
            runnable.run();
        }
        this.mAfterCollapse = null;
    }

    public void prepareForBubbleDrag(View view) {
        this.mLayout.cancelAnimationsOnView(view);
        this.mBubbleDraggingOut = view;
        this.mBubbleDraggingOut.setTranslationZ(32767.0f);
    }

    public void dragBubbleOut(View view, float f, float f2) {
        boolean z = true;
        if (this.mSpringingBubbleToTouch) {
            if (this.mLayout.arePropertiesAnimatingOnView(view, DynamicAnimation.TRANSLATION_X, DynamicAnimation.TRANSLATION_Y)) {
                animationForChild(this.mBubbleDraggingOut).translationX(f, new Runnable[0]).translationY(f2, new Runnable[0]).withStiffness(10000.0f).start(new Runnable[0]);
            } else {
                this.mSpringingBubbleToTouch = false;
            }
        }
        if (!this.mSpringingBubbleToTouch && !this.mIndividualBubbleWithinDismissTarget) {
            view.setTranslationX(f);
            view.setTranslationY(f2);
        }
        if (f2 <= getExpandedY() + this.mBubbleSizePx && f2 >= getExpandedY() - this.mBubbleSizePx) {
            z = false;
        }
        if (z != this.mBubbleDraggedOutEnough) {
            updateBubblePositions();
            this.mBubbleDraggedOutEnough = z;
        }
    }

    public void dismissDraggedOutBubble(View view, Runnable runnable) {
        this.mIndividualBubbleWithinDismissTarget = false;
        animationForChild(view).withStiffness(10000.0f).scaleX(1.1f, new Runnable[0]).scaleY(1.1f, new Runnable[0]).alpha(0.0f, runnable).start(new Runnable[0]);
        updateBubblePositions();
    }

    @Nullable
    public View getDraggedOutBubble() {
        return this.mBubbleDraggingOut;
    }

    public void magnetBubbleToDismiss(View view, float f, float f2, float f3, Runnable runnable) {
        this.mIndividualBubbleWithinDismissTarget = true;
        this.mSpringingBubbleToTouch = false;
        animationForChild(view).withStiffness(1500.0f).withDampingRatio(0.75f).withPositionStartVelocities(f, f2).translationX((this.mLayout.getWidth() / 2.0f) - (this.mBubbleSizePx / 2.0f), new Runnable[0]).translationY(f3, runnable).start(new Runnable[0]);
    }

    public void demagnetizeBubbleTo(float f, float f2, float f3, float f4) {
        this.mIndividualBubbleWithinDismissTarget = false;
        this.mSpringingBubbleToTouch = true;
        animationForChild(this.mBubbleDraggingOut).translationX(f, new Runnable[0]).translationY(f2, new Runnable[0]).withPositionStartVelocities(f3, f4).withStiffness(10000.0f).start(new Runnable[0]);
    }

    public void snapBubbleBack(final View view, float f, float f2) {
        int iIndexOfChild = this.mLayout.indexOfChild(view);
        animationForChildAtIndex(iIndexOfChild).position(getBubbleLeft(iIndexOfChild), getExpandedY(), new Runnable[0]).withPositionStartVelocities(f, f2).start(new Runnable() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$N9wvaPtVhtSOeiJ2KFEP39-mzf4
            @Override // java.lang.Runnable
            public final void run() {
                view.setTranslationZ(0.0f);
            }
        });
        updateBubblePositions();
    }

    public void onGestureFinished() {
        this.mBubbleDraggedOutEnough = false;
        this.mBubbleDraggingOut = null;
    }

    public void updateYPosition(Runnable runnable) {
        if (this.mLayout == null) {
            return;
        }
        animationsForChildrenFromIndex(0, new PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$RA0iBFdMEc39RMWMbXuhyZvsHZo
            @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator
            public final void configureAnimationForChildAtIndex(int i, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
                this.f$0.lambda$updateYPosition$5$ExpandedAnimationController(i, physicsPropertyAnimator);
            }
        }).startAll(runnable);
    }

    public /* synthetic */ void lambda$updateYPosition$5$ExpandedAnimationController(int i, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
        physicsPropertyAnimator.translationY(getExpandedY(), new Runnable[0]);
    }

    private void animateStackByBubbleWidthsStartingFrom(final int i, int i2) {
        animationsForChildrenFromIndex(i2, new PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$wS6mPYbsm-czFPLN0u9Fwoek3-A
            @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator
            public final void configureAnimationForChildAtIndex(int i3, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
                this.f$0.lambda$animateStackByBubbleWidthsStartingFrom$6$ExpandedAnimationController(i, i3, physicsPropertyAnimator);
            }
        }).startAll(new Runnable[0]);
    }

    public /* synthetic */ void lambda$animateStackByBubbleWidthsStartingFrom$6$ExpandedAnimationController(int i, int i2, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
        physicsPropertyAnimator.translationX(getXForChildAtIndex(i2 + i), new Runnable[0]);
    }

    public float getExpandedY() {
        if (this.mLayout == null || this.mLayout.getRootWindowInsets() == null) {
            return 0.0f;
        }
        WindowInsets rootWindowInsets = this.mLayout.getRootWindowInsets();
        return this.mBubblePaddingPx + Math.max(this.mStatusBarHeight, rootWindowInsets.getDisplayCutout() != null ? rootWindowInsets.getDisplayCutout().getSafeInsetTop() : 0.0f);
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onActiveControllerForLayout(PhysicsAnimationLayout physicsAnimationLayout) {
        Resources resources = physicsAnimationLayout.getResources();
        this.mStackOffsetPx = resources.getDimensionPixelSize(R.dimen.bubble_stack_offset);
        this.mBubblePaddingPx = resources.getDimensionPixelSize(R.dimen.bubble_padding);
        this.mBubbleSizePx = resources.getDimensionPixelSize(R.dimen.individual_bubble_size);
        this.mStatusBarHeight = resources.getDimensionPixelSize(R.dimen.status_bar_height);
        this.mPipDismissHeight = resources.getDimensionPixelSize(R.dimen.pip_dismiss_gradient_height);
        this.mLayout.setVisibility(0);
        animationsForChildrenFromIndex(0, new PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator() { // from class: com.android.systemui.bubbles.animation.-$$Lambda$ExpandedAnimationController$2WcTtI3gu7zcaAxtSsEqApMIf2s
            @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController.ChildAnimationConfigurator
            public final void configureAnimationForChildAtIndex(int i, PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimator) {
                physicsPropertyAnimator.scaleX(1.0f, new Runnable[0]).scaleY(1.0f, new Runnable[0]).alpha(1.0f, new Runnable[0]);
            }
        }).startAll(new Runnable[0]);
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    Set<DynamicAnimation.ViewProperty> getAnimatedProperties() {
        return Sets.newHashSet(new DynamicAnimation.ViewProperty[]{DynamicAnimation.TRANSLATION_X, DynamicAnimation.TRANSLATION_Y, DynamicAnimation.SCALE_X, DynamicAnimation.SCALE_Y, DynamicAnimation.ALPHA});
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    SpringForce getSpringForce(DynamicAnimation.ViewProperty viewProperty, View view) {
        return new SpringForce().setDampingRatio(0.75f).setStiffness(200.0f);
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onChildAdded(View view, int i) {
        if (this.mAnimatingExpand) {
            startOrUpdateExpandAnimation();
        } else {
            if (this.mAnimatingCollapse) {
                startOrUpdateCollapseAnimation();
                return;
            }
            view.setTranslationX(getXForChildAtIndex(i));
            animationForChild(view).translationY(getExpandedY() - (this.mBubbleSizePx * 4.0f), getExpandedY(), new Runnable[0]).start(new Runnable[0]);
            updateBubblePositions();
        }
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onChildRemoved(View view, int i, Runnable runnable) {
        PhysicsAnimationLayout.PhysicsPropertyAnimator physicsPropertyAnimatorAnimationForChild = animationForChild(view);
        if (view.equals(this.mBubbleDraggingOut)) {
            this.mBubbleDraggingOut = null;
            runnable.run();
        } else {
            physicsPropertyAnimatorAnimationForChild.alpha(0.0f, runnable).withStiffness(10000.0f).withDampingRatio(1.0f).scaleX(1.1f, new Runnable[0]).scaleY(1.1f, new Runnable[0]).start(new Runnable[0]);
        }
        updateBubblePositions();
    }

    @Override // com.android.systemui.bubbles.animation.PhysicsAnimationLayout.PhysicsAnimationController
    void onChildReordered(View view, int i, int i2) {
        updateBubblePositions();
    }

    private void updateBubblePositions() {
        if (this.mAnimatingExpand || this.mAnimatingCollapse) {
            return;
        }
        for (int i = 0; i < this.mLayout.getChildCount(); i++) {
            View childAt = this.mLayout.getChildAt(i);
            if (childAt.equals(this.mBubbleDraggingOut)) {
                return;
            }
            animationForChild(childAt).translationX(getBubbleLeft(i), new Runnable[0]).start(new Runnable[0]);
        }
    }

    private float getXForChildAtIndex(int i) {
        float f = this.mBubblePaddingPx;
        return f + ((this.mBubbleSizePx + f) * i);
    }

    public float getBubbleLeft(int i) {
        return getRowLeft() + (i * (this.mBubbleSizePx + this.mBubblePaddingPx));
    }

    private float getRowLeft() {
        if (this.mLayout == null) {
            return 0.0f;
        }
        int childCount = this.mLayout.getChildCount();
        return (this.mDisplaySize.x / 2) - ((((childCount - 1) * this.mBubblePaddingPx) + (childCount * this.mBubbleSizePx)) / 2.0f);
    }
}
