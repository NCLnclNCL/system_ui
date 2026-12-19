package com.android.systemui.util.leak;

import com.android.systemui.qs.QSHost;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class GarbageMonitor_MemoryTile_Factory implements Factory<GarbageMonitor.MemoryTile> {
    private final Provider<QSHost> hostProvider;

    public GarbageMonitor_MemoryTile_Factory(Provider<QSHost> provider) {
        this.hostProvider = provider;
    }

    @Override // javax.inject.Provider
    public GarbageMonitor.MemoryTile get() {
        return new GarbageMonitor.MemoryTile(this.hostProvider.get());
    }

    public static GarbageMonitor_MemoryTile_Factory create(Provider<QSHost> provider) {
        return new GarbageMonitor_MemoryTile_Factory(provider);
    }
}
