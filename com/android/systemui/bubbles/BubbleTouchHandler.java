package com.android.systemui.bubbles;

import android.content.Context;
import android.graphics.PointF;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import com.android.systemui.Dependency;

/* JADX INFO: loaded from: classes2.dex */
class BubbleTouchHandler implements View.OnTouchListener {
    private static final float DISMISS_FLING_TARGET_WIDTH_PERCENT = 0.5f;
    private static final float INDIVIDUAL_BUBBLE_DISMISS_MIN_VELOCITY = 6000.0f;
    private static final float STACK_DISMISS_MIN_VELOCITY = 4000.0f;
    private static final String TAG = "BubbleTouchHandler";
    private final BubbleData mBubbleData;
    private boolean mInDismissTarget;
    private boolean mMovedEnough;
    private final BubbleStackView mStack;
    private int mTouchSlopSquared;
    private View mTouchedView;
    private VelocityTracker mVelocityTracker;
    private final PointF mTouchDown = new PointF();
    private final PointF mViewPositionOnTouchDown = new PointF();
    private BubbleController mController = (BubbleController) Dependency.get(BubbleController.class);
    private Handler mHandler = new Handler();

    BubbleTouchHandler(BubbleStackView bubbleStackView, BubbleData bubbleData, Context context) {
        int scaledTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.mTouchSlopSquared = scaledTouchSlop * scaledTouchSlop;
        this.mBubbleData = bubbleData;
        this.mStack = bubbleStackView;
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        View view2;
        int actionMasked = motionEvent.getActionMasked();
        if (this.mTouchedView == null) {
            this.mTouchedView = this.mStack.getTargetView(motionEvent);
        }
        if (actionMasked == 4 || (view2 = this.mTouchedView) == null) {
            this.mBubbleData.setExpanded(false);
            resetForNextGesture();
            return false;
        }
        final boolean zEquals = this.mStack.equals(view2);
        boolean zEquals2 = this.mStack.getFlyoutView().equals(this.mTouchedView);
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        float f = (this.mViewPositionOnTouchDown.x + rawX) - this.mTouchDown.x;
        float f2 = (this.mViewPositionOnTouchDown.y + rawY) - this.mTouchDown.y;
        if (actionMasked == 0) {
            trackMovement(motionEvent);
            this.mTouchDown.set(rawX, rawY);
            this.mStack.onGestureStart();
            if (zEquals) {
                this.mViewPositionOnTouchDown.set(this.mStack.getStackPosition());
                this.mStack.onDragStart();
                return true;
            }
            if (zEquals2) {
                this.mStack.onFlyoutDragStart();
                return true;
            }
            this.mViewPositionOnTouchDown.set(this.mTouchedView.getTranslationX(), this.mTouchedView.getTranslationY());
            this.mStack.onBubbleDragStart(this.mTouchedView);
            return true;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                trackMovement(motionEvent);
                float f3 = rawX - this.mTouchDown.x;
                float f4 = rawY - this.mTouchDown.y;
                if ((f3 * f3) + (f4 * f4) > this.mTouchSlopSquared && !this.mMovedEnough) {
                    this.mMovedEnough = true;
                }
                if (this.mMovedEnough) {
                    if (zEquals) {
                        this.mStack.onDragged(f, f2);
                    } else if (zEquals2) {
                        this.mStack.onFlyoutDragged(f3);
                    } else {
                        this.mStack.onBubbleDragged(this.mTouchedView, f, f2);
                    }
                }
                boolean zIsInDismissTarget = this.mStack.isInDismissTarget(motionEvent);
                if (zIsInDismissTarget != this.mInDismissTarget) {
                    this.mInDismissTarget = zIsInDismissTarget;
                    this.mVelocityTracker.computeCurrentVelocity(1000);
                    float xVelocity = this.mVelocityTracker.getXVelocity();
                    float yVelocity = this.mVelocityTracker.getYVelocity();
                    if (!zEquals2) {
                        this.mStack.animateMagnetToDismissTarget(this.mTouchedView, this.mInDismissTarget, f, f2, xVelocity, yVelocity);
                        return true;
                    }
                }
            } else if (actionMasked == 3) {
                resetForNextGesture();
            }
            return true;
        }
        trackMovement(motionEvent);
        this.mVelocityTracker.computeCurrentVelocity(1000);
        float xVelocity2 = this.mVelocityTracker.getXVelocity();
        float yVelocity2 = this.mVelocityTracker.getYVelocity();
        boolean z = !zEquals ? !(this.mInDismissTarget || yVelocity2 > INDIVIDUAL_BUBBLE_DISMISS_MIN_VELOCITY) : !(this.mInDismissTarget || isFastFlingTowardsDismissTarget(rawX, rawY, xVelocity2, yVelocity2));
        if (zEquals2 && this.mMovedEnough) {
            this.mStack.onFlyoutDragFinished(rawX - this.mTouchDown.x, xVelocity2);
        } else if (z) {
            final String key = zEquals ? null : ((BubbleView) this.mTouchedView).getKey();
            this.mStack.magnetToStackIfNeededThenAnimateDismissal(this.mTouchedView, xVelocity2, yVelocity2, new Runnable() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleTouchHandler$CRI1SYVVWTk0CE6JELaYKVCSdCI
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onTouch$0$BubbleTouchHandler(zEquals, key);
                }
            });
        } else if (zEquals2) {
            if (!this.mBubbleData.isExpanded() && !this.mMovedEnough) {
                this.mBubbleData.setExpanded(true);
            }
        } else if (this.mMovedEnough) {
            if (zEquals) {
                this.mStack.onDragFinish(f, f2, xVelocity2, yVelocity2);
            } else {
                this.mStack.onBubbleDragFinish(this.mTouchedView, f, f2, xVelocity2, yVelocity2);
            }
        } else if (this.mTouchedView == this.mStack.getExpandedBubbleView()) {
            this.mBubbleData.setExpanded(false);
        } else if (zEquals || zEquals2) {
            BubbleData bubbleData = this.mBubbleData;
            bubbleData.setExpanded(!bubbleData.isExpanded());
        } else {
            String key2 = ((BubbleView) this.mTouchedView).getKey();
            BubbleData bubbleData2 = this.mBubbleData;
            bubbleData2.setSelectedBubble(bubbleData2.getBubbleWithKey(key2));
        }
        resetForNextGesture();
        return true;
    }

    public /* synthetic */ void lambda$onTouch$0$BubbleTouchHandler(boolean z, String str) {
        if (z) {
            this.mController.dismissStack(1);
        } else {
            this.mController.removeBubble(str, 1);
        }
    }

    private boolean isFastFlingTowardsDismissTarget(float f, float f2, float f3, float f4) {
        if (f4 <= 0.0f) {
            return false;
        }
        if (f3 != 0.0f) {
            float f5 = f4 / f3;
            f = (this.mStack.getHeight() - (f2 - (f * f5))) / f5;
        }
        float width = this.mStack.getWidth() * 0.5f;
        if (f4 <= STACK_DISMISS_MIN_VELOCITY) {
            return false;
        }
        float f6 = width / 2.0f;
        return f > f6 && f < ((float) this.mStack.getWidth()) - f6;
    }

    private void resetForNextGesture() {
        VelocityTracker velocityTracker = this.mVelocityTracker;
        if (velocityTracker != null) {
            velocityTracker.recycle();
            this.mVelocityTracker = null;
        }
        this.mTouchedView = null;
        this.mMovedEnough = false;
        this.mInDismissTarget = false;
        this.mStack.onGestureFinished();
    }

    private void trackMovement(MotionEvent motionEvent) {
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
        this.mVelocityTracker.addMovement(motionEvent);
    }
}
