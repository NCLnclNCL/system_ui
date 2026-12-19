package com.android.systemui;

import android.content.Context;
import android.os.Handler;
import com.android.systemui.statusbar.phone.AutoHideController;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideAutoHideControllerFactory implements Factory<AutoHideController> {
    private final Provider<Context> contextProvider;
    private final Provider<Handler> mainHandlerProvider;
    private final DependencyProvider module;

    public DependencyProvider_ProvideAutoHideControllerFactory(DependencyProvider dependencyProvider, Provider<Context> provider, Provider<Handler> provider2) {
        this.module = dependencyProvider;
        this.contextProvider = provider;
        this.mainHandlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public AutoHideController get() {
        return (AutoHideController) Preconditions.checkNotNull(this.module.provideAutoHideController(this.contextProvider.get(), this.mainHandlerProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideAutoHideControllerFactory create(DependencyProvider dependencyProvider, Provider<Context> provider, Provider<Handler> provider2) {
        return new DependencyProvider_ProvideAutoHideControllerFactory(dependencyProvider, provider, provider2);
    }

    public static AutoHideController proxyProvideAutoHideController(DependencyProvider dependencyProvider, Context context, Handler handler) {
        return (AutoHideController) Preconditions.checkNotNull(dependencyProvider.provideAutoHideController(context, handler), "Cannot return null from a non-@Nullable @Provides method");
    }
}
