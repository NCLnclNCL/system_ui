package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.ZenModeController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorDndTile_Factory implements Factory<ColorDndTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;
    private final Provider<ZenModeController> zenModeControllerProvider;

    public ColorDndTile_Factory(Provider<QSHost> provider, Provider<ZenModeController> provider2, Provider<ActivityStarter> provider3) {
        this.hostProvider = provider;
        this.zenModeControllerProvider = provider2;
        this.activityStarterProvider = provider3;
    }

    @Override // javax.inject.Provider
    public ColorDndTile get() {
        return new ColorDndTile(this.hostProvider.get(), this.zenModeControllerProvider.get(), this.activityStarterProvider.get());
    }

    public static ColorDndTile_Factory create(Provider<QSHost> provider, Provider<ZenModeController> provider2, Provider<ActivityStarter> provider3) {
        return new ColorDndTile_Factory(provider, provider2, provider3);
    }
}
