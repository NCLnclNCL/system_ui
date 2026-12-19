package com.android.systemui.statusbar;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class VibratorHelper_Factory implements Factory<VibratorHelper> {
    private final Provider<Context> contextProvider;

    public VibratorHelper_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public VibratorHelper get() {
        return new VibratorHelper(this.contextProvider.get());
    }

    public static VibratorHelper_Factory create(Provider<Context> provider) {
        return new VibratorHelper_Factory(provider);
    }
}
