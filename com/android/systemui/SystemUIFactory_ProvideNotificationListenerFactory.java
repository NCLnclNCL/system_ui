package com.android.systemui;

import android.content.Context;
import com.android.systemui.statusbar.NotificationListener;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUIFactory_ProvideNotificationListenerFactory implements Factory<NotificationListener> {
    private final Provider<Context> contextProvider;
    private final SystemUIFactory module;

    public SystemUIFactory_ProvideNotificationListenerFactory(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        this.module = systemUIFactory;
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public NotificationListener get() {
        return (NotificationListener) Preconditions.checkNotNull(this.module.provideNotificationListener(this.contextProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static SystemUIFactory_ProvideNotificationListenerFactory create(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        return new SystemUIFactory_ProvideNotificationListenerFactory(systemUIFactory, provider);
    }

    public static NotificationListener proxyProvideNotificationListener(SystemUIFactory systemUIFactory, Context context) {
        return (NotificationListener) Preconditions.checkNotNull(systemUIFactory.provideNotificationListener(context), "Cannot return null from a non-@Nullable @Provides method");
    }
}
