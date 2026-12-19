package com.android.systemui.statusbar.notification.row;

import android.content.Context;
import com.android.systemui.statusbar.notification.VisualStabilityManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationGutsManager_Factory implements Factory<NotificationGutsManager> {
    private final Provider<Context> contextProvider;
    private final Provider<VisualStabilityManager> visualStabilityManagerProvider;

    public NotificationGutsManager_Factory(Provider<Context> provider, Provider<VisualStabilityManager> provider2) {
        this.contextProvider = provider;
        this.visualStabilityManagerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public NotificationGutsManager get() {
        return new NotificationGutsManager(this.contextProvider.get(), this.visualStabilityManagerProvider.get());
    }

    public static NotificationGutsManager_Factory create(Provider<Context> provider, Provider<VisualStabilityManager> provider2) {
        return new NotificationGutsManager_Factory(provider, provider2);
    }
}
