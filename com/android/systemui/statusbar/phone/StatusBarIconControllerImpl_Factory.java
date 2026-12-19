package com.android.systemui.statusbar.phone;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class StatusBarIconControllerImpl_Factory implements Factory<StatusBarIconControllerImpl> {
    private final Provider<Context> contextProvider;

    public StatusBarIconControllerImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public StatusBarIconControllerImpl get() {
        return new StatusBarIconControllerImpl(this.contextProvider.get());
    }

    public static StatusBarIconControllerImpl_Factory create(Provider<Context> provider) {
        return new StatusBarIconControllerImpl_Factory(provider);
    }
}
