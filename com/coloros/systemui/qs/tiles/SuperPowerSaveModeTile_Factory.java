package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SuperPowerSaveModeTile_Factory implements Factory<SuperPowerSaveModeTile> {
    private final Provider<QSHost> arg0Provider;

    public SuperPowerSaveModeTile_Factory(Provider<QSHost> provider) {
        this.arg0Provider = provider;
    }

    @Override // javax.inject.Provider
    public SuperPowerSaveModeTile get() {
        return new SuperPowerSaveModeTile(this.arg0Provider.get());
    }

    public static SuperPowerSaveModeTile_Factory create(Provider<QSHost> provider) {
        return new SuperPowerSaveModeTile_Factory(provider);
    }
}
