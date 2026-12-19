package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.StatsLog;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.view.WindowManagerGlobal;
import com.android.internal.util.LatencyTracker;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardSecurityModel;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.keyguard.ViewMediatorCallback;
import com.android.systemui.DejankUtils;
import com.android.systemui.Dependency;
import com.android.systemui.SystemUIFactory;
import com.android.systemui.dock.DockManager;
import com.android.systemui.keyguard.DismissCallbackRegistry;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.statusbar.CrossFadeHelper;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.RemoteInputController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.KeyguardMonitorImpl;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.keyguard.helper.LockIconHelper;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.security.KeyguardFlingDetector;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.io.PrintWriter;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarKeyguardViewManager implements RemoteInputController.Callback, StatusBarStateController.StateListener, ConfigurationController.ConfigurationListener, NotificationPanelView.PanelExpansionListener, NavigationModeController.ModeChangedListener {
    private static final long HIDE_TIMING_CORRECTION_MS = -48;
    private static final long KEYGUARD_DISMISS_DURATION_LOCKED = 2000;
    private static final long NAV_BAR_SHOW_DELAY_BOUNCER = 320;
    private static String TAG = "StatusBarKeyguardViewManager";
    private static final long WAKE_AND_UNLOCK_SCRIM_FADEOUT_DURATION_MS = 200;
    private ActivityStarter.OnDismissAction mAfterKeyguardGoneAction;
    private BiometricUnlockController mBiometricUnlockController;
    protected KeyguardBouncer mBouncer;
    private ViewGroup mContainer;
    protected final Context mContext;
    private final DockManager mDockManager;
    private boolean mDozing;
    private boolean mGesturalNav;
    private boolean mGoingToSleepVisibleNotOccluded;
    private boolean mIsDocked;
    private int mLastBiometricMode;
    private boolean mLastBouncerDismissible;
    private boolean mLastBouncerShowing;
    private boolean mLastDozing;
    private boolean mLastGesturalNav;
    private boolean mLastIsDocked;
    private boolean mLastLockVisible;
    protected boolean mLastOccluded;
    private boolean mLastPulsing;
    protected boolean mLastRemoteInputActive;
    protected boolean mLastShowing;
    private ViewGroup mLockIconContainer;
    protected LockPatternUtils mLockPatternUtils;
    private NotificationPanelView mNotificationPanelView;
    protected boolean mOccluded;
    private DismissWithActionRequest mPendingWakeupAction;
    private boolean mPulsing;
    protected boolean mRemoteInputActive;
    protected boolean mShowing;
    protected StatusBar mStatusBar;
    protected ViewMediatorCallback mViewMediatorCallback;
    private final KeyguardBouncer.BouncerExpansionCallback mExpansionCallback = new KeyguardBouncer.BouncerExpansionCallback() { // from class: com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager.1
        @Override // com.android.systemui.statusbar.phone.KeyguardBouncer.BouncerExpansionCallback
        public void onFullyShown() {
            StatusBarKeyguardViewManager.this.updateStates();
            StatusBarKeyguardViewManager.this.mStatusBar.wakeUpIfDozing(SystemClock.uptimeMillis(), StatusBarKeyguardViewManager.this.mContainer, "BOUNCER_VISIBLE");
            StatusBarKeyguardViewManager.this.updateLockIcon();
        }

        @Override // com.android.systemui.statusbar.phone.KeyguardBouncer.BouncerExpansionCallback
        public void onStartingToHide() {
            StatusBarKeyguardViewManager.this.updateStates();
        }

        @Override // com.android.systemui.statusbar.phone.KeyguardBouncer.BouncerExpansionCallback
        public void onStartingToShow() {
            StatusBarKeyguardViewManager.this.updateLockIcon();
            if (ColorOSFeatureOption.isColorOSStyle()) {
                LockIconHelper.getInstance(StatusBarKeyguardViewManager.this.mContext).hideTips();
            }
        }

        @Override // com.android.systemui.statusbar.phone.KeyguardBouncer.BouncerExpansionCallback
        public void onFullyHidden() {
            StatusBarKeyguardViewManager.this.updateStates();
            StatusBarKeyguardViewManager.this.updateLockIcon();
        }
    };
    private final DockManager.DockEventListener mDockEventListener = new DockManager.DockEventListener() { // from class: com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager.2
        @Override // com.android.systemui.dock.DockManager.DockEventListener
        public void onEvent(int i) {
            boolean zIsDocked = StatusBarKeyguardViewManager.this.mDockManager.isDocked();
            if (zIsDocked == StatusBarKeyguardViewManager.this.mIsDocked) {
                return;
            }
            StatusBarKeyguardViewManager.this.mIsDocked = zIsDocked;
            StatusBarKeyguardViewManager.this.updateStates();
        }
    };
    private NotificationPanelView.BottomAreaExpansionListener mBottomAreaExpansionListener = new NotificationPanelView.BottomAreaExpansionListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarKeyguardViewManager$Y6PZvneFKtW-FZxobcK6ZRGqJh0
        @Override // com.android.systemui.statusbar.phone.NotificationPanelView.BottomAreaExpansionListener
        public final void onCameraExpansionChanged(Context context, boolean z) {
            this.f$0.lambda$new$0$StatusBarKeyguardViewManager(context, z);
        }
    };
    protected boolean mFirstUpdate = true;
    private final ArrayList<Runnable> mAfterKeyguardGoneRunnables = new ArrayList<>();
    private final KeyguardMonitorImpl mKeyguardMonitor = (KeyguardMonitorImpl) Dependency.get(KeyguardMonitor.class);
    private final NotificationMediaManager mMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);
    private final StatusBarStateController mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
    private final KeyguardUpdateMonitorCallback mUpdateMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager.3
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onEmergencyCallAction() {
            if (StatusBarKeyguardViewManager.this.mOccluded) {
                StatusBarKeyguardViewManager.this.reset(true);
            }
        }
    };
    private Runnable mMakeNavigationBarVisibleRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager.7
        @Override // java.lang.Runnable
        public void run() {
        }
    };
    private final StatusBarWindowController mStatusBarWindowController = (StatusBarWindowController) Dependency.get(StatusBarWindowController.class);

    public void onCancelClicked() {
    }

    public void onScreenTurnedOn() {
    }

    public void onScreenTurningOn() {
    }

    public void onStartedWakingUp() {
    }

    protected boolean shouldDestroyViewOnReset() {
        return false;
    }

    public /* synthetic */ void lambda$new$0$StatusBarKeyguardViewManager(Context context, boolean z) {
        KgdLogUtil.normal(TAG, "onCameraExpansionChanged, isStartSwipe = " + z);
        updateLockIcon();
        if (z) {
            KeyguardUpdateMonitor.getInstance(context).stopListeningForFaceUnlock(true);
        }
    }

    public StatusBarKeyguardViewManager(Context context, ViewMediatorCallback viewMediatorCallback, LockPatternUtils lockPatternUtils) {
        this.mContext = context;
        this.mViewMediatorCallback = viewMediatorCallback;
        this.mLockPatternUtils = lockPatternUtils;
        KeyguardUpdateMonitor.getInstance(context).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        this.mStatusBarStateController.addCallback(this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        this.mGesturalNav = QuickStepContract.isGesturalMode(((NavigationModeController) Dependency.get(NavigationModeController.class)).addListener(this));
        this.mDockManager = (DockManager) Dependency.get(DockManager.class);
        DockManager dockManager = this.mDockManager;
        if (dockManager != null) {
            dockManager.addListener(this.mDockEventListener);
            this.mIsDocked = this.mDockManager.isDocked();
        }
    }

    public void registerStatusBar(StatusBar statusBar, ViewGroup viewGroup, NotificationPanelView notificationPanelView, BiometricUnlockController biometricUnlockController, DismissCallbackRegistry dismissCallbackRegistry, ViewGroup viewGroup2) {
        this.mStatusBar = statusBar;
        this.mContainer = viewGroup;
        this.mLockIconContainer = viewGroup2;
        ViewGroup viewGroup3 = this.mLockIconContainer;
        if (viewGroup3 != null) {
            this.mLastLockVisible = viewGroup3.getVisibility() == 0;
        }
        this.mBiometricUnlockController = biometricUnlockController;
        this.mBouncer = SystemUIFactory.getInstance().createKeyguardBouncer(this.mContext, this.mViewMediatorCallback, this.mLockPatternUtils, viewGroup, dismissCallbackRegistry, this.mExpansionCallback);
        this.mNotificationPanelView = notificationPanelView;
        this.mNotificationPanelView.setKeyguardFlingListener(new KeyguardFlingDetector.OnKeyguardFlingListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarKeyguardViewManager$tiYSEBcPMZELUPP_hy4xDIGvK0E
            @Override // com.coloros.systemui.keyguard.security.KeyguardFlingDetector.OnKeyguardFlingListener
            public final void onKeyguardFling(float f, float f2) {
                this.f$0.lambda$registerStatusBar$1$StatusBarKeyguardViewManager(f, f2);
            }
        });
        notificationPanelView.setExpansionListener(this);
        notificationPanelView.setBottomAreaExpansionListener(this.mBottomAreaExpansionListener);
    }

    public /* synthetic */ void lambda$registerStatusBar$1$StatusBarKeyguardViewManager(float f, float f2) {
        if (this.mBouncer.mKeyguardView != null) {
            this.mBouncer.mKeyguardView.onFling(f, f2);
        }
    }

    @Override // com.android.systemui.statusbar.phone.NotificationPanelView.PanelExpansionListener
    public void onPanelExpansionChanged(float f, boolean z) {
        if (this.mNotificationPanelView.isUnlockHintRunning()) {
            this.mBouncer.setExpansion(1.0f);
            return;
        }
        if (bouncerNeedsScrimming()) {
            this.mBouncer.setExpansion(0.0f);
            return;
        }
        if (this.mShowing) {
            if (!isWakeAndUnlocking() && !this.mStatusBar.isInLaunchTransition()) {
                this.mBouncer.setExpansion(f);
            }
            if (f == 1.0f || !z || !this.mStatusBar.isKeyguardCurrentlySecure() || this.mBouncer.isShowing() || this.mBouncer.isAnimatingAway()) {
                return;
            }
            this.mBouncer.show(false, false);
            return;
        }
        if (this.mPulsing && f == 0.0f) {
            this.mStatusBar.wakeUpIfDozing(SystemClock.uptimeMillis(), this.mContainer, "BOUNCER_VISIBLE");
        }
    }

    @Override // com.android.systemui.statusbar.phone.NotificationPanelView.PanelExpansionListener
    public void onQsExpansionChanged(float f) {
        updateLockIcon();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLockIcon() {
        if (this.mLockIconContainer == null) {
            return;
        }
        boolean z = (this.mBouncer.isShowing() || (this.mStatusBarStateController.getState() == 1 && !this.mNotificationPanelView.isQsExpanded())) && !this.mBouncer.isAnimatingAway() && !LockDeadUtil.isLockDeadState() && isShowingLockIcon();
        if (this.mLastLockVisible != z) {
            this.mLastLockVisible = z;
            if (z) {
                KgdLogUtil.normal(TAG, "updateLockIcon, lockicon fade in");
                CrossFadeHelper.fadeIn(this.mLockIconContainer, 220L, 0);
                return;
            }
            KgdLogUtil.normal(TAG, "updateLockIcon, lockicon fade out");
            if (ColorOSFeatureOption.isColorOSStyle()) {
                CrossFadeHelper.fadeOut(this.mLockIconContainer, 0L, 0, null);
            } else {
                CrossFadeHelper.fadeOut(this.mLockIconContainer, 110L, 0, null);
            }
        }
    }

    public void show(Bundle bundle) {
        this.mShowing = true;
        this.mStatusBarWindowController.setKeyguardShowing(true);
        KeyguardMonitorImpl keyguardMonitorImpl = this.mKeyguardMonitor;
        keyguardMonitorImpl.notifyKeyguardState(this.mShowing, keyguardMonitorImpl.isSecure(), this.mKeyguardMonitor.isOccluded());
        reset(true);
        StatsLog.write(62, 2);
    }

    protected void showBouncerOrKeyguard(boolean z) {
        if (this.mBouncer.needsFullscreenBouncer() && !this.mDozing) {
            this.mStatusBar.hideKeyguard();
            this.mBouncer.show(true);
        } else {
            this.mStatusBar.showKeyguard();
            if (z) {
                hideBouncer(shouldDestroyViewOnReset());
                this.mBouncer.prepare();
            }
        }
        updateStates();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideBouncer(boolean z) {
        KeyguardBouncer keyguardBouncer = this.mBouncer;
        if (keyguardBouncer == null) {
            return;
        }
        keyguardBouncer.hide(z);
        cancelPendingWakeupAction();
    }

    public void showBouncer(boolean z) {
        KeyguardBouncer keyguardBouncer;
        KeyguardBouncer keyguardBouncer2 = this.mBouncer;
        if (keyguardBouncer2 != null && keyguardBouncer2.isShowing()) {
            KgdLogUtil.normal(TAG, "Bouncer is showing");
        }
        if (this.mShowing && (keyguardBouncer = this.mBouncer) != null && !keyguardBouncer.isShowing()) {
            this.mBouncer.show(false, z);
        }
        updateStates();
    }

    public void dismissWithAction(ActivityStarter.OnDismissAction onDismissAction, Runnable runnable, boolean z) {
        dismissWithAction(onDismissAction, runnable, z, null);
    }

    public void dismissWithAction(ActivityStarter.OnDismissAction onDismissAction, Runnable runnable, boolean z, String str) {
        if (this.mShowing) {
            cancelPendingWakeupAction();
            if (this.mDozing && !isWakeAndUnlocking()) {
                this.mPendingWakeupAction = new DismissWithActionRequest(onDismissAction, runnable, z, str);
                return;
            } else if (!z) {
                this.mBouncer.showWithDismissAction(onDismissAction, runnable);
            } else {
                this.mAfterKeyguardGoneAction = onDismissAction;
                this.mBouncer.show(false);
            }
        }
        updateStates();
    }

    private boolean isWakeAndUnlocking() {
        int mode = this.mBiometricUnlockController.getMode();
        return mode == 1 || mode == 2;
    }

    public void addAfterKeyguardGoneRunnable(Runnable runnable) {
        this.mAfterKeyguardGoneRunnables.add(runnable);
    }

    public void reset(boolean z) {
        if (this.mShowing) {
            if (this.mOccluded && !this.mDozing) {
                this.mStatusBar.hideKeyguard();
                if (z || this.mBouncer.needsFullscreenBouncer()) {
                    hideBouncer(false);
                }
            } else {
                showBouncerOrKeyguard(z);
            }
            KeyguardUpdateMonitor.getInstance(this.mContext).sendKeyguardReset();
            updateStates();
        }
    }

    public boolean isGoingToSleepVisibleNotOccluded() {
        return this.mGoingToSleepVisibleNotOccluded;
    }

    public void onStartedGoingToSleep() {
        this.mGoingToSleepVisibleNotOccluded = isShowing() && !isOccluded();
    }

    public void onFinishedGoingToSleep() {
        this.mGoingToSleepVisibleNotOccluded = false;
        this.mBouncer.onScreenTurnedOff();
    }

    @Override // com.android.systemui.statusbar.RemoteInputController.Callback
    public void onRemoteInputActive(boolean z) {
        this.mRemoteInputActive = z;
        updateStates();
    }

    private void setDozing(boolean z) {
        if (this.mDozing != z) {
            this.mDozing = z;
            if (z || this.mBouncer.needsFullscreenBouncer() || this.mOccluded) {
                reset(z);
            }
            updateStates();
            if (z) {
                return;
            }
            launchPendingWakeupAction();
        }
    }

    public void setPulsing(boolean z) {
        if (this.mPulsing != z) {
            this.mPulsing = z;
            updateStates();
        }
    }

    public void setNeedsInput(boolean z) {
        this.mStatusBarWindowController.setKeyguardNeedsInput(z);
    }

    public boolean isUnlockWithWallpaper() {
        return this.mStatusBarWindowController.isShowingWallpaper();
    }

    public void setOccluded(boolean z, boolean z2) {
        this.mStatusBar.setOccluded(z);
        if (z && !this.mOccluded && this.mShowing) {
            StatsLog.write(62, 3);
            if (this.mStatusBar.isInLaunchTransition()) {
                this.mOccluded = true;
                this.mStatusBar.fadeKeyguardAfterLaunchTransition(null, new Runnable() { // from class: com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager.4
                    @Override // java.lang.Runnable
                    public void run() {
                        StatusBarKeyguardViewManager.this.mStatusBarWindowController.setKeyguardOccluded(StatusBarKeyguardViewManager.this.mOccluded);
                        StatusBarKeyguardViewManager.this.reset(true);
                    }
                });
                return;
            }
        } else if (!z && this.mOccluded && this.mShowing) {
            StatsLog.write(62, 2);
        }
        boolean z3 = !this.mOccluded && z;
        this.mOccluded = z;
        if (this.mShowing) {
            this.mMediaManager.updateMediaMetaData(false, z2 && !z);
        }
        this.mStatusBarWindowController.setKeyguardOccluded(z);
        if (!this.mDozing) {
            reset(z3);
        }
        if (!z2 || z || !this.mShowing || this.mBouncer.isShowing()) {
            return;
        }
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            this.mStatusBar.animateKeyguardUnoccluding();
        } else {
            this.mStatusBar.noneAnimateKeyguardUnOccluding();
        }
    }

    public boolean isOccluded() {
        return this.mOccluded;
    }

    public void startPreHideAnimation(Runnable runnable) {
        if (this.mBouncer.isShowing()) {
            this.mBouncer.startPreHideAnimation(runnable);
            this.mNotificationPanelView.onBouncerPreHideAnimation();
        } else if (runnable != null) {
            runnable.run();
        }
        this.mNotificationPanelView.blockExpansionForCurrentTouch();
        KgdLogUtil.normal(TAG, "startPreHideAnimation, pre hide lockicon");
        updateLockIcon();
    }

    public void hide(long j, long j2) {
        long j3;
        long j4;
        this.mShowing = false;
        KeyguardMonitorImpl keyguardMonitorImpl = this.mKeyguardMonitor;
        keyguardMonitorImpl.notifyKeyguardState(this.mShowing, keyguardMonitorImpl.isSecure(), this.mKeyguardMonitor.isOccluded());
        launchPendingWakeupAction();
        long j5 = KeyguardUpdateMonitor.getInstance(this.mContext).needsSlowUnlockTransition() ? KEYGUARD_DISMISS_DURATION_LOCKED : j2;
        long jMax = Math.max(0L, (j + HIDE_TIMING_CORRECTION_MS) - SystemClock.uptimeMillis());
        if (this.mStatusBar.isInLaunchTransition()) {
            this.mStatusBar.fadeKeyguardAfterLaunchTransition(new Runnable() { // from class: com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager.5
                @Override // java.lang.Runnable
                public void run() {
                    StatusBarKeyguardViewManager.this.mStatusBarWindowController.setKeyguardShowing(false);
                    StatusBarKeyguardViewManager.this.mStatusBarWindowController.setKeyguardFadingAway(true);
                    StatusBarKeyguardViewManager.this.hideBouncer(true);
                    StatusBarKeyguardViewManager.this.updateStates();
                }
            }, new Runnable() { // from class: com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager.6
                @Override // java.lang.Runnable
                public void run() {
                    StatusBarKeyguardViewManager.this.mStatusBar.hideKeyguard();
                    StatusBarKeyguardViewManager.this.mStatusBarWindowController.setKeyguardFadingAway(false);
                    StatusBarKeyguardViewManager.this.mViewMediatorCallback.keyguardGone();
                    StatusBarKeyguardViewManager.this.mStatusBar.finishKeyguardFadingAway();
                    StatusBarKeyguardViewManager.this.executeAfterKeyguardGoneAction();
                }
            });
        } else {
            executeAfterKeyguardGoneAction();
            boolean z = this.mBiometricUnlockController.getMode() == 2;
            if (z) {
                j3 = 240;
                j4 = 0;
            } else {
                j3 = j5;
                j4 = jMax;
            }
            this.mStatusBar.setKeyguardFadingAway(j, j4, j3);
            this.mBiometricUnlockController.startKeyguardFadingAway();
            hideBouncer(true);
            if (z) {
                this.mStatusBar.fadeKeyguardWhilePulsing();
                wakeAndUnlockDejank();
            } else if (!this.mStatusBar.hideKeyguard()) {
                this.mStatusBarWindowController.setKeyguardFadingAway(true);
                this.mStatusBar.updateScrimController();
                wakeAndUnlockDejank();
            } else {
                this.mStatusBar.finishKeyguardFadingAway();
                this.mBiometricUnlockController.finishKeyguardFadingAway();
            }
            updateStates();
            this.mStatusBarWindowController.setKeyguardShowing(false);
            this.mViewMediatorCallback.keyguardGone();
        }
        StatsLog.write(62, 1);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onDensityOrFontScaleChanged() {
        if (ColorOSFeatureOption.isColorOSStyle() && KeyguardVerifyManager.getInstance(this.mContext).isSystemReboot()) {
            KgdLogUtil.normal(TAG, "onDensityOrFontScaleChanged(), reboot, return.");
        } else {
            hideBouncer(true);
        }
    }

    @Override // com.android.systemui.statusbar.phone.NavigationModeController.ModeChangedListener
    public void onNavigationModeChanged(int i) {
        boolean zIsGesturalMode = QuickStepContract.isGesturalMode(i);
        if (zIsGesturalMode != this.mGesturalNav) {
            this.mGesturalNav = zIsGesturalMode;
            updateStates();
        }
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        if (ColorOSFeatureOption.isColorOSStyle() && KeyguardUtils.isSystemFbeMode(this.mContext)) {
            KgdLogUtil.normal(TAG, "onThemeChanged(), fbe mode, return.");
            return;
        }
        KeyguardBouncer keyguardBouncer = this.mBouncer;
        boolean z = keyguardBouncer != null && keyguardBouncer.isScrimmed();
        KgdLogUtil.normal(TAG, "onThemeChanged()");
        hideBouncer(true);
        KeyguardBouncer keyguardBouncer2 = this.mBouncer;
        if (keyguardBouncer2 == null || !this.mShowing) {
            return;
        }
        keyguardBouncer2.prepare();
        if (this.mBouncer.needUpdateVisibility()) {
            this.mBouncer.setIsScrimmed(z);
            updateStates();
        }
    }

    public void onKeyguardFadedAway() {
        this.mStatusBarWindowController.setKeyguardFadingAway(false);
        this.mStatusBar.finishKeyguardFadingAway();
        this.mBiometricUnlockController.finishKeyguardFadingAway();
        WindowManagerGlobal.getInstance().trimMemory(20);
    }

    private void wakeAndUnlockDejank() {
        if (this.mBiometricUnlockController.getMode() == 1 && LatencyTracker.isEnabled(this.mContext)) {
            DejankUtils.postAfterTraversal(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBarKeyguardViewManager$XRsOnWxv12BKxUKkss4dZ7wyV94
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$wakeAndUnlockDejank$2$StatusBarKeyguardViewManager();
                }
            });
        }
    }

    public /* synthetic */ void lambda$wakeAndUnlockDejank$2$StatusBarKeyguardViewManager() {
        LatencyTracker.getInstance(this.mContext).onActionEnd(2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executeAfterKeyguardGoneAction() {
        ActivityStarter.OnDismissAction onDismissAction = this.mAfterKeyguardGoneAction;
        if (onDismissAction != null) {
            onDismissAction.onDismiss();
            this.mAfterKeyguardGoneAction = null;
        }
        for (int i = 0; i < this.mAfterKeyguardGoneRunnables.size(); i++) {
            this.mAfterKeyguardGoneRunnables.get(i).run();
        }
        this.mAfterKeyguardGoneRunnables.clear();
    }

    public void dismissAndCollapse() {
        this.mStatusBar.executeRunnableDismissingKeyguard(null, null, true, false, true);
    }

    public boolean isSecure() {
        return this.mBouncer.isSecure();
    }

    public boolean isShowing() {
        return this.mShowing;
    }

    public boolean onBackPressed(boolean z) {
        if (!this.mBouncer.isShowing()) {
            return false;
        }
        this.mStatusBar.endAffordanceLaunch();
        if (this.mBouncer.isScrimmed() && !this.mBouncer.needsFullscreenBouncer()) {
            hideBouncer(false);
            updateStates();
            return true;
        }
        reset(z);
        return true;
    }

    public boolean isBouncerShowing() {
        return this.mBouncer.isShowing();
    }

    public boolean isBouncerPartiallyVisible() {
        return this.mBouncer.isPartiallyVisible();
    }

    public boolean isFullscreenBouncer() {
        return this.mBouncer.isFullscreenBouncer();
    }

    private long getNavBarShowDelay() {
        if (this.mKeyguardMonitor.isKeyguardFadingAway()) {
            return this.mKeyguardMonitor.getKeyguardFadingAwayDelay();
        }
        if (this.mBouncer.isShowing()) {
            return NAV_BAR_SHOW_DELAY_BOUNCER;
        }
        return 0L;
    }

    protected void updateStates() {
        int systemUiVisibility = this.mContainer.getSystemUiVisibility();
        boolean z = this.mShowing;
        boolean zIsShowing = this.mBouncer.isShowing();
        boolean z2 = !this.mBouncer.isFullscreenBouncer();
        boolean z3 = this.mRemoteInputActive;
        if ((z2 || !z || z3) != (this.mLastBouncerDismissible || !this.mLastShowing || this.mLastRemoteInputActive) || this.mFirstUpdate) {
            if (z2 || !z || z3) {
                this.mContainer.setSystemUiVisibility(systemUiVisibility & (-4194305));
            } else {
                this.mContainer.setSystemUiVisibility(systemUiVisibility | 4194304);
            }
        }
        boolean zIsNavBarVisible = isNavBarVisible();
        if (zIsNavBarVisible != getLastNavBarVisible() || this.mFirstUpdate) {
            updateNavigationBarVisibility(zIsNavBarVisible);
        }
        if (zIsShowing != this.mLastBouncerShowing || this.mFirstUpdate) {
            this.mStatusBarWindowController.setBouncerShowing(zIsShowing);
            this.mStatusBar.setBouncerShowing(zIsShowing);
        }
        boolean z4 = this.mShowing;
        boolean zIsShowing2 = this.mBouncer.isShowing();
        boolean z5 = this.mOccluded;
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        if ((z4 && !z5) != (this.mLastShowing && !this.mLastOccluded) || this.mFirstUpdate) {
            keyguardUpdateMonitor.onKeyguardVisibilityChanged(z4 && !z5);
        }
        if (zIsShowing2 != this.mLastBouncerShowing || this.mFirstUpdate) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                updateLockIcon();
            }
            keyguardUpdateMonitor.sendKeyguardBouncerChanged(zIsShowing2);
        }
        this.mFirstUpdate = false;
        this.mLastShowing = z4;
        this.mLastOccluded = z5;
        this.mLastBouncerShowing = zIsShowing2;
        this.mLastBouncerDismissible = z2;
        this.mLastRemoteInputActive = z3;
        this.mLastDozing = this.mDozing;
        this.mLastPulsing = this.mPulsing;
        this.mLastBiometricMode = this.mBiometricUnlockController.getMode();
        this.mLastGesturalNav = this.mGesturalNav;
        this.mLastIsDocked = this.mIsDocked;
        this.mStatusBar.onKeyguardViewManagerStatesUpdated();
    }

    protected void updateNavigationBarVisibility(boolean z) {
        if (this.mStatusBar.getNavigationBarView() != null) {
            if (z) {
                long navBarShowDelay = getNavBarShowDelay();
                if (navBarShowDelay == 0) {
                    this.mMakeNavigationBarVisibleRunnable.run();
                    return;
                } else {
                    this.mContainer.postOnAnimationDelayed(this.mMakeNavigationBarVisibleRunnable, navBarShowDelay);
                    return;
                }
            }
            this.mContainer.removeCallbacks(this.mMakeNavigationBarVisibleRunnable);
        }
    }

    protected boolean isNavBarVisible() {
        int mode = this.mBiometricUnlockController.getMode();
        boolean z = this.mShowing && !this.mOccluded;
        return !(z || (this.mDozing && mode != 2)) || this.mBouncer.isShowing() || this.mRemoteInputActive || (((z && !this.mDozing) || (this.mPulsing && !this.mIsDocked)) && this.mGesturalNav);
    }

    protected boolean getLastNavBarVisible() {
        boolean z = this.mLastShowing && !this.mLastOccluded;
        return !(z || (this.mLastDozing && this.mLastBiometricMode != 2)) || this.mLastBouncerShowing || this.mLastRemoteInputActive || (((z && !this.mLastDozing) || (this.mLastPulsing && !this.mLastIsDocked)) && this.mLastGesturalNav);
    }

    public boolean shouldDismissOnMenuPressed() {
        return this.mBouncer.shouldDismissOnMenuPressed();
    }

    public boolean interceptMediaKey(KeyEvent keyEvent) {
        return this.mBouncer.interceptMediaKey(keyEvent);
    }

    public void readyForKeyguardDone() {
        this.mViewMediatorCallback.readyForKeyguardDone();
    }

    public boolean shouldDisableWindowAnimationsForUnlock() {
        return this.mStatusBar.isInLaunchTransition();
    }

    public boolean isGoingToNotificationShade() {
        return ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).leaveOpenOnKeyguardHide();
    }

    public boolean isSecure(int i) {
        return this.mBouncer.isSecure() || this.mLockPatternUtils.isSecure(i);
    }

    public void keyguardGoingAway() {
        this.mStatusBar.keyguardGoingAway();
    }

    public void animateCollapsePanels(float f) {
        this.mStatusBar.animateCollapsePanels(0, true, false, f);
    }

    public void notifyKeyguardAuthenticated(boolean z) {
        this.mBouncer.notifyKeyguardAuthenticated(z);
    }

    public void showBouncerMessage(String str, ColorStateList colorStateList) {
        this.mBouncer.showMessage(str, colorStateList);
    }

    public ViewRootImpl getViewRootImpl() {
        return this.mStatusBar.getStatusBarView().getViewRootImpl();
    }

    public void launchPendingWakeupAction() {
        DismissWithActionRequest dismissWithActionRequest = this.mPendingWakeupAction;
        this.mPendingWakeupAction = null;
        if (dismissWithActionRequest != null) {
            if (this.mShowing) {
                dismissWithAction(dismissWithActionRequest.dismissAction, dismissWithActionRequest.cancelAction, dismissWithActionRequest.afterKeyguardGone, dismissWithActionRequest.message);
            } else if (dismissWithActionRequest.dismissAction != null) {
                dismissWithActionRequest.dismissAction.onDismiss();
            }
        }
    }

    public void cancelPendingWakeupAction() {
        DismissWithActionRequest dismissWithActionRequest = this.mPendingWakeupAction;
        this.mPendingWakeupAction = null;
        if (dismissWithActionRequest == null || dismissWithActionRequest.cancelAction == null) {
            return;
        }
        dismissWithActionRequest.cancelAction.run();
    }

    public boolean bouncerNeedsScrimming() {
        return this.mOccluded || this.mBouncer.willDismissWithAction() || this.mStatusBar.isFullScreenUserSwitcherState() || (this.mBouncer.isShowing() && this.mBouncer.isScrimmed()) || this.mBouncer.isFullscreenBouncer();
    }

    public void dump(PrintWriter printWriter) {
        printWriter.println("StatusBarKeyguardViewManager:");
        printWriter.println("  mShowing: " + this.mShowing);
        printWriter.println("  mOccluded: " + this.mOccluded);
        printWriter.println("  mRemoteInputActive: " + this.mRemoteInputActive);
        printWriter.println("  mDozing: " + this.mDozing);
        printWriter.println("  mGoingToSleepVisibleNotOccluded: " + this.mGoingToSleepVisibleNotOccluded);
        printWriter.println("  mAfterKeyguardGoneAction: " + this.mAfterKeyguardGoneAction);
        printWriter.println("  mAfterKeyguardGoneRunnables: " + this.mAfterKeyguardGoneRunnables);
        printWriter.println("  mPendingWakeupAction: " + this.mPendingWakeupAction);
        KeyguardBouncer keyguardBouncer = this.mBouncer;
        if (keyguardBouncer != null) {
            keyguardBouncer.dump(printWriter);
        }
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStateChanged(int i) {
        updateLockIcon();
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozingChanged(boolean z) {
        setDozing(z);
    }

    public KeyguardBouncer getBouncer() {
        return this.mBouncer;
    }

    private static class DismissWithActionRequest {
        final boolean afterKeyguardGone;
        final Runnable cancelAction;
        final ActivityStarter.OnDismissAction dismissAction;
        final String message;

        DismissWithActionRequest(ActivityStarter.OnDismissAction onDismissAction, Runnable runnable, boolean z, String str) {
            this.dismissAction = onDismissAction;
            this.cancelAction = runnable;
            this.afterKeyguardGone = z;
            this.message = str;
        }
    }

    public void onKeyguardBackPressed() {
        this.mStatusBar.removeLaunchTransitionTimeout();
        this.mStatusBar.onBackPressed();
    }

    private boolean isShowingLockIcon() {
        if (this.mBouncer.mKeyguardView == null) {
            return false;
        }
        KeyguardSecurityModel.SecurityMode currentSecurityMode = this.mBouncer.mKeyguardView.getCurrentSecurityMode();
        return !(currentSecurityMode == KeyguardSecurityModel.SecurityMode.SimPin || currentSecurityMode == KeyguardSecurityModel.SecurityMode.SimPuk || currentSecurityMode == KeyguardSecurityModel.SecurityMode.None) && (KeyguardUpdateMonitor.getInstance(this.mContext).isBouncer() || (!this.mNotificationPanelView.getCameraExpanded() && !this.mNotificationPanelView.isLaunchTransitionFinished()));
    }

    public boolean isBouncerShownSoon() {
        return this.mBouncer.isBouncerShownSoon();
    }

    public void updateKeyguardStatusViewVisibility() {
        NotificationPanelView notificationPanelView;
        if (!this.mShowing || (notificationPanelView = this.mNotificationPanelView) == null) {
            return;
        }
        notificationPanelView.updateKeyguardStatusViewVisibility();
    }

    public void updateOcclude() {
        if (this.mStatusBarWindowController != null) {
            KgdLogUtil.normal(TAG, "updateOcclude");
            this.mStatusBarWindowController.setKeyguardOccluded(this.mOccluded);
        }
    }
}
