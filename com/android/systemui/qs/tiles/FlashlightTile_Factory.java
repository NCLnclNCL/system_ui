package com.android.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.FlashlightController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class FlashlightTile_Factory implements Factory<FlashlightTile> {
    private final Provider<FlashlightController> flashlightControllerProvider;
    private final Provider<QSHost> hostProvider;

    public FlashlightTile_Factory(Provider<QSHost> provider, Provider<FlashlightController> provider2) {
        this.hostProvider = provider;
        this.flashlightControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public FlashlightTile get() {
        return new FlashlightTile(this.hostProvider.get(), this.flashlightControllerProvider.get());
    }

    public static FlashlightTile_Factory create(Provider<QSHost> provider, Provider<FlashlightController> provider2) {
        return new FlashlightTile_Factory(provider, provider2);
    }
}
