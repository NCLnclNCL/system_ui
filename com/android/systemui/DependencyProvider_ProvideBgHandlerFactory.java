package com.android.systemui;

import android.os.Handler;
import android.os.Looper;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideBgHandlerFactory implements Factory<Handler> {
    private final Provider<Looper> bgLooperProvider;
    private final DependencyProvider module;

    public DependencyProvider_ProvideBgHandlerFactory(DependencyProvider dependencyProvider, Provider<Looper> provider) {
        this.module = dependencyProvider;
        this.bgLooperProvider = provider;
    }

    @Override // javax.inject.Provider
    public Handler get() {
        return (Handler) Preconditions.checkNotNull(this.module.provideBgHandler(this.bgLooperProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideBgHandlerFactory create(DependencyProvider dependencyProvider, Provider<Looper> provider) {
        return new DependencyProvider_ProvideBgHandlerFactory(dependencyProvider, provider);
    }

    public static Handler proxyProvideBgHandler(DependencyProvider dependencyProvider, Looper looper) {
        return (Handler) Preconditions.checkNotNull(dependencyProvider.provideBgHandler(looper), "Cannot return null from a non-@Nullable @Provides method");
    }
}
