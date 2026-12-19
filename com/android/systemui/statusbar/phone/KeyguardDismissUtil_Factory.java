package com.android.systemui.statusbar.phone;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class KeyguardDismissUtil_Factory implements Factory<KeyguardDismissUtil> {
    private static final KeyguardDismissUtil_Factory INSTANCE = new KeyguardDismissUtil_Factory();

    @Override // javax.inject.Provider
    public KeyguardDismissUtil get() {
        return new KeyguardDismissUtil();
    }

    public static KeyguardDismissUtil_Factory create() {
        return INSTANCE;
    }
}
