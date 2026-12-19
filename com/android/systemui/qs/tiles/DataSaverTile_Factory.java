package com.android.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.NetworkController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DataSaverTile_Factory implements Factory<DataSaverTile> {
    private final Provider<QSHost> hostProvider;
    private final Provider<NetworkController> networkControllerProvider;

    public DataSaverTile_Factory(Provider<QSHost> provider, Provider<NetworkController> provider2) {
        this.hostProvider = provider;
        this.networkControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public DataSaverTile get() {
        return new DataSaverTile(this.hostProvider.get(), this.networkControllerProvider.get());
    }

    public static DataSaverTile_Factory create(Provider<QSHost> provider, Provider<NetworkController> provider2) {
        return new DataSaverTile_Factory(provider, provider2);
    }
}
