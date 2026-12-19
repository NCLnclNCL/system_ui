package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ChildrenModeTile_Factory implements Factory<ChildrenModeTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<QSHost> hostProvider;
    private final Provider<KeyguardMonitor> keyguardMonitorProvider;

    public ChildrenModeTile_Factory(Provider<QSHost> provider, Provider<KeyguardMonitor> provider2, Provider<ActivityStarter> provider3) {
        this.hostProvider = provider;
        this.keyguardMonitorProvider = provider2;
        this.activityStarterProvider = provider3;
    }

    @Override // javax.inject.Provider
    public ChildrenModeTile get() {
        return new ChildrenModeTile(this.hostProvider.get(), this.keyguardMonitorProvider.get(), this.activityStarterProvider.get());
    }

    public static ChildrenModeTile_Factory create(Provider<QSHost> provider, Provider<KeyguardMonitor> provider2, Provider<ActivityStarter> provider3) {
        return new ChildrenModeTile_Factory(provider, provider2, provider3);
    }
}
