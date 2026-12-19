package com.android.systemui;

import android.content.Context;
import android.hardware.display.NightDisplayListener;
import android.os.Handler;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideNightDisplayListenerFactory implements Factory<NightDisplayListener> {
    private final Provider<Handler> bgHandlerProvider;
    private final Provider<Context> contextProvider;
    private final DependencyProvider module;

    public DependencyProvider_ProvideNightDisplayListenerFactory(DependencyProvider dependencyProvider, Provider<Context> provider, Provider<Handler> provider2) {
        this.module = dependencyProvider;
        this.contextProvider = provider;
        this.bgHandlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public NightDisplayListener get() {
        return (NightDisplayListener) Preconditions.checkNotNull(this.module.provideNightDisplayListener(this.contextProvider.get(), this.bgHandlerProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideNightDisplayListenerFactory create(DependencyProvider dependencyProvider, Provider<Context> provider, Provider<Handler> provider2) {
        return new DependencyProvider_ProvideNightDisplayListenerFactory(dependencyProvider, provider, provider2);
    }

    public static NightDisplayListener proxyProvideNightDisplayListener(DependencyProvider dependencyProvider, Context context, Handler handler) {
        return (NightDisplayListener) Preconditions.checkNotNull(dependencyProvider.provideNightDisplayListener(context, handler), "Cannot return null from a non-@Nullable @Provides method");
    }
}
