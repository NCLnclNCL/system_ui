package com.android.systemui;

import android.app.INotificationManager;
import android.hardware.SensorPrivacyManager;
import android.hardware.display.NightDisplayListener;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.IWindowManager;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.statusbar.IStatusBarService;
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
import dagger.MembersInjector;
import dagger.internal.DoubleCheck;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class Dependency_MembersInjector implements MembersInjector<Dependency> {
    private final Provider<AccessibilityController> mAccessibilityControllerProvider;
    private final Provider<AccessibilityManagerWrapper> mAccessibilityManagerWrapperProvider;
    private final Provider<ActivityManagerWrapper> mActivityManagerWrapperProvider;
    private final Provider<ActivityStarterDelegate> mActivityStarterDelegateProvider;
    private final Provider<ActivityStarter> mActivityStarterProvider;
    private final Provider<AmbientPulseManager> mAmbientPulseManagerProvider;
    private final Provider<AppOpsController> mAppOpsControllerProvider;
    private final Provider<AssistManager> mAssistManagerProvider;
    private final Provider<AsyncSensorManager> mAsyncSensorManagerProvider;
    private final Provider<AutoHideController> mAutoHideControllerProvider;
    private final Provider<BatteryController> mBatteryControllerProvider;
    private final Provider<Handler> mBgHandlerProvider;
    private final Provider<Looper> mBgLooperProvider;
    private final Provider<BluetoothController> mBluetoothControllerProvider;
    private final Provider<BubbleController> mBubbleControllerProvider;
    private final Provider<CastController> mCastControllerProvider;
    private final Provider<ChannelEditorDialogController> mChannelEditorDialogControllerProvider;
    private final Provider<ClockManager> mClockManagerProvider;
    private final Provider<ColorVolumeDialogController> mColorVolumeDialogControllerProvider;
    private final Provider<ConfigurationController> mConfigurationControllerProvider;
    private final Provider<DarkIconDispatcher> mDarkIconDispatcherProvider;
    private final Provider<DataSaverController> mDataSaverControllerProvider;
    private final Provider<DevicePolicyManagerWrapper> mDevicePolicyManagerWrapperProvider;
    private final Provider<DeviceProvisionedController> mDeviceProvisionedControllerProvider;
    private final Provider<DisplayMetrics> mDisplayMetricsProvider;
    private final Provider<DockManager> mDockManagerProvider;
    private final Provider<DumpController> mDumpControllerProvider;
    private final Provider<EnhancedEstimates> mEnhancedEstimatesProvider;
    private final Provider<ExtensionController> mExtensionControllerProvider;
    private final Provider<FalsingManager> mFalsingManagerProvider;
    private final Provider<FlashlightController> mFlashlightControllerProvider;
    private final Provider<ForegroundServiceController> mForegroundServiceControllerProvider;
    private final Provider<ForegroundServiceNotificationListener> mForegroundServiceNotificationListenerProvider;
    private final Provider<FragmentService> mFragmentServiceProvider;
    private final Provider<GarbageMonitor> mGarbageMonitorProvider;
    private final Provider<HotspotController> mHotspotControllerProvider;
    private final Provider<INotificationManager> mINotificationManagerProvider;
    private final Provider<IStatusBarService> mIStatusBarServiceProvider;
    private final Provider<IWindowManager> mIWindowManagerProvider;
    private final Provider<InitController> mInitControllerProvider;
    private final Provider<KeyguardDismissUtil> mKeyguardDismissUtilProvider;
    private final Provider<NotificationData.KeyguardEnvironment> mKeyguardEnvironmentProvider;
    private final Provider<KeyguardMonitor> mKeyguardMonitorProvider;
    private final Provider<LeakDetector> mLeakDetectorProvider;
    private final Provider<String> mLeakReportEmailProvider;
    private final Provider<LeakReporter> mLeakReporterProvider;
    private final Provider<LightBarController> mLightBarControllerProvider;
    private final Provider<LocalBluetoothManager> mLocalBluetoothManagerProvider;
    private final Provider<LocationController> mLocationControllerProvider;
    private final Provider<LockscreenGestureLogger> mLockscreenGestureLoggerProvider;
    private final Provider<Handler> mMainHandlerProvider;
    private final Provider<ManagedProfileController> mManagedProfileControllerProvider;
    private final Provider<MetricsLogger> mMetricsLoggerProvider;
    private final Provider<NavigationModeController> mNavBarModeControllerProvider;
    private final Provider<NavigationBarController> mNavigationBarControllerProvider;
    private final Provider<NetworkController> mNetworkControllerProvider;
    private final Provider<NextAlarmController> mNextAlarmControllerProvider;
    private final Provider<NightDisplayListener> mNightDisplayListenerProvider;
    private final Provider<NotificationAlertingManager> mNotificationAlertingManagerProvider;
    private final Provider<NotificationBlockingHelperManager> mNotificationBlockingHelperManagerProvider;
    private final Provider<NotificationEntryManager> mNotificationEntryManagerProvider;
    private final Provider<NotificationFilter> mNotificationFilterProvider;
    private final Provider<NotificationGroupAlertTransferHelper> mNotificationGroupAlertTransferHelperProvider;
    private final Provider<NotificationGroupManager> mNotificationGroupManagerProvider;
    private final Provider<NotificationGutsManager> mNotificationGutsManagerProvider;
    private final Provider<NotificationInterruptionStateProvider> mNotificationInterruptionStateProvider;
    private final Provider<NotificationListener> mNotificationListenerProvider;
    private final Provider<NotificationLockscreenUserManager> mNotificationLockscreenUserManagerProvider;
    private final Provider<NotificationLogger> mNotificationLoggerProvider;
    private final Provider<NotificationMediaManager> mNotificationMediaManagerProvider;
    private final Provider<NotificationRemoteInputManager.Callback> mNotificationRemoteInputManagerCallbackProvider;
    private final Provider<NotificationRemoteInputManager> mNotificationRemoteInputManagerProvider;
    private final Provider<NotificationViewHierarchyManager> mNotificationViewHierarchyManagerProvider;
    private final Provider<OverviewProxyService> mOverviewProxyServiceProvider;
    private final Provider<PackageManagerWrapper> mPackageManagerWrapperProvider;
    private final Provider<PluginDependencyProvider> mPluginDependencyProvider;
    private final Provider<PluginManager> mPluginManagerProvider;
    private final Provider<Looper> mQsBgLooperProvider;
    private final Provider<RemoteInputQuickSettingsDisabler> mRemoteInputQuickSettingsDisablerProvider;
    private final Provider<RotationLockController> mRotationLockControllerProvider;
    private final Provider<ScreenLifecycle> mScreenLifecycleProvider;
    private final Provider<SecurityController> mSecurityControllerProvider;
    private final Provider<SensorPrivacyController> mSensorPrivacyControllerProvider;
    private final Provider<SensorPrivacyManager> mSensorPrivacyManagerProvider;
    private final Provider<ShadeController> mShadeControllerProvider;
    private final Provider<SmartReplyConstants> mSmartReplyConstantsProvider;
    private final Provider<SmartReplyController> mSmartReplyControllerProvider;
    private final Provider<StatusBarIconController> mStatusBarIconControllerProvider;
    private final Provider<StatusBarStateController> mStatusBarStateControllerProvider;
    private final Provider<StatusBarWindowController> mStatusBarWindowControllerProvider;
    private final Provider<SysuiColorExtractor> mSysuiColorExtractorProvider;
    private final Provider<Handler> mTimeTickHandlerProvider;
    private final Provider<TunablePadding.TunablePaddingService> mTunablePaddingServiceProvider;
    private final Provider<TunerService> mTunerServiceProvider;
    private final Provider<UiOffloadThread> mUiOffloadThreadProvider;
    private final Provider<UserInfoController> mUserInfoControllerProvider;
    private final Provider<UserSwitcherController> mUserSwitcherControllerProvider;
    private final Provider<VibratorHelper> mVibratorHelperProvider;
    private final Provider<VisualStabilityManager> mVisualStabilityManagerProvider;
    private final Provider<VolumeDialogController> mVolumeDialogControllerProvider;
    private final Provider<WakefulnessLifecycle> mWakefulnessLifecycleProvider;
    private final Provider<PowerUI.WarningsUI> mWarningsUIProvider;
    private final Provider<ZenModeController> mZenModeControllerProvider;

    public Dependency_MembersInjector(Provider<ActivityStarter> provider, Provider<ActivityStarterDelegate> provider2, Provider<AsyncSensorManager> provider3, Provider<BluetoothController> provider4, Provider<LocationController> provider5, Provider<RotationLockController> provider6, Provider<NetworkController> provider7, Provider<ZenModeController> provider8, Provider<HotspotController> provider9, Provider<CastController> provider10, Provider<FlashlightController> provider11, Provider<UserSwitcherController> provider12, Provider<UserInfoController> provider13, Provider<KeyguardMonitor> provider14, Provider<BatteryController> provider15, Provider<NightDisplayListener> provider16, Provider<ManagedProfileController> provider17, Provider<NextAlarmController> provider18, Provider<DataSaverController> provider19, Provider<AccessibilityController> provider20, Provider<DeviceProvisionedController> provider21, Provider<PluginManager> provider22, Provider<AssistManager> provider23, Provider<SecurityController> provider24, Provider<LeakDetector> provider25, Provider<LeakReporter> provider26, Provider<GarbageMonitor> provider27, Provider<TunerService> provider28, Provider<StatusBarWindowController> provider29, Provider<DarkIconDispatcher> provider30, Provider<ConfigurationController> provider31, Provider<StatusBarIconController> provider32, Provider<ScreenLifecycle> provider33, Provider<WakefulnessLifecycle> provider34, Provider<FragmentService> provider35, Provider<ExtensionController> provider36, Provider<PluginDependencyProvider> provider37, Provider<LocalBluetoothManager> provider38, Provider<VolumeDialogController> provider39, Provider<ColorVolumeDialogController> provider40, Provider<MetricsLogger> provider41, Provider<AccessibilityManagerWrapper> provider42, Provider<SysuiColorExtractor> provider43, Provider<TunablePadding.TunablePaddingService> provider44, Provider<ForegroundServiceController> provider45, Provider<UiOffloadThread> provider46, Provider<PowerUI.WarningsUI> provider47, Provider<LightBarController> provider48, Provider<IWindowManager> provider49, Provider<OverviewProxyService> provider50, Provider<NavigationModeController> provider51, Provider<EnhancedEstimates> provider52, Provider<VibratorHelper> provider53, Provider<IStatusBarService> provider54, Provider<DisplayMetrics> provider55, Provider<LockscreenGestureLogger> provider56, Provider<NotificationData.KeyguardEnvironment> provider57, Provider<ShadeController> provider58, Provider<NotificationRemoteInputManager.Callback> provider59, Provider<InitController> provider60, Provider<AppOpsController> provider61, Provider<NavigationBarController> provider62, Provider<StatusBarStateController> provider63, Provider<NotificationLockscreenUserManager> provider64, Provider<NotificationGroupAlertTransferHelper> provider65, Provider<NotificationGroupManager> provider66, Provider<VisualStabilityManager> provider67, Provider<NotificationGutsManager> provider68, Provider<NotificationMediaManager> provider69, Provider<AmbientPulseManager> provider70, Provider<NotificationBlockingHelperManager> provider71, Provider<NotificationRemoteInputManager> provider72, Provider<SmartReplyConstants> provider73, Provider<NotificationListener> provider74, Provider<NotificationLogger> provider75, Provider<NotificationViewHierarchyManager> provider76, Provider<NotificationFilter> provider77, Provider<NotificationInterruptionStateProvider> provider78, Provider<KeyguardDismissUtil> provider79, Provider<SmartReplyController> provider80, Provider<RemoteInputQuickSettingsDisabler> provider81, Provider<BubbleController> provider82, Provider<NotificationEntryManager> provider83, Provider<NotificationAlertingManager> provider84, Provider<SensorPrivacyManager> provider85, Provider<AutoHideController> provider86, Provider<ForegroundServiceNotificationListener> provider87, Provider<Looper> provider88, Provider<Handler> provider89, Provider<Looper> provider90, Provider<Handler> provider91, Provider<Handler> provider92, Provider<String> provider93, Provider<ClockManager> provider94, Provider<ActivityManagerWrapper> provider95, Provider<DevicePolicyManagerWrapper> provider96, Provider<PackageManagerWrapper> provider97, Provider<SensorPrivacyController> provider98, Provider<DumpController> provider99, Provider<DockManager> provider100, Provider<ChannelEditorDialogController> provider101, Provider<INotificationManager> provider102, Provider<FalsingManager> provider103) {
        this.mActivityStarterProvider = provider;
        this.mActivityStarterDelegateProvider = provider2;
        this.mAsyncSensorManagerProvider = provider3;
        this.mBluetoothControllerProvider = provider4;
        this.mLocationControllerProvider = provider5;
        this.mRotationLockControllerProvider = provider6;
        this.mNetworkControllerProvider = provider7;
        this.mZenModeControllerProvider = provider8;
        this.mHotspotControllerProvider = provider9;
        this.mCastControllerProvider = provider10;
        this.mFlashlightControllerProvider = provider11;
        this.mUserSwitcherControllerProvider = provider12;
        this.mUserInfoControllerProvider = provider13;
        this.mKeyguardMonitorProvider = provider14;
        this.mBatteryControllerProvider = provider15;
        this.mNightDisplayListenerProvider = provider16;
        this.mManagedProfileControllerProvider = provider17;
        this.mNextAlarmControllerProvider = provider18;
        this.mDataSaverControllerProvider = provider19;
        this.mAccessibilityControllerProvider = provider20;
        this.mDeviceProvisionedControllerProvider = provider21;
        this.mPluginManagerProvider = provider22;
        this.mAssistManagerProvider = provider23;
        this.mSecurityControllerProvider = provider24;
        this.mLeakDetectorProvider = provider25;
        this.mLeakReporterProvider = provider26;
        this.mGarbageMonitorProvider = provider27;
        this.mTunerServiceProvider = provider28;
        this.mStatusBarWindowControllerProvider = provider29;
        this.mDarkIconDispatcherProvider = provider30;
        this.mConfigurationControllerProvider = provider31;
        this.mStatusBarIconControllerProvider = provider32;
        this.mScreenLifecycleProvider = provider33;
        this.mWakefulnessLifecycleProvider = provider34;
        this.mFragmentServiceProvider = provider35;
        this.mExtensionControllerProvider = provider36;
        this.mPluginDependencyProvider = provider37;
        this.mLocalBluetoothManagerProvider = provider38;
        this.mVolumeDialogControllerProvider = provider39;
        this.mColorVolumeDialogControllerProvider = provider40;
        this.mMetricsLoggerProvider = provider41;
        this.mAccessibilityManagerWrapperProvider = provider42;
        this.mSysuiColorExtractorProvider = provider43;
        this.mTunablePaddingServiceProvider = provider44;
        this.mForegroundServiceControllerProvider = provider45;
        this.mUiOffloadThreadProvider = provider46;
        this.mWarningsUIProvider = provider47;
        this.mLightBarControllerProvider = provider48;
        this.mIWindowManagerProvider = provider49;
        this.mOverviewProxyServiceProvider = provider50;
        this.mNavBarModeControllerProvider = provider51;
        this.mEnhancedEstimatesProvider = provider52;
        this.mVibratorHelperProvider = provider53;
        this.mIStatusBarServiceProvider = provider54;
        this.mDisplayMetricsProvider = provider55;
        this.mLockscreenGestureLoggerProvider = provider56;
        this.mKeyguardEnvironmentProvider = provider57;
        this.mShadeControllerProvider = provider58;
        this.mNotificationRemoteInputManagerCallbackProvider = provider59;
        this.mInitControllerProvider = provider60;
        this.mAppOpsControllerProvider = provider61;
        this.mNavigationBarControllerProvider = provider62;
        this.mStatusBarStateControllerProvider = provider63;
        this.mNotificationLockscreenUserManagerProvider = provider64;
        this.mNotificationGroupAlertTransferHelperProvider = provider65;
        this.mNotificationGroupManagerProvider = provider66;
        this.mVisualStabilityManagerProvider = provider67;
        this.mNotificationGutsManagerProvider = provider68;
        this.mNotificationMediaManagerProvider = provider69;
        this.mAmbientPulseManagerProvider = provider70;
        this.mNotificationBlockingHelperManagerProvider = provider71;
        this.mNotificationRemoteInputManagerProvider = provider72;
        this.mSmartReplyConstantsProvider = provider73;
        this.mNotificationListenerProvider = provider74;
        this.mNotificationLoggerProvider = provider75;
        this.mNotificationViewHierarchyManagerProvider = provider76;
        this.mNotificationFilterProvider = provider77;
        this.mNotificationInterruptionStateProvider = provider78;
        this.mKeyguardDismissUtilProvider = provider79;
        this.mSmartReplyControllerProvider = provider80;
        this.mRemoteInputQuickSettingsDisablerProvider = provider81;
        this.mBubbleControllerProvider = provider82;
        this.mNotificationEntryManagerProvider = provider83;
        this.mNotificationAlertingManagerProvider = provider84;
        this.mSensorPrivacyManagerProvider = provider85;
        this.mAutoHideControllerProvider = provider86;
        this.mForegroundServiceNotificationListenerProvider = provider87;
        this.mBgLooperProvider = provider88;
        this.mBgHandlerProvider = provider89;
        this.mQsBgLooperProvider = provider90;
        this.mMainHandlerProvider = provider91;
        this.mTimeTickHandlerProvider = provider92;
        this.mLeakReportEmailProvider = provider93;
        this.mClockManagerProvider = provider94;
        this.mActivityManagerWrapperProvider = provider95;
        this.mDevicePolicyManagerWrapperProvider = provider96;
        this.mPackageManagerWrapperProvider = provider97;
        this.mSensorPrivacyControllerProvider = provider98;
        this.mDumpControllerProvider = provider99;
        this.mDockManagerProvider = provider100;
        this.mChannelEditorDialogControllerProvider = provider101;
        this.mINotificationManagerProvider = provider102;
        this.mFalsingManagerProvider = provider103;
    }

    public static MembersInjector<Dependency> create(Provider<ActivityStarter> provider, Provider<ActivityStarterDelegate> provider2, Provider<AsyncSensorManager> provider3, Provider<BluetoothController> provider4, Provider<LocationController> provider5, Provider<RotationLockController> provider6, Provider<NetworkController> provider7, Provider<ZenModeController> provider8, Provider<HotspotController> provider9, Provider<CastController> provider10, Provider<FlashlightController> provider11, Provider<UserSwitcherController> provider12, Provider<UserInfoController> provider13, Provider<KeyguardMonitor> provider14, Provider<BatteryController> provider15, Provider<NightDisplayListener> provider16, Provider<ManagedProfileController> provider17, Provider<NextAlarmController> provider18, Provider<DataSaverController> provider19, Provider<AccessibilityController> provider20, Provider<DeviceProvisionedController> provider21, Provider<PluginManager> provider22, Provider<AssistManager> provider23, Provider<SecurityController> provider24, Provider<LeakDetector> provider25, Provider<LeakReporter> provider26, Provider<GarbageMonitor> provider27, Provider<TunerService> provider28, Provider<StatusBarWindowController> provider29, Provider<DarkIconDispatcher> provider30, Provider<ConfigurationController> provider31, Provider<StatusBarIconController> provider32, Provider<ScreenLifecycle> provider33, Provider<WakefulnessLifecycle> provider34, Provider<FragmentService> provider35, Provider<ExtensionController> provider36, Provider<PluginDependencyProvider> provider37, Provider<LocalBluetoothManager> provider38, Provider<VolumeDialogController> provider39, Provider<ColorVolumeDialogController> provider40, Provider<MetricsLogger> provider41, Provider<AccessibilityManagerWrapper> provider42, Provider<SysuiColorExtractor> provider43, Provider<TunablePadding.TunablePaddingService> provider44, Provider<ForegroundServiceController> provider45, Provider<UiOffloadThread> provider46, Provider<PowerUI.WarningsUI> provider47, Provider<LightBarController> provider48, Provider<IWindowManager> provider49, Provider<OverviewProxyService> provider50, Provider<NavigationModeController> provider51, Provider<EnhancedEstimates> provider52, Provider<VibratorHelper> provider53, Provider<IStatusBarService> provider54, Provider<DisplayMetrics> provider55, Provider<LockscreenGestureLogger> provider56, Provider<NotificationData.KeyguardEnvironment> provider57, Provider<ShadeController> provider58, Provider<NotificationRemoteInputManager.Callback> provider59, Provider<InitController> provider60, Provider<AppOpsController> provider61, Provider<NavigationBarController> provider62, Provider<StatusBarStateController> provider63, Provider<NotificationLockscreenUserManager> provider64, Provider<NotificationGroupAlertTransferHelper> provider65, Provider<NotificationGroupManager> provider66, Provider<VisualStabilityManager> provider67, Provider<NotificationGutsManager> provider68, Provider<NotificationMediaManager> provider69, Provider<AmbientPulseManager> provider70, Provider<NotificationBlockingHelperManager> provider71, Provider<NotificationRemoteInputManager> provider72, Provider<SmartReplyConstants> provider73, Provider<NotificationListener> provider74, Provider<NotificationLogger> provider75, Provider<NotificationViewHierarchyManager> provider76, Provider<NotificationFilter> provider77, Provider<NotificationInterruptionStateProvider> provider78, Provider<KeyguardDismissUtil> provider79, Provider<SmartReplyController> provider80, Provider<RemoteInputQuickSettingsDisabler> provider81, Provider<BubbleController> provider82, Provider<NotificationEntryManager> provider83, Provider<NotificationAlertingManager> provider84, Provider<SensorPrivacyManager> provider85, Provider<AutoHideController> provider86, Provider<ForegroundServiceNotificationListener> provider87, Provider<Looper> provider88, Provider<Handler> provider89, Provider<Looper> provider90, Provider<Handler> provider91, Provider<Handler> provider92, Provider<String> provider93, Provider<ClockManager> provider94, Provider<ActivityManagerWrapper> provider95, Provider<DevicePolicyManagerWrapper> provider96, Provider<PackageManagerWrapper> provider97, Provider<SensorPrivacyController> provider98, Provider<DumpController> provider99, Provider<DockManager> provider100, Provider<ChannelEditorDialogController> provider101, Provider<INotificationManager> provider102, Provider<FalsingManager> provider103) {
        return new Dependency_MembersInjector(provider, provider2, provider3, provider4, provider5, provider6, provider7, provider8, provider9, provider10, provider11, provider12, provider13, provider14, provider15, provider16, provider17, provider18, provider19, provider20, provider21, provider22, provider23, provider24, provider25, provider26, provider27, provider28, provider29, provider30, provider31, provider32, provider33, provider34, provider35, provider36, provider37, provider38, provider39, provider40, provider41, provider42, provider43, provider44, provider45, provider46, provider47, provider48, provider49, provider50, provider51, provider52, provider53, provider54, provider55, provider56, provider57, provider58, provider59, provider60, provider61, provider62, provider63, provider64, provider65, provider66, provider67, provider68, provider69, provider70, provider71, provider72, provider73, provider74, provider75, provider76, provider77, provider78, provider79, provider80, provider81, provider82, provider83, provider84, provider85, provider86, provider87, provider88, provider89, provider90, provider91, provider92, provider93, provider94, provider95, provider96, provider97, provider98, provider99, provider100, provider101, provider102, provider103);
    }

    @Override // dagger.MembersInjector
    public void injectMembers(Dependency dependency) {
        injectMActivityStarter(dependency, DoubleCheck.lazy(this.mActivityStarterProvider));
        injectMActivityStarterDelegate(dependency, DoubleCheck.lazy(this.mActivityStarterDelegateProvider));
        injectMAsyncSensorManager(dependency, DoubleCheck.lazy(this.mAsyncSensorManagerProvider));
        injectMBluetoothController(dependency, DoubleCheck.lazy(this.mBluetoothControllerProvider));
        injectMLocationController(dependency, DoubleCheck.lazy(this.mLocationControllerProvider));
        injectMRotationLockController(dependency, DoubleCheck.lazy(this.mRotationLockControllerProvider));
        injectMNetworkController(dependency, DoubleCheck.lazy(this.mNetworkControllerProvider));
        injectMZenModeController(dependency, DoubleCheck.lazy(this.mZenModeControllerProvider));
        injectMHotspotController(dependency, DoubleCheck.lazy(this.mHotspotControllerProvider));
        injectMCastController(dependency, DoubleCheck.lazy(this.mCastControllerProvider));
        injectMFlashlightController(dependency, DoubleCheck.lazy(this.mFlashlightControllerProvider));
        injectMUserSwitcherController(dependency, DoubleCheck.lazy(this.mUserSwitcherControllerProvider));
        injectMUserInfoController(dependency, DoubleCheck.lazy(this.mUserInfoControllerProvider));
        injectMKeyguardMonitor(dependency, DoubleCheck.lazy(this.mKeyguardMonitorProvider));
        injectMBatteryController(dependency, DoubleCheck.lazy(this.mBatteryControllerProvider));
        injectMNightDisplayListener(dependency, DoubleCheck.lazy(this.mNightDisplayListenerProvider));
        injectMManagedProfileController(dependency, DoubleCheck.lazy(this.mManagedProfileControllerProvider));
        injectMNextAlarmController(dependency, DoubleCheck.lazy(this.mNextAlarmControllerProvider));
        injectMDataSaverController(dependency, DoubleCheck.lazy(this.mDataSaverControllerProvider));
        injectMAccessibilityController(dependency, DoubleCheck.lazy(this.mAccessibilityControllerProvider));
        injectMDeviceProvisionedController(dependency, DoubleCheck.lazy(this.mDeviceProvisionedControllerProvider));
        injectMPluginManager(dependency, DoubleCheck.lazy(this.mPluginManagerProvider));
        injectMAssistManager(dependency, DoubleCheck.lazy(this.mAssistManagerProvider));
        injectMSecurityController(dependency, DoubleCheck.lazy(this.mSecurityControllerProvider));
        injectMLeakDetector(dependency, DoubleCheck.lazy(this.mLeakDetectorProvider));
        injectMLeakReporter(dependency, DoubleCheck.lazy(this.mLeakReporterProvider));
        injectMGarbageMonitor(dependency, DoubleCheck.lazy(this.mGarbageMonitorProvider));
        injectMTunerService(dependency, DoubleCheck.lazy(this.mTunerServiceProvider));
        injectMStatusBarWindowController(dependency, DoubleCheck.lazy(this.mStatusBarWindowControllerProvider));
        injectMDarkIconDispatcher(dependency, DoubleCheck.lazy(this.mDarkIconDispatcherProvider));
        injectMConfigurationController(dependency, DoubleCheck.lazy(this.mConfigurationControllerProvider));
        injectMStatusBarIconController(dependency, DoubleCheck.lazy(this.mStatusBarIconControllerProvider));
        injectMScreenLifecycle(dependency, DoubleCheck.lazy(this.mScreenLifecycleProvider));
        injectMWakefulnessLifecycle(dependency, DoubleCheck.lazy(this.mWakefulnessLifecycleProvider));
        injectMFragmentService(dependency, DoubleCheck.lazy(this.mFragmentServiceProvider));
        injectMExtensionController(dependency, DoubleCheck.lazy(this.mExtensionControllerProvider));
        injectMPluginDependencyProvider(dependency, DoubleCheck.lazy(this.mPluginDependencyProvider));
        injectMLocalBluetoothManager(dependency, DoubleCheck.lazy(this.mLocalBluetoothManagerProvider));
        injectMVolumeDialogController(dependency, DoubleCheck.lazy(this.mVolumeDialogControllerProvider));
        injectMColorVolumeDialogController(dependency, DoubleCheck.lazy(this.mColorVolumeDialogControllerProvider));
        injectMMetricsLogger(dependency, DoubleCheck.lazy(this.mMetricsLoggerProvider));
        injectMAccessibilityManagerWrapper(dependency, DoubleCheck.lazy(this.mAccessibilityManagerWrapperProvider));
        injectMSysuiColorExtractor(dependency, DoubleCheck.lazy(this.mSysuiColorExtractorProvider));
        injectMTunablePaddingService(dependency, DoubleCheck.lazy(this.mTunablePaddingServiceProvider));
        injectMForegroundServiceController(dependency, DoubleCheck.lazy(this.mForegroundServiceControllerProvider));
        injectMUiOffloadThread(dependency, DoubleCheck.lazy(this.mUiOffloadThreadProvider));
        injectMWarningsUI(dependency, DoubleCheck.lazy(this.mWarningsUIProvider));
        injectMLightBarController(dependency, DoubleCheck.lazy(this.mLightBarControllerProvider));
        injectMIWindowManager(dependency, DoubleCheck.lazy(this.mIWindowManagerProvider));
        injectMOverviewProxyService(dependency, DoubleCheck.lazy(this.mOverviewProxyServiceProvider));
        injectMNavBarModeController(dependency, DoubleCheck.lazy(this.mNavBarModeControllerProvider));
        injectMEnhancedEstimates(dependency, DoubleCheck.lazy(this.mEnhancedEstimatesProvider));
        injectMVibratorHelper(dependency, DoubleCheck.lazy(this.mVibratorHelperProvider));
        injectMIStatusBarService(dependency, DoubleCheck.lazy(this.mIStatusBarServiceProvider));
        injectMDisplayMetrics(dependency, DoubleCheck.lazy(this.mDisplayMetricsProvider));
        injectMLockscreenGestureLogger(dependency, DoubleCheck.lazy(this.mLockscreenGestureLoggerProvider));
        injectMKeyguardEnvironment(dependency, DoubleCheck.lazy(this.mKeyguardEnvironmentProvider));
        injectMShadeController(dependency, DoubleCheck.lazy(this.mShadeControllerProvider));
        injectMNotificationRemoteInputManagerCallback(dependency, DoubleCheck.lazy(this.mNotificationRemoteInputManagerCallbackProvider));
        injectMInitController(dependency, DoubleCheck.lazy(this.mInitControllerProvider));
        injectMAppOpsController(dependency, DoubleCheck.lazy(this.mAppOpsControllerProvider));
        injectMNavigationBarController(dependency, DoubleCheck.lazy(this.mNavigationBarControllerProvider));
        injectMStatusBarStateController(dependency, DoubleCheck.lazy(this.mStatusBarStateControllerProvider));
        injectMNotificationLockscreenUserManager(dependency, DoubleCheck.lazy(this.mNotificationLockscreenUserManagerProvider));
        injectMNotificationGroupAlertTransferHelper(dependency, DoubleCheck.lazy(this.mNotificationGroupAlertTransferHelperProvider));
        injectMNotificationGroupManager(dependency, DoubleCheck.lazy(this.mNotificationGroupManagerProvider));
        injectMVisualStabilityManager(dependency, DoubleCheck.lazy(this.mVisualStabilityManagerProvider));
        injectMNotificationGutsManager(dependency, DoubleCheck.lazy(this.mNotificationGutsManagerProvider));
        injectMNotificationMediaManager(dependency, DoubleCheck.lazy(this.mNotificationMediaManagerProvider));
        injectMAmbientPulseManager(dependency, DoubleCheck.lazy(this.mAmbientPulseManagerProvider));
        injectMNotificationBlockingHelperManager(dependency, DoubleCheck.lazy(this.mNotificationBlockingHelperManagerProvider));
        injectMNotificationRemoteInputManager(dependency, DoubleCheck.lazy(this.mNotificationRemoteInputManagerProvider));
        injectMSmartReplyConstants(dependency, DoubleCheck.lazy(this.mSmartReplyConstantsProvider));
        injectMNotificationListener(dependency, DoubleCheck.lazy(this.mNotificationListenerProvider));
        injectMNotificationLogger(dependency, DoubleCheck.lazy(this.mNotificationLoggerProvider));
        injectMNotificationViewHierarchyManager(dependency, DoubleCheck.lazy(this.mNotificationViewHierarchyManagerProvider));
        injectMNotificationFilter(dependency, DoubleCheck.lazy(this.mNotificationFilterProvider));
        injectMNotificationInterruptionStateProvider(dependency, DoubleCheck.lazy(this.mNotificationInterruptionStateProvider));
        injectMKeyguardDismissUtil(dependency, DoubleCheck.lazy(this.mKeyguardDismissUtilProvider));
        injectMSmartReplyController(dependency, DoubleCheck.lazy(this.mSmartReplyControllerProvider));
        injectMRemoteInputQuickSettingsDisabler(dependency, DoubleCheck.lazy(this.mRemoteInputQuickSettingsDisablerProvider));
        injectMBubbleController(dependency, DoubleCheck.lazy(this.mBubbleControllerProvider));
        injectMNotificationEntryManager(dependency, DoubleCheck.lazy(this.mNotificationEntryManagerProvider));
        injectMNotificationAlertingManager(dependency, DoubleCheck.lazy(this.mNotificationAlertingManagerProvider));
        injectMSensorPrivacyManager(dependency, DoubleCheck.lazy(this.mSensorPrivacyManagerProvider));
        injectMAutoHideController(dependency, DoubleCheck.lazy(this.mAutoHideControllerProvider));
        injectMForegroundServiceNotificationListener(dependency, DoubleCheck.lazy(this.mForegroundServiceNotificationListenerProvider));
        injectMBgLooper(dependency, DoubleCheck.lazy(this.mBgLooperProvider));
        injectMBgHandler(dependency, DoubleCheck.lazy(this.mBgHandlerProvider));
        injectMQsBgLooper(dependency, DoubleCheck.lazy(this.mQsBgLooperProvider));
        injectMMainHandler(dependency, DoubleCheck.lazy(this.mMainHandlerProvider));
        injectMTimeTickHandler(dependency, DoubleCheck.lazy(this.mTimeTickHandlerProvider));
        injectMLeakReportEmail(dependency, DoubleCheck.lazy(this.mLeakReportEmailProvider));
        injectMClockManager(dependency, DoubleCheck.lazy(this.mClockManagerProvider));
        injectMActivityManagerWrapper(dependency, DoubleCheck.lazy(this.mActivityManagerWrapperProvider));
        injectMDevicePolicyManagerWrapper(dependency, DoubleCheck.lazy(this.mDevicePolicyManagerWrapperProvider));
        injectMPackageManagerWrapper(dependency, DoubleCheck.lazy(this.mPackageManagerWrapperProvider));
        injectMSensorPrivacyController(dependency, DoubleCheck.lazy(this.mSensorPrivacyControllerProvider));
        injectMDumpController(dependency, DoubleCheck.lazy(this.mDumpControllerProvider));
        injectMDockManager(dependency, DoubleCheck.lazy(this.mDockManagerProvider));
        injectMChannelEditorDialogController(dependency, DoubleCheck.lazy(this.mChannelEditorDialogControllerProvider));
        injectMINotificationManager(dependency, DoubleCheck.lazy(this.mINotificationManagerProvider));
        injectMFalsingManager(dependency, DoubleCheck.lazy(this.mFalsingManagerProvider));
    }

    public static void injectMActivityStarter(Dependency dependency, Lazy<ActivityStarter> lazy) {
        dependency.mActivityStarter = lazy;
    }

    public static void injectMActivityStarterDelegate(Dependency dependency, Lazy<ActivityStarterDelegate> lazy) {
        dependency.mActivityStarterDelegate = lazy;
    }

    public static void injectMAsyncSensorManager(Dependency dependency, Lazy<AsyncSensorManager> lazy) {
        dependency.mAsyncSensorManager = lazy;
    }

    public static void injectMBluetoothController(Dependency dependency, Lazy<BluetoothController> lazy) {
        dependency.mBluetoothController = lazy;
    }

    public static void injectMLocationController(Dependency dependency, Lazy<LocationController> lazy) {
        dependency.mLocationController = lazy;
    }

    public static void injectMRotationLockController(Dependency dependency, Lazy<RotationLockController> lazy) {
        dependency.mRotationLockController = lazy;
    }

    public static void injectMNetworkController(Dependency dependency, Lazy<NetworkController> lazy) {
        dependency.mNetworkController = lazy;
    }

    public static void injectMZenModeController(Dependency dependency, Lazy<ZenModeController> lazy) {
        dependency.mZenModeController = lazy;
    }

    public static void injectMHotspotController(Dependency dependency, Lazy<HotspotController> lazy) {
        dependency.mHotspotController = lazy;
    }

    public static void injectMCastController(Dependency dependency, Lazy<CastController> lazy) {
        dependency.mCastController = lazy;
    }

    public static void injectMFlashlightController(Dependency dependency, Lazy<FlashlightController> lazy) {
        dependency.mFlashlightController = lazy;
    }

    public static void injectMUserSwitcherController(Dependency dependency, Lazy<UserSwitcherController> lazy) {
        dependency.mUserSwitcherController = lazy;
    }

    public static void injectMUserInfoController(Dependency dependency, Lazy<UserInfoController> lazy) {
        dependency.mUserInfoController = lazy;
    }

    public static void injectMKeyguardMonitor(Dependency dependency, Lazy<KeyguardMonitor> lazy) {
        dependency.mKeyguardMonitor = lazy;
    }

    public static void injectMBatteryController(Dependency dependency, Lazy<BatteryController> lazy) {
        dependency.mBatteryController = lazy;
    }

    public static void injectMNightDisplayListener(Dependency dependency, Lazy<NightDisplayListener> lazy) {
        dependency.mNightDisplayListener = lazy;
    }

    public static void injectMManagedProfileController(Dependency dependency, Lazy<ManagedProfileController> lazy) {
        dependency.mManagedProfileController = lazy;
    }

    public static void injectMNextAlarmController(Dependency dependency, Lazy<NextAlarmController> lazy) {
        dependency.mNextAlarmController = lazy;
    }

    public static void injectMDataSaverController(Dependency dependency, Lazy<DataSaverController> lazy) {
        dependency.mDataSaverController = lazy;
    }

    public static void injectMAccessibilityController(Dependency dependency, Lazy<AccessibilityController> lazy) {
        dependency.mAccessibilityController = lazy;
    }

    public static void injectMDeviceProvisionedController(Dependency dependency, Lazy<DeviceProvisionedController> lazy) {
        dependency.mDeviceProvisionedController = lazy;
    }

    public static void injectMPluginManager(Dependency dependency, Lazy<PluginManager> lazy) {
        dependency.mPluginManager = lazy;
    }

    public static void injectMAssistManager(Dependency dependency, Lazy<AssistManager> lazy) {
        dependency.mAssistManager = lazy;
    }

    public static void injectMSecurityController(Dependency dependency, Lazy<SecurityController> lazy) {
        dependency.mSecurityController = lazy;
    }

    public static void injectMLeakDetector(Dependency dependency, Lazy<LeakDetector> lazy) {
        dependency.mLeakDetector = lazy;
    }

    public static void injectMLeakReporter(Dependency dependency, Lazy<LeakReporter> lazy) {
        dependency.mLeakReporter = lazy;
    }

    public static void injectMGarbageMonitor(Dependency dependency, Lazy<GarbageMonitor> lazy) {
        dependency.mGarbageMonitor = lazy;
    }

    public static void injectMTunerService(Dependency dependency, Lazy<TunerService> lazy) {
        dependency.mTunerService = lazy;
    }

    public static void injectMStatusBarWindowController(Dependency dependency, Lazy<StatusBarWindowController> lazy) {
        dependency.mStatusBarWindowController = lazy;
    }

    public static void injectMDarkIconDispatcher(Dependency dependency, Lazy<DarkIconDispatcher> lazy) {
        dependency.mDarkIconDispatcher = lazy;
    }

    public static void injectMConfigurationController(Dependency dependency, Lazy<ConfigurationController> lazy) {
        dependency.mConfigurationController = lazy;
    }

    public static void injectMStatusBarIconController(Dependency dependency, Lazy<StatusBarIconController> lazy) {
        dependency.mStatusBarIconController = lazy;
    }

    public static void injectMScreenLifecycle(Dependency dependency, Lazy<ScreenLifecycle> lazy) {
        dependency.mScreenLifecycle = lazy;
    }

    public static void injectMWakefulnessLifecycle(Dependency dependency, Lazy<WakefulnessLifecycle> lazy) {
        dependency.mWakefulnessLifecycle = lazy;
    }

    public static void injectMFragmentService(Dependency dependency, Lazy<FragmentService> lazy) {
        dependency.mFragmentService = lazy;
    }

    public static void injectMExtensionController(Dependency dependency, Lazy<ExtensionController> lazy) {
        dependency.mExtensionController = lazy;
    }

    public static void injectMPluginDependencyProvider(Dependency dependency, Lazy<PluginDependencyProvider> lazy) {
        dependency.mPluginDependencyProvider = lazy;
    }

    public static void injectMLocalBluetoothManager(Dependency dependency, Lazy<LocalBluetoothManager> lazy) {
        dependency.mLocalBluetoothManager = lazy;
    }

    public static void injectMVolumeDialogController(Dependency dependency, Lazy<VolumeDialogController> lazy) {
        dependency.mVolumeDialogController = lazy;
    }

    public static void injectMColorVolumeDialogController(Dependency dependency, Lazy<ColorVolumeDialogController> lazy) {
        dependency.mColorVolumeDialogController = lazy;
    }

    public static void injectMMetricsLogger(Dependency dependency, Lazy<MetricsLogger> lazy) {
        dependency.mMetricsLogger = lazy;
    }

    public static void injectMAccessibilityManagerWrapper(Dependency dependency, Lazy<AccessibilityManagerWrapper> lazy) {
        dependency.mAccessibilityManagerWrapper = lazy;
    }

    public static void injectMSysuiColorExtractor(Dependency dependency, Lazy<SysuiColorExtractor> lazy) {
        dependency.mSysuiColorExtractor = lazy;
    }

    public static void injectMTunablePaddingService(Dependency dependency, Lazy<TunablePadding.TunablePaddingService> lazy) {
        dependency.mTunablePaddingService = lazy;
    }

    public static void injectMForegroundServiceController(Dependency dependency, Lazy<ForegroundServiceController> lazy) {
        dependency.mForegroundServiceController = lazy;
    }

    public static void injectMUiOffloadThread(Dependency dependency, Lazy<UiOffloadThread> lazy) {
        dependency.mUiOffloadThread = lazy;
    }

    public static void injectMWarningsUI(Dependency dependency, Lazy<PowerUI.WarningsUI> lazy) {
        dependency.mWarningsUI = lazy;
    }

    public static void injectMLightBarController(Dependency dependency, Lazy<LightBarController> lazy) {
        dependency.mLightBarController = lazy;
    }

    public static void injectMIWindowManager(Dependency dependency, Lazy<IWindowManager> lazy) {
        dependency.mIWindowManager = lazy;
    }

    public static void injectMOverviewProxyService(Dependency dependency, Lazy<OverviewProxyService> lazy) {
        dependency.mOverviewProxyService = lazy;
    }

    public static void injectMNavBarModeController(Dependency dependency, Lazy<NavigationModeController> lazy) {
        dependency.mNavBarModeController = lazy;
    }

    public static void injectMEnhancedEstimates(Dependency dependency, Lazy<EnhancedEstimates> lazy) {
        dependency.mEnhancedEstimates = lazy;
    }

    public static void injectMVibratorHelper(Dependency dependency, Lazy<VibratorHelper> lazy) {
        dependency.mVibratorHelper = lazy;
    }

    public static void injectMIStatusBarService(Dependency dependency, Lazy<IStatusBarService> lazy) {
        dependency.mIStatusBarService = lazy;
    }

    public static void injectMDisplayMetrics(Dependency dependency, Lazy<DisplayMetrics> lazy) {
        dependency.mDisplayMetrics = lazy;
    }

    public static void injectMLockscreenGestureLogger(Dependency dependency, Lazy<LockscreenGestureLogger> lazy) {
        dependency.mLockscreenGestureLogger = lazy;
    }

    public static void injectMKeyguardEnvironment(Dependency dependency, Lazy<NotificationData.KeyguardEnvironment> lazy) {
        dependency.mKeyguardEnvironment = lazy;
    }

    public static void injectMShadeController(Dependency dependency, Lazy<ShadeController> lazy) {
        dependency.mShadeController = lazy;
    }

    public static void injectMNotificationRemoteInputManagerCallback(Dependency dependency, Lazy<NotificationRemoteInputManager.Callback> lazy) {
        dependency.mNotificationRemoteInputManagerCallback = lazy;
    }

    public static void injectMInitController(Dependency dependency, Lazy<InitController> lazy) {
        dependency.mInitController = lazy;
    }

    public static void injectMAppOpsController(Dependency dependency, Lazy<AppOpsController> lazy) {
        dependency.mAppOpsController = lazy;
    }

    public static void injectMNavigationBarController(Dependency dependency, Lazy<NavigationBarController> lazy) {
        dependency.mNavigationBarController = lazy;
    }

    public static void injectMStatusBarStateController(Dependency dependency, Lazy<StatusBarStateController> lazy) {
        dependency.mStatusBarStateController = lazy;
    }

    public static void injectMNotificationLockscreenUserManager(Dependency dependency, Lazy<NotificationLockscreenUserManager> lazy) {
        dependency.mNotificationLockscreenUserManager = lazy;
    }

    public static void injectMNotificationGroupAlertTransferHelper(Dependency dependency, Lazy<NotificationGroupAlertTransferHelper> lazy) {
        dependency.mNotificationGroupAlertTransferHelper = lazy;
    }

    public static void injectMNotificationGroupManager(Dependency dependency, Lazy<NotificationGroupManager> lazy) {
        dependency.mNotificationGroupManager = lazy;
    }

    public static void injectMVisualStabilityManager(Dependency dependency, Lazy<VisualStabilityManager> lazy) {
        dependency.mVisualStabilityManager = lazy;
    }

    public static void injectMNotificationGutsManager(Dependency dependency, Lazy<NotificationGutsManager> lazy) {
        dependency.mNotificationGutsManager = lazy;
    }

    public static void injectMNotificationMediaManager(Dependency dependency, Lazy<NotificationMediaManager> lazy) {
        dependency.mNotificationMediaManager = lazy;
    }

    public static void injectMAmbientPulseManager(Dependency dependency, Lazy<AmbientPulseManager> lazy) {
        dependency.mAmbientPulseManager = lazy;
    }

    public static void injectMNotificationBlockingHelperManager(Dependency dependency, Lazy<NotificationBlockingHelperManager> lazy) {
        dependency.mNotificationBlockingHelperManager = lazy;
    }

    public static void injectMNotificationRemoteInputManager(Dependency dependency, Lazy<NotificationRemoteInputManager> lazy) {
        dependency.mNotificationRemoteInputManager = lazy;
    }

    public static void injectMSmartReplyConstants(Dependency dependency, Lazy<SmartReplyConstants> lazy) {
        dependency.mSmartReplyConstants = lazy;
    }

    public static void injectMNotificationListener(Dependency dependency, Lazy<NotificationListener> lazy) {
        dependency.mNotificationListener = lazy;
    }

    public static void injectMNotificationLogger(Dependency dependency, Lazy<NotificationLogger> lazy) {
        dependency.mNotificationLogger = lazy;
    }

    public static void injectMNotificationViewHierarchyManager(Dependency dependency, Lazy<NotificationViewHierarchyManager> lazy) {
        dependency.mNotificationViewHierarchyManager = lazy;
    }

    public static void injectMNotificationFilter(Dependency dependency, Lazy<NotificationFilter> lazy) {
        dependency.mNotificationFilter = lazy;
    }

    public static void injectMNotificationInterruptionStateProvider(Dependency dependency, Lazy<NotificationInterruptionStateProvider> lazy) {
        dependency.mNotificationInterruptionStateProvider = lazy;
    }

    public static void injectMKeyguardDismissUtil(Dependency dependency, Lazy<KeyguardDismissUtil> lazy) {
        dependency.mKeyguardDismissUtil = lazy;
    }

    public static void injectMSmartReplyController(Dependency dependency, Lazy<SmartReplyController> lazy) {
        dependency.mSmartReplyController = lazy;
    }

    public static void injectMRemoteInputQuickSettingsDisabler(Dependency dependency, Lazy<RemoteInputQuickSettingsDisabler> lazy) {
        dependency.mRemoteInputQuickSettingsDisabler = lazy;
    }

    public static void injectMBubbleController(Dependency dependency, Lazy<BubbleController> lazy) {
        dependency.mBubbleController = lazy;
    }

    public static void injectMNotificationEntryManager(Dependency dependency, Lazy<NotificationEntryManager> lazy) {
        dependency.mNotificationEntryManager = lazy;
    }

    public static void injectMNotificationAlertingManager(Dependency dependency, Lazy<NotificationAlertingManager> lazy) {
        dependency.mNotificationAlertingManager = lazy;
    }

    public static void injectMSensorPrivacyManager(Dependency dependency, Lazy<SensorPrivacyManager> lazy) {
        dependency.mSensorPrivacyManager = lazy;
    }

    public static void injectMAutoHideController(Dependency dependency, Lazy<AutoHideController> lazy) {
        dependency.mAutoHideController = lazy;
    }

    public static void injectMForegroundServiceNotificationListener(Dependency dependency, Lazy<ForegroundServiceNotificationListener> lazy) {
        dependency.mForegroundServiceNotificationListener = lazy;
    }

    public static void injectMBgLooper(Dependency dependency, Lazy<Looper> lazy) {
        dependency.mBgLooper = lazy;
    }

    public static void injectMBgHandler(Dependency dependency, Lazy<Handler> lazy) {
        dependency.mBgHandler = lazy;
    }

    public static void injectMQsBgLooper(Dependency dependency, Lazy<Looper> lazy) {
        dependency.mQsBgLooper = lazy;
    }

    public static void injectMMainHandler(Dependency dependency, Lazy<Handler> lazy) {
        dependency.mMainHandler = lazy;
    }

    public static void injectMTimeTickHandler(Dependency dependency, Lazy<Handler> lazy) {
        dependency.mTimeTickHandler = lazy;
    }

    public static void injectMLeakReportEmail(Dependency dependency, Lazy<String> lazy) {
        dependency.mLeakReportEmail = lazy;
    }

    public static void injectMClockManager(Dependency dependency, Lazy<ClockManager> lazy) {
        dependency.mClockManager = lazy;
    }

    public static void injectMActivityManagerWrapper(Dependency dependency, Lazy<ActivityManagerWrapper> lazy) {
        dependency.mActivityManagerWrapper = lazy;
    }

    public static void injectMDevicePolicyManagerWrapper(Dependency dependency, Lazy<DevicePolicyManagerWrapper> lazy) {
        dependency.mDevicePolicyManagerWrapper = lazy;
    }

    public static void injectMPackageManagerWrapper(Dependency dependency, Lazy<PackageManagerWrapper> lazy) {
        dependency.mPackageManagerWrapper = lazy;
    }

    public static void injectMSensorPrivacyController(Dependency dependency, Lazy<SensorPrivacyController> lazy) {
        dependency.mSensorPrivacyController = lazy;
    }

    public static void injectMDumpController(Dependency dependency, Lazy<DumpController> lazy) {
        dependency.mDumpController = lazy;
    }

    public static void injectMDockManager(Dependency dependency, Lazy<DockManager> lazy) {
        dependency.mDockManager = lazy;
    }

    public static void injectMChannelEditorDialogController(Dependency dependency, Lazy<ChannelEditorDialogController> lazy) {
        dependency.mChannelEditorDialogController = lazy;
    }

    public static void injectMINotificationManager(Dependency dependency, Lazy<INotificationManager> lazy) {
        dependency.mINotificationManager = lazy;
    }

    public static void injectMFalsingManager(Dependency dependency, Lazy<FalsingManager> lazy) {
        dependency.mFalsingManager = lazy;
    }
}
