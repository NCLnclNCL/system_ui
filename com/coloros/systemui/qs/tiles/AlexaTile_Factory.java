package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class AlexaTile_Factory implements Factory<AlexaTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;

    public AlexaTile_Factory(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        this.hostProvider = provider;
        this.activityStarterProvider = provider2;
    }

    @Override // javax.inject.Provider
    public AlexaTile get() {
        return new AlexaTile(this.hostProvider.get(), this.activityStarterProvider.get());
    }

    public static AlexaTile_Factory create(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        return new AlexaTile_Factory(provider, provider2);
    }
}
