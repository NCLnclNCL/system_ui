package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.BatteryController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorBatterySaverTile_Factory implements Factory<ColorBatterySaverTile> {
    private final Provider<BatteryController> batteryControllerProvider;
    private final Provider<QSHost> hostProvider;

    public ColorBatterySaverTile_Factory(Provider<QSHost> provider, Provider<BatteryController> provider2) {
        this.hostProvider = provider;
        this.batteryControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public ColorBatterySaverTile get() {
        return new ColorBatterySaverTile(this.hostProvider.get(), this.batteryControllerProvider.get());
    }

    public static ColorBatterySaverTile_Factory create(Provider<QSHost> provider, Provider<BatteryController> provider2) {
        return new ColorBatterySaverTile_Factory(provider, provider2);
    }
}
