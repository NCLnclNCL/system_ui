package com.android.systemui;

import com.android.systemui.statusbar.policy.DataSaverController;
import com.android.systemui.statusbar.policy.NetworkController;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DependencyProvider_ProvideDataSaverControllerFactory implements Factory<DataSaverController> {
    private final DependencyProvider module;
    private final Provider<NetworkController> networkControllerProvider;

    public DependencyProvider_ProvideDataSaverControllerFactory(DependencyProvider dependencyProvider, Provider<NetworkController> provider) {
        this.module = dependencyProvider;
        this.networkControllerProvider = provider;
    }

    @Override // javax.inject.Provider
    public DataSaverController get() {
        return (DataSaverController) Preconditions.checkNotNull(this.module.provideDataSaverController(this.networkControllerProvider.get()), "Cannot return null from a non-@Nullable @Provides method");
    }

    public static DependencyProvider_ProvideDataSaverControllerFactory create(DependencyProvider dependencyProvider, Provider<NetworkController> provider) {
        return new DependencyProvider_ProvideDataSaverControllerFactory(dependencyProvider, provider);
    }

    public static DataSaverController proxyProvideDataSaverController(DependencyProvider dependencyProvider, NetworkController networkController) {
        return (DataSaverController) Preconditions.checkNotNull(dependencyProvider.provideDataSaverController(networkController), "Cannot return null from a non-@Nullable @Provides method");
    }
}
