package com.android.systemui;

import android.util.DisplayMetrics;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideDisplayMetricsFactory implements Factory<DisplayMetrics> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideDisplayMetricsFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public DisplayMetrics get() {
        return (DisplayMetrics) Preconditions.checkNotNull(this.module.provideDisplayMetrics(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideDisplayMetricsFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideDisplayMetricsFactory(dependencyProvider);
    }

    public static DisplayMetrics proxyProvideDisplayMetrics(DependencyProvider dependencyProvider) {
        return (DisplayMetrics) Preconditions.checkNotNull(dependencyProvider.provideDisplayMetrics(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
