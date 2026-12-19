package com.android.systemui;

import com.android.internal.logging.MetricsLogger;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideMetricsLoggerFactory implements Factory<MetricsLogger> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideMetricsLoggerFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public MetricsLogger get() {
        return (MetricsLogger) Preconditions.checkNotNull(this.module.provideMetricsLogger(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideMetricsLoggerFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideMetricsLoggerFactory(dependencyProvider);
    }

    public static MetricsLogger proxyProvideMetricsLogger(DependencyProvider dependencyProvider) {
        return (MetricsLogger) Preconditions.checkNotNull(dependencyProvider.provideMetricsLogger(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
