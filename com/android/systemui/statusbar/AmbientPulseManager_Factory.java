package com.android.systemui.statusbar;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class AmbientPulseManager_Factory implements Factory<AmbientPulseManager> {
    private final Provider<Context> contextProvider;

    public AmbientPulseManager_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public AmbientPulseManager get() {
        return new AmbientPulseManager(this.contextProvider.get());
    }

    public static AmbientPulseManager_Factory create(Provider<Context> provider) {
        return new AmbientPulseManager_Factory(provider);
    }
}
