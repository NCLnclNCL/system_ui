package com.android.systemui.statusbar.phone;

import android.content.Context;
import com.android.systemui.UiOffloadThread;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NavigationModeController_Factory implements Factory<NavigationModeController> {
    private final Provider<Context> contextProvider;
    private final Provider<DeviceProvisionedController> deviceProvisionedControllerProvider;
    private final Provider<UiOffloadThread> uiOffloadThreadProvider;

    public NavigationModeController_Factory(Provider<Context> provider, Provider<DeviceProvisionedController> provider2, Provider<UiOffloadThread> provider3) {
        this.contextProvider = provider;
        this.deviceProvisionedControllerProvider = provider2;
        this.uiOffloadThreadProvider = provider3;
    }

    @Override // javax.inject.Provider
    public NavigationModeController get() {
        return new NavigationModeController(this.contextProvider.get(), this.deviceProvisionedControllerProvider.get(), this.uiOffloadThreadProvider.get());
    }

    public static NavigationModeController_Factory create(Provider<Context> provider, Provider<DeviceProvisionedController> provider2, Provider<UiOffloadThread> provider3) {
        return new NavigationModeController_Factory(provider, provider2, provider3);
    }
}
