package com.android.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.BatteryController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class UiModeNightTile_Factory implements Factory<UiModeNightTile> {
    private final Provider<BatteryController> batteryControllerProvider;
    private final Provider<ConfigurationController> configurationControllerProvider;
    private final Provider<QSHost> hostProvider;

    public UiModeNightTile_Factory(Provider<QSHost> provider, Provider<ConfigurationController> provider2, Provider<BatteryController> provider3) {
        this.hostProvider = provider;
        this.configurationControllerProvider = provider2;
        this.batteryControllerProvider = provider3;
    }

    @Override // javax.inject.Provider
    public UiModeNightTile get() {
        return new UiModeNightTile(this.hostProvider.get(), this.configurationControllerProvider.get(), this.batteryControllerProvider.get());
    }

    public static UiModeNightTile_Factory create(Provider<QSHost> provider, Provider<ConfigurationController> provider2, Provider<BatteryController> provider3) {
        return new UiModeNightTile_Factory(provider, provider2, provider3);
    }
}
