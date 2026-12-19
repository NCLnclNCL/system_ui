package com.android.systemui.stackdivider;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.Region;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.view.Choreographer;
import android.view.Display;
import android.view.DisplayInfo;
import android.view.MotionEvent;
import android.view.PointerIcon;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import androidx.core.view.PointerIconCompat;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.policy.DividerSnapAlgorithm;
import com.android.internal.policy.DockedDividerUtils;
import com.android.internal.view.SurfaceFlingerVsyncChoreographer;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.shared.system.WindowManagerWrapper;
import com.android.systemui.statusbar.FlingAnimationUtils;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.stackdivider.SplitToggleHelper;
import com.coloros.systemui.stackdivider.util.ColorWindowManagerWrapper;
import com.coloros.systemui.stackdivider.util.StackDividerStatisticUtils;

/* JADX INFO: loaded from: classes2.dex */
public class DividerView extends FrameLayout implements View.OnTouchListener, ViewTreeObserver.OnComputeInternalInsetsListener {
    private static final float ADJUSTED_FOR_IME_SCALE = 0.5f;
    private static final float CLICK_EVENT_THRESHOLD = 10.0f;
    public static final int INVALID_RECENTS_GROW_TARGET = -1;
    private static final int LOG_VALUE_RESIZE_50_50 = 0;
    private static final int LOG_VALUE_RESIZE_DOCKED_LARGER = 2;
    private static final int LOG_VALUE_RESIZE_DOCKED_SMALLER = 1;
    private static final int LOG_VALUE_UNDOCK_MAX_DOCKED = 0;
    private static final int LOG_VALUE_UNDOCK_MAX_OTHER = 1;
    private static final float MINIMIZE_DOCK_SCALE = 0.0f;
    private static final int MINIMIZE_INTERACTION_ANIMATE_DURATION = 480;
    private static final int MSG_RESIZE_STACK = 0;
    private static final int MSG_SET_RESIZING = 1;
    private static final String TAG = "DividerView";
    private static final int TASK_POSITION_SAME = Integer.MAX_VALUE;
    static final long TOUCH_ANIMATION_DURATION = 250;
    static final long TOUCH_RELEASE_ANIMATION_DURATION = 167;
    private boolean mAdjustedForIme;
    private View mBackground;
    private boolean mBackgroundLifted;
    private DividerCallbacks mCallback;
    private ValueAnimator mCurrentAnimator;
    private boolean mCurrentAnimatorCancel;
    private final Display mDefaultDisplay;
    private int mDisplayHeight;
    private int mDisplayRotation;
    private int mDisplayWidth;
    private Divider mDivider;
    private int mDividerInsets;
    private int mDividerSize;
    private int mDividerWindowWidth;
    private int mDockSide;
    private final Rect mDockedInsetRect;
    private final Rect mDockedRect;
    private boolean mDockedStackMinimized;
    private final Rect mDockedTaskRect;
    private boolean mEntranceAnimationRunning;
    private boolean mExitAnimationRunning;
    private int mExitStartPosition;
    private FlingAnimationUtils mFlingAnimationUtils;
    private View mFocusDownWinLightView;
    private View mFocusUpWinLightView;
    private boolean mGrowRecents;
    private DividerHandleView mHandle;
    private final View.AccessibilityDelegate mHandleDelegate;
    private final Handler mHandler;
    private boolean mHomeStackResizable;
    private boolean mIsInMinimizeInteraction;
    private final Rect mLastResizeRect;
    private int mLongPressEntraceAnimDuration;
    private MinimizedDockShadow mMinimizedShadow;
    private DividerSnapAlgorithm mMinimizedSnapAlgorithm;
    private int mMoveDistance;
    private boolean mMoving;
    private final Rect mOtherInsetRect;
    private final Rect mOtherRect;
    private final Rect mOtherTaskRect;
    private boolean mRemoved;
    private final Runnable mResetBackgroundRunnable;
    private final SurfaceFlingerVsyncChoreographer mSfChoreographer;
    private DividerSnapAlgorithm mSnapAlgorithm;
    private DividerSnapAlgorithm.SnapTarget mSnapTargetBeforeMinimized;
    private final Rect mStableInsets;
    private int mStartPosition;
    private int mStartX;
    private int mStartY;
    private DividerState mState;
    private final int[] mTempInt2;
    private final Rect mTmpRect;
    private int mTouchElevation;
    private int mTouchSlop;
    private VelocityTracker mVelocityTracker;
    private DividerWindowManager mWindowManager;
    private final WindowManagerProxy mWindowManagerProxy;
    private static final PathInterpolator SLOWDOWN_INTERPOLATOR = new PathInterpolator(0.5f, 1.0f, 0.5f, 1.0f);
    private static final PathInterpolator DIM_INTERPOLATOR = new PathInterpolator(0.23f, 0.87f, 0.52f, -0.11f);
    private static final Interpolator IME_ADJUST_INTERPOLATOR = new PathInterpolator(0.2f, 0.0f, 0.1f, 1.0f);

    public interface DividerCallbacks {
        void growRecents();

        void onDraggingEnd();

        void onDraggingStart();
    }

    private static boolean dockSideBottomRight(int i) {
        return i == 4 || i == 3;
    }

    private static boolean dockSideTopLeft(int i) {
        return i == 2 || i == 1;
    }

    public DividerView(Context context) {
        this(context, null);
    }

    public DividerView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public DividerView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public DividerView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mTempInt2 = new int[2];
        this.mDockedRect = new Rect();
        this.mDockedTaskRect = new Rect();
        this.mOtherTaskRect = new Rect();
        this.mOtherRect = new Rect();
        this.mDockedInsetRect = new Rect();
        this.mOtherInsetRect = new Rect();
        this.mLastResizeRect = new Rect();
        this.mTmpRect = new Rect();
        this.mWindowManagerProxy = WindowManagerProxy.getInstance();
        this.mStableInsets = new Rect();
        this.mMoveDistance = 0;
        this.mCurrentAnimatorCancel = false;
        this.mHandler = new Handler() { // from class: com.android.systemui.stackdivider.DividerView.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                int i3 = message.what;
                if (i3 == 0) {
                    DividerView.this.resizeStack(message.arg1, message.arg2, (DividerSnapAlgorithm.SnapTarget) message.obj);
                    return;
                }
                if (i3 == 1) {
                    DividerView.this.mWindowManagerProxy.setResizing(message.arg1 == 1);
                } else {
                    super.handleMessage(message);
                }
            }
        };
        this.mHandleDelegate = new View.AccessibilityDelegate() { // from class: com.android.systemui.stackdivider.DividerView.2
            @Override // android.view.View.AccessibilityDelegate
            public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo accessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                DividerSnapAlgorithm snapAlgorithm = DividerView.this.getSnapAlgorithm();
                if (DividerView.this.isHorizontalDivision()) {
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_full, DividerView.this.mContext.getString(R.string.accessibility_action_divider_top_full)));
                    if (snapAlgorithm.isFirstSplitTargetAvailable()) {
                        accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_70, DividerView.this.mContext.getString(R.string.accessibility_action_divider_top_70)));
                    }
                    if (snapAlgorithm.showMiddleSplitTargetForAccessibility()) {
                        accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_50, DividerView.this.mContext.getString(R.string.accessibility_action_divider_top_50)));
                    }
                    if (snapAlgorithm.isLastSplitTargetAvailable()) {
                        accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_30, DividerView.this.mContext.getString(R.string.accessibility_action_divider_top_30)));
                    }
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_rb_full, DividerView.this.mContext.getString(R.string.accessibility_action_divider_bottom_full)));
                    return;
                }
                accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_full, DividerView.this.mContext.getString(R.string.accessibility_action_divider_left_full)));
                if (snapAlgorithm.isFirstSplitTargetAvailable()) {
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_70, DividerView.this.mContext.getString(R.string.accessibility_action_divider_left_70)));
                }
                if (snapAlgorithm.showMiddleSplitTargetForAccessibility()) {
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_50, DividerView.this.mContext.getString(R.string.accessibility_action_divider_left_50)));
                }
                if (snapAlgorithm.isLastSplitTargetAvailable()) {
                    accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_tl_30, DividerView.this.mContext.getString(R.string.accessibility_action_divider_left_30)));
                }
                accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(R.id.action_move_rb_full, DividerView.this.mContext.getString(R.string.accessibility_action_divider_right_full)));
            }

            @Override // android.view.View.AccessibilityDelegate
            public boolean performAccessibilityAction(View view, int i3, Bundle bundle) {
                DividerSnapAlgorithm.SnapTarget dismissStartTarget;
                int currentPosition = DividerView.this.getCurrentPosition();
                if (i3 == R.id.action_move_tl_full) {
                    dismissStartTarget = DividerView.this.mSnapAlgorithm.getDismissEndTarget();
                } else if (i3 == R.id.action_move_tl_70) {
                    dismissStartTarget = DividerView.this.mSnapAlgorithm.getLastSplitTarget();
                } else if (i3 == R.id.action_move_tl_50) {
                    dismissStartTarget = DividerView.this.mSnapAlgorithm.getMiddleTarget();
                } else if (i3 == R.id.action_move_tl_30) {
                    dismissStartTarget = DividerView.this.mSnapAlgorithm.getFirstSplitTarget();
                } else {
                    dismissStartTarget = i3 == R.id.action_move_rb_full ? DividerView.this.mSnapAlgorithm.getDismissStartTarget() : null;
                }
                DividerSnapAlgorithm.SnapTarget snapTarget = dismissStartTarget;
                if (snapTarget != null) {
                    DividerView.this.startDragging(true, false);
                    DividerView.this.stopDragging(currentPosition, snapTarget, DividerView.TOUCH_ANIMATION_DURATION, Interpolators.FAST_OUT_SLOW_IN);
                    return true;
                }
                return super.performAccessibilityAction(view, i3, bundle);
            }
        };
        this.mResetBackgroundRunnable = new Runnable() { // from class: com.android.systemui.stackdivider.DividerView.3
            @Override // java.lang.Runnable
            public void run() {
                DividerView.this.resetBackground();
            }
        };
        this.mSfChoreographer = new SurfaceFlingerVsyncChoreographer(this.mHandler, context.getDisplay(), Choreographer.getInstance());
        this.mDefaultDisplay = ((DisplayManager) this.mContext.getSystemService("display")).getDisplay(0);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mHandle = (DividerHandleView) findViewById(R.id.docked_divider_handle);
        this.mBackground = findViewById(R.id.docked_divider_background);
        this.mMinimizedShadow = (MinimizedDockShadow) findViewById(R.id.minimized_dock_shadow);
        this.mHandle.setOnTouchListener(this);
        this.mDividerWindowWidth = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_docked_stack_divider_thickness);
        this.mDividerInsets = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_docked_stack_divider_insets);
        this.mDividerSize = this.mDividerWindowWidth - (this.mDividerInsets * 2);
        this.mTouchElevation = getResources().getDimensionPixelSize(R.dimen.docked_stack_divider_lift_elevation);
        this.mLongPressEntraceAnimDuration = getResources().getInteger(R.integer.long_press_dock_anim_duration);
        this.mGrowRecents = getResources().getBoolean(R.bool.recents_grow_in_multiwindow);
        this.mTouchSlop = ViewConfiguration.get(this.mContext).getScaledTouchSlop();
        this.mFlingAnimationUtils = new FlingAnimationUtils(getContext(), 0.3f);
        updateDisplayInfo();
        this.mHandle.setPointerIcon(PointerIcon.getSystemIcon(getContext(), getResources().getConfiguration().orientation == 2 ? PointerIconCompat.TYPE_HORIZONTAL_DOUBLE_ARROW : PointerIconCompat.TYPE_VERTICAL_DOUBLE_ARROW));
        getViewTreeObserver().addOnComputeInternalInsetsListener(this);
        this.mHandle.setAccessibilityDelegate(this.mHandleDelegate);
        this.mFocusDownWinLightView = findViewById(R.id.focus_down_win_light);
        this.mFocusUpWinLightView = findViewById(R.id.focus_up_win_light);
        this.mDivider = (Divider) SysUiServiceProvider.getComponent(this.mContext, Divider.class);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!this.mHomeStackResizable || this.mDockSide == -1 || this.mIsInMinimizeInteraction) {
            return;
        }
        saveSnapTargetBeforeMinimized(this.mSnapTargetBeforeMinimized);
    }

    void onDividerRemoved() {
        this.mRemoved = true;
        this.mCallback = null;
        this.mHandler.removeMessages(0);
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        DividerSnapAlgorithm.SnapTarget dismissEndTarget;
        if (this.mStableInsets.left != windowInsets.getStableInsetLeft() || this.mStableInsets.top != windowInsets.getStableInsetTop() || this.mStableInsets.right != windowInsets.getStableInsetRight() || this.mStableInsets.bottom != windowInsets.getStableInsetBottom()) {
            this.mStableInsets.set(windowInsets.getStableInsetLeft(), windowInsets.getStableInsetTop(), windowInsets.getStableInsetRight(), windowInsets.getStableInsetBottom());
            if (this.mSnapAlgorithm != null || this.mMinimizedSnapAlgorithm != null) {
                boolean zIsDismissTargetBeforeMinimized = isDismissTargetBeforeMinimized();
                this.mSnapAlgorithm = null;
                this.mMinimizedSnapAlgorithm = null;
                initializeSnapAlgorithm();
                LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "onApplyWindowInsets: updateSnapTargetBeforeMinimized = " + zIsDismissTargetBeforeMinimized);
                if (zIsDismissTargetBeforeMinimized) {
                    if (this.mDockSide == 3) {
                        dismissEndTarget = this.mMinimizedSnapAlgorithm.getDismissStartTarget();
                    } else {
                        dismissEndTarget = this.mMinimizedSnapAlgorithm.getDismissEndTarget();
                    }
                    saveSnapTargetBeforeMinimized(dismissEndTarget);
                }
            }
        }
        return super.onApplyWindowInsets(windowInsets);
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int right;
        super.onLayout(z, i, i2, i3, i4);
        int i5 = this.mDockSide;
        int top = 0;
        if (i5 == 2) {
            top = this.mBackground.getTop();
            right = 0;
        } else if (i5 == 1) {
            right = this.mBackground.getLeft();
        } else {
            right = i5 == 3 ? this.mBackground.getRight() - this.mMinimizedShadow.getWidth() : 0;
        }
        MinimizedDockShadow minimizedDockShadow = this.mMinimizedShadow;
        minimizedDockShadow.layout(right, top, minimizedDockShadow.getMeasuredWidth() + right, this.mMinimizedShadow.getMeasuredHeight() + top);
        if (z) {
            this.mWindowManagerProxy.setTouchRegion(new Rect(this.mHandle.getLeft(), this.mHandle.getTop(), this.mHandle.getRight(), this.mHandle.getBottom()));
        }
    }

    public void injectDependencies(DividerWindowManager dividerWindowManager, DividerState dividerState, DividerCallbacks dividerCallbacks) {
        this.mWindowManager = dividerWindowManager;
        this.mState = dividerState;
        this.mCallback = dividerCallbacks;
        if (this.mStableInsets.isEmpty()) {
            WindowManagerWrapper.getInstance().getStableInsets(this.mStableInsets);
        }
        if (this.mState.mRatioPositionBeforeMinimized == 0.0f) {
            this.mSnapTargetBeforeMinimized = this.mSnapAlgorithm.getMiddleTarget();
        } else {
            repositionSnapTargetBeforeMinimized();
        }
    }

    public WindowManagerProxy getWindowManagerProxy() {
        return this.mWindowManagerProxy;
    }

    public Rect getNonMinimizedSplitScreenSecondaryBounds() {
        calculateBoundsForPosition(this.mSnapTargetBeforeMinimized.position, DockedDividerUtils.invertDockSide(this.mDockSide), this.mOtherTaskRect);
        this.mOtherTaskRect.bottom -= this.mStableInsets.bottom;
        int i = this.mDockSide;
        if (i == 1) {
            this.mOtherTaskRect.top += this.mStableInsets.top;
            this.mOtherTaskRect.right -= this.mStableInsets.right;
        } else if (i == 3) {
            this.mOtherTaskRect.top += this.mStableInsets.top;
            this.mOtherTaskRect.left += this.mStableInsets.left;
        }
        return this.mOtherTaskRect;
    }

    public boolean startDragging(boolean z, boolean z2) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "startDragging animate=" + z + ", touching=" + z2);
        if (this.mCurrentAnimator != null && z2) {
            this.mCurrentAnimatorCancel = true;
        }
        cancelFlingAnimation();
        if (z2) {
            this.mHandle.setTouching(true, z);
        }
        this.mDockSide = this.mWindowManagerProxy.getDockSide();
        if (this.mDisplayRotation != this.mDefaultDisplay.getRotation()) {
            updateDisplayInfo();
        }
        initializeSnapAlgorithm();
        setResizingDelay(true, false);
        if (z2) {
            this.mWindowManager.setSlippery(false);
            liftBackground();
        }
        DividerCallbacks dividerCallbacks = this.mCallback;
        if (dividerCallbacks != null) {
            dividerCallbacks.onDraggingStart();
        }
        return this.mDockSide != -1;
    }

    public void stopDragging(int i, float f, boolean z, boolean z2) {
        this.mHandle.setTouching(false, true);
        fling(i, f, z, z2);
        this.mWindowManager.setSlippery(true);
        releaseBackground();
    }

    public void stopDragging(int i, DividerSnapAlgorithm.SnapTarget snapTarget, long j, Interpolator interpolator) {
        stopDragging(i, snapTarget, j, 0L, 0L, interpolator);
    }

    public void stopDragging(int i, DividerSnapAlgorithm.SnapTarget snapTarget, long j, Interpolator interpolator, long j2) {
        stopDragging(i, snapTarget, j, 0L, j2, interpolator);
    }

    public void stopDragging(int i, DividerSnapAlgorithm.SnapTarget snapTarget, long j, long j2, long j3, Interpolator interpolator) {
        this.mHandle.setTouching(false, true);
        flingTo(i, snapTarget, j, j2, j3, interpolator);
        this.mWindowManager.setSlippery(true);
        releaseBackground();
    }

    private void stopDragging() {
        this.mHandle.setTouching(false, true);
        this.mWindowManager.setSlippery(true);
        releaseBackground();
    }

    private void updateDockSide() {
        this.mDockSide = this.mWindowManagerProxy.getDockSide();
        this.mMinimizedShadow.setDockSide(this.mDockSide);
    }

    private void initializeSnapAlgorithm() {
        if (this.mSnapAlgorithm == null) {
            this.mSnapAlgorithm = new DividerSnapAlgorithm(getContext().getResources(), this.mDisplayWidth, this.mDisplayHeight, this.mDividerSize, isHorizontalDivision(), this.mStableInsets, this.mDockSide);
            DividerSnapAlgorithm.SnapTarget snapTarget = this.mSnapTargetBeforeMinimized;
            if (snapTarget != null && snapTarget.isMiddleTarget) {
                this.mSnapTargetBeforeMinimized = this.mSnapAlgorithm.getMiddleTarget();
            }
        }
        if (this.mMinimizedSnapAlgorithm == null) {
            this.mMinimizedSnapAlgorithm = new DividerSnapAlgorithm(getContext().getResources(), this.mDisplayWidth, this.mDisplayHeight, this.mDividerSize, isHorizontalDivision(), this.mStableInsets, this.mDockSide, this.mDockedStackMinimized && this.mHomeStackResizable);
        }
    }

    public DividerSnapAlgorithm getSnapAlgorithm() {
        initializeSnapAlgorithm();
        return (this.mDockedStackMinimized && this.mHomeStackResizable) ? this.mMinimizedSnapAlgorithm : this.mSnapAlgorithm;
    }

    public int getCurrentPosition() {
        int i;
        int i2;
        getLocationOnScreen(this.mTempInt2);
        if (isHorizontalDivision()) {
            i = this.mTempInt2[1];
            i2 = this.mDividerInsets;
        } else {
            i = this.mTempInt2[0];
            i2 = this.mDividerInsets;
        }
        return i + i2;
    }

    /* JADX WARN: Code duplicated, block: B:29:0x0099  */
    /* JADX WARN: Code duplicated, block: B:36:0x00cc  */
    /* JADX WARN: Code duplicated, block: B:38:0x00dd  */
    /* JADX WARN: Code duplicated, block: B:39:0x00e4  */
    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int rawX;
        int rawY;
        float xVelocity;
        convertToScreenCoordinates(motionEvent);
        int action = motionEvent.getAction() & 255;
        if (action == 0) {
            this.mVelocityTracker = VelocityTracker.obtain();
            this.mVelocityTracker.addMovement(motionEvent);
            this.mStartX = (int) motionEvent.getX();
            this.mStartY = (int) motionEvent.getY();
            boolean zStartDragging = startDragging(true, true);
            if (!zStartDragging) {
                stopDragging();
            }
            this.mStartPosition = getCurrentPosition();
            this.mMoving = false;
            this.mMoveDistance = 0;
            return zStartDragging;
        }
        if (action == 1) {
            this.mVelocityTracker.addMovement(motionEvent);
            rawX = (int) motionEvent.getRawX();
            rawY = (int) motionEvent.getRawY();
            if (this.mMoveDistance >= CLICK_EVENT_THRESHOLD && !this.mMoving && !this.mCurrentAnimatorCancel) {
                setResizingDelay(false, true);
                this.mWindowManager.setSlippery(true);
                post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$DividerView$noSEpn55ZgRDQUjdVclgISdhIyA
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onTouch$0$DividerView();
                    }
                });
                this.mMoving = false;
            } else {
                this.mVelocityTracker.computeCurrentVelocity(1000);
                int iCalculatePosition = calculatePosition(rawX, rawY);
                if (isHorizontalDivision()) {
                    xVelocity = this.mVelocityTracker.getYVelocity();
                } else {
                    xVelocity = this.mVelocityTracker.getXVelocity();
                }
                stopDragging(iCalculatePosition, xVelocity, false, true);
                this.mMoving = false;
                this.mCurrentAnimatorCancel = false;
            }
        } else if (action == 2) {
            this.mVelocityTracker.addMovement(motionEvent);
            int x = (int) motionEvent.getX();
            int y = (int) motionEvent.getY();
            this.mMoveDistance += Math.abs(x - this.mStartX) + Math.abs(y - this.mStartY);
            boolean z = (isHorizontalDivision() && Math.abs(y - this.mStartY) > this.mTouchSlop) || (!isHorizontalDivision() && Math.abs(x - this.mStartX) > this.mTouchSlop);
            if (!this.mMoving && z) {
                this.mStartX = x;
                this.mStartY = y;
                this.mMoving = true;
                StackDividerStatisticUtils.getmSplitScreenMenuOperationInfo().setDragSplitLineTriggered();
                this.mDivider.hideMenu();
            }
            if (this.mMoving && this.mDockSide != -1) {
                resizeStackDelayed(calculatePosition(x, y), this.mStartPosition, getSnapAlgorithm().calculateSnapTarget(this.mStartPosition, 0.0f, false));
            }
        } else if (action == 3) {
            this.mVelocityTracker.addMovement(motionEvent);
            rawX = (int) motionEvent.getRawX();
            rawY = (int) motionEvent.getRawY();
            if (this.mMoveDistance >= CLICK_EVENT_THRESHOLD) {
                this.mVelocityTracker.computeCurrentVelocity(1000);
                int iCalculatePosition2 = calculatePosition(rawX, rawY);
                if (isHorizontalDivision()) {
                    xVelocity = this.mVelocityTracker.getYVelocity();
                } else {
                    xVelocity = this.mVelocityTracker.getXVelocity();
                }
                stopDragging(iCalculatePosition2, xVelocity, false, true);
                this.mMoving = false;
                this.mCurrentAnimatorCancel = false;
            } else {
                this.mVelocityTracker.computeCurrentVelocity(1000);
                int iCalculatePosition3 = calculatePosition(rawX, rawY);
                if (isHorizontalDivision()) {
                    xVelocity = this.mVelocityTracker.getYVelocity();
                } else {
                    xVelocity = this.mVelocityTracker.getXVelocity();
                }
                stopDragging(iCalculatePosition3, xVelocity, false, true);
                this.mMoving = false;
                this.mCurrentAnimatorCancel = false;
            }
        }
        return true;
    }

    public /* synthetic */ void lambda$onTouch$0$DividerView() {
        this.mDivider.showMenuIfNeed();
    }

    private void logResizeEvent(DividerSnapAlgorithm.SnapTarget snapTarget) {
        if (snapTarget == this.mSnapAlgorithm.getDismissStartTarget()) {
            MetricsLogger.action(this.mContext, 390, dockSideTopLeft(this.mDockSide) ? 1 : 0);
            return;
        }
        if (snapTarget == this.mSnapAlgorithm.getDismissEndTarget()) {
            MetricsLogger.action(this.mContext, 390, dockSideBottomRight(this.mDockSide) ? 1 : 0);
            return;
        }
        if (snapTarget == this.mSnapAlgorithm.getMiddleTarget()) {
            MetricsLogger.action(this.mContext, 389, 0);
            return;
        }
        if (snapTarget == this.mSnapAlgorithm.getFirstSplitTarget()) {
            MetricsLogger.action(this.mContext, 389, dockSideTopLeft(this.mDockSide) ? 1 : 2);
        } else if (snapTarget == this.mSnapAlgorithm.getLastSplitTarget()) {
            MetricsLogger.action(this.mContext, 389, dockSideTopLeft(this.mDockSide) ? 2 : 1);
        }
    }

    private void convertToScreenCoordinates(MotionEvent motionEvent) {
        motionEvent.setLocation(motionEvent.getRawX(), motionEvent.getRawY());
    }

    private void fling(int i, float f, boolean z, boolean z2) {
        DividerSnapAlgorithm snapAlgorithm = getSnapAlgorithm();
        DividerSnapAlgorithm.SnapTarget snapTargetCalculateSnapTarget = snapAlgorithm.calculateSnapTarget(i, f);
        if (z && snapTargetCalculateSnapTarget == snapAlgorithm.getDismissStartTarget()) {
            snapTargetCalculateSnapTarget = snapAlgorithm.getFirstSplitTarget();
        }
        if (z2) {
            logResizeEvent(snapTargetCalculateSnapTarget);
        }
        if (this.mMoving && snapTargetCalculateSnapTarget.flag != 0) {
            SplitToggleHelper.getInstance().setExitType(5);
        }
        if (i == snapTargetCalculateSnapTarget.position) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "position = snapTarget.position = " + i);
            i += -1;
        }
        ValueAnimator flingAnimator = getFlingAnimator(i, snapTargetCalculateSnapTarget, 0L);
        this.mFlingAnimationUtils.apply(flingAnimator, i, snapTargetCalculateSnapTarget.position, f);
        flingAnimator.start();
    }

    private void flingTo(int i, DividerSnapAlgorithm.SnapTarget snapTarget, long j, long j2, long j3, Interpolator interpolator) {
        ValueAnimator flingAnimator = getFlingAnimator(i, snapTarget, j3);
        flingAnimator.setDuration(j);
        flingAnimator.setStartDelay(j2);
        flingAnimator.setInterpolator(interpolator);
        flingAnimator.start();
    }

    private ValueAnimator getFlingAnimator(int i, final DividerSnapAlgorithm.SnapTarget snapTarget, final long j) {
        if (this.mCurrentAnimator != null) {
            cancelFlingAnimation();
            updateDockSide();
        }
        final boolean z = snapTarget.flag == 0;
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(i, snapTarget.position);
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.stackdivider.-$$Lambda$DividerView$x6ptymtmG16alGF-IrKxQCHEKzc
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getFlingAnimator$1$DividerView(z, snapTarget, valueAnimator);
            }
        });
        final Runnable runnable = new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$DividerView$NPsHcaygoxTH6FkU6qBr5AeAsHM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$getFlingAnimator$2$DividerView(snapTarget);
            }
        };
        final Runnable runnable2 = new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$DividerView$5_BHdi8LBiw1lAh_WXGkXKOUAxo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$getFlingAnimator$3$DividerView();
            }
        };
        valueAnimatorOfInt.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.stackdivider.DividerView.4
            private boolean mCancelled;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                DividerView.this.mHandler.removeMessages(0);
                this.mCancelled = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                long surfaceFlingerOffsetMs = j;
                if (surfaceFlingerOffsetMs == 0) {
                    surfaceFlingerOffsetMs = (!this.mCancelled && DividerView.this.mSfChoreographer.getSurfaceFlingerOffsetMs() > 0) ? DividerView.this.mSfChoreographer.getSurfaceFlingerOffsetMs() : 0L;
                }
                if (surfaceFlingerOffsetMs == 0) {
                    if (!this.mCancelled) {
                        runnable2.run();
                    }
                    runnable.run();
                } else {
                    if (!this.mCancelled) {
                        DividerView.this.mHandler.postDelayed(runnable2, surfaceFlingerOffsetMs);
                    }
                    DividerView.this.mHandler.postDelayed(runnable, surfaceFlingerOffsetMs);
                }
            }
        });
        this.mCurrentAnimator = valueAnimatorOfInt;
        return valueAnimatorOfInt;
    }

    public /* synthetic */ void lambda$getFlingAnimator$1$DividerView(boolean z, DividerSnapAlgorithm.SnapTarget snapTarget, ValueAnimator valueAnimator) {
        resizeStackDelayed(((Integer) valueAnimator.getAnimatedValue()).intValue(), (z && valueAnimator.getAnimatedFraction() == 1.0f) ? Integer.MAX_VALUE : snapTarget.taskPosition, snapTarget);
    }

    public /* synthetic */ void lambda$getFlingAnimator$2$DividerView(DividerSnapAlgorithm.SnapTarget snapTarget) {
        commitSnapFlags(snapTarget);
        setResizingDelay(false, false);
        updateDockSide();
        this.mCurrentAnimator = null;
        this.mEntranceAnimationRunning = false;
        this.mExitAnimationRunning = false;
        DividerCallbacks dividerCallbacks = this.mCallback;
        if (dividerCallbacks != null) {
            dividerCallbacks.onDraggingEnd();
        }
        if (!this.mHomeStackResizable || this.mIsInMinimizeInteraction) {
            return;
        }
        if (snapTarget.position < 0) {
            snapTarget = this.mSnapAlgorithm.getMiddleTarget();
        }
        if (snapTarget.position == this.mSnapAlgorithm.getDismissEndTarget().position || snapTarget.position == this.mSnapAlgorithm.getDismissStartTarget().position) {
            return;
        }
        saveSnapTargetBeforeMinimized(snapTarget);
    }

    public /* synthetic */ void lambda$getFlingAnimator$3$DividerView() {
        if (this.mDockedStackMinimized || !this.mIsInMinimizeInteraction) {
            return;
        }
        this.mIsInMinimizeInteraction = false;
    }

    private void cancelFlingAnimation() {
        ValueAnimator valueAnimator = this.mCurrentAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
    }

    private void commitSnapFlags(DividerSnapAlgorithm.SnapTarget snapTarget) {
        int i;
        int i2;
        if (snapTarget.flag == 0) {
            return;
        }
        boolean z = true;
        if (snapTarget.flag != 1 ? !((i = this.mDockSide) == 3 || i == 4) : !((i2 = this.mDockSide) == 1 || i2 == 2)) {
            z = false;
        }
        if (z) {
            this.mWindowManagerProxy.dismissDockedStack();
        } else {
            this.mWindowManagerProxy.maximizeDockedStack();
        }
        this.mWindowManagerProxy.setResizeDimLayer(false, 0, 0.0f);
    }

    private void liftBackground() {
        if (this.mBackgroundLifted) {
            return;
        }
        resetBackground();
        if (isHorizontalDivision()) {
            this.mBackground.animate().scaleY(1.4f);
        } else {
            this.mBackground.animate().scaleX(1.4f);
        }
        this.mBackground.animate().setInterpolator(Interpolators.TOUCH_RESPONSE).setDuration(TOUCH_ANIMATION_DURATION).translationZ(this.mTouchElevation).start();
        this.mHandle.animate().setInterpolator(Interpolators.TOUCH_RESPONSE).setDuration(TOUCH_ANIMATION_DURATION).translationZ(this.mTouchElevation).start();
        this.mBackgroundLifted = true;
    }

    private void releaseBackground() {
        if (this.mBackgroundLifted) {
            this.mBackground.animate().setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setDuration(TOUCH_RELEASE_ANIMATION_DURATION).translationZ(0.0f).scaleX(1.0f).scaleY(1.0f).start();
            this.mHandle.animate().setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setDuration(TOUCH_RELEASE_ANIMATION_DURATION).translationZ(0.0f).start();
            this.mBackgroundLifted = false;
        }
    }

    public void setMinimizedDockStack(boolean z, boolean z2) {
        this.mHomeStackResizable = z2;
        updateDockSide();
        if (!z) {
            resetBackground();
        } else if (!z2) {
            int i = this.mDockSide;
            if (i == 2) {
                this.mBackground.setPivotY(0.0f);
                this.mBackground.setScaleY(0.0f);
            } else if (i == 1 || i == 3) {
                View view = this.mBackground;
                view.setPivotX(this.mDockSide == 1 ? 0.0f : view.getWidth());
                this.mBackground.setScaleX(0.0f);
            }
        }
        this.mMinimizedShadow.setAlpha(z ? 1.0f : 0.0f);
        if (!z2) {
            this.mHandle.setAlpha(z ? 0.0f : 1.0f);
            this.mDockedStackMinimized = z;
        } else if (this.mDockedStackMinimized != z) {
            this.mDockedStackMinimized = z;
            if (this.mDisplayRotation != this.mDefaultDisplay.getRotation()) {
                WindowManagerWrapper.getInstance().getStableInsets(this.mStableInsets);
                repositionSnapTargetBeforeMinimized();
                updateDisplayInfo();
            } else {
                this.mMinimizedSnapAlgorithm = null;
                initializeSnapAlgorithm();
            }
            if (this.mIsInMinimizeInteraction != z || this.mCurrentAnimator != null) {
                cancelFlingAnimation();
                if (z) {
                    requestLayout();
                    this.mIsInMinimizeInteraction = true;
                    resizeStack(this.mMinimizedSnapAlgorithm.getMiddleTarget());
                    this.mDivider.onMinimizedDockStackResizeEnd();
                } else {
                    resizeStack(this.mSnapTargetBeforeMinimized);
                    this.mIsInMinimizeInteraction = false;
                }
            }
        }
        updateFocusWindow(!z);
    }

    public void setMinimizedDockStack(boolean z, long j, boolean z2) {
        int currentPosition;
        this.mHomeStackResizable = z2;
        updateDockSide();
        if (!z2) {
            this.mMinimizedShadow.animate().alpha(z ? 1.0f : 0.0f).setInterpolator(Interpolators.ALPHA_IN).setDuration(j).start();
            this.mHandle.animate().setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setDuration(j).alpha(z ? 0.0f : 1.0f).start();
            int i = this.mDockSide;
            if (i == 2) {
                this.mBackground.setPivotY(0.0f);
                this.mBackground.animate().scaleY(z ? 0.0f : 1.0f);
            } else if (i == 1 || i == 3) {
                View view = this.mBackground;
                view.setPivotX(this.mDockSide == 1 ? 0.0f : view.getWidth());
                this.mBackground.animate().scaleX(z ? 0.0f : 1.0f);
            }
            this.mDockedStackMinimized = z;
        } else if (this.mDockedStackMinimized != z) {
            this.mIsInMinimizeInteraction = true;
            this.mMinimizedSnapAlgorithm = null;
            this.mDockedStackMinimized = z;
            initializeSnapAlgorithm();
            if (z) {
                currentPosition = this.mSnapTargetBeforeMinimized.position;
            } else {
                currentPosition = getCurrentPosition();
            }
            stopDragging(currentPosition, z ? this.mMinimizedSnapAlgorithm.getMiddleTarget() : this.mSnapTargetBeforeMinimized, isMinimizeInteractionAnimating() ? 480L : j, Interpolators.FAST_OUT_SLOW_IN, 0L);
            setAdjustedForIme(false, j);
        }
        if (!z) {
            this.mBackground.animate().withEndAction(this.mResetBackgroundRunnable);
        }
        this.mBackground.animate().setInterpolator(Interpolators.FAST_OUT_SLOW_IN).setDuration(j).start();
        updateFocusWindow(!z);
    }

    public void setAdjustedForIme(boolean z) {
        updateDockSide();
        this.mHandle.setAlpha(z ? 0.0f : 1.0f);
        if (!z) {
            resetBackground();
        } else if (this.mDockSide == 2) {
            this.mBackground.setPivotY(0.0f);
            this.mBackground.setScaleY(0.5f);
        }
        this.mAdjustedForIme = z;
        updateFocusWindow(!z);
    }

    public void setAdjustedForIme(boolean z, long j) {
        updateDockSide();
        this.mHandle.animate().setInterpolator(IME_ADJUST_INTERPOLATOR).setDuration(j).alpha(z ? 0.0f : 1.0f).start();
        if (this.mDockSide == 2) {
            this.mBackground.setPivotY(0.0f);
            this.mBackground.animate().scaleY(z ? 0.5f : 1.0f);
        }
        if (!z) {
            this.mBackground.animate().withEndAction(this.mResetBackgroundRunnable);
        }
        this.mBackground.animate().setInterpolator(IME_ADJUST_INTERPOLATOR).setDuration(j).start();
        this.mAdjustedForIme = z;
        updateFocusWindow(!z);
    }

    private void saveSnapTargetBeforeMinimized(DividerSnapAlgorithm.SnapTarget snapTarget) {
        this.mSnapTargetBeforeMinimized = snapTarget;
        this.mState.mRatioPositionBeforeMinimized = snapTarget.position / (isHorizontalDivision() ? this.mDisplayHeight : this.mDisplayWidth);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetBackground() {
        View view = this.mBackground;
        view.setPivotX(view.getWidth() / 2);
        View view2 = this.mBackground;
        view2.setPivotY(view2.getHeight() / 2);
        this.mBackground.setScaleX(1.0f);
        this.mBackground.setScaleY(1.0f);
        this.mMinimizedShadow.setAlpha(0.0f);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateDisplayInfo();
    }

    public void notifyDockSideChanged(int i) {
        int i2 = this.mDockSide;
        this.mDockSide = i;
        this.mMinimizedShadow.setDockSide(this.mDockSide);
        requestLayout();
        WindowManagerWrapper.getInstance().getStableInsets(this.mStableInsets);
        this.mMinimizedSnapAlgorithm = null;
        initializeSnapAlgorithm();
        if ((i2 == 1 && this.mDockSide == 3) || (i2 == 3 && this.mDockSide == 1)) {
            repositionSnapTargetBeforeMinimized();
        }
        if (this.mHomeStackResizable && this.mDockedStackMinimized) {
            resizeStack(this.mMinimizedSnapAlgorithm.getMiddleTarget());
        }
    }

    private void repositionSnapTargetBeforeMinimized() {
        int i = (int) (this.mState.mRatioPositionBeforeMinimized * (isHorizontalDivision() ? this.mDisplayHeight : this.mDisplayWidth));
        this.mSnapAlgorithm = null;
        initializeSnapAlgorithm();
        this.mSnapTargetBeforeMinimized = this.mSnapAlgorithm.calculateNonDismissingSnapTarget(i);
    }

    private void updateDisplayInfo() {
        this.mDisplayRotation = this.mDefaultDisplay.getRotation();
        DisplayInfo displayInfo = new DisplayInfo();
        this.mDefaultDisplay.getDisplayInfo(displayInfo);
        this.mDisplayWidth = displayInfo.logicalWidth;
        this.mDisplayHeight = displayInfo.logicalHeight;
        this.mSnapAlgorithm = null;
        this.mMinimizedSnapAlgorithm = null;
        initializeSnapAlgorithm();
    }

    private int calculatePosition(int i, int i2) {
        return isHorizontalDivision() ? calculateYPosition(i2) : calculateXPosition(i);
    }

    public boolean isHorizontalDivision() {
        return getResources().getConfiguration().orientation == 1;
    }

    private int calculateXPosition(int i) {
        return (this.mStartPosition + i) - this.mStartX;
    }

    private int calculateYPosition(int i) {
        return (this.mStartPosition + i) - this.mStartY;
    }

    private void alignTopLeft(Rect rect, Rect rect2) {
        rect2.set(rect.left, rect.top, rect.left + rect2.width(), rect.top + rect2.height());
    }

    private void alignBottomRight(Rect rect, Rect rect2) {
        rect2.set(rect.right - rect2.width(), rect.bottom - rect2.height(), rect.right, rect.bottom);
    }

    public void calculateBoundsForPosition(int i, int i2, Rect rect) {
        DockedDividerUtils.calculateBoundsForPosition(i, i2, rect, this.mDisplayWidth, this.mDisplayHeight, this.mDividerSize);
    }

    public void resizeStackDelayed(int i, int i2, DividerSnapAlgorithm.SnapTarget snapTarget) {
        Message messageObtainMessage = this.mHandler.obtainMessage(0, i, i2, snapTarget);
        messageObtainMessage.setAsynchronous(true);
        this.mSfChoreographer.scheduleAtSfVsync(this.mHandler, messageObtainMessage);
    }

    private void resizeStack(DividerSnapAlgorithm.SnapTarget snapTarget) {
        resizeStack(snapTarget.position, snapTarget.position, snapTarget);
    }

    public void resizeStack(int i, int i2, DividerSnapAlgorithm.SnapTarget snapTarget) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "resizeStack position=" + i + ", taskPosition=" + i2 + ", mDockSide=" + this.mDockSide);
        if (this.mRemoved) {
            return;
        }
        calculateBoundsForPosition(i, this.mDockSide, this.mDockedRect);
        if (!this.mDockedRect.equals(this.mLastResizeRect) || this.mEntranceAnimationRunning) {
            if (this.mBackground.getZ() > 0.0f) {
                this.mBackground.invalidate();
            }
            this.mLastResizeRect.set(this.mDockedRect);
            boolean z = true;
            if (this.mHomeStackResizable && this.mIsInMinimizeInteraction) {
                int i3 = this.mSnapAlgorithm.getMiddleTarget().position;
                if ((this.mDockSide == 3 || i >= i3) && (this.mDockSide != 3 || i <= i3)) {
                    z = false;
                }
                calculateBoundsForPosition((isMinimizeInteractionAnimating() && z) ? i3 : this.mSnapTargetBeforeMinimized.position, this.mDockSide, this.mDockedTaskRect);
                if (!isMinimizeInteractionAnimating() || !z) {
                    i3 = this.mSnapTargetBeforeMinimized.position;
                }
                calculateBoundsForPosition(i3, DockedDividerUtils.invertDockSide(this.mDockSide), this.mOtherTaskRect);
                if (isMinimizeInteractionAnimating() && z) {
                    LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "saveSnapTargetBeforeMinimized for resizing stack");
                    saveSnapTargetBeforeMinimized(this.mSnapAlgorithm.getMiddleTarget());
                }
                if (this.mDockSide == 3 && !isMinimizeInteractionAnimating() && i < this.mDockedTaskRect.left) {
                    this.mDockedTaskRect.offset((Math.max(i, this.mStableInsets.left - this.mDividerSize) - this.mDockedTaskRect.left) + this.mDividerSize, 0);
                }
                WindowManagerProxy windowManagerProxy = this.mWindowManagerProxy;
                Rect rect = this.mDockedRect;
                Rect rect2 = this.mDockedTaskRect;
                windowManagerProxy.resizeDockedStack(rect, rect2, rect2, this.mOtherTaskRect, null);
                return;
            }
            if (this.mEntranceAnimationRunning && i2 != Integer.MAX_VALUE) {
                calculateBoundsForPosition(i2, this.mDockSide, this.mDockedTaskRect);
                if (this.mDockSide == 3) {
                    this.mDockedTaskRect.offset((Math.max(i, this.mStableInsets.left - this.mDividerSize) - this.mDockedTaskRect.left) + this.mDividerSize, 0);
                }
                calculateBoundsForPosition(i2, DockedDividerUtils.invertDockSide(this.mDockSide), this.mOtherTaskRect);
                this.mWindowManagerProxy.resizeDockedStack(this.mDockedRect, this.mDockedTaskRect, null, this.mOtherTaskRect, null);
            } else if (this.mExitAnimationRunning && i2 != Integer.MAX_VALUE) {
                calculateBoundsForPosition(i2, this.mDockSide, this.mDockedTaskRect);
                this.mDockedInsetRect.set(this.mDockedTaskRect);
                calculateBoundsForPosition(this.mExitStartPosition, DockedDividerUtils.invertDockSide(this.mDockSide), this.mOtherTaskRect);
                this.mOtherInsetRect.set(this.mOtherTaskRect);
                applyExitAnimationParallax(this.mOtherTaskRect, i);
                if (this.mDockSide == 3) {
                    this.mDockedTaskRect.offset((i - this.mStableInsets.left) + this.mDividerSize, 0);
                }
                this.mWindowManagerProxy.resizeDockedStack(this.mDockedRect, this.mDockedTaskRect, this.mDockedInsetRect, this.mOtherTaskRect, this.mOtherInsetRect);
            } else if (i2 != Integer.MAX_VALUE) {
                calculateBoundsForPosition(i, DockedDividerUtils.invertDockSide(this.mDockSide), this.mOtherRect);
                int iInvertDockSide = DockedDividerUtils.invertDockSide(this.mDockSide);
                int iRestrictDismissingTaskPosition = restrictDismissingTaskPosition(i2, this.mDockSide, snapTarget);
                int iRestrictDismissingTaskPosition2 = restrictDismissingTaskPosition(i2, iInvertDockSide, snapTarget);
                calculateBoundsForPosition(iRestrictDismissingTaskPosition, this.mDockSide, this.mDockedTaskRect);
                calculateBoundsForPosition(iRestrictDismissingTaskPosition2, iInvertDockSide, this.mOtherTaskRect);
                this.mTmpRect.set(0, 0, this.mDisplayWidth, this.mDisplayHeight);
                alignTopLeft(this.mDockedRect, this.mDockedTaskRect);
                alignTopLeft(this.mOtherRect, this.mOtherTaskRect);
                this.mDockedInsetRect.set(this.mDockedTaskRect);
                this.mOtherInsetRect.set(this.mOtherTaskRect);
                if (dockSideTopLeft(this.mDockSide)) {
                    alignTopLeft(this.mTmpRect, this.mDockedInsetRect);
                    alignBottomRight(this.mTmpRect, this.mOtherInsetRect);
                } else {
                    alignBottomRight(this.mTmpRect, this.mDockedInsetRect);
                    alignTopLeft(this.mTmpRect, this.mOtherInsetRect);
                }
                applyDismissingParallax(this.mDockedTaskRect, this.mDockSide, snapTarget, i, iRestrictDismissingTaskPosition);
                applyDismissingParallax(this.mOtherTaskRect, iInvertDockSide, snapTarget, i, iRestrictDismissingTaskPosition2);
                this.mWindowManagerProxy.resizeDockedStack(this.mDockedRect, this.mDockedTaskRect, this.mDockedInsetRect, this.mOtherTaskRect, this.mOtherInsetRect);
            } else {
                this.mWindowManagerProxy.resizeDockedStack(this.mDockedRect, null, null, null, null);
            }
            DividerSnapAlgorithm.SnapTarget closestDismissTarget = getSnapAlgorithm().getClosestDismissTarget(i);
            float dimFraction = getDimFraction(i, closestDismissTarget);
            this.mWindowManagerProxy.setResizeDimLayer(dimFraction != 0.0f, getWindowingModeForDismissTarget(closestDismissTarget), dimFraction);
        }
    }

    private void applyExitAnimationParallax(Rect rect, int i) {
        int i2 = this.mDockSide;
        if (i2 == 2) {
            rect.offset(0, (int) ((i - this.mExitStartPosition) * 0.25f));
        } else if (i2 == 1) {
            rect.offset((int) ((i - this.mExitStartPosition) * 0.25f), 0);
        } else if (i2 == 3) {
            rect.offset((int) ((this.mExitStartPosition - i) * 0.25f), 0);
        }
    }

    private float getDimFraction(int i, DividerSnapAlgorithm.SnapTarget snapTarget) {
        if (this.mEntranceAnimationRunning) {
            return 0.0f;
        }
        float interpolation = DIM_INTERPOLATOR.getInterpolation(Math.max(0.0f, Math.min(getSnapAlgorithm().calculateDismissingFraction(i), 1.0f)));
        return hasInsetsAtDismissTarget(snapTarget) ? interpolation * 0.8f : interpolation;
    }

    private boolean hasInsetsAtDismissTarget(DividerSnapAlgorithm.SnapTarget snapTarget) {
        if (isHorizontalDivision()) {
            if (snapTarget == getSnapAlgorithm().getDismissStartTarget()) {
                return this.mStableInsets.top != 0;
            }
            return this.mStableInsets.bottom != 0;
        }
        if (snapTarget == getSnapAlgorithm().getDismissStartTarget()) {
            return this.mStableInsets.left != 0;
        }
        return this.mStableInsets.right != 0;
    }

    private int restrictDismissingTaskPosition(int i, int i2, DividerSnapAlgorithm.SnapTarget snapTarget) {
        if (snapTarget.flag == 1 && dockSideTopLeft(i2)) {
            return Math.max(this.mSnapAlgorithm.getFirstSplitTarget().position, this.mStartPosition);
        }
        return (snapTarget.flag == 2 && dockSideBottomRight(i2)) ? Math.min(this.mSnapAlgorithm.getLastSplitTarget().position, this.mStartPosition) : i;
    }

    private void applyDismissingParallax(Rect rect, int i, DividerSnapAlgorithm.SnapTarget snapTarget, int i2, int i3) {
        int i4;
        DividerSnapAlgorithm.SnapTarget lastSplitTarget;
        float fMin = Math.min(1.0f, Math.max(0.0f, this.mSnapAlgorithm.calculateDismissingFraction(i2)));
        DividerSnapAlgorithm.SnapTarget dismissEndTarget = null;
        if (i2 <= this.mSnapAlgorithm.getLastSplitTarget().position && dockSideTopLeft(i)) {
            dismissEndTarget = this.mSnapAlgorithm.getDismissStartTarget();
            i4 = i3;
            lastSplitTarget = this.mSnapAlgorithm.getFirstSplitTarget();
        } else if (i2 < this.mSnapAlgorithm.getLastSplitTarget().position || !dockSideBottomRight(i)) {
            i4 = 0;
            lastSplitTarget = null;
        } else {
            dismissEndTarget = this.mSnapAlgorithm.getDismissEndTarget();
            lastSplitTarget = this.mSnapAlgorithm.getLastSplitTarget();
            i4 = lastSplitTarget.position;
        }
        if (dismissEndTarget == null || fMin <= 0.0f || !isDismissing(lastSplitTarget, i2, i)) {
            return;
        }
        int iCalculateParallaxDismissingFraction = (int) (i4 + (calculateParallaxDismissingFraction(fMin, i) * (dismissEndTarget.position - lastSplitTarget.position)));
        int iWidth = rect.width();
        int iHeight = rect.height();
        if (i == 1) {
            rect.left = iCalculateParallaxDismissingFraction - iWidth;
            rect.right = iCalculateParallaxDismissingFraction;
            return;
        }
        if (i == 2) {
            rect.top = iCalculateParallaxDismissingFraction - iHeight;
            rect.bottom = iCalculateParallaxDismissingFraction;
        } else if (i == 3) {
            int i5 = this.mDividerSize;
            rect.left = iCalculateParallaxDismissingFraction + i5;
            rect.right = iCalculateParallaxDismissingFraction + iWidth + i5;
        } else {
            if (i != 4) {
                return;
            }
            int i6 = this.mDividerSize;
            rect.top = iCalculateParallaxDismissingFraction + i6;
            rect.bottom = iCalculateParallaxDismissingFraction + iHeight + i6;
        }
    }

    private static float calculateParallaxDismissingFraction(float f, int i) {
        float interpolation = SLOWDOWN_INTERPOLATOR.getInterpolation(f) / 3.5f;
        return i == 2 ? interpolation / 2.0f : interpolation;
    }

    private static boolean isDismissing(DividerSnapAlgorithm.SnapTarget snapTarget, int i, int i2) {
        if (i2 == 2 || i2 == 1) {
            return i < snapTarget.position;
        }
        return i > snapTarget.position;
    }

    private int getWindowingModeForDismissTarget(DividerSnapAlgorithm.SnapTarget snapTarget) {
        if (snapTarget.flag == 1 && dockSideTopLeft(this.mDockSide)) {
            return 3;
        }
        return (snapTarget.flag == 2 && dockSideBottomRight(this.mDockSide)) ? 3 : 4;
    }

    public void onComputeInternalInsets(ViewTreeObserver.InternalInsetsInfo internalInsetsInfo) {
        internalInsetsInfo.setTouchableInsets(3);
        internalInsetsInfo.touchableRegion.set(this.mHandle.getLeft(), this.mHandle.getTop(), this.mHandle.getRight(), this.mHandle.getBottom());
        internalInsetsInfo.touchableRegion.op(this.mBackground.getLeft(), this.mBackground.getTop(), this.mBackground.getRight(), this.mBackground.getBottom(), Region.Op.UNION);
    }

    public int growsRecents() {
        if (this.mGrowRecents && this.mDockSide == 2 && getCurrentPosition() == getSnapAlgorithm().getLastSplitTarget().position) {
            return getSnapAlgorithm().getMiddleTarget().position;
        }
        return -1;
    }

    void onRecentsActivityStarting() {
        if (this.mGrowRecents && this.mDockSide == 2 && getSnapAlgorithm().getMiddleTarget() != getSnapAlgorithm().getLastSplitTarget() && getCurrentPosition() == getSnapAlgorithm().getLastSplitTarget().position) {
            this.mState.growAfterRecentsDrawn = true;
            startDragging(false, false);
        }
    }

    void onDockedFirstAnimationFrame() {
        saveSnapTargetBeforeMinimized(this.mSnapAlgorithm.getMiddleTarget());
    }

    void onDockedTopTask() {
        DividerState dividerState = this.mState;
        dividerState.growAfterRecentsDrawn = false;
        dividerState.animateAfterRecentsDrawn = true;
        startDragging(false, false);
        updateDockSide();
        this.mEntranceAnimationRunning = true;
        resizeStack(calculatePositionForInsetBounds(), this.mSnapAlgorithm.getMiddleTarget().position, this.mSnapAlgorithm.getMiddleTarget());
    }

    void onRecentsDrawn() {
        updateDockSide();
        final int iCalculatePositionForInsetBounds = calculatePositionForInsetBounds();
        if (this.mState.animateAfterRecentsDrawn) {
            this.mState.animateAfterRecentsDrawn = false;
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$DividerView$ne6lzOxObVy9fwLAkpVLa1myLMg
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRecentsDrawn$4$DividerView(iCalculatePositionForInsetBounds);
                }
            });
        }
        if (this.mState.growAfterRecentsDrawn) {
            this.mState.growAfterRecentsDrawn = false;
            updateDockSide();
            DividerCallbacks dividerCallbacks = this.mCallback;
            if (dividerCallbacks != null) {
                dividerCallbacks.growRecents();
            }
            stopDragging(iCalculatePositionForInsetBounds, getSnapAlgorithm().getMiddleTarget(), 336L, Interpolators.FAST_OUT_SLOW_IN);
        }
    }

    public /* synthetic */ void lambda$onRecentsDrawn$4$DividerView(int i) {
        stopDragging(i, getSnapAlgorithm().getMiddleTarget(), this.mLongPressEntraceAnimDuration, Interpolators.FAST_OUT_SLOW_IN, 200L);
    }

    void onUndockingTask() {
        DividerSnapAlgorithm.SnapTarget dismissStartTarget;
        int dockSide = this.mWindowManagerProxy.getDockSide();
        if (dockSide != -1) {
            if (this.mHomeStackResizable || !this.mDockedStackMinimized) {
                startDragging(false, false);
                if (dockSideTopLeft(dockSide)) {
                    dismissStartTarget = this.mSnapAlgorithm.getDismissEndTarget();
                } else {
                    dismissStartTarget = this.mSnapAlgorithm.getDismissStartTarget();
                }
                this.mExitAnimationRunning = true;
                this.mExitStartPosition = getCurrentPosition();
                stopDragging(this.mExitStartPosition, dismissStartTarget, 336L, 100L, 0L, Interpolators.FAST_OUT_SLOW_IN);
            }
        }
    }

    private int calculatePositionForInsetBounds() {
        this.mTmpRect.set(0, 0, this.mDisplayWidth, this.mDisplayHeight);
        this.mTmpRect.inset(this.mStableInsets);
        return DockedDividerUtils.calculatePositionForBounds(this.mTmpRect, this.mDockSide, this.mDividerSize);
    }

    void onUndockingTask(int i) {
        DividerSnapAlgorithm.SnapTarget dismissStartTarget;
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "onUndockingTask exit type:" + i);
        int dockSide = this.mWindowManagerProxy.getDockSide();
        if (dockSide != -1) {
            if (this.mHomeStackResizable || !this.mDockedStackMinimized) {
                startDragging(false, false);
                if (this.mDockedStackMinimized) {
                    DividerSnapAlgorithm dividerSnapAlgorithm = this.mMinimizedSnapAlgorithm;
                    if (dividerSnapAlgorithm != null) {
                        dismissStartTarget = dividerSnapAlgorithm.getDismissEndTarget();
                    } else {
                        dismissStartTarget = this.mSnapAlgorithm.getDismissEndTarget();
                    }
                } else if (i == 3 || i == 1 || i == 2) {
                    if (ColorWindowManagerWrapper.getInstance().getRotation(this.mContext) == 3) {
                        if (this.mDivider.getFocusWindow() == 64 && !this.mDockedStackMinimized) {
                            dismissStartTarget = this.mSnapAlgorithm.getDismissStartTarget();
                        } else {
                            dismissStartTarget = this.mSnapAlgorithm.getDismissEndTarget();
                        }
                    } else if (this.mDivider.getFocusWindow() == 64 && !this.mDockedStackMinimized) {
                        dismissStartTarget = this.mSnapAlgorithm.getDismissEndTarget();
                    } else {
                        dismissStartTarget = this.mSnapAlgorithm.getDismissStartTarget();
                    }
                } else if (dockSideTopLeft(dockSide)) {
                    dismissStartTarget = this.mSnapAlgorithm.getDismissEndTarget();
                } else {
                    dismissStartTarget = this.mSnapAlgorithm.getDismissStartTarget();
                }
                DividerSnapAlgorithm.SnapTarget snapTarget = dismissStartTarget;
                this.mExitStartPosition = getCurrentPosition();
                SplitToggleHelper.getInstance().setExitType(i);
                stopDragging(this.mExitStartPosition, snapTarget, 336L, 100L, 0L, Interpolators.FAST_OUT_SLOW_IN);
            }
        }
    }

    public void setFocusWindow(int i) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "setFocusWindow window:" + i);
        if (this.mDockedStackMinimized || this.mAdjustedForIme) {
            return;
        }
        int rotation = ColorWindowManagerWrapper.getInstance().getRotation(this.mContext);
        boolean z = i == 0;
        if (rotation == 3) {
            z = !z;
        }
        if (this.mDockSide == 3 && rotation == 1) {
            z = !z;
        }
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "setFocusWindow: window = " + i + ", rotation = " + rotation + ", showUpView = " + z);
        this.mFocusUpWinLightView.setVisibility(z ? 0 : 8);
        this.mFocusDownWinLightView.setVisibility(z ? 8 : 0);
    }

    private void updateFocusWindow(boolean z) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "updateFocusWindow visible:" + z);
        Divider divider = this.mDivider;
        if (divider == null) {
            return;
        }
        if (z) {
            setFocusWindow(divider.getFocusWindow());
        } else {
            this.mFocusUpWinLightView.setVisibility(8);
            this.mFocusDownWinLightView.setVisibility(8);
        }
    }

    public DividerHandleView getHandleView() {
        return this.mHandle;
    }

    public void onDividerMenuVisibilityChanged(boolean z) {
        if (this.mRemoved) {
            return;
        }
        if (!z && !this.mMoving) {
            releaseBackground();
            this.mHandle.setTouching(false, true);
        } else {
            liftBackground();
            this.mHandle.setTouching(true, true);
        }
    }

    private void setResizingDelay(boolean z, boolean z2) {
        this.mHandler.removeMessages(1);
        this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(1, z ? 1 : 0, 0), z2 ? 400L : 0L);
    }

    public void notifyDockedStackExistsChanged(boolean z) {
        DividerSnapAlgorithm.SnapTarget dismissEndTarget;
        if (z) {
            updateDockSide();
            this.mMinimizedSnapAlgorithm = null;
            initializeSnapAlgorithm();
            if (this.mDockSide == 3) {
                dismissEndTarget = this.mMinimizedSnapAlgorithm.getDismissStartTarget();
            } else {
                dismissEndTarget = this.mMinimizedSnapAlgorithm.getDismissEndTarget();
            }
            saveSnapTargetBeforeMinimized(dismissEndTarget);
        }
    }

    private boolean isMinimizeInteractionAnimating() {
        return this.mHomeStackResizable && this.mIsInMinimizeInteraction && isDismissTargetBeforeMinimized();
    }

    private boolean isDismissTargetBeforeMinimized() {
        DividerSnapAlgorithm.SnapTarget snapTarget = this.mSnapTargetBeforeMinimized;
        return (snapTarget == null || this.mMinimizedSnapAlgorithm == null || (snapTarget.position != this.mMinimizedSnapAlgorithm.getDismissEndTarget().position && this.mSnapTargetBeforeMinimized.position != this.mMinimizedSnapAlgorithm.getDismissStartTarget().position)) ? false : true;
    }
}
