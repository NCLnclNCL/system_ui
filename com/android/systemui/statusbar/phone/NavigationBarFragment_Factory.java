package com.android.systemui.statusbar.phone;

import com.android.internal.logging.MetricsLogger;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.statusbar.policy.AccessibilityManagerWrapper;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NavigationBarFragment_Factory implements Factory<NavigationBarFragment> {
    private final Provider<AccessibilityManagerWrapper> accessibilityManagerWrapperProvider;
    private final Provider<AssistManager> assistManagerProvider;
    private final Provider<DeviceProvisionedController> deviceProvisionedControllerProvider;
    private final Provider<MetricsLogger> metricsLoggerProvider;
    private final Provider<NavigationModeController> navigationModeControllerProvider;
    private final Provider<OverviewProxyService> overviewProxyServiceProvider;
    private final Provider<StatusBarStateController> statusBarStateControllerProvider;

    public NavigationBarFragment_Factory(Provider<AccessibilityManagerWrapper> provider, Provider<DeviceProvisionedController> provider2, Provider<MetricsLogger> provider3, Provider<AssistManager> provider4, Provider<OverviewProxyService> provider5, Provider<NavigationModeController> provider6, Provider<StatusBarStateController> provider7) {
        this.accessibilityManagerWrapperProvider = provider;
        this.deviceProvisionedControllerProvider = provider2;
        this.metricsLoggerProvider = provider3;
        this.assistManagerProvider = provider4;
        this.overviewProxyServiceProvider = provider5;
        this.navigationModeControllerProvider = provider6;
        this.statusBarStateControllerProvider = provider7;
    }

    @Override // javax.inject.Provider
    public NavigationBarFragment get() {
        return new NavigationBarFragment(this.accessibilityManagerWrapperProvider.get(), this.deviceProvisionedControllerProvider.get(), this.metricsLoggerProvider.get(), this.assistManagerProvider.get(), this.overviewProxyServiceProvider.get(), this.navigationModeControllerProvider.get(), this.statusBarStateControllerProvider.get());
    }

    public static NavigationBarFragment_Factory create(Provider<AccessibilityManagerWrapper> provider, Provider<DeviceProvisionedController> provider2, Provider<MetricsLogger> provider3, Provider<AssistManager> provider4, Provider<OverviewProxyService> provider5, Provider<NavigationModeController> provider6, Provider<StatusBarStateController> provider7) {
        return new NavigationBarFragment_Factory(provider, provider2, provider3, provider4, provider5, provider6, provider7);
    }
}
