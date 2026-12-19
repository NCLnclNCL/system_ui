package com.android.systemui.util;

import android.content.Context;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class InjectionInflationController_ViewAttributeProvider_ProvideContextFactory implements Factory<Context> {
    private final InjectionInflationController.ViewAttributeProvider module;

    public InjectionInflationController_ViewAttributeProvider_ProvideContextFactory(InjectionInflationController.ViewAttributeProvider viewAttributeProvider) {
        this.module = viewAttributeProvider;
    }

    @Override // javax.inject.Provider
    public Context get() {
        return (Context) Preconditions.checkNotNull(this.module.provideContext(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static InjectionInflationController_ViewAttributeProvider_ProvideContextFactory create(InjectionInflationController.ViewAttributeProvider viewAttributeProvider) {
        return new InjectionInflationController_ViewAttributeProvider_ProvideContextFactory(viewAttributeProvider);
    }

    public static Context proxyProvideContext(InjectionInflationController.ViewAttributeProvider viewAttributeProvider) {
        return (Context) Preconditions.checkNotNull(viewAttributeProvider.provideContext(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
