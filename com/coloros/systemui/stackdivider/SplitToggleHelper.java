package com.coloros.systemui.stackdivider;

import android.app.ActivityManager;
import android.app.AppGlobals;
import android.content.Context;
import android.graphics.Point;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.provider.Settings;
import android.util.Log;
import android.view.OppoScreenDragUtil;
import android.view.WindowManager;
import com.android.systemui.R;
import com.android.systemui.SysUIToast;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.shared.recents.model.Task;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.ActivityOptionsCompat;
import com.android.systemui.shared.system.WindowManagerWrapper;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.stackdivider.WindowManagerProxy;
import com.color.screenshot.ColorScreenshotManager;
import com.color.zoomwindow.ColorZoomWindowInfo;
import com.color.zoomwindow.ColorZoomWindowManager;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.observer.SplitScreenObserver;
import com.coloros.systemui.stackdivider.observer.SplitScreenFingersObserver;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsValueProxy;
import com.coloros.systemui.stackdivider.util.SplitScreenUtils;
import com.coloros.systemui.stackdivider.util.StackDividerStatisticUtils;

/* JADX INFO: loaded from: classes2.dex */
public class SplitToggleHelper {
    private static final String KEY_NOT_PASSED = "oppo.key.notPassed";
    private static final String KEY_TASK_ID = "oppo.key.taskid";
    public static final String LAUNCHER_PACKAGE = "com.oppo.launcher";
    private static final String OPPO_SAFECENTER_PASSWORD_ACTIVITY = "com.coloros.safecenter/.privacy.view.password.AppUnlockPasswordActivity";
    public static final String RECENTS_PACKAGE = "com.android.systemui";
    private static final String TAG = "SplitToggleHelper";
    private static volatile SplitToggleHelper sInstance;
    private int mStartType;
    private int mExitType = 0;
    private boolean mIsPromptShowing = false;
    private IObserverListener mSplitScreenListener = new IObserverListener() { // from class: com.coloros.systemui.stackdivider.-$$Lambda$SplitToggleHelper$owW-T3mJtPYplhdBGN5P5dx5aA0
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public final void onChange(boolean z) {
            this.f$0.lambda$new$0$SplitToggleHelper(z);
        }
    };
    private Context mContext = AppGlobals.getInitialApplication();
    private Divider mDivider = (Divider) SysUiServiceProvider.getComponent(this.mContext, Divider.class);

    private int startType2ExitType(int i) {
        if (i != 1) {
            return i != 2 ? 0 : 2;
        }
        return 1;
    }

    public /* synthetic */ void lambda$new$0$SplitToggleHelper(boolean z) {
        if (SplitScreenObserver.getInstance().isSplitScreenEnabled() || SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext) != 0) {
            return;
        }
        exitSplitScreenMode(9);
    }

    private SplitToggleHelper() {
        SplitScreenObserver.getInstance().addListener(this.mSplitScreenListener);
        SplitScreenFingersObserver.getInstance().registerForUserSwitch(this.mContext, false);
    }

    public static SplitToggleHelper getInstance() {
        if (sInstance == null) {
            synchronized (SplitToggleHelper.class) {
                if (sInstance == null) {
                    sInstance = new SplitToggleHelper();
                }
            }
        }
        return sInstance;
    }

    public void setIsShowing(boolean z) {
        this.mIsPromptShowing = z;
    }

    public void toggleSplitScreenMode(final int i) {
        if (this.mIsPromptShowing) {
            return;
        }
        if (ColorOSNavigationBarManager.getInstance().isSupportSplitScreen(i)) {
            ThreadManager.getInstance().postInMainThread(new Runnable() { // from class: com.coloros.systemui.stackdivider.-$$Lambda$SplitToggleHelper$_geDrin6e9XZohwHNlRUilPLxUw
                @Override // java.lang.Runnable
                public final void run() {
                    ColorOSNavigationBarManager.getInstance().notifyBarTransitionsSplitScreenChange(true);
                }
            });
        }
        ThreadManager.getInstance().postInTheadPool(new Runnable() { // from class: com.coloros.systemui.stackdivider.-$$Lambda$SplitToggleHelper$1i0kANpQo1RA2TU8OpE2AFsDjGg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$toggleSplitScreenMode$3$SplitToggleHelper(i);
            }
        });
    }

    public /* synthetic */ void lambda$toggleSplitScreenMode$3$SplitToggleHelper(final int i) {
        boolean z = WindowManagerProxy.getInstance().getDockSide() != -1;
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "toggleSplitScreenMode: type=" + i + ";isDocking=" + z);
        if (!z) {
            this.mStartType = i;
            if (isSplitScreenAvailable(true, null, ActivityManagerWrapper.getInstance().getRunningTask(0))) {
                splitPrimaryTask(-1, 0, null, 1, i);
                return;
            }
            return;
        }
        int iStartType2ExitType = startType2ExitType(i);
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "toggleSplitScreenMode UndockingTaskEvent: exitType = " + iStartType2ExitType);
        if (iStartType2ExitType != 1 || (SplitScreenFingersObserver.getInstance().isSplitScreenFingersEnabled() && SplitScreenObserver.getInstance().isSplitScreenEnabled())) {
            ThreadManager.getInstance().postInMainThread(new Runnable() { // from class: com.coloros.systemui.stackdivider.-$$Lambda$SplitToggleHelper$uw8ACps90gI0ZA7ZgVENq3Y5xG8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$2$SplitToggleHelper(i);
                }
            });
        }
    }

    public /* synthetic */ void lambda$null$2$SplitToggleHelper(int i) {
        this.mDivider.onUndockingTask(i);
    }

    public void exitSplitScreenMode(final int i) {
        ThreadManager.getInstance().postInTheadPool(new Runnable() { // from class: com.coloros.systemui.stackdivider.-$$Lambda$SplitToggleHelper$gDrHgQQPszJ-vG6M3EhUqqJujbY
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$exitSplitScreenMode$5$SplitToggleHelper(i);
            }
        });
    }

    public /* synthetic */ void lambda$exitSplitScreenMode$5$SplitToggleHelper(final int i) {
        if (WindowManagerProxy.getInstance().getDockSide() == -1) {
            LogUtil.wraning(LogUtil.TAG_STACK_DIVIDER, TAG, "Exit split-screen mode when not in multi-window!");
            return;
        }
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "Exit split-screen mode, state:" + i);
        ThreadManager.getInstance().postInMainThread(new Runnable() { // from class: com.coloros.systemui.stackdivider.-$$Lambda$SplitToggleHelper$mew0SpTMzv291fdupWxBZnsyDgU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$4$SplitToggleHelper(i);
            }
        });
    }

    public /* synthetic */ void lambda$null$4$SplitToggleHelper(int i) {
        this.mDivider.onUndockingTask(i);
    }

    public void notifyMultiWindowFocusChanged(int i) {
        Divider divider = this.mDivider;
        if (divider != null) {
            divider.onMultiWindowFocusChanged(i);
        }
    }

    private boolean isSplitScreenAvailable(boolean z, Task task, ActivityManager.RunningTaskInfo runningTaskInfo) {
        if (CustomizeFeatureOption.isForbidSplitscreen()) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "splitscreen is disabled for enterprise order");
            return false;
        }
        try {
            if (CustomizeFeatureOption.isOppoBusinessCustomSupport() && Settings.Secure.getInt(this.mContext.getContentResolver(), SplitScreenSettingsValueProxy.OPPO_SETTINGS_FORBID_SPLITSCREEN, 0) == 1) {
                LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "splitScreen is disabled by enterprise development platform");
                return false;
            }
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "enterprise development platform: isSplitScreenAvailable control exception");
        }
        if (!SplitScreenUtils.isUserSetup(this.mContext)) {
            return false;
        }
        if (!SplitScreenObserver.getInstance().isSplitScreenEnabled()) {
            Log.d(TAG, "split switch off Return");
            return false;
        }
        if (isToggleFromServiceWhenSwitchOff()) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "isToggleFromServiceWhenSwitchOff Return");
            return false;
        }
        if (isToggleFromMenuWhenSwitchOff() || ActivityManagerWrapper.getInstance().isLockToAppActive()) {
            return false;
        }
        ColorZoomWindowInfo currentZoomWindowState = ColorZoomWindowManager.getInstance().getCurrentZoomWindowState();
        if (currentZoomWindowState != null && currentZoomWindowState.windowShown) {
            SysUIToast.showToastInMainThread(this.mContext, R.string.oppo_split_screen_freeform_failed_to_dock_text, 0);
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "Freeform mode Return");
            return false;
        }
        if (runningTaskInfo != null && runningTaskInfo.topActivity != null && OPPO_SAFECENTER_PASSWORD_ACTIVITY.equals(runningTaskInfo.topActivity.flattenToShortString())) {
            SysUIToast.showToastInMainThread(this.mContext, R.string.recents_incompatible_app_message, 0);
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "Privacy Password Activity Return");
            return false;
        }
        if (runningTaskInfo != null && !runningTaskInfo.supportsSplitScreenMultiWindow) {
            int activityType = runningTaskInfo.configuration.windowConfiguration.getActivityType();
            if (z) {
                if (activityType == 2) {
                    int i = this.mStartType;
                    if (i == 1) {
                        SysUIToast.showToastInMainThread(this.mContext, R.string.oppo_open_splitscreen_launcher_message, 0);
                    } else if (i == 2) {
                        SysUIToast.showToastInMainThread(this.mContext, R.string.oppo_open_splitscreen_menu_message, 0);
                    }
                } else if (activityType != 3) {
                    showDismissingDockedStackToast();
                }
                Context context = this.mContext;
                StackDividerStatisticUtils.onSplitScreenUndockInfo(context, SplitScreenUtils.getCurrentTopPackageName(context), 0);
            }
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "runningtask is unDockable Return");
            return false;
        }
        if (task != null && !task.isDockable) {
            if (z) {
                SysUIToast.showToastInMainThread(this.mContext, R.string.recents_incompatible_app_message, 0);
            }
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "task is unDockable Return");
            return false;
        }
        if (SplitAppReader.getInstance().isForceFullScreenActivity(SplitScreenUtils.getCurrentTopActivityNameInActivityStack(this.mContext))) {
            if (z) {
                SysUIToast.showToastInMainThread(this.mContext, R.string.oppo_split_incompatible_activity_message, 1);
            }
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "isForceFullScreenActivity Return");
            return false;
        }
        if (FeatureOption.isChildrenModeSupport() && ChildrenModeObserver.getInstance().isChildrenMode()) {
            Log.d(TAG, "Child mode Return");
            return false;
        }
        if (isSnapshotEditing()) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "isSnapshotEditing Return");
            return false;
        }
        if (!OppoScreenDragUtil.isDragState()) {
            return true;
        }
        this.mContext.setTheme(2131886771);
        if (z) {
            SysUIToast.showToastInMainThread(this.mContext, R.string.oppo_dock_from_smallscreenmode_message, 0);
        }
        return false;
    }

    private boolean splitPrimaryTask(int i, int i2, Rect rect, int i3, int i4) {
        if (!SplitScreenUtils.isUserSetup(this.mContext)) {
            return false;
        }
        this.mStartType = i4;
        Point point = new Point();
        if (rect == null) {
            DisplayManager displayManager = (DisplayManager) this.mContext.getSystemService(DisplayManager.class);
            if (displayManager == null || displayManager.getDisplay(0) == null) {
                return false;
            }
            displayManager.getDisplay(0).getRealSize(point);
            rect = new Rect(0, 0, point.x, point.y);
        }
        ActivityManager.RunningTaskInfo runningTask = ActivityManagerWrapper.getInstance().getRunningTask(0);
        int activityType = runningTask != null ? runningTask.configuration.windowConfiguration.getActivityType() : 0;
        boolean zIsScreenPinningActive = ActivityManagerWrapper.getInstance().isScreenPinningActive();
        boolean z = activityType == 2 || activityType == 3;
        boolean z2 = activityType == 2;
        if ((zIsScreenPinningActive || ((!isStartedFromLauncher(runningTask) && !RealmeFeatureOption.isRealme()) || !z2 || !showToastAndExitIfNeeded())) && runningTask != null && !z && !zIsScreenPinningActive) {
            if (runningTask.supportsSplitScreenMultiWindow) {
                if (splitPrimaryTaskImpl(runningTask.id, i, i2, rect)) {
                    if (runningTask.baseActivity != null) {
                        runningTask.baseActivity.getPackageName();
                    }
                    ThreadManager.getInstance().postInMainThread(new Runnable() { // from class: com.coloros.systemui.stackdivider.-$$Lambda$SplitToggleHelper$bJvDsDr4WyCJrwaIIDKac-ipxSA
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$splitPrimaryTask$6$SplitToggleHelper();
                        }
                    });
                }
                return true;
            }
            showDismissingDockedStackToast();
        }
        return false;
    }

    public /* synthetic */ void lambda$splitPrimaryTask$6$SplitToggleHelper() {
        this.mDivider.onRecentsDrawn();
    }

    private boolean splitPrimaryTaskImpl(int i, int i2, int i3, Rect rect) {
        boolean taskWindowingModeSplitScreenPrimary;
        int navBarPosition = WindowManagerWrapper.getInstance().getNavBarPosition(((WindowManager) this.mContext.getSystemService("window")).getDefaultDisplay().getDisplayId());
        if (navBarPosition == -1) {
            return false;
        }
        boolean z = navBarPosition != 1;
        if (this.mStartType == 3) {
            taskWindowingModeSplitScreenPrimary = ActivityManagerWrapper.getInstance().startActivityFromRecents(i, ActivityOptionsCompat.makeSplitScreenOptions(z));
        } else {
            taskWindowingModeSplitScreenPrimary = ActivityManagerWrapper.getInstance().setTaskWindowingModeSplitScreenPrimary(i, i3, rect);
        }
        StackDividerStatisticUtils.onSplitScreenLaunched(this.mContext, this.mStartType);
        return taskWindowingModeSplitScreenPrimary;
    }

    private boolean isSnapshotEditing() {
        try {
            ColorScreenshotManager colorScreenshotManager = (ColorScreenshotManager) this.mContext.getSystemService("color_screenshot");
            return colorScreenshotManager != null && colorScreenshotManager.isScreenshotEdit();
        } catch (NoSuchMethodError unused) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "ColorScreenshotManager no method isScreenshotEdit!!");
            return false;
        }
    }

    private boolean isToggleFromServiceWhenSwitchOff() {
        if (this.mStartType != 1) {
            return false;
        }
        int defaultLauncherMode = SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext);
        if (defaultLauncherMode == 0 || RealmeFeatureOption.isRealme()) {
            return (SplitScreenFingersObserver.getInstance().isSplitScreenFingersEnabled() && SplitScreenObserver.getInstance().isSplitScreenEnabled()) ? false : true;
        }
        SysUIToast.showToastInMainThread(this.mContext, defaultLauncherMode == 3 ? R.string.temp_forbid_split_scrren_tips : R.string.oppo_split_screen_forbid_three_fingers_in_thrid_party_launcher, 0);
        return true;
    }

    private boolean isToggleFromMenuWhenSwitchOff() {
        int defaultLauncherMode;
        if (this.mStartType != 2 || (defaultLauncherMode = SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext)) == 0 || RealmeFeatureOption.isRealme()) {
            return false;
        }
        SysUIToast.showToastInMainThread(this.mContext, defaultLauncherMode == 3 ? R.string.temp_forbid_split_scrren_tips : R.string.oppo_split_screen_forbid_menu_in_thrid_party_launcher, 0);
        return true;
    }

    private boolean isStartedFromLauncher(ActivityManager.RunningTaskInfo runningTaskInfo) {
        return "com.oppo.launcher".equals(getTopPkgName(runningTaskInfo));
    }

    private String getTopPkgName(ActivityManager.RunningTaskInfo runningTaskInfo) {
        return (runningTaskInfo == null || runningTaskInfo.baseActivity == null) ? "" : runningTaskInfo.baseActivity.getPackageName();
    }

    private boolean showToastAndExitIfNeeded() {
        int i = this.mStartType;
        boolean z = true;
        if (i == 1) {
            SysUIToast.showToastInMainThread(this.mContext, R.string.oppo_open_splitscreen_launcher_message, 0);
        } else if (i != 2) {
            z = false;
        } else {
            SysUIToast.showToastInMainThread(this.mContext, R.string.oppo_open_splitscreen_menu_message, 0);
        }
        if (z) {
            this.mStartType = 0;
        }
        return z;
    }

    public int getStartType() {
        return this.mStartType;
    }

    public boolean isSplittingScreen() {
        return WindowManagerProxy.getInstance().getDockSide() != -1;
    }

    public void setExitType(int i) {
        this.mExitType = i;
    }

    public int getExitType() {
        return this.mExitType;
    }

    public void showDismissingDockedStackToast() {
        Context context = this.mContext;
        SysUIToast.showToastInMainThread(context, context.getString(R.string.recents_incompatible_app_message), 0);
    }
}
