package com.android.systemui;

import com.android.systemui.shared.system.ActivityManagerWrapper;
import dagger.internal.Factory;
import dagger.internal.Preconditions;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideActivityManagerWrapperFactory implements Factory<ActivityManagerWrapper> {
    private final DependencyProvider module;

    public DependencyProvider_ProvideActivityManagerWrapperFactory(DependencyProvider dependencyProvider) {
        this.module = dependencyProvider;
    }

    @Override // javax.inject.Provider
    public ActivityManagerWrapper get() {
        return (ActivityManagerWrapper) Preconditions.checkNotNull(this.module.provideActivityManagerWrapper(), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideActivityManagerWrapperFactory create(DependencyProvider dependencyProvider) {
        return new DependencyProvider_ProvideActivityManagerWrapperFactory(dependencyProvider);
    }

    public static ActivityManagerWrapper proxyProvideActivityManagerWrapper(DependencyProvider dependencyProvider) {
        return (ActivityManagerWrapper) Preconditions.checkNotNull(dependencyProvider.provideActivityManagerWrapper(), "Cannot return null from a non-@Nullable @Provides method");
    }
}
