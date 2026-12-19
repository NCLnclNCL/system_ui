package com.android.systemui.statusbar;

import android.content.Context;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.phone.StatusBarWindowController;
import dagger.internal.DoubleCheck;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationMediaManager_Factory implements Factory<NotificationMediaManager> {
    private final Provider<Context> contextProvider;
    private final Provider<MediaArtworkProcessor> mediaArtworkProcessorProvider;
    private final Provider<NotificationEntryManager> notificationEntryManagerProvider;
    private final Provider<ShadeController> shadeControllerProvider;
    private final Provider<StatusBarWindowController> statusBarWindowControllerProvider;

    public NotificationMediaManager_Factory(Provider<Context> provider, Provider<ShadeController> provider2, Provider<StatusBarWindowController> provider3, Provider<NotificationEntryManager> provider4, Provider<MediaArtworkProcessor> provider5) {
        this.contextProvider = provider;
        this.shadeControllerProvider = provider2;
        this.statusBarWindowControllerProvider = provider3;
        this.notificationEntryManagerProvider = provider4;
        this.mediaArtworkProcessorProvider = provider5;
    }

    @Override // javax.inject.Provider
    public NotificationMediaManager get() {
        return new NotificationMediaManager(this.contextProvider.get(), DoubleCheck.lazy(this.shadeControllerProvider), DoubleCheck.lazy(this.statusBarWindowControllerProvider), this.notificationEntryManagerProvider.get(), this.mediaArtworkProcessorProvider.get());
    }

    public static NotificationMediaManager_Factory create(Provider<Context> provider, Provider<ShadeController> provider2, Provider<StatusBarWindowController> provider3, Provider<NotificationEntryManager> provider4, Provider<MediaArtworkProcessor> provider5) {
        return new NotificationMediaManager_Factory(provider, provider2, provider3, provider4, provider5);
    }
}
