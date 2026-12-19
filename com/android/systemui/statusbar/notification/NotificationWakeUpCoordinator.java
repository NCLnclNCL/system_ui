package com.android.systemui.statusbar.notification;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.FloatProperty;
import android.view.animation.Interpolator;
import com.android.systemui.Interpolators;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.AmbientPulseManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.phone.DozeParameters;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: NotificationWakeUpCoordinator.kt */
/* JADX INFO: loaded from: classes2.dex */
@Singleton
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000g\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\u0002\n\u0002\b\u001c*\u0001\u0016\b\u0007\u0018\u00002\u00020\u00012\u00020\u0002B\u001f\b\u0007\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0006\u0010,\u001a\u00020\rJ\b\u0010-\u001a\u00020.H\u0002J\u0010\u0010/\u001a\u00020.2\u0006\u00100\u001a\u00020\u001aH\u0002J\u0018\u00101\u001a\u00020.2\u0006\u00102\u001a\u00020\u00122\u0006\u00103\u001a\u00020\u001aH\u0016J\u0018\u00104\u001a\u00020.2\u0006\u00105\u001a\u00020\r2\u0006\u00106\u001a\u00020\rH\u0016J\u0010\u00107\u001a\u00020.2\u0006\u00108\u001a\u00020\u001aH\u0016J \u00109\u001a\u00020.2\u0006\u0010:\u001a\u00020\u001a2\u0006\u0010;\u001a\u00020\u001a2\u0006\u0010<\u001a\u00020\u001aH\u0002J\u001e\u0010=\u001a\u00020.2\u0006\u0010:\u001a\u00020\u001a2\u0006\u0010;\u001a\u00020\u001a2\u0006\u0010<\u001a\u00020\u001aJ\u000e\u0010>\u001a\u00020\r2\u0006\u0010?\u001a\u00020\rJ\u000e\u0010@\u001a\u00020.2\u0006\u0010A\u001a\u00020\u001dJ\u0010\u0010B\u001a\u00020.2\u0006\u0010C\u001a\u00020\rH\u0002J\u000e\u0010D\u001a\u00020.2\u0006\u0010E\u001a\u00020\u001aJ\b\u0010F\u001a\u00020\u001aH\u0002J\u0010\u0010G\u001a\u00020.2\u0006\u0010<\u001a\u00020\u001aH\u0002J\b\u0010H\u001a\u00020.H\u0002J\u0018\u0010I\u001a\u00020.2\u0006\u0010;\u001a\u00020\u001a2\u0006\u0010<\u001a\u00020\u001aH\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00120\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0017R\u000e\u0010\u0018\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u001f\u001a\n !*\u0004\u0018\u00010 0 X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R$\u0010$\u001a\u00020\u001a2\u0006\u0010#\u001a\u00020\u001a@FX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b%\u0010&\"\u0004\b'\u0010(R$\u0010)\u001a\u00020\u001a2\u0006\u0010#\u001a\u00020\u001a@FX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b*\u0010&\"\u0004\b+\u0010(¨\u0006J"}, d2 = {"Lcom/android/systemui/statusbar/notification/NotificationWakeUpCoordinator;", "Lcom/android/systemui/statusbar/AmbientPulseManager$OnAmbientChangedListener;", "Lcom/android/systemui/plugins/statusbar/StatusBarStateController$StateListener;", "mContext", "Landroid/content/Context;", "mAmbientPulseManager", "Lcom/android/systemui/statusbar/AmbientPulseManager;", "mStatusBarStateController", "Lcom/android/systemui/plugins/statusbar/StatusBarStateController;", "(Landroid/content/Context;Lcom/android/systemui/statusbar/AmbientPulseManager;Lcom/android/systemui/plugins/statusbar/StatusBarStateController;)V", "mDarkAnimator", "Landroid/animation/ObjectAnimator;", "mDozeAmount", "", "mDozeParameters", "Lcom/android/systemui/statusbar/phone/DozeParameters;", "mEntrySetToClearWhenFinished", "", "Lcom/android/systemui/statusbar/notification/collection/NotificationEntry;", "mLinearDozeAmount", "mLinearVisibilityAmount", "mNotificationVisibility", "com/android/systemui/statusbar/notification/NotificationWakeUpCoordinator$mNotificationVisibility$1", "Lcom/android/systemui/statusbar/notification/NotificationWakeUpCoordinator$mNotificationVisibility$1;", "mNotificationVisibleAmount", "mNotificationsVisible", "", "mNotificationsVisibleForExpansion", "mStackScroller", "Lcom/android/systemui/statusbar/notification/stack/NotificationStackScrollLayout;", "mVisibilityAmount", "mVisibilityInterpolator", "Landroid/view/animation/Interpolator;", "kotlin.jvm.PlatformType", "mWakingUp", "value", "pulsing", "getPulsing", "()Z", "setPulsing", "(Z)V", "willWakeUp", "getWillWakeUp", "setWillWakeUp", "getWakeUpHeight", "handleAnimationFinished", "", "notifyAnimationStart", "awake", "onAmbientStateChanged", "entry", "isPulsing", "onDozeAmountChanged", "linear", "eased", "onDozingChanged", "isDozing", "setNotificationsVisible", "visible", "animate", "increaseSpeed", "setNotificationsVisibleForExpansion", "setPulseHeight", "height", "setStackScroller", "stackScroller", "setVisibilityAmount", "visibilityAmount", "setWakingUp", "wakingUp", "shouldAnimateVisibility", "startVisibilityAnimation", "updateDarkAmount", "updateNotificationVisibility", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class NotificationWakeUpCoordinator implements AmbientPulseManager.OnAmbientChangedListener, StatusBarStateController.StateListener {
    private final AmbientPulseManager mAmbientPulseManager;
    private final Context mContext;
    private ObjectAnimator mDarkAnimator;
    private float mDozeAmount;
    private final DozeParameters mDozeParameters;
    private final Set<NotificationEntry> mEntrySetToClearWhenFinished;
    private float mLinearDozeAmount;
    private float mLinearVisibilityAmount;
    private final NotificationWakeUpCoordinator$mNotificationVisibility$1 mNotificationVisibility;
    private float mNotificationVisibleAmount;
    private boolean mNotificationsVisible;
    private boolean mNotificationsVisibleForExpansion;
    private NotificationStackScrollLayout mStackScroller;
    private final StatusBarStateController mStatusBarStateController;
    private float mVisibilityAmount;
    private Interpolator mVisibilityInterpolator;
    private boolean mWakingUp;
    private boolean pulsing;
    private boolean willWakeUp;

    /* JADX WARN: Type inference failed for: r2v1, types: [com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator$mNotificationVisibility$1] */
    @Inject
    public NotificationWakeUpCoordinator(@NotNull Context mContext, @NotNull AmbientPulseManager mAmbientPulseManager, @NotNull StatusBarStateController mStatusBarStateController) {
        Intrinsics.checkParameterIsNotNull(mContext, "mContext");
        Intrinsics.checkParameterIsNotNull(mAmbientPulseManager, "mAmbientPulseManager");
        Intrinsics.checkParameterIsNotNull(mStatusBarStateController, "mStatusBarStateController");
        this.mContext = mContext;
        this.mAmbientPulseManager = mAmbientPulseManager;
        this.mStatusBarStateController = mStatusBarStateController;
        final String str = "notificationVisibility";
        this.mNotificationVisibility = new FloatProperty<NotificationWakeUpCoordinator>(str) { // from class: com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator$mNotificationVisibility$1
            @Override // android.util.FloatProperty
            public void setValue(@NotNull NotificationWakeUpCoordinator coordinator, float value) {
                Intrinsics.checkParameterIsNotNull(coordinator, "coordinator");
                coordinator.setVisibilityAmount(value);
            }

            @Override // android.util.Property
            @Nullable
            public Float get(@NotNull NotificationWakeUpCoordinator coordinator) {
                Intrinsics.checkParameterIsNotNull(coordinator, "coordinator");
                return Float.valueOf(coordinator.mLinearVisibilityAmount);
            }
        };
        this.mVisibilityInterpolator = Interpolators.FAST_OUT_SLOW_IN_REVERSE;
        this.mEntrySetToClearWhenFinished = new LinkedHashSet();
        this.mAmbientPulseManager.addListener(this);
        this.mStatusBarStateController.addCallback(this);
        DozeParameters dozeParameters = DozeParameters.getInstance(this.mContext);
        Intrinsics.checkExpressionValueIsNotNull(dozeParameters, "DozeParameters.getInstance(mContext)");
        this.mDozeParameters = dozeParameters;
    }

    public final boolean getWillWakeUp() {
        return this.willWakeUp;
    }

    public final void setWillWakeUp(boolean z) {
        if (z && this.mDozeAmount == 0.0f) {
            return;
        }
        this.willWakeUp = z;
    }

    public final boolean getPulsing() {
        return this.pulsing;
    }

    public final void setPulsing(boolean z) {
        this.pulsing = z;
        if (z) {
            updateNotificationVisibility(shouldAnimateVisibility(), false);
        }
    }

    public final void setStackScroller(@NotNull NotificationStackScrollLayout stackScroller) {
        Intrinsics.checkParameterIsNotNull(stackScroller, "stackScroller");
        this.mStackScroller = stackScroller;
    }

    public final void setNotificationsVisibleForExpansion(boolean visible, boolean animate, boolean increaseSpeed) {
        this.mNotificationsVisibleForExpansion = visible;
        updateNotificationVisibility(animate, increaseSpeed);
        if (visible || !this.mNotificationsVisible) {
            return;
        }
        this.mAmbientPulseManager.releaseAllImmediately();
    }

    private final void updateNotificationVisibility(boolean animate, boolean increaseSpeed) {
        boolean z = (this.mNotificationsVisibleForExpansion || this.mAmbientPulseManager.hasNotifications()) && this.pulsing;
        if (z || !this.mNotificationsVisible || (!(this.mWakingUp || this.willWakeUp) || this.mDozeAmount == 0.0f)) {
            setNotificationsVisible(z, animate, increaseSpeed);
        }
    }

    private final void setNotificationsVisible(boolean visible, boolean animate, boolean increaseSpeed) {
        if (this.mNotificationsVisible == visible) {
            return;
        }
        this.mNotificationsVisible = visible;
        ObjectAnimator objectAnimator = this.mDarkAnimator;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        if (animate) {
            notifyAnimationStart(visible);
            startVisibilityAnimation(increaseSpeed);
        } else {
            setVisibilityAmount(visible ? 1.0f : 0.0f);
        }
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozeAmountChanged(float linear, float eased) {
        if (linear != 1.0f && linear != 0.0f) {
            float f = this.mLinearDozeAmount;
            if (f == 0.0f || f == 1.0f) {
                notifyAnimationStart(this.mLinearDozeAmount == 1.0f);
            }
        }
        this.mLinearDozeAmount = linear;
        this.mDozeAmount = eased;
        NotificationStackScrollLayout notificationStackScrollLayout = this.mStackScroller;
        if (notificationStackScrollLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
        }
        notificationStackScrollLayout.setDozeAmount(this.mDozeAmount);
        updateDarkAmount();
        if (linear == 0.0f) {
            setNotificationsVisible(false, false, false);
            setNotificationsVisibleForExpansion(false, false, false);
        }
    }

    private final void startVisibilityAnimation(boolean increaseSpeed) {
        Interpolator interpolator;
        float f = this.mNotificationVisibleAmount;
        if (f == 0.0f || f == 1.0f) {
            if (this.mNotificationsVisible) {
                interpolator = Interpolators.TOUCH_RESPONSE;
            } else {
                interpolator = Interpolators.FAST_OUT_SLOW_IN_REVERSE;
            }
            this.mVisibilityInterpolator = interpolator;
        }
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this, this.mNotificationVisibility, this.mNotificationsVisible ? 1.0f : 0.0f);
        objectAnimatorOfFloat.setInterpolator(Interpolators.LINEAR);
        long j = 500;
        if (increaseSpeed) {
            j = (long) (j / 1.5f);
        }
        objectAnimatorOfFloat.setDuration(j);
        objectAnimatorOfFloat.start();
        this.mDarkAnimator = objectAnimatorOfFloat;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setVisibilityAmount(float visibilityAmount) {
        this.mLinearVisibilityAmount = visibilityAmount;
        this.mVisibilityAmount = this.mVisibilityInterpolator.getInterpolation(visibilityAmount);
        handleAnimationFinished();
        updateDarkAmount();
    }

    private final void handleAnimationFinished() {
        if (this.mLinearDozeAmount == 0.0f || this.mLinearVisibilityAmount == 0.0f) {
            Iterator<T> it = this.mEntrySetToClearWhenFinished.iterator();
            while (it.hasNext()) {
                ((NotificationEntry) it.next()).setAmbientGoingAway(false);
            }
            this.mEntrySetToClearWhenFinished.clear();
        }
    }

    public final float getWakeUpHeight() {
        NotificationStackScrollLayout notificationStackScrollLayout = this.mStackScroller;
        if (notificationStackScrollLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
        }
        return notificationStackScrollLayout.getPulseHeight();
    }

    private final void updateDarkAmount() {
        float fMin = Math.min(1.0f - this.mLinearVisibilityAmount, this.mLinearDozeAmount);
        float fMin2 = Math.min(1.0f - this.mVisibilityAmount, this.mDozeAmount);
        NotificationStackScrollLayout notificationStackScrollLayout = this.mStackScroller;
        if (notificationStackScrollLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
        }
        notificationStackScrollLayout.setDarkAmount(fMin, fMin2);
    }

    private final void notifyAnimationStart(boolean awake) {
        NotificationStackScrollLayout notificationStackScrollLayout = this.mStackScroller;
        if (notificationStackScrollLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
        }
        notificationStackScrollLayout.notifyDarkAnimationStart(!awake);
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozingChanged(boolean isDozing) {
        if (isDozing) {
            setNotificationsVisible(false, false, false);
        }
    }

    public final float setPulseHeight(float height) {
        NotificationStackScrollLayout notificationStackScrollLayout = this.mStackScroller;
        if (notificationStackScrollLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
        }
        return notificationStackScrollLayout.setPulseHeight(height);
    }

    public final void setWakingUp(boolean wakingUp) {
        setWillWakeUp(false);
        this.mWakingUp = wakingUp;
        if (wakingUp && this.mNotificationsVisible && !this.mNotificationsVisibleForExpansion) {
            NotificationStackScrollLayout notificationStackScrollLayout = this.mStackScroller;
            if (notificationStackScrollLayout == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mStackScroller");
            }
            notificationStackScrollLayout.wakeUpFromPulse();
        }
    }

    @Override // com.android.systemui.statusbar.AmbientPulseManager.OnAmbientChangedListener
    public void onAmbientStateChanged(@NotNull NotificationEntry entry, boolean isPulsing) {
        Intrinsics.checkParameterIsNotNull(entry, "entry");
        boolean zShouldAnimateVisibility = shouldAnimateVisibility();
        if (isPulsing) {
            if (this.mEntrySetToClearWhenFinished.contains(entry)) {
                this.mEntrySetToClearWhenFinished.remove(entry);
                entry.setAmbientGoingAway(false);
            }
        } else if (this.mLinearDozeAmount != 0.0f && this.mLinearVisibilityAmount != 0.0f) {
            if (entry.isRowDismissed()) {
                zShouldAnimateVisibility = false;
            } else if (!this.mWakingUp && !this.willWakeUp) {
                entry.setAmbientGoingAway(true);
                this.mEntrySetToClearWhenFinished.add(entry);
            }
        }
        updateNotificationVisibility(zShouldAnimateVisibility, false);
    }

    private final boolean shouldAnimateVisibility() {
        return this.mDozeParameters.getAlwaysOn() && !this.mDozeParameters.getDisplayNeedsBlanking();
    }
}
