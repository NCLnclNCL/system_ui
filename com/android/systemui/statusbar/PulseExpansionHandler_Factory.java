package com.android.systemui.statusbar;

import android.content.Context;
import com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class PulseExpansionHandler_Factory implements Factory<PulseExpansionHandler> {
    private final Provider<Context> arg0Provider;
    private final Provider<NotificationWakeUpCoordinator> arg1Provider;

    public PulseExpansionHandler_Factory(Provider<Context> provider, Provider<NotificationWakeUpCoordinator> provider2) {
        this.arg0Provider = provider;
        this.arg1Provider = provider2;
    }

    @Override // javax.inject.Provider
    public PulseExpansionHandler get() {
        return new PulseExpansionHandler(this.arg0Provider.get(), this.arg1Provider.get());
    }

    public static PulseExpansionHandler_Factory create(Provider<Context> provider, Provider<NotificationWakeUpCoordinator> provider2) {
        return new PulseExpansionHandler_Factory(provider, provider2);
    }
}
