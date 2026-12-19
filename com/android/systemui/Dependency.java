package com.android.systemui;

import android.app.INotificationManager;
import android.content.Context;
import android.content.res.Configuration;
import android.hardware.SensorPrivacyManager;
import android.hardware.display.NightDisplayListener;
import android.os.Handler;
import android.os.Looper;
import android.util.ArrayMap;
import android.util.DisplayMetrics;
import android.view.IWindowManager;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.statusbar.IStatusBarService;
import com.android.internal.util.Preconditions;
import com.android.keyguard.clock.ClockManager;
import com.android.settingslib.bluetooth.LocalBluetoothManager;
import com.android.systemui.appops.AppOpsController;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.bubbles.BubbleController;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.dock.DockManager;
import com.android.systemui.fragments.FragmentService;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.ColorVolumeDialogController;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.PluginDependencyProvider;
import com.android.systemui.plugins.VolumeDialogController;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.power.EnhancedEstimates;
import com.android.systemui.power.PowerUI;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.shared.plugins.PluginManager;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.DevicePolicyManagerWrapper;
import com.android.systemui.shared.system.PackageManagerWrapper;
import com.android.systemui.statusbar.AmbientPulseManager;
import com.android.systemui.statusbar.NavigationBarController;
import com.android.systemui.statusbar.NotificationListener;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.NotificationRemoteInputManager;
import com.android.systemui.statusbar.NotificationViewHierarchyManager;
import com.android.systemui.statusbar.SmartReplyController;
import com.android.systemui.statusbar.VibratorHelper;
import com.android.systemui.statusbar.notification.NotificationAlertingManager;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.NotificationFilter;
import com.android.systemui.statusbar.notification.NotificationInterruptionStateProvider;
import com.android.systemui.statusbar.notification.VisualStabilityManager;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.notification.logging.NotificationLogger;
import com.android.systemui.statusbar.notification.row.ChannelEditorDialogController;
import com.android.systemui.statusbar.notification.row.NotificationBlockingHelperManager;
import com.android.systemui.statusbar.notification.row.NotificationGutsManager;
import com.android.systemui.statusbar.phone.AutoHideController;
import com.android.systemui.statusbar.phone.KeyguardDismissUtil;
import com.android.systemui.statusbar.phone.LightBarController;
import com.android.systemui.statusbar.phone.LockscreenGestureLogger;
import com.android.systemui.statusbar.phone.ManagedProfileController;
import com.android.systemui.statusbar.phone.NavigationModeController;
import com.android.systemui.statusbar.phone.NotificationGroupAlertTransferHelper;
import com.android.systemui.statusbar.phone.NotificationGroupManager;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.statusbar.phone.StatusBarWindowController;
import com.android.systemui.statusbar.policy.AccessibilityController;
import com.android.systemui.statusbar.policy.AccessibilityManagerWrapper;
import com.android.systemui.statusbar.policy.BatteryController;
import com.android.systemui.statusbar.policy.BluetoothController;
import com.android.systemui.statusbar.policy.CastController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.DataSaverController;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.statusbar.policy.ExtensionController;
import com.android.systemui.statusbar.policy.FlashlightController;
import com.android.systemui.statusbar.policy.HotspotController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.LocationController;
import com.android.systemui.statusbar.policy.NetworkController;
import com.android.systemui.statusbar.policy.NextAlarmController;
import com.android.systemui.statusbar.policy.RemoteInputQuickSettingsDisabler;
import com.android.systemui.statusbar.policy.RotationLockController;
import com.android.systemui.statusbar.policy.SecurityController;
import com.android.systemui.statusbar.policy.SensorPrivacyController;
import com.android.systemui.statusbar.policy.SmartReplyConstants;
import com.android.systemui.statusbar.policy.UserInfoController;
import com.android.systemui.statusbar.policy.UserSwitcherController;
import com.android.systemui.statusbar.policy.ZenModeController;
import com.android.systemui.tuner.TunablePadding;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.AsyncSensorManager;
import com.android.systemui.util.leak.GarbageMonitor;
import com.android.systemui.util.leak.LeakDetector;
import com.android.systemui.util.leak.LeakReporter;
import dagger.Lazy;
import dagger.Subcomponent;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class Dependency extends SystemUI {
    public static final String ALLOW_NOTIFICATION_LONG_PRESS_NAME = "allow_notif_longpress";
    private static final String TAG = "Dependency";
    private static Dependency sDependency;

    @Inject
    Lazy<AccessibilityController> mAccessibilityController;

    @Inject
    Lazy<AccessibilityManagerWrapper> mAccessibilityManagerWrapper;

    @Inject
    Lazy<ActivityManagerWrapper> mActivityManagerWrapper;

    @Inject
    Lazy<ActivityStarter> mActivityStarter;

    @Inject
    Lazy<ActivityStarterDelegate> mActivityStarterDelegate;

    @Inject
    Lazy<AmbientPulseManager> mAmbientPulseManager;

    @Inject
    Lazy<AppOpsController> mAppOpsController;

    @Inject
    Lazy<AssistManager> mAssistManager;

    @Inject
    Lazy<AsyncSensorManager> mAsyncSensorManager;

    @Inject
    Lazy<AutoHideController> mAutoHideController;

    @Inject
    Lazy<BatteryController> mBatteryController;

    @Inject
    @Named(BG_HANDLER_NAME)
    Lazy<Handler> mBgHandler;

    @Inject
    @Named(BG_LOOPER_NAME)
    Lazy<Looper> mBgLooper;

    @Inject
    Lazy<BluetoothController> mBluetoothController;

    @Inject
    Lazy<BubbleController> mBubbleController;

    @Inject
    Lazy<CastController> mCastController;

    @Inject
    Lazy<ChannelEditorDialogController> mChannelEditorDialogController;

    @Inject
    Lazy<ClockManager> mClockManager;

    @Inject
    Lazy<ColorVolumeDialogController> mColorVolumeDialogController;

    @Inject
    Lazy<ConfigurationController> mConfigurationController;

    @Inject
    Lazy<DarkIconDispatcher> mDarkIconDispatcher;

    @Inject
    Lazy<DataSaverController> mDataSaverController;

    @Inject
    Lazy<DevicePolicyManagerWrapper> mDevicePolicyManagerWrapper;

    @Inject
    Lazy<DeviceProvisionedController> mDeviceProvisionedController;

    @Inject
    Lazy<DisplayMetrics> mDisplayMetrics;

    @Inject
    Lazy<DockManager> mDockManager;

    @Inject
    Lazy<DumpController> mDumpController;

    @Inject
    Lazy<EnhancedEstimates> mEnhancedEstimates;

    @Inject
    Lazy<ExtensionController> mExtensionController;

    @Inject
    Lazy<FalsingManager> mFalsingManager;

    @Inject
    Lazy<FlashlightController> mFlashlightController;

    @Inject
    Lazy<ForegroundServiceController> mForegroundServiceController;

    @Inject
    Lazy<ForegroundServiceNotificationListener> mForegroundServiceNotificationListener;

    @Inject
    Lazy<FragmentService> mFragmentService;

    @Inject
    Lazy<GarbageMonitor> mGarbageMonitor;

    @Inject
    Lazy<HotspotController> mHotspotController;

    @Inject
    Lazy<INotificationManager> mINotificationManager;

    @Inject
    Lazy<IStatusBarService> mIStatusBarService;

    @Inject
    Lazy<IWindowManager> mIWindowManager;

    @Inject
    Lazy<InitController> mInitController;

    @Inject
    Lazy<KeyguardDismissUtil> mKeyguardDismissUtil;

    @Inject
    Lazy<NotificationData.KeyguardEnvironment> mKeyguardEnvironment;

    @Inject
    Lazy<KeyguardMonitor> mKeyguardMonitor;

    @Inject
    Lazy<LeakDetector> mLeakDetector;

    @Inject
    @Named(LEAK_REPORT_EMAIL_NAME)
    Lazy<String> mLeakReportEmail;

    @Inject
    Lazy<LeakReporter> mLeakReporter;

    @Inject
    Lazy<LightBarController> mLightBarController;

    @Inject
    Lazy<LocalBluetoothManager> mLocalBluetoothManager;

    @Inject
    Lazy<LocationController> mLocationController;

    @Inject
    Lazy<LockscreenGestureLogger> mLockscreenGestureLogger;

    @Inject
    @Named(MAIN_HANDLER_NAME)
    Lazy<Handler> mMainHandler;

    @Inject
    Lazy<ManagedProfileController> mManagedProfileController;

    @Inject
    Lazy<MetricsLogger> mMetricsLogger;

    @Inject
    Lazy<NavigationModeController> mNavBarModeController;

    @Inject
    Lazy<NavigationBarController> mNavigationBarController;

    @Inject
    Lazy<NetworkController> mNetworkController;

    @Inject
    Lazy<NextAlarmController> mNextAlarmController;

    @Inject
    Lazy<NightDisplayListener> mNightDisplayListener;

    @Inject
    Lazy<NotificationAlertingManager> mNotificationAlertingManager;

    @Inject
    Lazy<NotificationBlockingHelperManager> mNotificationBlockingHelperManager;

    @Inject
    Lazy<NotificationEntryManager> mNotificationEntryManager;

    @Inject
    Lazy<NotificationFilter> mNotificationFilter;

    @Inject
    Lazy<NotificationGroupAlertTransferHelper> mNotificationGroupAlertTransferHelper;

    @Inject
    Lazy<NotificationGroupManager> mNotificationGroupManager;

    @Inject
    Lazy<NotificationGutsManager> mNotificationGutsManager;

    @Inject
    Lazy<NotificationInterruptionStateProvider> mNotificationInterruptionStateProvider;

    @Inject
    Lazy<NotificationListener> mNotificationListener;

    @Inject
    Lazy<NotificationLockscreenUserManager> mNotificationLockscreenUserManager;

    @Inject
    Lazy<NotificationLogger> mNotificationLogger;

    @Inject
    Lazy<NotificationMediaManager> mNotificationMediaManager;

    @Inject
    Lazy<NotificationRemoteInputManager> mNotificationRemoteInputManager;

    @Inject
    Lazy<NotificationRemoteInputManager.Callback> mNotificationRemoteInputManagerCallback;

    @Inject
    Lazy<NotificationViewHierarchyManager> mNotificationViewHierarchyManager;

    @Inject
    Lazy<OverviewProxyService> mOverviewProxyService;

    @Inject
    Lazy<PackageManagerWrapper> mPackageManagerWrapper;

    @Inject
    Lazy<PluginDependencyProvider> mPluginDependencyProvider;

    @Inject
    Lazy<PluginManager> mPluginManager;

    @Inject
    @Named(QS_BG_LOOPER_NAME)
    Lazy<Looper> mQsBgLooper;

    @Inject
    Lazy<RemoteInputQuickSettingsDisabler> mRemoteInputQuickSettingsDisabler;

    @Inject
    Lazy<RotationLockController> mRotationLockController;

    @Inject
    Lazy<ScreenLifecycle> mScreenLifecycle;

    @Inject
    Lazy<SecurityController> mSecurityController;

    @Inject
    Lazy<SensorPrivacyController> mSensorPrivacyController;

    @Inject
    Lazy<SensorPrivacyManager> mSensorPrivacyManager;

    @Inject
    Lazy<ShadeController> mShadeController;

    @Inject
    Lazy<SmartReplyConstants> mSmartReplyConstants;

    @Inject
    Lazy<SmartReplyController> mSmartReplyController;

    @Inject
    Lazy<StatusBarIconController> mStatusBarIconController;

    @Inject
    Lazy<StatusBarStateController> mStatusBarStateController;

    @Inject
    Lazy<StatusBarWindowController> mStatusBarWindowController;

    @Inject
    Lazy<SysuiColorExtractor> mSysuiColorExtractor;

    @Inject
    @Named(TIME_TICK_HANDLER_NAME)
    Lazy<Handler> mTimeTickHandler;

    @Inject
    Lazy<TunablePadding.TunablePaddingService> mTunablePaddingService;

    @Inject
    Lazy<TunerService> mTunerService;

    @Inject
    Lazy<UiOffloadThread> mUiOffloadThread;

    @Inject
    Lazy<UserInfoController> mUserInfoController;

    @Inject
    Lazy<UserSwitcherController> mUserSwitcherController;

    @Inject
    Lazy<VibratorHelper> mVibratorHelper;

    @Inject
    Lazy<VisualStabilityManager> mVisualStabilityManager;

    @Inject
    Lazy<VolumeDialogController> mVolumeDialogController;

    @Inject
    Lazy<WakefulnessLifecycle> mWakefulnessLifecycle;

    @Inject
    Lazy<PowerUI.WarningsUI> mWarningsUI;

    @Inject
    Lazy<ZenModeController> mZenModeController;
    public static final String BG_LOOPER_NAME = "background_looper";
    public static final DependencyKey<Looper> BG_LOOPER = new DependencyKey<>(BG_LOOPER_NAME);
    public static final String BG_HANDLER_NAME = "background_handler";
    public static final DependencyKey<Handler> BG_HANDLER = new DependencyKey<>(BG_HANDLER_NAME);
    public static final String QS_BG_LOOPER_NAME = "qs_background_looper";
    public static final DependencyKey<Looper> QS_BG_LOOPER = new DependencyKey<>(QS_BG_LOOPER_NAME);
    public static final String TIME_TICK_HANDLER_NAME = "time_tick_handler";
    public static final DependencyKey<Handler> TIME_TICK_HANDLER = new DependencyKey<>(TIME_TICK_HANDLER_NAME);
    public static final String MAIN_HANDLER_NAME = "main_handler";
    public static final DependencyKey<Handler> MAIN_HANDLER = new DependencyKey<>(MAIN_HANDLER_NAME);
    public static final String LEAK_REPORT_EMAIL_NAME = "leak_report_email";
    public static final DependencyKey<String> LEAK_REPORT_EMAIL = new DependencyKey<>(LEAK_REPORT_EMAIL_NAME);
    private final ArrayMap<Object, Object> mDependencies = new ArrayMap<>();
    private final ArrayMap<Object, LazyDependencyCreator> mProviders = new ArrayMap<>();

    @Subcomponent
    public interface DependencyInjector {
        void createSystemUI(Dependency dependency);
    }

    /* JADX INFO: Access modifiers changed from: private */
    interface LazyDependencyCreator<T> {
        T createDependency();
    }

    @Inject
    public Dependency() {
    }

    @Override // com.android.systemui.SystemUI
    public void start() {
        ArrayMap<Object, LazyDependencyCreator> arrayMap = this.mProviders;
        DependencyKey<Handler> dependencyKey = TIME_TICK_HANDLER;
        final Lazy<Handler> lazy = this.mTimeTickHandler;
        lazy.getClass();
        arrayMap.put(dependencyKey, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap2 = this.mProviders;
        DependencyKey<Looper> dependencyKey2 = BG_LOOPER;
        final Lazy<Looper> lazy2 = this.mBgLooper;
        lazy2.getClass();
        arrayMap2.put(dependencyKey2, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy2.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap3 = this.mProviders;
        DependencyKey<Handler> dependencyKey3 = BG_HANDLER;
        final Lazy<Handler> lazy3 = this.mBgHandler;
        lazy3.getClass();
        arrayMap3.put(dependencyKey3, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy3.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap4 = this.mProviders;
        DependencyKey<Looper> dependencyKey4 = QS_BG_LOOPER;
        final Lazy<Looper> lazy4 = this.mQsBgLooper;
        lazy4.getClass();
        arrayMap4.put(dependencyKey4, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy4.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap5 = this.mProviders;
        DependencyKey<Handler> dependencyKey5 = MAIN_HANDLER;
        final Lazy<Handler> lazy5 = this.mMainHandler;
        lazy5.getClass();
        arrayMap5.put(dependencyKey5, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy5.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap6 = this.mProviders;
        final Lazy<ActivityStarter> lazy6 = this.mActivityStarter;
        lazy6.getClass();
        arrayMap6.put(ActivityStarter.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy6.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap7 = this.mProviders;
        final Lazy<ActivityStarterDelegate> lazy7 = this.mActivityStarterDelegate;
        lazy7.getClass();
        arrayMap7.put(ActivityStarterDelegate.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy7.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap8 = this.mProviders;
        final Lazy<AsyncSensorManager> lazy8 = this.mAsyncSensorManager;
        lazy8.getClass();
        arrayMap8.put(AsyncSensorManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy8.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap9 = this.mProviders;
        final Lazy<BluetoothController> lazy9 = this.mBluetoothController;
        lazy9.getClass();
        arrayMap9.put(BluetoothController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy9.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap10 = this.mProviders;
        final Lazy<SensorPrivacyManager> lazy10 = this.mSensorPrivacyManager;
        lazy10.getClass();
        arrayMap10.put(SensorPrivacyManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy10.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap11 = this.mProviders;
        final Lazy<LocationController> lazy11 = this.mLocationController;
        lazy11.getClass();
        arrayMap11.put(LocationController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy11.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap12 = this.mProviders;
        final Lazy<RotationLockController> lazy12 = this.mRotationLockController;
        lazy12.getClass();
        arrayMap12.put(RotationLockController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy12.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap13 = this.mProviders;
        final Lazy<NetworkController> lazy13 = this.mNetworkController;
        lazy13.getClass();
        arrayMap13.put(NetworkController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy13.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap14 = this.mProviders;
        final Lazy<ZenModeController> lazy14 = this.mZenModeController;
        lazy14.getClass();
        arrayMap14.put(ZenModeController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy14.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap15 = this.mProviders;
        final Lazy<HotspotController> lazy15 = this.mHotspotController;
        lazy15.getClass();
        arrayMap15.put(HotspotController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy15.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap16 = this.mProviders;
        final Lazy<CastController> lazy16 = this.mCastController;
        lazy16.getClass();
        arrayMap16.put(CastController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy16.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap17 = this.mProviders;
        final Lazy<FlashlightController> lazy17 = this.mFlashlightController;
        lazy17.getClass();
        arrayMap17.put(FlashlightController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy17.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap18 = this.mProviders;
        final Lazy<KeyguardMonitor> lazy18 = this.mKeyguardMonitor;
        lazy18.getClass();
        arrayMap18.put(KeyguardMonitor.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy18.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap19 = this.mProviders;
        final Lazy<UserSwitcherController> lazy19 = this.mUserSwitcherController;
        lazy19.getClass();
        arrayMap19.put(UserSwitcherController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy19.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap20 = this.mProviders;
        final Lazy<UserInfoController> lazy20 = this.mUserInfoController;
        lazy20.getClass();
        arrayMap20.put(UserInfoController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy20.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap21 = this.mProviders;
        final Lazy<BatteryController> lazy21 = this.mBatteryController;
        lazy21.getClass();
        arrayMap21.put(BatteryController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy21.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap22 = this.mProviders;
        final Lazy<NightDisplayListener> lazy22 = this.mNightDisplayListener;
        lazy22.getClass();
        arrayMap22.put(NightDisplayListener.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy22.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap23 = this.mProviders;
        final Lazy<ManagedProfileController> lazy23 = this.mManagedProfileController;
        lazy23.getClass();
        arrayMap23.put(ManagedProfileController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy23.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap24 = this.mProviders;
        final Lazy<NextAlarmController> lazy24 = this.mNextAlarmController;
        lazy24.getClass();
        arrayMap24.put(NextAlarmController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy24.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap25 = this.mProviders;
        final Lazy<DataSaverController> lazy25 = this.mDataSaverController;
        lazy25.getClass();
        arrayMap25.put(DataSaverController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy25.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap26 = this.mProviders;
        final Lazy<AccessibilityController> lazy26 = this.mAccessibilityController;
        lazy26.getClass();
        arrayMap26.put(AccessibilityController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy26.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap27 = this.mProviders;
        final Lazy<DeviceProvisionedController> lazy27 = this.mDeviceProvisionedController;
        lazy27.getClass();
        arrayMap27.put(DeviceProvisionedController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy27.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap28 = this.mProviders;
        final Lazy<PluginManager> lazy28 = this.mPluginManager;
        lazy28.getClass();
        arrayMap28.put(PluginManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy28.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap29 = this.mProviders;
        final Lazy<AssistManager> lazy29 = this.mAssistManager;
        lazy29.getClass();
        arrayMap29.put(AssistManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy29.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap30 = this.mProviders;
        final Lazy<SecurityController> lazy30 = this.mSecurityController;
        lazy30.getClass();
        arrayMap30.put(SecurityController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy30.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap31 = this.mProviders;
        final Lazy<LeakDetector> lazy31 = this.mLeakDetector;
        lazy31.getClass();
        arrayMap31.put(LeakDetector.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy31.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap32 = this.mProviders;
        DependencyKey<String> dependencyKey6 = LEAK_REPORT_EMAIL;
        final Lazy<String> lazy32 = this.mLeakReportEmail;
        lazy32.getClass();
        arrayMap32.put(dependencyKey6, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy32.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap33 = this.mProviders;
        final Lazy<LeakReporter> lazy33 = this.mLeakReporter;
        lazy33.getClass();
        arrayMap33.put(LeakReporter.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy33.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap34 = this.mProviders;
        final Lazy<GarbageMonitor> lazy34 = this.mGarbageMonitor;
        lazy34.getClass();
        arrayMap34.put(GarbageMonitor.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy34.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap35 = this.mProviders;
        final Lazy<TunerService> lazy35 = this.mTunerService;
        lazy35.getClass();
        arrayMap35.put(TunerService.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy35.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap36 = this.mProviders;
        final Lazy<StatusBarWindowController> lazy36 = this.mStatusBarWindowController;
        lazy36.getClass();
        arrayMap36.put(StatusBarWindowController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy36.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap37 = this.mProviders;
        final Lazy<DarkIconDispatcher> lazy37 = this.mDarkIconDispatcher;
        lazy37.getClass();
        arrayMap37.put(DarkIconDispatcher.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy37.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap38 = this.mProviders;
        final Lazy<ConfigurationController> lazy38 = this.mConfigurationController;
        lazy38.getClass();
        arrayMap38.put(ConfigurationController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy38.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap39 = this.mProviders;
        final Lazy<StatusBarIconController> lazy39 = this.mStatusBarIconController;
        lazy39.getClass();
        arrayMap39.put(StatusBarIconController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy39.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap40 = this.mProviders;
        final Lazy<ScreenLifecycle> lazy40 = this.mScreenLifecycle;
        lazy40.getClass();
        arrayMap40.put(ScreenLifecycle.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy40.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap41 = this.mProviders;
        final Lazy<WakefulnessLifecycle> lazy41 = this.mWakefulnessLifecycle;
        lazy41.getClass();
        arrayMap41.put(WakefulnessLifecycle.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy41.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap42 = this.mProviders;
        final Lazy<FragmentService> lazy42 = this.mFragmentService;
        lazy42.getClass();
        arrayMap42.put(FragmentService.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy42.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap43 = this.mProviders;
        final Lazy<ExtensionController> lazy43 = this.mExtensionController;
        lazy43.getClass();
        arrayMap43.put(ExtensionController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy43.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap44 = this.mProviders;
        final Lazy<PluginDependencyProvider> lazy44 = this.mPluginDependencyProvider;
        lazy44.getClass();
        arrayMap44.put(PluginDependencyProvider.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy44.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap45 = this.mProviders;
        final Lazy<LocalBluetoothManager> lazy45 = this.mLocalBluetoothManager;
        lazy45.getClass();
        arrayMap45.put(LocalBluetoothManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy45.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap46 = this.mProviders;
        final Lazy<VolumeDialogController> lazy46 = this.mVolumeDialogController;
        lazy46.getClass();
        arrayMap46.put(VolumeDialogController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy46.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap47 = this.mProviders;
        final Lazy<ColorVolumeDialogController> lazy47 = this.mColorVolumeDialogController;
        lazy47.getClass();
        arrayMap47.put(ColorVolumeDialogController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy47.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap48 = this.mProviders;
        final Lazy<MetricsLogger> lazy48 = this.mMetricsLogger;
        lazy48.getClass();
        arrayMap48.put(MetricsLogger.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy48.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap49 = this.mProviders;
        final Lazy<AccessibilityManagerWrapper> lazy49 = this.mAccessibilityManagerWrapper;
        lazy49.getClass();
        arrayMap49.put(AccessibilityManagerWrapper.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy49.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap50 = this.mProviders;
        final Lazy<SysuiColorExtractor> lazy50 = this.mSysuiColorExtractor;
        lazy50.getClass();
        arrayMap50.put(SysuiColorExtractor.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy50.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap51 = this.mProviders;
        final Lazy<TunablePadding.TunablePaddingService> lazy51 = this.mTunablePaddingService;
        lazy51.getClass();
        arrayMap51.put(TunablePadding.TunablePaddingService.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy51.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap52 = this.mProviders;
        final Lazy<ForegroundServiceController> lazy52 = this.mForegroundServiceController;
        lazy52.getClass();
        arrayMap52.put(ForegroundServiceController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy52.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap53 = this.mProviders;
        final Lazy<UiOffloadThread> lazy53 = this.mUiOffloadThread;
        lazy53.getClass();
        arrayMap53.put(UiOffloadThread.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy53.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap54 = this.mProviders;
        final Lazy<PowerUI.WarningsUI> lazy54 = this.mWarningsUI;
        lazy54.getClass();
        arrayMap54.put(PowerUI.WarningsUI.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy54.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap55 = this.mProviders;
        final Lazy<LightBarController> lazy55 = this.mLightBarController;
        lazy55.getClass();
        arrayMap55.put(LightBarController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy55.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap56 = this.mProviders;
        final Lazy<IWindowManager> lazy56 = this.mIWindowManager;
        lazy56.getClass();
        arrayMap56.put(IWindowManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy56.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap57 = this.mProviders;
        final Lazy<OverviewProxyService> lazy57 = this.mOverviewProxyService;
        lazy57.getClass();
        arrayMap57.put(OverviewProxyService.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy57.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap58 = this.mProviders;
        final Lazy<NavigationModeController> lazy58 = this.mNavBarModeController;
        lazy58.getClass();
        arrayMap58.put(NavigationModeController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy58.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap59 = this.mProviders;
        final Lazy<EnhancedEstimates> lazy59 = this.mEnhancedEstimates;
        lazy59.getClass();
        arrayMap59.put(EnhancedEstimates.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy59.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap60 = this.mProviders;
        final Lazy<VibratorHelper> lazy60 = this.mVibratorHelper;
        lazy60.getClass();
        arrayMap60.put(VibratorHelper.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy60.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap61 = this.mProviders;
        final Lazy<IStatusBarService> lazy61 = this.mIStatusBarService;
        lazy61.getClass();
        arrayMap61.put(IStatusBarService.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy61.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap62 = this.mProviders;
        final Lazy<DisplayMetrics> lazy62 = this.mDisplayMetrics;
        lazy62.getClass();
        arrayMap62.put(DisplayMetrics.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy62.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap63 = this.mProviders;
        final Lazy<LockscreenGestureLogger> lazy63 = this.mLockscreenGestureLogger;
        lazy63.getClass();
        arrayMap63.put(LockscreenGestureLogger.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy63.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap64 = this.mProviders;
        final Lazy<NotificationData.KeyguardEnvironment> lazy64 = this.mKeyguardEnvironment;
        lazy64.getClass();
        arrayMap64.put(NotificationData.KeyguardEnvironment.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy64.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap65 = this.mProviders;
        final Lazy<ShadeController> lazy65 = this.mShadeController;
        lazy65.getClass();
        arrayMap65.put(ShadeController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy65.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap66 = this.mProviders;
        final Lazy<NotificationRemoteInputManager.Callback> lazy66 = this.mNotificationRemoteInputManagerCallback;
        lazy66.getClass();
        arrayMap66.put(NotificationRemoteInputManager.Callback.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy66.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap67 = this.mProviders;
        final Lazy<InitController> lazy67 = this.mInitController;
        lazy67.getClass();
        arrayMap67.put(InitController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy67.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap68 = this.mProviders;
        final Lazy<AppOpsController> lazy68 = this.mAppOpsController;
        lazy68.getClass();
        arrayMap68.put(AppOpsController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy68.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap69 = this.mProviders;
        final Lazy<NavigationBarController> lazy69 = this.mNavigationBarController;
        lazy69.getClass();
        arrayMap69.put(NavigationBarController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy69.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap70 = this.mProviders;
        final Lazy<StatusBarStateController> lazy70 = this.mStatusBarStateController;
        lazy70.getClass();
        arrayMap70.put(StatusBarStateController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy70.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap71 = this.mProviders;
        final Lazy<NotificationLockscreenUserManager> lazy71 = this.mNotificationLockscreenUserManager;
        lazy71.getClass();
        arrayMap71.put(NotificationLockscreenUserManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy71.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap72 = this.mProviders;
        final Lazy<VisualStabilityManager> lazy72 = this.mVisualStabilityManager;
        lazy72.getClass();
        arrayMap72.put(VisualStabilityManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy72.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap73 = this.mProviders;
        final Lazy<NotificationGroupManager> lazy73 = this.mNotificationGroupManager;
        lazy73.getClass();
        arrayMap73.put(NotificationGroupManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy73.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap74 = this.mProviders;
        final Lazy<NotificationGroupAlertTransferHelper> lazy74 = this.mNotificationGroupAlertTransferHelper;
        lazy74.getClass();
        arrayMap74.put(NotificationGroupAlertTransferHelper.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy74.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap75 = this.mProviders;
        final Lazy<NotificationMediaManager> lazy75 = this.mNotificationMediaManager;
        lazy75.getClass();
        arrayMap75.put(NotificationMediaManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy75.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap76 = this.mProviders;
        final Lazy<NotificationGutsManager> lazy76 = this.mNotificationGutsManager;
        lazy76.getClass();
        arrayMap76.put(NotificationGutsManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy76.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap77 = this.mProviders;
        final Lazy<AmbientPulseManager> lazy77 = this.mAmbientPulseManager;
        lazy77.getClass();
        arrayMap77.put(AmbientPulseManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy77.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap78 = this.mProviders;
        final Lazy<NotificationBlockingHelperManager> lazy78 = this.mNotificationBlockingHelperManager;
        lazy78.getClass();
        arrayMap78.put(NotificationBlockingHelperManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy78.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap79 = this.mProviders;
        final Lazy<NotificationRemoteInputManager> lazy79 = this.mNotificationRemoteInputManager;
        lazy79.getClass();
        arrayMap79.put(NotificationRemoteInputManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy79.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap80 = this.mProviders;
        final Lazy<SmartReplyConstants> lazy80 = this.mSmartReplyConstants;
        lazy80.getClass();
        arrayMap80.put(SmartReplyConstants.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy80.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap81 = this.mProviders;
        final Lazy<NotificationListener> lazy81 = this.mNotificationListener;
        lazy81.getClass();
        arrayMap81.put(NotificationListener.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy81.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap82 = this.mProviders;
        final Lazy<NotificationLogger> lazy82 = this.mNotificationLogger;
        lazy82.getClass();
        arrayMap82.put(NotificationLogger.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy82.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap83 = this.mProviders;
        final Lazy<NotificationViewHierarchyManager> lazy83 = this.mNotificationViewHierarchyManager;
        lazy83.getClass();
        arrayMap83.put(NotificationViewHierarchyManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy83.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap84 = this.mProviders;
        final Lazy<NotificationFilter> lazy84 = this.mNotificationFilter;
        lazy84.getClass();
        arrayMap84.put(NotificationFilter.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy84.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap85 = this.mProviders;
        final Lazy<NotificationInterruptionStateProvider> lazy85 = this.mNotificationInterruptionStateProvider;
        lazy85.getClass();
        arrayMap85.put(NotificationInterruptionStateProvider.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy85.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap86 = this.mProviders;
        final Lazy<KeyguardDismissUtil> lazy86 = this.mKeyguardDismissUtil;
        lazy86.getClass();
        arrayMap86.put(KeyguardDismissUtil.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy86.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap87 = this.mProviders;
        final Lazy<SmartReplyController> lazy87 = this.mSmartReplyController;
        lazy87.getClass();
        arrayMap87.put(SmartReplyController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy87.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap88 = this.mProviders;
        final Lazy<RemoteInputQuickSettingsDisabler> lazy88 = this.mRemoteInputQuickSettingsDisabler;
        lazy88.getClass();
        arrayMap88.put(RemoteInputQuickSettingsDisabler.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy88.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap89 = this.mProviders;
        final Lazy<BubbleController> lazy89 = this.mBubbleController;
        lazy89.getClass();
        arrayMap89.put(BubbleController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy89.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap90 = this.mProviders;
        final Lazy<NotificationEntryManager> lazy90 = this.mNotificationEntryManager;
        lazy90.getClass();
        arrayMap90.put(NotificationEntryManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy90.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap91 = this.mProviders;
        final Lazy<NotificationAlertingManager> lazy91 = this.mNotificationAlertingManager;
        lazy91.getClass();
        arrayMap91.put(NotificationAlertingManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy91.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap92 = this.mProviders;
        final Lazy<ForegroundServiceNotificationListener> lazy92 = this.mForegroundServiceNotificationListener;
        lazy92.getClass();
        arrayMap92.put(ForegroundServiceNotificationListener.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy92.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap93 = this.mProviders;
        final Lazy<ClockManager> lazy93 = this.mClockManager;
        lazy93.getClass();
        arrayMap93.put(ClockManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy93.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap94 = this.mProviders;
        final Lazy<ActivityManagerWrapper> lazy94 = this.mActivityManagerWrapper;
        lazy94.getClass();
        arrayMap94.put(ActivityManagerWrapper.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy94.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap95 = this.mProviders;
        final Lazy<DevicePolicyManagerWrapper> lazy95 = this.mDevicePolicyManagerWrapper;
        lazy95.getClass();
        arrayMap95.put(DevicePolicyManagerWrapper.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy95.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap96 = this.mProviders;
        final Lazy<PackageManagerWrapper> lazy96 = this.mPackageManagerWrapper;
        lazy96.getClass();
        arrayMap96.put(PackageManagerWrapper.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy96.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap97 = this.mProviders;
        final Lazy<SensorPrivacyController> lazy97 = this.mSensorPrivacyController;
        lazy97.getClass();
        arrayMap97.put(SensorPrivacyController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy97.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap98 = this.mProviders;
        final Lazy<DumpController> lazy98 = this.mDumpController;
        lazy98.getClass();
        arrayMap98.put(DumpController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy98.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap99 = this.mProviders;
        final Lazy<DockManager> lazy99 = this.mDockManager;
        lazy99.getClass();
        arrayMap99.put(DockManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy99.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap100 = this.mProviders;
        final Lazy<ChannelEditorDialogController> lazy100 = this.mChannelEditorDialogController;
        lazy100.getClass();
        arrayMap100.put(ChannelEditorDialogController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy100.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap101 = this.mProviders;
        final Lazy<INotificationManager> lazy101 = this.mINotificationManager;
        lazy101.getClass();
        arrayMap101.put(INotificationManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy101.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap102 = this.mProviders;
        final Lazy<FalsingManager> lazy102 = this.mFalsingManager;
        lazy102.getClass();
        arrayMap102.put(FalsingManager.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy102.get();
            }
        });
        ArrayMap<Object, LazyDependencyCreator> arrayMap103 = this.mProviders;
        final Lazy<AutoHideController> lazy103 = this.mAutoHideController;
        lazy103.getClass();
        arrayMap103.put(AutoHideController.class, new LazyDependencyCreator() { // from class: com.android.systemui.-$$Lambda$Vs-MsjQwuYhfrxzUr7AqZvcfoH4
            @Override // com.android.systemui.Dependency.LazyDependencyCreator
            public final Object createDependency() {
                return lazy103.get();
            }
        });
        sDependency = this;
    }

    @Override // com.android.systemui.SystemUI
    public synchronized void dump(final FileDescriptor fileDescriptor, final PrintWriter printWriter, final String[] strArr) {
        super.dump(fileDescriptor, printWriter, strArr);
        getDependency(DumpController.class);
        final String lowerCase = (strArr == null || strArr.length <= 1) ? null : strArr[1].toLowerCase();
        if (lowerCase != null) {
            printWriter.println("Dumping controller=" + lowerCase + ":");
        } else {
            printWriter.println("Dumping existing controllers:");
        }
        this.mDependencies.values().stream().filter(new Predicate() { // from class: com.android.systemui.-$$Lambda$Dependency$nA5ayadwqBW4bgzyvl5eaXT_aUY
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return Dependency.lambda$dump$0(lowerCase, obj);
            }
        }).forEach(new Consumer() { // from class: com.android.systemui.-$$Lambda$Dependency$txwQ8DNTPzffiYtSV5jsVTL0RAU
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((Dumpable) obj).dump(fileDescriptor, printWriter, strArr);
            }
        });
    }

    static /* synthetic */ boolean lambda$dump$0(String str, Object obj) {
        return (obj instanceof Dumpable) && (str == null || obj.getClass().getName().toLowerCase().endsWith(str));
    }

    @Override // com.android.systemui.SystemUI
    protected synchronized void onConfigurationChanged(final Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mDependencies.values().stream().filter(new Predicate() { // from class: com.android.systemui.-$$Lambda$Dependency$G0eGYzBRIeN-1O3Awe1MBmBXPiQ
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return Dependency.lambda$onConfigurationChanged$2(obj);
            }
        }).forEach(new Consumer() { // from class: com.android.systemui.-$$Lambda$Dependency$_u0Sc-UAjkiveEBWvXdf73QkCm8
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((ConfigurationChangedReceiver) obj).onConfigurationChanged(configuration);
            }
        });
    }

    static /* synthetic */ boolean lambda$onConfigurationChanged$2(Object obj) {
        return obj instanceof ConfigurationChangedReceiver;
    }

    protected final <T> T getDependency(Class<T> cls) {
        return (T) getDependencyInner(cls);
    }

    protected final <T> T getDependency(DependencyKey<T> dependencyKey) {
        return (T) getDependencyInner(dependencyKey);
    }

    private synchronized <T> T getDependencyInner(Object obj) {
        T t;
        t = (T) this.mDependencies.get(obj);
        if (t == null) {
            t = (T) createDependency(obj);
            this.mDependencies.put(obj, t);
        }
        return t;
    }

    @VisibleForTesting
    protected <T> T createDependency(Object obj) {
        Preconditions.checkArgument((obj instanceof DependencyKey) || (obj instanceof Class));
        LazyDependencyCreator lazyDependencyCreator = this.mProviders.get(obj);
        if (lazyDependencyCreator == null) {
            throw new IllegalArgumentException("Unsupported dependency " + obj + ". " + this.mProviders.size() + " providers known.");
        }
        return (T) lazyDependencyCreator.createDependency();
    }

    /* JADX WARN: Multi-variable type inference failed */
    private <T> void destroyDependency(Class<T> cls, Consumer<T> consumer) {
        Object objRemove = this.mDependencies.remove(cls);
        if (objRemove == null || consumer == 0) {
            return;
        }
        consumer.accept(objRemove);
    }

    public static void initDependencies(Context context) {
        if (sDependency != null) {
            return;
        }
        Dependency dependency = new Dependency();
        SystemUIFactory.getInstance().getRootComponent().createDependency().createSystemUI(dependency);
        dependency.mContext = context;
        dependency.mComponents = new HashMap();
        dependency.start();
    }

    public static void clearDependencies() {
        sDependency = null;
    }

    public static <T> void destroy(Class<T> cls, Consumer<T> consumer) {
        sDependency.destroyDependency(cls, consumer);
    }

    @Deprecated
    public static <T> T get(Class<T> cls) {
        Dependency dependency = sDependency;
        if (dependency == null) {
            return null;
        }
        return (T) dependency.getDependency(cls);
    }

    @Deprecated
    public static <T> T get(DependencyKey<T> dependencyKey) {
        Dependency dependency = sDependency;
        if (dependency == null) {
            return null;
        }
        return (T) dependency.getDependency(dependencyKey);
    }

    public static final class DependencyKey<V> {
        private final String mDisplayName;

        public DependencyKey(String str) {
            this.mDisplayName = str;
        }

        public String toString() {
            return this.mDisplayName;
        }
    }

    public static class DependencyCreator implements SystemUI.Injector {
        @Override // java.util.function.Function
        public SystemUI apply(Context context) {
            Dependency dependency = new Dependency();
            SystemUIFactory.getInstance().getRootComponent().createDependency().createSystemUI(dependency);
            return dependency;
        }
    }
}
