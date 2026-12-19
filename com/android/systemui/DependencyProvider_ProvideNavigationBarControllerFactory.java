package com.android.systemui;

import android.content.Context;
import android.os.Handler;
import com.android.systemui.statusbar.NavigationBarController;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideNavigationBarControllerFactory implements Factory<NavigationBarController> {
    private final Provider<Context> contextProvider;
    private final Provider<Handler> mainHandlerProvider;
    private final DependencyProvider module;

    public DependencyProvider_ProvideNavigationBarControllerFactory(DependencyProvider dependencyProvider, Provider<Context> provider, Provider<Handler> provider2) {
        this.module = dependencyProvider;
        this.contextProvider = provider;
        this.mainHandlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public NavigationBarController get() {
        return (NavigationBarController) Preconditions.checkNotNull(this.module.provideNavigationBarController(this.contextProvider.get(), this.mainHandlerProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideNavigationBarControllerFactory create(DependencyProvider dependencyProvider, Provider<Context> provider, Provider<Handler> provider2) {
        return new DependencyProvider_ProvideNavigationBarControllerFactory(dependencyProvider, provider, provider2);
    }

    public static NavigationBarController proxyProvideNavigationBarController(DependencyProvider dependencyProvider, Context context, Handler handler) {
        return (NavigationBarController) Preconditions.checkNotNull(dependencyProvider.provideNavigationBarController(context, handler), "Cannot return null from a non-@Nullable @Provides method");
    }
}
