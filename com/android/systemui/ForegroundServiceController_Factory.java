package com.android.systemui;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class ForegroundServiceController_Factory implements Factory<ForegroundServiceController> {
    private static final ForegroundServiceController_Factory INSTANCE = new ForegroundServiceController_Factory();

    @Override // javax.inject.Provider
    public ForegroundServiceController get() {
        return new ForegroundServiceController();
    }

    public static ForegroundServiceController_Factory create() {
        return INSTANCE;
    }
}
