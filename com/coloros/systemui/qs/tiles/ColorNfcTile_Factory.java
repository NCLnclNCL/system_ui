package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorNfcTile_Factory implements Factory<ColorNfcTile> {
    private final Provider<QSHost> hostProvider;

    public ColorNfcTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public ColorNfcTile get() {
        return new ColorNfcTile(this.hostProvider.get());
    }

    public static ColorNfcTile_Factory create(Provider<QSHost> provider) {
        return new ColorNfcTile_Factory(provider);
    }
}
