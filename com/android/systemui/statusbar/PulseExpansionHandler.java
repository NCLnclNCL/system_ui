package com.android.systemui.statusbar;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import androidx.core.app.NotificationCompat;
import com.android.systemui.Gefingerpoken;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.phone.ShadeController;
import javax.inject.Inject;
import javax.inject.Singleton;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: PulseExpansionHandler.kt */
/* JADX INFO: loaded from: classes2.dex */
@Singleton
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0015\b\u0007\u0018\u0000 B2\u00020\u0001:\u0002BCB\u0017\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010&\u001a\u00020'H\u0002J\u0018\u0010(\u001a\u00020'2\u0006\u0010)\u001a\u00020\u000f2\u0006\u0010*\u001a\u00020\u000fH\u0002J\u001a\u0010+\u001a\u0004\u0018\u00010!2\u0006\u0010)\u001a\u00020\u000f2\u0006\u0010*\u001a\u00020\u000fH\u0002J\b\u0010,\u001a\u00020'H\u0002J\u0010\u0010-\u001a\u00020\b2\u0006\u0010.\u001a\u00020/H\u0002J\u0010\u00100\u001a\u00020\b2\u0006\u0010.\u001a\u00020/H\u0016J\u0006\u00101\u001a\u00020'J\u0010\u00102\u001a\u00020\b2\u0006\u0010.\u001a\u00020/H\u0016J\u0010\u00103\u001a\u00020'2\u0006\u00104\u001a\u00020!H\u0002J\b\u00105\u001a\u00020'H\u0002J\u0010\u00106\u001a\u00020'2\u0006\u00107\u001a\u00020\u000fH\u0002J\u000e\u00108\u001a\u00020'2\u0006\u00109\u001a\u00020\bJ\u001e\u0010:\u001a\u00020'2\u0006\u0010;\u001a\u00020\u001f2\u0006\u0010<\u001a\u00020\u00112\u0006\u0010=\u001a\u00020\u001dJ\u0018\u0010>\u001a\u00020'2\u0006\u00104\u001a\u00020!2\u0006\u0010?\u001a\u00020\bH\u0002J\u0010\u0010@\u001a\u00020'2\u0006\u0010A\u001a\u00020\u000fH\u0002R\u001e\u0010\t\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0014\u0010\u000b\u001a\u00020\b8BX\u0082\u0004¢\u0006\u0006\u001a\u0004\b\u000b\u0010\nR\u001e\u0010\f\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\nR\u000e\u0010\r\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006D"}, d2 = {"Lcom/android/systemui/statusbar/PulseExpansionHandler;", "Lcom/android/systemui/Gefingerpoken;", "context", "Landroid/content/Context;", "mWakeUpCoordinator", "Lcom/android/systemui/statusbar/notification/NotificationWakeUpCoordinator;", "(Landroid/content/Context;Lcom/android/systemui/statusbar/notification/NotificationWakeUpCoordinator;)V", "<set-?>", "", "isExpanding", "()Z", "isFalseTouch", "isWakingToShadeLocked", "mDraggedFarEnough", "mEmptyDragAmount", "", "mExpansionCallback", "Lcom/android/systemui/statusbar/PulseExpansionHandler$ExpansionCallback;", "mFalsingManager", "Lcom/android/systemui/plugins/FalsingManager;", "mInitialTouchX", "mInitialTouchY", "mMinDragDistance", "", "mPowerManager", "Landroid/os/PowerManager;", "mPulsing", "mReachedWakeUpHeight", "mShadeController", "Lcom/android/systemui/statusbar/phone/ShadeController;", "mStackScroller", "Lcom/android/systemui/statusbar/notification/stack/NotificationStackScrollLayout;", "mStartingChild", "Lcom/android/systemui/statusbar/notification/row/ExpandableView;", "mTemp2", "", "mTouchSlop", "mWakeUpHeight", "cancelExpansion", "", "captureStartingChild", "x", "y", "findView", "finishExpansion", "maybeStartExpansion", NotificationCompat.CATEGORY_EVENT, "Landroid/view/MotionEvent;", "onInterceptTouchEvent", "onStartedWakingUp", "onTouchEvent", "reset", "child", "resetClock", "setEmptyDragAmount", "amount", "setPulsing", "pulsing", "setUp", "notificationStackScroller", "expansionCallback", "shadeController", "setUserLocked", "userLocked", "updateExpansionHeight", "height", "Companion", "ExpansionCallback", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class PulseExpansionHandler implements Gefingerpoken {
    private static final float RUBBERBAND_FACTOR_STATIC = 0.25f;
    private static final int SPRING_BACK_ANIMATION_LENGTH_MS = 375;
    private boolean isExpanding;
    private boolean isWakingToShadeLocked;
    private boolean mDraggedFarEnough;
    private float mEmptyDragAmount;
    private ExpansionCallback mExpansionCallback;
    private final FalsingManager mFalsingManager;
    private float mInitialTouchX;
    private float mInitialTouchY;
    private final int mMinDragDistance;
    private final PowerManager mPowerManager;
    private boolean mPulsing;
    private boolean mReachedWakeUpHeight;
    private ShadeController mShadeController;
    private NotificationStackScrollLayout mStackScroller;
    private ExpandableView mStartingChild;
    private final int[] mTemp2;
    private final float mTouchSlop;
    private final NotificationWakeUpCoordinator mWakeUpCoordinator;
    private float mWakeUpHeight;

    /* JADX INFO: compiled from: PulseExpansionHandler.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/android/systemui/statusbar/PulseExpansionHandler$ExpansionCallback;", "", "setEmptyDragAmount", "", "amount", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public interface ExpansionCallback {
        void setEmptyDragAmount(float amount);
    }

    @Inject
    public PulseExpansionHandler(@NotNull Context context, @NotNull NotificationWakeUpCoordinator mWakeUpCoordinator) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        Intrinsics.checkParameterIsNotNull(mWakeUpCoordinator, "mWakeUpCoordinator");
        this.mWakeUpCoordinator = mWakeUpCoordinator;
        this.mTemp2 = new int[2];
        this.mMinDragDistance = context.getResources().getDimensionPixelSize(R.dimen.keyguard_drag_down_min_distance);
        ViewConfiguration viewConfiguration = ViewConfiguration.get(context);
        Intrinsics.checkExpressionValueIsNotNull(viewConfiguration, "ViewConfiguration.get(context)");
        this.mTouchSlop = viewConfiguration.getScaledTouchSlop();
        FalsingManager falsingManagerFactory = FalsingManagerFactory.getInstance(context);
        Intrinsics.checkExpressionValueIsNotNull(falsingManagerFactory, "FalsingManagerFactory.getInstance(context)");
        this.mFalsingManager = falsingManagerFactory;
        this.mPowerManager = (PowerManager) context.getSystemService(PowerManager.class);
    }

    /* JADX INFO: renamed from: isExpanding, reason: from getter */
    public final boolean getIsExpanding() {
        return this.isExpanding;
    }

    /* JADX INFO: renamed from: isWakingToShadeLocked, reason: from getter */
    public final boolean getIsWakingToShadeLocked() {
        return this.isWakingToShadeLocked;
    }

    private final boolean isFalseTouch() {
        return this.mFalsingManager.isFalseTouch();
    }

    @Override // com.android.systemui.Gefingerpoken
    public boolean onInterceptTouchEvent(@NotNull MotionEvent event) {
        Intrinsics.checkParameterIsNotNull(event, "event");
        return maybeStartExpansion(event);
    }

    private final boolean maybeStartExpansion(MotionEvent event) {
        if (!this.mPulsing) {
            return false;
        }
        float x = event.getX();
        float y = event.getY();
        int actionMasked = event.getActionMasked();
        if (actionMasked == 0) {
            this.mDraggedFarEnough = false;
            this.isExpanding = false;
            this.mStartingChild = (ExpandableView) null;
            this.mInitialTouchY = y;
            this.mInitialTouchX = x;
        } else if (actionMasked == 2) {
            float f = y - this.mInitialTouchY;
            if (f > this.mTouchSlop && f > Math.abs(x - this.mInitialTouchX)) {
                this.mFalsingManager.onStartExpandingFromPulse();
                this.isExpanding = true;
                captureStartingChild(this.mInitialTouchX, this.mInitialTouchY);
                this.mInitialTouchY = y;
                this.mInitialTouchX = x;
                this.mWakeUpHeight = this.mWakeUpCoordinator.getWakeUpHeight();
                this.mReachedWakeUpHeight = false;
                return true;
            }
        }
        return false;
    }

    @Override // com.android.systemui.Gefingerpoken
    public boolean onTouchEvent(@NotNull MotionEvent event) {
        Intrinsics.checkParameterIsNotNull(event, "event");
        if (!this.isExpanding) {
            return maybeStartExpansion(event);
        }
        float y = event.getY();
        int actionMasked = event.getActionMasked();
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                updateExpansionHeight(y - this.mInitialTouchY);
            } else if (actionMasked == 3) {
                cancelExpansion();
            }
        } else if (!this.mFalsingManager.isUnlockingDisabled() && !isFalseTouch()) {
            finishExpansion();
        } else {
            cancelExpansion();
        }
        return this.isExpanding;
    }

    private final void finishExpansion() {
        resetClock();
        ExpandableView expandableView = this.mStartingChild;
        if (expandableView != null) {
            if (expandableView == null) {
                Intrinsics.throwNpe();
            }
            setUserLocked(expandableView, false);
            this.mStartingChild = (ExpandableView) null;
        }
        this.isExpanding = false;
        this.isWakingToShadeLocked = true;
        this.mWakeUpCoordinator.setWillWakeUp(true);
        PowerManager powerManager = this.mPowerManager;
        if (powerManager == null) {
            Intrinsics.throwNpe();
        }
        powerManager.wakeUp(SystemClock.uptimeMillis(), 4, "com.android.systemui:PULSEDRAG");
        ShadeController shadeController = this.mShadeController;
        if (shadeController == null) {
            Intrinsics.throwNpe();
        }
        shadeController.goToLockedShade(this.mStartingChild);
        ExpandableView expandableView2 = this.mStartingChild;
        if (expandableView2 instanceof ExpandableNotificationRow) {
            ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) expandableView2;
            if (expandableNotificationRow == null) {
                Intrinsics.throwNpe();
            }
            expandableNotificationRow.onExpandedByGesture(true);
        }
    }

    private final void updateExpansionHeight(float height) {
        float fMax;
        float fMax2 = Math.max(height, 0.0f);
        if (!this.mReachedWakeUpHeight && height > this.mWakeUpHeight) {
            this.mReachedWakeUpHeight = true;
        }
        ExpandableView expandableView = this.mStartingChild;
        if (expandableView != null) {
            if (expandableView == null) {
                Intrinsics.throwNpe();
            }
            int iMin = Math.min((int) (expandableView.getCollapsedHeight() + fMax2), expandableView.getMaxContentHeight());
            expandableView.setActualHeight(iMin);
            fMax = Math.max(iMin, fMax2);
        } else {
            this.mWakeUpCoordinator.setNotificationsVisibleForExpansion(height > (this.mReachedWakeUpHeight ? this.mWakeUpHeight : 0.0f), true, true);
            fMax = Math.max(this.mWakeUpHeight, fMax2);
        }
        setEmptyDragAmount(this.mWakeUpCoordinator.setPulseHeight(fMax) * RUBBERBAND_FACTOR_STATIC);
    }

    private final void captureStartingChild(float x, float y) {
        if (this.mStartingChild == null) {
            this.mStartingChild = findView(x, y);
            ExpandableView expandableView = this.mStartingChild;
            if (expandableView != null) {
                if (expandableView == null) {
                    Intrinsics.throwNpe();
                }
                setUserLocked(expandableView, true);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setEmptyDragAmount(float amount) {
        this.mEmptyDragAmount = amount;
        ExpansionCallback expansionCallback = this.mExpansionCallback;
        if (expansionCallback == null) {
            Intrinsics.throwNpe();
        }
        expansionCallback.setEmptyDragAmount(amount);
    }

    private final void reset(final ExpandableView child) {
        if (child.getActualHeight() == child.getCollapsedHeight()) {
            setUserLocked(child, false);
            return;
        }
        ObjectAnimator anim = ObjectAnimator.ofInt(child, "actualHeight", child.getActualHeight(), child.getCollapsedHeight());
        Intrinsics.checkExpressionValueIsNotNull(anim, "anim");
        anim.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        anim.setDuration(SPRING_BACK_ANIMATION_LENGTH_MS);
        anim.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.PulseExpansionHandler.reset.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(@NotNull Animator animation) {
                Intrinsics.checkParameterIsNotNull(animation, "animation");
                PulseExpansionHandler.this.setUserLocked(child, false);
            }
        });
        anim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setUserLocked(ExpandableView child, boolean userLocked) {
        if (child instanceof ExpandableNotificationRow) {
            ((ExpandableNotificationRow) child).setUserLocked(userLocked);
        }
    }

    private final void resetClock() {
        ValueAnimator anim = ValueAnimator.ofFloat(this.mEmptyDragAmount, 0.0f);
        Intrinsics.checkExpressionValueIsNotNull(anim, "anim");
        anim.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        anim.setDuration(SPRING_BACK_ANIMATION_LENGTH_MS);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.PulseExpansionHandler.resetClock.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator animation) {
                PulseExpansionHandler pulseExpansionHandler = PulseExpansionHandler.this;
                Intrinsics.checkExpressionValueIsNotNull(animation, "animation");
                Object animatedValue = animation.getAnimatedValue();
                if (animatedValue == null) {
                    throw new TypeCastException("null cannot be cast to non-null type kotlin.Float");
                }
                pulseExpansionHandler.setEmptyDragAmount(((Float) animatedValue).floatValue());
            }
        });
        anim.start();
    }

    private final void cancelExpansion() {
        this.mFalsingManager.onExpansionFromPulseStopped();
        ExpandableView expandableView = this.mStartingChild;
        if (expandableView != null) {
            if (expandableView == null) {
                Intrinsics.throwNpe();
            }
            reset(expandableView);
            this.mStartingChild = (ExpandableView) null;
        } else {
            resetClock();
        }
        this.mWakeUpCoordinator.setNotificationsVisibleForExpansion(false, true, false);
        this.isExpanding = false;
    }

    private final ExpandableView findView(float x, float y) {
        NotificationStackScrollLayout notificationStackScrollLayout = this.mStackScroller;
        if (notificationStackScrollLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
        }
        notificationStackScrollLayout.getLocationOnScreen(this.mTemp2);
        int[] iArr = this.mTemp2;
        float f = x + iArr[0];
        float f2 = y + iArr[1];
        NotificationStackScrollLayout notificationStackScrollLayout2 = this.mStackScroller;
        if (notificationStackScrollLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
        }
        ExpandableView childAtRawPosition = notificationStackScrollLayout2.getChildAtRawPosition(f, f2);
        if (childAtRawPosition == null || !childAtRawPosition.isContentExpandable()) {
            return null;
        }
        return childAtRawPosition;
    }

    public final void setUp(@NotNull NotificationStackScrollLayout notificationStackScroller, @NotNull ExpansionCallback expansionCallback, @NotNull ShadeController shadeController) {
        Intrinsics.checkParameterIsNotNull(notificationStackScroller, "notificationStackScroller");
        Intrinsics.checkParameterIsNotNull(expansionCallback, "expansionCallback");
        Intrinsics.checkParameterIsNotNull(shadeController, "shadeController");
        this.mExpansionCallback = expansionCallback;
        this.mShadeController = shadeController;
        this.mStackScroller = notificationStackScroller;
    }

    public final void setPulsing(boolean pulsing) {
        this.mPulsing = pulsing;
    }

    public final void onStartedWakingUp() {
        this.isWakingToShadeLocked = false;
    }
}
