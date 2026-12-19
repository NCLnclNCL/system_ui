package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.UserManager;
import android.util.Log;
import android.util.MathUtils;
import android.util.Slog;
import android.util.StatsLog;
import android.view.ContextThemeWrapper;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardHostView;
import com.android.keyguard.KeyguardSecurityModel;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.keyguard.ViewMediatorCallback;
import com.android.systemui.DejankUtils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.keyguard.DismissCallbackRegistry;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.keyguard.helper.LockIconHelper;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardBouncer {
    static final float ALPHA_EXPANSION_THRESHOLD = 0.95f;
    static final long BOUNCER_FACE_DELAY = 800;
    static final float EXPANSION_HIDDEN = 1.0f;
    static final float EXPANSION_VISIBLE = 0.0f;
    static final int REPAIR_MODE = 888;
    private static final String TAG = "KeyguardBouncer";
    private int mBouncerPromptReason;
    protected final ViewMediatorCallback mCallback;
    private SysuiColorExtractor mColorExtractor;
    protected final ViewGroup mContainer;
    protected final Context mContext;
    private final DismissCallbackRegistry mDismissCallbackRegistry;
    private final BouncerExpansionCallback mExpansionCallback;
    private final FalsingManager mFalsingManager;
    private final Handler mHandler;
    private boolean mIsAnimatingAway;
    private boolean mIsScrimmed;
    private final KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    protected KeyguardHostView mKeyguardView;
    private ViewGroup mLockIconContainer;
    protected final LockPatternUtils mLockPatternUtils;
    protected ViewGroup mRoot;
    private boolean mShowingSoon;
    private int mStatusBarHeight;
    private UnlockMethodCache mUnlockMethodCache;
    private final KeyguardUpdateMonitorCallback mUpdateMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.statusbar.phone.KeyguardBouncer.1
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onStrongAuthStateChanged(int i) {
            KeyguardBouncer keyguardBouncer = KeyguardBouncer.this;
            keyguardBouncer.mBouncerPromptReason = keyguardBouncer.mCallback.getBouncerPromptReason();
        }
    };
    private final Runnable mRemoveViewRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$iQsniWdIxLGqyYwRi09kQ-Ah02M
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.removeView();
        }
    };
    private final Runnable mResetRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBouncer$Y9Hvfk0n3yPK2FQ39O1Z5j49gj0
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$KeyguardBouncer();
        }
    };
    private float mExpansion = 1.0f;
    private final Runnable mShowRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.KeyguardBouncer.2
        @Override // java.lang.Runnable
        public void run() {
            KgdLogUtil.normal(KeyguardBouncer.TAG, "mShowRunnable running");
            KeyguardBouncer.this.mRoot.setVisibility(0);
            KeyguardBouncer keyguardBouncer = KeyguardBouncer.this;
            keyguardBouncer.showPromptReason(keyguardBouncer.mBouncerPromptReason);
            CharSequence charSequenceConsumeCustomMessage = KeyguardBouncer.this.mCallback.consumeCustomMessage();
            if (charSequenceConsumeCustomMessage != null) {
                KeyguardBouncer.this.mKeyguardView.showErrorMessage(charSequenceConsumeCustomMessage);
            }
            if (KeyguardBouncer.this.mKeyguardView.getHeight() != 0 && KeyguardBouncer.this.mKeyguardView.getHeight() != KeyguardBouncer.this.mStatusBarHeight) {
                KeyguardBouncer.this.mKeyguardView.startAppearAnimation();
            } else {
                KeyguardBouncer.this.mKeyguardView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.phone.KeyguardBouncer.2.1
                    @Override // android.view.ViewTreeObserver.OnPreDrawListener
                    public boolean onPreDraw() {
                        KeyguardBouncer.this.mKeyguardView.getViewTreeObserver().removeOnPreDrawListener(this);
                        KeyguardBouncer.this.mKeyguardView.startAppearAnimation();
                        return true;
                    }
                });
                KeyguardBouncer.this.mKeyguardView.requestLayout();
            }
            KeyguardBouncer.this.mShowingSoon = false;
            if (KeyguardBouncer.this.mExpansion == 0.0f) {
                KeyguardBouncer.this.mKeyguardView.onResume();
                KeyguardBouncer.this.mKeyguardView.resetSecurityContainer();
            }
            StatsLog.write(63, 2);
        }
    };
    private ConfigurationController.ConfigurationListener mConfigurationListener = new ConfigurationController.ConfigurationListener() { // from class: com.android.systemui.statusbar.phone.KeyguardBouncer.3
        @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
        public void onThemeChanged() {
            if (KeyguardBouncer.this.mKeyguardView == null || KeyguardBouncer.this.mRoot == null || KeyguardBouncer.this.mHandler.hasCallbacks(KeyguardBouncer.this.mRemoveViewRunnable)) {
                return;
            }
            KeyguardBouncer.this.inflateView();
        }
    };

    public interface BouncerExpansionCallback {
        void onFullyHidden();

        void onFullyShown();

        void onStartingToHide();

        void onStartingToShow();
    }

    public /* synthetic */ void lambda$new$0$KeyguardBouncer() {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView != null) {
            keyguardHostView.resetSecurityContainer();
        }
    }

    public KeyguardBouncer(Context context, ViewMediatorCallback viewMediatorCallback, LockPatternUtils lockPatternUtils, ViewGroup viewGroup, DismissCallbackRegistry dismissCallbackRegistry, FalsingManager falsingManager, BouncerExpansionCallback bouncerExpansionCallback, KeyguardUpdateMonitor keyguardUpdateMonitor, Handler handler) {
        this.mContext = context;
        this.mCallback = viewMediatorCallback;
        this.mLockPatternUtils = lockPatternUtils;
        this.mContainer = viewGroup;
        this.mKeyguardUpdateMonitor = keyguardUpdateMonitor;
        this.mFalsingManager = falsingManager;
        this.mDismissCallbackRegistry = dismissCallbackRegistry;
        this.mExpansionCallback = bouncerExpansionCallback;
        this.mHandler = handler;
        this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        this.mUnlockMethodCache = UnlockMethodCache.getInstance(this.mContext);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this.mConfigurationListener);
        this.mColorExtractor = (SysuiColorExtractor) Dependency.get(SysuiColorExtractor.class);
    }

    public void show(boolean z) {
        show(z, true);
    }

    public void show(boolean z, boolean z2) {
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        if (currentUser == 0 && UserManager.isSplitSystemUser()) {
            return;
        }
        ensureView();
        this.mIsScrimmed = z2;
        if (z2) {
            setExpansion(0.0f);
        }
        if (z) {
            showPrimarySecurityScreen();
        }
        if (this.mRoot.getVisibility() == 0 || this.mShowingSoon) {
            return;
        }
        KgdLogUtil.normal(TAG, "show(), resetSecuritySelection=" + z + ", isScrimmed=" + z2);
        int currentUser2 = KeyguardUpdateMonitor.getCurrentUser();
        boolean z3 = false;
        if (!(UserManager.isSplitSystemUser() && currentUser2 == 0) && currentUser2 == currentUser) {
            z3 = true;
        }
        if (z3 && this.mKeyguardView.dismiss(currentUser2)) {
            return;
        }
        if (!z3) {
            Slog.w(TAG, "User can't dismiss keyguard: " + currentUser2 + " != " + currentUser);
        }
        this.mShowingSoon = true;
        DejankUtils.removeCallbacks(this.mResetRunnable);
        if (this.mKeyguardUpdateMonitor.isFaceDetectionRunning() && !ColorOSFeatureOption.isColorOSStyle()) {
            this.mHandler.postDelayed(this.mShowRunnable, 800L);
        } else {
            DejankUtils.postAfterTraversal(this.mShowRunnable);
        }
        this.mCallback.onBouncerVisiblityChanged(true);
        this.mExpansionCallback.onStartingToShow();
    }

    public boolean isScrimmed() {
        return this.mIsScrimmed;
    }

    public ViewGroup getLockIconContainer() {
        ViewGroup viewGroup = this.mRoot;
        if (viewGroup == null || viewGroup.getVisibility() != 0) {
            return null;
        }
        return this.mLockIconContainer;
    }

    private void onFullyShown() {
        this.mFalsingManager.onBouncerShown();
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView == null) {
            Log.wtf(TAG, "onFullyShown when view was null");
        } else {
            keyguardHostView.onResume();
        }
    }

    private void onFullyHidden() {
        if (this.mShowingSoon) {
            return;
        }
        cancelShowRunnable();
        ViewGroup viewGroup = this.mRoot;
        if (viewGroup != null) {
            viewGroup.setVisibility(4);
        }
        this.mFalsingManager.onBouncerHidden();
        DejankUtils.postAfterTraversal(this.mResetRunnable);
    }

    public void showPromptReason(int i) {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView != null) {
            keyguardHostView.showPromptReason(i);
        } else {
            Log.w(TAG, "Trying to show prompt reason on empty bouncer");
        }
    }

    public void showMessage(String str, ColorStateList colorStateList) {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView != null) {
            keyguardHostView.showMessage(str, colorStateList);
        } else {
            Log.w(TAG, "Trying to show message on empty bouncer");
        }
    }

    private void cancelShowRunnable() {
        KgdLogUtil.normal(TAG, "cancelShowRunnable(), mShowingSoon=" + this.mShowingSoon);
        DejankUtils.removeCallbacks(this.mShowRunnable);
        this.mHandler.removeCallbacks(this.mShowRunnable);
        this.mShowingSoon = false;
    }

    public void showWithDismissAction(ActivityStarter.OnDismissAction onDismissAction, Runnable runnable) {
        ensureView();
        this.mKeyguardView.setOnDismissAction(onDismissAction, runnable);
        show(false);
    }

    public void hide(boolean z) {
        KgdLogUtil.normal(TAG, "hide(), destroyView=" + z);
        if (isShowing()) {
            StatsLog.write(63, 1);
            this.mDismissCallbackRegistry.notifyDismissCancelled();
        }
        this.mIsScrimmed = false;
        this.mFalsingManager.onBouncerHidden();
        this.mCallback.onBouncerVisiblityChanged(false);
        cancelShowRunnable();
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView != null) {
            keyguardHostView.cancelDismissAction();
            this.mKeyguardView.cleanUp();
        }
        this.mIsAnimatingAway = false;
        ViewGroup viewGroup = this.mRoot;
        if (viewGroup != null) {
            viewGroup.setVisibility(4);
            if (z) {
                this.mHandler.postDelayed(this.mRemoveViewRunnable, 50L);
            }
        }
    }

    public void startPreHideAnimation(Runnable runnable) {
        this.mIsAnimatingAway = true;
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView != null) {
            keyguardHostView.startDisappearAnimation(runnable);
        } else if (runnable != null) {
            runnable.run();
        }
    }

    public void reset() {
        cancelShowRunnable();
        inflateView();
        this.mFalsingManager.onBouncerHidden();
    }

    public void onScreenTurnedOff() {
        ViewGroup viewGroup;
        if (this.mKeyguardView == null || (viewGroup = this.mRoot) == null || viewGroup.getVisibility() != 0) {
            return;
        }
        this.mKeyguardView.onPause();
    }

    public boolean isShowing() {
        ViewGroup viewGroup;
        return (this.mShowingSoon || ((viewGroup = this.mRoot) != null && viewGroup.getVisibility() == 0)) && this.mExpansion == 0.0f && !isAnimatingAway();
    }

    public boolean isPartiallyVisible() {
        ViewGroup viewGroup;
        boolean z = ((!this.mShowingSoon && ((viewGroup = this.mRoot) == null || viewGroup.getVisibility() != 0)) || this.mExpansion == 1.0f || isAnimatingAway()) ? false : true;
        KgdLogUtil.normal(TAG, "isPartiallyVisible=" + z + ", mShowingSoon=" + this.mShowingSoon + ", mExpansion=" + this.mExpansion + ",isAnimatingAway=" + isAnimatingAway());
        return z;
    }

    public boolean isAnimatingAway() {
        return this.mIsAnimatingAway;
    }

    public void prepare() {
        boolean z = this.mRoot != null;
        ensureView();
        if (z) {
            showPrimarySecurityScreen();
        }
        this.mBouncerPromptReason = this.mCallback.getBouncerPromptReason();
    }

    private void showPrimarySecurityScreen() {
        this.mKeyguardView.showPrimarySecurityScreen();
        Object currentSecurityView = this.mKeyguardView.getCurrentSecurityView();
        if (currentSecurityView != null) {
            this.mLockIconContainer = (ViewGroup) ((ViewGroup) currentSecurityView).findViewById(R.id.lock_icon_container);
        }
    }

    public void setExpansion(float f) {
        float f2 = this.mExpansion;
        this.mExpansion = f;
        if (this.mKeyguardView != null && !this.mIsAnimatingAway) {
            this.mKeyguardView.setAlpha(MathUtils.constrain(MathUtils.map(ALPHA_EXPANSION_THRESHOLD, 1.0f, 1.0f, 0.0f, f), 0.0f, 1.0f));
            KeyguardHostView keyguardHostView = this.mKeyguardView;
            keyguardHostView.setTranslationY(keyguardHostView.getHeight() * f);
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            LockIconHelper.getInstance(this.mContext).setExpansion(f, f2);
            KeyguardSecurityStatistic.sendOnMoveToNormalView(this.mContext, f, f2);
        }
        if (f == 0.0f && f2 != 0.0f) {
            onFullyShown();
            this.mExpansionCallback.onFullyShown();
            callbackBouncerVisibilityChanged(true);
        } else {
            if (f != 1.0f || f2 == 1.0f) {
                if (f == 0.0f || f2 != 0.0f) {
                    return;
                }
                this.mExpansionCallback.onStartingToHide();
                return;
            }
            onFullyHidden();
            this.mExpansionCallback.onFullyHidden();
            callbackBouncerVisibilityChanged(false);
            KeyguardHostView keyguardHostView2 = this.mKeyguardView;
            if (keyguardHostView2 != null) {
                keyguardHostView2.onSecurityContainerFullyHidden();
            }
        }
    }

    private void callbackBouncerVisibilityChanged(boolean z) {
        if (!ColorOSFeatureOption.isColorOSStyle() || !this.mKeyguardUpdateMonitor.isKeyguardVisible() || this.mCallback == null || this.mUnlockMethodCache.canSkipBouncer()) {
            return;
        }
        KgdLogUtil.normal(TAG, "callbackBouncerVisibilityChanged show = " + z);
        this.mCallback.onBouncerVisiblityChanged(z);
    }

    public boolean willDismissWithAction() {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        return keyguardHostView != null && keyguardHostView.hasDismissActions();
    }

    public int getTop() {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView == null) {
            return 0;
        }
        int top = keyguardHostView.getTop();
        return this.mKeyguardView.getCurrentSecurityMode() == KeyguardSecurityModel.SecurityMode.Password ? top + this.mKeyguardView.findViewById(R.id.keyguard_message_area).getTop() : top;
    }

    protected void ensureView() {
        boolean zHasCallbacks = this.mHandler.hasCallbacks(this.mRemoveViewRunnable);
        if (this.mRoot == null || zHasCallbacks) {
            inflateView();
        }
    }

    protected void inflateView() {
        removeView();
        this.mHandler.removeCallbacks(this.mRemoveViewRunnable);
        SysuiColorExtractor sysuiColorExtractor = this.mColorExtractor;
        this.mRoot = (ViewGroup) LayoutInflater.from(new ContextThemeWrapper(this.mContext, (sysuiColorExtractor == null || !sysuiColorExtractor.getNeutralColors().supportsDarkText()) ? R.style.keyguard_security_view : R.style.keyguard_security_view_dark)).inflate(R.layout.keyguard_bouncer, (ViewGroup) null);
        this.mKeyguardView = (KeyguardHostView) this.mRoot.findViewById(R.id.keyguard_host_view);
        this.mKeyguardView.setLockPatternUtils(this.mLockPatternUtils);
        this.mKeyguardView.setViewMediatorCallback(this.mCallback);
        ViewGroup viewGroup = this.mContainer;
        viewGroup.addView(this.mRoot, viewGroup.getChildCount());
        this.mStatusBarHeight = this.mRoot.getResources().getDimensionPixelOffset(R.dimen.status_bar_height);
        this.mRoot.setVisibility(4);
        this.mRoot.setAccessibilityPaneTitle(this.mKeyguardView.getAccessibilityTitleForCurrentMode());
        WindowInsets rootWindowInsets = this.mRoot.getRootWindowInsets();
        if (rootWindowInsets != null) {
            this.mRoot.dispatchApplyWindowInsets(rootWindowInsets);
        }
    }

    protected void removeView() {
        ViewGroup viewGroup = this.mRoot;
        if (viewGroup != null) {
            ViewParent parent = viewGroup.getParent();
            ViewGroup viewGroup2 = this.mContainer;
            if (parent == viewGroup2) {
                viewGroup2.removeView(this.mRoot);
                this.mRoot = null;
            }
        }
    }

    public boolean onBackPressed() {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        return keyguardHostView != null && keyguardHostView.handleBackKey();
    }

    public boolean needsFullscreenBouncer() {
        ensureView();
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView == null) {
            return false;
        }
        KeyguardSecurityModel.SecurityMode securityMode = keyguardHostView.getSecurityMode();
        return (securityMode == KeyguardSecurityModel.SecurityMode.SimPin || securityMode == KeyguardSecurityModel.SecurityMode.SimPuk || securityMode == KeyguardSecurityModel.SecurityMode.LockDead || KeyguardUtils.isSystemFbeMode(this.mContext)) && KeyguardUpdateMonitor.getCurrentUser() != REPAIR_MODE;
    }

    public boolean isFullscreenBouncer() {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        if (keyguardHostView == null) {
            return false;
        }
        KeyguardSecurityModel.SecurityMode currentSecurityMode = keyguardHostView.getCurrentSecurityMode();
        return (currentSecurityMode == KeyguardSecurityModel.SecurityMode.SimPin || currentSecurityMode == KeyguardSecurityModel.SecurityMode.SimPuk || currentSecurityMode == KeyguardSecurityModel.SecurityMode.LockDead || KeyguardUtils.isSystemFbeMode(this.mContext)) && KeyguardUpdateMonitor.getCurrentUser() != REPAIR_MODE;
    }

    public boolean isSecure() {
        KeyguardHostView keyguardHostView = this.mKeyguardView;
        return keyguardHostView == null || keyguardHostView.getSecurityMode() != KeyguardSecurityModel.SecurityMode.None;
    }

    public boolean shouldDismissOnMenuPressed() {
        return this.mKeyguardView.shouldEnableMenuKey();
    }

    public boolean interceptMediaKey(KeyEvent keyEvent) {
        ensureView();
        return this.mKeyguardView.interceptMediaKey(keyEvent);
    }

    public void notifyKeyguardAuthenticated(boolean z) {
        ensureView();
        this.mKeyguardView.finish(z, KeyguardUpdateMonitor.getCurrentUser());
    }

    public boolean isBouncerShownSoon() {
        ViewGroup viewGroup;
        return this.mShowingSoon || ((viewGroup = this.mRoot) != null && viewGroup.getVisibility() == 0);
    }

    void setIsScrimmed(boolean z) {
        this.mIsScrimmed = z;
    }

    boolean needUpdateVisibility() {
        KgdLogUtil.normal(TAG, "needUpdateVisibility(), mExpansion=" + this.mExpansion + ", mIsScrimmed=" + this.mIsScrimmed + ", mIsAnimatingAway=" + this.mIsAnimatingAway);
        if (!ColorOSFeatureOption.isColorOSStyle() || this.mRoot == null || isBouncerShownSoon() || this.mExpansion == 1.0f || !isSecure()) {
            return false;
        }
        cancelShowRunnable();
        this.mRoot.setVisibility(0);
        if (this.mExpansion != 0.0f) {
            return true;
        }
        this.mKeyguardView.onResume();
        this.mKeyguardView.resetSecurityContainer();
        return true;
    }

    public void dump(PrintWriter printWriter) {
        printWriter.println(TAG);
        printWriter.println("  isShowing(): " + isShowing());
        printWriter.println("  mStatusBarHeight: " + this.mStatusBarHeight);
        printWriter.println("  mExpansion: " + this.mExpansion);
        printWriter.println("  mKeyguardView; " + this.mKeyguardView);
        printWriter.println("  mShowingSoon: " + this.mKeyguardView);
        printWriter.println("  mBouncerPromptReason: " + this.mBouncerPromptReason);
        printWriter.println("  mIsAnimatingAway: " + this.mIsAnimatingAway);
    }
}
