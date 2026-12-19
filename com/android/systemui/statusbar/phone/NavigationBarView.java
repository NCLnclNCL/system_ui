package com.android.systemui.statusbar.phone;

import android.animation.LayoutTransition;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.TimeInterpolator;
import android.content.Context;
import android.content.pm.OppoPackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Region;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.DockedStackExistsListener;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.recents.Recents;
import com.android.systemui.recents.RecentsOnboarding;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.shared.system.WindowManagerWrapper;
import com.android.systemui.statusbar.policy.DeadZone;
import com.android.systemui.statusbar.policy.KeyButtonDrawable;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.navbar.AppNavigationBarList;
import com.coloros.systemui.navbar.GestureSideGuideBarView;
import com.coloros.systemui.navbar.GestureUpGuideBarView;
import com.coloros.systemui.navbar.observer.VirtualKeyCombinationTypeObserver;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarView extends FrameLayout implements NavigationModeController.ModeChangedListener {
    static final boolean ALTERNATE_CAR_MODE_UI = false;
    static final boolean DEBUG = false;
    static final boolean SLIPPERY_WHEN_DISABLED = true;
    static final String TAG = "StatusBar/NavBarView";
    private final Region mActiveRegion;
    private Rect mBackButtonBounds;
    private KeyButtonDrawable mBackIcon;
    private final NavigationBarTransitions mBarTransitions;
    private final SparseArray<ButtonDispatcher> mButtonDispatchers;
    private IObserverListener mChildModeListener;
    private Configuration mConfiguration;
    private final ContextualButtonGroup mContextualButtonGroup;
    private int mCurrentRotation;
    View mCurrentView;
    private final DeadZone mDeadZone;
    private boolean mDeadZoneConsuming;
    int mDisabledFlags;
    private KeyButtonDrawable mDockedIcon;
    private final Consumer<Boolean> mDockedListener;
    private boolean mDockedStackExists;
    private final EdgeBackGestureHandler mEdgeBackGestureHandler;
    private FloatingRotationButton mFloatingRotationButton;
    private boolean mForceHideHideIcon;
    private GestureSideGuideBarView mGestureSideGuideBarView;
    private GestureUpGuideBarView mGestureUpGuideBarView;
    private KeyButtonDrawable mHideIconFixed;
    private KeyButtonDrawable mHideIconUnfixed;
    private Rect mHomeButtonBounds;
    private KeyButtonDrawable mHomeDefaultIcon;
    private View mHorizontal;
    private final View.OnClickListener mImeSwitcherClickListener;
    private boolean mImeVisible;
    private boolean mInCarMode;
    private boolean mIsChildrenMode;
    private boolean mIsImmersiveEnable;
    private boolean mIsVertical;
    private boolean mLayoutTransitionsEnabled;
    boolean mLongClickableAccessibilityButton;
    private int mNavBarMode;
    int mNavigationIconHints;
    private NavigationBarInflaterView mNavigationInflaterView;
    private final ViewTreeObserver.OnComputeInternalInsetsListener mOnComputeInternalInsetsListener;
    private OnVerticalChangedListener mOnVerticalChangedListener;
    private final OverviewProxyService mOverviewProxyService;
    private NotificationPanelView mPanelView;
    private final View.AccessibilityDelegate mQuickStepAccessibilityDelegate;
    private KeyButtonDrawable mRecentIcon;
    private Rect mRecentsButtonBounds;
    private RecentsOnboarding mRecentsOnboarding;
    private Rect mRotationButtonBounds;
    private RotationButtonController mRotationButtonController;
    private ScreenPinningNotify mScreenPinningNotify;
    boolean mShowAccessibilityButton;
    private StatusBar mStatusBar;
    private NavBarTintController mTintController;
    private Configuration mTmpLastConfiguration;
    private int[] mTmpPosition;
    private final NavTransitionListener mTransitionListener;
    private boolean mUseCarModeUi;
    private View mVertical;
    private boolean mWakeAndUnlocking;

    public interface OnVerticalChangedListener {
        void onVerticalChanged(boolean z);
    }

    private static String visibilityToString(int i) {
        if (i != 4) {
            return i != 8 ? "VISIBLE" : "GONE";
        }
        return "INVISIBLE";
    }

    public /* synthetic */ void lambda$new$0$NavigationBarView(boolean z) {
        onChildrenModeChanged();
    }

    private void onChildrenModeChanged() {
        this.mIsChildrenMode = ChildrenModeObserver.getInstance().isChildrenMode();
        if (ColorOSNavigationBarManager.getInstance().getNavState() != 0) {
            return;
        }
        setAccessibilityButtonState(this.mShowAccessibilityButton, this.mLongClickableAccessibilityButton);
    }

    private class NavTransitionListener implements LayoutTransition.TransitionListener {
        private boolean mBackTransitioning;
        private long mDuration;
        private boolean mHomeAppearing;
        private TimeInterpolator mInterpolator;
        private long mStartDelay;

        private NavTransitionListener() {
        }

        @Override // android.animation.LayoutTransition.TransitionListener
        public void startTransition(LayoutTransition layoutTransition, ViewGroup viewGroup, View view, int i) {
            if (view.getId() == R.id.back) {
                this.mBackTransitioning = true;
                return;
            }
            if (view.getId() == R.id.home && i == 2) {
                this.mHomeAppearing = true;
                this.mStartDelay = layoutTransition.getStartDelay(i);
                this.mDuration = layoutTransition.getDuration(i);
                this.mInterpolator = layoutTransition.getInterpolator(i);
            }
        }

        @Override // android.animation.LayoutTransition.TransitionListener
        public void endTransition(LayoutTransition layoutTransition, ViewGroup viewGroup, View view, int i) {
            if (view.getId() == R.id.back) {
                this.mBackTransitioning = false;
            } else if (view.getId() == R.id.home && i == 2) {
                this.mHomeAppearing = false;
            }
        }

        public void onBackAltCleared() {
            ButtonDispatcher backButton = NavigationBarView.this.getBackButton();
            if (!this.mBackTransitioning && backButton.getVisibility() == 0 && this.mHomeAppearing && NavigationBarView.this.getHomeButton().getAlpha() == 0.0f) {
                NavigationBarView.this.getBackButton().setAlpha(0.0f);
                ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(backButton, "alpha", 0.0f, 1.0f);
                objectAnimatorOfFloat.setStartDelay(this.mStartDelay);
                objectAnimatorOfFloat.setDuration(this.mDuration);
                objectAnimatorOfFloat.setInterpolator(this.mInterpolator);
                objectAnimatorOfFloat.start();
            }
        }
    }

    public /* synthetic */ void lambda$new$1$NavigationBarView(ViewTreeObserver.InternalInsetsInfo internalInsetsInfo) {
        if (!QuickStepContract.isGesturalMode(this.mNavBarMode) || this.mImeVisible) {
            internalInsetsInfo.setTouchableInsets(0);
            return;
        }
        internalInsetsInfo.setTouchableInsets(3);
        ButtonDispatcher imeSwitchButton = getImeSwitchButton();
        if (imeSwitchButton.getVisibility() == 0) {
            int[] iArr = new int[2];
            View currentView = imeSwitchButton.getCurrentView();
            currentView.getLocationInWindow(iArr);
            internalInsetsInfo.touchableRegion.set(iArr[0], iArr[1], iArr[0] + currentView.getWidth(), iArr[1] + currentView.getHeight());
            return;
        }
        internalInsetsInfo.touchableRegion.setEmpty();
    }

    public NavigationBarView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCurrentView = null;
        this.mCurrentRotation = -1;
        this.mDisabledFlags = 0;
        this.mNavigationIconHints = 0;
        this.mNavBarMode = 0;
        this.mHomeButtonBounds = new Rect();
        this.mBackButtonBounds = new Rect();
        this.mRecentsButtonBounds = new Rect();
        this.mRotationButtonBounds = new Rect();
        this.mActiveRegion = new Region();
        this.mTmpPosition = new int[2];
        this.mDeadZoneConsuming = false;
        this.mTransitionListener = new NavTransitionListener();
        this.mLayoutTransitionsEnabled = true;
        this.mUseCarModeUi = false;
        this.mInCarMode = false;
        this.mButtonDispatchers = new SparseArray<>();
        this.mForceHideHideIcon = false;
        this.mIsImmersiveEnable = false;
        this.mChildModeListener = new IObserverListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarView$-Z_75dN9kOuYideS_CoOG5Ji5F8
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$NavigationBarView(z);
            }
        };
        this.mIsChildrenMode = false;
        this.mImeSwitcherClickListener = new View.OnClickListener() { // from class: com.android.systemui.statusbar.phone.NavigationBarView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ((InputMethodManager) NavigationBarView.this.mContext.getSystemService(InputMethodManager.class)).showInputMethodPickerFromSystem(true, NavigationBarView.this.getContext().getDisplayId());
            }
        };
        this.mQuickStepAccessibilityDelegate = new View.AccessibilityDelegate() { // from class: com.android.systemui.statusbar.phone.NavigationBarView.2
            private AccessibilityNodeInfo.AccessibilityAction mToggleOverviewAction;

            @Override // android.view.View.AccessibilityDelegate
            public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo accessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                if (this.mToggleOverviewAction == null) {
                    this.mToggleOverviewAction = new AccessibilityNodeInfo.AccessibilityAction(R.id.action_toggle_overview, NavigationBarView.this.getContext().getString(R.string.quick_step_accessibility_toggle_overview));
                }
                accessibilityNodeInfo.addAction(this.mToggleOverviewAction);
            }

            @Override // android.view.View.AccessibilityDelegate
            public boolean performAccessibilityAction(View view, int i, Bundle bundle) {
                if (i == R.id.action_toggle_overview) {
                    ((Recents) SysUiServiceProvider.getComponent(NavigationBarView.this.getContext(), Recents.class)).toggleRecentApps();
                    return true;
                }
                return super.performAccessibilityAction(view, i, bundle);
            }
        };
        this.mOnComputeInternalInsetsListener = new ViewTreeObserver.OnComputeInternalInsetsListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarView$WQ2elRJ1hRf9e2F3pGRUahA9MfY
            public final void onComputeInternalInsets(ViewTreeObserver.InternalInsetsInfo internalInsetsInfo) {
                this.f$0.lambda$new$1$NavigationBarView(internalInsetsInfo);
            }
        };
        this.mDockedListener = new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarView$qTtA7p55WXWJcNdb5MRaUYvroiw
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$new$3$NavigationBarView((Boolean) obj);
            }
        };
        this.mIsVertical = false;
        this.mShowAccessibilityButton = false;
        this.mLongClickableAccessibilityButton = false;
        this.mIsChildrenMode = ChildrenModeObserver.getInstance().isChildrenMode();
        ChildrenModeObserver.getInstance().addListener(this.mChildModeListener);
        this.mNavBarMode = ((NavigationModeController) Dependency.get(NavigationModeController.class)).addListener(this);
        boolean zIsGesturalMode = QuickStepContract.isGesturalMode(this.mNavBarMode);
        this.mContextualButtonGroup = new ContextualButtonGroup(R.id.menu_container);
        ContextualButton contextualButton = new ContextualButton(R.id.ime_switcher, R.drawable.ic_ime_switcher_default);
        RotationContextButton rotationContextButton = new RotationContextButton(R.id.rotate_suggestion, R.drawable.ic_sysbar_rotate_button);
        ContextualButton contextualButton2 = new ContextualButton(R.id.accessibility_button, R.drawable.ic_sysbar_accessibility_button);
        this.mContextualButtonGroup.addButton(contextualButton);
        if (!zIsGesturalMode) {
            this.mContextualButtonGroup.addButton(rotationContextButton);
        }
        this.mContextualButtonGroup.addButton(contextualButton2);
        this.mOverviewProxyService = (OverviewProxyService) Dependency.get(OverviewProxyService.class);
        this.mRecentsOnboarding = new RecentsOnboarding(context, this.mOverviewProxyService);
        this.mFloatingRotationButton = new FloatingRotationButton(context);
        this.mRotationButtonController = new RotationButtonController(context, R.style.RotateButtonCCWStart90, zIsGesturalMode ? this.mFloatingRotationButton : rotationContextButton);
        ContextualButton contextualButton3 = new ContextualButton(R.id.back, 0);
        this.mConfiguration = new Configuration();
        this.mTmpLastConfiguration = new Configuration();
        this.mConfiguration.updateFrom(context.getResources().getConfiguration());
        this.mScreenPinningNotify = new ScreenPinningNotify(this.mContext);
        this.mBarTransitions = new NavigationBarTransitions(this);
        this.mButtonDispatchers.put(R.id.back, contextualButton3);
        this.mButtonDispatchers.put(R.id.home, new ButtonDispatcher(R.id.home));
        this.mButtonDispatchers.put(R.id.home_handle, new ButtonDispatcher(R.id.home_handle));
        this.mButtonDispatchers.put(R.id.recent_apps, new ButtonDispatcher(R.id.recent_apps));
        this.mButtonDispatchers.put(R.id.ime_switcher, contextualButton);
        this.mButtonDispatchers.put(R.id.accessibility_button, contextualButton2);
        this.mButtonDispatchers.put(R.id.rotate_suggestion, rotationContextButton);
        this.mButtonDispatchers.put(R.id.menu_container, this.mContextualButtonGroup);
        this.mDeadZone = new DeadZone(this);
        this.mButtonDispatchers.put(R.id.oppo_hide, new ButtonDispatcher(R.id.oppo_hide));
        this.mEdgeBackGestureHandler = new EdgeBackGestureHandler(context, this.mOverviewProxyService);
        this.mTintController = new NavBarTintController(this, getLightTransitionsController());
    }

    public NavBarTintController getTintController() {
        return this.mTintController;
    }

    public NavigationBarTransitions getBarTransitions() {
        return this.mBarTransitions;
    }

    public LightBarTransitionsController getLightTransitionsController() {
        return this.mBarTransitions.getLightTransitionsController();
    }

    public void setComponents(NotificationPanelView notificationPanelView, AssistManager assistManager) {
        this.mPanelView = notificationPanelView;
        updateSystemUiStateFlags();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        this.mTintController.onDraw();
    }

    public void setOnVerticalChangedListener(OnVerticalChangedListener onVerticalChangedListener) {
        this.mOnVerticalChangedListener = onVerticalChangedListener;
        notifyVerticalChangedListener(this.mIsVertical);
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return super.onInterceptTouchEvent(motionEvent);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        shouldDeadZoneConsumeTouchEvents(motionEvent);
        return super.onTouchEvent(motionEvent);
    }

    void onBarTransition(int i) {
        ColorOSNavigationBarManager.getInstance().onBarTransition(i);
        if (i == 0) {
            this.mTintController.stop();
        } else {
            this.mTintController.start();
        }
    }

    private boolean shouldDeadZoneConsumeTouchEvents(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mDeadZoneConsuming = false;
        }
        if (!this.mDeadZone.onTouchEvent(motionEvent) && !this.mDeadZoneConsuming) {
            return false;
        }
        if (actionMasked == 0) {
            setSlippery(true);
            this.mDeadZoneConsuming = true;
        } else if (actionMasked == 1 || actionMasked == 3) {
            updateSlippery();
            this.mDeadZoneConsuming = false;
        }
        return true;
    }

    public void abortCurrentGesture() {
        getHomeButton().abortCurrentGesture();
    }

    public View getCurrentView() {
        return this.mCurrentView;
    }

    public RotationButtonController getRotationButtonController() {
        return this.mRotationButtonController;
    }

    public FloatingRotationButton getFloatingRotationButton() {
        return this.mFloatingRotationButton;
    }

    public ButtonDispatcher getRecentsButton() {
        return this.mButtonDispatchers.get(R.id.recent_apps);
    }

    public ButtonDispatcher getBackButton() {
        return this.mButtonDispatchers.get(R.id.back);
    }

    public ButtonDispatcher getHomeButton() {
        return this.mButtonDispatchers.get(R.id.home);
    }

    public ButtonDispatcher getImeSwitchButton() {
        return this.mButtonDispatchers.get(R.id.ime_switcher);
    }

    public ButtonDispatcher getAccessibilityButton() {
        return this.mButtonDispatchers.get(R.id.accessibility_button);
    }

    public RotationContextButton getRotateSuggestionButton() {
        return (RotationContextButton) this.mButtonDispatchers.get(R.id.rotate_suggestion);
    }

    public ButtonDispatcher getHomeHandle() {
        return this.mButtonDispatchers.get(R.id.home_handle);
    }

    public SparseArray<ButtonDispatcher> getButtonDispatchers() {
        return this.mButtonDispatchers;
    }

    public boolean isRecentsButtonVisible() {
        return getRecentsButton().getVisibility() == 0;
    }

    public boolean isOverviewEnabled() {
        return (this.mDisabledFlags & 16777216) == 0;
    }

    public boolean isQuickStepSwipeUpEnabled() {
        return this.mOverviewProxyService.shouldShowSwipeUpUI() && isOverviewEnabled();
    }

    private void reloadNavIcons() {
        updateIcons(Configuration.EMPTY);
    }

    private void updateIcons(Configuration configuration) {
        boolean z = configuration.orientation != this.mConfiguration.orientation;
        boolean z2 = configuration.densityDpi != this.mConfiguration.densityDpi;
        boolean z3 = configuration.getLayoutDirection() != this.mConfiguration.getLayoutDirection();
        if (z || z2) {
            this.mDockedIcon = getDrawable(R.drawable.ic_sysbar_docked);
            this.mHomeDefaultIcon = getHomeDrawable();
        }
        if (z2 || z3) {
            this.mRecentIcon = getDrawable(R.drawable.ic_sysbar_recent);
            this.mContextualButtonGroup.updateIcons();
        }
        if (z || z2 || z3) {
            this.mBackIcon = getBackDrawable();
        }
        this.mHideIconFixed = getDrawable(R.drawable.ic_navbar_hide_fixed, true);
        this.mHideIconUnfixed = getDrawable(R.drawable.ic_navbar_hide_unfixed, true);
    }

    public KeyButtonDrawable getBackDrawable() {
        KeyButtonDrawable drawable = getDrawable(getBackDrawableRes());
        orientBackButton(drawable);
        return drawable;
    }

    public int getBackDrawableRes() {
        return chooseNavigationIconDrawableRes(R.drawable.ic_sysbar_back, R.drawable.ic_sysbar_back_quick_step);
    }

    public KeyButtonDrawable getHomeDrawable() {
        KeyButtonDrawable drawable;
        if (ColorOSFeatureOption.isColorOSStyle() ? this.mOverviewProxyService.isOriginalGestureNavigation() : this.mOverviewProxyService.shouldShowSwipeUpUI()) {
            drawable = getDrawable(ColorOSFeatureOption.isColorOSStyle() ? R.drawable.ic_sysbar_p_home : R.drawable.ic_sysbar_home_quick_step);
        } else {
            drawable = getDrawable(R.drawable.ic_sysbar_home);
        }
        orientHomeButton(drawable);
        return drawable;
    }

    private void orientBackButton(KeyButtonDrawable keyButtonDrawable) {
        this.mConfiguration.getLayoutDirection();
        if (keyButtonDrawable.getRotation() == 0.0f) {
            return;
        }
        if (QuickStepContract.isGesturalMode(this.mNavBarMode)) {
            keyButtonDrawable.setRotation(0.0f);
            return;
        }
        if (!this.mOverviewProxyService.shouldShowSwipeUpUI()) {
            boolean z = this.mIsVertical;
        }
        ObjectAnimator objectAnimatorOfPropertyValuesHolder = ObjectAnimator.ofPropertyValuesHolder(keyButtonDrawable, PropertyValuesHolder.ofFloat(KeyButtonDrawable.KEY_DRAWABLE_ROTATE, 0.0f), PropertyValuesHolder.ofFloat(KeyButtonDrawable.KEY_DRAWABLE_TRANSLATE_Y, 0.0f));
        objectAnimatorOfPropertyValuesHolder.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        objectAnimatorOfPropertyValuesHolder.setDuration(200L);
        objectAnimatorOfPropertyValuesHolder.start();
    }

    private void orientHomeButton(KeyButtonDrawable keyButtonDrawable) {
        keyButtonDrawable.setRotation(this.mIsVertical ? 90.0f : 0.0f);
    }

    private KeyButtonDrawable chooseNavigationIconDrawable(int i, int i2) {
        return getDrawable(chooseNavigationIconDrawableRes(i, i2));
    }

    private int chooseNavigationIconDrawableRes(int i, int i2) {
        return this.mOverviewProxyService.shouldShowSwipeUpUI() ? i2 : i;
    }

    private KeyButtonDrawable getDrawable(int i) {
        return KeyButtonDrawable.create(this.mContext, i, true);
    }

    private KeyButtonDrawable getDrawable(int i, boolean z) {
        return KeyButtonDrawable.create(this.mContext, i, z);
    }

    public void setWindowVisible(boolean z) {
        this.mTintController.setWindowVisible(z);
        this.mRotationButtonController.onNavigationBarWindowVisibilityChange(z);
    }

    @Override // android.view.View
    public void setLayoutDirection(int i) {
        reloadNavIcons();
        super.setLayoutDirection(i);
    }

    public void setNavigationIconHints(int i) {
        if (i == this.mNavigationIconHints) {
            return;
        }
        boolean z = (i & 1) != 0;
        if (z != ((this.mNavigationIconHints & 1) != 0)) {
            onImeVisibilityChanged(z);
        }
        this.mNavigationIconHints = i;
        updateNavButtonIcons();
    }

    private void onImeVisibilityChanged(boolean z) {
        if (!z) {
            this.mTransitionListener.onBackAltCleared();
        }
        this.mImeVisible = z;
        this.mRotationButtonController.getRotationButton().setCanShowRotationButton(!this.mImeVisible);
    }

    public void setDisabledFlags(int i) {
        if (this.mDisabledFlags == i) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "setDisabledFlags: , mDisabledFlags: " + this.mDisabledFlags + ", disabledFlags: " + i);
        boolean zIsOverviewEnabled = isOverviewEnabled();
        this.mDisabledFlags = i;
        if (!zIsOverviewEnabled && isOverviewEnabled()) {
            reloadNavIcons();
        }
        updateNavButtonIcons();
        updateSlippery();
        setUpSwipeUpOnboarding(isQuickStepSwipeUpEnabled());
        updateSystemUiStateFlags();
    }

    public int getDisableFlag() {
        return this.mDisabledFlags;
    }

    public void updateNavButtonIcons() {
        LayoutTransition layoutTransition;
        boolean z;
        boolean z2 = (this.mNavigationIconHints & 1) != 0;
        KeyButtonDrawable keyButtonDrawable = this.mBackIcon;
        orientBackButton(keyButtonDrawable);
        KeyButtonDrawable keyButtonDrawable2 = this.mHomeDefaultIcon;
        if (!this.mUseCarModeUi) {
            orientHomeButton(keyButtonDrawable2);
        }
        getHomeButton().setImageDrawable(keyButtonDrawable2);
        getBackButton().setImageDrawable(keyButtonDrawable);
        getHideButton().setImageDrawable(getHideIcon(this.mIsImmersiveEnable));
        updateRecentsIcon();
        this.mContextualButtonGroup.setButtonVisibility(R.id.ime_switcher, (this.mNavigationIconHints & 2) != 0);
        this.mBarTransitions.reapplyDarkIntensity();
        boolean z3 = QuickStepContract.isGesturalMode(this.mNavBarMode) || (this.mDisabledFlags & 2097152) != 0;
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "updateNavButtonIcons (b/113914868): home disabled=" + z3 + " mDisabledFlags=" + this.mDisabledFlags);
        boolean zIsRecentsButtonDisabled = isRecentsButtonDisabled();
        boolean z4 = !z2 && (QuickStepContract.isGesturalMode(this.mNavBarMode) || (this.mDisabledFlags & 4194304) != 0);
        boolean zIsClosedSuperFirewall = new OppoPackageManager(this.mContext).isClosedSuperFirewall();
        boolean z5 = z4 & zIsClosedSuperFirewall;
        boolean z6 = z3 & zIsClosedSuperFirewall;
        boolean z7 = zIsRecentsButtonDisabled & zIsClosedSuperFirewall;
        boolean zIsScreenPinningActive = ActivityManagerWrapper.getInstance().isScreenPinningActive();
        if (this.mOverviewProxyService.isEnabled()) {
            if (ColorOSFeatureOption.isOppoSystemuiNavigationBarUi()) {
                z = NavBarSettingsValueProxy.getNavType(this.mContext) == 0 && (VirtualKeyCombinationTypeObserver.getInstance().getVirtualKeyCombinationType() == 2 || VirtualKeyCombinationTypeObserver.getInstance().getVirtualKeyCombinationType() == 3);
            } else {
                z = !QuickStepContract.isLegacyMode(this.mNavBarMode);
            }
            z7 |= z;
            if (zIsScreenPinningActive) {
                z5 = false;
                z6 = false;
            }
        } else if (zIsScreenPinningActive) {
            z5 = false;
            z7 = false;
        }
        ViewGroup viewGroup = (ViewGroup) getCurrentView().findViewById(R.id.nav_buttons);
        if (viewGroup != null && (layoutTransition = viewGroup.getLayoutTransition()) != null && !layoutTransition.getTransitionListeners().contains(this.mTransitionListener)) {
            layoutTransition.addTransitionListener(this.mTransitionListener);
        }
        StatusBar statusBar = this.mStatusBar;
        if (statusBar != null && !statusBar.getUserSetup()) {
            z6 = true;
            z7 = true;
        }
        if (Util.disableHomeAndMenuInCollectFinger(this.mContext)) {
            z6 = (this.mDisabledFlags & 2097152) != 0;
            z7 = (this.mDisabledFlags & 16777216) != 0;
        }
        getBackButton().setVisibility(z5 ? 4 : 0);
        getHomeButton().setVisibility(z6 ? 4 : 0);
        getRecentsButton().setVisibility(z7 ? 4 : 0);
        getHideButton().setImageDrawable(getHideIcon(this.mIsImmersiveEnable));
    }

    @VisibleForTesting
    boolean isRecentsButtonDisabled() {
        return (!this.mUseCarModeUi && isOverviewEnabled() && getContext().getDisplayId() == 0) ? false : true;
    }

    private Display getContextDisplay() {
        return getContext().getDisplay();
    }

    public void setLayoutTransitionsEnabled(boolean z) {
        this.mLayoutTransitionsEnabled = z;
        updateLayoutTransitionsEnabled();
    }

    public void setWakeAndUnlocking(boolean z) {
        setUseFadingAnimations(z);
        this.mWakeAndUnlocking = z;
        updateLayoutTransitionsEnabled();
    }

    private void updateLayoutTransitionsEnabled() {
        boolean z = !this.mWakeAndUnlocking && this.mLayoutTransitionsEnabled;
        LayoutTransition layoutTransition = ((ViewGroup) getCurrentView().findViewById(R.id.nav_buttons)).getLayoutTransition();
        if (layoutTransition != null) {
            if (z) {
                layoutTransition.enableTransitionType(2);
                layoutTransition.enableTransitionType(3);
                layoutTransition.enableTransitionType(0);
                layoutTransition.enableTransitionType(1);
                return;
            }
            layoutTransition.disableTransitionType(2);
            layoutTransition.disableTransitionType(3);
            layoutTransition.disableTransitionType(0);
            layoutTransition.disableTransitionType(1);
        }
    }

    private void setUseFadingAnimations(boolean z) {
        WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) ((ViewGroup) getParent()).getLayoutParams();
        if (layoutParams != null) {
            boolean z2 = layoutParams.windowAnimations != 0;
            if (!z2 && z) {
                layoutParams.windowAnimations = R.style.Animation_NavigationBarFadeIn;
            } else if (!z2 || z) {
                return;
            } else {
                layoutParams.windowAnimations = 0;
            }
            ((WindowManager) getContext().getSystemService("window")).updateViewLayout((View) getParent(), layoutParams);
        }
    }

    public void onPanelExpandedChange() {
        updateSlippery();
        updateSystemUiStateFlags();
        updateHideIconVisibility();
    }

    public void updateSystemUiStateFlags() {
        StringBuilder sb = new StringBuilder();
        sb.append("updateSystemUiStateFlags: , DISABLE_RECENT: ");
        sb.append((this.mDisabledFlags & 16777216) != 0);
        sb.append(", DISABLE_HOME: ");
        sb.append((this.mDisabledFlags & 2097152) != 0);
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, sb.toString());
        int displayId = this.mContext.getDisplayId();
        this.mOverviewProxyService.setSystemUiStateFlag(1, ActivityManagerWrapper.getInstance().isScreenPinningActive(), displayId);
        this.mOverviewProxyService.setSystemUiStateFlag(128, (16777216 & this.mDisabledFlags) != 0, displayId);
        this.mOverviewProxyService.setSystemUiStateFlag(256, (2097152 & this.mDisabledFlags) != 0, displayId);
        if (this.mPanelView != null) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "updateSystemUiStateFlags: , DISABLE_PANEL_EXPANDED: " + this.mPanelView.isFullyExpanded());
            this.mOverviewProxyService.setSystemUiStateFlag(4, this.mPanelView.isFullyExpanded(), displayId);
        }
    }

    public void updateStates() {
        boolean zShouldShowSwipeUpUI = this.mOverviewProxyService.shouldShowSwipeUpUI();
        LogUtil.normal(LogUtil.TAG_NAVBAR, "updateStates", "showSwipeUpUI:" + zShouldShowSwipeUpUI);
        NavigationBarInflaterView navigationBarInflaterView = this.mNavigationInflaterView;
        if (navigationBarInflaterView != null) {
            navigationBarInflaterView.onLikelyDefaultLayoutChange();
        }
        updateSlippery();
        reloadNavIcons();
        updateNavButtonIcons();
        setUpSwipeUpOnboarding(isQuickStepSwipeUpEnabled());
        if (NavBarSettingsValueProxy.getNavState(this.mContext) != 3) {
            WindowManagerWrapper.getInstance().setNavBarVirtualKeyHapticFeedbackEnabled(!zShouldShowSwipeUpUI);
        }
        getHomeButton().setAccessibilityDelegate(zShouldShowSwipeUpUI ? this.mQuickStepAccessibilityDelegate : null);
    }

    public void updateSlippery() {
        setSlippery(!isQuickStepSwipeUpEnabled() || (this.mPanelView.isFullyExpanded() && !this.mPanelView.isCollapsing()));
    }

    private void setSlippery(boolean z) {
        setWindowFlag(536870912, z);
    }

    private void setWindowFlag(int i, boolean z) {
        WindowManager.LayoutParams layoutParams;
        ViewGroup viewGroup = (ViewGroup) getParent();
        if (viewGroup == null || (layoutParams = (WindowManager.LayoutParams) viewGroup.getLayoutParams()) == null) {
            return;
        }
        if (z == ((layoutParams.flags & i) != 0)) {
            return;
        }
        if (z) {
            layoutParams.flags = i | layoutParams.flags;
        } else {
            layoutParams.flags = (~i) & layoutParams.flags;
        }
        ((WindowManager) getContext().getSystemService("window")).updateViewLayout(viewGroup, layoutParams);
    }

    @Override // com.android.systemui.statusbar.phone.NavigationModeController.ModeChangedListener
    public void onNavigationModeChanged(int i) {
        Context currentUserContext = ((NavigationModeController) Dependency.get(NavigationModeController.class)).getCurrentUserContext();
        this.mNavBarMode = i;
        this.mBarTransitions.onNavigationModeChanged(this.mNavBarMode);
        this.mEdgeBackGestureHandler.onNavigationModeChanged(this.mNavBarMode, currentUserContext);
        this.mRecentsOnboarding.onNavigationModeChanged(this.mNavBarMode);
        getRotateSuggestionButton().onNavigationModeChanged(this.mNavBarMode);
        this.mTintController.onNavigationModeChanged(this.mNavBarMode);
        if (QuickStepContract.isGesturalMode(this.mNavBarMode)) {
            this.mTintController.start();
        } else {
            this.mTintController.stop();
        }
    }

    public void setAccessibilityButtonState(boolean z, boolean z2) {
        this.mShowAccessibilityButton = z;
        this.mLongClickableAccessibilityButton = z2;
        if (this.mIsChildrenMode) {
            z = false;
        }
        getAccessibilityButton().setLongClickable(z2);
        this.mContextualButtonGroup.setButtonVisibility(R.id.accessibility_button, z);
    }

    void hideRecentsOnboarding() {
        this.mRecentsOnboarding.hide(true);
    }

    @Override // android.view.View
    public void onFinishInflate() {
        this.mNavigationInflaterView = (NavigationBarInflaterView) findViewById(R.id.navigation_inflater);
        this.mNavigationInflaterView.setButtonDispatchers(this.mButtonDispatchers);
        this.mGestureUpGuideBarView = (GestureUpGuideBarView) findViewById(R.id.gesture_guide_bar);
        this.mNavigationInflaterView.setNavigationBarView(this);
        this.mGestureSideGuideBarView = (GestureSideGuideBarView) findViewById(R.id.gesture_side_guide_bar);
        getImeSwitchButton().setOnClickListener(this.mImeSwitcherClickListener);
        DockedStackExistsListener.register(this.mDockedListener);
        updateOrientationViews();
        reloadNavIcons();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        this.mDeadZone.onDraw(canvas);
        super.onDraw(canvas);
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        this.mActiveRegion.setEmpty();
        updateButtonLocation(getBackButton(), this.mBackButtonBounds, true);
        updateButtonLocation(getHomeButton(), this.mHomeButtonBounds, false);
        updateButtonLocation(getRecentsButton(), this.mRecentsButtonBounds, false);
        updateButtonLocation(getRotateSuggestionButton(), this.mRotationButtonBounds, true);
        this.mOverviewProxyService.onActiveNavBarRegionChanges(this.mActiveRegion);
        this.mRecentsOnboarding.setNavBarHeight(getMeasuredHeight());
    }

    private void updateButtonLocation(ButtonDispatcher buttonDispatcher, Rect rect, boolean z) {
        View currentView = buttonDispatcher.getCurrentView();
        if (currentView == null) {
            rect.setEmpty();
            return;
        }
        float translationX = currentView.getTranslationX();
        float translationY = currentView.getTranslationY();
        currentView.setTranslationX(0.0f);
        currentView.setTranslationY(0.0f);
        if (z) {
            currentView.getLocationOnScreen(this.mTmpPosition);
            int[] iArr = this.mTmpPosition;
            rect.set(iArr[0], iArr[1], iArr[0] + currentView.getMeasuredWidth(), this.mTmpPosition[1] + currentView.getMeasuredHeight());
            this.mActiveRegion.op(rect, Region.Op.UNION);
        }
        currentView.getLocationInWindow(this.mTmpPosition);
        int[] iArr2 = this.mTmpPosition;
        rect.set(iArr2[0], iArr2[1], iArr2[0] + currentView.getMeasuredWidth(), this.mTmpPosition[1] + currentView.getMeasuredHeight());
        currentView.setTranslationX(translationX);
        currentView.setTranslationY(translationY);
    }

    private void updateOrientationViews() {
        this.mHorizontal = findViewById(R.id.horizontal);
        this.mVertical = findViewById(R.id.vertical);
        updateCurrentView();
    }

    boolean needsReorient(int i) {
        return this.mCurrentRotation != i;
    }

    private void updateCurrentView() {
        resetViews();
        this.mCurrentView = this.mIsVertical ? this.mVertical : this.mHorizontal;
        this.mCurrentView.setVisibility(0);
        this.mNavigationInflaterView.setVertical(this.mIsVertical);
        this.mCurrentRotation = getContextDisplay().getRotation();
        this.mNavigationInflaterView.setAlternativeOrder(this.mCurrentRotation == 1);
        this.mNavigationInflaterView.updateButtonDispatchersCurrentView();
        updateLayoutTransitionsEnabled();
    }

    private void resetViews() {
        this.mHorizontal.setVisibility(8);
        this.mVertical.setVisibility(8);
    }

    private void updateRecentsIcon() {
        this.mDockedIcon.setRotation((this.mDockedStackExists && this.mIsVertical) ? 90.0f : 0.0f);
        getRecentsButton().setImageDrawable(this.mDockedStackExists ? this.mDockedIcon : this.mRecentIcon);
        this.mBarTransitions.reapplyDarkIntensity();
    }

    public void showPinningEnterExitToast(boolean z) {
        if (z) {
            this.mScreenPinningNotify.showPinningStartToast();
        } else {
            this.mScreenPinningNotify.showPinningExitToast();
        }
    }

    public void showPinningEscapeToast() {
        this.mScreenPinningNotify.showEscapeToast(isRecentsButtonVisible());
    }

    public boolean isVertical() {
        return this.mIsVertical;
    }

    public void reorient() {
        updateCurrentView();
        ((NavigationBarFrame) getRootView()).setDeadZone(this.mDeadZone);
        this.mDeadZone.onConfigurationChanged(this.mCurrentRotation);
        this.mBarTransitions.init();
        if (!isLayoutDirectionResolved()) {
            resolveLayoutDirection();
        }
        updateNavButtonIcons();
        getHomeButton().setVertical(this.mIsVertical);
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        int dimensionPixelSize;
        int size = View.MeasureSpec.getSize(i);
        int size2 = View.MeasureSpec.getSize(i2);
        boolean z = size > 0 && size2 > size && !QuickStepContract.isGesturalMode(this.mNavBarMode);
        if (z != this.mIsVertical) {
            this.mIsVertical = z;
            reorient();
            notifyVerticalChangedListener(z);
        }
        if (QuickStepContract.isGesturalMode(this.mNavBarMode)) {
            if (this.mIsVertical) {
                dimensionPixelSize = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_height_landscape);
            } else {
                dimensionPixelSize = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_height);
            }
            this.mBarTransitions.setBackgroundFrame(new Rect(0, getResources().getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_frame_height) - dimensionPixelSize, size, size2));
        }
        super.onMeasure(i, i2);
    }

    private void notifyVerticalChangedListener(boolean z) {
        OnVerticalChangedListener onVerticalChangedListener = this.mOnVerticalChangedListener;
        if (onVerticalChangedListener != null) {
            onVerticalChangedListener.onVerticalChanged(z);
        }
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mTmpLastConfiguration.updateFrom(this.mConfiguration);
        this.mConfiguration.updateFrom(configuration);
        boolean zUpdateCarMode = updateCarMode();
        updateIcons(this.mTmpLastConfiguration);
        updateRecentsIcon();
        this.mRecentsOnboarding.onConfigurationChanged(this.mConfiguration);
        if (!zUpdateCarMode && this.mTmpLastConfiguration.densityDpi == this.mConfiguration.densityDpi && this.mTmpLastConfiguration.getLayoutDirection() == this.mConfiguration.getLayoutDirection()) {
            return;
        }
        updateNavButtonIcons();
    }

    private boolean updateCarMode() {
        Configuration configuration = this.mConfiguration;
        if (configuration != null) {
            boolean z = (configuration.uiMode & 15) == 3;
            if (z != this.mInCarMode) {
                this.mInCarMode = z;
                this.mUseCarModeUi = false;
            }
        }
        return false;
    }

    private String getResourceName(int i) {
        if (i == 0) {
            return "(null)";
        }
        try {
            return getContext().getResources().getResourceName(i);
        } catch (Resources.NotFoundException unused) {
            return "(unknown)";
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        requestApplyInsets();
        reorient();
        onNavigationModeChanged(this.mNavBarMode);
        setUpSwipeUpOnboarding(isQuickStepSwipeUpEnabled());
        RotationButtonController rotationButtonController = this.mRotationButtonController;
        if (rotationButtonController != null) {
            rotationButtonController.registerListeners();
        }
        this.mEdgeBackGestureHandler.onNavBarAttached();
        getViewTreeObserver().addOnComputeInternalInsetsListener(this.mOnComputeInternalInsetsListener);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ChildrenModeObserver.getInstance().removeListener(this.mChildModeListener);
        ((NavigationModeController) Dependency.get(NavigationModeController.class)).removeListener(this);
        setUpSwipeUpOnboarding(false);
        for (int i = 0; i < this.mButtonDispatchers.size(); i++) {
            this.mButtonDispatchers.valueAt(i).onDestroy();
        }
        RotationButtonController rotationButtonController = this.mRotationButtonController;
        if (rotationButtonController != null) {
            rotationButtonController.unregisterListeners();
        }
        this.mEdgeBackGestureHandler.onNavBarDetached();
        getViewTreeObserver().removeOnComputeInternalInsetsListener(this.mOnComputeInternalInsetsListener);
        this.mDeadZone.unregisterListener();
    }

    private void setUpSwipeUpOnboarding(boolean z) {
        if (z) {
            this.mRecentsOnboarding.onConnectedToLauncher();
        } else {
            this.mRecentsOnboarding.onDisconnectedFromLauncher();
        }
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("NavigationBarView {");
        Rect rect = new Rect();
        Point point = new Point();
        getContextDisplay().getRealSize(point);
        printWriter.println(String.format("      this: " + StatusBar.viewInfo(this) + " " + visibilityToString(getVisibility()), new Object[0]));
        getWindowVisibleDisplayFrame(rect);
        boolean z = rect.right > point.x || rect.bottom > point.y;
        StringBuilder sb = new StringBuilder();
        sb.append("      window: ");
        sb.append(rect.toShortString());
        sb.append(" ");
        sb.append(visibilityToString(getWindowVisibility()));
        sb.append(z ? " OFFSCREEN!" : "");
        printWriter.println(sb.toString());
        printWriter.println(String.format("      mCurrentView: id=%s (%dx%d) %s %f", getResourceName(getCurrentView().getId()), Integer.valueOf(getCurrentView().getWidth()), Integer.valueOf(getCurrentView().getHeight()), visibilityToString(getCurrentView().getVisibility()), Float.valueOf(getCurrentView().getAlpha())));
        Object[] objArr = new Object[3];
        objArr[0] = Integer.valueOf(this.mDisabledFlags);
        objArr[1] = this.mIsVertical ? "true" : "false";
        objArr[2] = Float.valueOf(getLightTransitionsController().getCurrentDarkIntensity());
        printWriter.println(String.format("      disabled=0x%08x vertical=%s darkIntensity=%.2f", objArr));
        dumpButton(printWriter, NavigationBarInflaterView.BACK, getBackButton());
        dumpButton(printWriter, NavigationBarInflaterView.HOME, getHomeButton());
        dumpButton(printWriter, "rcnt", getRecentsButton());
        dumpButton(printWriter, "rota", getRotateSuggestionButton());
        dumpButton(printWriter, "a11y", getAccessibilityButton());
        printWriter.println("    }");
        this.mContextualButtonGroup.dump(printWriter);
        this.mRecentsOnboarding.dump(printWriter);
        this.mTintController.dump(printWriter);
        this.mEdgeBackGestureHandler.dump(printWriter);
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        int systemWindowInsetLeft = windowInsets.getSystemWindowInsetLeft();
        int systemWindowInsetRight = windowInsets.getSystemWindowInsetRight();
        setPadding(systemWindowInsetLeft, windowInsets.getSystemWindowInsetTop(), systemWindowInsetRight, windowInsets.getSystemWindowInsetBottom());
        this.mEdgeBackGestureHandler.setInsets(systemWindowInsetLeft, systemWindowInsetRight);
        return super.onApplyWindowInsets(windowInsets);
    }

    private static void dumpButton(PrintWriter printWriter, String str, ButtonDispatcher buttonDispatcher) {
        printWriter.print("      " + str + ": ");
        if (buttonDispatcher == null) {
            printWriter.print(PictorialWallpaperInfo.NULL);
        } else {
            printWriter.print(visibilityToString(buttonDispatcher.getVisibility()) + " alpha=" + buttonDispatcher.getAlpha());
        }
        printWriter.println();
    }

    public /* synthetic */ void lambda$new$3$NavigationBarView(final Boolean bool) {
        post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarView$DrhpO1F6KOS2sLNxyUKzeu7k028
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$2$NavigationBarView(bool);
            }
        });
    }

    public /* synthetic */ void lambda$null$2$NavigationBarView(Boolean bool) {
        this.mDockedStackExists = bool.booleanValue();
        updateRecentsIcon();
    }

    public NavigationBarInflaterView getVirtualKeyView() {
        if (this.mNavigationInflaterView == null) {
            this.mNavigationInflaterView = (NavigationBarInflaterView) findViewById(R.id.navigation_inflater);
        }
        return this.mNavigationInflaterView;
    }

    public GestureUpGuideBarView getGestureUpGuideBarView() {
        if (this.mGestureUpGuideBarView == null) {
            this.mGestureUpGuideBarView = (GestureUpGuideBarView) findViewById(R.id.gesture_guide_bar);
        }
        return this.mGestureUpGuideBarView;
    }

    public GestureSideGuideBarView getGestureSideGuideBarView() {
        if (this.mGestureSideGuideBarView == null) {
            this.mGestureSideGuideBarView = (GestureSideGuideBarView) findViewById(R.id.gesture_side_guide_bar);
        }
        return this.mGestureSideGuideBarView;
    }

    public void updateHideIcon(boolean z, boolean z2) {
        this.mForceHideHideIcon = z;
        this.mIsImmersiveEnable = z2;
        getHideButton().setImageDrawable(getHideIcon(this.mIsImmersiveEnable));
        this.mBarTransitions.reapplyDarkIntensity();
        updateHideIconVisibility();
    }

    public ButtonDispatcher getHideButton() {
        return this.mButtonDispatchers.get(R.id.oppo_hide);
    }

    private KeyButtonDrawable getHideIcon(boolean z) {
        return z ? this.mHideIconUnfixed : this.mHideIconFixed;
    }

    public void updateHideIconVisibility() {
        if (this.mStatusBar != null) {
            if (ColorOSNavigationBarManager.getInstance().getNavState() == 1 && shouldShowHideIcon()) {
                getHideButton().setVisibility(0);
            } else {
                getHideButton().setVisibility(4);
            }
        }
    }

    private boolean shouldShowHideIcon() {
        boolean zIsKeyguardLocked = this.mStatusBar.mKeyguardManager.isKeyguardLocked();
        if (AppNavigationBarList.getAppShowHideNavIconList(getContext()).contains(Util.getCurrentTopAppPackageName()) || this.mPanelView.isFullyExpanded() || zIsKeyguardLocked) {
            return false;
        }
        return !this.mForceHideHideIcon;
    }

    public void setStatusBar(StatusBar statusBar) {
        this.mStatusBar = statusBar;
    }

    @Override // android.view.View
    protected void onWindowVisibilityChanged(int i) {
        super.onWindowVisibilityChanged(i);
        ColorOSNavigationBarManager.getInstance().onViewWindowVisibilityChanged(i);
    }
}
