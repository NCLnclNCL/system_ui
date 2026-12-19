package com.android.systemui.statusbar.policy;

import android.content.Context;
import android.os.Handler;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class HotspotControllerImpl_Factory implements Factory<HotspotControllerImpl> {
    private final Provider<Context> contextProvider;
    private final Provider<Handler> mainHandlerProvider;

    public HotspotControllerImpl_Factory(Provider<Context> provider, Provider<Handler> provider2) {
        this.contextProvider = provider;
        this.mainHandlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public HotspotControllerImpl get() {
        return new HotspotControllerImpl(this.contextProvider.get(), this.mainHandlerProvider.get());
    }

    public static HotspotControllerImpl_Factory create(Provider<Context> provider, Provider<Handler> provider2) {
        return new HotspotControllerImpl_Factory(provider, provider2);
    }
}
