package com.android.systemui;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class InitController_Factory implements Factory<InitController> {
    private static final InitController_Factory INSTANCE = new InitController_Factory();

    @Override // javax.inject.Provider
    public InitController get() {
        return new InitController();
    }

    public static InitController_Factory create() {
        return INSTANCE;
    }
}
