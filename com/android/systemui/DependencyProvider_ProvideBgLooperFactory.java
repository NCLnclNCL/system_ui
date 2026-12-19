package com.android.systemui;

import android.os.Looper;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideBgLooperFactory implements Factory<Looper> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideBgLooperFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public Looper get() {
        return (Looper) Preconditions.checkNotNull(this.module.provideBgLooper(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideBgLooperFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideBgLooperFactory(dependencyProvider);
    }

    public static Looper proxyProvideBgLooper(DependencyProvider dependencyProvider) {
        return (Looper) Preconditions.checkNotNull(dependencyProvider.provideBgLooper(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
