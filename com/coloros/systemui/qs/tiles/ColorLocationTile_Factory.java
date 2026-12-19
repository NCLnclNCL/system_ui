package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.LocationController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorLocationTile_Factory implements Factory<ColorLocationTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;
    private final Provider<KeyguardMonitor> keyguardMonitorProvider;
    private final Provider<LocationController> locationControllerProvider;

    public ColorLocationTile_Factory(Provider<QSHost> provider, Provider<LocationController> provider2, Provider<KeyguardMonitor> provider3, Provider<ActivityStarter> provider4) {
        this.hostProvider = provider;
        this.locationControllerProvider = provider2;
        this.keyguardMonitorProvider = provider3;
        this.activityStarterProvider = provider4;
    }

    @Override // javax.inject.Provider
    public ColorLocationTile get() {
        return new ColorLocationTile(this.hostProvider.get(), this.locationControllerProvider.get(), this.keyguardMonitorProvider.get(), this.activityStarterProvider.get());
    }

    public static ColorLocationTile_Factory create(Provider<QSHost> provider, Provider<LocationController> provider2, Provider<KeyguardMonitor> provider3, Provider<ActivityStarter> provider4) {
        return new ColorLocationTile_Factory(provider, provider2, provider3, provider4);
    }
}
