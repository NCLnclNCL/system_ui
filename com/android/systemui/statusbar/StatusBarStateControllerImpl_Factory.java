package com.android.systemui.statusbar;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class StatusBarStateControllerImpl_Factory implements Factory<StatusBarStateControllerImpl> {
    private static final StatusBarStateControllerImpl_Factory INSTANCE = new StatusBarStateControllerImpl_Factory();

    @Override // javax.inject.Provider
    public StatusBarStateControllerImpl get() {
        return new StatusBarStateControllerImpl();
    }

    public static StatusBarStateControllerImpl_Factory create() {
        return INSTANCE;
    }
}
