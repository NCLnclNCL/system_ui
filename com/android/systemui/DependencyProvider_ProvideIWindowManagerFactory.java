package com.android.systemui;

import android.view.IWindowManager;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideIWindowManagerFactory implements Factory<IWindowManager> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideIWindowManagerFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public IWindowManager get() {
        return (IWindowManager) Preconditions.checkNotNull(this.module.provideIWindowManager(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideIWindowManagerFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideIWindowManagerFactory(dependencyProvider);
    }

    public static IWindowManager proxyProvideIWindowManager(DependencyProvider dependencyProvider) {
        return (IWindowManager) Preconditions.checkNotNull(dependencyProvider.provideIWindowManager(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
