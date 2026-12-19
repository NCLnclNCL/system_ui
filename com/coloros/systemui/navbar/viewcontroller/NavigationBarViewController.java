package com.coloros.systemui.navbar.viewcontroller;

import android.app.ActivityManager;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Binder;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.view.Display;
import android.view.IWindowManager;
import android.view.OppoScreenDragUtil;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.statusbar.phone.NavigationBarFragment;
import com.android.systemui.statusbar.phone.NavigationBarView;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.customize.systemui.statusbar.policy.NavigationBarViewControllerEx;
import com.coloros.systemui.common.helper.ScreenSizeHelper;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.GestureGuideBarViewManager;
import com.coloros.systemui.navbar.GestureUpFirstGuideHelper;
import com.coloros.systemui.navbar.GestureUpGuideBarView;
import com.coloros.systemui.navbar.observer.LauncherStateObserver;
import com.coloros.systemui.navbar.observer.NavStateObserver;
import com.coloros.systemui.navbar.observer.SwipeSideGestureBarTypeObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureBarTypeObserver;
import com.coloros.systemui.navbar.regionsampling.NavBarRegionSampling;
import com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarViewController extends AbstractNavController<NavigationBarView> implements INavigationBarController {
    private static final float ALPHA_OPAQUE = 1.0f;
    private static final float ALPHA_TRANSPARENT = 0.0f;
    private static final int FLAG_INPUT_METHOD_SHOW = 4;
    private static final int FLAG_KEYGUARD_SHOW = 1;
    private static final int FLAG_SCREEN_ON = 8;
    private static final int FLAG_SCREEN_SHOT_SHOW = 2;
    private static final String LAUNCHER_TITLE = "com.oppo.launcher/com.oppo.launcher.Launcher";
    private static final String SYSTEM_PROPERTY_NAV_BAR_HIDE = "oppo.hide.navigationbar";
    private IObserverListener mChildModeListener;
    private DisplayManager.DisplayListener mDisplayListener;
    private DisplayManager mDisplayManager;
    private boolean mForceUpdateNavBarVisNextTime;
    private IGestureSideGuideBarController mGestureSideGuideBarController;
    private IGestureUpGuideBarController mGestureUpGuideBarController;
    private boolean mHideNavBarView;
    private boolean mIsDragState;
    private boolean mIsIconsDark;
    private boolean mIsPanelExpanded;
    private boolean mIsSplitScreen;
    private int mLastNavBarVisibility;
    private int mNavBarVisibility;
    private IObserverListener mNavStateListener;
    private int mRotation;
    private IObserverListener mSwipeSideGestureBarTypeListener;
    private IObserverListener mSwipeUpGestureBarTypeListener;
    private IVirtualKeyController mVirtualKeyController;
    private WindowManager mWM;

    @Retention(RetentionPolicy.SOURCE)
    private @interface VisibleType {
        public static final int GESTURE_SIDE_GUIDE_BAR = 2;
        public static final int GESTURE_UP_GUIDE_BAR = 1;
        public static final int NONE = -1;
        public static final int VIRTUAL_KEY = 0;
    }

    public /* synthetic */ void lambda$new$0$NavigationBarViewController(boolean z) {
        onNavStateChanged();
    }

    public /* synthetic */ void lambda$new$1$NavigationBarViewController(boolean z) {
        onChildrenModeChanged();
    }

    public NavigationBarViewController(NavigationBarView navigationBarView, Context context) {
        super(navigationBarView, context);
        this.mIsPanelExpanded = false;
        this.mIsIconsDark = false;
        this.mRotation = 0;
        this.mNavBarVisibility = 0;
        this.mLastNavBarVisibility = 0;
        this.mForceUpdateNavBarVisNextTime = false;
        this.mIsSplitScreen = Util.isInMultiWindowMode();
        this.mIsDragState = OppoScreenDragUtil.isDragState();
        this.mHideNavBarView = false;
        this.mNavStateListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.viewcontroller.-$$Lambda$NavigationBarViewController$nkYOivXcQYk493cG7TI8xgR2v4g
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$NavigationBarViewController(z);
            }
        };
        this.mChildModeListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.viewcontroller.-$$Lambda$NavigationBarViewController$2RcsYIRMTWJGgJdLxqIrtH4QVAA
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$1$NavigationBarViewController(z);
            }
        };
        this.mSwipeUpGestureBarTypeListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.viewcontroller.-$$Lambda$NavigationBarViewController$RPMpdEGuRn2JUMvTNzf5BD9GbgE
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$2$NavigationBarViewController(z);
            }
        };
        this.mSwipeSideGestureBarTypeListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.viewcontroller.-$$Lambda$NavigationBarViewController$jp5FpUFA8GuMBnhVMh755CCKXt4
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$3$NavigationBarViewController(z);
            }
        };
        this.mDisplayListener = new DisplayManager.DisplayListener() { // from class: com.coloros.systemui.navbar.viewcontroller.NavigationBarViewController.1
            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayAdded(int i) {
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayRemoved(int i) {
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayChanged(int i) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, NavigationBarViewController.this.TAG, "onDisplayChanged");
                Display.Mode mode = NavigationBarViewController.this.mDisplayManager.getDisplay(0).getMode();
                NavigationBarViewController.this.updateScreenSize(mode.getPhysicalWidth(), mode.getPhysicalHeight());
                NavBarRegionSampling.getInstance().updateRect();
                if (NavigationBarViewController.this.mGestureUpGuideBarController == null || NavigationBarViewController.this.mGestureUpGuideBarController.getView() == null || !(NavigationBarViewController.this.mGestureUpGuideBarController.getView() instanceof GestureUpGuideBarView)) {
                    return;
                }
                ((GestureUpGuideBarView) NavigationBarViewController.this.mGestureUpGuideBarController.getView()).updateScreenSize(ScreenSizeHelper.getInstance(NavigationBarViewController.this.mContext).getScreenSize());
            }
        };
        this.mWM = (WindowManager) this.mContext.getSystemService("window");
        NavStateObserver.getInstance().addListener(this.mNavStateListener);
        ChildrenModeObserver.getInstance().addListener(this.mChildModeListener);
        this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
        this.mRotation = context.getDisplay().getRotation();
        this.mDisplayManager.registerDisplayListener(this.mDisplayListener, context.getMainThreadHandler());
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onRotationChanged(int i) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "onRotationChanged, rotation = " + i);
        this.mRotation = i;
        if (ColorOSNavigationBarManager.getInstance().isGestureUpMode()) {
            GestureUpFirstGuideHelper.getInstance().notifyRotationChanged(i, this.mContext);
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onPanelExpandChanged(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "onPanelExpandChanged, isExpanded = " + z);
        this.mIsPanelExpanded = z;
        dispatchIconsDarkChanged(this.mIsIconsDark);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onNavStateChanged() {
        this.mVirtualKeyController.onNavStateChanged();
        this.mGestureSideGuideBarController.onNavStateChanged();
        this.mGestureUpGuideBarController.onNavStateChanged();
        NavBarRegionSampling.getInstance().updatePolicy(getPolicy());
        NavBarRegionSampling.getInstance().onNavStateChanged();
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "onNavStateChanged, navState = " + ColorOSNavigationBarManager.getInstance().getNavState());
        disableVirtualKeyImmersive();
        updateViewByNavMode();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public RegionSamplingPolicy getPolicy() {
        int navState = ColorOSNavigationBarManager.getInstance().getNavState();
        if (navState == 0 || navState == 1) {
            return this.mVirtualKeyController.getPolicy();
        }
        if (navState == 2) {
            return this.mGestureUpGuideBarController.getPolicy();
        }
        if (navState == 3) {
            return this.mGestureSideGuideBarController.getPolicy();
        }
        return this.mVirtualKeyController.getPolicy();
    }

    private boolean isRootViewVisible() {
        return ((NavigationBarView) this.mView).getRootView().getVisibility() == 0 && ((NavigationBarView) this.mView).getRootView().getAlpha() == 1.0f;
    }

    private void updateVirtualKeyHideIcon() {
        IVirtualKeyController iVirtualKeyController = this.mVirtualKeyController;
        boolean z = iVirtualKeyController != null && iVirtualKeyController.isImmersiveEnable();
        boolean zForceHideHideIcon = forceHideHideIcon();
        ((NavigationBarView) this.mView).updateHideIcon(zForceHideHideIcon, z);
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "updateVirtualKeyHideIcon forceHide:" + zForceHideHideIcon + " isImmersiveEnable:" + z);
    }

    private boolean forceHideHideIcon() {
        if (this.mIsSplitScreen || this.mIsDragState) {
            return true;
        }
        int i = this.mNavBarVisibility;
        return ((i & 4) == 0 && (i & 1) == 0 && (i & 2) == 0) ? false : true;
    }

    private void setForceTransparentBackground(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "setForceTransparentBackground, forceTransparentBackground = " + z);
        ColorOSNavigationBarManager.getInstance().setForceTransparentBackground(z);
    }

    private void updateViewLayout(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "updateViewLayout");
        if (isRootViewVisible() || z) {
            if (this.mWM == null) {
                this.mWM = (WindowManager) this.mContext.getSystemService("window");
            }
            boolean z2 = isGestureUpGuideBarShown() || isGestureSideGuideBarShown() || z;
            if (((NavigationBarView) this.mView).getRootView().isAttachedToWindow()) {
                this.mWM.updateViewLayout(((NavigationBarView) this.mView).getRootView(), getViewLayoutParams(z2));
            }
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void onBarTransition(int i) {
        NavBarRegionSampling.getInstance().onBarTransition(i);
    }

    private WindowManager.LayoutParams getViewLayoutParams(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "getViewLayoutParams, isGestureBarShow = " + z);
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, 2019, 8650856, -3);
        layoutParams.token = new Binder();
        if (ActivityManager.isHighEndGfx()) {
            layoutParams.flags |= 16777216;
        }
        layoutParams.setTitle(NavigationBarFragment.TAG);
        layoutParams.windowAnimations = 0;
        if (z) {
            layoutParams.flags |= 16;
        } else {
            layoutParams.flags &= -17;
        }
        return layoutParams;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onDestroy() {
        NavStateObserver.getInstance().removeListener(this.mNavStateListener);
        ChildrenModeObserver.getInstance().removeListener(this.mChildModeListener);
        SwipeUpGestureBarTypeObserver.getInstance().removeListener(this.mSwipeUpGestureBarTypeListener);
        SwipeSideGestureBarTypeObserver.getInstance().removeListener(this.mSwipeSideGestureBarTypeListener);
        this.mDisplayManager.unregisterDisplayListener(this.mDisplayListener);
    }

    private void updateNavBarWindowState() {
        int navState = ColorOSNavigationBarManager.getInstance().getNavState();
        if (navState == 0) {
            SystemProperties.set(SYSTEM_PROPERTY_NAV_BAR_HIDE, Integer.toString(0));
            NavBarSettingsValueProxy.setNavBarHideState(this.mContext, 0);
            return;
        }
        if (navState != 1) {
            if (navState == 2 || navState == 3) {
                SystemProperties.set(SYSTEM_PROPERTY_NAV_BAR_HIDE, Integer.toString(1));
                NavBarSettingsValueProxy.setNavBarHideState(this.mContext, 1);
                return;
            }
            return;
        }
        if (this.mVirtualKeyController.isImmersiveEnable()) {
            SystemProperties.set(SYSTEM_PROPERTY_NAV_BAR_HIDE, Integer.toString(1));
            NavBarSettingsValueProxy.setNavBarHideState(this.mContext, 1);
        } else {
            SystemProperties.set(SYSTEM_PROPERTY_NAV_BAR_HIDE, Integer.toString(0));
            NavBarSettingsValueProxy.setNavBarHideState(this.mContext, 0);
        }
    }

    public /* synthetic */ void lambda$new$2$NavigationBarViewController(boolean z) {
        updateGestureUpGuideBar();
    }

    public /* synthetic */ void lambda$new$3$NavigationBarViewController(boolean z) {
        updateGestureSideGuideBar();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void setVirtualKeyController(IVirtualKeyController iVirtualKeyController) {
        this.mVirtualKeyController = iVirtualKeyController;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void setGestureUpGuideBarController(IGestureUpGuideBarController iGestureUpGuideBarController) {
        this.mGestureUpGuideBarController = iGestureUpGuideBarController;
        SwipeUpGestureBarTypeObserver.getInstance().addListener(this.mSwipeUpGestureBarTypeListener);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void setGestureSideGuideBarController(IGestureSideGuideBarController iGestureSideGuideBarController) {
        this.mGestureSideGuideBarController = iGestureSideGuideBarController;
        SwipeSideGestureBarTypeObserver.getInstance().addListener(this.mSwipeSideGestureBarTypeListener);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void init(View view) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "init");
        NavBarRegionSampling.getInstance().updatePolicy(getPolicy());
        NavBarRegionSampling.getInstance().updateView(view);
        if (this.mVirtualKeyController == null || this.mGestureUpGuideBarController == null) {
            return;
        }
        try {
            IWindowManager windowManagerService = WindowManagerGlobal.getWindowManagerService();
            if (windowManagerService != null && windowManagerService.isKeyguardLocked() && !KeyguardUpdateMonitor.getInstance(this.mContext).isKeyguardOccluded()) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "isKeguradLocked : " + windowManagerService.isKeyguardLocked());
                updateViews(-1, false);
                return;
            }
        } catch (RemoteException unused) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "isKeyguardLocked remoteException");
        }
        updateViewByNavMode();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void onDragStateChanged(boolean z) {
        IVirtualKeyController iVirtualKeyController;
        this.mIsDragState = z;
        NavBarRegionSampling.getInstance().updateRect();
        if (ColorOSNavigationBarManager.getInstance().getNavState() == 1 && (iVirtualKeyController = this.mVirtualKeyController) != null) {
            if (iVirtualKeyController.isImmersiveEnable()) {
                this.mVirtualKeyController.setImmersiveEnable(false);
                updateNavBarWindowState();
                updateVirtualKeyHideIcon();
                return;
            }
            updateVirtualKeyHideIcon();
        }
    }

    private void onChildrenModeChanged() {
        IVirtualKeyController iVirtualKeyController;
        if (ColorOSNavigationBarManager.getInstance().getNavState() == 1 && (iVirtualKeyController = this.mVirtualKeyController) != null && iVirtualKeyController.isImmersiveEnable()) {
            this.mVirtualKeyController.setImmersiveEnable(false);
            updateNavBarWindowState();
            updateVirtualKeyHideIcon();
        }
    }

    private void updateGestureUpGuideBar() {
        if (this.mGestureUpGuideBarController == null) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "updateGestureUpGuideBar() mGestureUpGuideBarController is null");
            return;
        }
        if (ColorOSNavigationBarManager.getInstance().getNavState() != 2) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "updateGestureUpGuideBar() current nav state is not gesture up");
            return;
        }
        int swipeUpGestureBarType = SwipeUpGestureBarTypeObserver.getInstance().getSwipeUpGestureBarType();
        if (swipeUpGestureBarType == 0) {
            updateViews(1, true);
        } else if (swipeUpGestureBarType == 1) {
            updateViews(-1, false);
        } else {
            if (swipeUpGestureBarType != 2) {
                return;
            }
            updateViews(1, false);
        }
    }

    private void updateGestureSideGuideBar() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "updateGestureSideGuideBar");
        if (this.mGestureSideGuideBarController == null) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "mGestureSideGuideBarController is null");
            return;
        }
        if (ColorOSNavigationBarManager.getInstance().getNavState() != 3) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "current nav state is not gesture side");
            return;
        }
        if (NavBarSettingsValueProxy.getSwipeSideGestureBarType(this.mContext) == 1) {
            updateViews(-1, false);
        } else {
            updateViews(2, true);
        }
    }

    private void updateViews(int i, boolean z) {
        IGestureSideGuideBarController iGestureSideGuideBarController;
        LogUtil.internal(LogUtil.TAG_NAVBAR, this.TAG, "updateViews, visibleType = " + i + ", isBgTransparent = " + z);
        ((NavigationBarView) this.mView).getRootView().setVisibility(8);
        IVirtualKeyController iVirtualKeyController = this.mVirtualKeyController;
        boolean z2 = false;
        if (iVirtualKeyController != null) {
            iVirtualKeyController.setVisible(false);
        }
        IGestureUpGuideBarController iGestureUpGuideBarController = this.mGestureUpGuideBarController;
        if (iGestureUpGuideBarController != null) {
            iGestureUpGuideBarController.setVisible(false);
        }
        IGestureSideGuideBarController iGestureSideGuideBarController2 = this.mGestureSideGuideBarController;
        if (iGestureSideGuideBarController2 != null) {
            iGestureSideGuideBarController2.setVisible(false);
        }
        if (i != -1) {
            if (i == 0) {
                updateVirtualKeyHideIcon();
                IVirtualKeyController iVirtualKeyController2 = this.mVirtualKeyController;
                if (iVirtualKeyController2 != null) {
                    iVirtualKeyController2.setVisible(true);
                }
            } else if (i == 1) {
                IGestureUpGuideBarController iGestureUpGuideBarController2 = this.mGestureUpGuideBarController;
                if (iGestureUpGuideBarController2 != null) {
                    iGestureUpGuideBarController2.setVisible(true);
                }
                IGestureUpGuideBarController iGestureUpGuideBarController3 = this.mGestureUpGuideBarController;
                if (iGestureUpGuideBarController3 != null) {
                    iGestureUpGuideBarController3.updateView(this.mRotation, this.mIsIconsDark, this.mIsPanelExpanded);
                }
            } else if (i == 2 && (iGestureSideGuideBarController = this.mGestureSideGuideBarController) != null) {
                iGestureSideGuideBarController.setVisible(true);
            }
        }
        if (!this.mHideNavBarView) {
            if (i != -1) {
                ((NavigationBarView) this.mView).getRootView().setVisibility(0);
                ((NavigationBarView) this.mView).getRootView().setAlpha(1.0f);
            } else if (ColorOSNavigationBarManager.getInstance().isNavGestureMode() && !KeyguardUpdateMonitor.getInstance(this.mContext).isKeyguardVisible()) {
                ((NavigationBarView) this.mView).getRootView().setVisibility(0);
                ((NavigationBarView) this.mView).getRootView().setAlpha(0.0f);
                z2 = true;
            }
        }
        updateViewLayout(z2);
        setForceTransparentBackground(z);
        updateNavBarWindowState();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void updateNavBarVisibility(int i) {
        this.mNavBarVisibility = i;
        if (((NavigationBarViewControllerEx) ColorOSSystemUiManager.getInstance().getComponent(NavigationBarViewControllerEx.class)).isShowStart()) {
            this.mNavBarVisibility |= 16;
        }
        if (this.mLastNavBarVisibility != this.mNavBarVisibility || this.mForceUpdateNavBarVisNextTime) {
            this.mLastNavBarVisibility = this.mNavBarVisibility;
            this.mForceUpdateNavBarVisNextTime = false;
            int navState = ColorOSNavigationBarManager.getInstance().getNavState();
            if (navState == 0) {
                updateNavBarVisibility(0, false);
                return;
            }
            if (navState == 1) {
                updateNavBarVisibility(0, false);
                updateImmersiveStatus();
            } else if (navState == 2) {
                if (isGestureUpGuideBarShown()) {
                    updateNavBarVisibility(1, true);
                }
            } else if (navState == 3 && isGestureSideGuideBarShown()) {
                updateNavBarVisibility(2, true);
            }
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void updateNavBarVisibility(int i, String str) {
        updateNavBarVisibility(i);
        GestureGuideBarViewManager.setCurrentTopAppTitleName(str);
        if (!(ColorOSNavigationBarManager.getInstance().getNavState() == 3) || this.mGestureSideGuideBarController == null) {
            return;
        }
        if (hideGuideBarInLauncher(str) && 2 != LauncherStateObserver.getInstance().getLauncherState()) {
            this.mGestureSideGuideBarController.hideViewWithAnim();
        } else {
            this.mGestureSideGuideBarController.showViewWhenExitLauncher();
        }
        this.mForceUpdateNavBarVisNextTime = true;
    }

    private void updateNavBarVisibility(int i, boolean z) {
        this.mHideNavBarView = false;
        int i2 = this.mNavBarVisibility;
        if ((i2 & 2) != 0) {
            updateViews(i, z);
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "show nav bar because screen shot is on top");
            return;
        }
        if ((i2 & 4) != 0) {
            updateViews(i, z);
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "show nav bar because input method is on top");
            return;
        }
        if ((i2 & 1) != 0) {
            disableVirtualKeyImmersive();
            updateViews(-1, z);
            this.mHideNavBarView = true;
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "hide nav bar because keyguard is on top");
            return;
        }
        if ((i2 & 16) != 0) {
            updateViews(-1, z);
            this.mHideNavBarView = true;
            LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "hide nav bar because Start is on top");
        } else {
            if ((i2 & 8) == 0) {
                disableVirtualKeyImmersive();
                updateViews(-1, z);
                this.mHideNavBarView = true;
                LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "hide nav bar because screen off");
                return;
            }
            updateViewByNavMode();
        }
    }

    private void updateImmersiveStatus() {
        this.mVirtualKeyController.updateImmersiveStatus(isTempExitedImmersive());
        updateNavBarWindowState();
        updateVirtualKeyHideIcon();
    }

    private boolean isTempExitedImmersive() {
        if (this.mIsSplitScreen) {
            return true;
        }
        int i = this.mNavBarVisibility;
        return ((i & 4) == 0 && (i & 2) == 0) ? false : true;
    }

    private void updateBarTransitions() {
        if (this.mIsSplitScreen) {
            return;
        }
        ColorOSNavigationBarManager.getInstance().notifyBarTransitionsSplitScreenChange(false);
    }

    private void updateViewByNavMode() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "updateViewByNavMode, hideNavBarView:" + this.mHideNavBarView);
        int navState = ColorOSNavigationBarManager.getInstance().getNavState();
        if (navState == 0 || navState == 1) {
            updateViews(0, false);
        } else if (navState == 2) {
            updateGestureUpGuideBar();
        } else {
            if (navState != 3) {
                return;
            }
            updateGestureSideGuideBar();
        }
    }

    private void dispatchIconsDarkChanged(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "dispatchIconsDarkChanged, isDark = " + z);
        if (this.mIsIconsDark != z && isRootViewVisible()) {
            ColorOSNavigationBarManager.getInstance().getNavState();
        }
    }

    private boolean hideGuideBarInLauncher(String str) {
        return str.equals(LAUNCHER_TITLE);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void dispatchTopWindowChanged() {
        int navState;
        IGestureUpGuideBarController iGestureUpGuideBarController;
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "dispatchTopWindowChanged");
        if (isRootViewVisible() && (navState = ColorOSNavigationBarManager.getInstance().getNavState()) != 0) {
            if (navState == 1) {
                updateVirtualKeyHideIcon();
            } else if (navState == 2 && (iGestureUpGuideBarController = this.mGestureUpGuideBarController) != null) {
                iGestureUpGuideBarController.onPanelExpandChanged(this.mIsPanelExpanded);
            }
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void dispatchRotationChanged(int i) {
        IGestureUpGuideBarController iGestureUpGuideBarController;
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "dispatchRotationChanged, rotation = " + i);
        if (this.mRotation != i || i == 0) {
            onRotationChanged(i);
            NavBarRegionSampling.getInstance().onRotationChanged(i);
            if (isRootViewVisible()) {
                int navState = ColorOSNavigationBarManager.getInstance().getNavState();
                if (navState == 0 || navState == 1) {
                    IVirtualKeyController iVirtualKeyController = this.mVirtualKeyController;
                    if (iVirtualKeyController != null) {
                        iVirtualKeyController.onRotationChanged(i);
                        return;
                    }
                    return;
                }
                if (navState == 2 && (iGestureUpGuideBarController = this.mGestureUpGuideBarController) != null) {
                    iGestureUpGuideBarController.onRotationChanged(i);
                }
            }
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void dispatchPanelExpandChanged(boolean z) {
        IGestureUpGuideBarController iGestureUpGuideBarController;
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "dispatchPanelExpandChanged, isExpanded = " + z);
        if (this.mIsPanelExpanded == z) {
            return;
        }
        onPanelExpandChanged(z);
        if (isRootViewVisible()) {
            int navState = ColorOSNavigationBarManager.getInstance().getNavState();
            if (navState == 0 || navState == 1) {
                IVirtualKeyController iVirtualKeyController = this.mVirtualKeyController;
                if (iVirtualKeyController != null) {
                    iVirtualKeyController.onPanelExpandChanged(z);
                    return;
                }
                return;
            }
            if (navState == 2 && (iGestureUpGuideBarController = this.mGestureUpGuideBarController) != null) {
                iGestureUpGuideBarController.onPanelExpandChanged(z);
            }
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void dispatchSplitScreenChanged(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "dispatchSplitScreenChanged, exists = " + z);
        if (this.mIsSplitScreen == z) {
            return;
        }
        this.mIsSplitScreen = z;
        updateImmersiveStatus();
        updateBarTransitions();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void toggleVirtualKeyImmersive() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "toggleVirtualKeyImmersive");
        IVirtualKeyController iVirtualKeyController = this.mVirtualKeyController;
        if (iVirtualKeyController != null) {
            this.mVirtualKeyController.toggleImmersive(!iVirtualKeyController.isImmersiveEnable());
            updateNavBarWindowState();
            updateVirtualKeyHideIcon();
        }
    }

    private void disableVirtualKeyImmersive() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "disableVirtualKeyImmersive");
        IVirtualKeyController iVirtualKeyController = this.mVirtualKeyController;
        if (iVirtualKeyController != null) {
            if (iVirtualKeyController.isImmersiveEnable() || this.mIsSplitScreen) {
                this.mVirtualKeyController.setImmersiveEnable(false);
            }
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.INavigationBarController
    public void startGestureUpGuideBarAnimation(int i, int i2) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, this.TAG, "startGestureUpGuideBarAnimation, keyEvent = " + i + ", direction = " + i2);
        if (canGestureUpGuideBarShow()) {
            this.mGestureUpGuideBarController.startAnimation(i, i2, ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection);
        }
    }

    private boolean isGestureUpGuideBarShown() {
        return ColorOSNavigationBarManager.getInstance().getNavState() == 2 && SwipeUpGestureBarTypeObserver.getInstance().getSwipeUpGestureBarType() != 1;
    }

    private boolean isGestureSideGuideBarShown() {
        return ColorOSNavigationBarManager.getInstance().getNavState() == 3 && SwipeSideGestureBarTypeObserver.getInstance().getSwipeSideGestureBarType() == 0;
    }

    private boolean canGestureUpGuideBarShow() {
        return isRootViewVisible() && isGestureUpGuideBarShown();
    }
}
