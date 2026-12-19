package com.android.systemui.pip.phone;

import android.animation.AnimationHandler;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.RectEvaluator;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.IActivityTaskManager;
import android.content.Context;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.view.animation.Interpolator;
import com.android.internal.graphics.SfVsyncFrameCallbackProvider;
import com.android.internal.os.SomeArgs;
import com.android.internal.policy.PipSnapAlgorithm;
import com.android.systemui.Interpolators;
import com.android.systemui.shared.system.WindowManagerWrapper;
import com.android.systemui.statusbar.FlingAnimationUtils;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class PipMotionHelper implements Handler.Callback, PipAppOpsListener.Callback {
    private static final boolean DEBUG = false;
    private static final int DEFAULT_MOVE_STACK_DURATION = 225;
    private static final float DISMISS_OFFSCREEN_FRACTION = 0.3f;
    private static final int DRAG_TO_DISMISS_STACK_DURATION = 175;
    private static final int DRAG_TO_TARGET_DISMISS_STACK_DURATION = 375;
    private static final int EXPAND_STACK_TO_FULLSCREEN_DURATION = 300;
    private static final int EXPAND_STACK_TO_MENU_DURATION = 250;
    private static final float MINIMIZE_OFFSCREEN_FRACTION = 0.3f;
    private static final int MINIMIZE_STACK_MAX_DURATION = 200;
    private static final int MSG_OFFSET_ANIMATE = 3;
    private static final int MSG_RESIZE_ANIMATE = 2;
    private static final int MSG_RESIZE_IMMEDIATE = 1;
    private static final RectEvaluator RECT_EVALUATOR = new RectEvaluator(new Rect());
    private static final int SHIFT_DURATION = 300;
    private static final int SHRINK_STACK_FROM_MENU_DURATION = 250;
    private static final int SNAP_STACK_DURATION = 225;
    private static final String TAG = "PipMotionHelper";
    private IActivityManager mActivityManager;
    private IActivityTaskManager mActivityTaskManager;
    private Context mContext;
    private FlingAnimationUtils mFlingAnimationUtils;
    private PipMenuActivityController mMenuController;
    private PipSnapAlgorithm mSnapAlgorithm;
    private final Rect mBounds = new Rect();
    private final Rect mStableInsets = new Rect();
    private ValueAnimator mBoundsAnimator = null;
    private Handler mHandler = new Handler(ForegroundThread.get().getLooper(), this);
    private AnimationHandler mAnimationHandler = new AnimationHandler();

    public PipMotionHelper(Context context, IActivityManager iActivityManager, IActivityTaskManager iActivityTaskManager, PipMenuActivityController pipMenuActivityController, PipSnapAlgorithm pipSnapAlgorithm, FlingAnimationUtils flingAnimationUtils) {
        this.mContext = context;
        this.mActivityManager = iActivityManager;
        this.mActivityTaskManager = iActivityTaskManager;
        this.mMenuController = pipMenuActivityController;
        this.mSnapAlgorithm = pipSnapAlgorithm;
        this.mFlingAnimationUtils = flingAnimationUtils;
        this.mAnimationHandler.setProvider(new SfVsyncFrameCallbackProvider());
        onConfigurationChanged();
    }

    void onConfigurationChanged() {
        this.mSnapAlgorithm.onConfigurationChanged();
        WindowManagerWrapper.getInstance().getStableInsets(this.mStableInsets);
    }

    void synchronizePinnedStackBounds() {
        cancelAnimations();
        try {
            ActivityManager.StackInfo stackInfo = this.mActivityTaskManager.getStackInfo(2, 0);
            if (stackInfo != null) {
                this.mBounds.set(stackInfo.bounds);
            }
        } catch (RemoteException unused) {
            Log.w(TAG, "Failed to get pinned stack bounds");
        }
    }

    void movePip(Rect rect) {
        cancelAnimations();
        resizePipUnchecked(rect);
        this.mBounds.set(rect);
    }

    void expandPip() {
        expandPip(false);
    }

    void expandPip(final boolean z) {
        cancelAnimations();
        this.mMenuController.hideMenuWithoutResize();
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMotionHelper$sKxCzHQTJVfrtc--kVVtTIgcND4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$expandPip$0$PipMotionHelper(z);
            }
        });
    }

    public /* synthetic */ void lambda$expandPip$0$PipMotionHelper(boolean z) {
        try {
            this.mActivityTaskManager.dismissPip(!z, 300);
        } catch (RemoteException e) {
            Log.e(TAG, "Error expanding PiP activity", e);
        }
    }

    @Override // com.android.systemui.pip.phone.PipAppOpsListener.Callback
    public void dismissPip() {
        cancelAnimations();
        this.mMenuController.hideMenuWithoutResize();
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMotionHelper$ExBmB11pCWcEFXztVKlantVNH0o
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$dismissPip$1$PipMotionHelper();
            }
        });
    }

    public /* synthetic */ void lambda$dismissPip$1$PipMotionHelper() {
        try {
            this.mActivityTaskManager.removeStacksInWindowingModes(new int[]{2});
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to remove PiP", e);
        }
    }

    Rect getBounds() {
        return this.mBounds;
    }

    Rect getClosestMinimizedBounds(Rect rect, Rect rect2) {
        Point point = new Point();
        this.mContext.getDisplay().getRealSize(point);
        Rect rectFindClosestSnapBounds = this.mSnapAlgorithm.findClosestSnapBounds(rect2, rect);
        this.mSnapAlgorithm.applyMinimizedOffset(rectFindClosestSnapBounds, rect2, point, this.mStableInsets);
        return rectFindClosestSnapBounds;
    }

    boolean shouldMinimizePip() {
        Point point = new Point();
        this.mContext.getDisplay().getRealSize(point);
        if (this.mBounds.left < 0) {
            return ((float) (-this.mBounds.left)) / ((float) this.mBounds.width()) >= 0.3f;
        }
        return this.mBounds.right > point.x && ((float) (this.mBounds.right - point.x)) / ((float) this.mBounds.width()) >= 0.3f;
    }

    boolean shouldDismissPip() {
        Point point = new Point();
        this.mContext.getDisplay().getRealSize(point);
        int i = point.y - this.mStableInsets.bottom;
        return this.mBounds.bottom > i && ((float) (this.mBounds.bottom - i)) / ((float) this.mBounds.height()) >= 0.3f;
    }

    Rect flingToMinimizedState(float f, Rect rect, Point point) {
        cancelAnimations();
        Rect rectFindClosestSnapBounds = this.mSnapAlgorithm.findClosestSnapBounds(new Rect(this.mBounds.left, rect.top, this.mBounds.left, rect.bottom), this.mBounds, 0.0f, f, point);
        if (!this.mBounds.equals(rectFindClosestSnapBounds)) {
            this.mBoundsAnimator = createAnimationToBounds(this.mBounds, rectFindClosestSnapBounds, 0, Interpolators.FAST_OUT_SLOW_IN);
            this.mFlingAnimationUtils.apply(this.mBoundsAnimator, 0.0f, distanceBetweenRectOffsets(this.mBounds, rectFindClosestSnapBounds), f);
            this.mBoundsAnimator.start();
        }
        return rectFindClosestSnapBounds;
    }

    Rect animateToClosestMinimizedState(Rect rect, ValueAnimator.AnimatorUpdateListener animatorUpdateListener) {
        cancelAnimations();
        Rect closestMinimizedBounds = getClosestMinimizedBounds(this.mBounds, rect);
        if (!this.mBounds.equals(closestMinimizedBounds)) {
            this.mBoundsAnimator = createAnimationToBounds(this.mBounds, closestMinimizedBounds, 200, Interpolators.LINEAR_OUT_SLOW_IN);
            if (animatorUpdateListener != null) {
                this.mBoundsAnimator.addUpdateListener(animatorUpdateListener);
            }
            this.mBoundsAnimator.start();
        }
        return closestMinimizedBounds;
    }

    Rect flingToSnapTarget(float f, float f2, float f3, Rect rect, ValueAnimator.AnimatorUpdateListener animatorUpdateListener, Animator.AnimatorListener animatorListener, Point point) {
        cancelAnimations();
        Rect rectFindClosestSnapBounds = this.mSnapAlgorithm.findClosestSnapBounds(rect, this.mBounds, f2, f3, point);
        if (!this.mBounds.equals(rectFindClosestSnapBounds)) {
            this.mBoundsAnimator = createAnimationToBounds(this.mBounds, rectFindClosestSnapBounds, 0, Interpolators.FAST_OUT_SLOW_IN);
            this.mFlingAnimationUtils.apply(this.mBoundsAnimator, 0.0f, distanceBetweenRectOffsets(this.mBounds, rectFindClosestSnapBounds), f);
            if (animatorUpdateListener != null) {
                this.mBoundsAnimator.addUpdateListener(animatorUpdateListener);
            }
            if (animatorListener != null) {
                this.mBoundsAnimator.addListener(animatorListener);
            }
            this.mBoundsAnimator.start();
        }
        return rectFindClosestSnapBounds;
    }

    Rect animateToClosestSnapTarget(Rect rect, ValueAnimator.AnimatorUpdateListener animatorUpdateListener, Animator.AnimatorListener animatorListener) {
        cancelAnimations();
        Rect rectFindClosestSnapBounds = this.mSnapAlgorithm.findClosestSnapBounds(rect, this.mBounds);
        if (!this.mBounds.equals(rectFindClosestSnapBounds)) {
            this.mBoundsAnimator = createAnimationToBounds(this.mBounds, rectFindClosestSnapBounds, 225, Interpolators.FAST_OUT_SLOW_IN);
            if (animatorUpdateListener != null) {
                this.mBoundsAnimator.addUpdateListener(animatorUpdateListener);
            }
            if (animatorListener != null) {
                this.mBoundsAnimator.addListener(animatorListener);
            }
            this.mBoundsAnimator.start();
        }
        return rectFindClosestSnapBounds;
    }

    float animateToExpandedState(Rect rect, Rect rect2, Rect rect3) {
        float snapFraction = this.mSnapAlgorithm.getSnapFraction(new Rect(this.mBounds), rect2);
        this.mSnapAlgorithm.applySnapFraction(rect, rect3, snapFraction);
        resizeAndAnimatePipUnchecked(rect, 250);
        return snapFraction;
    }

    void animateToUnexpandedState(Rect rect, float f, Rect rect2, Rect rect3, boolean z, boolean z2) {
        if (f < 0.0f) {
            f = this.mSnapAlgorithm.getSnapFraction(new Rect(this.mBounds), rect3);
        }
        this.mSnapAlgorithm.applySnapFraction(rect, rect2, f);
        if (z) {
            rect = getClosestMinimizedBounds(rect, rect2);
        }
        if (z2) {
            movePip(rect);
        } else {
            resizeAndAnimatePipUnchecked(rect, 250);
        }
    }

    void animateToOffset(Rect rect, int i) {
        cancelAnimations();
        adjustAndAnimatePipOffset(rect, i, 300);
    }

    private void adjustAndAnimatePipOffset(Rect rect, int i, int i2) {
        if (i == 0) {
            return;
        }
        SomeArgs someArgsObtain = SomeArgs.obtain();
        someArgsObtain.arg1 = rect;
        someArgsObtain.argi1 = i;
        someArgsObtain.argi2 = i2;
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(3, someArgsObtain));
    }

    Rect animateDismiss(Rect rect, float f, float f2, ValueAnimator.AnimatorUpdateListener animatorUpdateListener) {
        cancelAnimations();
        float length = PointF.length(f, f2);
        boolean z = length > this.mFlingAnimationUtils.getMinVelocityPxPerSecond();
        Point dismissEndPoint = getDismissEndPoint(rect, f, f2, z);
        Rect rect2 = new Rect(rect);
        rect2.offsetTo(dismissEndPoint.x, dismissEndPoint.y);
        this.mBoundsAnimator = createAnimationToBounds(this.mBounds, rect2, DRAG_TO_DISMISS_STACK_DURATION, Interpolators.FAST_OUT_LINEAR_IN);
        this.mBoundsAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.pip.phone.PipMotionHelper.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                PipMotionHelper.this.dismissPip();
            }
        });
        if (z) {
            this.mFlingAnimationUtils.apply(this.mBoundsAnimator, 0.0f, distanceBetweenRectOffsets(this.mBounds, rect2), length);
        }
        if (animatorUpdateListener != null) {
            this.mBoundsAnimator.addUpdateListener(animatorUpdateListener);
        }
        this.mBoundsAnimator.start();
        return rect2;
    }

    void cancelAnimations() {
        ValueAnimator valueAnimator = this.mBoundsAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.mBoundsAnimator = null;
        }
    }

    private ValueAnimator createAnimationToBounds(Rect rect, Rect rect2, int i, Interpolator interpolator) {
        ValueAnimator valueAnimator = new ValueAnimator() { // from class: com.android.systemui.pip.phone.PipMotionHelper.2
            public AnimationHandler getAnimationHandler() {
                return PipMotionHelper.this.mAnimationHandler;
            }
        };
        valueAnimator.setObjectValues(rect, rect2);
        valueAnimator.setEvaluator(RECT_EVALUATOR);
        valueAnimator.setDuration(i);
        valueAnimator.setInterpolator(interpolator);
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMotionHelper$UijvXdqv_A_f2ZSKr4tqG6uf9mk
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                this.f$0.lambda$createAnimationToBounds$2$PipMotionHelper(valueAnimator2);
            }
        });
        return valueAnimator;
    }

    public /* synthetic */ void lambda$createAnimationToBounds$2$PipMotionHelper(ValueAnimator valueAnimator) {
        resizePipUnchecked((Rect) valueAnimator.getAnimatedValue());
    }

    private void resizePipUnchecked(Rect rect) {
        if (rect.equals(this.mBounds)) {
            return;
        }
        SomeArgs someArgsObtain = SomeArgs.obtain();
        someArgsObtain.arg1 = rect;
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(1, someArgsObtain));
    }

    private void resizeAndAnimatePipUnchecked(Rect rect, int i) {
        if (rect.equals(this.mBounds)) {
            return;
        }
        SomeArgs someArgsObtain = SomeArgs.obtain();
        someArgsObtain.arg1 = rect;
        someArgsObtain.argi1 = i;
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(2, someArgsObtain));
    }

    private Point getDismissEndPoint(Rect rect, float f, float f2, boolean z) {
        Point point = new Point();
        this.mContext.getDisplay().getRealSize(point);
        float fHeight = point.y + (rect.height() * 0.1f);
        if (z && f != 0.0f && f2 != 0.0f) {
            float f3 = f2 / f;
            return new Point((int) ((fHeight - (rect.top - (rect.left * f3))) / f3), (int) fHeight);
        }
        return new Point(rect.left, (int) fHeight);
    }

    public boolean isGestureToDismissArea(Rect rect, float f, float f2, boolean z) {
        Point dismissEndPoint = getDismissEndPoint(rect, f, f2, z);
        dismissEndPoint.x += rect.width() / 2;
        dismissEndPoint.y += rect.height() / 2;
        Point point = new Point();
        this.mContext.getDisplay().getRealSize(point);
        int i = point.x / 3;
        return new Rect(i, point.y - (rect.height() / 2), i * 2, point.y + rect.height()).contains(dismissEndPoint.x, dismissEndPoint.y);
    }

    private float distanceBetweenRectOffsets(Rect rect, Rect rect2) {
        return PointF.length(rect.left - rect2.left, rect.top - rect2.top);
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message message) {
        int i = message.what;
        if (i == 1) {
            Rect rect = (Rect) ((SomeArgs) message.obj).arg1;
            try {
                this.mActivityTaskManager.resizePinnedStack(rect, (Rect) null);
                this.mBounds.set(rect);
            } catch (RemoteException e) {
                Log.e(TAG, "Could not resize pinned stack to bounds: " + rect, e);
            }
            return true;
        }
        if (i == 2) {
            SomeArgs someArgs = (SomeArgs) message.obj;
            Rect rect2 = (Rect) someArgs.arg1;
            int i2 = someArgs.argi1;
            try {
                ActivityManager.StackInfo stackInfo = this.mActivityTaskManager.getStackInfo(2, 0);
                if (stackInfo == null) {
                    return true;
                }
                this.mActivityTaskManager.resizeStack(stackInfo.stackId, rect2, false, true, true, i2);
                this.mBounds.set(rect2);
            } catch (RemoteException e2) {
                Log.e(TAG, "Could not animate resize pinned stack to bounds: " + rect2, e2);
            }
            return true;
        }
        if (i != 3) {
            return false;
        }
        SomeArgs someArgs2 = (SomeArgs) message.obj;
        Rect rect3 = (Rect) someArgs2.arg1;
        int i3 = someArgs2.argi1;
        int i4 = someArgs2.argi2;
        try {
            ActivityManager.StackInfo stackInfo2 = this.mActivityTaskManager.getStackInfo(2, 0);
            if (stackInfo2 == null) {
                return true;
            }
            this.mActivityTaskManager.offsetPinnedStackBounds(stackInfo2.stackId, rect3, 0, i3, i4);
            Rect rect4 = new Rect(rect3);
            rect4.offset(0, i3);
            this.mBounds.set(rect4);
        } catch (RemoteException e3) {
            Log.e(TAG, "Could not animate offset pinned stack with offset: " + i3, e3);
        }
        return true;
    }

    public void dump(PrintWriter printWriter, String str) {
        String str2 = str + "  ";
        printWriter.println(str + TAG);
        printWriter.println(str2 + "mBounds=" + this.mBounds);
        printWriter.println(str2 + "mStableInsets=" + this.mStableInsets);
    }
}
