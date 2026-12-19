package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.os.Handler;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class AutoHideController_Factory implements Factory<AutoHideController> {
    private final Provider<Context> contextProvider;
    private final Provider<Handler> handlerProvider;

    public AutoHideController_Factory(Provider<Context> provider, Provider<Handler> provider2) {
        this.contextProvider = provider;
        this.handlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public AutoHideController get() {
        return new AutoHideController(this.contextProvider.get(), this.handlerProvider.get());
    }

    public static AutoHideController_Factory create(Provider<Context> provider, Provider<Handler> provider2) {
        return new AutoHideController_Factory(provider, provider2);
    }
}
