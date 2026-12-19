package com.android.systemui.statusbar.policy;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class KeyguardMonitorImpl_Factory implements Factory<KeyguardMonitorImpl> {
    private final Provider<Context> contextProvider;

    public KeyguardMonitorImpl_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public KeyguardMonitorImpl get() {
        return new KeyguardMonitorImpl(this.contextProvider.get());
    }

    public static KeyguardMonitorImpl_Factory create(Provider<Context> provider) {
        return new KeyguardMonitorImpl_Factory(provider);
    }
}
