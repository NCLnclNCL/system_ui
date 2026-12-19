package com.coloros.systemui.common.manager;

import android.app.ActivityManager;
import android.app.ActivityManagerNative;
import android.app.IProcessObserver;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.IOppoExService;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.slice.core.SliceHints;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.statusbar.NavigationBarController;
import com.android.systemui.statusbar.phone.NavigationBarFragment;
import com.android.systemui.statusbar.phone.NavigationBarView;
import com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.color.compat.view.WindowManagerNative;
import com.color.splitscreen.ColorSplitScreenManager;
import com.color.zoomwindow.ColorZoomWindowInfo;
import com.color.zoomwindow.ColorZoomWindowManager;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.observer.SplitScreenObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.gesture.ColorSystemGestureManager;
import com.coloros.systemui.navbar.GestureGuideBarViewManager;
import com.coloros.systemui.navbar.IColorNavigationBarController;
import com.coloros.systemui.navbar.observer.LauncherStateObserver;
import com.coloros.systemui.navbar.observer.NavStateObserver;
import com.coloros.systemui.navbar.observer.NavVirtualKeyStateObserver;
import com.coloros.systemui.navbar.observer.SwipeSideGestureBackVibrateObserver;
import com.coloros.systemui.navbar.observer.SwipeSideGestureBarTypeObserver;
import com.coloros.systemui.navbar.observer.SwipeSideGestureMistouchPreventionObserver;
import com.coloros.systemui.navbar.observer.SwipeSideGestureSwitchAppObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureBarTypeObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureFollowRotationObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureKeysModeObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureMistouchPreventionObserver;
import com.coloros.systemui.navbar.observer.VirtualKeyCombinationTypeObserver;
import com.coloros.systemui.navbar.regionsampling.NavBarRegionSampling;
import com.coloros.systemui.stackdivider.SplitToggleHelper;
import com.coloros.systemui.stackdivider.observer.SplitScreenFingersObserver;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsValueProxy;
import com.coloros.systemui.statusbar.phone.BarTransitionsEx;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class ColorOSNavigationBarManager {
    public static final String APP_UNLOCK_PASS_WORD_PACKAGE_NAME = "com.coloros.safecenter.privacy.view.password.AppUnlockPasswordActivity";
    public static final String BREENO_PANEL_PACKAGE_NAME = "BreenoSmartPanel";
    public static final String BREENO_PKG_NAME = "com.coloros.personalassistant";
    public static final String EDGE_PANEL_PACKAGE_NAME = "ColorOSEdgePanel";
    public static final String EXTRA_NAVIGATION_MODE = "NAVIGATION_MODE";
    public static final String GALLERY_DIALOG_PACKAGE_NAME = "com.oppo.gallery3d.app.DialogPicker";
    public static final String OPPO_CAMEARA_PACKAGE_NAME = "com.oppo.camera.Camera";
    public static final String PERSONAL_ASSISTANT_PANEL_STATE_CHANGE = "coloros.intent.action.personalassistant.PANEL_STATE_CHANGE";
    public static final String PERSONAL_ASSISTANT_PANEL_STATE_KEY = "isShow";
    public static final String SMART_DRIVE_PACKAGE_NAME = "com.coloros.smartdrive";
    public static final String SPEECH_ASSIST_PACKAGE_NAME = "com.heytap.speechassist";
    public static final String STATUS_BAR_PANEL_PACKAGE_NAME = "StatusBar";
    public static final String TAG = "ColorOSNavigationBarManager";
    private static final ColorOSNavigationBarManager sColorOSNavigationBarManager = new ColorOSNavigationBarManager();
    private IColorNavigationBarController mColorNavigationBarController;
    private Context mContext;
    private boolean mExpandedVisible;
    private ColorSystemGestureManager mGestureManager;
    private NavigationBarController mNavigationBarController;
    public int mShortcutsCenterGestureDirection;
    private StatusBarKeyguardViewManager mStatusBarKeyguardViewManager;
    private IOppoExService mExService = IOppoExService.Stub.asInterface(ServiceManager.getService("OPPOExService"));
    private int mLayoutDirection = -1;
    private DeviceProvisionedController mDeviceProvisionedController = (DeviceProvisionedController) Dependency.get(DeviceProvisionedController.class);
    private IObserverListener mGestureKeysModeListener = new IObserverListener() { // from class: com.coloros.systemui.common.manager.-$$Lambda$ColorOSNavigationBarManager$MjpJhch3pJMHwSfPzc3UFeDPxaQ
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public final void onChange(boolean z) {
            this.f$0.lambda$new$0$ColorOSNavigationBarManager(z);
        }
    };
    private boolean mBarTransitionOpaqueInSplitScreen = false;
    private String[] mDontSupportSplitScreens = {"com.oppo.launcher", EDGE_PANEL_PACKAGE_NAME, "StatusBar", BREENO_PANEL_PACKAGE_NAME, SPEECH_ASSIST_PACKAGE_NAME, SMART_DRIVE_PACKAGE_NAME, APP_UNLOCK_PASS_WORD_PACKAGE_NAME, OPPO_CAMEARA_PACKAGE_NAME, GALLERY_DIALOG_PACKAGE_NAME};
    private boolean mCanShowAndHideNavBar = true;
    private int mBreenoPid = -1;
    private int mProcessMonitorCount = 0;
    private final BroadcastReceiver mBreenoPanelStateReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.common.manager.ColorOSNavigationBarManager.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            boolean booleanExtra = intent.getBooleanExtra(ColorOSNavigationBarManager.PERSONAL_ASSISTANT_PANEL_STATE_KEY, false);
            boolean booleanExtra2 = intent.getBooleanExtra(ColorOSNavigationBarManager.EXTRA_NAVIGATION_MODE, false);
            ColorOSNavigationBarManager.this.disableShowAndHideNavBar(booleanExtra);
            ColorOSNavigationBarManager.this.setupBreenoPid(booleanExtra);
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorOSNavigationBarManager.TAG, "Breeno panel show:" + booleanExtra + "  navBarMode:" + booleanExtra2);
        }
    };
    private IProcessObserver mProcessObserver = new IProcessObserver.Stub() { // from class: com.coloros.systemui.common.manager.ColorOSNavigationBarManager.2
        public void onForegroundActivitiesChanged(int i, int i2, boolean z) throws RemoteException {
        }

        public void onForegroundServicesChanged(int i, int i2, int i3) throws RemoteException {
        }

        public void onProcessDied(int i, int i2) throws RemoteException {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorOSNavigationBarManager.TAG, "onProcessDied, pid" + i + ", uid:" + i2);
            if (ColorOSNavigationBarManager.this.mBreenoPid == i) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, ColorOSNavigationBarManager.TAG, "mBreenoPid unregister: " + ColorOSNavigationBarManager.this.mBreenoPid);
                ColorOSNavigationBarManager.this.disableShowAndHideNavBar(false);
                if (ColorOSNavigationBarManager.access$206(ColorOSNavigationBarManager.this) == 0) {
                    ActivityManagerNative.getDefault().unregisterProcessObserver(ColorOSNavigationBarManager.this.mProcessObserver);
                }
            }
        }
    };
    private boolean mDetectToView = false;

    static /* synthetic */ int access$206(ColorOSNavigationBarManager colorOSNavigationBarManager) {
        int i = colorOSNavigationBarManager.mProcessMonitorCount - 1;
        colorOSNavigationBarManager.mProcessMonitorCount = i;
        return i;
    }

    public /* synthetic */ void lambda$new$0$ColorOSNavigationBarManager(boolean z) {
        updateShortcutsCenterGestureDirection();
    }

    public static ColorOSNavigationBarManager getInstance() {
        return sColorOSNavigationBarManager;
    }

    private ColorOSNavigationBarManager() {
    }

    private void registerObservers(Context context) {
        NavStateObserver.getInstance().registerForUserSwitch(context, false);
        VirtualKeyCombinationTypeObserver.getInstance().registerForUserSwitch(context, false);
        SwipeUpGestureBarTypeObserver.getInstance().registerForUserSwitch(context, false);
        SwipeUpGestureKeysModeObserver.getInstance().registerForUserSwitch(context, false);
        SwipeUpGestureMistouchPreventionObserver.getInstance().registerForUserSwitch(context, false);
        SwipeSideGestureBarTypeObserver.getInstance().registerForUserSwitch(context, false);
        SwipeSideGestureSwitchAppObserver.getInstance().registerForUserSwitch(context, false);
        SwipeSideGestureMistouchPreventionObserver.getInstance().registerForUserSwitch(context, false);
        LauncherStateObserver.getInstance().registerForUserSwitch(context, false);
        SwipeSideGestureBackVibrateObserver.getInstance().registerForUserSwitch(context, false);
        SwipeUpGestureFollowRotationObserver.getInstance().registerForUserSwitch(context, false);
        SwipeUpGestureKeysModeObserver.getInstance().addListener(this.mGestureKeysModeListener);
        NavVirtualKeyStateObserver.getInstance().registerForUserSwitch(context, false);
    }

    public void init(Context context) {
        this.mContext = context;
        registerObservers(context);
        updateShortcutsCenterGestureDirection();
    }

    public void setExpandVisible(boolean z) {
        this.mExpandedVisible = z;
    }

    public boolean getExpandVisible() {
        return this.mExpandedVisible;
    }

    public void setForceTransparentBackground(boolean z) {
        BarTransitionsEx.getInstance().setForceTransparentBackground(z);
    }

    public void setStatusBarKeyguardViewManager(StatusBarKeyguardViewManager statusBarKeyguardViewManager) {
        this.mStatusBarKeyguardViewManager = statusBarKeyguardViewManager;
    }

    public boolean isKeyguardLocked() {
        StatusBarKeyguardViewManager statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager;
        return statusBarKeyguardViewManager != null && statusBarKeyguardViewManager.isShowing();
    }

    public void setNavigationBarController(NavigationBarController navigationBarController) {
        this.mNavigationBarController = navigationBarController;
    }

    public void setColorNavigationBarController(IColorNavigationBarController iColorNavigationBarController) {
        IColorNavigationBarController iColorNavigationBarController2 = this.mColorNavigationBarController;
        if (iColorNavigationBarController2 != null) {
            iColorNavigationBarController2.onDestroy();
        }
        this.mColorNavigationBarController = iColorNavigationBarController;
    }

    public IColorNavigationBarController getColorNavigationBarController() {
        return this.mColorNavigationBarController;
    }

    public void setSystemGestureManager(ColorSystemGestureManager colorSystemGestureManager) {
        ColorSystemGestureManager colorSystemGestureManager2 = this.mGestureManager;
        if (colorSystemGestureManager2 != null) {
            colorSystemGestureManager2.onDestroy();
        }
        this.mGestureManager = colorSystemGestureManager;
    }

    private void updateShortcutsCenterGestureDirection() {
        if (SwipeUpGestureKeysModeObserver.getInstance().getSwipeUpGestureKeysMode() == 0) {
            this.mShortcutsCenterGestureDirection = 0;
        } else {
            this.mShortcutsCenterGestureDirection = 1;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "updateShortcutsCenterGestureDirection() mLayoutDirection:" + this.mLayoutDirection + " mShortcutsCenterGestureDirection:" + this.mShortcutsCenterGestureDirection);
    }

    public boolean isGestureBarShow() {
        IColorNavigationBarController iColorNavigationBarController = this.mColorNavigationBarController;
        if (iColorNavigationBarController != null) {
            return iColorNavigationBarController.isGestureUpGuideBarShown();
        }
        return getNavState() == 2;
    }

    public void notifyPanelExpandChanged(boolean z) {
        IColorNavigationBarController iColorNavigationBarController = this.mColorNavigationBarController;
        if (iColorNavigationBarController != null) {
            iColorNavigationBarController.onPanelExpandChanged(z);
        }
    }

    public int getNavState() {
        return NavStateObserver.getInstance().getNavState();
    }

    public boolean isGestureUpMode() {
        return getNavState() == 2;
    }

    public int getGestureKeysMode() {
        return SwipeUpGestureKeysModeObserver.getInstance().getSwipeUpGestureKeysMode();
    }

    public NavigationBarFragment getNavigationBarFragment() {
        return this.mNavigationBarController.getDefaultNavigationBarFragment();
    }

    public void startGestureBarAnimation(int i, int i2) {
        IColorNavigationBarController iColorNavigationBarController = this.mColorNavigationBarController;
        if (iColorNavigationBarController != null) {
            iColorNavigationBarController.startGestureUpGuideBarAnimation(i, i2);
        }
    }

    public boolean isNavGestureMode() {
        int navState = getNavState();
        return navState == 2 || navState == 3;
    }

    public boolean isGestureTransitionMode() {
        return NavBarFeatureOption.isGestureFollowSupport() && getNavState() == 2 && (getGestureKeysMode() == 1 || getGestureKeysMode() == 2);
    }

    public int getHomeMenuKeyIgnoreState() {
        ColorSystemGestureManager colorSystemGestureManager = this.mGestureManager;
        return colorSystemGestureManager != null ? colorSystemGestureManager.getHomeMenuKeyIgnoreState() : WindowManagerNative.LayoutParamsNative.UNSET_ANY_KEY;
    }

    public boolean getTopIsFullscreen() {
        return AppInfoUtil.getTopIsFullscreen();
    }

    public void updateNavBarVisibility(int i) {
        IColorNavigationBarController iColorNavigationBarController = this.mColorNavigationBarController;
        if (iColorNavigationBarController != null) {
            iColorNavigationBarController.updateNavBarVisibility(i);
        }
    }

    public void updateNavBarVisibility(int i, String str) {
        IColorNavigationBarController iColorNavigationBarController = this.mColorNavigationBarController;
        if (iColorNavigationBarController != null) {
            iColorNavigationBarController.updateNavBarVisibility(i, str);
        }
    }

    public void onBarTransition(int i) {
        this.mColorNavigationBarController.onBarTransition(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupBreenoPid(boolean z) {
        this.mBreenoPid = getProcessPid(BREENO_PKG_NAME);
        if (this.mBreenoPid != -1) {
            updateProcessObserver(z);
            ColorSystemGestureManager colorSystemGestureManager = this.mGestureManager;
            if (colorSystemGestureManager != null) {
                colorSystemGestureManager.onBreenoPannelChange(z);
            }
        }
    }

    private void updateProcessObserver(boolean z) {
        try {
            if (z) {
                ActivityManagerNative.getDefault().registerProcessObserver(this.mProcessObserver);
                this.mProcessMonitorCount++;
            } else {
                int i = this.mProcessMonitorCount - 1;
                this.mProcessMonitorCount = i;
                if (i == 0) {
                    ActivityManagerNative.getDefault().unregisterProcessObserver(this.mProcessObserver);
                }
            }
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_NAVBAR, TAG, "register or unregister process error ", e);
        }
    }

    private int getProcessPid(String str) {
        if (str == null) {
            return -1;
        }
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : ((ActivityManager) this.mContext.getSystemService(SliceHints.HINT_ACTIVITY)).getRunningAppProcesses()) {
            if (str.equals(runningAppProcessInfo.processName)) {
                return runningAppProcessInfo.pid;
            }
        }
        return -1;
    }

    public BroadcastReceiver getBreenoPanelStateReceiver() {
        return this.mBreenoPanelStateReceiver;
    }

    public void disableShowAndHideNavBar(boolean z) {
        this.mCanShowAndHideNavBar = !z;
    }

    public boolean canShowAndHideNavBar() {
        return this.mCanShowAndHideNavBar;
    }

    public void toggleSplitScreenMode(int i) {
        if (isDeviceProvisioned() && SplitScreenObserver.getInstance().isSplitScreenEnabled() && Util.isInFreeformMode()) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "toggleSplitScreenMode freeform showing, do not split screen!");
            Context context = this.mContext;
            Toast.makeText(context, context.getString(R.string.oppo_split_not_support_when_freeform), 1).show();
            return;
        }
        SplitToggleHelper.getInstance().toggleSplitScreenMode(i);
    }

    public void notifyBarTransitionsSplitScreenChange(boolean z) {
        NavigationBarView navigationBarView = getNavigationBarFragment().getNavigationBarView();
        if (navigationBarView == null) {
            return;
        }
        if (z) {
            navigationBarView.getBarTransitions().transitionTo(0, false);
            this.mBarTransitionOpaqueInSplitScreen = true;
        }
        if (!z) {
            this.mBarTransitionOpaqueInSplitScreen = false;
            navigationBarView.getBarTransitions().transitionTo(4, false);
        }
        getNavigationBarFragment().getNavigationBarView().invalidate();
    }

    public boolean isSupportSplitScreen(int i) {
        int topAppSplitScreenState = ColorSplitScreenManager.getInstance().getTopAppSplitScreenState();
        String currentTopAppTitleName = GestureGuideBarViewManager.getCurrentTopAppTitleName();
        boolean z = NavBarSettingsValueProxy.getNavState(this.mContext) == 0 || NavBarSettingsValueProxy.getNavState(this.mContext) == 1;
        ColorZoomWindowInfo currentZoomWindowState = ColorZoomWindowManager.getInstance().getCurrentZoomWindowState();
        boolean z2 = currentZoomWindowState != null && currentZoomWindowState.windowShown;
        boolean z3 = SplitScreenSettingsValueProxy.getSplitScreenEnable(this.mContext) == 1;
        boolean zIsScreenPinningActive = ActivityManagerWrapper.getInstance().isScreenPinningActive();
        if (topAppSplitScreenState != 1001 || TextUtils.isEmpty(currentTopAppTitleName) || !isSupportSplitScreenForString(currentTopAppTitleName) || !z || !z3 || !isCurrentFingersAvailable(i) || z2 || zIsScreenPinningActive || !isSupportSplitScreenForString(Util.getCurrentTopActivityNameInActivityStack(this.mContext))) {
            return false;
        }
        if (!RealmeFeatureOption.isRealme()) {
            return true;
        }
        ActivityManager.RunningTaskInfo runningTask = ActivityManagerWrapper.getInstance().getRunningTask(0);
        return (runningTask != null ? runningTask.configuration.windowConfiguration.getActivityType() : 0) != 2;
    }

    private boolean isCurrentFingersAvailable(int i) {
        return i != 1 || SplitScreenFingersObserver.getInstance().isSplitScreenFingersEnabled();
    }

    private boolean isSupportSplitScreenForString(String str) {
        for (String str2 : this.mDontSupportSplitScreens) {
            if (str.contains(str2)) {
                return false;
            }
        }
        return true;
    }

    public boolean getBarTransitionOpaqueInSplitScreen() {
        return this.mBarTransitionOpaqueInSplitScreen;
    }

    public boolean isDeviceProvisioned() {
        return this.mDeviceProvisionedController.isDeviceProvisioned();
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        this.mColorNavigationBarController.dump(fileDescriptor, printWriter, strArr);
    }

    public void topAppWindowChanged(int i, boolean z) {
        IColorNavigationBarController iColorNavigationBarController = this.mColorNavigationBarController;
        if (iColorNavigationBarController != null) {
            iColorNavigationBarController.onTopWindowChanged();
        }
    }

    public boolean getSideGestureDetectToView() {
        return this.mDetectToView;
    }

    public void setSideGestureDetectToView(boolean z) {
        this.mDetectToView = z;
    }

    public void onFragmentWindowStateChanged(int i) {
        NavBarRegionSampling.getInstance().onFragmentWindowStateChanged(i);
    }

    public void onViewWindowVisibilityChanged(int i) {
        NavBarRegionSampling.getInstance().onVisibilityChanged(i);
    }

    public void onConfigurationChanged() {
        ColorSystemGestureManager colorSystemGestureManager = this.mGestureManager;
        if (colorSystemGestureManager != null) {
            colorSystemGestureManager.onConfigurationChanged();
        }
    }

    public boolean isTopWindowZoom() {
        ActivityManager.RunningTaskInfo runningTask = ActivityManagerWrapper.getInstance().getRunningTask(0);
        if (runningTask == null || runningTask.configuration.windowConfiguration.getWindowingMode() != ColorZoomWindowManager.WINDOWING_MODE_ZOOM) {
            return false;
        }
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "isTopWindowZoom window mode zoom");
        return true;
    }
}
