package com.coloros.systemui.volume;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorVolumeDialogControllerImpl_Factory implements Factory<ColorVolumeDialogControllerImpl> {
    private final Provider<Context> contextProvider;

    public ColorVolumeDialogControllerImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public ColorVolumeDialogControllerImpl get() {
        return new ColorVolumeDialogControllerImpl(this.contextProvider.get());
    }

    public static ColorVolumeDialogControllerImpl_Factory create(Provider<Context> provider) {
        return new ColorVolumeDialogControllerImpl_Factory(provider);
    }
}
