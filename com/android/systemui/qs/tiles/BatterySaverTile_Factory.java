package com.android.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.BatteryController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class BatterySaverTile_Factory implements Factory<BatterySaverTile> {
    private final Provider<BatteryController> batteryControllerProvider;
    private final Provider<QSHost> hostProvider;

    public BatterySaverTile_Factory(Provider<QSHost> provider, Provider<BatteryController> provider2) {
        this.hostProvider = provider;
        this.batteryControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public BatterySaverTile get() {
        return new BatterySaverTile(this.hostProvider.get(), this.batteryControllerProvider.get());
    }

    public static BatterySaverTile_Factory create(Provider<QSHost> provider, Provider<BatteryController> provider2) {
        return new BatterySaverTile_Factory(provider, provider2);
    }
}
