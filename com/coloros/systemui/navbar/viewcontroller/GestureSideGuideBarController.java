package com.coloros.systemui.navbar.viewcontroller;

import android.content.Context;
import android.graphics.Rect;
import android.util.Size;
import com.android.systemui.R;
import com.android.systemui.shared.system.WindowManagerWrapper;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.navbar.GestureGuideBarViewManager;
import com.coloros.systemui.navbar.GestureSideGuideBarView;
import com.coloros.systemui.navbar.observer.LauncherStateObserver;
import com.coloros.systemui.navbar.observer.SwipeSideGestureBackVibrateObserver;
import com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy;

/* JADX INFO: loaded from: classes2.dex */
public class GestureSideGuideBarController extends AbstractNavController<GestureSideGuideBarView> implements IGestureSideGuideBarController {
    public static final String LAUNCHER_PACKAGE_NAME = "com.oppo.launcher";
    private final String TAG;
    private IObserverListener mBackVibrateEnableListener;
    private GestureGuideBarViewManager mGuideBarViewManager;
    private IObserverListener mLauncherStateListener;
    private int mNavGestureBarHeight;
    private RegionSamplingPolicy mRegionSamplingPolicy;

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onRotationChanged(int i) {
    }

    public /* synthetic */ void lambda$new$0$GestureSideGuideBarController(boolean z) {
        onLauncherStateChanged();
    }

    public /* synthetic */ void lambda$new$1$GestureSideGuideBarController(boolean z) {
        updateVirtualKeyHapticFeedbackState();
    }

    public GestureSideGuideBarController(GestureSideGuideBarView gestureSideGuideBarView, Context context) {
        super(gestureSideGuideBarView, context);
        this.TAG = "GestureSideGuideBarController";
        this.mLauncherStateListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.viewcontroller.-$$Lambda$GestureSideGuideBarController$T42cDdwRJeaSzN5ydwR3CsU8kPA
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$GestureSideGuideBarController(z);
            }
        };
        this.mRegionSamplingPolicy = new RegionSamplingPolicy() { // from class: com.coloros.systemui.navbar.viewcontroller.GestureSideGuideBarController.1
            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public boolean shouldSamplingInOpaqueMode() {
                return true;
            }

            /* JADX WARN: Code duplicated, block: B:12:0x001e  */
            /* JADX WARN: Code duplicated, block: B:13:0x0042  */
            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public Rect getNavBarRect(int i) {
                Rect rect = new Rect();
                if (GestureSideGuideBarController.this.mView != 0) {
                    Size screenSize = GestureSideGuideBarController.this.getScreenSize();
                    if (i == 0) {
                        rect.left = 0;
                        rect.top = screenSize.getHeight() - (GestureSideGuideBarController.this.mNavGestureBarHeight * 2);
                        rect.right = screenSize.getWidth();
                        rect.bottom = screenSize.getHeight() - GestureSideGuideBarController.this.mNavGestureBarHeight;
                    } else if (i == 1) {
                        rect.left = 0;
                        rect.top = screenSize.getWidth() - (GestureSideGuideBarController.this.mNavGestureBarHeight * 2);
                        rect.right = screenSize.getHeight();
                        rect.bottom = screenSize.getWidth() - GestureSideGuideBarController.this.mNavGestureBarHeight;
                    } else if (i == 2) {
                        rect.left = 0;
                        rect.top = screenSize.getHeight() - (GestureSideGuideBarController.this.mNavGestureBarHeight * 2);
                        rect.right = screenSize.getWidth();
                        rect.bottom = screenSize.getHeight() - GestureSideGuideBarController.this.mNavGestureBarHeight;
                    } else if (i == 3) {
                        rect.left = 0;
                        rect.top = screenSize.getWidth() - (GestureSideGuideBarController.this.mNavGestureBarHeight * 2);
                        rect.right = screenSize.getHeight();
                        rect.bottom = screenSize.getWidth() - GestureSideGuideBarController.this.mNavGestureBarHeight;
                    }
                }
                return rect;
            }

            @Override // com.coloros.systemui.navbar.regionsampling.RegionSamplingPolicy
            public void updateIcon(boolean z) {
                ((GestureSideGuideBarView) GestureSideGuideBarController.this.mView).setDarkColor(z);
                if (GestureSideGuideBarController.this.mGuideBarViewManager.isHiddenInLauncher()) {
                    return;
                }
                GestureSideGuideBarController.this.mGuideBarViewManager.setHighlightWithAnim(true);
                GestureSideGuideBarController.this.mGuideBarViewManager.delaySetHighlight(false, GestureGuideBarViewManager.DELAY_CANCEL_HIGH_LIGHT);
            }
        };
        this.mBackVibrateEnableListener = new IObserverListener() { // from class: com.coloros.systemui.navbar.viewcontroller.-$$Lambda$GestureSideGuideBarController$QZDOfREAf4HAVy67_qItKvxK06U
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$1$GestureSideGuideBarController(z);
            }
        };
        this.mNavGestureBarHeight = context.getResources().getDimensionPixelSize(R.dimen.color_systemui_gesture_bar_height);
        this.mGuideBarViewManager = new GestureGuideBarViewManager(gestureSideGuideBarView);
        hideGuideBarViewInLauncher();
        updateVirtualKeyHapticFeedbackState();
        LauncherStateObserver.getInstance().addListener(this.mLauncherStateListener);
        SwipeSideGestureBackVibrateObserver.getInstance().addListener(this.mBackVibrateEnableListener);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onNavStateChanged() {
        if (ColorOSNavigationBarManager.getInstance().getNavState() == 3) {
            ((GestureSideGuideBarView) this.mView).clearAnimation();
            hideGuideBarViewInLauncher();
        }
        updateVirtualKeyHapticFeedbackState();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onPanelExpandChanged(boolean z) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, "GestureSideGuideBarController", "onPanelExpandChanged, isExpanded = " + z);
        boolean zIsScreenShotEditWindow = Util.isScreenShotEditWindow(this.mContext);
        if (z && !zIsScreenShotEditWindow) {
            setVisibility(4);
        } else {
            setVisibility(0);
        }
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public RegionSamplingPolicy getPolicy() {
        return this.mRegionSamplingPolicy;
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IController
    public void onDestroy() {
        LauncherStateObserver.getInstance().removeListener(this.mLauncherStateListener);
        SwipeSideGestureBackVibrateObserver.getInstance().removeListener(this.mBackVibrateEnableListener);
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IGestureSideGuideBarController
    public void hideViewWithAnim() {
        this.mGuideBarViewManager.delayHideInLauncherWithAnim();
    }

    @Override // com.coloros.systemui.navbar.viewcontroller.IGestureSideGuideBarController
    public void showViewWhenExitLauncher() {
        this.mGuideBarViewManager.showViewWhenExitLauncher();
    }

    public void hideGuideBarViewInLauncher() {
        String currentTopAppTitleName = GestureGuideBarViewManager.getCurrentTopAppTitleName();
        if (currentTopAppTitleName.isEmpty()) {
            currentTopAppTitleName = Util.getCurrentTopAppPackageName();
            GestureGuideBarViewManager.setCurrentTopAppTitleName(currentTopAppTitleName);
        }
        if (currentTopAppTitleName.contains("com.oppo.launcher")) {
            hideViewWithAnim();
        }
    }

    public void updateVirtualKeyHapticFeedbackState() {
        WindowManagerWrapper.getInstance().setNavBarVirtualKeyHapticFeedbackEnabled((ColorOSNavigationBarManager.getInstance().getNavState() == 3 && SwipeSideGestureBackVibrateObserver.getInstance().getSwipeSideGestureSwitchApp() == 0) ? false : true);
    }

    private void onLauncherStateChanged() {
        boolean z = ColorOSNavigationBarManager.getInstance().getNavState() == 3;
        int launcherState = LauncherStateObserver.getInstance().getLauncherState();
        if (launcherState != 0) {
            if (launcherState == 2 && z) {
                showViewWhenExitLauncher();
                return;
            }
            return;
        }
        if (z && Util.getCurrentTopAppPackageName().contains("com.oppo.launcher")) {
            hideViewWithAnim();
        }
    }
}
