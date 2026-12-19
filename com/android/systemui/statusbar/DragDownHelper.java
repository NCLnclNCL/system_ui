package com.android.systemui.statusbar;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.ExpandHelper;
import com.android.systemui.Gefingerpoken;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import com.coloros.systemui.notification.helper.PanelPullHelper;

/* JADX INFO: loaded from: classes2.dex */
public class DragDownHelper implements Gefingerpoken {
    private static final float RUBBERBAND_FACTOR_EXPANDABLE = 0.5f;
    private static final float RUBBERBAND_FACTOR_STATIC = 0.15f;
    private static final int SPRING_BACK_ANIMATION_LENGTH_MS = 375;
    public static final String TAG = "DragDownHelper";
    private ExpandHelper.Callback mCallback;
    private Context mContext;
    private boolean mDownOnNoneNotificationArea;
    private DragDownCallback mDragDownCallback;
    private boolean mDraggedFarEnough;
    private boolean mDraggingDown;
    private FalsingManager mFalsingManager;
    private View mHost;
    private float mInitialTouchX;
    private float mInitialTouchY;
    private float mLastHeight;
    private int mMinDragDistance;
    private ExpandableView mStartingChild;
    private final int[] mTemp2 = new int[2];
    private float mTouchSlop;

    public interface DragDownCallback {
        default boolean hasLockShowNotification() {
            return false;
        }

        boolean isFalsingCheckNeeded();

        default boolean isQsExpanded() {
            return false;
        }

        default boolean isTouchOnNotificationArea(MotionEvent motionEvent) {
            return false;
        }

        void onCrossedThreshold(boolean z);

        void onDragDownReset();

        boolean onDraggedDown(View view, int i);

        void onTouchSlopExceeded();

        void setEmptyDragAmount(float f);
    }

    public DragDownHelper(Context context, View view, ExpandHelper.Callback callback, DragDownCallback dragDownCallback) {
        this.mMinDragDistance = context.getResources().getDimensionPixelSize(R.dimen.keyguard_drag_down_min_distance);
        this.mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.mCallback = callback;
        this.mDragDownCallback = dragDownCallback;
        this.mHost = view;
        this.mFalsingManager = FalsingManagerFactory.getInstance(context);
        this.mContext = context;
    }

    @Override // com.android.systemui.Gefingerpoken
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--event: " + motionEvent);
        }
        if (interceptDragDown(motionEvent)) {
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--interceptDragDown");
            }
            if (motionEvent.getActionMasked() == 0) {
                this.mInitialTouchY = y;
                this.mInitialTouchX = x;
            }
            return false;
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mDraggedFarEnough = false;
            this.mDraggingDown = false;
            this.mStartingChild = null;
            this.mInitialTouchY = y;
            this.mInitialTouchX = x;
            this.mDownOnNoneNotificationArea = checkDownOnNoneNotificationArea(motionEvent);
        } else if (actionMasked == 2) {
            float f = y - this.mInitialTouchY;
            if (f > this.mTouchSlop && f > Math.abs(x - this.mInitialTouchX)) {
                this.mFalsingManager.onNotificatonStartDraggingDown();
                this.mDraggingDown = true;
                captureStartingChild(this.mInitialTouchX, this.mInitialTouchY);
                this.mInitialTouchY = y;
                this.mInitialTouchX = x;
                this.mDragDownCallback.onTouchSlopExceeded();
                return true;
            }
        }
        return false;
    }

    @Override // com.android.systemui.Gefingerpoken
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--mDraggingDown: " + this.mDraggingDown + "--event: " + motionEvent);
        }
        if (!this.mDraggingDown) {
            return false;
        }
        motionEvent.getX();
        float y = motionEvent.getY();
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                this.mLastHeight = y - this.mInitialTouchY;
                if (checkDragDownToLock()) {
                    return true;
                }
                captureStartingChild(this.mInitialTouchX, this.mInitialTouchY);
                ExpandableView expandableView = this.mStartingChild;
                if (expandableView != null && !this.mDownOnNoneNotificationArea) {
                    handleExpansion(this.mLastHeight, expandableView);
                } else {
                    this.mDragDownCallback.setEmptyDragAmount(this.mLastHeight);
                }
                if (this.mLastHeight > this.mMinDragDistance) {
                    if (!this.mDraggedFarEnough) {
                        this.mDraggedFarEnough = true;
                        this.mDragDownCallback.onCrossedThreshold(true);
                    }
                } else if (this.mDraggedFarEnough) {
                    this.mDraggedFarEnough = false;
                    this.mDragDownCallback.onCrossedThreshold(false);
                }
                return true;
            }
            if (actionMasked == 3) {
                if (dragDownToLock(motionEvent)) {
                    stopDragging();
                    return false;
                }
                stopDragging();
                return false;
            }
        } else {
            if (dragDownToLock(motionEvent)) {
                cancelExpansion();
                this.mDraggingDown = false;
                this.mDownOnNoneNotificationArea = false;
                return false;
            }
            if (this.mDownOnNoneNotificationArea) {
                stopDragging();
                return false;
            }
            boolean zIsFocusMode = ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).isFocusMode();
            if (!this.mFalsingManager.isUnlockingDisabled() && !isFalseTouch() && ((!ColorOSFeatureOption.isColorOSStyle() || !zIsFocusMode) && this.mDragDownCallback.onDraggedDown(this.mStartingChild, (int) (y - this.mInitialTouchY)))) {
                if (this.mStartingChild == null) {
                    cancelExpansion();
                } else if (ColorOSFeatureOption.isColorOSStyle() && ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).getDisablePullStatusBar()) {
                    stopDragging();
                } else {
                    this.mCallback.setUserLockedChild(this.mStartingChild, false);
                    this.mStartingChild = null;
                }
                this.mDraggingDown = false;
                this.mDownOnNoneNotificationArea = false;
            } else {
                stopDragging();
                return false;
            }
        }
        return false;
    }

    private boolean isFalseTouch() {
        if (this.mDragDownCallback.isFalsingCheckNeeded()) {
            return this.mFalsingManager.isFalseTouch() || !this.mDraggedFarEnough;
        }
        return false;
    }

    private void captureStartingChild(float f, float f2) {
        if (this.mStartingChild == null) {
            this.mStartingChild = findView(f, f2);
            ExpandableView expandableView = this.mStartingChild;
            if (expandableView != null) {
                this.mCallback.setUserLockedChild(expandableView, true);
            }
        }
    }

    private void handleExpansion(float f, ExpandableView expandableView) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--handleExpansion--heightDelta: " + f + "--child: " + expandableView);
        }
        float f2 = f >= 0.0f ? f : 0.0f;
        boolean zIsContentExpandable = expandableView.isContentExpandable();
        float collapsedHeight = f2 * (zIsContentExpandable ? 0.5f : RUBBERBAND_FACTOR_STATIC);
        if (zIsContentExpandable && expandableView.getCollapsedHeight() + collapsedHeight > expandableView.getMaxContentHeight()) {
            collapsedHeight -= ((expandableView.getCollapsedHeight() + collapsedHeight) - expandableView.getMaxContentHeight()) * 0.85f;
        }
        expandableView.setActualHeight((int) (expandableView.getCollapsedHeight() + collapsedHeight));
    }

    private void cancelExpansion(final ExpandableView expandableView) {
        if (expandableView.getActualHeight() == expandableView.getCollapsedHeight()) {
            this.mCallback.setUserLockedChild(expandableView, false);
            return;
        }
        ObjectAnimator objectAnimatorOfInt = ObjectAnimator.ofInt(expandableView, "actualHeight", expandableView.getActualHeight(), expandableView.getCollapsedHeight());
        objectAnimatorOfInt.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        objectAnimatorOfInt.setDuration(375L);
        objectAnimatorOfInt.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.DragDownHelper.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                DragDownHelper.this.mCallback.setUserLockedChild(expandableView, false);
            }
        });
        objectAnimatorOfInt.start();
    }

    private void cancelExpansion() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mLastHeight, 0.0f);
        valueAnimatorOfFloat.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        valueAnimatorOfFloat.setDuration(375L);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.-$$Lambda$DragDownHelper$q6x0oNk24uuvhTw3d_iOE5k6pV4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$cancelExpansion$0$DragDownHelper(valueAnimator);
            }
        });
        valueAnimatorOfFloat.start();
    }

    public /* synthetic */ void lambda$cancelExpansion$0$DragDownHelper(ValueAnimator valueAnimator) {
        this.mDragDownCallback.setEmptyDragAmount(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    private void stopDragging() {
        this.mFalsingManager.onNotificatonStopDraggingDown();
        ExpandableView expandableView = this.mStartingChild;
        if (expandableView != null && !this.mDownOnNoneNotificationArea) {
            cancelExpansion(expandableView);
            this.mStartingChild = null;
        } else {
            cancelExpansion();
        }
        this.mDraggingDown = false;
        this.mDragDownCallback.onDragDownReset();
        this.mDownOnNoneNotificationArea = false;
    }

    private ExpandableView findView(float f, float f2) {
        this.mHost.getLocationOnScreen(this.mTemp2);
        int[] iArr = this.mTemp2;
        return this.mCallback.getChildAtRawPosition(f + iArr[0], f2 + iArr[1]);
    }

    public boolean isDraggingDown() {
        return this.mDraggingDown;
    }

    private boolean interceptDragDown(MotionEvent motionEvent) {
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            return false;
        }
        DragDownCallback dragDownCallback = this.mDragDownCallback;
        if (dragDownCallback != null && dragDownCallback.isQsExpanded()) {
            return false;
        }
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        if (!keyguardUpdateMonitor.isKeyguardVisible()) {
            return false;
        }
        boolean zIsColorKeyguardLoad = keyguardUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad();
        DragDownCallback dragDownCallback2 = this.mDragDownCallback;
        return !(dragDownCallback2 != null && dragDownCallback2.isTouchOnNotificationArea(motionEvent)) && zIsColorKeyguardLoad;
    }

    private boolean checkDragDownToLock() {
        DragDownCallback dragDownCallback;
        if (!ColorOSFeatureOption.isColorOSStyle() || (dragDownCallback = this.mDragDownCallback) == null || dragDownCallback.isQsExpanded()) {
            return false;
        }
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        if (!keyguardUpdateMonitor.isKeyguardVisible() || !keyguardUpdateMonitor.getKeyguardUpdateMonitorExt().allowLockKeyguard(0)) {
            return false;
        }
        this.mDragDownCallback.setEmptyDragAmount(this.mLastHeight);
        if (this.mLastHeight > this.mMinDragDistance) {
            if (!this.mDraggedFarEnough) {
                this.mDraggedFarEnough = true;
            }
        } else if (this.mDraggedFarEnough) {
            this.mDraggedFarEnough = false;
        }
        return true;
    }

    private boolean dragDownToLock(MotionEvent motionEvent) {
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            return false;
        }
        float y = motionEvent.getY();
        if (!this.mDraggedFarEnough && y <= this.mInitialTouchY) {
            return false;
        }
        DragDownCallback dragDownCallback = this.mDragDownCallback;
        if (dragDownCallback != null && dragDownCallback.isQsExpanded()) {
            return false;
        }
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        if (keyguardUpdateMonitor.isKeyguardVisible()) {
            return keyguardUpdateMonitor.getKeyguardUpdateMonitorExt().processLockWhenTrustEnable(0);
        }
        return false;
    }

    private boolean checkDownOnNoneNotificationArea(MotionEvent motionEvent) {
        DragDownCallback dragDownCallback = this.mDragDownCallback;
        boolean z = false;
        if (!(dragDownCallback != null && dragDownCallback.hasLockShowNotification())) {
            return false;
        }
        DragDownCallback dragDownCallback2 = this.mDragDownCallback;
        if (dragDownCallback2 != null && dragDownCallback2.isTouchOnNotificationArea(motionEvent)) {
            z = true;
        }
        return !z;
    }
}
