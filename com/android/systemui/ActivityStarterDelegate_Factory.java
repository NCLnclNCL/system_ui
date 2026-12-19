package com.android.systemui;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class ActivityStarterDelegate_Factory implements Factory<ActivityStarterDelegate> {
    private static final ActivityStarterDelegate_Factory INSTANCE = new ActivityStarterDelegate_Factory();

    @Override // javax.inject.Provider
    public ActivityStarterDelegate get() {
        return new ActivityStarterDelegate();
    }

    public static ActivityStarterDelegate_Factory create() {
        return INSTANCE;
    }
}
