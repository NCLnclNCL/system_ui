package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Animatable2;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.biometrics.BiometricSourceType;
import android.os.Handler;
import android.os.Trace;
import android.util.AttributeSet;
import android.util.SparseBooleanArray;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.annotation.Nullable;
import com.android.internal.graphics.ColorUtils;
import com.android.internal.telephony.IccCardConstants;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.dock.DockManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.KeyguardAffordanceView;
import com.android.systemui.statusbar.policy.AccessibilityController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.UserInfoController;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.face.anim.ColorSequentialAnimController;
import com.coloros.systemui.keyguard.helper.LockIconHelper;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManager;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class LockIcon extends KeyguardAffordanceView implements UserInfoController.OnUserInfoChangedListener, StatusBarStateController.StateListener, ConfigurationController.ConfigurationListener, UnlockMethodCache.OnUnlockMethodChangedListener {
    private static final int FP_DRAW_OFF_TIMEOUT = 800;
    private static final int STATE_BIOMETRICS_ERROR = 3;
    private static final int STATE_BIOMETRICS_FAILED = 4;
    private static final int STATE_LOCKED = 0;
    private static final int STATE_LOCK_OPEN = 1;
    private static final int STATE_SCANNING_FACE = 2;
    private static final String TAG = "LockIcon";
    private static final int TYPE_FACE_TO_PADLOCK_TRANSITION = 6;
    private static final int TYPE_PADLOCK_TO_FACE_TRANSITION = 7;
    private final AccessibilityController mAccessibilityController;
    private ColorSequentialAnimController mAnimController;
    private int mBlendColor;
    private boolean mBouncerVisible;
    private final WallpaperColorManagerCallback mCallback;
    private int mColorInBouncer;
    private final ConfigurationController mConfigurationController;
    private int mDensity;
    private final DockManager.DockEventListener mDockEventListener;
    private final DockManager mDockManager;
    private boolean mDocked;
    private float mDozeAmount;
    private boolean mDozing;
    private final Runnable mDrawOffTimeout;
    private int mIconColor;
    private int mIconRes;
    private boolean mIsFaceUnlockState;
    private boolean mIsUnlock;
    private final KeyguardMonitor mKeyguardMonitor;
    private final KeyguardMonitor.Callback mKeyguardMonitorCallback;
    private boolean mKeyguardShowing;
    private final KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private boolean mLastBouncerVisible;
    private boolean mLastDozing;
    private boolean mLastPulsing;
    private boolean mLastScreenOn;
    private int mLastState;
    private SparseBooleanArray mLastTrustState;
    private LockIconHelper mLockIconHelper;
    private final Handler mMainHandler;
    private boolean mNightMode;
    private boolean mPulsing;
    private boolean mScreenOn;
    private boolean mShowingLaunchAffordance;
    private boolean mSimLocked;
    private final StatusBarStateController mStatusBarStateController;
    private boolean mTransientBiometricsError;
    private final UnlockMethodCache mUnlockMethodCache;
    private final KeyguardUpdateMonitorCallback mUpdateMonitorCallback;
    private boolean mWakeAndUnlockRunning;
    private boolean mWasPulsingOnThisFrame;

    public /* synthetic */ void lambda$new$0$LockIcon() {
        update(true);
    }

    @Inject
    public LockIcon(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, StatusBarStateController statusBarStateController, ConfigurationController configurationController, AccessibilityController accessibilityController, KeyguardMonitor keyguardMonitor, @Nullable DockManager dockManager, @Named(Dependency.MAIN_HANDLER_NAME) Handler handler) {
        super(context, attributeSet);
        this.mDrawOffTimeout = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$LockIcon$0dMARpPtuLHOj252cR_FbaJx3Kc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$LockIcon();
            }
        };
        this.mLastState = 0;
        this.mLastTrustState = new SparseBooleanArray();
        this.mBlendColor = -1;
        this.mColorInBouncer = -1;
        this.mKeyguardMonitorCallback = new KeyguardMonitor.Callback() { // from class: com.android.systemui.statusbar.phone.LockIcon.1
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public void onKeyguardShowingChanged() {
                LockIcon lockIcon = LockIcon.this;
                lockIcon.mKeyguardShowing = lockIcon.mKeyguardMonitor.isShowing();
                LockIcon.this.update(false);
            }
        };
        this.mDockEventListener = new DockManager.DockEventListener() { // from class: com.android.systemui.statusbar.phone.LockIcon.2
            @Override // com.android.systemui.dock.DockManager.DockEventListener
            public void onEvent(int i) {
                boolean z = i == 1 || i == 2;
                if (z != LockIcon.this.mDocked) {
                    LockIcon.this.mDocked = z;
                    LockIcon.this.update(true);
                }
            }
        };
        this.mUpdateMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.statusbar.phone.LockIcon.3
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
                boolean z = LockIcon.this.mSimLocked;
                LockIcon lockIcon = LockIcon.this;
                lockIcon.mSimLocked = lockIcon.mKeyguardUpdateMonitor.isSimPinSecure();
                if (ColorOSFeatureOption.isColorOSStyle() && LockIcon.this.mSimLocked) {
                    LockIcon.this.mIsUnlock = false;
                }
                LockIcon lockIcon2 = LockIcon.this;
                lockIcon2.update(z != lockIcon2.mSimLocked);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                if (ColorOSFeatureOption.isColorOSStyle() && z) {
                    LockIcon.this.mIsUnlock = false;
                    LockIcon.this.update(true);
                } else {
                    LockIcon.this.update();
                }
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onBiometricRunningStateChanged(boolean z, BiometricSourceType biometricSourceType) {
                if (ColorOSFeatureOption.isColorOSStyle() && biometricSourceType == BiometricSourceType.FINGERPRINT) {
                    return;
                }
                LockIcon.this.update();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onStrongAuthStateChanged(int i) {
                LockIcon.this.update();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onBiometricAuthFailed(BiometricSourceType biometricSourceType) {
                if (ColorOSFeatureOption.isColorOSStyle() && biometricSourceType == BiometricSourceType.FACE) {
                    LockIcon.this.update();
                }
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onStartedGoingToSleep(int i) {
                if (ColorOSFeatureOption.isColorOSStyle() && i != 4) {
                    LockIcon.this.mIsUnlock = false;
                    LockIcon.this.mWakeAndUnlockRunning = false;
                    if (LockIcon.this.mKeyguardUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser())) {
                        return;
                    }
                    LockIcon.this.mLockIconHelper.hideTips();
                }
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onTrustChanged(int i) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    LockIcon.this.updateTipsWhenTrustChange();
                    LockIcon.this.saveLastTrustState();
                }
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitchComplete(int i) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    if (!LockIcon.this.mKeyguardUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser())) {
                        LockIcon.this.mLockIconHelper.hideTips();
                    }
                    LockIcon.this.updateDefaultContext();
                    LockIcon.this.update(true);
                }
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onColorOSThemeChanged() {
                LockIcon.this.updateDefaultContext();
                LockIcon.this.update(true);
                LockIcon lockIcon = LockIcon.this;
                lockIcon.setImageDrawable(lockIcon.getDrawable(), KeyguardFeatureOption.isKeyguardIconShouldTint());
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onResolutionChanged() {
                LockIcon.this.updateDefaultContext();
                LockIcon.this.mLockIconHelper.updateDisplaySize();
                LockIcon.this.mIsUnlock = false;
                LockIcon.this.update(true);
            }
        };
        this.mCallback = new WallpaperColorManagerCallback() { // from class: com.android.systemui.statusbar.phone.LockIcon.4
            @Override // com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback
            public void onColorChanged(boolean z, int i) {
                KgdLogUtil.normal(LockIcon.TAG, "onColorChanged isLight = " + z);
                LockIcon.this.mIconColor = i;
                LockIcon.this.setColorFilter(new PorterDuffColorFilter(i, PorterDuff.Mode.SRC_ATOP));
            }

            @Override // com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback
            public Rect getRect() {
                Rect lockIconRect = LockIcon.this.mLockIconHelper == null ? null : LockIcon.this.mLockIconHelper.getLockIconRect();
                KgdLogUtil.normal(LockIcon.TAG, "rect = " + lockIconRect);
                return lockIconRect;
            }
        };
        this.mContext = context;
        this.mUnlockMethodCache = UnlockMethodCache.getInstance(context);
        this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mAccessibilityController = accessibilityController;
        this.mConfigurationController = configurationController;
        this.mStatusBarStateController = statusBarStateController;
        this.mKeyguardMonitor = keyguardMonitor;
        this.mDockManager = dockManager;
        this.mMainHandler = handler;
        this.mAnimController = new ColorSequentialAnimController(this);
        this.mLockIconHelper = LockIconHelper.getInstance(this.mContext);
        updateDefaultContext();
        this.mNightMode = (this.mContext.getResources().getConfiguration().uiMode & 48) == 32;
    }

    @Override // com.android.systemui.statusbar.KeyguardAffordanceView, android.widget.ImageView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mStatusBarStateController.addCallback(this);
        this.mConfigurationController.addCallback(this);
        this.mKeyguardMonitor.addCallback(this.mKeyguardMonitorCallback);
        this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        this.mUnlockMethodCache.addListener(this);
        this.mSimLocked = this.mKeyguardUpdateMonitor.isSimPinSecure();
        DockManager dockManager = this.mDockManager;
        if (dockManager != null) {
            dockManager.addListener(this.mDockEventListener);
        }
        onThemeChanged();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mLockIconHelper.onClickLockIcon(this);
            WallpaperColorManager.getInstance().registerCallback(this.mCallback);
        }
    }

    @Override // com.android.systemui.statusbar.KeyguardAffordanceView, android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mStatusBarStateController.removeCallback(this);
        this.mConfigurationController.removeCallback(this);
        this.mKeyguardUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        this.mKeyguardMonitor.removeCallback(this.mKeyguardMonitorCallback);
        this.mUnlockMethodCache.removeListener(this);
        DockManager dockManager = this.mDockManager;
        if (dockManager != null) {
            dockManager.removeListener(this.mDockEventListener);
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            WallpaperColorManager.getInstance().removeCallback(this.mCallback);
        }
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        this.mColorInBouncer = KeyguardUtils.getWallpaperTextColor(this.mContext);
        KgdLogUtil.normal(TAG, "onThemeChanged mColorInBouncer = " + Integer.toHexString(this.mColorInBouncer));
        updateDarkTint();
    }

    @Override // com.android.systemui.statusbar.policy.UserInfoController.OnUserInfoChangedListener
    public void onUserInfoChanged(String str, Drawable drawable, String str2) {
        update();
    }

    public void setTransientBiometricsError(boolean z) {
        this.mTransientBiometricsError = z;
        update();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        int i = configuration.densityDpi;
        if (i != this.mDensity) {
            this.mDensity = i;
            update();
        }
        boolean z = (configuration.uiMode & 48) == 32;
        if (z != this.mNightMode) {
            this.mNightMode = z;
            updateDefaultContext();
            update(true);
        }
    }

    public void update() {
        update(false);
    }

    @Override // com.android.systemui.statusbar.KeyguardAffordanceView
    public void setImageDrawable(Drawable drawable, boolean z) {
        super.setImageDrawable(drawable);
        if (z) {
            return;
        }
        setColorFilter((ColorFilter) null);
    }

    public void update(final boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            KeyguardThreadUtil.runOnUiThread(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$LockIcon$1eBAfOpI_Q9EZHj-KkEVCcjEFaE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$update$1$LockIcon(z);
                }
            });
            return;
        }
        int state = getState();
        boolean z2 = true;
        this.mIsFaceUnlockState = state == 2;
        if (state != this.mLastState || this.mLastDozing != this.mDozing || this.mLastPulsing != this.mPulsing || this.mLastBouncerVisible != this.mBouncerVisible || z) {
            getAnimationResForTransition(this.mLastState, state, this.mLastPulsing, this.mPulsing, this.mLastDozing, this.mDozing, this.mBouncerVisible);
            int iconForState = getIconForState(state);
            if (iconForState != this.mIconRes) {
                this.mIconRes = iconForState;
                Drawable drawable = this.mContext.getDrawable(iconForState);
                if (drawable instanceof AnimatedVectorDrawable) {
                }
                setImageDrawable(drawable);
                if (this.mIsFaceUnlockState) {
                    announceForAccessibility(getContext().getString(R.string.accessibility_scanning_face));
                }
            }
            updateDarkTint();
            this.mLastState = state;
            this.mLastDozing = this.mDozing;
            this.mLastPulsing = this.mPulsing;
            this.mLastBouncerVisible = this.mBouncerVisible;
        }
        if (!(this.mDozing && (!this.mPulsing || this.mDocked)) && !this.mWakeAndUnlockRunning && !this.mShowingLaunchAffordance) {
            z2 = false;
        }
        setVisibility(z2 ? 4 : 0);
        updateClickability();
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.LockIcon$5, reason: invalid class name */
    class AnonymousClass5 extends Animatable2.AnimationCallback {
        final /* synthetic */ AnimatedVectorDrawable val$animation;
        final /* synthetic */ int val$iconAnimRes;
        final /* synthetic */ int val$state;

        AnonymousClass5(AnimatedVectorDrawable animatedVectorDrawable, int i, int i2) {
            this.val$animation = animatedVectorDrawable;
            this.val$state = i;
            this.val$iconAnimRes = i2;
        }

        @Override // android.graphics.drawable.Animatable2.AnimationCallback
        public void onAnimationEnd(Drawable drawable) {
            if (LockIcon.this.getDrawable() == this.val$animation && this.val$state == LockIcon.this.getState() && LockIcon.this.doesAnimationLoop(this.val$iconAnimRes)) {
                this.val$animation.start();
            } else {
                Trace.endAsyncSection("LockIcon#Animation", this.val$state);
            }
        }
    }

    private void updateClickability() {
        if (this.mAccessibilityController == null) {
            return;
        }
        boolean z = this.mUnlockMethodCache.isMethodSecure() && this.mUnlockMethodCache.canSkipBouncer();
        boolean zIsAccessibilityEnabled = this.mAccessibilityController.isAccessibilityEnabled();
        setClickable(zIsAccessibilityEnabled);
        setLongClickable(z && !zIsAccessibilityEnabled);
        setFocusable(this.mAccessibilityController.isAccessibilityEnabled());
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        boolean zIsFingerprintDetectionRunning = this.mKeyguardUpdateMonitor.isFingerprintDetectionRunning();
        boolean zIsUnlockingWithBiometricAllowed = this.mKeyguardUpdateMonitor.isUnlockingWithBiometricAllowed();
        if (zIsFingerprintDetectionRunning && zIsUnlockingWithBiometricAllowed) {
            accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(16, getContext().getString(R.string.accessibility_unlock_without_fingerprint)));
            accessibilityNodeInfo.setHintText(getContext().getString(R.string.accessibility_waiting_for_fingerprint));
        } else if (this.mIsFaceUnlockState) {
            accessibilityNodeInfo.setClassName(LockIcon.class.getName());
            accessibilityNodeInfo.setContentDescription(getContext().getString(R.string.accessibility_scanning_face));
        }
    }

    private int getIconForState(int i) {
        if (i != 0) {
            if (i == 1) {
                return ResourceUtil.android_drawable_ic_lock_open;
            }
            if (i != 2 && i != 3) {
                throw new IllegalArgumentException();
            }
        }
        return ResourceUtil.android_drawable_ic_lock;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean doesAnimationLoop(int i) {
        return i == ResourceUtil.android_anim_lock_scanning;
    }

    private int getAnimationResForTransition(int i, int i2, boolean z, boolean z2, boolean z3, boolean z4, boolean z5) {
        if (z4 && !z2 && !this.mWasPulsingOnThisFrame) {
            return -1;
        }
        boolean z6 = false;
        boolean z7 = i != 3 && i2 == 3;
        boolean z8 = i != 1 && i2 == 1;
        boolean z9 = i == 1 && i2 == 0;
        boolean z10 = !z && z2;
        if (z3 && !z4 && !this.mWasPulsingOnThisFrame) {
            z6 = true;
        }
        if (z7) {
            return ResourceUtil.android_anim_lock_to_error;
        }
        if (z8) {
            return ResourceUtil.android_anim_lock_unlock;
        }
        if (z9) {
            return ResourceUtil.android_anim_lock_lock;
        }
        if (i2 == 2 && z5) {
            return ResourceUtil.android_anim_lock_scanning;
        }
        if ((z10 || z6) && i2 != 1) {
            return ResourceUtil.android_anim_lock_in;
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getState() {
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        if (this.mTransientBiometricsError) {
            return 3;
        }
        if ((this.mUnlockMethodCache.canSkipBouncer() || !this.mKeyguardShowing) && !keyguardUpdateMonitor.needVerifyPwdAfterManuallyLocked() && !this.mSimLocked) {
            return 1;
        }
        if (keyguardUpdateMonitor.isFaceDetectionRunning()) {
            return 2;
        }
        return (ColorOSFeatureOption.isColorOSStyle() && keyguardUpdateMonitor.isFaceAuthFailed() && !keyguardUpdateMonitor.shouldBiometricLockoutAttemptDeadline()) ? 4 : 0;
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozeAmountChanged(float f, float f2) {
        this.mDozeAmount = f2;
        updateDarkTint();
    }

    public void setPulsing(boolean z) {
        this.mPulsing = z;
        if (!this.mPulsing) {
            this.mWasPulsingOnThisFrame = true;
            this.mMainHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$LockIcon$AYs3-nJGZFTEathmqmvVEJTmQ5s
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setPulsing$2$LockIcon();
                }
            });
        }
        update();
    }

    public /* synthetic */ void lambda$setPulsing$2$LockIcon() {
        this.mWasPulsingOnThisFrame = false;
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozingChanged(boolean z) {
        this.mDozing = z;
        update();
    }

    private void updateDarkTint() {
        int iBlendARGB = ColorUtils.blendARGB(this.mIconColor, -1, this.mDozeAmount);
        this.mBlendColor = iBlendARGB;
        if (this.mBouncerVisible) {
            return;
        }
        setColorFilter(new PorterDuffColorFilter(iBlendARGB, PorterDuff.Mode.SRC_ATOP));
    }

    public void setBouncerVisible(boolean z) {
        if (this.mBouncerVisible == z) {
            return;
        }
        this.mBouncerVisible = z;
        update();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mLockIconHelper.hideTips();
            this.mLockIconHelper.setBouncerVisible(z);
        }
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onDensityOrFontScaleChanged() {
        ViewGroup.LayoutParams layoutParams;
        if (ColorOSFeatureOption.isColorOSStyle() || (layoutParams = getLayoutParams()) == null) {
            return;
        }
        layoutParams.width = getResources().getDimensionPixelSize(R.dimen.keyguard_lock_width);
        layoutParams.height = getResources().getDimensionPixelSize(R.dimen.keyguard_lock_height);
        setLayoutParams(layoutParams);
        update(true);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onLocaleListChanged() {
        setContentDescription(getContext().getText(R.string.accessibility_unlock_button));
        update(true);
    }

    @Override // com.android.systemui.statusbar.phone.UnlockMethodCache.OnUnlockMethodChangedListener
    public void onUnlockMethodStateChanged() {
        if (ColorOSFeatureOption.isColorOSStyle() && isTrustedToUntrusted()) {
            this.mIsUnlock = false;
            update(true);
        } else {
            update();
        }
    }

    public void onBiometricAuthModeChanged(boolean z) {
        if (z) {
            this.mWakeAndUnlockRunning = true;
        }
        update();
    }

    public void onShowingLaunchAffordanceChanged(boolean z) {
        this.mShowingLaunchAffordance = z;
        update();
    }

    public void onScrimVisibilityChanged(int i) {
        if (this.mWakeAndUnlockRunning && i == 0) {
            this.mWakeAndUnlockRunning = false;
            update();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: updateLockIcon, reason: merged with bridge method [inline-methods] */
    public void lambda$update$1$LockIcon(boolean z) {
        Drawable iconForState;
        int state = getState();
        KgdLogUtil.normal(TAG, "updateLockIcon, state=" + state + ", mLastState = " + this.mLastState + ", " + this.mIsUnlock);
        boolean z2 = true;
        this.mIsFaceUnlockState = state == 2;
        if (state != this.mLastState || this.mLastDozing != this.mDozing || this.mLastPulsing != this.mPulsing || this.mLastBouncerVisible != this.mBouncerVisible || z) {
            ColorAnimationDrawable.Options animationOptions = this.mLockIconHelper.getAnimationOptions(this.mLastState, state, this.mLastPulsing, this.mPulsing, this.mLastDozing, this.mDozing, this.mBouncerVisible, this.mWasPulsingOnThisFrame);
            boolean z3 = animationOptions != null;
            if (z3) {
                iconForState = new ColorAnimationDrawable(this.mLockIconHelper.getDefaultContext(), animationOptions);
            } else {
                iconForState = this.mLockIconHelper.getIconForState(state);
            }
            Drawable drawable = getDrawable();
            ColorAnimationDrawable colorAnimationDrawable = drawable instanceof ColorAnimationDrawable ? (ColorAnimationDrawable) drawable : null;
            if (this.mIsUnlock && !KeyguardUpdateMonitor.getInstance(this.mContext).needVerifyPwdAfterManuallyLocked()) {
                KgdLogUtil.normal(TAG, "updateLockIcon, do nothing because of having unlock");
            } else if (this.mLastState == 2 && (state == 0 || state == 3)) {
                KgdLogUtil.normal(TAG, "updateLockIcon, start face to padlock anim");
                this.mAnimController.setDrawableAndStart(this.mLockIconHelper.getTransitionAnimation(6), iconForState);
            } else {
                int i = this.mLastState;
                if ((i == 0 || i == 3) && state == 2 && !this.mKeyguardUpdateMonitor.isDeviceSleeping()) {
                    KgdLogUtil.normal(TAG, "updateLockIcon, start padlock to face anim");
                    this.mAnimController.setDrawableAndStart(this.mLockIconHelper.getTransitionAnimation(7), iconForState);
                } else if (state == 4) {
                    KgdLogUtil.normal(TAG, "updateLockIcon, start face fail anim, isBouncer=" + this.mKeyguardUpdateMonitor.isBouncer());
                    if (!this.mKeyguardUpdateMonitor.isBouncer()) {
                        this.mAnimController.setDrawableAndStart(iconForState, this.mLockIconHelper.getTransitionAnimation(6), this.mLockIconHelper.getIconForState(0));
                    } else {
                        this.mAnimController.setDrawableAndStart(iconForState);
                    }
                } else if (this.mLastState == 4 && state == 2) {
                    KgdLogUtil.normal(TAG, "updateLockIcon, start face fail to face anim");
                    if (this.mKeyguardUpdateMonitor.isBouncer() || this.mAnimController.isFirsDrawableRunning()) {
                        this.mAnimController.setDrawableAndStart(iconForState);
                    } else {
                        this.mAnimController.setDrawableAndStart(this.mLockIconHelper.getTransitionAnimation(7), iconForState);
                    }
                } else if (colorAnimationDrawable != null && colorAnimationDrawable.isRunning() && state == 2 && this.mLastState == 2 && !z) {
                    KgdLogUtil.normal(TAG, "updateLockIcon, do nothing because of the looping face detecting anim");
                } else if (this.mLastState != 1 && state == 1 && this.mKeyguardUpdateMonitor.isFaceAuthSucceed() && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceAuthStayOnKeyguard()) {
                    KgdLogUtil.normal(TAG, "updateLockIcon, do unlock anim");
                    this.mAnimController.setDrawableAndStart(iconForState, this.mLockIconHelper.getIconForState(1));
                } else if (this.mLastState == 1 && state == 0) {
                    KgdLogUtil.normal(TAG, "updateLockIcon, do lock anim");
                    this.mAnimController.setDrawableAndStart(iconForState, this.mLockIconHelper.getIconForState(0));
                } else {
                    KgdLogUtil.normal(TAG, "updateLockIcon, setDrawable and start, isAnim=" + z3);
                    this.mAnimController.setDrawableAndStart(iconForState);
                }
            }
            if (this.mIsFaceUnlockState) {
                announceForAccessibility(getContext().getString(R.string.accessibility_scanning_face));
            }
            if (state == 1 && this.mKeyguardShowing) {
                this.mIsUnlock = true;
            }
            if (FeatureOption.isOppoVersionExp()) {
                updateTipsWhenTrustChange();
            }
            updateDarkTint();
            this.mLastState = state;
            this.mLastDozing = this.mDozing;
            this.mLastPulsing = this.mPulsing;
            this.mLastBouncerVisible = this.mBouncerVisible;
        }
        boolean z4 = this.mDozing && (!this.mPulsing || this.mDocked);
        if (!z4 && !this.mWakeAndUnlockRunning && !this.mShowingLaunchAffordance) {
            z2 = false;
        }
        KgdLogUtil.normal(TAG, "invisible=" + z2 + ", onAodNotPulsingOrDocked=" + z4 + ", mWakeAndUnlockRunning=" + this.mWakeAndUnlockRunning + ", mShowingLaunchAffordance=" + this.mShowingLaunchAffordance);
        setVisibility(z2 ? 4 : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTipsWhenTrustChange() {
        boolean userHasTrust = this.mKeyguardUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser());
        boolean zIsColorKeyguardLoad = this.mKeyguardUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad();
        KgdLogUtil.normal(TAG, "updateTipsWhenTrustChange, isTrusted=" + userHasTrust + ", isBiometricAuthenticationSucceeded=" + this.mKeyguardUpdateMonitor.isBiometricAuthenticationSucceeded() + ", isKeyguardGoingAway=" + this.mKeyguardUpdateMonitor.isKeyguardGoingAway() + ", isColorKeyguardLoad = " + zIsColorKeyguardLoad);
        if (userHasTrust && (((!this.mKeyguardUpdateMonitor.isBiometricAuthenticationSucceeded() && !this.mKeyguardUpdateMonitor.isKeyguardGoingAway()) || FeatureOption.isOppoVersionExp()) && !zIsColorKeyguardLoad)) {
            KeyguardFaceUnlockHelper.getInstance(this.mContext).removeFaceTipsHide();
            this.mLockIconHelper.showTips(this.mContext.getString(R.string.kgd_pictorial_space) + this.mContext.getString(R.string.keyguard_lock_by_slide_down));
            return;
        }
        if (isTrustedToUntrusted() || (zIsColorKeyguardLoad && getState() == 1)) {
            this.mLockIconHelper.hideTips();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveLastTrustState() {
        this.mLastTrustState.put(KeyguardUpdateMonitor.getCurrentUser(), this.mKeyguardUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser()));
    }

    private boolean isTrustedToUntrusted() {
        boolean z = this.mLastTrustState.get(KeyguardUpdateMonitor.getCurrentUser());
        boolean userHasTrust = this.mKeyguardUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser());
        if (!z || userHasTrust) {
            return false;
        }
        KgdLogUtil.normal(TAG, "isTrustedToUntrusted, trusted to untrusted");
        return true;
    }

    public int getBlendColor() {
        return this.mBlendColor;
    }

    public void updateDefaultContext() {
        this.mLockIconHelper.updateDefaultContext(this.mContext);
    }

    public int getColorInBouncer() {
        return this.mColorInBouncer;
    }

    @Override // android.widget.ImageView
    public void setColorFilter(ColorFilter colorFilter) {
        super.setColorFilter(KeyguardFeatureOption.isKeyguardIconShouldTint() ? colorFilter : null);
        this.mLockIconHelper.updateDarkTint(colorFilter);
    }
}
