package com.android.systemui.volume;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class VolumeDialogControllerImpl_Factory implements Factory<VolumeDialogControllerImpl> {
    private final Provider<Context> contextProvider;

    public VolumeDialogControllerImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public VolumeDialogControllerImpl get() {
        return new VolumeDialogControllerImpl(this.contextProvider.get());
    }

    public static VolumeDialogControllerImpl_Factory create(Provider<Context> provider) {
        return new VolumeDialogControllerImpl_Factory(provider);
    }
}
