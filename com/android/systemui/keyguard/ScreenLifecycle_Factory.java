package com.android.systemui.keyguard;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class ScreenLifecycle_Factory implements Factory<ScreenLifecycle> {
    private static final ScreenLifecycle_Factory INSTANCE = new ScreenLifecycle_Factory();

    @Override // javax.inject.Provider
    public ScreenLifecycle get() {
        return new ScreenLifecycle();
    }

    public static ScreenLifecycle_Factory create() {
        return INSTANCE;
    }
}
