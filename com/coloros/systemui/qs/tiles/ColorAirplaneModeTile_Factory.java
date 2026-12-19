package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorAirplaneModeTile_Factory implements Factory<ColorAirplaneModeTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;

    public ColorAirplaneModeTile_Factory(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        this.hostProvider = provider;
        this.activityStarterProvider = provider2;
    }

    @Override // javax.inject.Provider
    public ColorAirplaneModeTile get() {
        return new ColorAirplaneModeTile(this.hostProvider.get(), this.activityStarterProvider.get());
    }

    public static ColorAirplaneModeTile_Factory create(Provider<QSHost> provider, Provider<ActivityStarter> provider2) {
        return new ColorAirplaneModeTile_Factory(provider, provider2);
    }
}
