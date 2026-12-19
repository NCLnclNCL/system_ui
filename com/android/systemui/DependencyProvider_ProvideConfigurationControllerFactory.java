package com.android.systemui;

import android.content.Context;
import com.android.systemui.statusbar.policy.ConfigurationController;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideConfigurationControllerFactory implements Factory<ConfigurationController> {
    private final Provider<Context> contextProvider;
    private final DependencyProvider module;

    public DependencyProvider_ProvideConfigurationControllerFactory(DependencyProvider dependencyProvider, Provider<Context> provider) {
        this.module = dependencyProvider;
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public ConfigurationController get() {
        return (ConfigurationController) Preconditions.checkNotNull(this.module.provideConfigurationController(this.contextProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideConfigurationControllerFactory create(DependencyProvider dependencyProvider, Provider<Context> provider) {
        return new DependencyProvider_ProvideConfigurationControllerFactory(dependencyProvider, provider);
    }

    public static ConfigurationController proxyProvideConfigurationController(DependencyProvider dependencyProvider, Context context) {
        return (ConfigurationController) Preconditions.checkNotNull(dependencyProvider.provideConfigurationController(context), "Cannot return null from a non-@Nullable @Provides method");
    }
}
