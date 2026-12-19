package com.android.systemui.statusbar.notification;

import android.content.Context;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.AmbientPulseManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationWakeUpCoordinator_Factory implements Factory<NotificationWakeUpCoordinator> {
    private final Provider<Context> arg0Provider;
    private final Provider<AmbientPulseManager> arg1Provider;
    private final Provider<StatusBarStateController> arg2Provider;

    public NotificationWakeUpCoordinator_Factory(Provider<Context> provider, Provider<AmbientPulseManager> provider2, Provider<StatusBarStateController> provider3) {
        this.arg0Provider = provider;
        this.arg1Provider = provider2;
        this.arg2Provider = provider3;
    }

    @Override // javax.inject.Provider
    public NotificationWakeUpCoordinator get() {
        return new NotificationWakeUpCoordinator(this.arg0Provider.get(), this.arg1Provider.get(), this.arg2Provider.get());
    }

    public static NotificationWakeUpCoordinator_Factory create(Provider<Context> provider, Provider<AmbientPulseManager> provider2, Provider<StatusBarStateController> provider3) {
        return new NotificationWakeUpCoordinator_Factory(provider, provider2, provider3);
    }
}
