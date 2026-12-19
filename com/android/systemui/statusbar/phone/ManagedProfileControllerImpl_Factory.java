package com.android.systemui.statusbar.phone;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ManagedProfileControllerImpl_Factory implements Factory<ManagedProfileControllerImpl> {
    private final Provider<Context> contextProvider;

    public ManagedProfileControllerImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public ManagedProfileControllerImpl get() {
        return new ManagedProfileControllerImpl(this.contextProvider.get());
    }

    public static ManagedProfileControllerImpl_Factory create(Provider<Context> provider) {
        return new ManagedProfileControllerImpl_Factory(provider);
    }
}
