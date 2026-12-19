package com.android.systemui.statusbar;

import com.android.internal.statusbar.IStatusBarService;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class SmartReplyController_Factory implements Factory<SmartReplyController> {
    private final Provider<NotificationEntryManager> entryManagerProvider;
    private final Provider<IStatusBarService> statusBarServiceProvider;

    public SmartReplyController_Factory(Provider<NotificationEntryManager> provider, Provider<IStatusBarService> provider2) {
        this.entryManagerProvider = provider;
        this.statusBarServiceProvider = provider2;
    }

    @Override // javax.inject.Provider
    public SmartReplyController get() {
        return new SmartReplyController(this.entryManagerProvider.get(), this.statusBarServiceProvider.get());
    }

    public static SmartReplyController_Factory create(Provider<NotificationEntryManager> provider, Provider<IStatusBarService> provider2) {
        return new SmartReplyController_Factory(provider, provider2);
    }
}
