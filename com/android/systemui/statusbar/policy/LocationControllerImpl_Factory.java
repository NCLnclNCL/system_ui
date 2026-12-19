package com.android.systemui.statusbar.policy;

import android.content.Context;
import android.os.Looper;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class LocationControllerImpl_Factory implements Factory<LocationControllerImpl> {
    private final Provider<Looper> bgLooperProvider;
    private final Provider<Context> contextProvider;

    public LocationControllerImpl_Factory(Provider<Context> provider, Provider<Looper> provider2) {
        this.contextProvider = provider;
        this.bgLooperProvider = provider2;
    }

    @Override // javax.inject.Provider
    public LocationControllerImpl get() {
        return new LocationControllerImpl(this.contextProvider.get(), this.bgLooperProvider.get());
    }

    public static LocationControllerImpl_Factory create(Provider<Context> provider, Provider<Looper> provider2) {
        return new LocationControllerImpl_Factory(provider, provider2);
    }
}
