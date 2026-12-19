package com.android.systemui.statusbar.policy;

import android.content.Context;
import com.android.systemui.power.EnhancedEstimates;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class BatteryControllerImpl_Factory implements Factory<BatteryControllerImpl> {
    private final Provider<Context> contextProvider;
    private final Provider<EnhancedEstimates> enhancedEstimatesProvider;

    public BatteryControllerImpl_Factory(Provider<Context> provider, Provider<EnhancedEstimates> provider2) {
        this.contextProvider = provider;
        this.enhancedEstimatesProvider = provider2;
    }

    @Override // javax.inject.Provider
    public BatteryControllerImpl get() {
        return new BatteryControllerImpl(this.contextProvider.get(), this.enhancedEstimatesProvider.get());
    }

    public static BatteryControllerImpl_Factory create(Provider<Context> provider, Provider<EnhancedEstimates> provider2) {
        return new BatteryControllerImpl_Factory(provider, provider2);
    }
}
