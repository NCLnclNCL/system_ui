package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class LockTile_Factory implements Factory<LockTile> {
    private final Provider<QSHost> hostProvider;

    public LockTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public LockTile get() {
        return new LockTile(this.hostProvider.get());
    }

    public static LockTile_Factory create(Provider<QSHost> provider) {
        return new LockTile_Factory(provider);
    }
}
