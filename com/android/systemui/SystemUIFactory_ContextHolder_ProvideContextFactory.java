package com.android.systemui;

import android.content.Context;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUIFactory_ContextHolder_ProvideContextFactory implements Factory<Context> {
    private final SystemUIFactory.ContextHolder module;

    public SystemUIFactory_ContextHolder_ProvideContextFactory(SystemUIFactory.ContextHolder contextHolder) {
        this.module = contextHolder;
    }

    @Override // javax.inject.Provider
    public Context get() {
        return (Context) Preconditions.checkNotNull(this.module.provideContext(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static SystemUIFactory_ContextHolder_ProvideContextFactory create(SystemUIFactory.ContextHolder contextHolder) {
        return new SystemUIFactory_ContextHolder_ProvideContextFactory(contextHolder);
    }

    public static Context proxyProvideContext(SystemUIFactory.ContextHolder contextHolder) {
        return (Context) Preconditions.checkNotNull(contextHolder.provideContext(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
