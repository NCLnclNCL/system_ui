package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class BlackScreenTile_Factory implements Factory<BlackScreenTile> {
    private final Provider<QSHost> hostProvider;

    public BlackScreenTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public BlackScreenTile get() {
        return new BlackScreenTile(this.hostProvider.get());
    }

    public static BlackScreenTile_Factory create(Provider<QSHost> provider) {
        return new BlackScreenTile_Factory(provider);
    }
}
