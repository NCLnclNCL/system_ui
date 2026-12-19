package com.android.systemui.statusbar.policy;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class RotationLockControllerImpl_Factory implements Factory<RotationLockControllerImpl> {
    private final Provider<Context> contextProvider;

    public RotationLockControllerImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public RotationLockControllerImpl get() {
        return new RotationLockControllerImpl(this.contextProvider.get());
    }

    public static RotationLockControllerImpl_Factory create(Provider<Context> provider) {
        return new RotationLockControllerImpl_Factory(provider);
    }
}
