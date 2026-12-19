package com.android.keyguard;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.statusbar.policy.ConfigurationController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes.dex */
public final class KeyguardMessageArea_Factory implements Factory<KeyguardMessageArea> {
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<ConfigurationController> configurationControllerProvider;
    private final Provider<Context> contextProvider;

    public KeyguardMessageArea_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ConfigurationController> provider3) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.configurationControllerProvider = provider3;
    }

    @Override // javax.inject.Provider
    public KeyguardMessageArea get() {
        return new KeyguardMessageArea(this.contextProvider.get(), this.attrsProvider.get(), this.configurationControllerProvider.get());
    }

    public static KeyguardMessageArea_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ConfigurationController> provider3) {
        return new KeyguardMessageArea_Factory(provider, provider2, provider3);
    }
}
