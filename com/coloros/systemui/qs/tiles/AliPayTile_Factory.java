package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class AliPayTile_Factory implements Factory<AliPayTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;

    public AliPayTile_Factory(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        this.hostProvider = provider;
        this.activityStarterProvider = provider2;
    }

    @Override // javax.inject.Provider
    public AliPayTile get() {
        return new AliPayTile(this.hostProvider.get(), this.activityStarterProvider.get());
    }

    public static AliPayTile_Factory create(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        return new AliPayTile_Factory(provider, provider2);
    }
}
