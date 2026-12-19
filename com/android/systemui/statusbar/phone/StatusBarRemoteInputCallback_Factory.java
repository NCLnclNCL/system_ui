package com.android.systemui.statusbar.phone;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class StatusBarRemoteInputCallback_Factory implements Factory<StatusBarRemoteInputCallback> {
    private final Provider<Context> contextProvider;
    private final Provider<NotificationGroupManager> groupManagerProvider;

    public StatusBarRemoteInputCallback_Factory(Provider<Context> provider, Provider<NotificationGroupManager> provider2) {
        this.contextProvider = provider;
        this.groupManagerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public StatusBarRemoteInputCallback get() {
        return new StatusBarRemoteInputCallback(this.contextProvider.get(), this.groupManagerProvider.get());
    }

    public static StatusBarRemoteInputCallback_Factory create(Provider<Context> provider, Provider<NotificationGroupManager> provider2) {
        return new StatusBarRemoteInputCallback_Factory(provider, provider2);
    }
}
