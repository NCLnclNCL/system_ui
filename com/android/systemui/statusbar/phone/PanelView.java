package com.android.systemui.statusbar.phone;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import com.android.internal.util.LatencyTracker;
import com.android.systemui.DejankUtils;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.doze.DozeLog;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.FlingAnimationUtils;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.VibratorHelper;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.FocusModeSettingsObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.PanelViewBase;
import com.coloros.systemui.notification.helper.PanelPullHelper;
import com.coloros.systemui.qs.helper.QSFragmentHelperImpl;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public abstract class PanelView extends PanelViewBase {
    public static final boolean DEBUG = false;
    private static final int INITIAL_OPENING_PEEK_DURATION = 200;
    private static final int NO_FIXED_DURATION = -1;
    private static final int PEEK_ANIMATION_DURATION = 360;
    public static final String TAG = "PanelView";
    private boolean mAnimateAfterExpanding;
    private boolean mAnimatingOnDown;
    PanelBar mBar;
    private Interpolator mBounceInterpolator;
    protected boolean mCancleHeightAnimator;
    private boolean mClosing;
    private boolean mCollapsedAndHeadsUpOnDown;
    private long mDownTime;
    private boolean mExpandLatencyTracking;
    private float mExpandedFraction;
    protected float mExpandedHeight;
    protected boolean mExpanding;
    protected NotificationPanelView.PanelExpansionListener mExpansionListener;
    private FalsingManager mFalsingManager;
    private int mFixedDuration;
    private FlingAnimationUtils mFlingAnimationUtils;
    private FlingAnimationUtils mFlingAnimationUtilsClosing;
    private FlingAnimationUtils mFlingAnimationUtilsDismissing;
    private final Runnable mFlingCollapseRunnable;
    private boolean mGestureWaitForTouchSlop;
    private boolean mHasLayoutedSinceDown;
    protected HeadsUpManagerPhone mHeadsUpManager;
    private ValueAnimator mHeightAnimator;
    protected boolean mHintAnimationRunning;
    private float mHintDistance;
    private boolean mIgnoreXTouchSlop;
    private float mInitialOffsetOnTouch;
    private float mInitialTouchX;
    private float mInitialTouchY;
    private boolean mInstantExpanding;
    private boolean mInterceptScrollUpEvent;
    protected boolean mIsIgnoreNotReopenPanelIfAnimOnDown;
    private boolean mJustPeeked;
    protected KeyguardBottomAreaView mKeyguardBottomArea;
    protected final KeyguardMonitor mKeyguardMonitor;
    protected boolean mLaunchingNotification;
    private LockscreenGestureLogger mLockscreenGestureLogger;
    private float mMinExpandHeight;
    private boolean mMotionAborted;
    private float mNextCollapseSpeedUpFactor;
    private boolean mNotificationsDragEnabled;
    private boolean mOverExpandedBeforeFling;
    private boolean mPanelClosedOnDown;
    private boolean mPanelUpdateWhenAnimatorEnds;
    private ObjectAnimator mPeekAnimator;
    private float mPeekHeight;
    private boolean mPeekTouching;
    protected final Runnable mPostCollapseRunnable;
    protected StatusBar mStatusBar;
    protected final SysuiStatusBarStateController mStatusBarStateController;
    private boolean mTouchAboveFalsingThreshold;
    private boolean mTouchDisabled;
    protected int mTouchSlop;
    private boolean mTouchSlopExceeded;
    private boolean mTouchStartedInEmptyArea;
    protected boolean mTracking;
    private int mTrackingPointer;
    private int mUnlockFalsingThreshold;
    private boolean mUpdateFlingOnLayout;
    private float mUpdateFlingVelocity;
    private boolean mUpwardsWhenTresholdReached;
    private final VelocityTracker mVelocityTracker;
    private boolean mVibrateOnOpening;
    private final VibratorHelper mVibratorHelper;
    private String mViewName;

    protected abstract boolean fullyExpandedClearAllVisible();

    protected abstract int getClearAllHeight();

    protected abstract int getMaxPanelHeight();

    protected abstract float getOpeningHeight();

    protected abstract float getOverExpansionAmount();

    protected abstract float getOverExpansionPixels();

    protected abstract float getPeekHeight();

    protected abstract boolean hasConflictingGestures();

    protected abstract boolean isClearAllVisible();

    protected abstract boolean isDozing();

    protected abstract boolean isEnterPictorialSlidePage();

    protected abstract boolean isInContentBounds(float f, float f2);

    protected abstract boolean isPanelVisibleBecauseOfHeadsUp();

    protected boolean isScrolledToBottom() {
        return true;
    }

    protected abstract boolean isTrackingBlocked();

    protected void onExpandingStarted() {
    }

    protected abstract void onHeightUpdated(float f);

    protected abstract boolean onMiddleClicked();

    public abstract void resetViews(boolean z);

    protected abstract void setOverExpansion(float f, boolean z);

    protected abstract boolean shouldGestureIgnoreXTouchSlop(float f, float f2);

    protected abstract boolean shouldUseDismissingAnimation();

    private final void logf(String str, Object... objArr) {
        String str2;
        String str3 = TAG;
        StringBuilder sb = new StringBuilder();
        if (this.mViewName != null) {
            str2 = this.mViewName + ": ";
        } else {
            str2 = "";
        }
        sb.append(str2);
        sb.append(String.format(str, objArr));
        Log.v(str3, sb.toString());
    }

    protected void onExpandingFinished() {
        this.mBar.onExpandingFinished();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyExpandingStarted() {
        if (this.mExpanding) {
            return;
        }
        this.mExpanding = true;
        onExpandingStarted();
    }

    protected final void notifyExpandingFinished() {
        endClosing();
        if (this.mExpanding) {
            this.mExpanding = false;
            onExpandingFinished();
        }
    }

    private void runPeekAnimation(long j, float f, final boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return;
        }
        this.mPeekHeight = f;
        if (this.mHeightAnimator != null) {
            return;
        }
        ObjectAnimator objectAnimator = this.mPeekAnimator;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        this.mPeekAnimator = ObjectAnimator.ofFloat(this, "expandedHeight", this.mPeekHeight).setDuration(j);
        this.mPeekAnimator.setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN);
        this.mPeekAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.PanelView.1
            private boolean mCancelled;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                this.mCancelled = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                PanelView.this.mPeekAnimator = null;
                if (this.mCancelled || !z) {
                    return;
                }
                PanelView panelView = PanelView.this;
                panelView.postOnAnimation(panelView.mPostCollapseRunnable);
            }
        });
        notifyExpandingStarted();
        this.mPeekAnimator.start();
        this.mJustPeeked = true;
    }

    public PanelView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mLockscreenGestureLogger = new LockscreenGestureLogger();
        this.mFixedDuration = -1;
        this.mExpandedFraction = 0.0f;
        this.mExpandedHeight = 0.0f;
        this.mVelocityTracker = VelocityTracker.obtain();
        this.mCancleHeightAnimator = false;
        this.mNextCollapseSpeedUpFactor = 1.0f;
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mStatusBarStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mFlingCollapseRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.PanelView.3
            @Override // java.lang.Runnable
            public void run() {
                PanelView panelView = PanelView.this;
                panelView.fling(0.0f, false, panelView.mNextCollapseSpeedUpFactor, false);
            }
        };
        this.mPostCollapseRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.PanelView.8
            @Override // java.lang.Runnable
            public void run() {
                PanelView.this.collapse(false, 1.0f);
            }
        };
        this.mInterceptScrollUpEvent = false;
        this.mFlingAnimationUtils = new FlingAnimationUtils(context, 0.6f, 0.6f);
        this.mFlingAnimationUtilsClosing = new FlingAnimationUtils(context, 0.5f, 0.6f);
        this.mFlingAnimationUtilsDismissing = new FlingAnimationUtils(context, 0.5f, 0.2f, 0.6f, 0.84f);
        this.mBounceInterpolator = new BounceInterpolator();
        this.mFalsingManager = FalsingManagerFactory.getInstance(context);
        this.mNotificationsDragEnabled = getResources().getBoolean(R.bool.config_enableNotificationShadeDrag);
        this.mVibratorHelper = (VibratorHelper) Dependency.get(VibratorHelper.class);
        this.mVibrateOnOpening = this.mContext.getResources().getBoolean(R.bool.config_vibrateOnIconAnimation);
    }

    protected void loadDimens() {
        Resources resources = getContext().getResources();
        this.mTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        this.mHintDistance = resources.getDimension(R.dimen.hint_move_distance);
        this.mUnlockFalsingThreshold = resources.getDimensionPixelSize(R.dimen.unlock_falsing_threshold);
        this.mNotificationBottomTouchableArea = getResources().getDimensionPixelOffset(R.dimen.notification_bottom_touchable_area);
    }

    private void addMovement(MotionEvent motionEvent) {
        float rawX = motionEvent.getRawX() - motionEvent.getX();
        float rawY = motionEvent.getRawY() - motionEvent.getY();
        motionEvent.offsetLocation(rawX, rawY);
        this.mVelocityTracker.addMovement(motionEvent);
        motionEvent.offsetLocation(-rawX, -rawY);
    }

    public void setTouchAndAnimationDisabled(boolean z) {
        this.mTouchDisabled = z;
        if (this.mTouchDisabled) {
            cancelHeightAnimator();
            if (this.mTracking) {
                onTrackingStopped(true);
            }
            notifyExpandingFinished();
        }
    }

    public void startExpandLatencyTracking() {
        if (LatencyTracker.isEnabled(this.mContext)) {
            LatencyTracker.getInstance(this.mContext).onActionStart(0);
            this.mExpandLatencyTracking = true;
        }
    }

    /* JADX WARN: Code duplicated, block: B:122:0x01e1  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int pointerId;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--mInstantExpanding: " + this.mInstantExpanding + "--mTouchDisabled: " + this.mTouchDisabled + "--mMotionAborted: " + this.mMotionAborted + "--mNotificationsDragEnabled: " + this.mNotificationsDragEnabled + "--isFullyCollapsed(): " + isFullyCollapsed() + "--event: " + motionEvent);
        }
        if (this.mInstantExpanding) {
            return false;
        }
        if (this.mTouchDisabled && motionEvent.getActionMasked() != 3) {
            return false;
        }
        if (this.mMotionAborted && motionEvent.getActionMasked() != 0) {
            return false;
        }
        if (!this.mNotificationsDragEnabled) {
            if (this.mTracking) {
                onTrackingStopped(true);
            }
            return false;
        }
        if (isFullyCollapsed() && motionEvent.isFromSource(8194)) {
            if (motionEvent.getAction() == 1) {
                expand(true);
            }
            return true;
        }
        if (ColorOSFeatureOption.isColorOSStyle() && FocusModeSettingsObserver.getsInstance().isFocusMode() && getMotionAbortedInFocusMode()) {
            return true;
        }
        int iFindPointerIndex = motionEvent.findPointerIndex(this.mTrackingPointer);
        if (iFindPointerIndex < 0) {
            this.mTrackingPointer = motionEvent.getPointerId(0);
            iFindPointerIndex = 0;
        }
        float x = motionEvent.getX(iFindPointerIndex);
        float y = motionEvent.getY(iFindPointerIndex);
        if (motionEvent.getActionMasked() == 0) {
            this.mGestureWaitForTouchSlop = isFullyCollapsed() || hasConflictingGestures();
            this.mIgnoreXTouchSlop = isFullyCollapsed() || shouldGestureIgnoreXTouchSlop(x, y);
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            startExpandMotion(x, y, false, this.mExpandedHeight);
            this.mJustPeeked = false;
            this.mMinExpandHeight = 0.0f;
            this.mPanelClosedOnDown = isFullyCollapsed();
            this.mHasLayoutedSinceDown = false;
            this.mUpdateFlingOnLayout = false;
            this.mMotionAborted = false;
            this.mInterceptScrollUpEvent = false;
            this.mPeekTouching = this.mPanelClosedOnDown;
            this.mDownTime = SystemClock.uptimeMillis();
            this.mTouchAboveFalsingThreshold = false;
            this.mCollapsedAndHeadsUpOnDown = isFullyCollapsed() && this.mHeadsUpManager.hasPinnedHeadsUp();
            addMovement(motionEvent);
            if (!this.mGestureWaitForTouchSlop || ((this.mHeightAnimator != null && !this.mHintAnimationRunning) || this.mPeekAnimator != null)) {
                this.mTouchSlopExceeded = ((this.mHeightAnimator == null || this.mHintAnimationRunning) && this.mPeekAnimator == null) ? false : true;
                cancelHeightAnimator();
                cancelPeek();
                onTrackingStarted();
            }
            if (isFullyCollapsed() && !this.mHeadsUpManager.hasPinnedHeadsUp() && !this.mStatusBar.isBouncerShowing()) {
                startOpening(motionEvent);
            }
        } else if (actionMasked == 1) {
            addMovement(motionEvent);
            endMotionEvent(motionEvent, x, y, false);
        } else if (actionMasked == 2) {
            addMovement(motionEvent);
            float f = y - this.mInitialTouchY;
            if (Math.abs(f) > this.mTouchSlop && (Math.abs(f) > Math.abs(x - this.mInitialTouchX) || this.mIgnoreXTouchSlop)) {
                this.mTouchSlopExceeded = true;
                if (this.mGestureWaitForTouchSlop && !this.mTracking && !this.mCollapsedAndHeadsUpOnDown) {
                    if (!this.mJustPeeked && this.mInitialOffsetOnTouch != 0.0f) {
                        startExpandMotion(x, y, false, this.mExpandedHeight);
                        f = 0.0f;
                    }
                    cancelHeightAnimator();
                    onTrackingStarted();
                }
            }
            float fMax = Math.max(0.0f, this.mInitialOffsetOnTouch + f);
            if (fMax > this.mPeekHeight) {
                ObjectAnimator objectAnimator = this.mPeekAnimator;
                if (objectAnimator != null) {
                    objectAnimator.cancel();
                }
                this.mJustPeeked = false;
            } else if (this.mPeekAnimator == null && this.mJustPeeked) {
                float f2 = this.mExpandedHeight;
                this.mInitialOffsetOnTouch = f2;
                this.mInitialTouchY = y;
                this.mMinExpandHeight = f2;
                this.mJustPeeked = false;
            }
            float fMax2 = Math.max(fMax, this.mMinExpandHeight);
            if ((-f) >= getFalsingThreshold()) {
                this.mTouchAboveFalsingThreshold = true;
                this.mUpwardsWhenTresholdReached = isDirectionUpwards(x, y);
            }
            if (!this.mJustPeeked && ((!this.mGestureWaitForTouchSlop || this.mTracking) && !isTrackingBlocked())) {
                setExpandedHeightInternal(fMax2);
            }
        } else if (actionMasked == 3) {
            addMovement(motionEvent);
            endMotionEvent(motionEvent, x, y, false);
        } else if (actionMasked != 5) {
            if (actionMasked == 6 && this.mTrackingPointer == (pointerId = motionEvent.getPointerId(motionEvent.getActionIndex()))) {
                int i = motionEvent.getPointerId(0) != pointerId ? 0 : 1;
                float y2 = motionEvent.getY(i);
                float x2 = motionEvent.getX(i);
                this.mTrackingPointer = motionEvent.getPointerId(i);
                startExpandMotion(x2, y2, true, this.mExpandedHeight);
            }
        } else if (this.mStatusBarStateController.getState() == 1 && !this.mStatusBar.isBouncerShowing()) {
            this.mMotionAborted = true;
            endMotionEvent(motionEvent, x, y, true);
            return false;
        }
        return !this.mGestureWaitForTouchSlop || this.mTracking;
    }

    private void startOpening(MotionEvent motionEvent) {
        runPeekAnimation(200L, getOpeningHeight(), false);
        notifyBarPanelExpansionChanged();
        if (this.mVibrateOnOpening) {
            this.mVibratorHelper.vibrate(2);
        }
        float displayWidth = this.mStatusBar.getDisplayWidth();
        float displayHeight = this.mStatusBar.getDisplayHeight();
        this.mLockscreenGestureLogger.writeAtFractionalPosition(1328, (int) ((motionEvent.getX() / displayWidth) * 100.0f), (int) ((motionEvent.getY() / displayHeight) * 100.0f), this.mStatusBar.getRotation());
    }

    private boolean isDirectionUpwards(float f, float f2) {
        float f3 = f - this.mInitialTouchX;
        float f4 = f2 - this.mInitialTouchY;
        return f4 < 0.0f && Math.abs(f4) >= Math.abs(f3);
    }

    protected void startExpandingFromPeek() {
        this.mStatusBar.handlePeekToExpandTransistion();
    }

    protected void startExpandMotion(float f, float f2, boolean z, float f3) {
        this.mInitialOffsetOnTouch = f3;
        this.mInitialTouchY = f2;
        this.mInitialTouchX = f;
        if (z) {
            this.mTouchSlopExceeded = true;
            setExpandedHeight(this.mInitialOffsetOnTouch);
            onTrackingStarted();
        }
    }

    private void endMotionEvent(MotionEvent motionEvent, float f, float f2, boolean z) {
        this.mTrackingPointer = -1;
        if ((this.mTracking && this.mTouchSlopExceeded) || Math.abs(f - this.mInitialTouchX) > this.mTouchSlop || Math.abs(f2 - this.mInitialTouchY) > this.mTouchSlop || motionEvent.getActionMasked() == 3 || z) {
            this.mVelocityTracker.computeCurrentVelocity(1000);
            float yVelocity = this.mVelocityTracker.getYVelocity();
            float fHypot = (float) Math.hypot(this.mVelocityTracker.getXVelocity(), this.mVelocityTracker.getYVelocity());
            boolean z2 = flingExpands(yVelocity, fHypot, f, f2) || motionEvent.getActionMasked() == 3 || z;
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "endMotionEvent = " + motionEvent.getActionMasked() + ", forceCancel = " + z + ", vel = " + yVelocity + ", vectorVel = " + fHypot + ", mVelocityTracker.getXVelocity() = " + this.mVelocityTracker.getXVelocity() + ", mVelocityTracker.getYVelocity() = " + this.mVelocityTracker.getYVelocity() + ", mFlingAnimationUtils.getMinVelocityPxPerSecond() = " + this.mFlingAnimationUtils.getMinVelocityPxPerSecond() + ", getExpandedFraction() = " + getExpandedFraction() + ", x = " + f + ", y = " + f2);
            DozeLog.traceFling(z2, this.mTouchAboveFalsingThreshold, this.mStatusBar.isFalsingThresholdNeeded(), this.mStatusBar.isWakeUpComingFromTouch());
            if (!z2 && this.mStatusBarStateController.getState() == 1) {
                float displayDensity = this.mStatusBar.getDisplayDensity();
                this.mLockscreenGestureLogger.write(186, (int) Math.abs((f2 - this.mInitialTouchY) / displayDensity), (int) Math.abs(yVelocity / displayDensity));
            }
            if (!this.mTracking && motionEvent.getActionMasked() == 1 && ColorOSFeatureOption.isColorOSQuickSettings()) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "endMotionEvent onTrackingStarted");
                onTrackingStarted();
            }
            fling(yVelocity, z2, isFalseTouch(f, f2));
            onTrackingStopped(z2);
            this.mUpdateFlingOnLayout = z2 && this.mPanelClosedOnDown && !this.mHasLayoutedSinceDown;
            if (this.mUpdateFlingOnLayout) {
                this.mUpdateFlingVelocity = yVelocity;
            }
        } else if (!this.mPanelClosedOnDown || this.mHeadsUpManager.hasPinnedHeadsUp() || this.mTracking || this.mStatusBar.isBouncerShowing() || this.mKeyguardMonitor.isKeyguardFadingAway()) {
            if (!this.mStatusBar.isBouncerShowing()) {
                onTrackingStopped(onEmptySpaceClick(this.mInitialTouchX));
            }
        } else if (SystemClock.uptimeMillis() - this.mDownTime < ViewConfiguration.getLongPressTimeout()) {
            runPeekAnimation(360L, getPeekHeight(), true);
        } else {
            postOnAnimation(this.mPostCollapseRunnable);
        }
        this.mVelocityTracker.clear();
        this.mPeekTouching = false;
    }

    protected float getCurrentExpandVelocity() {
        this.mVelocityTracker.computeCurrentVelocity(1000);
        return this.mVelocityTracker.getYVelocity();
    }

    private int getFalsingThreshold() {
        return (int) (this.mUnlockFalsingThreshold * (this.mStatusBar.isWakeUpComingFromTouch() ? 1.5f : 1.0f));
    }

    protected void onTrackingStopped(boolean z) {
        this.mTracking = false;
        this.mBar.onTrackingStopped(z);
        notifyBarPanelExpansionChanged();
    }

    protected void onTrackingStarted() {
        endClosing();
        this.mTracking = true;
        this.mBar.onTrackingStarted();
        notifyExpandingStarted();
        notifyBarPanelExpansionChanged();
    }

    /* JADX WARN: Code duplicated, block: B:69:0x0180  */
    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        int pointerId;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--mInstantExpanding:" + this.mInstantExpanding + "--mNotificationsDragEnabled: " + this.mNotificationsDragEnabled + "--mTouchDisabled: " + this.mTouchDisabled + "--mMotionAborted: " + this.mMotionAborted + "--mHeightAnimator: " + this.mHeightAnimator + "--mClosing: " + this.mClosing + "--mHintAnimationRunning: " + this.mHintAnimationRunning + "--mPeekAnimator: " + this.mPeekAnimator + "--isScrolledToBottom(): " + isScrolledToBottom() + "--mTouchStartedInEmptyArea: " + this.mTouchStartedInEmptyArea + "--mAnimatingOnDown: " + this.mAnimatingOnDown + "--event: " + motionEvent);
        }
        if (!this.mInstantExpanding && this.mNotificationsDragEnabled && !this.mTouchDisabled && (!this.mMotionAborted || motionEvent.getActionMasked() == 0)) {
            int iFindPointerIndex = motionEvent.findPointerIndex(this.mTrackingPointer);
            if (iFindPointerIndex < 0) {
                this.mTrackingPointer = motionEvent.getPointerId(0);
                iFindPointerIndex = 0;
            }
            float x = motionEvent.getX(iFindPointerIndex);
            float y = motionEvent.getY(iFindPointerIndex);
            boolean zIsScrolledToBottom = isScrolledToBottom();
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                this.mStatusBar.userActivity();
                this.mAnimatingOnDown = this.mHeightAnimator != null;
                this.mMinExpandHeight = 0.0f;
                this.mDownTime = SystemClock.uptimeMillis();
                if ((this.mAnimatingOnDown && this.mClosing && !this.mHintAnimationRunning) || this.mPeekAnimator != null) {
                    cancelHeightAnimator();
                    cancelPeek();
                    this.mTouchSlopExceeded = true;
                    return true;
                }
                this.mInitialTouchY = y;
                this.mInitialTouchX = x;
                this.mTouchStartedInEmptyArea = !isInContentBounds(x, y);
                this.mTouchSlopExceeded = false;
                this.mJustPeeked = false;
                this.mMotionAborted = false;
                this.mPanelClosedOnDown = isFullyCollapsed();
                this.mCollapsedAndHeadsUpOnDown = false;
                this.mHasLayoutedSinceDown = false;
                this.mUpdateFlingOnLayout = false;
                this.mTouchAboveFalsingThreshold = false;
                addMovement(motionEvent);
                this.mInterceptScrollUpEvent = false;
            } else if (actionMasked == 1) {
                this.mVelocityTracker.clear();
            } else if (actionMasked == 2) {
                float f = y - this.mInitialTouchY;
                addMovement(motionEvent);
                boolean zIsInPanelBottomArea = isInPanelBottomArea(this.mInitialTouchX, this.mInitialTouchY);
                if ((ColorOSFeatureOption.isColorOSStyle() && zIsInPanelBottomArea) || zIsScrolledToBottom || this.mTouchStartedInEmptyArea || this.mAnimatingOnDown) {
                    float fAbs = Math.abs(f);
                    int i = this.mTouchSlop;
                    if ((f < (-i) || (this.mAnimatingOnDown && fAbs > i)) && fAbs > Math.abs(x - this.mInitialTouchX)) {
                        if (f < (-this.mTouchSlop) && this.mTouchStartedInEmptyArea && this.mStatusBarStateController.getState() == 1 && this.mStatusBar.isKeyguardSecure()) {
                            this.mInterceptScrollUpEvent = true;
                        }
                        cancelHeightAnimator();
                        startExpandMotion(x, y, true, this.mExpandedHeight);
                        return true;
                    }
                }
            } else if (actionMasked == 3) {
                this.mVelocityTracker.clear();
            } else if (actionMasked != 5) {
                if (actionMasked == 6 && this.mTrackingPointer == (pointerId = motionEvent.getPointerId(motionEvent.getActionIndex()))) {
                    int i2 = motionEvent.getPointerId(0) != pointerId ? 0 : 1;
                    this.mTrackingPointer = motionEvent.getPointerId(i2);
                    this.mInitialTouchX = motionEvent.getX(i2);
                    this.mInitialTouchY = motionEvent.getY(i2);
                }
            } else if (this.mStatusBarStateController.getState() == 1 && !this.mStatusBar.isBouncerShowing()) {
                this.mMotionAborted = true;
                this.mVelocityTracker.clear();
            }
        }
        return false;
    }

    protected void cancelHeightAnimator() {
        ValueAnimator valueAnimator = this.mHeightAnimator;
        if (valueAnimator != null) {
            if (valueAnimator.isRunning()) {
                this.mPanelUpdateWhenAnimatorEnds = false;
            }
            this.mHeightAnimator.cancel();
        }
        endClosing();
    }

    private void endClosing() {
        if (this.mClosing) {
            this.mClosing = false;
            onClosingFinished();
        }
    }

    protected float getContentHeight() {
        return this.mExpandedHeight;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        loadDimens();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        loadDimens();
    }

    protected boolean flingExpands(float f, float f2, float f3, float f4) {
        if (this.mFalsingManager.isUnlockingDisabled() || isFalseTouch(f3, f4)) {
            return true;
        }
        if (Math.abs(f2) < this.mFlingAnimationUtils.getMinVelocityPxPerSecond()) {
            return getExpandedFraction() > 0.5f;
        }
        return f > 0.0f;
    }

    private boolean isFalseTouch(float f, float f2) {
        if (!this.mStatusBar.isFalsingThresholdNeeded()) {
            return false;
        }
        if (this.mFalsingManager.isClassiferEnabled()) {
            return this.mFalsingManager.isFalseTouch();
        }
        if (!this.mTouchAboveFalsingThreshold) {
            return true;
        }
        if (this.mUpwardsWhenTresholdReached) {
            return false;
        }
        return !isDirectionUpwards(f, f2);
    }

    protected void fling(float f, boolean z) {
        fling(f, z, 1.0f, false);
    }

    protected void fling(float f, boolean z, boolean z2) {
        fling(f, z, 1.0f, z2);
    }

    protected void fling(float f, boolean z, float f2, boolean z2) {
        cancelPeek();
        float maxPanelHeight = z ? getMaxPanelHeight() : 0.0f;
        if (!z) {
            this.mClosing = true;
        }
        flingToHeight(f, z, maxPanelHeight, f2, z2);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mStatusBar.getGutsManager().closeAndSaveGuts(true, true, true, -1, -1, true);
        }
    }

    protected void flingToHeight(float f, boolean z, float f2, float f3, boolean z2) {
        ValueAnimator valueAnimator;
        int maxPanelHeight;
        float f4 = f;
        String str = TAG;
        StringBuilder sb = new StringBuilder();
        sb.append("flingToHeight--vel:");
        sb.append(f4);
        sb.append(",expand:");
        sb.append(z);
        sb.append(",target:");
        float f5 = f2;
        sb.append(f5);
        sb.append(",mExpandedHeight:");
        sb.append(this.mExpandedHeight);
        sb.append(",isEnterPictorialSlidePage():");
        sb.append(isEnterPictorialSlidePage());
        sb.append(",collapseSpeedUpFactor:");
        sb.append(f3);
        sb.append(",expandBecauseOfFalsing:");
        sb.append(z2);
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, str, sb.toString());
        final boolean z3 = z && fullyExpandedClearAllVisible() && this.mExpandedHeight < ((float) (getMaxPanelHeight() - getClearAllHeight())) && !isClearAllVisible();
        if (z3) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                maxPanelHeight = getMaxPanelHeight();
            } else {
                maxPanelHeight = getMaxPanelHeight() - getClearAllHeight();
            }
            f5 = maxPanelHeight;
        }
        float f6 = f5;
        if (f6 == this.mExpandedHeight || (getOverExpansionAmount() > 0.0f && z)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "flingToHeight, Not to start a height anim because of some reason, return!!mExpandedHeight:" + this.mExpandedHeight + ",overExpansionAmount:" + getOverExpansionAmount());
            notifyExpandingFinished();
            return;
        }
        if (z && ChildrenModeObserver.getInstance().isChildrenMode() && this.mExpandedHeight == 0.0f) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "flingToHeight expand true, but in isChildrenMode, return");
            return;
        }
        if (ColorOSFeatureOption.isColorOSStyle() && z && ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).getDisablePullStatusBarOnShade() && isEnterPictorialSlidePage() && this.mExpandedHeight == 0.0d) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "flingToHeight expand true, but in fast pull down, return");
            return;
        }
        this.mTargetHeightForAnim = f6;
        this.mOverExpandedBeforeFling = getOverExpansionAmount() > 0.0f;
        ValueAnimator valueAnimatorCreateHeightAnimator = createHeightAnimator(f6);
        if (z) {
            if (z2 && f4 < 0.0f) {
                f4 = 0.0f;
            }
            this.mFlingAnimationUtils.apply(valueAnimatorCreateHeightAnimator, this.mExpandedHeight, f6, f4, getHeight());
            if (f4 == 0.0f) {
                valueAnimatorCreateHeightAnimator.setDuration(350L);
            }
            valueAnimator = valueAnimatorCreateHeightAnimator;
        } else {
            if (!shouldUseDismissingAnimation()) {
                valueAnimator = valueAnimatorCreateHeightAnimator;
                this.mFlingAnimationUtilsClosing.apply(valueAnimator, this.mExpandedHeight, f6, f, getHeight());
            } else if (f4 == 0.0f) {
                valueAnimatorCreateHeightAnimator.setInterpolator(Interpolators.PANEL_CLOSE_ACCELERATED);
                valueAnimatorCreateHeightAnimator.setDuration((long) (((this.mExpandedHeight / getHeight()) * 100.0f) + 200.0f));
                valueAnimator = valueAnimatorCreateHeightAnimator;
            } else {
                valueAnimator = valueAnimatorCreateHeightAnimator;
                this.mFlingAnimationUtilsDismissing.apply(valueAnimatorCreateHeightAnimator, this.mExpandedHeight, f6, f, getHeight());
            }
            if (f4 == 0.0f) {
                valueAnimator.setDuration((long) (valueAnimator.getDuration() / f3));
            }
            int i = this.mFixedDuration;
            if (i != -1) {
                valueAnimator.setDuration(i);
            }
        }
        valueAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.PanelView.2
            private boolean mCancelled;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, PanelView.TAG, "flingToHeight, onAnimationStart, mExpandedHeight:" + PanelView.this.mExpandedHeight);
                super.onAnimationStart(animator);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                this.mCancelled = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class) != null) {
                    ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).setHomePressed(false);
                }
                String str2 = PanelView.TAG;
                StringBuilder sb2 = new StringBuilder();
                sb2.append("flingToHeight, onAnimationEnd, mCancelled:");
                sb2.append(this.mCancelled);
                sb2.append(",mExpandedHeight:");
                sb2.append(PanelView.this.mExpandedHeight);
                sb2.append(",endValue:");
                sb2.append(PanelView.this.mHeightAnimator != null ? PanelView.this.mHeightAnimator.getAnimatedValue() : "animator is null!");
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, str2, sb2.toString());
                if (z3 && !this.mCancelled) {
                    PanelView panelView = PanelView.this;
                    panelView.setExpandedHeightInternal(panelView.getMaxPanelHeight());
                }
                PanelView.this.setAnimator(null);
                if (!this.mCancelled) {
                    PanelView.this.notifyExpandingFinished();
                }
                PanelView.this.notifyBarPanelExpansionChanged();
            }
        });
        setAnimator(valueAnimator);
        valueAnimator.start();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mViewName = getResources().getResourceName(getId());
    }

    public String getName() {
        return this.mViewName;
    }

    public void setExpandedHeight(float f) {
        setExpandedHeightInternal(f + getOverExpansionPixels());
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        this.mStatusBar.onPanelLaidOut();
        requestPanelHeightUpdate();
        this.mHasLayoutedSinceDown = true;
        if (this.mUpdateFlingOnLayout) {
            abortAnimations();
            fling(this.mUpdateFlingVelocity, true);
            this.mUpdateFlingOnLayout = false;
        }
    }

    protected void requestPanelHeightUpdate() {
        float maxPanelHeight = getMaxPanelHeight();
        if (isFullyCollapsed() || maxPanelHeight == this.mExpandedHeight || this.mPeekAnimator != null || this.mPeekTouching) {
            return;
        }
        if (!this.mTracking || isTrackingBlocked()) {
            if (this.mHeightAnimator != null) {
                this.mPanelUpdateWhenAnimatorEnds = true;
            } else {
                if (shouldNotReopenPanelIfAnimOnDown()) {
                    return;
                }
                setExpandedHeight(maxPanelHeight);
            }
        }
    }

    public void setExpandedHeightInternal(float f) {
        if (this.mExpandLatencyTracking && f != 0.0f) {
            DejankUtils.postAfterTraversal(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PanelView$NcQsgCLFImw9_GKeELFJ1HpKiII
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setExpandedHeightInternal$0$PanelView();
                }
            });
            this.mExpandLatencyTracking = false;
        }
        float maxPanelHeight = getMaxPanelHeight() - getOverExpansionAmount();
        if (this.mHeightAnimator == null) {
            float fMax = Math.max(0.0f, f - maxPanelHeight);
            if (getOverExpansionPixels() != fMax && this.mTracking) {
                setOverExpansion(fMax, true);
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mExpandedHeight = Math.min(f, getMaxPanelHeight() - getOverExpansionAmount()) + getOverExpansionAmount();
            } else {
                this.mExpandedHeight = Math.min(f, maxPanelHeight) + getOverExpansionAmount();
            }
        } else {
            this.mExpandedHeight = f;
            if (this.mOverExpandedBeforeFling) {
                setOverExpansion(Math.max(0.0f, f - maxPanelHeight), false);
            }
        }
        float f2 = this.mExpandedHeight;
        if (f2 < 1.0f && f2 != 0.0f && this.mClosing) {
            this.mExpandedHeight = 0.0f;
            ValueAnimator valueAnimator = this.mHeightAnimator;
            if (valueAnimator != null) {
                valueAnimator.end();
            }
        }
        this.mExpandedFraction = Math.min(1.0f, maxPanelHeight != 0.0f ? this.mExpandedHeight / maxPanelHeight : 0.0f);
        onHeightUpdated(this.mExpandedHeight);
        notifyBarPanelExpansionChanged();
    }

    public /* synthetic */ void lambda$setExpandedHeightInternal$0$PanelView() {
        LatencyTracker.getInstance(this.mContext).onActionEnd(0);
    }

    public void setExpandedFraction(float f) {
        setExpandedHeight(getMaxPanelHeight() * f);
    }

    public float getExpandedHeight() {
        return this.mExpandedHeight;
    }

    public float getExpandedFraction() {
        return this.mExpandedFraction;
    }

    public boolean isFullyExpanded() {
        return this.mExpandedHeight >= ((float) getMaxPanelHeight());
    }

    public boolean isFullyCollapsed() {
        return this.mExpandedFraction <= 0.0f;
    }

    public boolean isCollapsing() {
        return this.mClosing || this.mLaunchingNotification;
    }

    public boolean isTracking() {
        return this.mTracking;
    }

    public void setBar(PanelBar panelBar) {
        this.mBar = panelBar;
    }

    public void collapse(boolean z, float f) {
        if (canPanelBeCollapsed()) {
            cancelHeightAnimator();
            notifyExpandingStarted();
            this.mClosing = true;
            if (z) {
                this.mNextCollapseSpeedUpFactor = f;
                postDelayed(this.mFlingCollapseRunnable, 120L);
            } else {
                fling(0.0f, false, f, false);
            }
        }
    }

    public boolean canPanelBeCollapsed() {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "canPanelBeCollapsed mExpandedFraction: " + this.mExpandedFraction + ", mTracking: " + this.mTracking + " ,mClosing: " + this.mClosing);
        }
        return (isFullyCollapsed() || this.mTracking || this.mClosing) ? false : true;
    }

    public void cancelPeek() {
        boolean z;
        ObjectAnimator objectAnimator = this.mPeekAnimator;
        if (objectAnimator != null) {
            z = true;
            objectAnimator.cancel();
        } else {
            z = false;
        }
        if (z) {
            notifyBarPanelExpansionChanged();
        }
    }

    public void expand(boolean z) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "expand--animate:" + z);
        if (isFullyCollapsed() || isCollapsing()) {
            this.mInstantExpanding = true;
            this.mAnimateAfterExpanding = z;
            this.mUpdateFlingOnLayout = false;
            abortAnimations();
            cancelPeek();
            if (this.mTracking) {
                onTrackingStopped(true);
            }
            if (this.mExpanding) {
                notifyExpandingFinished();
            }
            notifyBarPanelExpansionChanged();
            getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.android.systemui.statusbar.phone.PanelView.4
                @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                public void onGlobalLayout() {
                    if (!PanelView.this.mInstantExpanding) {
                        PanelView.this.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        return;
                    }
                    if (PanelView.this.mStatusBar.getStatusBarWindow().getHeight() != PanelView.this.mStatusBar.getStatusBarHeight()) {
                        PanelView.this.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        if (PanelView.this.mAnimateAfterExpanding) {
                            PanelView.this.notifyExpandingStarted();
                            PanelView.this.fling(0.0f, true);
                        } else {
                            PanelView.this.setExpandedFraction(1.0f);
                        }
                        PanelView.this.mInstantExpanding = false;
                    }
                }
            });
            requestLayout();
        }
    }

    public void instantCollapse() {
        abortAnimations();
        setExpandedFraction(0.0f);
        if (this.mExpanding) {
            notifyExpandingFinished();
        }
        if (this.mInstantExpanding) {
            this.mInstantExpanding = false;
            notifyBarPanelExpansionChanged();
        }
    }

    private void abortAnimations() {
        cancelPeek();
        cancelHeightAnimator();
        removeCallbacks(this.mPostCollapseRunnable);
        removeCallbacks(this.mFlingCollapseRunnable);
    }

    protected void onClosingFinished() {
        this.mBar.onClosingFinished();
        if (isFullyCollapsed()) {
            ((QSFragmentHelperImpl) QSFragmentHelperImpl.getInstance()).onQsClosingFinished();
        }
        if (!ColorOSFeatureOption.isColorOSStyle() || FeatureOption.isOppoVersionExp()) {
            return;
        }
        resetStowedState(this.mStatusBar);
    }

    protected void startUnlockHintAnimation() {
        if (this.mHeightAnimator != null || this.mTracking) {
            return;
        }
        cancelPeek();
        notifyExpandingStarted();
        startUnlockHintAnimationPhase1(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PanelView$tAljekoGx9mlKIleW6Fmi59MCOs
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startUnlockHintAnimation$1$PanelView();
            }
        });
        onUnlockHintStarted();
        this.mHintAnimationRunning = true;
    }

    public /* synthetic */ void lambda$startUnlockHintAnimation$1$PanelView() {
        notifyExpandingFinished();
        onUnlockHintFinished();
        this.mHintAnimationRunning = false;
    }

    protected void onUnlockHintFinished() {
        this.mStatusBar.onHintFinished();
    }

    protected void onUnlockHintStarted() {
        this.mStatusBar.onUnlockHintStarted();
    }

    public boolean isUnlockHintRunning() {
        return this.mHintAnimationRunning;
    }

    private void startUnlockHintAnimationPhase1(final Runnable runnable) {
        ValueAnimator valueAnimatorCreateHeightAnimator = createHeightAnimator(Math.max(0.0f, getMaxPanelHeight() - this.mHintDistance));
        valueAnimatorCreateHeightAnimator.setDuration(250L);
        valueAnimatorCreateHeightAnimator.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        valueAnimatorCreateHeightAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.PanelView.5
            private boolean mCancelled;

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                this.mCancelled = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (this.mCancelled) {
                    PanelView.this.setAnimator(null);
                    runnable.run();
                } else {
                    PanelView.this.startUnlockHintAnimationPhase2(runnable);
                }
            }
        });
        valueAnimatorCreateHeightAnimator.start();
        setAnimator(valueAnimatorCreateHeightAnimator);
        for (final View view : new View[]{this.mKeyguardBottomArea.getIndicationArea(), this.mStatusBar.getAmbientIndicationContainer()}) {
            if (view != null) {
                view.animate().translationY(-this.mHintDistance).setDuration(250L).setInterpolator(Interpolators.FAST_OUT_SLOW_IN).withEndAction(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PanelView$NxwxpLj3ZElyZw-bMmniBqBlhdY
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$startUnlockHintAnimationPhase1$2$PanelView(view);
                    }
                }).start();
            }
        }
    }

    public /* synthetic */ void lambda$startUnlockHintAnimationPhase1$2$PanelView(View view) {
        view.animate().translationY(0.0f).setDuration(450L).setInterpolator(this.mBounceInterpolator).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAnimator(ValueAnimator valueAnimator) {
        this.mHeightAnimator = valueAnimator;
        if (valueAnimator == null && this.mPanelUpdateWhenAnimatorEnds) {
            this.mPanelUpdateWhenAnimatorEnds = false;
            requestPanelHeightUpdate();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startUnlockHintAnimationPhase2(final Runnable runnable) {
        ValueAnimator valueAnimatorCreateHeightAnimator = createHeightAnimator(getMaxPanelHeight());
        valueAnimatorCreateHeightAnimator.setDuration(450L);
        valueAnimatorCreateHeightAnimator.setInterpolator(this.mBounceInterpolator);
        valueAnimatorCreateHeightAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.PanelView.6
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                PanelView.this.setAnimator(null);
                runnable.run();
                PanelView.this.notifyBarPanelExpansionChanged();
            }
        });
        valueAnimatorCreateHeightAnimator.start();
        setAnimator(valueAnimatorCreateHeightAnimator);
    }

    private ValueAnimator createHeightAnimator(float f) {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mExpandedHeight, f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$PanelView$IA-IF_ME3fPevHucfSNm-kDD_eY
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$createHeightAnimator$3$PanelView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.PanelView.7
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                super.onAnimationCancel(animator);
                PanelView.this.mCancleHeightAnimator = true;
            }
        });
        return valueAnimatorOfFloat;
    }

    public /* synthetic */ void lambda$createHeightAnimator$3$PanelView(ValueAnimator valueAnimator) {
        setExpandedHeightInternal(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    protected void notifyBarPanelExpansionChanged() {
        PanelBar panelBar = this.mBar;
        if (panelBar != null) {
            float f = this.mExpandedFraction;
            panelBar.panelExpansionChanged(f, f > 0.0f || this.mPeekAnimator != null || this.mInstantExpanding || isPanelVisibleBecauseOfHeadsUp() || this.mTracking || this.mHeightAnimator != null);
        }
        NotificationPanelView.PanelExpansionListener panelExpansionListener = this.mExpansionListener;
        if (panelExpansionListener != null) {
            panelExpansionListener.onPanelExpansionChanged(this.mExpandedFraction, this.mTracking);
        }
    }

    public void setExpansionListener(NotificationPanelView.PanelExpansionListener panelExpansionListener) {
        this.mExpansionListener = panelExpansionListener;
    }

    protected boolean onEmptySpaceClick(float f) {
        if (this.mHintAnimationRunning) {
            return true;
        }
        return onMiddleClicked();
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        Object[] objArr = new Object[11];
        objArr[0] = getClass().getSimpleName();
        objArr[1] = Float.valueOf(getExpandedHeight());
        objArr[2] = Integer.valueOf(getMaxPanelHeight());
        objArr[3] = this.mClosing ? "T" : "f";
        objArr[4] = this.mTracking ? "T" : "f";
        objArr[5] = this.mJustPeeked ? "T" : "f";
        ObjectAnimator objectAnimator = this.mPeekAnimator;
        objArr[6] = objectAnimator;
        objArr[7] = (objectAnimator == null || !objectAnimator.isStarted()) ? "" : " (started)";
        ValueAnimator valueAnimator = this.mHeightAnimator;
        objArr[8] = valueAnimator;
        objArr[9] = (valueAnimator == null || !valueAnimator.isStarted()) ? "" : " (started)";
        objArr[10] = this.mTouchDisabled ? "T" : "f";
        printWriter.println(String.format("[PanelView(%s): expandedHeight=%f maxPanelHeight=%d closing=%s tracking=%s justPeeked=%s peekAnim=%s%s timeAnim=%s%s touchDisabled=%s]", objArr));
    }

    public void setHeadsUpManager(HeadsUpManagerPhone headsUpManagerPhone) {
        this.mHeadsUpManager = headsUpManagerPhone;
    }

    public void setLaunchingNotification(boolean z) {
        this.mLaunchingNotification = z;
    }

    public void collapseWithDuration(int i) {
        this.mFixedDuration = i;
        collapse(false, 1.0f);
        this.mFixedDuration = -1;
    }

    protected boolean shouldNotReopenPanelIfAnimOnDown() {
        if (!ColorOSFeatureOption.isColorOSStyle() || this.mIsIgnoreNotReopenPanelIfAnimOnDown) {
            return false;
        }
        return this.mAnimatingOnDown && this.mHeightAnimator == null && this.mTargetHeightForAnim <= 0.0f && !isFullyCollapsed() && !isFullyExpanded() && !(this.mStatusBarStateController.getState() == 1 && !isQsExpanded());
    }

    public void resetEventFlag() {
        this.mInterceptScrollUpEvent = false;
        this.mMotionAborted = false;
    }

    protected void setMotionAborted(boolean z) {
        if (this.mInterceptScrollUpEvent && z) {
            this.mMotionAborted = true;
        }
    }

    public boolean hasPinnedHeadsUp() {
        HeadsUpManagerPhone headsUpManagerPhone = this.mHeadsUpManager;
        if (headsUpManagerPhone == null) {
            return false;
        }
        return headsUpManagerPhone.hasPinnedHeadsUp();
    }
}
