package com.android.systemui.statusbar.phone;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.app.ActivityTaskManager;
import android.app.AlarmManager;
import android.app.Fragment;
import android.app.IApplicationThread;
import android.app.IWallpaperManager;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.ProfilerInfo;
import android.app.StatusBarManager;
import android.app.UiModeManager;
import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.IPackageManager;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.media.AudioAttributes;
import android.metrics.LogMaker;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Debug;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.os.UserHandle;
import android.os.UserManager;
import android.os.Vibrator;
import android.provider.Settings;
import android.service.dreams.IDreamManager;
import android.service.notification.StatusBarNotification;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Slog;
import android.view.Display;
import android.view.IWindowManager;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.RemoteAnimationAdapter;
import android.view.ThreadedRenderer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.AccelerateInterpolator;
import android.widget.DateTimeView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.colorextraction.ColorExtractor;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.statusbar.IStatusBarService;
import com.android.internal.statusbar.RegisterStatusBarResult;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.internal.util.function.TriConsumer;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.keyguard.ViewMediatorCallback;
import com.android.systemui.ActivityIntentHelper;
import com.android.systemui.ActivityStarterDelegate;
import com.android.systemui.AutoReinflateContainer;
import com.android.systemui.DemoMode;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.ForegroundServiceController;
import com.android.systemui.InitController;
import com.android.systemui.Interpolators;
import com.android.systemui.Prefs;
import com.android.systemui.R;
import com.android.systemui.SystemUI;
import com.android.systemui.SystemUIFactory;
import com.android.systemui.UiOffloadThread;
import com.android.systemui.appops.AppOpsController;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.bubbles.BubbleController;
import com.android.systemui.charging.WirelessChargingAnimation;
import com.android.systemui.classifier.FalsingLog;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.doze.DozeHost;
import com.android.systemui.doze.DozeLog;
import com.android.systemui.doze.DozeReceiver;
import com.android.systemui.fragments.ExtensionFragmentListener;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.keyguard.KeyguardSliceProvider;
import com.android.systemui.keyguard.KeyguardViewMediator;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.PluginDependencyProvider;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.plugins.statusbar.NotificationSwipeActionHelper;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.qs.QSFragment;
import com.android.systemui.qs.QSPanel;
import com.android.systemui.recents.Recents;
import com.android.systemui.recents.ScreenPinningRequest;
import com.android.systemui.shared.system.WindowManagerWrapper;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.stackdivider.WindowManagerProxy;
import com.android.systemui.statusbar.AmbientPulseManager;
import com.android.systemui.statusbar.BackDropView;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.CrossFadeHelper;
import com.android.systemui.statusbar.EmptyShadeView;
import com.android.systemui.statusbar.GestureRecorder;
import com.android.systemui.statusbar.KeyboardShortcuts;
import com.android.systemui.statusbar.KeyguardIndicationController;
import com.android.systemui.statusbar.NavigationBarController;
import com.android.systemui.statusbar.NotificationListener;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.NotificationPresenter;
import com.android.systemui.statusbar.NotificationRemoteInputManager;
import com.android.systemui.statusbar.NotificationShelf;
import com.android.systemui.statusbar.NotificationViewHierarchyManager;
import com.android.systemui.statusbar.PulseExpansionHandler;
import com.android.systemui.statusbar.ScrimView;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.VibratorHelper;
import com.android.systemui.statusbar.notification.ActivityLaunchAnimator;
import com.android.systemui.statusbar.notification.NotificationActivityStarter;
import com.android.systemui.statusbar.notification.NotificationAlertingManager;
import com.android.systemui.statusbar.notification.NotificationClicker;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.NotificationInterruptionStateProvider;
import com.android.systemui.statusbar.notification.NotificationListController;
import com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator;
import com.android.systemui.statusbar.notification.VisualStabilityManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.collection.NotificationRowBinderImpl;
import com.android.systemui.statusbar.notification.logging.NotificationLogger;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.NotificationGutsManager;
import com.android.systemui.statusbar.notification.stack.NotificationListContainer;
import com.android.systemui.statusbar.policy.BatteryController;
import com.android.systemui.statusbar.policy.BrightnessMirrorController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.statusbar.policy.ExtensionController;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.KeyguardUserSwitcher;
import com.android.systemui.statusbar.policy.NetworkController;
import com.android.systemui.statusbar.policy.OnHeadsUpChangedListener;
import com.android.systemui.statusbar.policy.RemoteInputQuickSettingsDisabler;
import com.android.systemui.statusbar.policy.UserInfoController;
import com.android.systemui.statusbar.policy.UserInfoControllerImpl;
import com.android.systemui.statusbar.policy.UserSwitcherController;
import com.android.systemui.statusbar.policy.ZenModeController;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.InjectionInflationController;
import com.android.systemui.volume.VolumeComponent;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.helper.StatusBarStateHelper;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.gesture.ColorSystemGestureManager;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.helper.KeyguardTipsController;
import com.coloros.systemui.keyguard.helper.LockIconHelper;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer;
import com.coloros.systemui.keyguard.slider.KeyguardSliderLayout;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import com.coloros.systemui.keyguard.view.KeyguardTipsView;
import com.coloros.systemui.keyguard.wallpaper.ColorLockScreenWallpaper;
import com.coloros.systemui.keyguard.wallpaper.ILockScreenWallpaper;
import com.coloros.systemui.keyguard.wallpaper.ShadowController;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.keyguard.watcher.PictorialStateWatcher;
import com.coloros.systemui.navbar.ColorNavigationBarController;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import com.coloros.systemui.notification.helper.PanelPullHelper;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.qs.SuperPowerSaveHelper;
import com.coloros.systemui.qs.helper.QSFragmentHelperImpl;
import com.coloros.systemui.qs.widget.ColorQSSecurityText;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.phone.PhoneStatusBarPolicyEx;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;
import com.coloros.systemui.statusbar.policy.NotificationIconAreaControllerEx;
import com.coloros.utils.OppoThemeApplyUtil;
import dagger.Subcomponent;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.inject.Inject;
import kotlin.text.Typography;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBar extends SystemUI implements DemoMode, ActivityStarter, UnlockMethodCache.OnUnlockMethodChangedListener, OnHeadsUpChangedListener, CommandQueue.Callbacks, ZenModeController.Callback, ColorExtractor.OnColorsChangedListener, ConfigurationController.ConfigurationListener, StatusBarStateController.StateListener, ShadeController, ActivityLaunchAnimator.Callback, AmbientPulseManager.OnAmbientChangedListener, AppOpsController.Callback {
    public static final String ACTION_FAKE_ARTWORK = "fake_artwork";
    protected static final int[] APP_OPS;
    private static final String BANNER_ACTION_CANCEL = "com.android.systemui.statusbar.banner_action_cancel";
    private static final String BANNER_ACTION_SETUP = "com.android.systemui.statusbar.banner_action_setup";
    public static final boolean CHATTY = false;
    protected static final boolean CLOSE_PANEL_WHEN_EMPTIED = true;
    public static final boolean DEBUG = false;
    public static final boolean DEBUG_CAMERA_LIFT = false;
    public static final boolean DEBUG_GESTURES = false;
    public static final boolean DEBUG_MEDIA_FAKE_ARTWORK = false;
    public static final boolean DEBUG_WINDOW_STATE = false;
    public static final boolean DUMPTRUCK = true;
    public static final boolean ENABLE_LOCKSCREEN_WALLPAPER = true;
    public static final int FADE_KEYGUARD_DURATION = 300;
    public static final int FADE_KEYGUARD_DURATION_PULSING = 96;
    public static final int FADE_KEYGUARD_START_DELAY = 100;
    private static final int HINT_RESET_DELAY_MS = 1200;
    private static final long LAUNCH_TRANSITION_TIMEOUT_MS = 5000;
    protected static final int MSG_CANCEL_PRELOAD_RECENT_APPS = 1023;
    private static final int MSG_CLOSE_PANELS = 1001;
    protected static final int MSG_DISMISS_KEYBOARD_SHORTCUTS_MENU = 1027;
    protected static final int MSG_HIDE_RECENT_APPS = 1020;
    private static final int MSG_LAUNCH_TRANSITION_TIMEOUT = 1003;
    private static final int MSG_OPEN_NOTIFICATION_PANEL = 1000;
    private static final int MSG_OPEN_SETTINGS_PANEL = 1002;
    protected static final int MSG_PRELOAD_RECENT_APPS = 1022;
    protected static final int MSG_TOGGLE_KEYBOARD_SHORTCUTS_MENU = 1026;
    public static final boolean MULTIUSER_DEBUG = false;
    public static final boolean ONLY_CORE_APPS;
    public static final boolean SHOW_LOCKSCREEN_MEDIA_ARTWORK = true;
    public static final boolean SPEW = false;
    public static final String SYSTEM_DIALOG_REASON_HOME_KEY = "homekey";
    public static final String SYSTEM_DIALOG_REASON_RECENT_APPS = "recentapps";
    public static final String SYSTEM_DIALOG_REASON_SCREENSHOT = "screenshot";
    public static final String TAG = "StatusBar";
    protected AccessibilityManager mAccessibilityManager;
    private ActivityIntentHelper mActivityIntentHelper;
    private ActivityLaunchAnimator mActivityLaunchAnimator;
    private View mAmbientIndicationContainer;
    protected AppOpsController mAppOpsController;
    protected AssistManager mAssistManager;

    @VisibleForTesting
    protected AutoHideController mAutoHideController;
    protected IStatusBarService mBarService;
    private BatteryController mBatteryController;
    protected BiometricUnlockController mBiometricUnlockController;
    protected boolean mBouncerShowing;
    private boolean mBouncerWasShowingWhenHidden;
    private BrightnessMirrorController mBrightnessMirrorController;
    private boolean mBrightnessMirrorVisible;
    protected BubbleController mBubbleController;
    private long[] mCameraLaunchGestureVibePattern;
    private SysuiColorExtractor mColorExtractor;
    protected CommandQueue mCommandQueue;
    private boolean mDemoMode;
    private boolean mDemoModeAllowed;
    protected boolean mDeviceInteractive;
    protected DevicePolicyManager mDevicePolicyManager;
    protected Display mDisplay;
    private int mDisplayId;
    protected DozeScrimController mDozeScrimController;
    protected boolean mDozing;
    private boolean mDozingRequested;
    private NotificationEntry mDraggedDownEntry;
    private IDreamManager mDreamManager;
    protected EmptyShadeView mEmptyShadeView;
    protected NotificationEntryManager mEntryManager;
    private boolean mExpandedVisible;
    protected FalsingManager mFalsingManager;
    protected ForegroundServiceController mForegroundServiceController;
    protected PowerManager.WakeLock mGestureWakeLock;
    protected NotificationGroupAlertTransferHelper mGroupAlertTransferHelper;
    protected NotificationGroupManager mGroupManager;
    private NotificationGutsManager mGutsManager;
    private HeadsUpAppearanceController mHeadsUpAppearanceController;
    protected HeadsUpManagerPhone mHeadsUpManager;
    private boolean mHideIconsForBouncer;
    protected StatusBarIconController mIconController;
    private PhoneStatusBarPolicy mIconPolicy;

    @Inject
    InjectionInflationController mInjectionInflater;
    private int mInteractingWindows;
    protected boolean mIsKeyguard;
    private boolean mIsOccluded;
    KeyguardIndicationController mKeyguardIndicationController;
    protected KeyguardManager mKeyguardManager;

    @VisibleForTesting
    KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private KeyguardUserSwitcher mKeyguardUserSwitcher;
    protected KeyguardViewMediator mKeyguardViewMediator;
    private ViewMediatorCallback mKeyguardViewMediatorCallback;
    private int mLastCameraLaunchSource;
    private int mLastLoggedStateFingerprint;
    private boolean mLaunchCameraOnFinishedGoingToSleep;
    private boolean mLaunchCameraWhenFinishedWaking;
    private Runnable mLaunchTransitionEndRunnable;
    private LightBarController mLightBarController;
    protected NotificationLockscreenUserManager mLockscreenUserManager;
    protected ILockScreenWallpaper mLockscreenWallpaper;
    private NotificationMediaManager mMediaManager;
    protected NavigationBarController mNavigationBarController;
    private NetworkController mNetworkController;
    private boolean mNoAnimationOnNextBarModeChange;
    private NotificationActivityStarter mNotificationActivityStarter;
    protected NotificationIconAreaController mNotificationIconAreaController;
    private NotificationInterruptionStateProvider mNotificationInterruptionStateProvider;
    private NotificationListController mNotificationListController;
    protected NotificationListener mNotificationListener;
    protected NotificationLogger mNotificationLogger;
    protected NotificationPanelView mNotificationPanel;
    protected NotificationShelf mNotificationShelf;
    protected boolean mPanelExpanded;
    private View mPendingRemoteInputView;
    protected PowerManager mPowerManager;
    protected NotificationPresenter mPresenter;

    @Inject
    PulseExpansionHandler mPulseExpansionHandler;
    private boolean mPulsing;
    private QSPanel mQSPanel;
    protected Recents mRecents;
    protected NotificationRemoteInputManager mRemoteInputManager;
    private View mReportRejectedTouch;
    private ScreenLifecycle mScreenLifecycle;
    private ScreenPinningRequest mScreenPinningRequest;
    protected ScrimController mScrimController;
    private ShadeController mShadeController;
    private StatusBarSignalPolicy mSignalPolicy;
    protected ViewGroup mStackScroller;
    protected int mState;
    protected StatusBarKeyguardViewManager mStatusBarKeyguardViewManager;
    private int mStatusBarMode;
    private LogMaker mStatusBarStateLog;
    protected PhoneStatusBarView mStatusBarView;
    protected StatusBarWindowView mStatusBarWindow;
    protected StatusBarWindowController mStatusBarWindowController;
    private boolean mStatusBarWindowHidden;
    private boolean mTopHidesStatusBar;
    private UiModeManager mUiModeManager;
    protected UnlockMethodCache mUnlockMethodCache;
    protected UserSwitcherController mUserSwitcherController;
    private boolean mVibrateOnOpening;
    private Vibrator mVibrator;
    private VibratorHelper mVibratorHelper;
    protected NotificationViewHierarchyManager mViewHierarchyManager;
    protected boolean mVisible;
    private boolean mVisibleToUser;
    protected VisualStabilityManager mVisualStabilityManager;
    private VolumeComponent mVolumeComponent;
    private boolean mWakeUpComingFromTouch;

    @Inject
    NotificationWakeUpCoordinator mWakeUpCoordinator;
    private PointF mWakeUpTouchLocation;

    @VisibleForTesting
    WakefulnessLifecycle mWakefulnessLifecycle;
    private boolean mWereIconsJustHidden;
    protected WindowManager mWindowManager;
    protected IWindowManager mWindowManagerService;
    private ZenModeController mZenController;
    public static final boolean ENABLE_CHILD_NOTIFICATIONS = SystemProperties.getBoolean("debug.child_notifs", true);
    private static final AudioAttributes VIBRATION_ATTRIBUTES = new AudioAttributes.Builder().setContentType(4).setUsage(13).build();
    private int mNaturalBarHeight = -1;
    private final Point mCurrentDisplaySize = new Point();
    private int mStatusBarWindowState = 0;

    @VisibleForTesting
    DozeServiceHost mDozeServiceHost = new DozeServiceHost();
    private final Object mQueueLock = new Object();
    private RemoteInputQuickSettingsDisabler mRemoteInputQuickSettingsDisabler = (RemoteInputQuickSettingsDisabler) Dependency.get(RemoteInputQuickSettingsDisabler.class);
    private final int[] mAbsPos = new int[2];
    private final ArrayList<Runnable> mPostCollapseRunnables = new ArrayList<>();
    private final NotificationAlertingManager mNotificationAlertingManager = (NotificationAlertingManager) Dependency.get(NotificationAlertingManager.class);
    private int mDisabled1 = 0;
    private int mDisabled2 = 0;
    private int mSystemUiVisibility = 0;
    private final Rect mLastFullscreenStackBounds = new Rect();
    private final Rect mLastDockedStackBounds = new Rect();
    private final DisplayMetrics mDisplayMetrics = (DisplayMetrics) Dependency.get(DisplayMetrics.class);
    private final GestureRecorder mGestureRec = null;
    private final MetricsLogger mMetricsLogger = (MetricsLogger) Dependency.get(MetricsLogger.class);

    @VisibleForTesting
    protected boolean mUserSetup = false;
    protected boolean mDeviceProvisioned = false;
    private int mLastFlipFont = 0;
    private final DeviceProvisionedController.DeviceProvisionedListener mUserSetupObserver = new DeviceProvisionedController.DeviceProvisionedListener() { // from class: com.android.systemui.statusbar.phone.StatusBar.1
        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onUserSetupChanged() {
            boolean zIsUserSetup = StatusBar.this.mDeviceProvisionedController.isUserSetup(StatusBar.this.mDeviceProvisionedController.getCurrentUser());
            Log.d("StatusBar", "mUserSetupObserver - DeviceProvisionedListener called for user " + StatusBar.this.mDeviceProvisionedController.getCurrentUser());
            if (zIsUserSetup != StatusBar.this.mUserSetup) {
                StatusBar statusBar = StatusBar.this;
                statusBar.mUserSetup = zIsUserSetup;
                if (!statusBar.mUserSetup && StatusBar.this.mStatusBarView != null) {
                    StatusBar.this.animateCollapseQuickSettings();
                }
                if (StatusBar.this.mNotificationPanel != null) {
                    StatusBar.this.mNotificationPanel.setUserSetupComplete(StatusBar.this.mUserSetup);
                }
                StatusBar.this.updateQsExpansionEnabled();
            }
        }

        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onDeviceProvisionedChanged() {
            boolean zIsDeviceProvisioned = StatusBar.this.mDeviceProvisionedController.isDeviceProvisioned();
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, "StatusBar", "mUserSetupObserver - onDeviceProvisionedChanged called for user " + StatusBar.this.mDeviceProvisionedController.getCurrentUser() + ",deviceProvisioned:" + zIsDeviceProvisioned + ",mDeviceProvisioned:" + StatusBar.this.mDeviceProvisioned);
            if (zIsDeviceProvisioned != StatusBar.this.mDeviceProvisioned) {
                StatusBar statusBar = StatusBar.this;
                statusBar.mDeviceProvisioned = zIsDeviceProvisioned;
                statusBar.updateQsExpansionEnabled();
            }
        }
    };
    protected final H mHandler = createHandler();
    private final UiOffloadThread mUiOffloadThread = (UiOffloadThread) Dependency.get(UiOffloadThread.class);
    private final BroadcastReceiver mWallpaperChangedReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.StatusBar.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            WallpaperManager wallpaperManager = (WallpaperManager) context.getSystemService(WallpaperManager.class);
            if (wallpaperManager == null) {
                Log.w("StatusBar", "WallpaperManager not available");
                return;
            }
            WallpaperInfo wallpaperInfo = wallpaperManager.getWallpaperInfo(-2);
            boolean z = StatusBar.this.mContext.getResources().getBoolean(ResourceUtil.android_bool_config_dozeSupportsAodWallpaper);
            boolean z2 = true;
            boolean z3 = !DozeParameters.getInstance(StatusBar.this.mContext).getDisplayNeedsBlanking();
            if (!z || ((wallpaperInfo != null || !z3) && (wallpaperInfo == null || !wallpaperInfo.supportsAmbientMode()))) {
                z2 = false;
            }
            StatusBar.this.mStatusBarWindowController.setWallpaperSupportsAmbientMode(z2);
            StatusBar.this.mScrimController.setWallpaperSupportsAmbientMode(z2);
        }
    };
    private final int[] mTmpInt2 = new int[2];
    private final ScrimController.Callback mUnlockScrimCallback = new ScrimController.Callback() { // from class: com.android.systemui.statusbar.phone.StatusBar.3
        @Override // com.android.systemui.statusbar.phone.ScrimController.Callback
        public void onFinished() {
            if (StatusBar.this.mStatusBarKeyguardViewManager != null) {
                if (StatusBar.this.mKeyguardMonitor.isKeyguardFadingAway()) {
                    StatusBar.this.mStatusBarKeyguardViewManager.onKeyguardFadedAway();
                    return;
                } else {
                    StatusBar.this.mStatusBarWindowController.setKeyguardFadingAway(false);
                    return;
                }
            }
            Log.w("StatusBar", "Tried to notify keyguard visibility when mStatusBarKeyguardViewManager was null");
        }

        @Override // com.android.systemui.statusbar.phone.ScrimController.Callback
        public void onCancelled() {
            onFinished();
        }

        @Override // com.android.systemui.statusbar.phone.ScrimController.Callback
        public boolean shouldSkipScrimEffect() {
            return StatusBar.this.mNotificationPanel != null && StatusBar.this.mNotificationPanel.isLaunchTransitionFinished();
        }
    };
    private KeyguardMonitor mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
    private final View.OnClickListener mGoToLockedShadeListener = new View.OnClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$yGW3L-liHoPrdVSisJBkD7OsnTE
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            this.f$0.lambda$new$0$StatusBar(view);
        }
    };
    private final SysuiStatusBarStateController mStatusBarStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
    private final KeyguardUpdateMonitorCallback mUpdateCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.statusbar.phone.StatusBar.4
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onDreamingStateChanged(boolean z) {
            if (z) {
                StatusBar.this.maybeEscalateHeadsUp();
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onStrongAuthStateChanged(int i) {
            super.onStrongAuthStateChanged(i);
            StatusBar.this.mEntryManager.updateNotifications();
        }
    };
    private final Handler mMainThreadHandler = new Handler(Looper.getMainLooper());
    private final BubbleController.BubbleExpandListener mBubbleExpandListener = new BubbleController.BubbleExpandListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$be2UvXBqvJVkeR4_MOL5Z579OFk
        @Override // com.android.systemui.bubbles.BubbleController.BubbleExpandListener
        public final void onBubbleExpandChanged(boolean z, String str) {
            this.f$0.lambda$new$1$StatusBar(z, str);
        }
    };
    private final Runnable mAnimateCollapsePanels = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$hcoUGmHpwgtk12ln4V8HNBe6RFA
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.animateCollapsePanels();
        }
    };
    private final Runnable mCheckBarModes = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KBnY14rlKZ6x8gvk_goBuFrr5eE
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.checkBarModes();
        }
    };
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.StatusBar.9
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            QSFragment qsFragment;
            String action = intent.getAction();
            int i = 0;
            if ("android.intent.action.CLOSE_SYSTEM_DIALOGS".equals(action)) {
                KeyboardShortcuts.dismiss();
                if (StatusBar.this.mRemoteInputManager.getController() != null) {
                    StatusBar.this.mRemoteInputManager.getController().closeRemoteInputs();
                }
                if (StatusBar.this.mBubbleController.isStackExpanded()) {
                    StatusBar.this.mBubbleController.collapseStack();
                }
                if (StatusBar.this.mLockscreenUserManager.isCurrentProfile(getSendingUserId())) {
                    String stringExtra = intent.getStringExtra("reason");
                    if (stringExtra != null && stringExtra.equals("recentapps")) {
                        i = 2;
                    }
                    StatusBar.this.animateCollapsePanels(i);
                    if (StatusBar.this.mNotificationPanel == null || !StatusBar.this.mNotificationPanel.isQsExpanded() || NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class) == null) {
                        return;
                    }
                    ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).setHomePressed(true);
                    return;
                }
                return;
            }
            if ("android.intent.action.SCREEN_OFF".equals(action)) {
                if (StatusBar.this.mStatusBarWindowController != null) {
                    StatusBar.this.mStatusBarWindowController.setNotTouchable(false);
                }
                if (StatusBar.this.mBubbleController.isStackExpanded()) {
                    StatusBar.this.mBubbleController.collapseStack();
                }
                StatusBar.this.finishBarAnimations();
                StatusBar.this.resetUserExpandedStates();
                if (!ColorOSFeatureOption.isColorOSQuickSettings() || (qsFragment = QSFragmentHelperImpl.getInstance().getQsFragment()) == null) {
                    return;
                }
                LogUtil.normal(LogUtil.TAG_STATUSBAR, "StatusBar", "Screen off setHeaderListening false");
                qsFragment.setHeaderListening(false);
                return;
            }
            if ("android.app.action.SHOW_DEVICE_MONITORING_DIALOG".equals(action)) {
                if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                    StatusBar.this.mQSPanel.showDeviceMonitoringDialog();
                    return;
                }
                ColorQSSecurityText colorQSSecurityView = QSFragmentHelperImpl.getInstance().getQsExpand().getColorQSSecurityView();
                if (colorQSSecurityView != null) {
                    colorQSSecurityView.showDeviceMonitoringDialog();
                }
            }
        }
    };
    private final BroadcastReceiver mDemoReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.StatusBar.10
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (DemoMode.ACTION_DEMO.equals(action)) {
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    String lowerCase = extras.getString("command", "").trim().toLowerCase();
                    if (lowerCase.length() > 0) {
                        try {
                            StatusBar.this.dispatchDemoCommand(lowerCase, extras);
                            return;
                        } catch (Throwable th) {
                            Log.w("StatusBar", "Error running demo command, intent=" + intent, th);
                            return;
                        }
                    }
                    return;
                }
                return;
            }
            StatusBar.ACTION_FAKE_ARTWORK.equals(action);
        }
    };
    final Runnable mStartTracing = new Runnable() { // from class: com.android.systemui.statusbar.phone.StatusBar.11
        @Override // java.lang.Runnable
        public void run() {
            StatusBar.this.vibrate();
            SystemClock.sleep(250L);
            Log.d("StatusBar", "startTracing");
            Debug.startMethodTracing("/data/statusbar-traces/trace");
            StatusBar.this.mHandler.postDelayed(StatusBar.this.mStopTracing, 10000L);
        }
    };
    final Runnable mStopTracing = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$RAI9_BB0sxI6fAXVPwmNkObnx6k
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$22$StatusBar();
        }
    };

    @VisibleForTesting
    final WakefulnessLifecycle.Observer mWakefulnessObserver = new AnonymousClass13();
    final ScreenLifecycle.Observer mScreenObserver = new ScreenLifecycle.Observer() { // from class: com.android.systemui.statusbar.phone.StatusBar.14
        @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
        public void onScreenTurningOn() {
            if (StatusBar.this.mStatusBarWindowController != null) {
                StatusBar.this.mStatusBarWindowController.setScreenOn(true);
            }
            StatusBar.this.mFalsingManager.onScreenTurningOn();
            StatusBar.this.mNotificationPanel.onScreenTurningOn();
        }

        @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
        public void onScreenTurnedOn() {
            StatusBar.this.mScrimController.onScreenTurnedOn();
        }

        @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
        public void onScreenTurnedOff() {
            if (StatusBar.this.mStatusBarWindowController != null) {
                StatusBar.this.mStatusBarWindowController.setScreenOn(false);
            }
            StatusBar.this.updateDozing();
            StatusBar.this.mFalsingManager.onScreenOff();
            StatusBar.this.mScrimController.onScreenTurnedOff();
            StatusBar.this.updateIsKeyguard();
        }
    };
    protected AmbientPulseManager mAmbientPulseManager = (AmbientPulseManager) Dependency.get(AmbientPulseManager.class);
    private DeviceProvisionedController mDeviceProvisionedController = (DeviceProvisionedController) Dependency.get(DeviceProvisionedController.class);
    private final BroadcastReceiver mBannerActionBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.StatusBar.15
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (StatusBar.BANNER_ACTION_CANCEL.equals(action) || StatusBar.BANNER_ACTION_SETUP.equals(action)) {
                ((NotificationManager) StatusBar.this.mContext.getSystemService("notification")).cancel(5);
                Settings.Secure.putInt(StatusBar.this.mContext.getContentResolver(), "show_note_about_notification_hiding", 0);
                if (StatusBar.BANNER_ACTION_SETUP.equals(action)) {
                    StatusBar.this.animateCollapsePanels(2, true);
                    StatusBar.this.mContext.startActivity(new Intent("android.settings.ACTION_APP_NOTIFICATION_REDACTION").addFlags(268435456));
                }
            }
        }
    };
    private PictorialStateWatcher.Observer mPictorialStateObserver = new PictorialStateWatcher.Observer() { // from class: com.android.systemui.statusbar.phone.StatusBar.16
        @Override // com.coloros.systemui.keyguard.watcher.PictorialStateWatcher.Observer
        public void onPictorialAutoSwitchChange(boolean z) {
            StatusBar.this.updateTheme();
        }
    };

    @Subcomponent
    public interface StatusBarInjector {
        void createStatusBar(StatusBar statusBar);
    }

    private int barMode(int i) {
        if ((67108864 & i) != 0) {
            return 1;
        }
        if ((1073741824 & i) != 0) {
            return 2;
        }
        if ((i & 9) == 9) {
            return 6;
        }
        if ((i & 8) != 0) {
            return 4;
        }
        return (i & 1) != 0 ? 3 : 0;
    }

    private static int getLoggingFingerprint(int i, boolean z, boolean z2, boolean z3, boolean z4, boolean z5) {
        return (i & 255) | ((z ? 1 : 0) << 8) | ((z2 ? 1 : 0) << 9) | ((z3 ? 1 : 0) << 10) | ((z4 ? 1 : 0) << 11) | ((z5 ? 1 : 0) << 12);
    }

    @Override // com.android.systemui.appops.AppOpsController.Callback
    public void onActiveStateChanged(int i, int i2, String str, boolean z) {
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpUnPinned(NotificationEntry notificationEntry) {
    }

    static {
        boolean zIsOnlyCoreApps;
        try {
            zIsOnlyCoreApps = IPackageManager.Stub.asInterface(ServiceManager.getService("package")).isOnlyCoreApps();
        } catch (RemoteException unused) {
            zIsOnlyCoreApps = false;
        }
        ONLY_CORE_APPS = zIsOnlyCoreApps;
        APP_OPS = new int[]{26, 24, 27, 0, 1};
    }

    public boolean getUserSetup() {
        return this.mUserSetup;
    }

    public /* synthetic */ void lambda$new$0$StatusBar(View view) {
        if (this.mState == 1) {
            wakeUpIfDozing(SystemClock.uptimeMillis(), view, "SHADE_CLICK");
            PanelPullHelper panelPullHelper = (PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class);
            if (ColorOSFeatureOption.isColorOSStyle() && panelPullHelper != null && panelPullHelper.getDisablePullStatusBar()) {
                return;
            }
            goToLockedShade(null);
        }
    }

    public /* synthetic */ void lambda$new$1$StatusBar(boolean z, String str) {
        this.mEntryManager.updateNotifications();
        updateScrimController();
    }

    @Override // com.android.systemui.SystemUI
    public void start() {
        RegisterStatusBarResult registerStatusBarResultRegisterStatusBar;
        ColorOSSystemUiManager.getInstance().onStart(this.mHandler, this);
        this.mGroupManager = (NotificationGroupManager) Dependency.get(NotificationGroupManager.class);
        this.mGroupAlertTransferHelper = (NotificationGroupAlertTransferHelper) Dependency.get(NotificationGroupAlertTransferHelper.class);
        this.mVisualStabilityManager = (VisualStabilityManager) Dependency.get(VisualStabilityManager.class);
        this.mNotificationLogger = (NotificationLogger) Dependency.get(NotificationLogger.class);
        this.mRemoteInputManager = (NotificationRemoteInputManager) Dependency.get(NotificationRemoteInputManager.class);
        this.mNotificationListener = (NotificationListener) Dependency.get(NotificationListener.class);
        this.mNotificationListener.registerAsSystemService();
        this.mNetworkController = (NetworkController) Dependency.get(NetworkController.class);
        this.mUserSwitcherController = (UserSwitcherController) Dependency.get(UserSwitcherController.class);
        this.mScreenLifecycle = (ScreenLifecycle) Dependency.get(ScreenLifecycle.class);
        this.mScreenLifecycle.addObserver(this.mScreenObserver);
        this.mWakefulnessLifecycle = (WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class);
        this.mWakefulnessLifecycle.addObserver(this.mWakefulnessObserver);
        this.mBatteryController = (BatteryController) Dependency.get(BatteryController.class);
        this.mAssistManager = (AssistManager) Dependency.get(AssistManager.class);
        this.mUiModeManager = (UiModeManager) this.mContext.getSystemService(UiModeManager.class);
        this.mLockscreenUserManager = (NotificationLockscreenUserManager) Dependency.get(NotificationLockscreenUserManager.class);
        this.mGutsManager = (NotificationGutsManager) Dependency.get(NotificationGutsManager.class);
        this.mMediaManager = (NotificationMediaManager) Dependency.get(NotificationMediaManager.class);
        this.mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
        this.mNotificationInterruptionStateProvider = (NotificationInterruptionStateProvider) Dependency.get(NotificationInterruptionStateProvider.class);
        this.mViewHierarchyManager = (NotificationViewHierarchyManager) Dependency.get(NotificationViewHierarchyManager.class);
        this.mForegroundServiceController = (ForegroundServiceController) Dependency.get(ForegroundServiceController.class);
        this.mAppOpsController = (AppOpsController) Dependency.get(AppOpsController.class);
        this.mZenController = (ZenModeController) Dependency.get(ZenModeController.class);
        this.mKeyguardViewMediator = (KeyguardViewMediator) getComponent(KeyguardViewMediator.class);
        this.mColorExtractor = (SysuiColorExtractor) Dependency.get(SysuiColorExtractor.class);
        this.mDeviceProvisionedController = (DeviceProvisionedController) Dependency.get(DeviceProvisionedController.class);
        this.mNavigationBarController = (NavigationBarController) Dependency.get(NavigationBarController.class);
        ColorOSNavigationBarManager.getInstance().setNavigationBarController(this.mNavigationBarController);
        this.mBubbleController = (BubbleController) Dependency.get(BubbleController.class);
        this.mBubbleController.setExpandListener(this.mBubbleExpandListener);
        this.mActivityIntentHelper = new ActivityIntentHelper(this.mContext);
        KeyguardSliceProvider attachedInstance = KeyguardSliceProvider.getAttachedInstance();
        if (attachedInstance != null) {
            attachedInstance.initDependencies(this.mMediaManager, this.mStatusBarStateController);
        } else {
            Log.w("StatusBar", "Cannot init KeyguardSliceProvider dependencies");
        }
        this.mColorExtractor.addOnColorsChangedListener(this);
        this.mStatusBarStateController.addCallback(this, 0);
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        this.mDreamManager = IDreamManager.Stub.asInterface(ServiceManager.checkService("dreams"));
        this.mDisplay = this.mWindowManager.getDefaultDisplay();
        this.mDisplayId = this.mDisplay.getDisplayId();
        updateDisplaySize();
        this.mVibrateOnOpening = this.mContext.getResources().getBoolean(R.bool.config_vibrateOnIconAnimation);
        this.mVibratorHelper = (VibratorHelper) Dependency.get(VibratorHelper.class);
        DateTimeView.setReceiverHandler((Handler) Dependency.get(Dependency.TIME_TICK_HANDLER));
        putComponent(StatusBar.class, this);
        this.mWindowManagerService = WindowManagerGlobal.getWindowManagerService();
        this.mDevicePolicyManager = (DevicePolicyManager) this.mContext.getSystemService("device_policy");
        this.mAccessibilityManager = (AccessibilityManager) this.mContext.getSystemService("accessibility");
        this.mPowerManager = (PowerManager) this.mContext.getSystemService("power");
        this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mBarService = IStatusBarService.Stub.asInterface(ServiceManager.getService(SmallApp.SHOW_ICON));
        this.mRecents = (Recents) getComponent(Recents.class);
        this.mKeyguardManager = (KeyguardManager) this.mContext.getSystemService("keyguard");
        this.mCommandQueue = (CommandQueue) getComponent(CommandQueue.class);
        this.mCommandQueue.addCallback((CommandQueue.Callbacks) this);
        try {
            registerStatusBarResultRegisterStatusBar = this.mBarService.registerStatusBar(this.mCommandQueue);
        } catch (RemoteException e) {
            e.rethrowFromSystemServer();
            registerStatusBarResultRegisterStatusBar = null;
        }
        this.mCommandQueue.setDisabledLocked(this.mDisplayId, registerStatusBarResultRegisterStatusBar.mDisabledFlags1, registerStatusBarResultRegisterStatusBar.mDisabledFlags2);
        if (ColorOSFeatureOption.isColorOSStyle() && !FeatureOption.isLightOs()) {
            NotificationCenterManager.getInstance().registerEnvelopeFilter(this.mContext);
        }
        createAndAddWindows(registerStatusBarResultRegisterStatusBar);
        this.mContext.registerReceiverAsUser(this.mWallpaperChangedReceiver, UserHandle.ALL, new IntentFilter("android.intent.action.WALLPAPER_CHANGED"), null, null);
        this.mWallpaperChangedReceiver.onReceive(this.mContext, null);
        setUpPresenter();
        setSystemUiVisibility(this.mDisplayId, registerStatusBarResultRegisterStatusBar.mSystemUiVisibility, registerStatusBarResultRegisterStatusBar.mFullscreenStackSysUiVisibility, registerStatusBarResultRegisterStatusBar.mDockedStackSysUiVisibility, -1, registerStatusBarResultRegisterStatusBar.mFullscreenStackBounds, registerStatusBarResultRegisterStatusBar.mDockedStackBounds, registerStatusBarResultRegisterStatusBar.mNavbarColorManagedByIme);
        setImeWindowStatus(this.mDisplayId, registerStatusBarResultRegisterStatusBar.mImeToken, registerStatusBarResultRegisterStatusBar.mImeWindowVis, registerStatusBarResultRegisterStatusBar.mImeBackDisposition, registerStatusBarResultRegisterStatusBar.mShowImeSwitcher);
        int size = registerStatusBarResultRegisterStatusBar.mIcons.size();
        for (int i = 0; i < size; i++) {
            this.mCommandQueue.setIcon((String) registerStatusBarResultRegisterStatusBar.mIcons.keyAt(i), (StatusBarIcon) registerStatusBarResultRegisterStatusBar.mIcons.valueAt(i));
        }
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BANNER_ACTION_CANCEL);
        intentFilter.addAction(BANNER_ACTION_SETUP);
        this.mContext.registerReceiver(this.mBannerActionBroadcastReceiver, intentFilter, "com.android.systemui.permission.SELF", null);
        try {
            IWallpaperManager.Stub.asInterface(ServiceManager.getService("wallpaper")).setInAmbientMode(false, 0L);
        } catch (RemoteException unused) {
        }
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            this.mIconPolicy = new PhoneStatusBarPolicy(this.mContext, this.mIconController);
        } else {
            this.mIconPolicy = new PhoneStatusBarPolicyEx(this.mContext, this.mIconController);
        }
        if (!ColorOSFeatureOption.isOppoSystemuiNetworkUi()) {
            this.mSignalPolicy = new StatusBarSignalPolicy(this.mContext, this.mIconController);
        }
        this.mUnlockMethodCache = UnlockMethodCache.getInstance(this.mContext);
        this.mUnlockMethodCache.addListener(this);
        startKeyguard();
        this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateCallback);
        putComponent(DozeHost.class, this.mDozeServiceHost);
        this.mScreenPinningRequest = new ScreenPinningRequest(this.mContext);
        this.mFalsingManager = FalsingManagerFactory.getInstance(this.mContext);
        ((ActivityStarterDelegate) Dependency.get(ActivityStarterDelegate.class)).setActivityStarterImpl(this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        ((InitController) Dependency.get(InitController.class)).addPostInitTask(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$c2AOy3A7uAuedqvDvblQbirmzTM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateAreThereNotifications();
            }
        });
        ((InitController) Dependency.get(InitController.class)).addPostInitTask(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$kwqC0LAeyxMNTGqLc2FtVYLNk4k
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$start$2$StatusBar();
            }
        });
        if (ColorOSFeatureOption.isColorOSStyle()) {
            IntentFilter intentFilter2 = new IntentFilter();
            intentFilter2.addAction(ColorOSNavigationBarManager.PERSONAL_ASSISTANT_PANEL_STATE_CHANGE);
            this.mContext.registerReceiver(ColorOSNavigationBarManager.getInstance().getBreenoPanelStateReceiver(), intentFilter2, "oppo.permission.OPPO_COMPONENT_SAFE", null);
        }
        ColorOSSystemUiManager.getInstance().onStartEnd();
        PictorialStateWatcher.getInstance().addCallback(this.mPictorialStateObserver);
    }

    public /* synthetic */ void lambda$start$2$StatusBar() {
        this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, false);
    }

    protected void makeStatusBarView(RegisterStatusBarResult registerStatusBarResult) {
        Context context = this.mContext;
        updateDisplaySize();
        updateResources();
        updateTheme();
        inflateStatusBarWindow(context);
        this.mStatusBarWindow.setService(this);
        this.mStatusBarWindow.setOnTouchListener(getStatusBarWindowTouchListener());
        this.mNotificationPanel = (NotificationPanelView) this.mStatusBarWindow.findViewById(R.id.notification_panel);
        this.mStackScroller = (ViewGroup) this.mStatusBarWindow.findViewById(R.id.notification_stack_scroller);
        this.mZenController.addCallback(this);
        this.mNotificationLogger.setUpWithContainer((NotificationListContainer) this.mStackScroller);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mNotificationIconAreaController = new NotificationIconAreaControllerEx(context, this, this.mStatusBarStateController, (NotificationMediaManager) Dependency.get(NotificationMediaManager.class));
            ColorOSSystemUiManager.getInstance().addComponent(NotificationIconAreaControllerEx.class, (NotificationIconAreaControllerEx) this.mNotificationIconAreaController);
        } else {
            this.mNotificationIconAreaController = SystemUIFactory.getInstance().createNotificationIconAreaController(context, this, this.mStatusBarStateController);
        }
        inflateShelf();
        this.mNotificationIconAreaController.setupShelf(this.mNotificationShelf);
        if (ColorOSFeatureOption.isOppoSystemuiNavigationBarUi()) {
            ColorOSNavigationBarManager.getInstance().setColorNavigationBarController(new ColorNavigationBarController(this.mContext));
            ColorOSNavigationBarManager.getInstance().setSystemGestureManager(new ColorSystemGestureManager(this.mContext, this, this.mKeyguardManager, this.mHandler));
        }
        if (ColorOSFeatureOption.isOppoSystemuiStatusBarUi()) {
            this.mLightBarController = new LightBarController(this.mContext, (DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class), this.mBatteryController);
        }
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this.mNotificationIconAreaController);
        ((PluginDependencyProvider) Dependency.get(PluginDependencyProvider.class)).allowPluginDependency(DarkIconDispatcher.class);
        ((PluginDependencyProvider) Dependency.get(PluginDependencyProvider.class)).allowPluginDependency(StatusBarStateController.class);
        FragmentHostManager.get(this.mStatusBarWindow).addTagListener(CollapsedStatusBarFragment.TAG, new FragmentHostManager.FragmentListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$TPJyILujZ88K3rKFmgzHGHpbtLo
            @Override // com.android.systemui.fragments.FragmentHostManager.FragmentListener
            public final void onFragmentViewCreated(String str, Fragment fragment) {
                this.f$0.lambda$makeStatusBarView$3$StatusBar(str, fragment);
            }
        }).getFragmentManager().beginTransaction().replace(R.id.status_bar_container, new CollapsedStatusBarFragment(), CollapsedStatusBarFragment.TAG).commit();
        this.mIconController = (StatusBarIconController) Dependency.get(StatusBarIconController.class);
        this.mHeadsUpManager = new HeadsUpManagerPhone(context, this.mStatusBarWindow, this.mGroupManager, this, this.mVisualStabilityManager);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this.mHeadsUpManager);
        this.mHeadsUpManager.addListener(this);
        this.mHeadsUpManager.addListener(this.mNotificationPanel);
        this.mHeadsUpManager.addListener(this.mGroupManager);
        this.mHeadsUpManager.addListener(this.mGroupAlertTransferHelper);
        this.mHeadsUpManager.addListener(this.mVisualStabilityManager);
        this.mAmbientPulseManager.addListener(this);
        this.mAmbientPulseManager.addListener(this.mGroupManager);
        this.mAmbientPulseManager.addListener(this.mGroupAlertTransferHelper);
        this.mNotificationPanel.setHeadsUpManager(this.mHeadsUpManager);
        this.mGroupManager.setHeadsUpManager(this.mHeadsUpManager);
        this.mGroupAlertTransferHelper.setHeadsUpManager(this.mHeadsUpManager);
        this.mNotificationLogger.setHeadsUpManager(this.mHeadsUpManager);
        putComponent(HeadsUpManager.class, this.mHeadsUpManager);
        createNavigationBar(registerStatusBarResult);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mLockscreenWallpaper = new ColorLockScreenWallpaper(this.mContext);
        } else {
            this.mLockscreenWallpaper = new LockscreenWallpaper(this.mContext, this, this.mHandler);
        }
        this.mKeyguardIndicationController = SystemUIFactory.getInstance().createKeyguardIndicationController(this.mContext, (ViewGroup) this.mStatusBarWindow.findViewById(R.id.keyguard_indication_area), (LockIcon) this.mStatusBarWindow.findViewById(R.id.lock_icon));
        this.mNotificationPanel.setKeyguardIndicationController(this.mKeyguardIndicationController);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            LockIconHelper.getInstance(this.mContext).setView((LinearLayout) this.mStatusBarWindow.findViewById(R.id.lock_icon_container));
            LockIconHelper.getInstance(this.mContext).setViewMediatorCallback(this.mKeyguardViewMediator.getViewMediatorCallback());
            KeyguardTipsController.getInstance(this.mContext).setTipsView((KeyguardTipsView) this.mStatusBarWindow.findViewById(R.id.keyguard_tips_view));
        }
        this.mAmbientIndicationContainer = this.mStatusBarWindow.findViewById(R.id.ambient_indication_container);
        this.mBatteryController.addCallback(new BatteryController.BatteryStateChangeCallback() { // from class: com.android.systemui.statusbar.phone.StatusBar.5
            @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
            public void onBatteryLevelChanged(int i, boolean z, boolean z2) {
            }

            @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
            public void onPowerSaveChanged(boolean z) {
                StatusBar.this.mHandler.post(StatusBar.this.mCheckBarModes);
                if (StatusBar.this.mDozeServiceHost != null) {
                    StatusBar.this.mDozeServiceHost.firePowerSaveChanged(z);
                }
            }
        });
        this.mAutoHideController = (AutoHideController) Dependency.get(AutoHideController.class);
        this.mAutoHideController.setStatusBar(this);
        this.mLightBarController = (LightBarController) Dependency.get(LightBarController.class);
        this.mScrimController = SystemUIFactory.getInstance().createScrimController((ScrimView) this.mStatusBarWindow.findViewById(R.id.scrim_behind), (ScrimView) this.mStatusBarWindow.findViewById(R.id.scrim_in_front), this.mLockscreenWallpaper, new TriConsumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$CPTthYwWNrh8z0d-UzTtbuHfZd4
            public final void accept(Object obj, Object obj2, Object obj3) {
                this.f$0.lambda$makeStatusBarView$4$StatusBar((ScrimState) obj, (Float) obj2, (ColorExtractor.GradientColors) obj3);
            }
        }, new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$aLenH7zcwVaIHX6ie2fIXARtA4g
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$makeStatusBarView$5$StatusBar((Integer) obj);
            }
        }, DozeParameters.getInstance(this.mContext), (AlarmManager) this.mContext.getSystemService(AlarmManager.class));
        this.mNotificationPanel.initDependencies(this, this.mGroupManager, this.mNotificationShelf, this.mHeadsUpManager, this.mNotificationIconAreaController, this.mScrimController);
        this.mDozeScrimController = new DozeScrimController(DozeParameters.getInstance(context));
        BackDropView backDropView = (BackDropView) this.mStatusBarWindow.findViewById(R.id.backdrop);
        this.mMediaManager.setup(backDropView, (ImageView) backDropView.findViewById(R.id.backdrop_front), (ImageView) backDropView.findViewById(R.id.backdrop_back), this.mScrimController, this.mLockscreenWallpaper);
        this.mVolumeComponent = (VolumeComponent) getComponent(VolumeComponent.class);
        this.mNotificationPanel.setUserSetupComplete(this.mUserSetup);
        if (UserManager.get(this.mContext).isUserSwitcherEnabled()) {
            createUserSwitcher();
        }
        NotificationPanelView notificationPanelView = this.mNotificationPanel;
        final StatusBarWindowView statusBarWindowView = this.mStatusBarWindow;
        statusBarWindowView.getClass();
        notificationPanelView.setLaunchAffordanceListener(new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$HshNPAFauaSwgr5N8iT9CKLXoqs
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                statusBarWindowView.onShowingLaunchAffordanceChanged(((Boolean) obj).booleanValue());
            }
        });
        View viewFindViewById = this.mStatusBarWindow.findViewById(R.id.qs_frame);
        if (viewFindViewById != null) {
            FragmentHostManager fragmentHostManager = FragmentHostManager.get(viewFindViewById);
            ExtensionFragmentListener.attachExtensonToFragment(viewFindViewById, QS.TAG, R.id.qs_frame, ((ExtensionController) Dependency.get(ExtensionController.class)).newExtension(QS.class).withPlugin(QS.class).withDefault(new Supplier() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$Zqmz5npIKuMPJHZWVxICwxzCPwk
                @Override // java.util.function.Supplier
                public final Object get() {
                    return this.f$0.createDefaultQSFragment();
                }
            }).build());
            this.mBrightnessMirrorController = new BrightnessMirrorController(this.mStatusBarWindow, new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$_gTb2j_mFw_X1LTvRYyxjB4ReLg
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    this.f$0.lambda$makeStatusBarView$6$StatusBar((Boolean) obj);
                }
            });
            fragmentHostManager.addTagListener(QS.TAG, new FragmentHostManager.FragmentListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$_jw9ixkkLLMPFpz5qlWQAWilFGk
                @Override // com.android.systemui.fragments.FragmentHostManager.FragmentListener
                public final void onFragmentViewCreated(String str, Fragment fragment) {
                    this.f$0.lambda$makeStatusBarView$7$StatusBar(str, fragment);
                }
            });
        }
        this.mReportRejectedTouch = this.mStatusBarWindow.findViewById(R.id.report_rejected_touch);
        if (this.mReportRejectedTouch != null) {
            updateReportRejectedTouchVisibility();
            this.mReportRejectedTouch.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$toYLtGSPfaNCERnxWzNtbm9uCxA
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$makeStatusBarView$8$StatusBar(view);
                }
            });
        }
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (!powerManager.isScreenOn()) {
            this.mBroadcastReceiver.onReceive(this.mContext, new Intent("android.intent.action.SCREEN_OFF"));
        }
        this.mGestureWakeLock = powerManager.newWakeLock(10, "GestureWakeLock");
        this.mVibrator = (Vibrator) this.mContext.getSystemService(Vibrator.class);
        int[] intArray = this.mContext.getResources().getIntArray(R.array.config_cameraLaunchGestureVibePattern);
        this.mCameraLaunchGestureVibePattern = new long[intArray.length];
        for (int i = 0; i < intArray.length; i++) {
            this.mCameraLaunchGestureVibePattern[i] = intArray[i];
        }
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.CLOSE_SYSTEM_DIALOGS");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        intentFilter.addAction("android.app.action.SHOW_DEVICE_MONITORING_DIALOG");
        context.registerReceiverAsUser(this.mBroadcastReceiver, UserHandle.ALL, intentFilter, null, null);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction(DemoMode.ACTION_DEMO);
        context.registerReceiverAsUser(this.mDemoReceiver, UserHandle.ALL, intentFilter2, "android.permission.DUMP", null);
        this.mDeviceProvisionedController.addCallback(this.mUserSetupObserver);
        this.mUserSetupObserver.onUserSetupChanged();
        ThreadedRenderer.overrideProperty("disableProfileBars", "true");
        ThreadedRenderer.overrideProperty("ambientRatio", String.valueOf(1.5f));
        OppoThemeApplyUtil.checkOppoDefaultTheme(this.mContext);
    }

    public /* synthetic */ void lambda$makeStatusBarView$3$StatusBar(String str, Fragment fragment) {
        ((CollapsedStatusBarFragment) fragment).initNotificationIconArea(this.mNotificationIconAreaController);
        PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
        this.mStatusBarView = (PhoneStatusBarView) fragment.getView();
        this.mStatusBarView.setBar(this);
        this.mStatusBarView.setPanel(this.mNotificationPanel);
        this.mStatusBarView.setScrimController(this.mScrimController);
        if (this.mHeadsUpManager.hasPinnedHeadsUp()) {
            this.mNotificationPanel.notifyBarPanelExpansionChanged();
        }
        this.mStatusBarView.setBouncerShowing(this.mBouncerShowing);
        if (phoneStatusBarView != null) {
            this.mStatusBarView.panelExpansionChanged(phoneStatusBarView.getExpansionFraction(), phoneStatusBarView.isExpanded());
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).initSystemPromptController(this.mStatusBarView, this.mContext);
            ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).setNotificationIconAreaController(this.mNotificationIconAreaController);
            if (StatusBarFeatureOption.isCircleBatteryView()) {
                ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).setUpCircleBatteryView(this.mStatusBarWindow, this.mStatusBarView);
            }
        }
        HeadsUpAppearanceController headsUpAppearanceController = this.mHeadsUpAppearanceController;
        if (headsUpAppearanceController != null) {
            headsUpAppearanceController.destroy();
        }
        this.mHeadsUpAppearanceController = new HeadsUpAppearanceController(this.mNotificationIconAreaController, this.mHeadsUpManager, this.mStatusBarWindow);
        this.mHeadsUpAppearanceController.readFrom(headsUpAppearanceController);
        this.mStatusBarWindow.setStatusBarView(this.mStatusBarView);
        updateAreThereNotifications();
        checkBarModes();
    }

    public /* synthetic */ void lambda$makeStatusBarView$4$StatusBar(ScrimState scrimState, Float f, ColorExtractor.GradientColors gradientColors) {
        this.mLightBarController.setScrimState(scrimState, f.floatValue(), gradientColors);
    }

    public /* synthetic */ void lambda$makeStatusBarView$5$StatusBar(Integer num) {
        StatusBarWindowController statusBarWindowController = this.mStatusBarWindowController;
        if (statusBarWindowController != null) {
            statusBarWindowController.setScrimsVisibility(num.intValue());
        }
        StatusBarWindowView statusBarWindowView = this.mStatusBarWindow;
        if (statusBarWindowView != null) {
            statusBarWindowView.onScrimVisibilityChanged(num.intValue());
        }
    }

    public /* synthetic */ void lambda$makeStatusBarView$6$StatusBar(Boolean bool) {
        this.mBrightnessMirrorVisible = bool.booleanValue();
        updateScrimController();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public /* synthetic */ void lambda$makeStatusBarView$7$StatusBar(String str, Fragment fragment) {
        QS qs = (QS) fragment;
        if (qs instanceof QSFragment) {
            QSFragment qSFragment = (QSFragment) qs;
            this.mQSPanel = qSFragment.getQsPanel();
            if (ColorOSFeatureOption.isColorOSQuickSettings()) {
                QSFragmentHelperImpl.getInstance().setQsFragment(qSFragment);
            }
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mQSPanel.setBrightnessMirror(this.mBrightnessMirrorController);
            } else {
                qSFragment.mQSFragmentHelper.getQsContainer().setBrightnessMirror(this.mBrightnessMirrorController);
            }
        }
    }

    public /* synthetic */ void lambda$makeStatusBarView$8$StatusBar(View view) {
        Uri uriReportRejectedTouch = this.mFalsingManager.reportRejectedTouch();
        if (uriReportRejectedTouch == null) {
            return;
        }
        StringWriter stringWriter = new StringWriter();
        stringWriter.write("Build info: ");
        stringWriter.write(SystemProperties.get("ro.build.description"));
        stringWriter.write("\nSerial number: ");
        stringWriter.write(SystemProperties.get("ro.serialno"));
        stringWriter.write("\n");
        PrintWriter printWriter = new PrintWriter(stringWriter);
        FalsingLog.dump(printWriter);
        printWriter.flush();
        startActivityDismissingKeyguard(Intent.createChooser(new Intent("android.intent.action.SEND").setType("*/*").putExtra("android.intent.extra.SUBJECT", "Rejected touch report").putExtra("android.intent.extra.STREAM", uriReportRejectedTouch).putExtra("android.intent.extra.TEXT", stringWriter.toString()), "Share rejected touch report").addFlags(268435456), true, true);
    }

    protected QS createDefaultQSFragment() {
        return (QS) FragmentHostManager.get(this.mStatusBarWindow).create(QSFragment.class);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void topAppWindowChanged(int i, boolean z) {
        ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).topAppWindowChanged();
        ColorOSNavigationBarManager.getInstance().topAppWindowChanged(i, z);
    }

    private void setUpPresenter() {
        this.mActivityLaunchAnimator = new ActivityLaunchAnimator(this.mStatusBarWindow, this, this.mNotificationPanel, (NotificationListContainer) this.mStackScroller);
        NotificationRowBinderImpl notificationRowBinderImpl = new NotificationRowBinderImpl(this.mContext, SystemUIFactory.getInstance().provideAllowNotificationLongPress());
        this.mPresenter = new StatusBarNotificationPresenter(this.mContext, this.mNotificationPanel, this.mHeadsUpManager, this.mStatusBarWindow, this.mStackScroller, this.mDozeScrimController, this.mScrimController, this.mActivityLaunchAnimator, this.mStatusBarKeyguardViewManager, this.mNotificationAlertingManager, notificationRowBinderImpl);
        this.mNotificationListController = new NotificationListController(this.mEntryManager, (NotificationListContainer) this.mStackScroller, this.mForegroundServiceController, this.mDeviceProvisionedController);
        this.mAppOpsController.addCallback(APP_OPS, this);
        this.mNotificationShelf.setOnActivatedListener(this.mPresenter);
        this.mRemoteInputManager.getController().addCallback(this.mStatusBarWindowController);
        StatusBarRemoteInputCallback statusBarRemoteInputCallback = (StatusBarRemoteInputCallback) Dependency.get(NotificationRemoteInputManager.Callback.class);
        this.mShadeController = (ShadeController) Dependency.get(ShadeController.class);
        this.mNotificationActivityStarter = new StatusBarNotificationActivityStarter(this.mContext, this.mCommandQueue, this.mAssistManager, this.mNotificationPanel, this.mPresenter, this.mEntryManager, this.mHeadsUpManager, (ActivityStarter) Dependency.get(ActivityStarter.class), this.mActivityLaunchAnimator, this.mBarService, this.mStatusBarStateController, this.mKeyguardManager, this.mDreamManager, this.mRemoteInputManager, statusBarRemoteInputCallback, this.mGroupManager, this.mLockscreenUserManager, this.mShadeController, this.mKeyguardMonitor, this.mNotificationInterruptionStateProvider, this.mMetricsLogger, new LockPatternUtils(this.mContext), (Handler) Dependency.get(Dependency.MAIN_HANDLER), (Handler) Dependency.get(Dependency.BG_HANDLER), this.mActivityIntentHelper, this.mBubbleController);
        this.mGutsManager.setNotificationActivityStarter(this.mNotificationActivityStarter);
        this.mEntryManager.setRowBinder(notificationRowBinderImpl);
        notificationRowBinderImpl.setNotificationClicker(new NotificationClicker(this, (BubbleController) Dependency.get(BubbleController.class), this.mNotificationActivityStarter));
        this.mGroupAlertTransferHelper.bind(this.mEntryManager, this.mGroupManager);
        this.mNotificationListController.bind();
    }

    protected void setUpDisableFlags(int i, int i2) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, "StatusBar", "setUpDisableFlags: \nstate1: " + i + "\nstate2: " + i2);
        this.mCommandQueue.disable(this.mDisplayId, i, i2, false);
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void addAfterKeyguardGoneRunnable(Runnable runnable) {
        this.mStatusBarKeyguardViewManager.addAfterKeyguardGoneRunnable(runnable);
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public boolean isDozing() {
        return this.mDozing;
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void wakeUpIfDozing(long j, View view, String str) {
        if (this.mDozing) {
            ((PowerManager) this.mContext.getSystemService(PowerManager.class)).wakeUp(j, "com.android.systemui:" + str);
            this.mWakeUpComingFromTouch = true;
            view.getLocationInWindow(this.mTmpInt2);
            this.mWakeUpTouchLocation = new PointF((float) (this.mTmpInt2[0] + (view.getWidth() / 2)), (float) (this.mTmpInt2[1] + (view.getHeight() / 2)));
            this.mFalsingManager.onScreenOnFromTouch();
        }
    }

    protected void createNavigationBar(RegisterStatusBarResult registerStatusBarResult) {
        this.mNavigationBarController.createNavigationBars(true, registerStatusBarResult, ColorOSNavigationBarManager.getInstance().getColorNavigationBarController());
    }

    protected View.OnTouchListener getStatusBarWindowTouchListener() {
        return new View.OnTouchListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$gi1Q5LxNZ9QrWtGCyPxIsIRj6Ac
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return this.f$0.lambda$getStatusBarWindowTouchListener$9$StatusBar(view, motionEvent);
            }
        };
    }

    public /* synthetic */ boolean lambda$getStatusBarWindowTouchListener$9$StatusBar(View view, MotionEvent motionEvent) {
        this.mAutoHideController.checkUserAutoHide(motionEvent);
        this.mRemoteInputManager.checkRemoteInputOutside(motionEvent);
        if (motionEvent.getAction() == 0 && this.mExpandedVisible) {
            animateCollapsePanels();
        }
        return this.mStatusBarWindow.onTouchEvent(motionEvent);
    }

    private void inflateShelf() {
        this.mNotificationShelf = (NotificationShelf) LayoutInflater.from(this.mContext).inflate(R.layout.status_bar_notification_shelf, this.mStackScroller, false);
        this.mNotificationShelf.setOnClickListener(this.mGoToLockedShadeListener);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onDensityOrFontScaleChanged() {
        BrightnessMirrorController brightnessMirrorController = this.mBrightnessMirrorController;
        if (brightnessMirrorController != null) {
            brightnessMirrorController.onDensityOrFontScaleChanged();
        }
        ((UserInfoControllerImpl) Dependency.get(UserInfoController.class)).onDensityOrFontScaleChanged();
        ((UserSwitcherController) Dependency.get(UserSwitcherController.class)).onDensityOrFontScaleChanged();
        KeyguardUserSwitcher keyguardUserSwitcher = this.mKeyguardUserSwitcher;
        if (keyguardUserSwitcher != null) {
            keyguardUserSwitcher.onDensityOrFontScaleChanged();
        }
        this.mNotificationIconAreaController.onDensityOrFontScaleChanged(this.mContext);
        this.mHeadsUpManager.onDensityOrFontScaleChanged();
        this.mNotificationShelf.onDensityOrFontScaleChanged();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        StatusBarKeyguardViewManager statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager;
        if (statusBarKeyguardViewManager != null) {
            statusBarKeyguardViewManager.onThemeChanged();
        }
        View view = this.mAmbientIndicationContainer;
        if (view instanceof AutoReinflateContainer) {
            ((AutoReinflateContainer) view).inflateLayout();
        }
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onOverlayChanged() {
        BrightnessMirrorController brightnessMirrorController = this.mBrightnessMirrorController;
        if (brightnessMirrorController != null) {
            brightnessMirrorController.onOverlayChanged();
        }
        this.mNotificationPanel.onThemeChanged();
        onThemeChanged();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        BrightnessMirrorController brightnessMirrorController = this.mBrightnessMirrorController;
        if (brightnessMirrorController != null) {
            brightnessMirrorController.onUiModeChanged();
        }
    }

    protected void createUserSwitcher() {
        this.mKeyguardUserSwitcher = new KeyguardUserSwitcher(this.mContext, (ViewStub) this.mStatusBarWindow.findViewById(R.id.keyguard_user_switcher), (KeyguardStatusBarView) this.mStatusBarWindow.findViewById(R.id.keyguard_header), this.mNotificationPanel);
    }

    protected void inflateStatusBarWindow(Context context) {
        this.mStatusBarWindow = (StatusBarWindowView) this.mInjectionInflater.injectable(LayoutInflater.from(context)).inflate(R.layout.super_status_bar, (ViewGroup) null);
    }

    protected void startKeyguard() {
        Trace.beginSection("StatusBar#startKeyguard");
        KeyguardViewMediator keyguardViewMediator = (KeyguardViewMediator) getComponent(KeyguardViewMediator.class);
        this.mBiometricUnlockController = new BiometricUnlockController(this.mContext, this.mDozeScrimController, keyguardViewMediator, this.mScrimController, this, UnlockMethodCache.getInstance(this.mContext), new Handler(), this.mKeyguardUpdateMonitor, (TunerService) Dependency.get(TunerService.class));
        this.mStatusBarKeyguardViewManager = keyguardViewMediator.registerStatusBar(this, getBouncerContainer(), this.mNotificationPanel, this.mBiometricUnlockController, (ViewGroup) this.mStatusBarWindow.findViewById(R.id.lock_icon_container));
        ColorOSNavigationBarManager.getInstance().setStatusBarKeyguardViewManager(this.mStatusBarKeyguardViewManager);
        KeyguardFaceUnlockHelper.getInstance(this.mContext).setStatusBarKeyguardViewManager(this.mStatusBarKeyguardViewManager);
        this.mKeyguardIndicationController.setStatusBarKeyguardViewManager(this.mStatusBarKeyguardViewManager);
        this.mBiometricUnlockController.setStatusBarKeyguardViewManager(this.mStatusBarKeyguardViewManager);
        this.mRemoteInputManager.getController().addCallback(this.mStatusBarKeyguardViewManager);
        this.mKeyguardViewMediatorCallback = keyguardViewMediator.getViewMediatorCallback();
        this.mLightBarController.setBiometricUnlockController(this.mBiometricUnlockController);
        this.mMediaManager.setBiometricUnlockController(this.mBiometricUnlockController);
        this.mKeyguardUpdateMonitor.setBiometricUnlockController(this.mBiometricUnlockController);
        ((KeyguardDismissUtil) Dependency.get(KeyguardDismissUtil.class)).setDismissHandler(new KeyguardDismissHandler() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$rvCsIQdHonxFrWe7zDPDF5dVrCc
            @Override // com.android.systemui.statusbar.phone.KeyguardDismissHandler
            public final void executeWhenUnlocked(ActivityStarter.OnDismissAction onDismissAction) {
                this.f$0.executeWhenUnlocked(onDismissAction);
            }
        });
        initKeyguardSlideLayout(getStatusBarWindow(), keyguardViewMediator);
        PictorialMediator.getInstance(this.mContext).setViewMediatorCallback(this.mKeyguardViewMediatorCallback);
        Trace.endSection();
    }

    protected View getStatusBarView() {
        return this.mStatusBarView;
    }

    public StatusBarWindowView getStatusBarWindow() {
        return this.mStatusBarWindow;
    }

    protected ViewGroup getBouncerContainer() {
        return this.mStatusBarWindow;
    }

    public int getStatusBarHeight() {
        if (this.mNaturalBarHeight < 0) {
            this.mNaturalBarHeight = this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_status_bar_height);
        }
        return this.mNaturalBarHeight;
    }

    protected boolean toggleSplitScreenMode(int i, int i2) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ColorOSNavigationBarManager.getInstance().toggleSplitScreenMode(-1);
            return true;
        }
        if (this.mRecents == null) {
            return false;
        }
        if (WindowManagerProxy.getInstance().getDockSide() == -1) {
            int navBarPosition = WindowManagerWrapper.getInstance().getNavBarPosition(this.mDisplayId);
            if (navBarPosition == -1) {
                return false;
            }
            return this.mRecents.splitPrimaryTask(navBarPosition != 1 ? 0 : 1, null, i);
        }
        Divider divider = (Divider) getComponent(Divider.class);
        if (divider != null) {
            if (divider.isMinimized() && !divider.isHomeStackResizable()) {
                return false;
            }
            divider.onUndockingTask();
            if (i2 != -1) {
                this.mMetricsLogger.action(i2);
            }
        }
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0040  */
    public void updateQsExpansionEnabled() {
        int i;
        UserSwitcherController userSwitcherController;
        boolean z = true;
        if (this.mDeviceProvisionedController.isDeviceProvisioned() && (this.mUserSetup || (userSwitcherController = this.mUserSwitcherController) == null || !userSwitcherController.isSimpleUserSwitcher())) {
            int i2 = this.mDisabled2;
            if ((i2 & 4) != 0 || (i2 & 1) != 0 || this.mDozing || ONLY_CORE_APPS || (ColorOSFeatureOption.isColorOSQuickSettings() && SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel() && ((i = this.mState) == 0 || i == 2))) {
                z = false;
            }
        } else {
            z = false;
        }
        this.mNotificationPanel.setQsExpansionEnabled(z);
        Log.d("StatusBar", "updateQsExpansionEnabled - QS Expand enabled: " + z);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void addQsTile(ComponentName componentName) {
        QSPanel qSPanel = this.mQSPanel;
        if (qSPanel == null || qSPanel.getHost() == null) {
            return;
        }
        this.mQSPanel.getHost().addTile(componentName);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void remQsTile(ComponentName componentName) {
        QSPanel qSPanel = this.mQSPanel;
        if (qSPanel == null || qSPanel.getHost() == null) {
            return;
        }
        this.mQSPanel.getHost().removeTile(componentName);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void clickTile(ComponentName componentName) {
        this.mQSPanel.clickTile(componentName);
    }

    public boolean areNotificationsHidden() {
        return this.mZenController.areNotificationsHiddenInShade();
    }

    public void requestNotificationUpdate() {
        this.mEntryManager.updateNotifications();
    }

    public void requestFaceAuth() {
        if (this.mUnlockMethodCache.canSkipBouncer()) {
            return;
        }
        this.mKeyguardUpdateMonitor.requestFaceAuth();
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void updateAreThereNotifications() {
        PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
        if (phoneStatusBarView != null) {
            final View viewFindViewById = phoneStatusBarView.findViewById(R.id.notification_lights_out);
            boolean z = hasActiveNotifications() && !areLightsOn();
            if (z != (viewFindViewById.getAlpha() == 1.0f)) {
                if (z) {
                    viewFindViewById.setAlpha(0.0f);
                    viewFindViewById.setVisibility(0);
                }
                viewFindViewById.animate().alpha(z ? 1.0f : 0.0f).setDuration(z ? 750L : 250L).setInterpolator(new AccelerateInterpolator(2.0f)).setListener(z ? null : new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.StatusBar.6
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animator) {
                        viewFindViewById.setVisibility(8);
                    }
                }).start();
            }
        }
        if (FeatureOption.isOppoVersionExp() || FeatureOption.isCtsSupport() || !ColorOSFeatureOption.isColorOSStyle()) {
            this.mMediaManager.findAndUpdateMediaNotifications();
        } else {
            this.mMediaManager.findAndUpdateMediaNotificationsCustom();
        }
    }

    private void updateReportRejectedTouchVisibility() {
        View view = this.mReportRejectedTouch;
        if (view == null) {
            return;
        }
        view.setVisibility((this.mState == 1 && !this.mDozing && this.mFalsingManager.isReportingEnabled()) ? 0 : 4);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void disable(int i, int i2, int i3, boolean z) {
        if (i != this.mDisplayId) {
            return;
        }
        int iAdjustDisableFlags = this.mRemoteInputQuickSettingsDisabler.adjustDisableFlags(i3);
        int i4 = this.mStatusBarWindowState;
        int i5 = this.mDisabled1 ^ i2;
        this.mDisabled1 = i2;
        int i6 = this.mDisabled2 ^ iAdjustDisableFlags;
        this.mDisabled2 = iAdjustDisableFlags;
        StringBuilder sb = new StringBuilder();
        sb.append("disable<");
        int i7 = i2 & 65536;
        sb.append(i7 != 0 ? 'E' : 'e');
        int i8 = 65536 & i5;
        sb.append(i8 != 0 ? '!' : ' ');
        sb.append((i2 & 131072) != 0 ? 'I' : 'i');
        sb.append((131072 & i5) != 0 ? '!' : ' ');
        int i9 = i2 & 262144;
        sb.append(i9 != 0 ? 'A' : 'a');
        int i10 = 262144 & i5;
        sb.append(i10 != 0 ? '!' : ' ');
        sb.append((i2 & 1048576) != 0 ? 'S' : 's');
        sb.append((1048576 & i5) != 0 ? '!' : ' ');
        sb.append((i2 & 4194304) != 0 ? 'B' : 'b');
        sb.append((4194304 & i5) != 0 ? '!' : ' ');
        sb.append((i2 & 2097152) != 0 ? 'H' : 'h');
        sb.append((2097152 & i5) != 0 ? '!' : ' ');
        int i11 = 16777216 & i2;
        sb.append(i11 != 0 ? 'R' : 'r');
        int i12 = 16777216 & i5;
        sb.append(i12 != 0 ? '!' : ' ');
        sb.append((8388608 & i2) != 0 ? 'C' : 'c');
        sb.append((8388608 & i5) != 0 ? '!' : ' ');
        sb.append((33554432 & i2) != 0 ? 'S' : 's');
        sb.append((i5 & 33554432) != 0 ? '!' : ' ');
        sb.append("> disable2<");
        sb.append((iAdjustDisableFlags & 1) != 0 ? 'Q' : 'q');
        int i13 = i6 & 1;
        sb.append(i13 != 0 ? '!' : ' ');
        sb.append((iAdjustDisableFlags & 2) == 0 ? 'i' : 'I');
        sb.append((i6 & 2) != 0 ? '!' : ' ');
        sb.append((iAdjustDisableFlags & 4) != 0 ? 'N' : 'n');
        int i14 = i6 & 4;
        sb.append(i14 != 0 ? '!' : ' ');
        sb.append(Typography.greater);
        Log.d("StatusBar", sb.toString());
        if (i8 != 0 && i7 != 0) {
            animateCollapsePanels();
        }
        if (i12 != 0 && i11 != 0) {
            this.mHandler.removeMessages(1020);
            this.mHandler.sendEmptyMessage(1020);
        }
        if (i10 != 0) {
            this.mNotificationInterruptionStateProvider.setDisableNotificationAlerts(i9 != 0);
        }
        if (i13 != 0) {
            updateQsExpansionEnabled();
        }
        if (i14 != 0) {
            updateQsExpansionEnabled();
            if ((i2 & 4) != 0) {
                animateCollapsePanels();
            }
        }
        PanelPullHelper panelPullHelper = (PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class);
        if (!panelsEnabled() || panelPullHelper == null || panelPullHelper.getPanelEnableCallback() == null) {
            return;
        }
        panelPullHelper.getPanelEnableCallback().notifyEnable();
        panelPullHelper.setPanelEnableCallback(null);
    }

    protected H createHandler() {
        return new H();
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void startActivity(Intent intent, boolean z, boolean z2, int i) {
        startActivityDismissingKeyguard(intent, z, z2, i);
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void startActivity(Intent intent, boolean z) {
        startActivityDismissingKeyguard(intent, false, z);
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void startActivity(Intent intent, boolean z, boolean z2) {
        startActivityDismissingKeyguard(intent, z, z2);
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void startActivity(Intent intent, boolean z, ActivityStarter.Callback callback) {
        startActivityDismissingKeyguard(intent, false, z, false, callback, 0);
    }

    public void setQsExpanded(boolean z) {
        this.mStatusBarWindowController.setQsExpanded(z);
        this.mNotificationPanel.setStatusAccessibilityImportance(z ? 4 : 0);
    }

    public boolean isWakeUpComingFromTouch() {
        return this.mWakeUpComingFromTouch;
    }

    public boolean isFalsingThresholdNeeded() {
        return this.mStatusBarStateController.getState() == 1;
    }

    public void onKeyguardViewManagerStatesUpdated() {
        logStateToEventlog();
    }

    @Override // com.android.systemui.statusbar.phone.UnlockMethodCache.OnUnlockMethodChangedListener
    public void onUnlockMethodStateChanged() {
        updateKeyguardState();
        logStateToEventlog();
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpPinnedModeChanged(boolean z) {
        if (z) {
            this.mStatusBarWindowController.setHeadsUpShowing(true);
            this.mStatusBarWindowController.setForceStatusBarVisible(true);
            if (this.mNotificationPanel.isFullyCollapsed()) {
                this.mNotificationPanel.requestLayout();
                this.mStatusBarWindowController.setForceWindowCollapsed(true);
                this.mNotificationPanel.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$Qj9ts5qNgL9tKpQUFYjsLd9tYDs
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onHeadsUpPinnedModeChanged$10$StatusBar();
                    }
                });
                return;
            }
            return;
        }
        if (!this.mNotificationPanel.isFullyCollapsed() || this.mNotificationPanel.isTracking()) {
            this.mStatusBarWindowController.setHeadsUpShowing(false);
        } else {
            this.mHeadsUpManager.setHeadsUpGoingAway(true);
            this.mNotificationPanel.runAfterAnimationFinished(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$a1PwGueSv8bkjX5GxiVzM2PDffE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onHeadsUpPinnedModeChanged$11$StatusBar();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onHeadsUpPinnedModeChanged$10$StatusBar() {
        this.mStatusBarWindowController.setForceWindowCollapsed(false);
    }

    public /* synthetic */ void lambda$onHeadsUpPinnedModeChanged$11$StatusBar() {
        if (!this.mHeadsUpManager.hasPinnedHeadsUp()) {
            this.mStatusBarWindowController.setHeadsUpShowing(false);
            this.mHeadsUpManager.setHeadsUpGoingAway(false);
        }
        this.mRemoteInputManager.onPanelCollapsed();
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpPinned(NotificationEntry notificationEntry) {
        dismissVolumeDialog();
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpStateChanged(NotificationEntry notificationEntry, boolean z) {
        this.mEntryManager.updateNotifications();
    }

    @Override // com.android.systemui.statusbar.AmbientPulseManager.OnAmbientChangedListener
    public void onAmbientStateChanged(NotificationEntry notificationEntry, boolean z) {
        this.mEntryManager.updateNotifications();
        if (z) {
            this.mDozeServiceHost.fireNotificationPulse();
        } else {
            if (this.mAmbientPulseManager.hasNotifications()) {
                return;
            }
            this.mDozeScrimController.pulseOutNow();
        }
    }

    public boolean isKeyguardCurrentlySecure() {
        return !this.mUnlockMethodCache.canSkipBouncer();
    }

    public void setPanelExpanded(boolean z) {
        this.mPanelExpanded = z;
        updateHideIconsForBouncer(false);
        this.mStatusBarWindowController.setPanelExpanded(z);
        this.mVisualStabilityManager.setPanelExpanded(z);
        if (z && this.mStatusBarStateController.getState() != 1) {
            clearNotificationEffects();
        }
        if (!z) {
            this.mRemoteInputManager.onPanelCollapsed();
        }
        ColorOSNavigationBarManager.getInstance().notifyPanelExpandChanged(z);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            MultiUserContentHelper.setSecureIntValue(this.mContext, PanelPullHelper.SETTINGS_PANEL_BAR_EXPANDABLE, this.mPanelExpanded ? 1 : 0);
        }
    }

    public ViewGroup getNotificationScrollLayout() {
        return this.mStackScroller;
    }

    public boolean isPulsing() {
        return this.mPulsing;
    }

    public boolean hideStatusBarIconsWhenExpanded() {
        return this.mNotificationPanel.hideStatusBarIconsWhenExpanded();
    }

    public void onColorsChanged(ColorExtractor colorExtractor, int i) {
        updateTheme();
    }

    public View getAmbientIndicationContainer() {
        return this.mAmbientIndicationContainer;
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public boolean isOccluded() {
        return this.mIsOccluded;
    }

    public void setOccluded(boolean z) {
        this.mIsOccluded = z;
        this.mScrimController.setKeyguardOccluded(z);
        updateHideIconsForBouncer(false);
    }

    public boolean hideStatusBarIconsForBouncer() {
        return this.mHideIconsForBouncer || this.mWereIconsJustHidden;
    }

    private void updateHideIconsForBouncer(boolean z) {
        boolean z2 = (this.mTopHidesStatusBar && this.mIsOccluded && (this.mStatusBarWindowHidden || this.mBouncerShowing)) || (!this.mPanelExpanded && !this.mIsOccluded && this.mBouncerShowing);
        if (this.mHideIconsForBouncer != z2) {
            this.mHideIconsForBouncer = z2;
            if (!z2 && this.mBouncerWasShowingWhenHidden) {
                this.mWereIconsJustHidden = true;
                this.mHandler.postDelayed(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$_tjqT6RfwAJrgby0kQAoLzFakt4
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$updateHideIconsForBouncer$12$StatusBar();
                    }
                }, 500L);
            } else {
                this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, z);
            }
        }
        if (z2) {
            this.mBouncerWasShowingWhenHidden = this.mBouncerShowing;
        }
    }

    public /* synthetic */ void lambda$updateHideIconsForBouncer$12$StatusBar() {
        this.mWereIconsJustHidden = false;
        this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, true);
    }

    public boolean isHeadsUpShouldBeVisible() {
        return this.mHeadsUpAppearanceController.shouldBeVisible();
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController, com.android.systemui.statusbar.notification.ActivityLaunchAnimator.Callback
    public void onLaunchAnimationCancelled() {
        if (this.mPresenter.isCollapsing()) {
            return;
        }
        onClosingFinished();
    }

    @Override // com.android.systemui.statusbar.notification.ActivityLaunchAnimator.Callback
    public void onExpandAnimationFinished(boolean z) {
        if (!this.mPresenter.isCollapsing()) {
            onClosingFinished();
        }
        if (z) {
            instantCollapseNotificationPanel();
        }
    }

    @Override // com.android.systemui.statusbar.notification.ActivityLaunchAnimator.Callback
    public void onExpandAnimationTimedOut() {
        ActivityLaunchAnimator activityLaunchAnimator;
        if (this.mPresenter.isPresenterFullyCollapsed() && !this.mPresenter.isCollapsing() && (activityLaunchAnimator = this.mActivityLaunchAnimator) != null && !activityLaunchAnimator.isLaunchForActivity()) {
            onClosingFinished();
        } else {
            collapsePanel(true);
        }
    }

    @Override // com.android.systemui.statusbar.notification.ActivityLaunchAnimator.Callback
    public boolean areLaunchAnimationsEnabled() {
        return this.mState == 0;
    }

    public boolean isDeviceInVrMode() {
        return this.mPresenter.isDeviceInVrMode();
    }

    public NotificationPresenter getPresenter() {
        return this.mPresenter;
    }

    protected class H extends Handler {
        protected H() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == StatusBar.MSG_TOGGLE_KEYBOARD_SHORTCUTS_MENU) {
                StatusBar.this.toggleKeyboardShortcuts(message.arg1);
            }
            if (i == StatusBar.MSG_DISMISS_KEYBOARD_SHORTCUTS_MENU) {
                StatusBar.this.dismissKeyboardShortcuts();
                return;
            }
            switch (i) {
                case 1000:
                    StatusBar.this.animateExpandNotificationsPanel();
                    break;
                case 1001:
                    StatusBar.this.animateCollapsePanels();
                    break;
                case 1002:
                    StatusBar.this.animateExpandSettingsPanel((String) message.obj);
                    break;
                case 1003:
                    StatusBar.this.onLaunchTransitionTimeout();
                    break;
            }
        }
    }

    public void maybeEscalateHeadsUp() {
        this.mHeadsUpManager.getAllEntries().forEach(new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$b4jfaxlYnE9QVAGrlIapAKjtXiQ
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                StatusBar.lambda$maybeEscalateHeadsUp$13((NotificationEntry) obj);
            }
        });
        this.mHeadsUpManager.releaseAllImmediately();
    }

    static /* synthetic */ void lambda$maybeEscalateHeadsUp$13(NotificationEntry notificationEntry) {
        Notification notification = notificationEntry.notification.getNotification();
        if (notification.fullScreenIntent != null) {
            try {
                notification.fullScreenIntent.send();
                notificationEntry.notifyFullScreenIntentLaunched();
            } catch (PendingIntent.CanceledException unused) {
            }
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void handleSystemKey(int i) {
        if (this.mCommandQueue.panelsEnabled() && this.mKeyguardMonitor.isDeviceInteractive()) {
            if ((!this.mKeyguardMonitor.isShowing() || this.mKeyguardMonitor.isOccluded()) && this.mUserSetup) {
                if (280 == i) {
                    this.mMetricsLogger.action(493);
                    this.mNotificationPanel.collapse(false, 1.0f);
                    return;
                }
                if (281 == i) {
                    this.mMetricsLogger.action(494);
                    if (this.mNotificationPanel.isFullyCollapsed()) {
                        if (this.mVibrateOnOpening) {
                            this.mVibratorHelper.vibrate(2);
                        }
                        this.mNotificationPanel.expand(true);
                        this.mMetricsLogger.count("panel_open", 1);
                        return;
                    }
                    if (this.mNotificationPanel.isInSettings() || this.mNotificationPanel.isExpanding()) {
                        return;
                    }
                    this.mNotificationPanel.flingSettings(0.0f, 0);
                    this.mMetricsLogger.count("panel_open_qs", 1);
                }
            }
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void showPinningEnterExitToast(boolean z) {
        if (getNavigationBarView() != null) {
            getNavigationBarView().showPinningEnterExitToast(z);
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void showPinningEscapeToast() {
        if (getNavigationBarView() != null) {
            getNavigationBarView().showPinningEscapeToast();
        }
    }

    void makeExpandedVisible(boolean z) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, "StatusBar", "Make expanded visible: expanded force=" + z + ",mExpandedVisible:" + this.mExpandedVisible);
        if (z || (!this.mExpandedVisible && this.mCommandQueue.panelsEnabled())) {
            this.mExpandedVisible = true;
            ColorOSNavigationBarManager.getInstance().setExpandVisible(this.mExpandedVisible);
            this.mStatusBarWindowController.setPanelVisible(true);
            visibilityChanged(true);
            this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, !z);
            setInteracting(1, true);
        }
    }

    public void animateCollapsePanels() {
        animateCollapsePanels(0);
    }

    public void postAnimateCollapsePanels() {
        this.mHandler.post(this.mAnimateCollapsePanels);
    }

    public void postAnimateForceCollapsePanels() {
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$xUmA145Uu72Ug6DMxH2RAtGeu-0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$postAnimateForceCollapsePanels$14$StatusBar();
            }
        });
    }

    public /* synthetic */ void lambda$postAnimateForceCollapsePanels$14$StatusBar() {
        animateCollapsePanels(0, true);
    }

    public void postAnimateOpenPanels() {
        this.mHandler.sendEmptyMessage(1002);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void togglePanel() {
        if (this.mPanelExpanded) {
            animateCollapsePanels();
        } else {
            animateExpandNotificationsPanel();
        }
    }

    public void animateCollapsePanels(int i) {
        animateCollapsePanels(i, false, false, 1.0f);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks, com.android.systemui.statusbar.phone.ShadeController
    public void animateCollapsePanels(int i, boolean z) {
        animateCollapsePanels(i, z, false, 1.0f);
    }

    public void animateCollapsePanels(int i, boolean z, boolean z2) {
        animateCollapsePanels(i, z, z2, 1.0f);
    }

    public void animateCollapsePanels(int i, boolean z, boolean z2, float f) {
        if (!z && this.mState != 0) {
            runPostCollapseRunnables();
            return;
        }
        if ((i & 2) == 0 && !this.mHandler.hasMessages(1020)) {
            this.mHandler.removeMessages(1020);
            this.mHandler.sendEmptyMessage(1020);
        }
        Log.v("StatusBar", "mStatusBarWindow: " + this.mStatusBarWindow + " canPanelBeCollapsed(): " + this.mNotificationPanel.canPanelBeCollapsed());
        if (this.mStatusBarWindow != null && this.mNotificationPanel.canPanelBeCollapsed()) {
            this.mStatusBarWindowController.setStatusBarFocusable(false);
            this.mStatusBarWindow.cancelExpandHelper();
            this.mStatusBarView.collapsePanel(true, z2, f);
            return;
        }
        this.mBubbleController.collapseStack();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runPostCollapseRunnables() {
        ArrayList arrayList = new ArrayList(this.mPostCollapseRunnables);
        this.mPostCollapseRunnables.clear();
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            ((Runnable) arrayList.get(i)).run();
        }
        this.mStatusBarKeyguardViewManager.readyForKeyguardDone();
    }

    public void dispatchNotificationsPanelTouchEvent(MotionEvent motionEvent) {
        if (this.mCommandQueue.panelsEnabled()) {
            this.mNotificationPanel.dispatchTouchEvent(motionEvent);
            int action = motionEvent.getAction();
            if (action == 0) {
                this.mStatusBarWindowController.setNotTouchable(true);
            } else if (action == 1 || action == 3) {
                this.mStatusBarWindowController.setNotTouchable(false);
            }
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void animateExpandNotificationsPanel() {
        if (this.mCommandQueue.panelsEnabled()) {
            this.mNotificationPanel.expandWithoutQs();
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void animateExpandSettingsPanel(String str) {
        if (this.mCommandQueue.panelsEnabled() && this.mUserSetup) {
            if (str != null) {
                this.mQSPanel.openDetails(str);
            }
            this.mNotificationPanel.expandWithQs();
        }
    }

    public void animateCollapseQuickSettings() {
        if (this.mState == 0) {
            this.mStatusBarView.collapsePanel(true, false, 1.0f);
        }
    }

    void makeExpandedInvisible() {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, "StatusBar", "makeExpandedInvisible: mExpandedVisible=" + this.mExpandedVisible + " mStatusBarWindow=" + this.mStatusBarWindow);
        if (!this.mExpandedVisible || this.mStatusBarWindow == null) {
            return;
        }
        this.mStatusBarView.collapsePanel(false, false, 1.0f);
        this.mNotificationPanel.closeQs();
        this.mExpandedVisible = false;
        visibilityChanged(false);
        ColorOSNavigationBarManager.getInstance().setExpandVisible(this.mExpandedVisible);
        this.mStatusBarWindowController.setPanelVisible(false);
        this.mStatusBarWindowController.setForceStatusBarVisible(false);
        this.mGutsManager.closeAndSaveGuts(true, true, true, -1, -1, true);
        runPostCollapseRunnables();
        setInteracting(1, false);
        if (!this.mNotificationActivityStarter.isCollapsingToShowActivityOverLockscreen()) {
            showBouncerIfKeyguard();
        }
        this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, this.mNotificationPanel.hideStatusBarIconsWhenExpanded());
        if (this.mStatusBarKeyguardViewManager.isShowing()) {
            return;
        }
        WindowManagerGlobal.getInstance().trimMemory(20);
    }

    public boolean interceptTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, "StatusBar", "StatusBarEvent--interceptTouchEvent--event: " + motionEvent);
        }
        if (this.mStatusBarWindowState == 0) {
            if ((motionEvent.getAction() == 1 || motionEvent.getAction() == 3) && !this.mExpandedVisible) {
                setInteracting(1, false);
            } else {
                setInteracting(1, true);
            }
        }
        return false;
    }

    public GestureRecorder getGestureRecorder() {
        return this.mGestureRec;
    }

    public BiometricUnlockController getBiometricUnlockController() {
        return this.mBiometricUnlockController;
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void setWindowState(int i, int i2, int i3) {
        if (i != this.mDisplayId) {
            return;
        }
        boolean z = i3 == 0;
        if (this.mStatusBarWindow == null || i2 != 1 || this.mStatusBarWindowState == i3) {
            return;
        }
        this.mStatusBarWindowState = i3;
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            if (i3 == 0) {
                this.mStatusBarView.postDelayed(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$SkMMXE-StHRD8qFZiwSPjIotJcg
                    @Override // java.lang.Runnable
                    public final void run() {
                        ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).updateCircleProgressAnimation(true);
                    }
                }, 150L);
            } else if (1 == i3) {
                ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).updateCircleProgressAnimation(false);
            }
        }
        if (!z && this.mState == 0) {
            this.mStatusBarView.collapsePanel(false, false, 1.0f);
        }
        if (this.mStatusBarView != null) {
            this.mStatusBarWindowHidden = i3 == 2;
            updateHideIconsForBouncer(false);
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void setSystemUiVisibility(int i, int i2, int i3, int i4, int i5, Rect rect, Rect rect2, boolean z) {
        if (i != this.mDisplayId) {
            return;
        }
        int i6 = this.mSystemUiVisibility;
        int i7 = ((~i5) & i6) | (i2 & i5);
        int i8 = i7 ^ i6;
        boolean z2 = false;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, "StatusBar", String.format("setSystemUiVisibility displayId=%d vis=%s mask=%s oldVal=%s newVal=%s diff=%s", Integer.valueOf(i), Integer.toHexString(i2), Integer.toHexString(i5), Integer.toHexString(i6), Integer.toHexString(i7), Integer.toHexString(i8)));
        }
        if (i8 != 0) {
            this.mSystemUiVisibility = i7;
            if ((i8 & 1) != 0) {
                updateAreThereNotifications();
            }
            if ((268435456 & i2) != 0) {
                this.mNoAnimationOnNextBarModeChange = true;
            }
            int iComputeStatusBarMode = computeStatusBarMode(i6, i7);
            z2 = iComputeStatusBarMode != -1;
            if (z2 && iComputeStatusBarMode != this.mStatusBarMode) {
                this.mStatusBarMode = iComputeStatusBarMode;
                checkBarModes();
                this.mAutoHideController.touchAutoHide();
            }
        }
        this.mLightBarController.onSystemUiVisibilityChanged(i3, i4, i5, rect, rect2, z2, this.mStatusBarMode, z);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void showWirelessChargingAnimation(int i) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return;
        }
        if (this.mDozing || this.mKeyguardManager.isKeyguardLocked()) {
            WirelessChargingAnimation.makeWirelessChargingAnimation(this.mContext, null, i, new WirelessChargingAnimation.Callback() { // from class: com.android.systemui.statusbar.phone.StatusBar.7
                @Override // com.android.systemui.charging.WirelessChargingAnimation.Callback
                public void onAnimationStarting() {
                    CrossFadeHelper.fadeOut(StatusBar.this.mNotificationPanel, 1.0f);
                }

                @Override // com.android.systemui.charging.WirelessChargingAnimation.Callback
                public void onAnimationEnded() {
                    CrossFadeHelper.fadeIn(StatusBar.this.mNotificationPanel);
                }
            }, this.mDozing).show();
        } else {
            WirelessChargingAnimation.makeWirelessChargingAnimation(this.mContext, null, i, null, false).show();
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onRecentsAnimationStateChanged(boolean z) {
        setInteracting(2, z);
    }

    protected int computeStatusBarMode(int i, int i2) {
        return computeBarMode(i, i2);
    }

    protected BarTransitions getStatusBarTransitions() {
        return this.mStatusBarView.getBarTransitions();
    }

    protected int computeBarMode(int i, int i2) {
        int iBarMode = barMode(i);
        int iBarMode2 = barMode(i2);
        if (iBarMode == iBarMode2) {
            return -1;
        }
        return iBarMode2;
    }

    void checkBarModes() {
        if (this.mDemoMode) {
            return;
        }
        if (this.mStatusBarView != null) {
            checkBarMode(this.mStatusBarMode, this.mStatusBarWindowState, getStatusBarTransitions());
        }
        this.mNavigationBarController.checkNavBarModes(this.mDisplayId);
        this.mNoAnimationOnNextBarModeChange = false;
    }

    void setQsScrimEnabled(boolean z) {
        this.mNotificationPanel.setQsScrimEnabled(z);
    }

    void checkBarMode(int i, int i2, BarTransitions barTransitions) {
        barTransitions.transitionTo(i, (this.mNoAnimationOnNextBarModeChange || !this.mDeviceInteractive || i2 == 2) ? false : true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishBarAnimations() {
        PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
        if (phoneStatusBarView != null) {
            phoneStatusBarView.getBarTransitions().finishAnimations();
        }
        this.mNavigationBarController.finishBarAnimations(this.mDisplayId);
    }

    public void setInteracting(int i, boolean z) {
        boolean z2 = ((this.mInteractingWindows & i) != 0) != z;
        this.mInteractingWindows = z ? this.mInteractingWindows | i : this.mInteractingWindows & (~i);
        if (this.mInteractingWindows != 0) {
            this.mAutoHideController.suspendAutoHide();
        } else {
            this.mAutoHideController.resumeSuspendedAutoHide();
        }
        if (z2 && z && i == 2) {
            this.mNavigationBarController.touchAutoDim(this.mDisplayId);
            dismissVolumeDialog();
        }
        checkBarModes();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissVolumeDialog() {
        VolumeComponent volumeComponent = this.mVolumeComponent;
        if (volumeComponent != null) {
            volumeComponent.dismissNow();
        }
    }

    public boolean inFullscreenMode() {
        return (this.mSystemUiVisibility & 6) != 0;
    }

    public boolean inImmersiveMode() {
        return (this.mSystemUiVisibility & 6144) != 0;
    }

    private boolean areLightsOn() {
        return (this.mSystemUiVisibility & 1) == 0;
    }

    public static String viewInfo(View view) {
        return "[(" + view.getLeft() + NavigationBarInflaterView.BUTTON_SEPARATOR + view.getTop() + ")(" + view.getRight() + NavigationBarInflaterView.BUTTON_SEPARATOR + view.getBottom() + ") " + view.getWidth() + "x" + view.getHeight() + NavigationBarInflaterView.SIZE_MOD_END;
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        synchronized (this.mQueueLock) {
            printWriter.println("Current Status Bar state:");
            printWriter.println("  mExpandedVisible=" + this.mExpandedVisible);
            printWriter.println("  mDisplayMetrics=" + this.mDisplayMetrics);
            printWriter.println("  mStackScroller: " + viewInfo(this.mStackScroller));
            printWriter.println("  mStackScroller: " + viewInfo(this.mStackScroller) + " scroll " + this.mStackScroller.getScrollX() + NavigationBarInflaterView.BUTTON_SEPARATOR + this.mStackScroller.getScrollY());
        }
        printWriter.print("  mInteractingWindows=");
        printWriter.println(this.mInteractingWindows);
        printWriter.print("  mStatusBarWindowState=");
        printWriter.println(StatusBarManager.windowStateToString(this.mStatusBarWindowState));
        printWriter.print("  mStatusBarMode=");
        printWriter.println(BarTransitions.modeToString(this.mStatusBarMode));
        printWriter.print("  mDozing=");
        printWriter.println(this.mDozing);
        printWriter.print("  mZenMode=");
        printWriter.println(Settings.Global.zenModeToString(Settings.Global.getInt(this.mContext.getContentResolver(), "zen_mode", 0)));
        PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
        if (phoneStatusBarView != null) {
            dumpBarTransitions(printWriter, "mStatusBarView", phoneStatusBarView.getBarTransitions());
        }
        printWriter.println("  StatusBarWindowView: ");
        StatusBarWindowView statusBarWindowView = this.mStatusBarWindow;
        if (statusBarWindowView != null) {
            statusBarWindowView.dump(fileDescriptor, printWriter, strArr);
        }
        printWriter.println("  mMediaManager: ");
        NotificationMediaManager notificationMediaManager = this.mMediaManager;
        if (notificationMediaManager != null) {
            notificationMediaManager.dump(fileDescriptor, printWriter, strArr);
        }
        printWriter.println("  Panels: ");
        if (this.mNotificationPanel != null) {
            printWriter.println("    mNotificationPanel=" + this.mNotificationPanel + " params=" + this.mNotificationPanel.getLayoutParams().debug(""));
            printWriter.print("      ");
            this.mNotificationPanel.dump(fileDescriptor, printWriter, strArr);
        }
        printWriter.println("  mStackScroller: ");
        if (this.mStackScroller instanceof Dumpable) {
            printWriter.print("      ");
            ((Dumpable) this.mStackScroller).dump(fileDescriptor, printWriter, strArr);
        }
        printWriter.println("  Theme:");
        printWriter.println("    dark theme: " + (this.mUiModeManager == null ? PictorialWallpaperInfo.NULL : this.mUiModeManager.getNightMode() + "") + " (auto: 0, yes: 2, no: 1" + NavigationBarInflaterView.KEY_CODE_END);
        printWriter.println("    light wallpaper theme: " + (this.mContext.getThemeResId() == 2131886831));
        DozeLog.dump(printWriter);
        BiometricUnlockController biometricUnlockController = this.mBiometricUnlockController;
        if (biometricUnlockController != null) {
            biometricUnlockController.dump(printWriter);
        }
        KeyguardIndicationController keyguardIndicationController = this.mKeyguardIndicationController;
        if (keyguardIndicationController != null) {
            keyguardIndicationController.dump(fileDescriptor, printWriter, strArr);
        }
        ScrimController scrimController = this.mScrimController;
        if (scrimController != null) {
            scrimController.dump(fileDescriptor, printWriter, strArr);
        }
        StatusBarKeyguardViewManager statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager;
        if (statusBarKeyguardViewManager != null) {
            statusBarKeyguardViewManager.dump(printWriter);
        }
        synchronized (this.mEntryManager.getNotificationData()) {
            this.mEntryManager.getNotificationData().dump(printWriter, "  ");
        }
        HeadsUpManagerPhone headsUpManagerPhone = this.mHeadsUpManager;
        if (headsUpManagerPhone != null) {
            headsUpManagerPhone.dump(fileDescriptor, printWriter, strArr);
        } else {
            printWriter.println("  mHeadsUpManager: null");
        }
        NotificationGroupManager notificationGroupManager = this.mGroupManager;
        if (notificationGroupManager != null) {
            notificationGroupManager.dump(fileDescriptor, printWriter, strArr);
        } else {
            printWriter.println("  mGroupManager: null");
        }
        LightBarController lightBarController = this.mLightBarController;
        if (lightBarController != null) {
            lightBarController.dump(fileDescriptor, printWriter, strArr);
        }
        KeyguardUpdateMonitor keyguardUpdateMonitor = this.mKeyguardUpdateMonitor;
        if (keyguardUpdateMonitor != null) {
            keyguardUpdateMonitor.dump(fileDescriptor, printWriter, strArr);
        }
        ColorOSNavigationBarManager.getInstance().dump(fileDescriptor, printWriter, strArr);
        FalsingManagerFactory.getInstance(this.mContext).dump(printWriter);
        FalsingLog.dump(printWriter);
        printWriter.println("SharedPreferences:");
        for (Map.Entry<String, ?> entry : Prefs.getAll(this.mContext).entrySet()) {
            printWriter.print("  ");
            printWriter.print(entry.getKey());
            printWriter.print("=");
            printWriter.println(entry.getValue());
        }
        if (strArr.length == 3 && "GC".equals(strArr[1]) && "1".equals(strArr[2])) {
            printWriter.println("Call GC!");
            ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).triggerGCImmediate();
        }
    }

    private /* synthetic */ void lambda$dump$16() {
        this.mStatusBarView.getLocationOnScreen(this.mAbsPos);
        Log.d("StatusBar", "mStatusBarView: ----- (" + this.mAbsPos[0] + NavigationBarInflaterView.BUTTON_SEPARATOR + this.mAbsPos[1] + ") " + this.mStatusBarView.getWidth() + "x" + getStatusBarHeight());
        this.mStatusBarView.debug();
    }

    static void dumpBarTransitions(PrintWriter printWriter, String str, BarTransitions barTransitions) {
        printWriter.print("  ");
        printWriter.print(str);
        printWriter.print(".BarTransitions.mMode=");
        printWriter.println(BarTransitions.modeToString(barTransitions.getMode()));
    }

    public void createAndAddWindows(RegisterStatusBarResult registerStatusBarResult) {
        makeStatusBarView(registerStatusBarResult);
        this.mStatusBarWindowController = (StatusBarWindowController) Dependency.get(StatusBarWindowController.class);
        this.mStatusBarWindowController.add(this.mStatusBarWindow, getStatusBarHeight());
    }

    void updateDisplaySize() {
        this.mDisplay.getMetrics(this.mDisplayMetrics);
        this.mDisplay.getSize(this.mCurrentDisplaySize);
    }

    float getDisplayDensity() {
        return this.mDisplayMetrics.density;
    }

    float getDisplayWidth() {
        return this.mDisplayMetrics.widthPixels;
    }

    float getDisplayHeight() {
        return this.mDisplayMetrics.heightPixels;
    }

    int getRotation() {
        return this.mDisplay.getRotation();
    }

    public void startActivityDismissingKeyguard(Intent intent, boolean z, boolean z2, int i) {
        startActivityDismissingKeyguard(intent, z, z2, false, null, i);
    }

    public void startActivityDismissingKeyguard(Intent intent, boolean z, boolean z2) {
        startActivityDismissingKeyguard(intent, z, z2, 0);
    }

    public void startActivityDismissingKeyguard(final Intent intent, boolean z, boolean z2, final boolean z3, final ActivityStarter.Callback callback, final int i) {
        if (!z || this.mDeviceProvisionedController.isDeviceProvisioned()) {
            executeRunnableDismissingKeyguard(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$cYI_U_ShQVlsmm6P5qEeF15rkKQ
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$startActivityDismissingKeyguard$17$StatusBar(intent, i, z3, callback);
                }
            }, new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$GXuArppP3Gxe5JvIROZsOAy5v74
                @Override // java.lang.Runnable
                public final void run() {
                    StatusBar.lambda$startActivityDismissingKeyguard$18(callback);
                }
            }, z2, this.mActivityIntentHelper.wouldLaunchResolverActivity(intent, this.mLockscreenUserManager.getCurrentUserId()), true);
        }
    }

    public /* synthetic */ void lambda$startActivityDismissingKeyguard$17$StatusBar(Intent intent, int i, boolean z, ActivityStarter.Callback callback) {
        int iStartActivityAsUser;
        this.mAssistManager.hideAssist();
        intent.setFlags(335544320);
        intent.addFlags(i);
        ActivityOptions activityOptions = new ActivityOptions(getActivityOptions(null));
        activityOptions.setDisallowEnterPictureInPictureWhileLaunching(z);
        if (intent == KeyguardBottomAreaView.INSECURE_CAMERA_INTENT) {
            activityOptions.setRotationAnimationHint(3);
        }
        if (intent.getAction() == "android.settings.panel.action.VOLUME") {
            activityOptions.setDisallowEnterPictureInPictureWhileLaunching(true);
        }
        try {
            iStartActivityAsUser = ActivityTaskManager.getService().startActivityAsUser((IApplicationThread) null, this.mContext.getBasePackageName(), intent, intent.resolveTypeIfNeeded(this.mContext.getContentResolver()), (IBinder) null, (String) null, 0, 268435456, (ProfilerInfo) null, activityOptions.toBundle(), UserHandle.CURRENT.getIdentifier());
        } catch (RemoteException e) {
            Log.w("StatusBar", "Unable to start activity", e);
            iStartActivityAsUser = -96;
        } catch (Exception e2) {
            Log.w("StatusBar", "start activity error", e2);
            iStartActivityAsUser = -96;
        }
        if (callback != null) {
            callback.onActivityStarted(iStartActivityAsUser);
        }
    }

    static /* synthetic */ void lambda$startActivityDismissingKeyguard$18(ActivityStarter.Callback callback) {
        if (callback != null) {
            callback.onActivityStarted(-96);
        }
    }

    public void readyForKeyguardDone() {
        this.mStatusBarKeyguardViewManager.readyForKeyguardDone();
    }

    public void executeRunnableDismissingKeyguard(final Runnable runnable, Runnable runnable2, final boolean z, boolean z2, final boolean z3) {
        dismissKeyguardThenExecute(new ActivityStarter.OnDismissAction() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$L4kE_3rylr6H_pNi7mB0rm5zMes
            @Override // com.android.systemui.plugins.ActivityStarter.OnDismissAction
            public final boolean onDismiss() {
                return this.f$0.lambda$executeRunnableDismissingKeyguard$19$StatusBar(runnable, z, z3);
            }
        }, runnable2, z2);
    }

    /* JADX WARN: Type inference failed for: r0v2, types: [com.android.systemui.statusbar.phone.StatusBar$8] */
    public /* synthetic */ boolean lambda$executeRunnableDismissingKeyguard$19$StatusBar(final Runnable runnable, boolean z, boolean z2) {
        if (runnable != null) {
            if (this.mStatusBarKeyguardViewManager.isShowing() && this.mStatusBarKeyguardViewManager.isOccluded()) {
                this.mStatusBarKeyguardViewManager.addAfterKeyguardGoneRunnable(runnable);
            } else {
                new AsyncTask<Void, Void, Void>() { // from class: com.android.systemui.statusbar.phone.StatusBar.8
                    /* JADX INFO: Access modifiers changed from: protected */
                    @Override // android.os.AsyncTask
                    public Void doInBackground(Void... voidArr) {
                        runnable.run();
                        return null;
                    }
                }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
            }
        }
        if (z) {
            if (this.mExpandedVisible && !this.mBouncerShowing && this.mState != 1) {
                animateCollapsePanels(2, true, true);
            } else {
                this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$h1YVkfulr3o8W-Bsc2YTikmPmYI
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.runPostCollapseRunnables();
                    }
                });
            }
        } else if (isInLaunchTransition() && this.mNotificationPanel.isLaunchTransitionFinished()) {
            H h = this.mHandler;
            final StatusBarKeyguardViewManager statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager;
            statusBarKeyguardViewManager.getClass();
            h.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$JQMd1r5WuAA5n3kv4yv5u3MFjI8
                @Override // java.lang.Runnable
                public final void run() {
                    statusBarKeyguardViewManager.readyForKeyguardDone();
                }
            });
        }
        return z2;
    }

    public void resetUserExpandedStates() {
        ArrayList<NotificationEntry> activeNotifications = this.mEntryManager.getNotificationData().getActiveNotifications();
        int size = activeNotifications.size();
        for (int i = 0; i < size; i++) {
            activeNotifications.get(i).resetUserExpansion();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executeWhenUnlocked(ActivityStarter.OnDismissAction onDismissAction) {
        if (this.mStatusBarKeyguardViewManager.isShowing()) {
            this.mStatusBarStateController.setLeaveOpenOnKeyguardHide(true);
        }
        dismissKeyguardThenExecute(onDismissAction, null, false);
    }

    protected void dismissKeyguardThenExecute(ActivityStarter.OnDismissAction onDismissAction, boolean z) {
        dismissKeyguardThenExecute(onDismissAction, null, z);
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void dismissKeyguardThenExecute(ActivityStarter.OnDismissAction onDismissAction, Runnable runnable, boolean z) {
        if (this.mWakefulnessLifecycle.getWakefulness() == 0 && this.mUnlockMethodCache.canSkipBouncer() && !this.mStatusBarStateController.leaveOpenOnKeyguardHide() && isPulsing()) {
            this.mBiometricUnlockController.startWakeAndUnlock(2);
        }
        if (this.mStatusBarKeyguardViewManager.isShowing()) {
            this.mStatusBarKeyguardViewManager.dismissWithAction(onDismissAction, runnable, z);
        } else {
            onDismissAction.onDismiss();
        }
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onConfigChanged(Configuration configuration) {
        int flipFont;
        updateResources();
        updateDisplaySize();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).onConfigChanged(configuration);
            NotificationCenterManager.getInstance().onConfigChanged(configuration);
        }
        this.mViewHierarchyManager.updateRowStates();
        this.mScreenPinningRequest.onConfigurationChanged();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ColorOSNavigationBarManager.getInstance().onConfigurationChanged();
        }
        if (configuration == null || (flipFont = ConfigurationNative.getFlipFont(configuration)) == this.mLastFlipFont) {
            return;
        }
        this.mLastFlipFont = flipFont;
        ((StatusBarNotificationPresenter) this.mPresenter).updateNotificationsOnFlipFontChanged();
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void setLockscreenUser(int i) {
        this.mLockscreenWallpaper.setCurrentUser(i);
        this.mScrimController.setCurrentUser(i);
        this.mWallpaperChangedReceiver.onReceive(this.mContext, null);
    }

    void updateResources() {
        QSPanel qSPanel = this.mQSPanel;
        if (qSPanel != null) {
            qSPanel.updateResources();
        }
        loadDimens();
        PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
        if (phoneStatusBarView != null) {
            phoneStatusBarView.updateResources();
        }
        NotificationPanelView notificationPanelView = this.mNotificationPanel;
        if (notificationPanelView != null) {
            notificationPanelView.updateResources();
        }
        BrightnessMirrorController brightnessMirrorController = this.mBrightnessMirrorController;
        if (brightnessMirrorController != null) {
            brightnessMirrorController.updateResources();
        }
    }

    protected void loadDimens() {
        int i;
        Resources resources = this.mContext.getResources();
        int i2 = this.mNaturalBarHeight;
        this.mNaturalBarHeight = resources.getDimensionPixelSize(ResourceUtil.android_dimen_status_bar_height);
        Log.d("StatusBar", "loadDimens: mNaturalBarHeight = " + this.mNaturalBarHeight);
        StatusBarWindowController statusBarWindowController = this.mStatusBarWindowController;
        if (statusBarWindowController == null || (i = this.mNaturalBarHeight) == i2) {
            return;
        }
        statusBarWindowController.setBarHeight(i);
    }

    protected void handleVisibleToUserChanged(boolean z) {
        if (z) {
            handleVisibleToUserChangedImpl(z);
            this.mNotificationLogger.startNotificationLogging();
        } else {
            this.mNotificationLogger.stopNotificationLogging();
            handleVisibleToUserChangedImpl(z);
        }
    }

    void handlePeekToExpandTransistion() {
        try {
            this.mBarService.onPanelRevealed(false, this.mEntryManager.getNotificationData().getActiveNotifications().size());
        } catch (RemoteException unused) {
        }
    }

    private void handleVisibleToUserChangedImpl(boolean z) {
        int i;
        if (z) {
            boolean zHasPinnedHeadsUp = this.mHeadsUpManager.hasPinnedHeadsUp();
            final boolean z2 = !this.mPresenter.isPresenterFullyCollapsed() && ((i = this.mState) == 0 || i == 2);
            final int size = (zHasPinnedHeadsUp && this.mPresenter.isPresenterFullyCollapsed()) ? 1 : this.mEntryManager.getNotificationData().getActiveNotifications().size();
            this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$HmJQbKES5h2Nfz54WrIvhU_YRh4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleVisibleToUserChangedImpl$20$StatusBar(z2, size);
                }
            });
            return;
        }
        this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$c9qjiwrIU9RXDCI3JWlVp8xvdoU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleVisibleToUserChangedImpl$21$StatusBar();
            }
        });
    }

    public /* synthetic */ void lambda$handleVisibleToUserChangedImpl$20$StatusBar(boolean z, int i) {
        try {
            this.mBarService.onPanelRevealed(z, i);
        } catch (RemoteException unused) {
        }
    }

    public /* synthetic */ void lambda$handleVisibleToUserChangedImpl$21$StatusBar() {
        try {
            this.mBarService.onPanelHidden();
        } catch (RemoteException unused) {
        }
    }

    private void logStateToEventlog() {
        boolean zIsShowing = this.mStatusBarKeyguardViewManager.isShowing();
        boolean zIsOccluded = this.mStatusBarKeyguardViewManager.isOccluded();
        boolean zIsBouncerShowing = this.mStatusBarKeyguardViewManager.isBouncerShowing();
        boolean zIsMethodSecure = this.mUnlockMethodCache.isMethodSecure();
        int loggingFingerprint = getLoggingFingerprint(this.mState, zIsShowing, zIsOccluded, zIsBouncerShowing, zIsMethodSecure, this.mUnlockMethodCache.canSkipBouncer());
        if (loggingFingerprint != this.mLastLoggedStateFingerprint) {
            if (this.mStatusBarStateLog == null) {
                this.mStatusBarStateLog = new LogMaker(0);
            }
            this.mMetricsLogger.write(this.mStatusBarStateLog.setCategory(zIsBouncerShowing ? 197 : OnScreenFingerprintControl.ON_SCREEN_FINGERPRINT_PRESSED_ICON_SIZE_GOODIX).setType(zIsShowing ? 1 : 2).setSubtype(zIsMethodSecure ? 1 : 0));
            this.mLastLoggedStateFingerprint = loggingFingerprint;
        }
    }

    void postStartTracing() {
        this.mHandler.postDelayed(this.mStartTracing, 3000L);
    }

    void vibrate() {
        ((Vibrator) this.mContext.getSystemService("vibrator")).vibrate(250L, VIBRATION_ATTRIBUTES);
    }

    public /* synthetic */ void lambda$new$22$StatusBar() {
        Debug.stopMethodTracing();
        Log.d("StatusBar", "stopTracing");
        vibrate();
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void postQSRunnableDismissingKeyguard(final Runnable runnable) {
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$GjkAle6Yh2ihV-21EScdNFN2cPY
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$postQSRunnableDismissingKeyguard$24$StatusBar(runnable);
            }
        });
    }

    public /* synthetic */ void lambda$postQSRunnableDismissingKeyguard$24$StatusBar(final Runnable runnable) {
        this.mStatusBarStateController.setLeaveOpenOnKeyguardHide(true);
        executeRunnableDismissingKeyguard(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$UWngNjLLIVSGaCHyV4AAlwZzCYU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$23$StatusBar(runnable);
            }
        }, null, false, false, false);
    }

    public /* synthetic */ void lambda$null$23$StatusBar(Runnable runnable) {
        this.mHandler.post(runnable);
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void postStartActivityDismissingKeyguard(final PendingIntent pendingIntent) {
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$Ca0j1OxP0PIbbWLJ9seRzJaosY4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$postStartActivityDismissingKeyguard$25$StatusBar(pendingIntent);
            }
        });
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void postStartActivityDismissingKeyguard(final Intent intent, int i) {
        this.mHandler.postDelayed(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$CSd9n4rtnrfFyOdT2eTFRNUO5xM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$postStartActivityDismissingKeyguard$26$StatusBar(intent);
            }
        }, i);
    }

    public /* synthetic */ void lambda$postStartActivityDismissingKeyguard$26$StatusBar(Intent intent) {
        handleStartActivityDismissingKeyguard(intent, true);
    }

    private void handleStartActivityDismissingKeyguard(Intent intent, boolean z) {
        startActivityDismissingKeyguard(intent, z, true);
    }

    @Override // com.android.systemui.DemoMode
    public void dispatchDemoCommand(String str, Bundle bundle) {
        VolumeComponent volumeComponent;
        int i = 0;
        if (!this.mDemoModeAllowed) {
            this.mDemoModeAllowed = Settings.Global.getInt(this.mContext.getContentResolver(), DemoMode.DEMO_MODE_ALLOWED, 0) != 0;
        }
        if (this.mDemoModeAllowed) {
            if (str.equals(DemoMode.COMMAND_ENTER)) {
                this.mDemoMode = true;
            } else if (str.equals(DemoMode.COMMAND_EXIT)) {
                this.mDemoMode = false;
                checkBarModes();
            } else if (!this.mDemoMode) {
                dispatchDemoCommand(DemoMode.COMMAND_ENTER, new Bundle());
            }
            boolean z = str.equals(DemoMode.COMMAND_ENTER) || str.equals(DemoMode.COMMAND_EXIT);
            if ((z || str.equals("volume")) && (volumeComponent = this.mVolumeComponent) != null) {
                volumeComponent.dispatchDemoCommand(str, bundle);
            }
            if (z || str.equals(DemoMode.COMMAND_CLOCK)) {
                dispatchDemoCommandToView(str, bundle, R.id.clock);
            }
            if (z || str.equals(DemoMode.COMMAND_BATTERY)) {
                this.mBatteryController.dispatchDemoCommand(str, bundle);
            }
            if (z || str.equals("status")) {
                ((StatusBarIconControllerImpl) this.mIconController).dispatchDemoCommand(str, bundle);
            }
            if (this.mNetworkController != null && (z || str.equals(DemoMode.COMMAND_NETWORK))) {
                this.mNetworkController.dispatchDemoCommand(str, bundle);
            }
            if (z || str.equals(DemoMode.COMMAND_NOTIFICATIONS)) {
                PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
                View viewFindViewById = phoneStatusBarView == null ? null : phoneStatusBarView.findViewById(R.id.notification_icon_area);
                if (viewFindViewById != null) {
                    viewFindViewById.setVisibility((this.mDemoMode && "false".equals(bundle.getString("visible"))) ? 4 : 0);
                }
            }
            if (str.equals(DemoMode.COMMAND_BARS)) {
                String string = bundle.getString("mode");
                if (!"opaque".equals(string)) {
                    if ("translucent".equals(string)) {
                        i = 2;
                    } else if ("semi-transparent".equals(string)) {
                        i = 1;
                    } else if ("transparent".equals(string)) {
                        i = 4;
                    } else {
                        i = "warning".equals(string) ? 5 : -1;
                    }
                }
                if (i != -1) {
                    PhoneStatusBarView phoneStatusBarView2 = this.mStatusBarView;
                    if (phoneStatusBarView2 != null) {
                        phoneStatusBarView2.getBarTransitions().transitionTo(i, true);
                    }
                    this.mNavigationBarController.transitionTo(this.mDisplayId, i, true);
                }
            }
            if (z || str.equals(DemoMode.COMMAND_OPERATOR)) {
                dispatchDemoCommandToView(str, bundle, R.id.operator_name);
            }
        }
    }

    private void dispatchDemoCommandToView(String str, Bundle bundle, int i) {
        PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
        if (phoneStatusBarView == null) {
            return;
        }
        KeyEvent.Callback callbackFindViewById = phoneStatusBarView.findViewById(i);
        if (callbackFindViewById instanceof DemoMode) {
            ((DemoMode) callbackFindViewById).dispatchDemoCommand(str, bundle);
        }
    }

    public void showKeyguard() {
        this.mStatusBarStateController.setKeyguardRequested(true);
        this.mStatusBarStateController.setLeaveOpenOnKeyguardHide(false);
        this.mPendingRemoteInputView = null;
        updateIsKeyguard();
        this.mAssistManager.onLockscreenShown();
    }

    public boolean hideKeyguard() {
        this.mStatusBarStateController.setKeyguardRequested(false);
        return updateIsKeyguard();
    }

    public boolean isFullScreenUserSwitcherState() {
        return this.mState == 3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateIsKeyguard() {
        boolean z = this.mBiometricUnlockController.getMode() == 1;
        boolean z2 = this.mDozingRequested && (!this.mDeviceInteractive || (isGoingToSleep() && (isScreenFullyOff() || this.mIsKeyguard)));
        boolean z3 = (this.mStatusBarStateController.isKeyguardRequested() || z2) && !z;
        if (z2) {
            updatePanelExpansionForKeyguard();
        }
        if (z3) {
            if (!isGoingToSleep() || this.mScreenLifecycle.getScreenState() != 3) {
                showKeyguardImpl();
            }
            return false;
        }
        return hideKeyguardImpl();
    }

    public void showKeyguardImpl() {
        this.mIsKeyguard = true;
        if (this.mKeyguardMonitor.isLaunchTransitionFadingAway()) {
            this.mNotificationPanel.animate().cancel();
            onLaunchTransitionFadingEnded();
        }
        this.mHandler.removeMessages(1003);
        UserSwitcherController userSwitcherController = this.mUserSwitcherController;
        if (userSwitcherController != null && userSwitcherController.useFullscreenUserSwitcher()) {
            this.mStatusBarStateController.setState(3);
        } else if (!this.mPulseExpansionHandler.getIsWakingToShadeLocked()) {
            this.mStatusBarStateController.setState(1);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mNotificationPanel.setQsExpandImmediate(false);
                this.mNotificationPanel.setStackScrollerShouldShowShelfOnly(false);
                this.mNotificationPanel.closeQs();
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                updateScrimController();
            }
        }
        updatePanelExpansionForKeyguard();
        NotificationEntry notificationEntry = this.mDraggedDownEntry;
        if (notificationEntry != null) {
            notificationEntry.setUserLocked(false);
            this.mDraggedDownEntry.notifyHeightChanged(false);
            this.mDraggedDownEntry = null;
        }
    }

    private void updatePanelExpansionForKeyguard() {
        if (this.mState == 1 && this.mBiometricUnlockController.getMode() != 1 && !this.mBouncerShowing) {
            PanelPullHelper panelPullHelper = (PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class);
            boolean z = panelPullHelper != null && ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).getHomePressed();
            instantExpandNotificationsPanel();
            if (z && !panelPullHelper.getHomePressed() && this.mNotificationPanel.isQsExpanded()) {
                this.mNotificationPanel.setExpandedFraction(0.0f);
                return;
            }
            return;
        }
        if (this.mState == 3) {
            instantCollapseNotificationPanel();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLaunchTransitionFadingEnded() {
        this.mNotificationPanel.setAlpha(1.0f);
        this.mNotificationPanel.onAffordanceLaunchEnded();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mNotificationPanel.resetViews(false);
        }
        releaseGestureWakeLock();
        runLaunchTransitionEndRunnable();
        this.mKeyguardMonitor.setLaunchTransitionFadingAway(false);
        this.mPresenter.updateMediaMetaData(true, true);
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void addPostCollapseAction(Runnable runnable) {
        this.mPostCollapseRunnables.add(runnable);
    }

    public boolean isInLaunchTransition() {
        return this.mNotificationPanel.isLaunchTransitionRunning() || this.mNotificationPanel.isLaunchTransitionFinished();
    }

    public void fadeKeyguardAfterLaunchTransition(final Runnable runnable, Runnable runnable2) {
        this.mHandler.removeMessages(1003);
        this.mLaunchTransitionEndRunnable = runnable2;
        final boolean zUnlockWithoutTransition = KeyguardFakeAppLayer.getInstance(this.mContext).unlockWithoutTransition();
        Runnable runnable3 = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$hjKCQSXgeSg1sOq_v0VREJt0Ldw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$fadeKeyguardAfterLaunchTransition$27$StatusBar(runnable, zUnlockWithoutTransition);
            }
        };
        if (this.mNotificationPanel.isLaunchTransitionRunning() && !zUnlockWithoutTransition) {
            this.mNotificationPanel.setLaunchTransitionEndRunnable(runnable3);
        } else {
            runnable3.run();
        }
    }

    public /* synthetic */ void lambda$fadeKeyguardAfterLaunchTransition$27$StatusBar(Runnable runnable, boolean z) {
        this.mKeyguardMonitor.setLaunchTransitionFadingAway(true);
        if (runnable != null) {
            runnable.run();
        }
        updateScrimController();
        this.mPresenter.updateMediaMetaData(false, true);
        this.mNotificationPanel.setAlpha(1.0f);
        this.mNotificationPanel.animate().alpha(0.0f).setStartDelay(z ? 0L : 100L).setDuration(z ? 0L : 300L).withLayer().withEndAction(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$GDSEpzokV1v2-uNGuP8V5K9Jrjw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.onLaunchTransitionFadingEnded();
            }
        });
        this.mCommandQueue.appTransitionStarting(this.mDisplayId, SystemClock.uptimeMillis(), 120L, true);
    }

    public void fadeKeyguardWhilePulsing() {
        this.mNotificationPanel.animate().alpha(0.0f).setStartDelay(0L).setDuration(96L).setInterpolator(Interpolators.ALPHA_OUT).withEndAction(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$KlfqlCeP0_t3Ji18QuG8__kx4ws
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$fadeKeyguardWhilePulsing$28$StatusBar();
            }
        }).start();
    }

    public /* synthetic */ void lambda$fadeKeyguardWhilePulsing$28$StatusBar() {
        hideKeyguard();
        this.mStatusBarKeyguardViewManager.onKeyguardFadedAway();
    }

    public void animateKeyguardUnoccluding() {
        this.mNotificationPanel.setExpandedFraction(0.0f);
        animateExpandNotificationsPanel();
    }

    public void startLaunchTransitionTimeout() {
        this.mHandler.sendEmptyMessageDelayed(1003, LAUNCH_TRANSITION_TIMEOUT_MS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLaunchTransitionTimeout() {
        Log.w("StatusBar", "Launch transition: Timeout!");
        this.mNotificationPanel.onAffordanceLaunchEnded();
        releaseGestureWakeLock();
        this.mNotificationPanel.resetViews(false);
    }

    public void removeLaunchTransitionTimeout() {
        if (this.mHandler.hasMessages(1003)) {
            this.mHandler.removeMessages(1003);
            onLaunchTransitionTimeout();
        }
    }

    private void runLaunchTransitionEndRunnable() {
        Runnable runnable = this.mLaunchTransitionEndRunnable;
        if (runnable != null) {
            this.mLaunchTransitionEndRunnable = null;
            runnable.run();
        }
    }

    public boolean hideKeyguardImpl() {
        StatusBarKeyguardViewManager statusBarKeyguardViewManager;
        this.mIsKeyguard = false;
        Trace.beginSection("StatusBar#hideKeyguard");
        boolean zLeaveOpenOnKeyguardHide = this.mStatusBarStateController.leaveOpenOnKeyguardHide();
        if (!this.mStatusBarStateController.setState(0)) {
            this.mLockscreenUserManager.updatePublicMode();
        }
        if (this.mStatusBarStateController.leaveOpenOnKeyguardHide()) {
            if (!this.mStatusBarStateController.isKeyguardRequested()) {
                this.mStatusBarStateController.setLeaveOpenOnKeyguardHide(false);
            }
            long jCalculateGoingToFullShadeDelay = this.mKeyguardMonitor.calculateGoingToFullShadeDelay();
            this.mNotificationPanel.animateToFullShade(jCalculateGoingToFullShadeDelay);
            NotificationEntry notificationEntry = this.mDraggedDownEntry;
            if (notificationEntry != null) {
                notificationEntry.setUserLocked(false);
                this.mDraggedDownEntry = null;
            }
            this.mNavigationBarController.disableAnimationsDuringHide(this.mDisplayId, jCalculateGoingToFullShadeDelay);
        } else if (!this.mNotificationPanel.isCollapsing()) {
            instantCollapseNotificationPanel();
        }
        QSPanel qSPanel = this.mQSPanel;
        if (qSPanel != null) {
            qSPanel.refreshAllTiles();
        }
        this.mHandler.removeMessages(1003);
        releaseGestureWakeLock();
        this.mNotificationPanel.onAffordanceLaunchEnded();
        this.mNotificationPanel.animate().cancel();
        if (isInLaunchTransition() && (statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager) != null) {
            statusBarKeyguardViewManager.updateOcclude();
        }
        this.mNotificationPanel.setAlpha(1.0f);
        updateScrimController();
        Trace.endSection();
        return zLeaveOpenOnKeyguardHide;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseGestureWakeLock() {
        if (this.mGestureWakeLock.isHeld()) {
            this.mGestureWakeLock.release();
        }
    }

    public void keyguardGoingAway() {
        this.mKeyguardMonitor.notifyKeyguardGoingAway(true);
        this.mCommandQueue.appTransitionPending(this.mDisplayId, true);
    }

    public void setKeyguardFadingAway(long j, long j2, long j3) {
        this.mCommandQueue.appTransitionStarting(this.mDisplayId, (j + j3) - 120, 120L, true);
        this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, j3 > 0);
        this.mCommandQueue.appTransitionStarting(this.mDisplayId, j - 120, 120L, true);
        this.mKeyguardMonitor.notifyKeyguardFadingAway(j2, j3);
    }

    public void finishKeyguardFadingAway() {
        this.mKeyguardMonitor.notifyKeyguardDoneFading();
        this.mScrimController.setExpansionAffectsAlpha(true);
    }

    protected void updateTheme() {
        boolean zSupportsDarkText = this.mColorExtractor.getNeutralColors().supportsDarkText();
        int i = zSupportsDarkText ? R.style.Theme_SystemUI_Light : R.style.Theme_SystemUI;
        if (this.mContext.getThemeResId() != i) {
            ShadowController.updateTextShadowColor(zSupportsDarkText);
            this.mContext.setTheme(i);
            ((ConfigurationController) Dependency.get(ConfigurationController.class)).notifyThemeChanged();
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void updateDozingState() {
        Trace.traceCounter(PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM, "dozing", this.mDozing ? 1 : 0);
        Trace.beginSection("StatusBar#updateDozingState");
        boolean zIsGoingToSleepVisibleNotOccluded = this.mStatusBarKeyguardViewManager.isGoingToSleepVisibleNotOccluded();
        boolean z = false;
        byte b = this.mBiometricUnlockController.getMode() == 1;
        if ((!this.mDozing && this.mDozeServiceHost.shouldAnimateWakeup() && b == false) || (this.mDozing && this.mDozeServiceHost.shouldAnimateScreenOff() && zIsGoingToSleepVisibleNotOccluded)) {
            z = true;
        }
        this.mNotificationPanel.setDozing(this.mDozing, z, this.mWakeUpTouchLocation);
        updateQsExpansionEnabled();
        Trace.endSection();
    }

    public void userActivity() {
        if (this.mState == 1) {
            this.mKeyguardViewMediatorCallback.userActivity();
        }
    }

    public boolean interceptMediaKey(KeyEvent keyEvent) {
        return this.mState == 1 && this.mStatusBarKeyguardViewManager.interceptMediaKey(keyEvent);
    }

    protected boolean shouldUnlockOnMenuPressed() {
        return this.mDeviceInteractive && this.mState != 0 && this.mStatusBarKeyguardViewManager.shouldDismissOnMenuPressed();
    }

    public boolean onMenuPressed() {
        if (!shouldUnlockOnMenuPressed()) {
            return false;
        }
        animateCollapsePanels(2, true);
        return true;
    }

    public void endAffordanceLaunch() {
        releaseGestureWakeLock();
        this.mNotificationPanel.onAffordanceLaunchEnded();
    }

    public boolean onBackPressed() {
        boolean z = this.mScrimController.getState() == ScrimState.BOUNCER_SCRIMMED;
        if (this.mStatusBarKeyguardViewManager.onBackPressed(z)) {
            if (!z) {
                this.mNotificationPanel.expandWithoutQs();
            }
            return true;
        }
        if (this.mNotificationPanel.isQsExpanded()) {
            if (this.mNotificationPanel.isQsDetailShowing()) {
                this.mNotificationPanel.closeQsDetail();
            } else {
                this.mNotificationPanel.animateCloseQs(false);
            }
            return true;
        }
        int i = this.mState;
        if (i != 1 && i != 2) {
            if (this.mNotificationPanel.canPanelBeCollapsed()) {
                animateCollapsePanels();
            } else {
                this.mBubbleController.performBackPressIfNeeded();
            }
            return true;
        }
        KeyguardUserSwitcher keyguardUserSwitcher = this.mKeyguardUserSwitcher;
        return keyguardUserSwitcher != null && keyguardUserSwitcher.hideIfNotSimple(true);
    }

    public boolean onSpacePressed() {
        if (!this.mDeviceInteractive || this.mState == 0) {
            return false;
        }
        animateCollapsePanels(2, true);
        return true;
    }

    private void showBouncerIfKeyguard() {
        int i = this.mState;
        if ((i == 1 || i == 2) && !this.mKeyguardViewMediator.isHiding()) {
            showBouncer(true);
        }
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void showBouncer(boolean z) {
        this.mStatusBarKeyguardViewManager.showBouncer(z);
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void instantExpandNotificationsPanel() {
        makeExpandedVisible(true);
        this.mNotificationPanel.expand(false);
        this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, false);
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public boolean closeShadeIfOpen() {
        if (!this.mNotificationPanel.isFullyCollapsed()) {
            this.mCommandQueue.animateCollapsePanels(2, true);
            visibilityChanged(false);
            this.mAssistManager.hideAssist();
        }
        return false;
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void postOnShadeExpanded(final Runnable runnable) {
        this.mNotificationPanel.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.android.systemui.statusbar.phone.StatusBar.12
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                if (StatusBar.this.getStatusBarWindow().getHeight() != StatusBar.this.getStatusBarHeight()) {
                    StatusBar.this.mNotificationPanel.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    StatusBar.this.mNotificationPanel.post(runnable);
                }
            }
        });
    }

    private void instantCollapseNotificationPanel() {
        this.mNotificationPanel.instantCollapse();
        runPostCollapseRunnables();
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStatePreChange(int i, int i2) {
        if (this.mVisible && (i2 == 2 || ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).goingToFullShade())) {
            clearNotificationEffects();
        }
        if (i2 == 1) {
            this.mRemoteInputManager.onPanelCollapsed();
            maybeEscalateHeadsUp();
        }
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStateChanged(int i) {
        int i2 = this.mState;
        this.mState = i;
        updateReportRejectedTouchVisibility();
        updateDozing();
        updateTheme();
        if (ColorOSFeatureOption.isColorOSStyle() && i2 != this.mState) {
            ((KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class)).updateLastGoKeyguardTime();
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            StatusBarStateHelper.setBarState(this.mState);
        }
        this.mNavigationBarController.touchAutoDim(this.mDisplayId);
        Trace.beginSection("StatusBar#updateKeyguardState");
        if (this.mState == 1) {
            this.mKeyguardIndicationController.setVisible(true);
            KeyguardUserSwitcher keyguardUserSwitcher = this.mKeyguardUserSwitcher;
            if (keyguardUserSwitcher != null) {
                keyguardUserSwitcher.setKeyguard(true, this.mStatusBarStateController.fromShadeLocked());
            }
            PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
            if (phoneStatusBarView != null) {
                phoneStatusBarView.removePendingHideExpandedRunnables();
            }
            View view = this.mAmbientIndicationContainer;
            if (view != null) {
                view.setVisibility(0);
            }
        } else {
            this.mKeyguardIndicationController.setVisible(false);
            KeyguardUserSwitcher keyguardUserSwitcher2 = this.mKeyguardUserSwitcher;
            if (keyguardUserSwitcher2 != null) {
                keyguardUserSwitcher2.setKeyguard(false, this.mStatusBarStateController.goingToFullShade() || this.mState == 2 || this.mStatusBarStateController.fromShadeLocked());
            }
            View view2 = this.mAmbientIndicationContainer;
            if (view2 != null) {
                view2.setVisibility(4);
            }
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mNotificationPanel.hideNotificationIndication();
            }
        }
        updateDozingState();
        checkBarModes();
        updateScrimController();
        this.mPresenter.updateMediaMetaData(false, this.mState != 1);
        updateKeyguardState();
        Trace.endSection();
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozingChanged(boolean z) {
        Trace.beginSection("StatusBar#updateDozing");
        this.mDozing = z;
        this.mNotificationPanel.resetViews(this.mDozingRequested && DozeParameters.getInstance(this.mContext).shouldControlScreenOff());
        updateQsExpansionEnabled();
        this.mKeyguardViewMediator.setAodShowing(this.mDozing);
        this.mEntryManager.updateNotifications();
        updateDozingState();
        updateScrimController();
        updateReportRejectedTouchVisibility();
        Trace.endSection();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDozing() {
        boolean z = (this.mDozingRequested && this.mState == 1) || this.mBiometricUnlockController.getMode() == 2;
        if (this.mBiometricUnlockController.getMode() == 1) {
            z = false;
        }
        this.mStatusBarStateController.setIsDozing(z);
    }

    private void updateKeyguardState() {
        this.mKeyguardMonitor.notifyKeyguardState(this.mStatusBarKeyguardViewManager.isShowing(), this.mUnlockMethodCache.isMethodSecure(), this.mStatusBarKeyguardViewManager.isOccluded());
        if (!ColorOSFeatureOption.isColorOSStyle() || this.mState == 1) {
            return;
        }
        this.mNotificationPanel.hideNotificationIndication();
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void onActivationReset() {
        this.mKeyguardIndicationController.hideTransientIndication();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mNotificationPanel.hideNotificationIndication();
        }
    }

    public void onTrackingStarted() {
        runPostCollapseRunnables();
    }

    public void onClosingFinished() {
        runPostCollapseRunnables();
        if (this.mPresenter.isPresenterFullyCollapsed()) {
            return;
        }
        this.mStatusBarWindowController.setStatusBarFocusable(true);
    }

    public void onUnlockHintStarted() {
        this.mFalsingManager.onUnlockHintStarted();
        this.mKeyguardIndicationController.showTransientIndication(R.string.keyguard_unlock);
    }

    public void onHintFinished() {
        this.mKeyguardIndicationController.hideTransientIndicationDelayed(1200L);
    }

    public void onCameraHintStarted() {
        this.mFalsingManager.onCameraHintStarted();
        this.mKeyguardIndicationController.showTransientIndication(R.string.camera_hint);
    }

    public void onVoiceAssistHintStarted() {
        this.mFalsingManager.onLeftAffordanceHintStarted();
        this.mKeyguardIndicationController.showTransientIndication(R.string.voice_hint);
    }

    public void onPhoneHintStarted() {
        this.mFalsingManager.onLeftAffordanceHintStarted();
        this.mKeyguardIndicationController.showTransientIndication(R.string.phone_hint);
    }

    public void onTrackingStopped(boolean z) {
        int i = this.mState;
        if ((i != 1 && i != 2) || z || this.mUnlockMethodCache.canSkipBouncer()) {
            return;
        }
        showBouncer(false);
    }

    public NavigationBarView getNavigationBarView() {
        return this.mNavigationBarController.getNavigationBarView(this.mDisplayId);
    }

    public KeyguardBottomAreaView getKeyguardBottomAreaView() {
        return this.mNotificationPanel.getKeyguardBottomAreaView();
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void goToLockedShade(View view) {
        NotificationEntry entry;
        if ((this.mDisabled2 & 4) != 0) {
            return;
        }
        int currentUserId = this.mLockscreenUserManager.getCurrentUserId();
        if (view instanceof ExpandableNotificationRow) {
            entry = ((ExpandableNotificationRow) view).getEntry();
            entry.setUserExpanded(true, true);
            entry.setGroupExpansionChanging(true);
            if (entry.notification != null) {
                currentUserId = entry.notification.getUserId();
            }
        } else {
            entry = null;
        }
        NotificationLockscreenUserManager notificationLockscreenUserManager = this.mLockscreenUserManager;
        boolean z = (notificationLockscreenUserManager.userAllowsPrivateNotificationsInPublic(notificationLockscreenUserManager.getCurrentUserId()) && this.mLockscreenUserManager.shouldShowLockscreenNotifications() && !this.mFalsingManager.shouldEnforceBouncer()) ? false : true;
        if (this.mLockscreenUserManager.isLockscreenPublicMode(currentUserId) && z) {
            this.mStatusBarStateController.setLeaveOpenOnKeyguardHide(true);
            showBouncerIfKeyguard();
            this.mDraggedDownEntry = entry;
            this.mPendingRemoteInputView = null;
            return;
        }
        this.mNotificationPanel.animateToFullShade(0L);
        this.mStatusBarStateController.setState(2);
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void goToKeyguard() {
        if (this.mState == 2) {
            this.mStatusBarStateController.setState(1);
        }
    }

    public void setBouncerShowing(boolean z) {
        this.mBouncerShowing = z;
        PhoneStatusBarView phoneStatusBarView = this.mStatusBarView;
        if (phoneStatusBarView != null) {
            phoneStatusBarView.setBouncerShowing(z);
        }
        updateHideIconsForBouncer(true);
        this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, true);
        updateScrimController();
        if (this.mBouncerShowing) {
            return;
        }
        updatePanelExpansionForKeyguard();
    }

    public void collapseShade() {
        if (this.mNotificationPanel.isTracking()) {
            this.mStatusBarWindow.cancelCurrentTouch();
        }
        if (this.mPanelExpanded && this.mState == 0) {
            animateCollapsePanels();
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.StatusBar$13, reason: invalid class name */
    class AnonymousClass13 implements WakefulnessLifecycle.Observer {
        AnonymousClass13() {
        }

        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onFinishedGoingToSleep() {
            StatusBar.this.mNotificationPanel.onAffordanceLaunchEnded();
            StatusBar.this.releaseGestureWakeLock();
            StatusBar.this.mLaunchCameraWhenFinishedWaking = false;
            StatusBar statusBar = StatusBar.this;
            statusBar.mDeviceInteractive = false;
            statusBar.mWakeUpComingFromTouch = false;
            StatusBar.this.mWakeUpTouchLocation = null;
            StatusBar.this.mVisualStabilityManager.setScreenOn(false);
            StatusBar.this.updateVisibleToUser();
            StatusBar.this.updateNotificationPanelTouchState();
            StatusBar.this.mStatusBarWindow.cancelCurrentTouch();
            if (StatusBar.this.mLaunchCameraOnFinishedGoingToSleep) {
                StatusBar.this.mLaunchCameraOnFinishedGoingToSleep = false;
                StatusBar.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$13$PK4LPzc31fGbhCJLmpNT4dPjpFw
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onFinishedGoingToSleep$0$StatusBar$13();
                    }
                });
            }
            StatusBar.this.updateIsKeyguard();
            StatusBar.this.mNotificationPanel.resetViews(false);
        }

        public /* synthetic */ void lambda$onFinishedGoingToSleep$0$StatusBar$13() {
            StatusBar statusBar = StatusBar.this;
            statusBar.onCameraLaunchGestureDetected(statusBar.mLastCameraLaunchSource);
        }

        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onStartedGoingToSleep() {
            StatusBar.this.updateNotificationPanelTouchState();
            StatusBar.this.notifyHeadsUpGoingToSleep();
            StatusBar.this.dismissVolumeDialog();
        }

        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onStartedWakingUp() {
            StatusBar statusBar = StatusBar.this;
            statusBar.mDeviceInteractive = true;
            statusBar.mWakeUpCoordinator.setWakingUp(true);
            StatusBar.this.mAmbientPulseManager.releaseAllImmediately();
            StatusBar.this.mVisualStabilityManager.setScreenOn(true);
            StatusBar.this.updateVisibleToUser();
            StatusBar.this.updateIsKeyguard();
            StatusBar.this.mDozeServiceHost.stopDozing();
            StatusBar.this.updateNotificationPanelTouchState();
            StatusBar.this.mPulseExpansionHandler.onStartedWakingUp();
        }

        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onFinishedWakingUp() {
            StatusBar.this.mWakeUpCoordinator.setWakingUp(false);
            if (StatusBar.this.mLaunchCameraWhenFinishedWaking) {
                StatusBar.this.mNotificationPanel.launchCamera(false, StatusBar.this.mLastCameraLaunchSource);
                StatusBar.this.mLaunchCameraWhenFinishedWaking = false;
            }
            StatusBar.this.updateScrimController();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNotificationPanelTouchState() {
        boolean z = true;
        boolean z2 = isGoingToSleep() && !DozeParameters.getInstance(this.mContext).shouldControlScreenOff();
        NotificationPanelView notificationPanelView = this.mNotificationPanel;
        if ((this.mDeviceInteractive || this.mPulsing) && !z2) {
            z = false;
        }
        notificationPanelView.setTouchAndAnimationDisabled(z);
    }

    public int getWakefulnessState() {
        return this.mWakefulnessLifecycle.getWakefulness();
    }

    private void vibrateForCameraGesture() {
        this.mVibrator.vibrate(this.mCameraLaunchGestureVibePattern, -1);
    }

    public boolean isScreenFullyOff() {
        return this.mScreenLifecycle.getScreenState() == 0;
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void showScreenPinningRequest(int i) {
        if (this.mKeyguardMonitor.isShowing()) {
            return;
        }
        showScreenPinningRequest(i, true);
    }

    public void showScreenPinningRequest(int i, boolean z) {
        this.mScreenPinningRequest.showPrompt(i, z);
    }

    public boolean hasActiveNotifications() {
        return !this.mEntryManager.getNotificationData().getActiveNotifications().isEmpty();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void appTransitionCancelled(int i) {
        if (i == this.mDisplayId) {
            ((Divider) getComponent(Divider.class)).onAppTransitionFinished();
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void appTransitionFinished(int i) {
        if (i == this.mDisplayId) {
            ((Divider) getComponent(Divider.class)).onAppTransitionFinished();
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onCameraLaunchGestureDetected(int i) {
        this.mLastCameraLaunchSource = i;
        if (isGoingToSleep()) {
            this.mLaunchCameraOnFinishedGoingToSleep = true;
            return;
        }
        if (this.mNotificationPanel.canCameraGestureBeLaunched(this.mStatusBarKeyguardViewManager.isShowing() && this.mExpandedVisible)) {
            if (!this.mDeviceInteractive) {
                ((PowerManager) this.mContext.getSystemService(PowerManager.class)).wakeUp(SystemClock.uptimeMillis(), "com.android.systemui:CAMERA_GESTURE");
            }
            vibrateForCameraGesture();
            if (!this.mStatusBarKeyguardViewManager.isShowing()) {
                startActivityDismissingKeyguard(KeyguardBottomAreaView.INSECURE_CAMERA_INTENT, false, true, true, null, 0);
                return;
            }
            if (!this.mDeviceInteractive) {
                this.mGestureWakeLock.acquire(6000L);
            }
            if (isWakingUpOrAwake()) {
                if (this.mStatusBarKeyguardViewManager.isBouncerShowing()) {
                    this.mStatusBarKeyguardViewManager.reset(true);
                }
                this.mNotificationPanel.launchCamera(this.mDeviceInteractive, i);
                updateScrimController();
                return;
            }
            this.mLaunchCameraWhenFinishedWaking = true;
        }
    }

    boolean isCameraAllowedByAdmin() {
        if (this.mDevicePolicyManager.getCameraDisabled(null, this.mLockscreenUserManager.getCurrentUserId())) {
            return false;
        }
        return !(this.mStatusBarKeyguardViewManager == null || (isKeyguardShowing() && isKeyguardSecure())) || (this.mDevicePolicyManager.getKeyguardDisabledFeatures(null, this.mLockscreenUserManager.getCurrentUserId()) & 2) == 0;
    }

    private boolean isGoingToSleep() {
        return this.mWakefulnessLifecycle.getWakefulness() == 3;
    }

    private boolean isWakingUpOrAwake() {
        return this.mWakefulnessLifecycle.getWakefulness() == 2 || this.mWakefulnessLifecycle.getWakefulness() == 1;
    }

    public void notifyBiometricAuthModeChanged() {
        updateDozing();
        updateScrimController();
        this.mStatusBarWindow.onBiometricAuthModeChanged(this.mBiometricUnlockController.isWakeAndUnlock());
    }

    @VisibleForTesting
    void updateScrimController() {
        Trace.beginSection("StatusBar#updateScrimController");
        boolean zIsWakeAndUnlock = this.mBiometricUnlockController.isWakeAndUnlock();
        this.mScrimController.setExpansionAffectsAlpha(!this.mBiometricUnlockController.isBiometricUnlock());
        boolean zIsLaunchingAffordanceWithPreview = this.mNotificationPanel.isLaunchingAffordanceWithPreview();
        this.mScrimController.setLaunchingAffordanceWithPreview(zIsLaunchingAffordanceWithPreview);
        if (this.mBouncerShowing) {
            ScrimState scrimState = this.mStatusBarKeyguardViewManager.bouncerNeedsScrimming() ? ScrimState.BOUNCER_SCRIMMED : ScrimState.BOUNCER;
            if (scrimState == ScrimState.BOUNCER_SCRIMMED && scrimState.getAnimateChange()) {
                scrimState.setAnimateChange(false);
            }
            if (!KeyguardFakeAppLayer.getInstance(this.mContext).unlockWithoutTransition() || this.mStatusBarKeyguardViewManager.isFullscreenBouncer()) {
                this.mScrimController.transitionTo(scrimState);
            }
        } else if (isInLaunchTransition() || this.mLaunchCameraWhenFinishedWaking || zIsLaunchingAffordanceWithPreview) {
            this.mScrimController.transitionTo(ScrimState.UNLOCKED, this.mUnlockScrimCallback);
        } else if (this.mBrightnessMirrorVisible) {
            this.mScrimController.transitionTo(ScrimState.BRIGHTNESS_MIRROR);
        } else if (isPulsing()) {
            this.mScrimController.transitionTo(ScrimState.PULSING, this.mDozeScrimController.getScrimCallback());
        } else if (this.mDozing && !zIsWakeAndUnlock) {
            this.mScrimController.transitionTo(ScrimState.AOD);
        } else if (this.mIsKeyguard && !zIsWakeAndUnlock) {
            this.mScrimController.transitionTo(ScrimState.KEYGUARD);
        } else if (this.mBubbleController.isStackExpanded()) {
            this.mScrimController.transitionTo(ScrimState.BUBBLE_EXPANDED);
        } else {
            this.mScrimController.transitionTo(ScrimState.UNLOCKED, this.mUnlockScrimCallback);
        }
        Trace.endSection();
    }

    public boolean isKeyguardShowing() {
        StatusBarKeyguardViewManager statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager;
        if (statusBarKeyguardViewManager == null) {
            Slog.i("StatusBar", "isKeyguardShowing() called before startKeyguard(), returning true");
            return true;
        }
        return statusBarKeyguardViewManager.isShowing();
    }

    @VisibleForTesting
    final class DozeServiceHost implements DozeHost {
        private boolean mAnimateScreenOff;
        private boolean mAnimateWakeup;
        private final ArrayList<DozeHost.Callback> mCallbacks = new ArrayList<>();
        private boolean mIgnoreTouchWhilePulsing;

        DozeServiceHost() {
        }

        public String toString() {
            return "PSB.DozeServiceHost[mCallbacks=" + this.mCallbacks.size() + NavigationBarInflaterView.SIZE_MOD_END;
        }

        public void firePowerSaveChanged(boolean z) {
            Iterator<DozeHost.Callback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onPowerSaveChanged(z);
            }
        }

        public void fireNotificationPulse() {
            Iterator<DozeHost.Callback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onNotificationAlerted();
            }
        }

        @Override // com.android.systemui.doze.DozeHost
        public void addCallback(DozeHost.Callback callback) {
            this.mCallbacks.add(callback);
        }

        @Override // com.android.systemui.doze.DozeHost
        public void removeCallback(DozeHost.Callback callback) {
            this.mCallbacks.remove(callback);
        }

        @Override // com.android.systemui.doze.DozeHost
        public void startDozing() {
            if (!StatusBar.this.mDozingRequested) {
                StatusBar.this.mDozingRequested = true;
                DozeLog.traceDozing(StatusBar.this.mContext, StatusBar.this.mDozing);
                StatusBar.this.updateDozing();
                StatusBar.this.updateIsKeyguard();
                return;
            }
            StatusBar.this.mDozingRequested = true;
        }

        @Override // com.android.systemui.doze.DozeHost
        public void pulseWhileDozing(final DozeHost.PulseCallback pulseCallback, int i) {
            if (i == 5) {
                StatusBar.this.mPowerManager.wakeUp(SystemClock.uptimeMillis(), "com.android.systemui:LONG_PRESS");
                StatusBar.this.startAssist(new Bundle());
                return;
            }
            if (i == 8) {
                StatusBar.this.mScrimController.setWakeLockScreenSensorActive(true);
            }
            if (i == 6 && StatusBar.this.mStatusBarWindow != null) {
                StatusBar.this.mStatusBarWindow.suppressWakeUpGesture(true);
            }
            final boolean z = i == 1;
            StatusBar.this.mPulsing = true;
            StatusBar.this.mDozeScrimController.pulse(new DozeHost.PulseCallback() { // from class: com.android.systemui.statusbar.phone.StatusBar.DozeServiceHost.1
                @Override // com.android.systemui.doze.DozeHost.PulseCallback
                public void onPulseStarted() {
                    pulseCallback.onPulseStarted();
                    StatusBar.this.updateNotificationPanelTouchState();
                    setPulsing(true);
                }

                @Override // com.android.systemui.doze.DozeHost.PulseCallback
                public void onPulseFinished() {
                    StatusBar.this.mPulsing = false;
                    pulseCallback.onPulseFinished();
                    StatusBar.this.updateNotificationPanelTouchState();
                    StatusBar.this.mScrimController.setWakeLockScreenSensorActive(false);
                    if (StatusBar.this.mStatusBarWindow != null) {
                        StatusBar.this.mStatusBarWindow.suppressWakeUpGesture(false);
                    }
                    setPulsing(false);
                }

                private void setPulsing(boolean z2) {
                    StatusBar.this.mStatusBarKeyguardViewManager.setPulsing(z2);
                    StatusBar.this.mKeyguardViewMediator.setPulsing(z2);
                    StatusBar.this.mNotificationPanel.setPulsing(z2);
                    StatusBar.this.mVisualStabilityManager.setPulsing(z2);
                    StatusBar.this.mStatusBarWindow.setPulsing(z2);
                    DozeServiceHost.this.mIgnoreTouchWhilePulsing = false;
                    if (StatusBar.this.mKeyguardUpdateMonitor != null && z) {
                        StatusBar.this.mKeyguardUpdateMonitor.onAuthInterruptDetected(z2);
                    }
                    StatusBar.this.updateScrimController();
                    StatusBar.this.mPulseExpansionHandler.setPulsing(z2);
                    StatusBar.this.mWakeUpCoordinator.setPulsing(z2);
                }
            }, i);
            StatusBar.this.updateScrimController();
        }

        @Override // com.android.systemui.doze.DozeHost
        public void stopDozing() {
            if (StatusBar.this.mDozingRequested) {
                StatusBar.this.mDozingRequested = false;
                DozeLog.traceDozing(StatusBar.this.mContext, StatusBar.this.mDozing);
                StatusBar.this.updateDozing();
            }
        }

        @Override // com.android.systemui.doze.DozeHost
        public void onIgnoreTouchWhilePulsing(boolean z) {
            if (z != this.mIgnoreTouchWhilePulsing) {
                DozeLog.tracePulseTouchDisabledByProx(StatusBar.this.mContext, z);
            }
            this.mIgnoreTouchWhilePulsing = z;
            if (StatusBar.this.isDozing() && z) {
                StatusBar.this.mStatusBarWindow.cancelCurrentTouch();
            }
        }

        @Override // com.android.systemui.doze.DozeHost
        public void dozeTimeTick() {
            StatusBar.this.mNotificationPanel.dozeTimeTick();
            if (StatusBar.this.mAmbientIndicationContainer instanceof DozeReceiver) {
                ((DozeReceiver) StatusBar.this.mAmbientIndicationContainer).dozeTimeTick();
            }
        }

        @Override // com.android.systemui.doze.DozeHost
        public boolean isPowerSaveActive() {
            return StatusBar.this.mBatteryController.isAodPowerSave();
        }

        @Override // com.android.systemui.doze.DozeHost
        public boolean isPulsingBlocked() {
            return StatusBar.this.mBiometricUnlockController.getMode() == 1;
        }

        @Override // com.android.systemui.doze.DozeHost
        public boolean isProvisioned() {
            return StatusBar.this.mDeviceProvisionedController.isDeviceProvisioned() && StatusBar.this.mDeviceProvisionedController.isCurrentUserSetup();
        }

        @Override // com.android.systemui.doze.DozeHost
        public boolean isBlockingDoze() {
            if (!StatusBar.this.mBiometricUnlockController.hasPendingAuthentication()) {
                return false;
            }
            Log.i("StatusBar", "Blocking AOD because fingerprint has authenticated");
            return true;
        }

        @Override // com.android.systemui.doze.DozeHost
        public void extendPulse(int i) {
            if (i == 8) {
                StatusBar.this.mScrimController.setWakeLockScreenSensorActive(true);
            }
            if (StatusBar.this.mDozeScrimController.isPulsing() && StatusBar.this.mAmbientPulseManager.hasNotifications()) {
                StatusBar.this.mAmbientPulseManager.extendPulse();
            } else {
                StatusBar.this.mDozeScrimController.extendPulse();
            }
        }

        @Override // com.android.systemui.doze.DozeHost
        public void stopPulsing() {
            if (StatusBar.this.mDozeScrimController.isPulsing()) {
                StatusBar.this.mDozeScrimController.pulseOutNow();
            }
        }

        @Override // com.android.systemui.doze.DozeHost
        public void setAnimateWakeup(boolean z) {
            if (StatusBar.this.mWakefulnessLifecycle.getWakefulness() == 2 || StatusBar.this.mWakefulnessLifecycle.getWakefulness() == 1) {
                return;
            }
            this.mAnimateWakeup = z;
        }

        @Override // com.android.systemui.doze.DozeHost
        public void setAnimateScreenOff(boolean z) {
            this.mAnimateScreenOff = z;
        }

        @Override // com.android.systemui.doze.DozeHost
        public void onSlpiTap(float f, float f2) {
            if (f <= 0.0f || f2 <= 0.0f || StatusBar.this.mAmbientIndicationContainer == null || StatusBar.this.mAmbientIndicationContainer.getVisibility() != 0) {
                return;
            }
            StatusBar.this.mAmbientIndicationContainer.getLocationOnScreen(StatusBar.this.mTmpInt2);
            float f3 = f - StatusBar.this.mTmpInt2[0];
            float f4 = f2 - StatusBar.this.mTmpInt2[1];
            if (0.0f > f3 || f3 > StatusBar.this.mAmbientIndicationContainer.getWidth() || 0.0f > f4 || f4 > StatusBar.this.mAmbientIndicationContainer.getHeight()) {
                return;
            }
            dispatchTap(StatusBar.this.mAmbientIndicationContainer, f3, f4);
        }

        @Override // com.android.systemui.doze.DozeHost
        public void setDozeScreenBrightness(int i) {
            StatusBar.this.mStatusBarWindowController.setDozeScreenBrightness(i);
        }

        @Override // com.android.systemui.doze.DozeHost
        public void setAodDimmingScrim(float f) {
            StatusBar.this.mScrimController.setAodFrontScrimAlpha(f);
        }

        private void dispatchTap(View view, float f, float f2) {
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            dispatchTouchEvent(view, f, f2, jElapsedRealtime, 0);
            dispatchTouchEvent(view, f, f2, jElapsedRealtime, 1);
        }

        private void dispatchTouchEvent(View view, float f, float f2, long j, int i) {
            MotionEvent motionEventObtain = MotionEvent.obtain(j, j, i, f, f2, 0);
            view.dispatchTouchEvent(motionEventObtain);
            motionEventObtain.recycle();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean shouldAnimateWakeup() {
            return this.mAnimateWakeup;
        }

        public boolean shouldAnimateScreenOff() {
            return this.mAnimateScreenOff;
        }
    }

    public boolean shouldIgnoreTouch() {
        return isDozing() && this.mDozeServiceHost.mIgnoreTouchWhilePulsing;
    }

    public boolean isDeviceInteractive() {
        return this.mDeviceInteractive;
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public void collapsePanel(boolean z) {
        if (z) {
            if (collapsePanel()) {
                return;
            }
            runPostCollapseRunnables();
        } else if (!this.mPresenter.isPresenterFullyCollapsed()) {
            instantCollapseNotificationPanel();
            visibilityChanged(false);
        } else {
            runPostCollapseRunnables();
        }
    }

    @Override // com.android.systemui.statusbar.phone.ShadeController
    public boolean collapsePanel() {
        if (this.mNotificationPanel.isFullyCollapsed()) {
            return false;
        }
        animateCollapsePanels(2, true, true);
        visibilityChanged(false);
        return true;
    }

    public void setNotificationSnoozed(StatusBarNotification statusBarNotification, NotificationSwipeActionHelper.SnoozeOption snoozeOption) {
        if (snoozeOption.getSnoozeCriterion() != null) {
            this.mNotificationListener.snoozeNotification(statusBarNotification.getKey(), snoozeOption.getSnoozeCriterion().getId());
        } else {
            this.mNotificationListener.snoozeNotification(statusBarNotification.getKey(), snoozeOption.getMinutesToSnoozeFor() * 60 * 1000);
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void toggleSplitScreen() {
        toggleSplitScreenMode(-1, -1);
    }

    void awakenDreams() {
        ((UiOffloadThread) Dependency.get(UiOffloadThread.class)).submit(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$1WMogreweqZK6K0lu_QDplFsRxA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$awakenDreams$29$StatusBar();
            }
        });
    }

    public /* synthetic */ void lambda$awakenDreams$29$StatusBar() {
        try {
            this.mDreamManager.awaken();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void preloadRecentApps() {
        this.mHandler.removeMessages(MSG_PRELOAD_RECENT_APPS);
        this.mHandler.sendEmptyMessage(MSG_PRELOAD_RECENT_APPS);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void cancelPreloadRecentApps() {
        this.mHandler.removeMessages(1023);
        this.mHandler.sendEmptyMessage(1023);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void dismissKeyboardShortcutsMenu() {
        this.mHandler.removeMessages(MSG_DISMISS_KEYBOARD_SHORTCUTS_MENU);
        this.mHandler.sendEmptyMessage(MSG_DISMISS_KEYBOARD_SHORTCUTS_MENU);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void toggleKeyboardShortcutsMenu(int i) {
        this.mHandler.removeMessages(MSG_TOGGLE_KEYBOARD_SHORTCUTS_MENU);
        this.mHandler.obtainMessage(MSG_TOGGLE_KEYBOARD_SHORTCUTS_MENU, i, 0).sendToTarget();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void setTopAppHidesStatusBar(boolean z) {
        this.mTopHidesStatusBar = z;
        if (!z && this.mWereIconsJustHidden) {
            this.mWereIconsJustHidden = false;
            this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, true);
        }
        updateHideIconsForBouncer(true);
    }

    protected void toggleKeyboardShortcuts(int i) {
        KeyboardShortcuts.toggle(this.mContext, i);
    }

    protected void dismissKeyboardShortcuts() {
        KeyboardShortcuts.dismiss();
    }

    public void onPanelLaidOut() {
        updateKeyguardMaxNotifications();
    }

    public void updateKeyguardMaxNotifications() {
        if (this.mState == 1) {
            int maxNotificationsWhileLocked = this.mPresenter.getMaxNotificationsWhileLocked(false);
            int maxNotificationsWhileLocked2 = this.mPresenter.getMaxNotificationsWhileLocked(true);
            KeyguardHelper keyguardHelper = (KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class);
            if (maxNotificationsWhileLocked != maxNotificationsWhileLocked2 || (keyguardHelper != null && keyguardHelper.needForceRefreshCausePowerOffOnTooFast())) {
                this.mViewHierarchyManager.updateRowStates();
            }
        }
    }

    public void executeActionDismissingKeyguard(final Runnable runnable, boolean z) {
        if (this.mDeviceProvisionedController.isDeviceProvisioned()) {
            dismissKeyguardThenExecute(new ActivityStarter.OnDismissAction() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$5tYL8h68wV-hXi-SExxOPbxnmho
                @Override // com.android.systemui.plugins.ActivityStarter.OnDismissAction
                public final boolean onDismiss() {
                    return this.f$0.lambda$executeActionDismissingKeyguard$31$StatusBar(runnable);
                }
            }, z);
        }
    }

    public /* synthetic */ boolean lambda$executeActionDismissingKeyguard$31$StatusBar(final Runnable runnable) {
        new Thread(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$DYXaMMT8TOGVT0HxZAT454OtLiI
            @Override // java.lang.Runnable
            public final void run() {
                StatusBar.lambda$null$30(runnable);
            }
        }).start();
        return collapsePanel();
    }

    static /* synthetic */ void lambda$null$30(Runnable runnable) {
        try {
            ActivityManager.getService().resumeAppSwitches();
        } catch (RemoteException unused) {
        }
        runnable.run();
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    /* JADX INFO: renamed from: startPendingIntentDismissingKeyguard, reason: merged with bridge method [inline-methods] */
    public void lambda$postStartActivityDismissingKeyguard$25$StatusBar(PendingIntent pendingIntent) {
        startPendingIntentDismissingKeyguard(pendingIntent, null);
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void startPendingIntentDismissingKeyguard(PendingIntent pendingIntent, Runnable runnable) {
        startPendingIntentDismissingKeyguard(pendingIntent, runnable, null);
    }

    @Override // com.android.systemui.plugins.ActivityStarter
    public void startPendingIntentDismissingKeyguard(final PendingIntent pendingIntent, final Runnable runnable, final View view) {
        executeActionDismissingKeyguard(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$StatusBar$mKzh129ZNRMAmJIVxc67nbFDtvE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startPendingIntentDismissingKeyguard$32$StatusBar(pendingIntent, view, runnable);
            }
        }, pendingIntent.isActivity() && this.mActivityIntentHelper.wouldLaunchResolverActivity(pendingIntent.getIntent(), this.mLockscreenUserManager.getCurrentUserId()));
    }

    public /* synthetic */ void lambda$startPendingIntentDismissingKeyguard$32$StatusBar(PendingIntent pendingIntent, View view, Runnable runnable) {
        try {
            pendingIntent.send(null, 0, null, null, null, null, getActivityOptions(this.mActivityLaunchAnimator.getLaunchAnimation(view, this.mShadeController.isOccluded())));
        } catch (PendingIntent.CanceledException e) {
            Log.w("StatusBar", "Sending intent failed: " + e);
        }
        if (pendingIntent.isActivity()) {
            this.mAssistManager.hideAssist();
        }
        if (runnable != null) {
            postOnUiThread(runnable);
        }
    }

    private void postOnUiThread(Runnable runnable) {
        this.mMainThreadHandler.post(runnable);
    }

    public static Bundle getActivityOptions(RemoteAnimationAdapter remoteAnimationAdapter) {
        ActivityOptions activityOptionsMakeBasic;
        if (remoteAnimationAdapter != null) {
            activityOptionsMakeBasic = ActivityOptions.makeRemoteAnimation(remoteAnimationAdapter);
        } else {
            activityOptionsMakeBasic = ActivityOptions.makeBasic();
        }
        activityOptionsMakeBasic.setLaunchWindowingMode(4);
        return activityOptionsMakeBasic.toBundle();
    }

    protected void visibilityChanged(boolean z) {
        if (this.mVisible != z) {
            this.mVisible = z;
            if (!z) {
                this.mGutsManager.closeAndSaveGuts(true, true, true, -1, -1, true);
            }
        }
        updateVisibleToUser();
    }

    protected void updateVisibleToUser() {
        boolean z = this.mVisibleToUser;
        this.mVisibleToUser = this.mVisible && this.mDeviceInteractive;
        boolean z2 = this.mVisibleToUser;
        if (z != z2) {
            handleVisibleToUserChanged(z2);
        }
    }

    public void clearNotificationEffects() {
        try {
            this.mBarService.clearNotificationEffects();
        } catch (RemoteException unused) {
        }
    }

    protected void notifyHeadsUpGoingToSleep() {
        maybeEscalateHeadsUp();
    }

    public boolean isBouncerShowing() {
        return this.mBouncerShowing;
    }

    public boolean isBouncerShowingScrimmed() {
        return isBouncerShowing() && this.mStatusBarKeyguardViewManager.bouncerNeedsScrimming();
    }

    public static PackageManager getPackageManagerForUser(Context context, int i) {
        if (i >= 0) {
            try {
                context = context.createPackageContextAsUser(context.getPackageName(), 4, new UserHandle(i));
            } catch (PackageManager.NameNotFoundException unused) {
            }
        }
        return context.getPackageManager();
    }

    public boolean isKeyguardSecure() {
        StatusBarKeyguardViewManager statusBarKeyguardViewManager = this.mStatusBarKeyguardViewManager;
        if (statusBarKeyguardViewManager == null) {
            Slog.w("StatusBar", "isKeyguardSecure() called before startKeyguard(), returning false", new Throwable());
            return false;
        }
        return statusBarKeyguardViewManager.isSecure();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void showAssistDisclosure() {
        AssistManager assistManager = this.mAssistManager;
        if (assistManager != null) {
            assistManager.showDisclosure();
        }
    }

    public NotificationPanelView getPanel() {
        return this.mNotificationPanel;
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void startAssist(Bundle bundle) {
        AssistManager assistManager = this.mAssistManager;
        if (assistManager != null) {
            assistManager.startAssist(bundle);
        }
    }

    public NotificationGutsManager getGutsManager() {
        return this.mGutsManager;
    }

    public int getStatusBarMode() {
        return this.mStatusBarMode;
    }

    public boolean panelsEnabled() {
        return this.mCommandQueue.panelsEnabled();
    }

    private void initKeyguardSlideLayout(StatusBarWindowView statusBarWindowView, KeyguardViewMediator keyguardViewMediator) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            KeyguardSliderLayout keyguardSliderLayout = (KeyguardSliderLayout) statusBarWindowView.findViewById(R.id.keyguard_slider_layout);
            if (keyguardSliderLayout != null) {
                keyguardSliderLayout.setStatusBarWindowView(statusBarWindowView);
                keyguardSliderLayout.setScrimController(this.mScrimController);
            }
            KeyguardEngineContainer keyguardEngineContainer = (KeyguardEngineContainer) statusBarWindowView.findViewById(R.id.keyguard_plugin_container);
            if (keyguardEngineContainer != null) {
                keyguardEngineContainer.setViewMediatorCallback(keyguardViewMediator.getViewMediatorCallback());
            }
        }
    }

    public void noneAnimateKeyguardUnOccluding() {
        this.mNotificationPanel.setExpandedFraction(0.0f);
        if (this.mCommandQueue.panelsEnabled()) {
            this.mNotificationPanel.expandWithoutQsNoAnimator();
        }
    }

    public StatusBarKeyguardViewManager getStatusBarKeyguardViewManager() {
        return this.mStatusBarKeyguardViewManager;
    }

    public int getBarState() {
        return this.mState;
    }
}
