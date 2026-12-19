package com.android.systemui;

import com.android.systemui.shared.system.PackageManagerWrapper;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvidePackageManagerWrapperFactory implements Factory<PackageManagerWrapper> {
    private final DependencyProvider module;

    public DependencyProvider_ProvidePackageManagerWrapperFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public PackageManagerWrapper get() {
        return (PackageManagerWrapper) Preconditions.checkNotNull(this.module.providePackageManagerWrapper(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvidePackageManagerWrapperFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvidePackageManagerWrapperFactory(dependencyProvider);
    }

    public static PackageManagerWrapper proxyProvidePackageManagerWrapper(DependencyProvider dependencyProvider) {
        return (PackageManagerWrapper) Preconditions.checkNotNull(dependencyProvider.providePackageManagerWrapper(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
