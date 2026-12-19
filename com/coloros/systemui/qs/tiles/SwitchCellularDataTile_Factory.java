package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SwitchCellularDataTile_Factory implements Factory<SwitchCellularDataTile> {
    private final Provider<QSHost> hostProvider;

    public SwitchCellularDataTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public SwitchCellularDataTile get() {
        return new SwitchCellularDataTile(this.hostProvider.get());
    }

    public static SwitchCellularDataTile_Factory create(Provider<QSHost> provider) {
        return new SwitchCellularDataTile_Factory(provider);
    }
}
