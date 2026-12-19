package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class RealmeRingerModeTile_Factory implements Factory<RealmeRingerModeTile> {
    private final Provider<QSHost> hostProvider;

    public RealmeRingerModeTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public RealmeRingerModeTile get() {
        return new RealmeRingerModeTile(this.hostProvider.get());
    }

    public static RealmeRingerModeTile_Factory create(Provider<QSHost> provider) {
        return new RealmeRingerModeTile_Factory(provider);
    }
}
