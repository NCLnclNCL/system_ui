package com.android.systemui;

import android.content.Context;
import com.android.systemui.dock.DockManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUIFactory_ProvideDockManagerFactory implements Factory<DockManager> {
    private final Provider<Context> contextProvider;
    private final SystemUIFactory module;

    public SystemUIFactory_ProvideDockManagerFactory(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        this.module = systemUIFactory;
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public DockManager get() {
        return this.module.provideDockManager(this.contextProvider.get());
    }

    public static SystemUIFactory_ProvideDockManagerFactory create(SystemUIFactory systemUIFactory, Provider<Context> provider) {
        return new SystemUIFactory_ProvideDockManagerFactory(systemUIFactory, provider);
    }
}
