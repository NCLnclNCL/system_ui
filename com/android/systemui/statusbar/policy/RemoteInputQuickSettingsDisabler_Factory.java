package com.android.systemui.statusbar.policy;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class RemoteInputQuickSettingsDisabler_Factory implements Factory<RemoteInputQuickSettingsDisabler> {
    private final Provider<ConfigurationController> configControllerProvider;
    private final Provider<Context> contextProvider;

    public RemoteInputQuickSettingsDisabler_Factory(Provider<Context> provider, Provider<ConfigurationController> provider2) {
        this.contextProvider = provider;
        this.configControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public RemoteInputQuickSettingsDisabler get() {
        return new RemoteInputQuickSettingsDisabler(this.contextProvider.get(), this.configControllerProvider.get());
    }

    public static RemoteInputQuickSettingsDisabler_Factory create(Provider<Context> provider, Provider<ConfigurationController> provider2) {
        return new RemoteInputQuickSettingsDisabler_Factory(provider, provider2);
    }
}
