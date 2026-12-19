package com.android.systemui;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.ActivityManager;
import android.app.Fragment;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Region;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemProperties;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.MathUtils;
import android.util.Property;
import android.view.DisplayCutout;
import android.view.DisplayInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.ViewCompat;
import com.android.internal.util.Preconditions;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.qs.SecureSetting;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.statusbar.phone.CollapsedStatusBarFragment;
import com.android.systemui.statusbar.phone.NavigationBarTransitions;
import com.android.systemui.statusbar.phone.NavigationModeController;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.phone.StatusBarWindowView;
import com.android.systemui.tuner.TunablePadding;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.leak.RotationUtils;
import com.color.support.widget.banner.UIUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.helper.ScreenDecorationsHelper;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.util.NavBarUtils;
import com.coloros.systemui.gesture.sidegesture.ColorSideGestureConfiguration;
import com.coloros.systemui.navbar.observer.NavStateObserver;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenDecorations extends SystemUI implements TunerService.Tunable, NavigationBarTransitions.DarkIntensityListener {
    private static final boolean DEBUG = false;
    private static final boolean DEBUG_SCREENSHOT_ROUNDED_CORNERS = SystemProperties.getBoolean("debug.screenshot_rounded_corners", false);
    public static final String PADDING = "sysui_rounded_content_padding";
    public static final String SIZE = "sysui_rounded_size";
    private static final String TAG = "ScreenDecorations";
    private static final boolean VERBOSE = false;
    private boolean mAssistHintVisible;
    private View mBottomOverlay;
    private SecureSetting mColorInversionSetting;
    private DisplayCutoutView mCutoutBottom;
    private DisplayCutoutView mCutoutTop;
    private float mDensity;
    private DisplayManager.DisplayListener mDisplayListener;
    private DisplayManager mDisplayManager;
    private Handler mHandler;
    private boolean mInGesturalMode;
    private View mOverlay;
    private boolean mPendingRotationChange;
    private int mRotation;

    @VisibleForTesting
    protected int mRoundedDefault;

    @VisibleForTesting
    protected int mRoundedDefaultBottom;

    @VisibleForTesting
    protected int mRoundedDefaultTop;
    private WindowManager mWindowManager;
    private boolean mAssistHintBlocked = false;
    private boolean mIsReceivingNavBarColor = false;
    private final BroadcastReceiver mIntentReceiver = new BroadcastReceiver() { // from class: com.android.systemui.ScreenDecorations.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals("android.intent.action.USER_SWITCHED")) {
                ScreenDecorations.this.mColorInversionSetting.setUserId(intent.getIntExtra("android.intent.extra.user_handle", ActivityManager.getCurrentUser()));
                ScreenDecorations screenDecorations = ScreenDecorations.this;
                screenDecorations.updateColorInversion(screenDecorations.mColorInversionSetting.getValue());
            }
        }
    };

    private boolean isLandscape(int i) {
        return i == 1 || i == 2;
    }

    public static Region rectsToRegion(List<Rect> list) {
        Region regionObtain = Region.obtain();
        if (list != null) {
            for (Rect rect : list) {
                if (rect != null && !rect.isEmpty()) {
                    regionObtain.op(rect, Region.Op.UNION);
                }
            }
        }
        return regionObtain;
    }

    @Override // com.android.systemui.SystemUI
    public void start() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mInGesturalMode = NavBarUtils.INSTANCE.isGesturalMode(this.mContext);
            NavStateObserver.getInstance().addListener(new IObserverListener() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$64tVmpgKVlPhr8Kd8455aq12HPE
                @Override // com.coloros.systemui.common.observer.IObserverListener
                public final void onChange(boolean z) {
                    this.f$0.lambda$start$0$ScreenDecorations(z);
                }
            });
        }
        this.mHandler = startHandlerThread();
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$IfAux2ksmJXT9o9i38WaSEQXJTQ
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.startOnScreenDecorationsThread();
            }
        });
        setupStatusBarPaddingIfNeeded();
        putComponent(ScreenDecorations.class, this);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return;
        }
        this.mInGesturalMode = QuickStepContract.isGesturalMode(((NavigationModeController) Dependency.get(NavigationModeController.class)).addListener(new NavigationModeController.ModeChangedListener() { // from class: com.android.systemui.-$$Lambda$60rw5ghsFNPB4OvLwvmy1hJgGv0
            @Override // com.android.systemui.statusbar.phone.NavigationModeController.ModeChangedListener
            public final void onNavigationModeChanged(int i) {
                this.f$0.lambda$handleNavigationModeChange$1$ScreenDecorations(i);
            }
        }));
    }

    public /* synthetic */ void lambda$start$0$ScreenDecorations(boolean z) {
        lambda$handleNavigationModeChange$1$ScreenDecorations(-1);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @VisibleForTesting
    /* JADX INFO: renamed from: handleNavigationModeChange, reason: merged with bridge method [inline-methods] */
    public void lambda$handleNavigationModeChange$1$ScreenDecorations(final int i) {
        boolean zIsGesturalMode;
        if (!this.mHandler.getLooper().isCurrentThread()) {
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$qY4T9A4ctuqprht1xGDj1bgsy2g
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleNavigationModeChange$1$ScreenDecorations(i);
                }
            });
            return;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            zIsGesturalMode = NavBarUtils.INSTANCE.isGesturalMode(this.mContext);
        } else {
            zIsGesturalMode = QuickStepContract.isGesturalMode(i);
        }
        if (this.mInGesturalMode != zIsGesturalMode) {
            this.mInGesturalMode = zIsGesturalMode;
            if (this.mInGesturalMode && this.mOverlay == null) {
                setupDecorations();
                if (this.mOverlay != null) {
                    updateLayoutParams();
                }
            }
        }
    }

    Animator getHandleAnimator(View view, float f, float f2, boolean z, long j, Interpolator interpolator) {
        float fLerp = MathUtils.lerp(2.0f, 1.0f, f);
        float fLerp2 = MathUtils.lerp(2.0f, 1.0f, f2);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(view, (Property<View, Float>) View.SCALE_X, fLerp, fLerp2);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(view, (Property<View, Float>) View.SCALE_Y, fLerp, fLerp2);
        float fLerp3 = MathUtils.lerp(0.2f, 0.0f, f);
        float fLerp4 = MathUtils.lerp(0.2f, 0.0f, f2);
        float f3 = z ? -1 : 1;
        ObjectAnimator objectAnimatorOfFloat3 = ObjectAnimator.ofFloat(view, (Property<View, Float>) View.TRANSLATION_X, f3 * fLerp3 * view.getWidth(), f3 * fLerp4 * view.getWidth());
        ObjectAnimator objectAnimatorOfFloat4 = ObjectAnimator.ofFloat(view, (Property<View, Float>) View.TRANSLATION_Y, fLerp3 * view.getHeight(), fLerp4 * view.getHeight());
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.play(objectAnimatorOfFloat).with(objectAnimatorOfFloat2);
        animatorSet.play(objectAnimatorOfFloat).with(objectAnimatorOfFloat3);
        animatorSet.play(objectAnimatorOfFloat).with(objectAnimatorOfFloat4);
        animatorSet.setDuration(j);
        animatorSet.setInterpolator(interpolator);
        return animatorSet;
    }

    private void fade(View view, boolean z, boolean z2) {
        if (z) {
            view.animate().cancel();
            view.setAlpha(1.0f);
            view.setVisibility(0);
            AnimatorSet animatorSet = new AnimatorSet();
            Animator handleAnimator = getHandleAnimator(view, 0.0f, 1.1f, z2, 750L, new PathInterpolator(0.0f, 0.45f, 0.67f, 1.0f));
            PathInterpolator pathInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
            Animator handleAnimator2 = getHandleAnimator(view, 1.1f, 0.97f, z2, 400L, pathInterpolator);
            Animator handleAnimator3 = getHandleAnimator(view, 0.97f, 1.02f, z2, 400L, pathInterpolator);
            Animator handleAnimator4 = getHandleAnimator(view, 1.02f, 1.0f, z2, 400L, pathInterpolator);
            animatorSet.play(handleAnimator).before(handleAnimator2);
            animatorSet.play(handleAnimator2).before(handleAnimator3);
            animatorSet.play(handleAnimator3).before(handleAnimator4);
            animatorSet.start();
            return;
        }
        view.animate().cancel();
        view.animate().setInterpolator(new AccelerateInterpolator(1.5f)).setDuration(250L).alpha(0.0f);
    }

    /* JADX INFO: renamed from: setAssistHintVisible, reason: merged with bridge method [inline-methods] */
    public void lambda$setAssistHintVisible$2$ScreenDecorations(final boolean z) {
        View view;
        if (!this.mHandler.getLooper().isCurrentThread()) {
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$OOqXIFS7-uRS-kQboLMaj59UOpM
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setAssistHintVisible$2$ScreenDecorations(z);
                }
            });
            return;
        }
        if ((this.mAssistHintBlocked && z) || (view = this.mOverlay) == null || this.mBottomOverlay == null) {
            return;
        }
        if (this.mAssistHintVisible != z) {
            this.mAssistHintVisible = z;
            CornerHandleView cornerHandleView = (CornerHandleView) view.findViewById(R.id.assist_hint_left);
            CornerHandleView cornerHandleView2 = (CornerHandleView) this.mOverlay.findViewById(R.id.assist_hint_right);
            CornerHandleView cornerHandleView3 = (CornerHandleView) this.mBottomOverlay.findViewById(R.id.assist_hint_left);
            CornerHandleView cornerHandleView4 = (CornerHandleView) this.mBottomOverlay.findViewById(R.id.assist_hint_right);
            int i = this.mRotation;
            if (i == 0) {
                fade(cornerHandleView3, this.mAssistHintVisible, true);
                fade(cornerHandleView4, this.mAssistHintVisible, false);
            } else if (i == 1) {
                fade(cornerHandleView2, this.mAssistHintVisible, true);
                fade(cornerHandleView4, this.mAssistHintVisible, false);
            } else if (i == 2) {
                fade(cornerHandleView, this.mAssistHintVisible, false);
                fade(cornerHandleView3, this.mAssistHintVisible, true);
            } else if (i == 3) {
                fade(cornerHandleView, this.mAssistHintVisible, false);
                fade(cornerHandleView2, this.mAssistHintVisible, true);
            }
        }
        updateWindowVisibilities();
    }

    /* JADX INFO: renamed from: setAssistHintBlocked, reason: merged with bridge method [inline-methods] */
    public void lambda$setAssistHintBlocked$3$ScreenDecorations(final boolean z) {
        if (!this.mHandler.getLooper().isCurrentThread()) {
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$G1YCDYgeCGeV-9AG9FyOROMhqu0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setAssistHintBlocked$3$ScreenDecorations(z);
                }
            });
            return;
        }
        this.mAssistHintBlocked = z;
        if (this.mAssistHintVisible && this.mAssistHintBlocked) {
            lambda$setAssistHintVisible$2$ScreenDecorations(false);
        }
    }

    @VisibleForTesting
    Handler startHandlerThread() {
        HandlerThread handlerThread = new HandlerThread(TAG);
        handlerThread.start();
        return handlerThread.getThreadHandler();
    }

    private boolean shouldHostHandles() {
        return this.mInGesturalMode;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startOnScreenDecorationsThread() {
        this.mRotation = RotationUtils.getExactRotation(this.mContext);
        this.mWindowManager = (WindowManager) this.mContext.getSystemService(WindowManager.class);
        if (!FeatureOption.isOppoRoundedCorner()) {
            updateRoundedCornerRadii();
        }
        if (hasRoundedCorners() || shouldDrawCutout() || shouldHostHandles() || FeatureOption.isOppoRoundedCorner()) {
            setupDecorations();
        }
        this.mDisplayListener = new DisplayManager.DisplayListener() { // from class: com.android.systemui.ScreenDecorations.1
            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayAdded(int i) {
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayRemoved(int i) {
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayChanged(int i) {
                int exactRotation = RotationUtils.getExactRotation(ScreenDecorations.this.mContext);
                if (ScreenDecorations.this.mOverlay != null && ScreenDecorations.this.mBottomOverlay != null && ScreenDecorations.this.mRotation != exactRotation) {
                    ScreenDecorations.this.mPendingRotationChange = true;
                    ViewTreeObserver viewTreeObserver = ScreenDecorations.this.mOverlay.getViewTreeObserver();
                    ScreenDecorations screenDecorations = ScreenDecorations.this;
                    viewTreeObserver.addOnPreDrawListener(new RestartingPreDrawListener(screenDecorations.mOverlay, exactRotation));
                    ViewTreeObserver viewTreeObserver2 = ScreenDecorations.this.mBottomOverlay.getViewTreeObserver();
                    ScreenDecorations screenDecorations2 = ScreenDecorations.this;
                    viewTreeObserver2.addOnPreDrawListener(new RestartingPreDrawListener(screenDecorations2.mBottomOverlay, exactRotation));
                }
                ScreenDecorations.this.updateOrientation();
            }
        };
        this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
        this.mDisplayManager.registerDisplayListener(this.mDisplayListener, this.mHandler);
        updateOrientation();
    }

    private void setupDecorations() {
        if (!FeatureOption.isOppoRoundedCorner()) {
            this.mOverlay = LayoutInflater.from(this.mContext).inflate(R.layout.rounded_corners, (ViewGroup) null);
            this.mCutoutTop = new DisplayCutoutView(this.mContext, true, new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$aq1MVJyy_LkZ11q5t5cPVZOqbG0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.updateWindowVisibilities();
                }
            }, this);
            ((ViewGroup) this.mOverlay).addView(this.mCutoutTop);
            this.mBottomOverlay = LayoutInflater.from(this.mContext).inflate(R.layout.rounded_corners, (ViewGroup) null);
            this.mCutoutBottom = new DisplayCutoutView(this.mContext, false, new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$aq1MVJyy_LkZ11q5t5cPVZOqbG0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.updateWindowVisibilities();
                }
            }, this);
            ((ViewGroup) this.mBottomOverlay).addView(this.mCutoutBottom);
        } else {
            this.mOverlay = LayoutInflater.from(this.mContext).inflate(R.layout.rounded_corners, (ViewGroup) null);
            this.mBottomOverlay = LayoutInflater.from(this.mContext).inflate(R.layout.rounded_corners, (ViewGroup) null);
            ((ScreenDecorationsHelper) ColorOSSystemUiManager.getInstance().getComponent(ScreenDecorationsHelper.class)).setupDecorations(this.mOverlay, this.mBottomOverlay);
        }
        this.mOverlay.setSystemUiVisibility(256);
        this.mOverlay.setAlpha(0.0f);
        this.mOverlay.setForceDarkAllowed(false);
        this.mBottomOverlay.setSystemUiVisibility(256);
        this.mBottomOverlay.setAlpha(0.0f);
        this.mBottomOverlay.setForceDarkAllowed(false);
        updateViews();
        this.mWindowManager.addView(this.mOverlay, getWindowLayoutParams());
        this.mWindowManager.addView(this.mBottomOverlay, getBottomLayoutParams());
        DisplayMetrics displayMetrics = new DisplayMetrics();
        this.mWindowManager.getDefaultDisplay().getMetrics(displayMetrics);
        this.mDensity = displayMetrics.density;
        ((Handler) Dependency.get(Dependency.MAIN_HANDLER)).post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$uZ3_EBeyY03Q4m_N8Qx9CmU10zo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setupDecorations$4$ScreenDecorations();
            }
        });
        this.mColorInversionSetting = new SecureSetting(this.mContext, this.mHandler, "accessibility_display_inversion_enabled") { // from class: com.android.systemui.ScreenDecorations.2
            @Override // com.android.systemui.qs.SecureSetting
            protected void handleValueChanged(int i, boolean z) {
                ScreenDecorations.this.updateColorInversion(i);
            }
        };
        this.mColorInversionSetting.setListening(true);
        this.mColorInversionSetting.onChange(false);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.USER_SWITCHED");
        this.mContext.registerReceiver(this.mIntentReceiver, intentFilter, null, this.mHandler);
        this.mOverlay.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.android.systemui.ScreenDecorations.3
            @Override // android.view.View.OnLayoutChangeListener
            public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                ScreenDecorations.this.mOverlay.removeOnLayoutChangeListener(this);
                ScreenDecorations.this.mOverlay.animate().alpha(1.0f).setDuration(1000L).start();
                ScreenDecorations.this.mBottomOverlay.animate().alpha(1.0f).setDuration(1000L).start();
            }
        });
        this.mOverlay.getViewTreeObserver().addOnPreDrawListener(new ValidatingPreDrawListener(this.mOverlay));
        this.mBottomOverlay.getViewTreeObserver().addOnPreDrawListener(new ValidatingPreDrawListener(this.mBottomOverlay));
    }

    public /* synthetic */ void lambda$setupDecorations$4$ScreenDecorations() {
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, SIZE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateColorInversion(int i) {
        int i2 = i != 0 ? -1 : ViewCompat.MEASURED_STATE_MASK;
        ColorStateList colorStateListValueOf = ColorStateList.valueOf(i2);
        ((ImageView) this.mOverlay.findViewById(R.id.left)).setImageTintList(colorStateListValueOf);
        ((ImageView) this.mOverlay.findViewById(R.id.right)).setImageTintList(colorStateListValueOf);
        ((ImageView) this.mBottomOverlay.findViewById(R.id.left)).setImageTintList(colorStateListValueOf);
        ((ImageView) this.mBottomOverlay.findViewById(R.id.right)).setImageTintList(colorStateListValueOf);
        if (FeatureOption.isOppoRoundedCorner()) {
            return;
        }
        this.mCutoutTop.setColor(i2);
        this.mCutoutBottom.setColor(i2);
    }

    @Override // com.android.systemui.SystemUI
    protected void onConfigurationChanged(Configuration configuration) {
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$u2-DKz75Y1DFKYeQQOCZ63Y1RIU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onConfigurationChanged$5$ScreenDecorations();
            }
        });
    }

    public /* synthetic */ void lambda$onConfigurationChanged$5$ScreenDecorations() {
        int i = this.mRotation;
        this.mPendingRotationChange = false;
        updateOrientation();
        if (!FeatureOption.isOppoRoundedCorner()) {
            updateRoundedCornerRadii();
            if (shouldDrawCutout() && this.mOverlay == null) {
                setupDecorations();
            }
        }
        if (this.mOverlay != null) {
            updateLayoutParams();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateOrientation() {
        int exactRotation;
        Preconditions.checkState(this.mHandler.getLooper().getThread() == Thread.currentThread(), "must call on " + this.mHandler.getLooper().getThread() + ", but was " + Thread.currentThread());
        if (this.mPendingRotationChange || (exactRotation = RotationUtils.getExactRotation(this.mContext)) == this.mRotation) {
            return;
        }
        this.mRotation = exactRotation;
        if (this.mOverlay != null) {
            updateLayoutParams();
            updateViews();
            if (this.mAssistHintVisible) {
                hideAssistHandles();
                lambda$setAssistHintVisible$2$ScreenDecorations(true);
            }
        }
    }

    private void hideAssistHandles() {
        View view = this.mOverlay;
        if (view == null || this.mBottomOverlay == null) {
            return;
        }
        view.findViewById(R.id.assist_hint_left).setVisibility(8);
        this.mOverlay.findViewById(R.id.assist_hint_right).setVisibility(8);
        this.mBottomOverlay.findViewById(R.id.assist_hint_left).setVisibility(8);
        this.mBottomOverlay.findViewById(R.id.assist_hint_right).setVisibility(8);
        this.mAssistHintVisible = false;
    }

    private void updateRoundedCornerRadii() {
        int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_rounded_corner_radius);
        int dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_rounded_corner_radius_top);
        int dimensionPixelSize3 = this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_rounded_corner_radius_bottom);
        if ((this.mRoundedDefault == dimensionPixelSize && this.mRoundedDefaultBottom == dimensionPixelSize3 && this.mRoundedDefaultTop == dimensionPixelSize2) ? false : true) {
            this.mRoundedDefault = dimensionPixelSize;
            this.mRoundedDefaultTop = dimensionPixelSize2;
            this.mRoundedDefaultBottom = dimensionPixelSize3;
            onTuningChanged(SIZE, null);
        }
    }

    private void updateViews() {
        if (FeatureOption.isOppoRoundedCorner()) {
            ((ScreenDecorationsHelper) ColorOSSystemUiManager.getInstance().getComponent(ScreenDecorationsHelper.class)).updateView(this.mOverlay, this.mBottomOverlay, this.mRotation);
            updateAssistantHandleViews();
        } else {
            View viewFindViewById = this.mOverlay.findViewById(R.id.left);
            View viewFindViewById2 = this.mOverlay.findViewById(R.id.right);
            View viewFindViewById3 = this.mBottomOverlay.findViewById(R.id.left);
            View viewFindViewById4 = this.mBottomOverlay.findViewById(R.id.right);
            int i = this.mRotation;
            if (i == 0) {
                updateView(viewFindViewById, 51, 0);
                updateView(viewFindViewById2, 53, 90);
                updateView(viewFindViewById3, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
                updateView(viewFindViewById4, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
            } else if (i == 1) {
                updateView(viewFindViewById, 51, 0);
                updateView(viewFindViewById2, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
                updateView(viewFindViewById3, 53, 90);
                updateView(viewFindViewById4, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
            } else if (i == 3) {
                updateView(viewFindViewById, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
                updateView(viewFindViewById2, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
                updateView(viewFindViewById3, 51, 0);
                updateView(viewFindViewById4, 53, 90);
            } else if (i == 2) {
                updateView(viewFindViewById, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
                updateView(viewFindViewById2, 53, 90);
                updateView(viewFindViewById3, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
                updateView(viewFindViewById4, 51, 0);
            }
            updateAssistantHandleViews();
            this.mCutoutTop.setRotation(this.mRotation);
            this.mCutoutBottom.setRotation(this.mRotation);
        }
        updateWindowVisibilities();
    }

    private void updateAssistantHandleViews() {
        View viewFindViewById = this.mOverlay.findViewById(R.id.assist_hint_left);
        View viewFindViewById2 = this.mOverlay.findViewById(R.id.assist_hint_right);
        View viewFindViewById3 = this.mBottomOverlay.findViewById(R.id.assist_hint_left);
        View viewFindViewById4 = this.mBottomOverlay.findViewById(R.id.assist_hint_right);
        int i = this.mAssistHintVisible ? 0 : 4;
        int i2 = this.mRotation;
        if (i2 == 0) {
            viewFindViewById.setVisibility(8);
            viewFindViewById2.setVisibility(8);
            viewFindViewById3.setVisibility(i);
            viewFindViewById4.setVisibility(i);
            updateView(viewFindViewById3, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
            updateView(viewFindViewById4, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
            return;
        }
        if (i2 == 1) {
            viewFindViewById.setVisibility(8);
            viewFindViewById2.setVisibility(i);
            viewFindViewById3.setVisibility(8);
            viewFindViewById4.setVisibility(i);
            updateView(viewFindViewById2, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
            updateView(viewFindViewById4, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
            return;
        }
        if (i2 == 3) {
            viewFindViewById.setVisibility(i);
            viewFindViewById2.setVisibility(i);
            viewFindViewById3.setVisibility(8);
            viewFindViewById4.setVisibility(8);
            updateView(viewFindViewById, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
            updateView(viewFindViewById2, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
            return;
        }
        if (i2 == 2) {
            viewFindViewById.setVisibility(i);
            viewFindViewById2.setVisibility(8);
            viewFindViewById3.setVisibility(i);
            viewFindViewById4.setVisibility(8);
            updateView(viewFindViewById, 85, ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA);
            updateView(viewFindViewById3, 83, UIUtil.CONSTANT_INT_TWO_HUNDRED_SEVENTY);
        }
    }

    private void updateView(View view, int i, int i2) {
        ((FrameLayout.LayoutParams) view.getLayoutParams()).gravity = i;
        view.setRotation(i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateWindowVisibilities() {
        updateWindowVisibility(this.mOverlay);
        updateWindowVisibility(this.mBottomOverlay);
    }

    private void updateWindowVisibility(View view) {
        boolean z = true;
        int i = 0;
        boolean z2 = hasRoundedCorners() || FeatureOption.isOppoRoundedCorner();
        if (view.findViewById(R.id.assist_hint_left).getVisibility() != 0 && view.findViewById(R.id.assist_hint_right).getVisibility() != 0) {
            z = false;
        }
        if (!z2 && !z) {
            i = 8;
        }
        view.setVisibility(i);
        if (FeatureOption.isOppoRoundedCorner()) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateWindowVisibility: visible = " + view.getVisibility() + ",alpha = " + view.getAlpha() + ",visibleForRoundedCorners = " + z2);
        }
    }

    private boolean hasRoundedCorners() {
        return this.mRoundedDefault > 0 || this.mRoundedDefaultBottom > 0 || this.mRoundedDefaultTop > 0;
    }

    private boolean shouldDrawCutout() {
        return shouldDrawCutout(this.mContext);
    }

    static boolean shouldDrawCutout(Context context) {
        return context.getResources().getBoolean(ResourceUtil.android_bool_config_fillMainBuiltInDisplayCutout);
    }

    private void setupStatusBarPaddingIfNeeded() {
        int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.rounded_corner_content_padding);
        if (dimensionPixelSize != 0) {
            setupStatusBarPadding(dimensionPixelSize);
        }
    }

    private void setupStatusBarPadding(int i) {
        StatusBar statusBar = (StatusBar) getComponent(StatusBar.class);
        StatusBarWindowView statusBarWindow = statusBar != null ? statusBar.getStatusBarWindow() : null;
        if (statusBarWindow != null) {
            TunablePadding.addTunablePadding(statusBarWindow.findViewById(R.id.keyguard_header), PADDING, i, 2);
            FragmentHostManager fragmentHostManager = FragmentHostManager.get(statusBarWindow);
            fragmentHostManager.addTagListener(CollapsedStatusBarFragment.TAG, new TunablePaddingTagListener(i, R.id.status_bar));
            fragmentHostManager.addTagListener(QS.TAG, new TunablePaddingTagListener(i, R.id.header));
        }
    }

    @VisibleForTesting
    WindowManager.LayoutParams getWindowLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -2, 2024, 545259816, -3);
        layoutParams.privateFlags |= 80;
        if (!DEBUG_SCREENSHOT_ROUNDED_CORNERS) {
            layoutParams.privateFlags |= 1048576;
        }
        layoutParams.setTitle("ScreenDecorOverlay");
        int i = this.mRotation;
        if (i == 2 || i == 3) {
            layoutParams.gravity = 85;
        } else {
            layoutParams.gravity = 51;
        }
        layoutParams.layoutInDisplayCutoutMode = 1;
        if (isLandscape(this.mRotation)) {
            layoutParams.width = -2;
            layoutParams.height = -1;
        }
        layoutParams.privateFlags |= 16777216;
        return layoutParams;
    }

    private WindowManager.LayoutParams getBottomLayoutParams() {
        WindowManager.LayoutParams windowLayoutParams = getWindowLayoutParams();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            windowLayoutParams.setTitle("AssistOverlayBottom");
        } else {
            windowLayoutParams.setTitle("ScreenDecorOverlayBottom");
        }
        int i = this.mRotation;
        if (i == 2 || i == 3) {
            windowLayoutParams.gravity = 51;
        } else {
            windowLayoutParams.gravity = 85;
        }
        return windowLayoutParams;
    }

    private void updateLayoutParams() {
        this.mWindowManager.updateViewLayout(this.mOverlay, getWindowLayoutParams());
        this.mWindowManager.updateViewLayout(this.mBottomOverlay, getBottomLayoutParams());
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(final String str, final String str2) {
        if (FeatureOption.isOppoRoundedCorner()) {
            return;
        }
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$DDV7R8qUScHNgJnxXUvMQsh13LI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onTuningChanged$6$ScreenDecorations(str, str2);
            }
        });
    }

    public /* synthetic */ void lambda$onTuningChanged$6$ScreenDecorations(String str, String str2) {
        if (this.mOverlay != null && SIZE.equals(str)) {
            int i = this.mRoundedDefault;
            int i2 = this.mRoundedDefaultTop;
            int i3 = this.mRoundedDefaultBottom;
            if (str2 != null) {
                try {
                    i = (int) (Integer.parseInt(str2) * this.mDensity);
                } catch (Exception unused) {
                }
            }
            if (i2 == 0) {
                i2 = i;
            }
            if (i3 != 0) {
                i = i3;
            }
            setSize(this.mOverlay.findViewById(R.id.left), i2);
            setSize(this.mOverlay.findViewById(R.id.right), i2);
            setSize(this.mBottomOverlay.findViewById(R.id.left), i);
            setSize(this.mBottomOverlay.findViewById(R.id.right), i);
        }
    }

    private void setSize(View view, int i) {
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.width = i;
        layoutParams.height = i;
        view.setLayoutParams(layoutParams);
    }

    @Override // com.android.systemui.statusbar.phone.NavigationBarTransitions.DarkIntensityListener
    /* JADX INFO: renamed from: onDarkIntensity, reason: merged with bridge method [inline-methods] */
    public void lambda$onDarkIntensity$7$ScreenDecorations(final float f) {
        if (!this.mHandler.getLooper().isCurrentThread()) {
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.-$$Lambda$ScreenDecorations$H58YcqHfTlqHUTnUqzBcpBlMcG8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onDarkIntensity$7$ScreenDecorations(f);
                }
            });
            return;
        }
        View view = this.mOverlay;
        if (view != null) {
            CornerHandleView cornerHandleView = (CornerHandleView) view.findViewById(R.id.assist_hint_left);
            CornerHandleView cornerHandleView2 = (CornerHandleView) this.mOverlay.findViewById(R.id.assist_hint_right);
            cornerHandleView.updateDarkness(f);
            cornerHandleView2.updateDarkness(f);
        }
        View view2 = this.mBottomOverlay;
        if (view2 != null) {
            CornerHandleView cornerHandleView3 = (CornerHandleView) view2.findViewById(R.id.assist_hint_left);
            CornerHandleView cornerHandleView4 = (CornerHandleView) this.mBottomOverlay.findViewById(R.id.assist_hint_right);
            cornerHandleView3.updateDarkness(f);
            cornerHandleView4.updateDarkness(f);
        }
    }

    @VisibleForTesting
    static class TunablePaddingTagListener implements FragmentHostManager.FragmentListener {
        private final int mId;
        private final int mPadding;
        private TunablePadding mTunablePadding;

        public TunablePaddingTagListener(int i, int i2) {
            this.mPadding = i;
            this.mId = i2;
        }

        @Override // com.android.systemui.fragments.FragmentHostManager.FragmentListener
        public void onFragmentViewCreated(String str, Fragment fragment) {
            TunablePadding tunablePadding = this.mTunablePadding;
            if (tunablePadding != null) {
                tunablePadding.destroy();
            }
            View view = fragment.getView();
            int i = this.mId;
            if (i != 0) {
                view = view.findViewById(i);
            }
            this.mTunablePadding = TunablePadding.addTunablePadding(view, ScreenDecorations.PADDING, this.mPadding, 3);
        }
    }

    public static class DisplayCutoutView extends View implements DisplayManager.DisplayListener, RegionInterceptingFrameLayout.RegionInterceptableView {
        private final Path mBoundingPath;
        private final Rect mBoundingRect;
        private final List<Rect> mBounds;
        private int mColor;
        private final ScreenDecorations mDecorations;
        private final DisplayInfo mInfo;
        private final boolean mInitialStart;
        private final int[] mLocation;
        private final Paint mPaint;
        private int mRotation;
        private boolean mStart;
        private final Runnable mVisibilityChangedListener;

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int i) {
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int i) {
        }

        public DisplayCutoutView(Context context, boolean z, Runnable runnable, ScreenDecorations screenDecorations) {
            super(context);
            this.mInfo = new DisplayInfo();
            this.mPaint = new Paint();
            this.mBounds = new ArrayList();
            this.mBoundingRect = new Rect();
            this.mBoundingPath = new Path();
            this.mLocation = new int[2];
            this.mColor = ViewCompat.MEASURED_STATE_MASK;
            this.mInitialStart = z;
            this.mVisibilityChangedListener = runnable;
            this.mDecorations = screenDecorations;
            setId(R.id.display_cutout);
        }

        private /* synthetic */ void lambda$new$0() {
            StringBuilder sb = new StringBuilder();
            sb.append(this.mInitialStart ? "OverlayTop" : "OverlayBottom");
            sb.append(" drawn in rot ");
            sb.append(this.mRotation);
            Log.i(ScreenDecorations.TAG, sb.toString());
        }

        public void setColor(int i) {
            this.mColor = i;
            invalidate();
        }

        @Override // android.view.View
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ((DisplayManager) this.mContext.getSystemService(DisplayManager.class)).registerDisplayListener(this, getHandler());
            update();
        }

        @Override // android.view.View
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            ((DisplayManager) this.mContext.getSystemService(DisplayManager.class)).unregisterDisplayListener(this);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            getLocationOnScreen(this.mLocation);
            int[] iArr = this.mLocation;
            canvas.translate(-iArr[0], -iArr[1]);
            if (this.mBoundingPath.isEmpty()) {
                return;
            }
            this.mPaint.setColor(this.mColor);
            this.mPaint.setStyle(Paint.Style.FILL);
            this.mPaint.setAntiAlias(true);
            canvas.drawPath(this.mBoundingPath, this.mPaint);
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int i) {
            if (i == getDisplay().getDisplayId()) {
                update();
            }
        }

        public void setRotation(int i) {
            this.mRotation = i;
            update();
        }

        private boolean isStart() {
            int i = this.mRotation;
            if (i == 2 || i == 3) {
                return !this.mInitialStart;
            }
            return this.mInitialStart;
        }

        private void update() {
            int i;
            if (!isAttachedToWindow() || this.mDecorations.mPendingRotationChange) {
                return;
            }
            this.mStart = isStart();
            requestLayout();
            getDisplay().getDisplayInfo(this.mInfo);
            this.mBounds.clear();
            this.mBoundingRect.setEmpty();
            this.mBoundingPath.reset();
            if (ScreenDecorations.shouldDrawCutout(getContext()) && hasCutout()) {
                this.mBounds.addAll(this.mInfo.displayCutout.getBoundingRects());
                localBounds(this.mBoundingRect);
                updateGravity();
                updateBoundingPath();
                invalidate();
                i = 0;
            } else {
                i = 8;
            }
            if (i != getVisibility()) {
                setVisibility(i);
                this.mVisibilityChangedListener.run();
            }
        }

        private void updateBoundingPath() {
            int i = this.mInfo.logicalWidth;
            int i2 = this.mInfo.logicalHeight;
            boolean z = true;
            if (this.mInfo.rotation != 1 && this.mInfo.rotation != 3) {
                z = false;
            }
            int i3 = z ? i2 : i;
            if (!z) {
                i = i2;
            }
            this.mBoundingPath.set(DisplayCutout.pathFromResources(getResources(), i3, i));
            Matrix matrix = new Matrix();
            transformPhysicalToLogicalCoordinates(this.mInfo.rotation, i3, i, matrix);
            this.mBoundingPath.transform(matrix);
        }

        private static void transformPhysicalToLogicalCoordinates(int i, int i2, int i3, Matrix matrix) {
            if (i == 0) {
                matrix.reset();
                return;
            }
            if (i == 1) {
                matrix.setRotate(270.0f);
                matrix.postTranslate(0.0f, i2);
                return;
            }
            if (i == 2) {
                matrix.setRotate(180.0f);
                matrix.postTranslate(i2, i3);
            } else if (i == 3) {
                matrix.setRotate(90.0f);
                matrix.postTranslate(i3, 0.0f);
            } else {
                throw new IllegalArgumentException("Unknown rotation: " + i);
            }
        }

        private void updateGravity() {
            ViewGroup.LayoutParams layoutParams = getLayoutParams();
            if (layoutParams instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) layoutParams;
                int gravity = getGravity(this.mInfo.displayCutout);
                if (layoutParams2.gravity != gravity) {
                    layoutParams2.gravity = gravity;
                    setLayoutParams(layoutParams2);
                }
            }
        }

        private boolean hasCutout() {
            DisplayCutout displayCutout = this.mInfo.displayCutout;
            if (displayCutout == null) {
                return false;
            }
            if (this.mStart) {
                return displayCutout.getSafeInsetLeft() > 0 || displayCutout.getSafeInsetTop() > 0;
            }
            return displayCutout.getSafeInsetRight() > 0 || displayCutout.getSafeInsetBottom() > 0;
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            if (this.mBounds.isEmpty()) {
                super.onMeasure(i, i2);
            } else {
                setMeasuredDimension(resolveSizeAndState(this.mBoundingRect.width(), i, 0), resolveSizeAndState(this.mBoundingRect.height(), i2, 0));
            }
        }

        public static void boundsFromDirection(DisplayCutout displayCutout, int i, Rect rect) {
            if (i == 3) {
                rect.set(displayCutout.getBoundingRectLeft());
                return;
            }
            if (i == 5) {
                rect.set(displayCutout.getBoundingRectRight());
                return;
            }
            if (i == 48) {
                rect.set(displayCutout.getBoundingRectTop());
            } else if (i == 80) {
                rect.set(displayCutout.getBoundingRectBottom());
            } else {
                rect.setEmpty();
            }
        }

        private void localBounds(Rect rect) {
            DisplayCutout displayCutout = this.mInfo.displayCutout;
            boundsFromDirection(displayCutout, getGravity(displayCutout), rect);
        }

        private int getGravity(DisplayCutout displayCutout) {
            if (this.mStart) {
                if (displayCutout.getSafeInsetLeft() > 0) {
                    return 3;
                }
                return displayCutout.getSafeInsetTop() > 0 ? 48 : 0;
            }
            if (displayCutout.getSafeInsetRight() > 0) {
                return 5;
            }
            return displayCutout.getSafeInsetBottom() > 0 ? 80 : 0;
        }

        @Override // com.android.systemui.RegionInterceptingFrameLayout.RegionInterceptableView
        public boolean shouldInterceptTouch() {
            return this.mInfo.displayCutout != null && getVisibility() == 0;
        }

        @Override // com.android.systemui.RegionInterceptingFrameLayout.RegionInterceptableView
        public Region getInterceptRegion() {
            if (this.mInfo.displayCutout == null) {
                return null;
            }
            View rootView = getRootView();
            Region regionRectsToRegion = ScreenDecorations.rectsToRegion(this.mInfo.displayCutout.getBoundingRects());
            rootView.getLocationOnScreen(this.mLocation);
            int[] iArr = this.mLocation;
            regionRectsToRegion.translate(-iArr[0], -iArr[1]);
            regionRectsToRegion.op(rootView.getLeft(), rootView.getTop(), rootView.getRight(), rootView.getBottom(), Region.Op.INTERSECT);
            return regionRectsToRegion;
        }
    }

    private class RestartingPreDrawListener implements ViewTreeObserver.OnPreDrawListener {
        private final int mTargetRotation;
        private final View mView;

        private RestartingPreDrawListener(View view, int i) {
            this.mView = view;
            this.mTargetRotation = i;
        }

        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            this.mView.getViewTreeObserver().removeOnPreDrawListener(this);
            if (this.mTargetRotation == ScreenDecorations.this.mRotation) {
                return true;
            }
            ScreenDecorations.this.mPendingRotationChange = false;
            ScreenDecorations.this.updateOrientation();
            this.mView.invalidate();
            return false;
        }
    }

    private class ValidatingPreDrawListener implements ViewTreeObserver.OnPreDrawListener {
        private final View mView;

        public ValidatingPreDrawListener(View view) {
            this.mView = view;
        }

        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            if (RotationUtils.getExactRotation(ScreenDecorations.this.mContext) == ScreenDecorations.this.mRotation || ScreenDecorations.this.mPendingRotationChange) {
                return true;
            }
            this.mView.invalidate();
            return false;
        }
    }
}
