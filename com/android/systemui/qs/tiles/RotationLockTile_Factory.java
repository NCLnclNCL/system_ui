package com.android.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.RotationLockController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class RotationLockTile_Factory implements Factory<RotationLockTile> {
    private final Provider<QSHost> hostProvider;
    private final Provider<RotationLockController> rotationLockControllerProvider;

    public RotationLockTile_Factory(Provider<QSHost> provider, Provider<RotationLockController> provider2) {
        this.hostProvider = provider;
        this.rotationLockControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public RotationLockTile get() {
        return new RotationLockTile(this.hostProvider.get(), this.rotationLockControllerProvider.get());
    }

    public static RotationLockTile_Factory create(Provider<QSHost> provider, Provider<RotationLockController> provider2) {
        return new RotationLockTile_Factory(provider, provider2);
    }
}
