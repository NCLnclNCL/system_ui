package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class GoogleNowTile_Factory implements Factory<GoogleNowTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;

    public GoogleNowTile_Factory(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        this.hostProvider = provider;
        this.activityStarterProvider = provider2;
    }

    @Override // javax.inject.Provider
    public GoogleNowTile get() {
        return new GoogleNowTile(this.hostProvider.get(), this.activityStarterProvider.get());
    }

    public static GoogleNowTile_Factory create(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        return new GoogleNowTile_Factory(provider, provider2);
    }
}
