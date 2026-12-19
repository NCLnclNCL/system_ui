package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class WechatPayTile_Factory implements Factory<WechatPayTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;

    public WechatPayTile_Factory(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        this.hostProvider = provider;
        this.activityStarterProvider = provider2;
    }

    @Override // javax.inject.Provider
    public WechatPayTile get() {
        return new WechatPayTile(this.hostProvider.get(), this.activityStarterProvider.get());
    }

    public static WechatPayTile_Factory create(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        return new WechatPayTile_Factory(provider, provider2);
    }
}
