package com.android.systemui.statusbar;

import android.content.Context;
import android.os.Handler;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NavigationBarController_Factory implements Factory<NavigationBarController> {
    private final Provider<Context> contextProvider;
    private final Provider<Handler> handlerProvider;

    public NavigationBarController_Factory(Provider<Context> provider, Provider<Handler> provider2) {
        this.contextProvider = provider;
        this.handlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public NavigationBarController get() {
        return new NavigationBarController(this.contextProvider.get(), this.handlerProvider.get());
    }

    public static NavigationBarController_Factory create(Provider<Context> provider, Provider<Handler> provider2) {
        return new NavigationBarController_Factory(provider, provider2);
    }
}
