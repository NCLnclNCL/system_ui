package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.RotationLockController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorRotationLockTile_Factory implements Factory<ColorRotationLockTile> {
    private final Provider<QSHost> hostProvider;
    private final Provider<RotationLockController> rotationLockControllerProvider;

    public ColorRotationLockTile_Factory(Provider<QSHost> provider, Provider<RotationLockController> provider2) {
        this.hostProvider = provider;
        this.rotationLockControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public ColorRotationLockTile get() {
        return new ColorRotationLockTile(this.hostProvider.get(), this.rotationLockControllerProvider.get());
    }

    public static ColorRotationLockTile_Factory create(Provider<QSHost> provider, Provider<RotationLockController> provider2) {
        return new ColorRotationLockTile_Factory(provider, provider2);
    }
}
