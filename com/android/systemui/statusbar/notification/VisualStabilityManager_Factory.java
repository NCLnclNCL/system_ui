package com.android.systemui.statusbar.notification;

import android.os.Handler;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class VisualStabilityManager_Factory implements Factory<VisualStabilityManager> {
    private final Provider<Handler> handlerProvider;
    private final Provider<NotificationEntryManager> notificationEntryManagerProvider;

    public VisualStabilityManager_Factory(Provider<NotificationEntryManager> provider, Provider<Handler> provider2) {
        this.notificationEntryManagerProvider = provider;
        this.handlerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public VisualStabilityManager get() {
        return new VisualStabilityManager(this.notificationEntryManagerProvider.get(), this.handlerProvider.get());
    }

    public static VisualStabilityManager_Factory create(Provider<NotificationEntryManager> provider, Provider<Handler> provider2) {
        return new VisualStabilityManager_Factory(provider, provider2);
    }
}
