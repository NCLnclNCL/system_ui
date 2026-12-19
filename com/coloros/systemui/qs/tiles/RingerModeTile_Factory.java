package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class RingerModeTile_Factory implements Factory<RingerModeTile> {
    private final Provider<QSHost> hostProvider;

    public RingerModeTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public RingerModeTile get() {
        return new RingerModeTile(this.hostProvider.get());
    }

    public static RingerModeTile_Factory create(Provider<QSHost> provider) {
        return new RingerModeTile_Factory(provider);
    }
}
