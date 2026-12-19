package com.android.systemui.statusbar.phone;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class LockscreenGestureLogger_Factory implements Factory<LockscreenGestureLogger> {
    private static final LockscreenGestureLogger_Factory INSTANCE = new LockscreenGestureLogger_Factory();

    @Override // javax.inject.Provider
    public LockscreenGestureLogger get() {
        return new LockscreenGestureLogger();
    }

    public static LockscreenGestureLogger_Factory create() {
        return INSTANCE;
    }
}
