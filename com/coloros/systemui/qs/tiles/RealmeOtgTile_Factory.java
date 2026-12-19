package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class RealmeOtgTile_Factory implements Factory<RealmeOtgTile> {
    private final Provider<QSHost> hostProvider;

    public RealmeOtgTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public RealmeOtgTile get() {
        return new RealmeOtgTile(this.hostProvider.get());
    }

    public static RealmeOtgTile_Factory create(Provider<QSHost> provider) {
        return new RealmeOtgTile_Factory(provider);
    }
}
