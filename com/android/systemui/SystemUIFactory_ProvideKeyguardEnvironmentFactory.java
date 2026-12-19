package com.android.systemui;

import android.content.Context;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUIFactory_ProvideKeyguardEnvironmentFactory implements Factory<NotificationData.KeyguardEnvironment> {
    private final Provider<Context> contextProvider;
    private final SystemUIFactory module;

    public SystemUIFactory_ProvideKeyguardEnvironmentFactory(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        this.module = systemUIFactory;
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public NotificationData.KeyguardEnvironment get() {
        return (NotificationData.KeyguardEnvironment) Preconditions.checkNotNull(this.module.provideKeyguardEnvironment(this.contextProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static SystemUIFactory_ProvideKeyguardEnvironmentFactory create(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        return new SystemUIFactory_ProvideKeyguardEnvironmentFactory(systemUIFactory, provider);
    }

    public static NotificationData.KeyguardEnvironment proxyProvideKeyguardEnvironment(SystemUIFactory systemUIFactory, Context context) {
        return (NotificationData.KeyguardEnvironment) Preconditions.checkNotNull(systemUIFactory.provideKeyguardEnvironment(context), "Cannot return null from a non-@Nullable @Provides method");
    }
}
