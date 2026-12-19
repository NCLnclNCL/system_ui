package com.android.systemui;

import android.os.Handler;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideMainHandlerFactory implements Factory<Handler> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideMainHandlerFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public Handler get() {
        return (Handler) Preconditions.checkNotNull(this.module.provideMainHandler(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideMainHandlerFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideMainHandlerFactory(dependencyProvider);
    }

    public static Handler proxyProvideMainHandler(DependencyProvider dependencyProvider) {
        return (Handler) Preconditions.checkNotNull(dependencyProvider.provideMainHandler(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
