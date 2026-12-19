package com.android.systemui;

import android.os.Looper;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideQsBgLooperFactory implements Factory<Looper> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideQsBgLooperFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public Looper get() {
        return (Looper) Preconditions.checkNotNull(this.module.provideQsBgLooper(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideQsBgLooperFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideQsBgLooperFactory(dependencyProvider);
    }

    public static Looper proxyProvideQsBgLooper(DependencyProvider dependencyProvider) {
        return (Looper) Preconditions.checkNotNull(dependencyProvider.provideQsBgLooper(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
