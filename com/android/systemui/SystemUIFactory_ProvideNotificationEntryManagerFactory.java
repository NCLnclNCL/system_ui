package com.android.systemui;

import android.content.Context;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUIFactory_ProvideNotificationEntryManagerFactory implements Factory<NotificationEntryManager> {
    private final Provider<Context> contextProvider;
    private final SystemUIFactory module;

    public SystemUIFactory_ProvideNotificationEntryManagerFactory(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        this.module = systemUIFactory;
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public NotificationEntryManager get() {
        return (NotificationEntryManager) Preconditions.checkNotNull(this.module.provideNotificationEntryManager(this.contextProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static SystemUIFactory_ProvideNotificationEntryManagerFactory create(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        return new SystemUIFactory_ProvideNotificationEntryManagerFactory(systemUIFactory, provider);
    }

    public static NotificationEntryManager proxyProvideNotificationEntryManager(SystemUIFactory systemUIFactory, Context context) {
        return (NotificationEntryManager) Preconditions.checkNotNull(systemUIFactory.provideNotificationEntryManager(context), "Cannot return null from a non-@Nullable @Provides method");
    }
}
