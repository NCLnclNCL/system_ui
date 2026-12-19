package com.android.systemui;

import com.android.internal.statusbar.IStatusBarService;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideIStatusBarServiceFactory implements Factory<IStatusBarService> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideIStatusBarServiceFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public IStatusBarService get() {
        return (IStatusBarService) Preconditions.checkNotNull(this.module.provideIStatusBarService(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideIStatusBarServiceFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideIStatusBarServiceFactory(dependencyProvider);
    }

    public static IStatusBarService proxyProvideIStatusBarService(DependencyProvider dependencyProvider) {
        return (IStatusBarService) Preconditions.checkNotNull(dependencyProvider.provideIStatusBarService(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
