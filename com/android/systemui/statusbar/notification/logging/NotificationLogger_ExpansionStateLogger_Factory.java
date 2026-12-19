package com.android.systemui.statusbar.notification.logging;

import com.android.systemui.UiOffloadThread;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationLogger_ExpansionStateLogger_Factory implements Factory<NotificationLogger.ExpansionStateLogger> {
    private final Provider<UiOffloadThread> uiOffloadThreadProvider;

    public NotificationLogger_ExpansionStateLogger_Factory(Provider<UiOffloadThread> provider) {
        this.uiOffloadThreadProvider = provider;
    }

    @Override // javax.inject.Provider
    public NotificationLogger.ExpansionStateLogger get() {
        return new NotificationLogger.ExpansionStateLogger(this.uiOffloadThreadProvider.get());
    }

    public static NotificationLogger_ExpansionStateLogger_Factory create(Provider<UiOffloadThread> provider) {
        return new NotificationLogger_ExpansionStateLogger_Factory(provider);
    }
}
