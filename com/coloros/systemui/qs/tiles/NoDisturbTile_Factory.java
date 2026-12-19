package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NoDisturbTile_Factory implements Factory<NoDisturbTile> {
    private final Provider<QSHost> hostProvider;

    public NoDisturbTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public NoDisturbTile get() {
        return new NoDisturbTile(this.hostProvider.get());
    }

    public static NoDisturbTile_Factory create(Provider<QSHost> provider) {
        return new NoDisturbTile_Factory(provider);
    }
}
