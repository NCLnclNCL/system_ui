package com.coloros.systemui.qs.tiles;

import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SmallScreenTile_Factory implements Factory<SmallScreenTile> {
    private final Provider<QSHost> hostProvider;
    private final Provider<KeyguardMonitor> keyguardMonitorProvider;

    public SmallScreenTile_Factory(Provider<QSHost> provider, Provider<KeyguardMonitor> provider2) {
        this.hostProvider = provider;
        this.keyguardMonitorProvider = provider2;
    }

    @Override // javax.inject.Provider
    public SmallScreenTile get() {
        return new SmallScreenTile(this.hostProvider.get(), this.keyguardMonitorProvider.get());
    }

    public static SmallScreenTile_Factory create(Provider<QSHost> provider, Provider<KeyguardMonitor> provider2) {
        return new SmallScreenTile_Factory(provider, provider2);
    }
}
