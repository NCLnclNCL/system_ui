package com.android.systemui.statusbar.phone;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DarkIconDispatcherImpl_Factory implements Factory<DarkIconDispatcherImpl> {
    private final Provider<Context> contextProvider;

    public DarkIconDispatcherImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public DarkIconDispatcherImpl get() {
        return new DarkIconDispatcherImpl(this.contextProvider.get());
    }

    public static DarkIconDispatcherImpl_Factory create(Provider<Context> provider) {
        return new DarkIconDispatcherImpl_Factory(provider);
    }
}
