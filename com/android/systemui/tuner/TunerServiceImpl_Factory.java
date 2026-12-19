package com.android.systemui.tuner;

import android.content.Context;
import android.os.Handler;
import com.android.systemui.util.leak.LeakDetector;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class TunerServiceImpl_Factory implements Factory<TunerServiceImpl> {
    private final Provider<Handler> bgHandlerProvider;
    private final Provider<Context> contextProvider;
    private final Provider<LeakDetector> leakDetectorProvider;

    public TunerServiceImpl_Factory(Provider<Context> provider, Provider<Handler> provider2, Provider<LeakDetector> provider3) {
        this.contextProvider = provider;
        this.bgHandlerProvider = provider2;
        this.leakDetectorProvider = provider3;
    }

    @Override // javax.inject.Provider
    public TunerServiceImpl get() {
        return new TunerServiceImpl(this.contextProvider.get(), this.bgHandlerProvider.get(), this.leakDetectorProvider.get());
    }

    public static TunerServiceImpl_Factory create(Provider<Context> provider, Provider<Handler> provider2, Provider<LeakDetector> provider3) {
        return new TunerServiceImpl_Factory(provider, provider2, provider3);
    }
}
