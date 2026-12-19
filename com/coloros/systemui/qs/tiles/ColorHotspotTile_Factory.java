package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.DataSaverController;
import com.android.systemui.statusbar.policy.HotspotController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorHotspotTile_Factory implements Factory<ColorHotspotTile> {
    private final Provider<DataSaverController> dataSaverControllerProvider;
    private final Provider<QSHost> hostProvider;
    private final Provider<HotspotController> hotspotControllerProvider;

    public ColorHotspotTile_Factory(Provider<QSHost> provider, Provider<HotspotController> provider2, Provider<DataSaverController> provider3) {
        this.hostProvider = provider;
        this.hotspotControllerProvider = provider2;
        this.dataSaverControllerProvider = provider3;
    }

    @Override // javax.inject.Provider
    public ColorHotspotTile get() {
        return new ColorHotspotTile(this.hostProvider.get(), this.hotspotControllerProvider.get(), this.dataSaverControllerProvider.get());
    }

    public static ColorHotspotTile_Factory create(Provider<QSHost> provider, Provider<HotspotController> provider2, Provider<DataSaverController> provider3) {
        return new ColorHotspotTile_Factory(provider, provider2, provider3);
    }
}
