package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.app.WallpaperColors;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.viewpager.widget.ViewPager;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.systemui.common.helper.ScreenSizeHelper;
import com.coloros.systemui.common.observer.FocusModeSettingsObserver;
import com.coloros.systemui.keyguard.slider.IKeyguardSliderPager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;
import com.coloros.systemui.keyguard.wallpaper.pictorial.tips.OnTipsListener;
import com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialArrowView;
import com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialEntryView;
import com.coloros.systemui.keyguard.watcher.PictorialStateWatcher;
import com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher;
import java.lang.reflect.Method;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialFunctionContainer extends FrameLayout implements IKeyguardSliderPager, WallpaperChangeWatcher.Observer, PictorialMediator.IPictorialMediatorCallback, ConfigurationController.ConfigurationListener {
    private static final String TAG = "PictorialFunctionContainer";
    private boolean mBouncerShow;
    private Runnable mChargingDismissRunnable;
    private float mCurrentProcessY;
    private KeyguardMonitor mKeyguardMonitor;
    private int mLastFlipFont;
    private boolean mLastLocaleRTL;
    private KeyguardUpdateMonitorCallback mMonitorCallback;
    private PictorialArrowView mPictorialArrowView;
    private PictorialEntryView mPictorialEntryView;
    private PictorialMessageView mPictorialMessageView;
    private PictorialStateWatcher.Observer mPictorialStateObserver;
    private boolean mPreloadViewLoadSuccess;
    private boolean mQsExpanded;
    private boolean mScrolling;
    private boolean mSelect;
    private final StatusBarStateController.StateListener mStateListener;
    private StatusBarStateController mStatusBarStateController;
    private OnTipsListener mTipsListener;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private boolean mUserSwitching;
    private PictorialMessageViewInfo mViewInfo;
    private KeyguardWallpaperInfo mWallpaperInfo;

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public int direction() {
        return 1;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public View getView() {
        return this;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageScrolled(float f, int i) {
    }

    @Override // com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher.Observer
    public void onWallpaperColorChange(WallpaperColors wallpaperColors, int i, int i2) {
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public int pagerType() {
        return 102;
    }

    public PictorialFunctionContainer(@NonNull Context context) {
        this(context, null);
    }

    public PictorialFunctionContainer(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, -1);
    }

    public PictorialFunctionContainer(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, -1);
    }

    public PictorialFunctionContainer(@NonNull Context context, @Nullable AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mSelect = true;
        this.mMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialFunctionContainer.1
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onColorKeyguardLoad(boolean z) {
                super.onColorKeyguardLoad(z);
                KgdLogUtil.normal(PictorialFunctionContainer.TAG, "onColorKeyguardLoad success = " + z);
                PictorialFunctionContainer.this.updateViewState();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardBouncerChanged(boolean z) {
                PictorialFunctionContainer.this.mBouncerShow = z;
                PictorialFunctionContainer.this.updateTipsViewState();
                PictorialFunctionContainer.this.updateMessageViewState();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                super.onKeyguardVisibilityChanged(z);
                PictorialFunctionContainer.this.updateTipsViewState();
                PictorialFunctionContainer.this.updateMessageViewState();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitching(int i3) {
                super.onUserSwitching(i3);
                PictorialFunctionContainer.this.mUserSwitching = true;
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitchComplete(int i3) {
                super.onUserSwitchComplete(i3);
                PictorialFunctionContainer.this.mUserSwitching = false;
            }
        };
        this.mChargingDismissRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialFunctionContainer$yaHf1sgVaGPOkehqstuGHG7JpD8
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$PictorialFunctionContainer();
            }
        };
        this.mPictorialStateObserver = new PictorialStateWatcher.Observer() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialFunctionContainer.2
            @Override // com.coloros.systemui.keyguard.watcher.PictorialStateWatcher.Observer
            public void onPictorialPreloadViewLoad(boolean z) {
                KgdLogUtil.normal(PictorialFunctionContainer.TAG, "onPictorialPreloadViewLoad success = " + z);
                PictorialFunctionContainer.this.mPreloadViewLoadSuccess = z;
                PictorialFunctionContainer.this.updateTipsViewState();
            }
        };
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialFunctionContainer.3
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i3) {
                PictorialFunctionContainer.this.updateTipsViewState();
            }
        };
        initViews(context);
    }

    private void initViews(Context context) {
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mLastLocaleRTL = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
        this.mLastFlipFont = ConfigurationNative.getFlipFont(context.getResources().getConfiguration());
        setLayoutParams(new ViewPager.LayoutParams());
        setVisibility(0);
        setTag(Integer.valueOf(pagerType()));
        addPictorialMessageView();
        addArrowTipsView();
        addPictorialEntryView();
    }

    private void addPictorialMessageView() {
        this.mPictorialMessageView = (PictorialMessageView) LayoutInflater.from(getContext()).inflate(R.layout.kgd_pictorial_message_view, (ViewGroup) null);
        updatePictorialMessageViewLp();
        this.mPictorialMessageView.setVisibility(8);
        addView(this.mPictorialMessageView);
    }

    private void updatePictorialMessageViewLp() {
        Context contextUpdateDisplayConfiguration = KeyguardUtils.updateDisplayConfiguration(this.mContext);
        int baseDisplayWidthSize = (ScreenSizeHelper.getInstance(this.mContext).getBaseDisplayWidthSize() - ((int) contextUpdateDisplayConfiguration.getResources().getDimension(R.dimen.keyguard_affordance_width))) - ((int) contextUpdateDisplayConfiguration.getResources().getDimension(R.dimen.kgd_pictorial_content_margin_left));
        int dimension = (int) contextUpdateDisplayConfiguration.getResources().getDimension(R.dimen.kgd_pictorial_message_view_height_for_screen_print);
        int dimension2 = (int) contextUpdateDisplayConfiguration.getResources().getDimension(R.dimen.kgd_pictorial_content_margin_left);
        int dimension3 = (int) contextUpdateDisplayConfiguration.getResources().getDimension(R.dimen.kgd_pictorial_content_margin_right_for_fingerprint);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(baseDisplayWidthSize, dimension);
        int i = this.mLastLocaleRTL ? dimension3 : dimension2;
        if (this.mLastLocaleRTL) {
            dimension3 = dimension2;
        }
        layoutParams.setMargins(i, 0, dimension3, 0);
        layoutParams.gravity = 80;
        this.mPictorialMessageView.setLayoutParams(layoutParams);
        setMessageViewWidth(this.mPictorialMessageView, baseDisplayWidthSize, dimension);
    }

    private void setMessageViewWidth(View view, int i, int i2) {
        try {
            Method declaredMethod = Class.forName("android.view.View").getDeclaredMethod("setMeasuredDimensionRaw", Integer.TYPE, Integer.TYPE);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(view, Integer.valueOf(i), Integer.valueOf(i2));
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "Exception =" + e.getMessage());
        }
    }

    private void addArrowTipsView() {
        this.mPictorialArrowView = new PictorialArrowView(getContext());
        updateArrowTipsViewLp();
        this.mPictorialArrowView.setVisibility(8);
        addView(this.mPictorialArrowView);
    }

    private void updateArrowTipsViewLp() {
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 21;
        layoutParams.setMargins(0, 0, this.mContext.getResources().getDimensionPixelSize(R.dimen.kgd_pictorial_tips_view_margin_right), 0);
        this.mPictorialArrowView.setImageResource(this.mLastLocaleRTL ? R.drawable.kgd_pictorial_tips_rtl : R.drawable.kgd_pictorial_tips);
        this.mPictorialArrowView.setLayoutParams(layoutParams);
        updateArrowTipImageViewColor();
    }

    private void updateArrowTipImageViewColor() {
        if (this.mPictorialArrowView == null || getContext().getTheme() == null) {
            return;
        }
        TypedArray typedArrayObtainStyledAttributes = getContext().getTheme().obtainStyledAttributes(null, new int[]{R.attr.wallpaperTextColor}, 0, 0);
        int color2 = typedArrayObtainStyledAttributes.getColor(0, -1);
        typedArrayObtainStyledAttributes.recycle();
        this.mPictorialArrowView.setColorFilter(color2);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        updateArrowTipImageViewColor();
    }

    public void onScreenSizeChanged(int i, int i2) {
        if (this.mPictorialMessageView != null) {
            updatePictorialMessageViewLp();
        }
    }

    private void addPictorialEntryView() {
        this.mPictorialEntryView = new PictorialEntryView(this.mContext);
        updatePictorialEntryViewLp();
        this.mPictorialEntryView.setVisibility(8);
        addView(this.mPictorialEntryView);
    }

    private void updatePictorialEntryViewLp() {
        int dimensionPixelSize = getContext().getResources().getDimensionPixelSize(R.dimen.kgd_pictorial_entry_view_margin_right);
        int dimensionPixelSize2 = getContext().getResources().getDimensionPixelSize(R.dimen.kgd_pictorial_entry_view_margin_top);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 53;
        layoutParams.setMarginsRelative(0, dimensionPixelSize2, dimensionPixelSize, 0);
        this.mPictorialEntryView.setImageResource(R.drawable.kgd_pictorial_colorui_tips);
        this.mPictorialEntryView.setLayoutParams(layoutParams);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        boolean z = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
        if (z != this.mLastLocaleRTL) {
            this.mLastLocaleRTL = z;
            updateLayoutParamsWhenDirectionChange();
        }
        int flipFont = ConfigurationNative.getFlipFont(configuration);
        if (flipFont != this.mLastFlipFont) {
            reCreateView();
            this.mLastFlipFont = flipFont;
        }
    }

    private void reCreateView() {
        this.mPictorialMessageView.destroy();
        removeView(this.mPictorialMessageView);
        addPictorialMessageView();
        onWallpaperChange(this.mWallpaperInfo);
        updateMessageViewState();
    }

    private void updateLayoutParamsWhenDirectionChange() {
        updatePictorialMessageViewLp();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateViewState() {
        if (this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad()) {
            this.mPictorialMessageView.setVisibility(8);
            this.mPictorialMessageView.applyWallpaperChange(null, false);
            this.mPictorialArrowView.destroy();
            this.mPictorialEntryView.create();
        } else {
            this.mPictorialMessageView.setVisibility(0);
            this.mPictorialEntryView.destroy();
            this.mPictorialArrowView.create();
        }
        updateTipsViewState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTipsViewState() {
        boolean z = false;
        this.mPictorialEntryView.setAllowStates((!this.mPreloadViewLoadSuccess || this.mBouncerShow || FocusModeSettingsObserver.getsInstance().isFocusMode()) ? false : true);
        this.mPictorialEntryView.updateTipsState();
        PictorialArrowView pictorialArrowView = this.mPictorialArrowView;
        if (this.mPreloadViewLoadSuccess && !this.mBouncerShow && !this.mScrolling && this.mSelect && KeyguardUtils.isFloatEqual(this.mCurrentProcessY, 1.0f) && this.mStatusBarStateController.getState() == 1 && !this.mQsExpanded && this.mUpdateMonitor.getKeyguardUpdateMonitorExt().shouldShowKgdAnim() && !this.mKeyguardMonitor.isKeyguardGoingAway() && !this.mUserSwitching && !FocusModeSettingsObserver.getsInstance().isFocusMode()) {
            z = true;
        }
        pictorialArrowView.setAllowStates(z);
        this.mPictorialArrowView.updateTipsState();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMessageViewState() {
        PictorialMessageViewInfo pictorialMessageViewInfo;
        StringBuilder sb = new StringBuilder();
        sb.append("updateMessageViewState, !mBouncerShow = ");
        sb.append(!this.mBouncerShow);
        sb.append(", !mKeyguardMonitor.isKeyguardGoingAway() = ");
        sb.append(!this.mKeyguardMonitor.isKeyguardGoingAway());
        sb.append(", mKeyguardMonitor.isShowing() = ");
        sb.append(this.mKeyguardMonitor.isShowing());
        sb.append(", !mShowWiredChargingAnimator = ");
        sb.append(!this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isChargingAnimatorShow());
        sb.append(", shouldShowKgdAnim = ");
        sb.append(this.mUpdateMonitor.getKeyguardUpdateMonitorExt().shouldShowKgdAnim());
        sb.append(", !isColorKeyguardLoad = ");
        sb.append(!this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad());
        sb.append(", mStatusBarState = ");
        sb.append(this.mStatusBarStateController.getState());
        sb.append(", !mUserSwitching = ");
        sb.append(!this.mUserSwitching);
        sb.append(", isInFocusMode = ");
        sb.append(FocusModeSettingsObserver.getsInstance().isFocusMode());
        KgdLogUtil.normal(TAG, sb.toString());
        removeCallbacks(this.mChargingDismissRunnable);
        if (!this.mUpdateMonitor.isBouncer() && this.mKeyguardMonitor.isShowing() && this.mStatusBarStateController.getState() == 1 && !this.mKeyguardMonitor.isKeyguardGoingAway() && !this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad() && (((pictorialMessageViewInfo = this.mViewInfo) == null || pictorialMessageViewInfo.isMessageViewShow()) && !this.mUserSwitching)) {
            this.mPictorialMessageView.setVisibility(0);
        } else {
            this.mPictorialMessageView.setVisibility(4);
        }
    }

    public void setOnTipsListener(OnTipsListener onTipsListener) {
        this.mTipsListener = onTipsListener;
        this.mPictorialArrowView.setOnTipsListener(onTipsListener);
        this.mPictorialEntryView.setOnTipsListener(onTipsListener);
    }

    @Override // com.coloros.systemui.keyguard.watcher.WallpaperChangeWatcher.Observer
    public void onWallpaperChange(KeyguardWallpaperInfo keyguardWallpaperInfo) {
        if (this.mPictorialMessageView == null || PictorialUtils.isSameWallpaperInfo(this.mWallpaperInfo, keyguardWallpaperInfo)) {
            return;
        }
        if (keyguardWallpaperInfo instanceof PictorialWallpaperInfo) {
            PictorialWallpaperInfo pictorialWallpaperInfo = (PictorialWallpaperInfo) keyguardWallpaperInfo;
            PictorialUtils.printWallInfo(TAG, "onWallpaperChange info", pictorialWallpaperInfo);
            this.mPictorialMessageView.applyWallpaperChange(new PictorialWallpaperInfo(pictorialWallpaperInfo), false);
            updateMessageViewState();
        } else {
            KgdLogUtil.normal(TAG, "onWallpaperChange info is null or local or engine");
            this.mPictorialMessageView.setVisibility(8);
            this.mPictorialMessageView.applyWallpaperChange(null, false);
        }
        this.mWallpaperInfo = keyguardWallpaperInfo;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.IPictorialMediatorCallback
    public void onMessageViewInfoChanged(PictorialMessageViewInfo pictorialMessageViewInfo) {
        if (pictorialMessageViewInfo != null) {
            KgdLogUtil.normal(TAG, "updateMessageViewInfo info = " + pictorialMessageViewInfo);
            this.mViewInfo = pictorialMessageViewInfo;
            updateMessageViewState();
            this.mPictorialArrowView.updateMessageViewInfo(pictorialMessageViewInfo);
            this.mPictorialEntryView.updateMessageViewInfo(pictorialMessageViewInfo);
            updateTipsViewState();
        }
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void attached() {
        updateViewState();
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mMonitorCallback);
        PictorialMediator.getInstance(this.mContext).registerCallback(this);
        PictorialStateWatcher.getInstance().addCallback(this.mPictorialStateObserver);
        WallpaperChangeWatcher.getInstance().addCallback((WallpaperChangeWatcher.Observer) this);
        ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).addCallback(this.mStateListener, 2);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void detached() {
        this.mPictorialArrowView.destroy();
        this.mPictorialEntryView.destroy();
        PictorialMediator.getInstance(this.mContext).unregisterCallback(this);
        WallpaperChangeWatcher.getInstance().removeCallback((WallpaperChangeWatcher.Observer) this);
        PictorialStateWatcher.getInstance().removeCallback(this.mPictorialStateObserver);
        this.mUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mMonitorCallback);
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).removeCallback(this.mStateListener);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageSelected(boolean z) {
        this.mSelect = z;
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void onPageScrollStateChanged(int i) {
        if (i == 1) {
            this.mPictorialArrowView.markShow();
            this.mPictorialEntryView.markShow();
            this.mScrolling = true;
            updateTipsViewState();
            return;
        }
        if (i == 2) {
            this.mScrolling = false;
            updateTipsViewState();
        }
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void hide() {
        updateTipsViewState();
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void show() {
        updateTipsViewState();
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void setProcessY(float f) {
        if (f < 0.0f) {
            f = 0.0f;
        } else if (f > 1.0f) {
            f = 1.0f;
        }
        if (KeyguardUtils.isFloatEqual(f, this.mCurrentProcessY)) {
            return;
        }
        setAlpha(f);
        this.mCurrentProcessY = f;
        updateTipsViewState();
    }

    @Override // com.coloros.systemui.keyguard.slider.IKeyguardSliderPager
    public void setQsExpanded(boolean z) {
        this.mQsExpanded = z;
        updateTipsViewState();
    }

    public /* synthetic */ void lambda$new$0$PictorialFunctionContainer() {
        KgdLogUtil.normal(TAG, "mChargingDismissRunnable run");
        updateMessageViewState();
    }
}
