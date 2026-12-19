package com.android.systemui.util;

import android.content.Context;
import com.android.systemui.shared.plugins.PluginManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class AsyncSensorManager_Factory implements Factory<AsyncSensorManager> {
    private final Provider<Context> contextProvider;
    private final Provider<PluginManager> pluginManagerProvider;

    public AsyncSensorManager_Factory(Provider<Context> provider, Provider<PluginManager> provider2) {
        this.contextProvider = provider;
        this.pluginManagerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public AsyncSensorManager get() {
        return new AsyncSensorManager(this.contextProvider.get(), this.pluginManagerProvider.get());
    }

    public static AsyncSensorManager_Factory create(Provider<Context> provider, Provider<PluginManager> provider2) {
        return new AsyncSensorManager_Factory(provider, provider2);
    }
}
