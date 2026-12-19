package com.android.systemui;

import com.android.systemui.shared.system.DevicePolicyManagerWrapper;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideDevicePolicyManagerWrapperFactory implements Factory<DevicePolicyManagerWrapper> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideDevicePolicyManagerWrapperFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public DevicePolicyManagerWrapper get() {
        return (DevicePolicyManagerWrapper) Preconditions.checkNotNull(this.module.provideDevicePolicyManagerWrapper(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideDevicePolicyManagerWrapperFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideDevicePolicyManagerWrapperFactory(dependencyProvider);
    }

    public static DevicePolicyManagerWrapper proxyProvideDevicePolicyManagerWrapper(DependencyProvider dependencyProvider) {
        return (DevicePolicyManagerWrapper) Preconditions.checkNotNull(dependencyProvider.provideDevicePolicyManagerWrapper(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
