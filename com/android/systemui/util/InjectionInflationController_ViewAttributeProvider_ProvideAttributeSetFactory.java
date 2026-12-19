package com.android.systemui.util;

import android.util.AttributeSet;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class InjectionInflationController_ViewAttributeProvider_ProvideAttributeSetFactory implements Factory<AttributeSet> {
    private final InjectionInflationController.ViewAttributeProvider module;

    public InjectionInflationController_ViewAttributeProvider_ProvideAttributeSetFactory(InjectionInflationController.ViewAttributeProvider viewAttributeProvider) {
        this.module = viewAttributeProvider;
    }

    @Override // javax.inject.Provider
    public AttributeSet get() {
        return (AttributeSet) Preconditions.checkNotNull(this.module.provideAttributeSet(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static InjectionInflationController_ViewAttributeProvider_ProvideAttributeSetFactory create(InjectionInflationController.ViewAttributeProvider viewAttributeProvider) {
        return new InjectionInflationController_ViewAttributeProvider_ProvideAttributeSetFactory(viewAttributeProvider);
    }

    public static AttributeSet proxyProvideAttributeSet(InjectionInflationController.ViewAttributeProvider viewAttributeProvider) {
        return (AttributeSet) Preconditions.checkNotNull(viewAttributeProvider.provideAttributeSet(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
