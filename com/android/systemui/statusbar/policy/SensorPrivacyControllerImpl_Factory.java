package com.android.systemui.statusbar.policy;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SensorPrivacyControllerImpl_Factory implements Factory<SensorPrivacyControllerImpl> {
    private final Provider<Context> contextProvider;

    public SensorPrivacyControllerImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public SensorPrivacyControllerImpl get() {
        return new SensorPrivacyControllerImpl(this.contextProvider.get());
    }

    public static SensorPrivacyControllerImpl_Factory create(Provider<Context> provider) {
        return new SensorPrivacyControllerImpl_Factory(provider);
    }
}
