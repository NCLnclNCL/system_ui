package com.android.systemui.qs;

import android.content.Context;
import com.android.systemui.statusbar.policy.RemoteInputQuickSettingsDisabler;
import com.android.systemui.util.InjectionInflationController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class QSFragment_Factory implements Factory<QSFragment> {
    private final Provider<Context> contextProvider;
    private final Provider<InjectionInflationController> injectionInflaterProvider;
    private final Provider<QSTileHost> qsTileHostProvider;
    private final Provider<RemoteInputQuickSettingsDisabler> remoteInputQsDisablerProvider;

    public QSFragment_Factory(Provider<RemoteInputQuickSettingsDisabler> provider, Provider<InjectionInflationController> provider2, Provider<Context> provider3, Provider<QSTileHost> provider4) {
        this.remoteInputQsDisablerProvider = provider;
        this.injectionInflaterProvider = provider2;
        this.contextProvider = provider3;
        this.qsTileHostProvider = provider4;
    }

    @Override // javax.inject.Provider
    public QSFragment get() {
        return new QSFragment(this.remoteInputQsDisablerProvider.get(), this.injectionInflaterProvider.get(), this.contextProvider.get(), this.qsTileHostProvider.get());
    }

    public static QSFragment_Factory create(Provider<RemoteInputQuickSettingsDisabler> provider, Provider<InjectionInflationController> provider2, Provider<Context> provider3, Provider<QSTileHost> provider4) {
        return new QSFragment_Factory(provider, provider2, provider3, provider4);
    }
}
