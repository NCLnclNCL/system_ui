package com.android.systemui.plugins;

import com.android.systemui.shared.plugins.PluginManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class PluginDependencyProvider_Factory implements Factory<PluginDependencyProvider> {
    private final Provider<PluginManager> managerProvider;

    public PluginDependencyProvider_Factory(Provider<PluginManager> provider) {
        this.managerProvider = provider;
    }

    @Override // javax.inject.Provider
    public PluginDependencyProvider get() {
        return new PluginDependencyProvider(this.managerProvider.get());
    }

    public static PluginDependencyProvider_Factory create(Provider<PluginManager> provider) {
        return new PluginDependencyProvider_Factory(provider);
    }
}
