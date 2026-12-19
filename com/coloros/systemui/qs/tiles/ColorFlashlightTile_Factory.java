package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.FlashlightController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorFlashlightTile_Factory implements Factory<ColorFlashlightTile> {
    private final Provider<FlashlightController> flashlightControllerProvider;
    private final Provider<QSHost> hostProvider;

    public ColorFlashlightTile_Factory(Provider<QSHost> provider, Provider<FlashlightController> provider2) {
        this.hostProvider = provider;
        this.flashlightControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public ColorFlashlightTile get() {
        return new ColorFlashlightTile(this.hostProvider.get(), this.flashlightControllerProvider.get());
    }

    public static ColorFlashlightTile_Factory create(Provider<QSHost> provider, Provider<FlashlightController> provider2) {
        return new ColorFlashlightTile_Factory(provider, provider2);
    }
}
