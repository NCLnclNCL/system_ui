package com.android.systemui.qs;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.policy.NetworkController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class QSCarrierGroup_Factory implements Factory<QSCarrierGroup> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<Context> contextProvider;
    private final Provider<NetworkController> networkControllerProvider;

    public QSCarrierGroup_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<NetworkController> provider3, Provider<ActivityStarter> provider4) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.networkControllerProvider = provider3;
        this.activityStarterProvider = provider4;
    }

    @Override // javax.inject.Provider
    public QSCarrierGroup get() {
        return new QSCarrierGroup(this.contextProvider.get(), this.attrsProvider.get(), this.networkControllerProvider.get(), this.activityStarterProvider.get());
    }

    public static QSCarrierGroup_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<NetworkController> provider3, Provider<ActivityStarter> provider4) {
        return new QSCarrierGroup_Factory(provider, provider2, provider3, provider4);
    }
}
