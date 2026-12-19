package com.android.systemui.statusbar.notification.row;

import android.content.Context;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationBlockingHelperManager_Factory implements Factory<NotificationBlockingHelperManager> {
    private final Provider<Context> contextProvider;

    public NotificationBlockingHelperManager_Factory(Provider<Context> provider) {
        this.contextProvider = provider;
    }

    @Override // javax.inject.Provider
    public NotificationBlockingHelperManager get() {
        return new NotificationBlockingHelperManager(this.contextProvider.get());
    }

    public static NotificationBlockingHelperManager_Factory create(Provider<Context> provider) {
        return new NotificationBlockingHelperManager_Factory(provider);
    }
}
