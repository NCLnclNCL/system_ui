package com.android.systemui;

import android.content.Context;
import com.android.systemui.shared.plugins.PluginManager;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvidePluginManagerFactory implements Factory<PluginManager> {
    private final Provider<Context> contextProvider;
    private final DependencyProvider module;

    public DependencyProvider_ProvidePluginManagerFactory(DependencyProvider dependencyProvider, Provider<Context> provider) {
        this.module = dependencyProvider;
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public PluginManager get() {
        return (PluginManager) Preconditions.checkNotNull(this.module.providePluginManager(this.contextProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvidePluginManagerFactory create(DependencyProvider dependencyProvider, Provider<Context> provider) {
        return new DependencyProvider_ProvidePluginManagerFactory(dependencyProvider, provider);
    }

    public static PluginManager proxyProvidePluginManager(DependencyProvider dependencyProvider, Context context) {
        return (PluginManager) Preconditions.checkNotNull(dependencyProvider.providePluginManager(context), "Cannot return null from a non-@Nullable @Provides method");
    }
}
