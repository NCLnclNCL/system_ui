package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.phone.ManagedProfileController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorWorkModeTile_Factory implements Factory<ColorWorkModeTile> {
    private final Provider<QSHost> hostProvider;
    private final Provider<ManagedProfileController> managedProfileControllerProvider;

    public ColorWorkModeTile_Factory(Provider<QSHost> provider, Provider<ManagedProfileController> provider2) {
        this.hostProvider = provider;
        this.managedProfileControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public ColorWorkModeTile get() {
        return new ColorWorkModeTile(this.hostProvider.get(), this.managedProfileControllerProvider.get());
    }

    public static ColorWorkModeTile_Factory create(Provider<QSHost> provider, Provider<ManagedProfileController> provider2) {
        return new ColorWorkModeTile_Factory(provider, provider2);
    }
}
