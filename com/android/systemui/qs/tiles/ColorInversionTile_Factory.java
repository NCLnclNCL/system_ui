package com.android.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorInversionTile_Factory implements Factory<ColorInversionTile> {
    private final Provider<QSHost> hostProvider;

    public ColorInversionTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public ColorInversionTile get() {
        return new ColorInversionTile(this.hostProvider.get());
    }

    public static ColorInversionTile_Factory create(Provider<QSHost> provider) {
        return new ColorInversionTile_Factory(provider);
    }
}
