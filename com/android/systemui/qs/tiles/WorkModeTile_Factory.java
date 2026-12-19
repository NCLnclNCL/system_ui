package com.android.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.phone.ManagedProfileController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class WorkModeTile_Factory implements Factory<WorkModeTile> {
    private final Provider<QSHost> hostProvider;
    private final Provider<ManagedProfileController> managedProfileControllerProvider;

    public WorkModeTile_Factory(Provider<QSHost> provider, Provider<ManagedProfileController> provider2) {
        this.hostProvider = provider;
        this.managedProfileControllerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public WorkModeTile get() {
        return new WorkModeTile(this.hostProvider.get(), this.managedProfileControllerProvider.get());
    }

    public static WorkModeTile_Factory create(Provider<QSHost> provider, Provider<ManagedProfileController> provider2) {
        return new WorkModeTile_Factory(provider, provider2);
    }
}
