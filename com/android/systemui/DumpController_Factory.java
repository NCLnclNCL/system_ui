package com.android.systemui;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class DumpController_Factory implements Factory<DumpController> {
    private static final DumpController_Factory INSTANCE = new DumpController_Factory();

    @Override // javax.inject.Provider
    public DumpController get() {
        return new DumpController();
    }

    public static DumpController_Factory create() {
        return INSTANCE;
    }
}
