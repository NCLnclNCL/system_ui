package com.android.systemui.classifier;

import android.content.Context;
import android.os.Handler;
import com.android.systemui.shared.plugins.PluginManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class FalsingManagerProxy_Factory implements Factory<FalsingManagerProxy> {
    private final Provider<Context> contextProvider;
    private final Provider<Handler> handlerProvider;
    private final Provider<PluginManager> pluginManagerProvider;

    public FalsingManagerProxy_Factory(Provider<Context> provider, Provider<PluginManager> provider2, Provider<Handler> provider3) {
        this.contextProvider = provider;
        this.pluginManagerProvider = provider2;
        this.handlerProvider = provider3;
    }

    @Override // javax.inject.Provider
    public FalsingManagerProxy get() {
        return new FalsingManagerProxy(this.contextProvider.get(), this.pluginManagerProvider.get(), this.handlerProvider.get());
    }

    public static FalsingManagerProxy_Factory create(Provider<Context> provider, Provider<PluginManager> provider2, Provider<Handler> provider3) {
        return new FalsingManagerProxy_Factory(provider, provider2, provider3);
    }

    public static FalsingManagerProxy newFalsingManagerProxy(Context context, PluginManager pluginManager, Handler handler) {
        return new FalsingManagerProxy(context, pluginManager, handler);
    }
}
