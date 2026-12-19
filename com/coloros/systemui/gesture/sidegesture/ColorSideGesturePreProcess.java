package com.coloros.systemui.gesture.sidegesture;

import android.content.Context;
import android.graphics.Region;
import android.os.Binder;
import android.os.RemoteException;
import android.view.ISystemGestureExclusionListener;
import android.view.OppoWindowManager;
import android.view.WindowManagerGlobal;
import com.android.systemui.statusbar.phone.StatusBar;
import com.color.compat.view.WindowManagerNative;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.gesture.GestureSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSideGesturePreProcess {
    private static final String CONST_ACTIVITY_BREENO_GUIDE = "com.heytap.speechassist.guide.guidepage.GuideActivity";
    private static final String CONST_ACTIVITY_LAUNCHER = "com.oppo.launcher.Launcher";
    private static final String CONST_PACKAGE_LAUNCHER = "com.oppo.launcher";
    private static final String CONST_PACKAGE_RECENT_TASK = "com.coloros.recents";
    private static final String CONST_WINDOW_BREENO_GUIDE = "com.heytap.speechassist";
    private static final String CONST_WINDOW_CLOSE_PHONE = "android";
    private static final String CONST_WINDOW_LAUNCHER = "com.oppo.launcher";
    private Context mContext;
    private StatusBar mStatusBar;
    private final Region mExcludeRegion = new Region();
    private String mCurrentPkgName = "";
    private String mCurrentActivityName = "";
    private String mFocusWindowName = "";
    private boolean mIsScreenShotWindow = false;
    private boolean mIsFreeFormMode = false;
    private boolean mIsEncryptionActivity = false;
    private int mIgnoreHomeMenuKeyState = 0;
    private ISystemGestureExclusionListener mGestureExclusionListener = new ISystemGestureExclusionListener.Stub() { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGesturePreProcess.1
        @Override // android.view.ISystemGestureExclusionListener
        public void onSystemGestureExclusionChanged(int i, Region region) {
            Binder.getCallingPid();
            String nameForUid = ColorSideGesturePreProcess.this.mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
            ColorSideGesturePreProcess.this.mExcludeRegion.set(region);
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, " pkg:" + nameForUid + "  ExclusionChanged:" + ColorSideGesturePreProcess.this.mExcludeRegion.toString());
        }

        @Override // android.view.ISystemGestureExclusionListener
        public void onSystemGestureExclusionChanged(int i, Region region, Region region2) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, " displayId:" + i + "; systemGestureExclusion:" + region + "; unrestrictedOrNull = " + region2);
            onSystemGestureExclusionChanged(i, region);
        }
    };

    public ColorSideGesturePreProcess(Context context, StatusBar statusBar) {
        this.mContext = context;
        this.mStatusBar = statusBar;
    }

    public void getTopAppAndWindowInfo() {
        this.mCurrentPkgName = Util.getCurrentTopAppPackageName();
        this.mCurrentActivityName = Util.getCurrentTopActivityNameInActivityStack(this.mContext);
        this.mFocusWindowName = Util.getFocusWindow(this.mContext);
        this.mIsScreenShotWindow = Util.isScreenShotEditWindow(this.mContext);
        this.mIsFreeFormMode = Util.isInFreeformMode();
        String str = this.mCurrentActivityName;
        if (str != null) {
            this.mIsEncryptionActivity = str.contains("com.coloros.safecenter.privacy.view.password");
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : getTopAppAndWindowInfo mCurrentPkgName : " + this.mCurrentPkgName + " mCurrentActivityName : " + this.mCurrentActivityName + " mFocusWindowName : " + this.mFocusWindowName + " mIsScreenShotWindow : " + this.mIsScreenShotWindow + " mIsFreeFormMode : " + this.mIsFreeFormMode + " mIsEncryptionActivity : " + this.mIsEncryptionActivity);
    }

    public boolean checkSideGesture(int i, int i2, int i3, boolean z, boolean z2) {
        ColorOSNavigationBarManager.getInstance().setSideGestureDetectToView(false);
        if (ColorOSNavigationBarManager.getInstance().isGestureUpMode()) {
            return false;
        }
        if (this.mExcludeRegion.contains(i, i2)) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable side gesture because point is in the gesture exclusion range");
            ColorOSNavigationBarManager.getInstance().setSideGestureDetectToView(true);
            return false;
        }
        if (i2 < ColorSideGestureConfiguration.getScreenHeight(i3) * ((i3 == 0 || i3 == 2) ? 0.4f : 0.3f)) {
            ColorOSNavigationBarManager.getInstance().setSideGestureDetectToView(true);
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable side gesture because point is not side gesture range");
            return false;
        }
        if (!z) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable side gesture because the mode is not side gesture");
            return false;
        }
        if (z2) {
            return !shouldDisableGesture();
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable side gesture because the anim is not finished");
        return false;
    }

    public boolean shouldDisableSwitch(int i) {
        if (ColorOSNavigationBarManager.getInstance().isKeyguardLocked()) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in keyguard");
            return true;
        }
        if (ChildrenModeObserver.getInstance().isChildrenMode()) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in children mode");
            return true;
        }
        if (CONST_PACKAGE_RECENT_TASK.equals(this.mCurrentPkgName)) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in recents task");
            return true;
        }
        if (disableInMultiWindow(i)) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in MultiWindow");
            return true;
        }
        if (this.mStatusBar.getPanel().isFullyExpanded()) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in status bar is fully expanded");
            return true;
        }
        if (this.mIsEncryptionActivity) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in EncryptionActivity");
            return true;
        }
        if (this.mIsFreeFormMode) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in FreeFormMode");
            return true;
        }
        if (this.mIsScreenShotWindow) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in ScreenShotWindow");
            return true;
        }
        if ("com.oppo.launcher".equals(this.mCurrentPkgName) && CONST_ACTIVITY_LAUNCHER.equals(this.mCurrentActivityName)) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch in launcher");
            return true;
        }
        if ("android".equals(this.mFocusWindowName)) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch because focus window is close phone window");
            return true;
        }
        if (CONST_ACTIVITY_BREENO_GUIDE.equals(this.mCurrentActivityName) && "com.heytap.speechassist".equals(this.mFocusWindowName)) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch because focus window is breeno guide window");
            return true;
        }
        if (hasStartedDragInLauncher()) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch because launcher start drag");
            return true;
        }
        if (!disableByWindowFlags()) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable switch because window disable it focusWin:" + Util.getFocusWindow(this.mContext) + ",topApp:" + Util.getCurrentTopAppPackageName());
        return true;
    }

    public boolean shouldDisableGesture() {
        getTopAppAndWindowInfo();
        if (ColorOSNavigationBarManager.getInstance().isKeyguardLocked() && !this.mStatusBar.isOccluded() && !this.mIsScreenShotWindow) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable side gesture because in keyguard");
            ColorOSNavigationBarManager.getInstance().setSideGestureDetectToView(true);
            return true;
        }
        if (!disableGestureInLauncher() || !"com.oppo.launcher".equals(this.mCurrentPkgName) || !CONST_ACTIVITY_LAUNCHER.equals(this.mCurrentActivityName)) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : disable side gesture because in launcher mCurrentPkgName : " + this.mCurrentPkgName + " mCurrentActivityName : " + this.mCurrentActivityName);
        ColorOSNavigationBarManager.getInstance().setSideGestureDetectToView(true);
        return true;
    }

    private boolean disableInMultiWindow(int i) {
        if (!Util.isInMultiWindowMode()) {
            return false;
        }
        int dockSide = getDockSide();
        if (dockSide == 1 && i == 0) {
            return true;
        }
        return dockSide == 3 && i == 1;
    }

    private int getDockSide() {
        try {
            return WindowManagerGlobal.getWindowManagerService().getDockedStackSide();
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : Failed to get dock side: " + e);
            return -1;
        }
    }

    private boolean disableGestureInLauncher() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : LauncherLauncherSlidSlipEnableState: " + GestureSettingsValueProxy.getLauncherSlidSlipEnable(this.mContext));
        return (!"com.oppo.launcher".equals(this.mFocusWindowName) || GestureSettingsValueProxy.getLauncherFolderState(this.mContext) == 1 || GestureSettingsValueProxy.getLauncherAllAppViewState(this.mContext) == 1 || GestureSettingsValueProxy.getLauncherSlidSlipEnable(this.mContext) == 0) ? false : true;
    }

    public void registerGestureExclusionListener() {
        try {
            WindowManagerGlobal.getWindowManagerService().registerSystemGestureExclusionListener(this.mGestureExclusionListener, this.mContext.getDisplayId());
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG, ColorSideGestureConfiguration.TAG, e.getMessage());
        }
    }

    public void unRegisterGestureExclusionListener() {
        try {
            WindowManagerGlobal.getWindowManagerService().unregisterSystemGestureExclusionListener(this.mGestureExclusionListener, this.mContext.getDisplayId());
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG, ColorSideGestureConfiguration.TAG, e.getMessage());
        }
    }

    private boolean disableByWindowFlags() {
        updateHomeMenuKeyState();
        return this.mIgnoreHomeMenuKeyState == WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY;
    }

    private int updateHomeMenuKeyState() {
        try {
            this.mIgnoreHomeMenuKeyState = new OppoWindowManager().getFocusedWindowIgnoreHomeMenuKey();
            LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "ColorSideGesturePreProcess : updateHomeMenuKeyState  mIgnoreHomeMenuKeyState " + this.mIgnoreHomeMenuKeyState);
        } catch (Exception e) {
            this.mIgnoreHomeMenuKeyState = WindowManagerNative.LayoutParamsNative.UNSET_ANY_KEY;
            LogUtil.trace(LogUtil.TAG_NAVBAR, ColorSideGestureConfiguration.TAG, "updateHomeMenuKeyState  Exception ", e);
        }
        return this.mIgnoreHomeMenuKeyState;
    }

    private boolean hasStartedDragInLauncher() {
        int launcherState = GestureSettingsValueProxy.getLauncherState(this.mContext);
        return launcherState == 2 || launcherState == 6;
    }
}
