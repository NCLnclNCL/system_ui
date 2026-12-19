package com.android.systemui;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class UiOffloadThread_Factory implements Factory<UiOffloadThread> {
    private static final UiOffloadThread_Factory INSTANCE = new UiOffloadThread_Factory();

    @Override // javax.inject.Provider
    public UiOffloadThread get() {
        return new UiOffloadThread();
    }

    public static UiOffloadThread_Factory create() {
        return INSTANCE;
    }
}
