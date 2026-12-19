package com.android.systemui.statusbar.policy;

import android.content.Context;
import android.os.Handler;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DeviceProvisionedControllerImpl_Factory implements Factory<DeviceProvisionedControllerImpl> {
    private final Provider<Context> contextProvider;
    private final Provider<Handler> mainHandlerProvider;

    public DeviceProvisionedControllerImpl_Factory(Provider<Context> provider, Provider<Handler> provider2) {
        this.contextProvider = provider;
        this.mainHandlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public DeviceProvisionedControllerImpl get() {
        return new DeviceProvisionedControllerImpl(this.contextProvider.get(), this.mainHandlerProvider.get());
    }

    public static DeviceProvisionedControllerImpl_Factory create(Provider<Context> provider, Provider<Handler> provider2) {
        return new DeviceProvisionedControllerImpl_Factory(provider, provider2);
    }
}
