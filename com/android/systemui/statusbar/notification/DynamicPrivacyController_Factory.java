package com.android.systemui.statusbar.notification;

import android.content.Context;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class DynamicPrivacyController_Factory implements Factory<DynamicPrivacyController> {
    private final Provider<Context> contextProvider;
    private final Provider<NotificationLockscreenUserManager> notificationLockscreenUserManagerProvider;

    public DynamicPrivacyController_Factory(Provider<Context> provider, Provider<NotificationLockscreenUserManager> provider2) {
        this.contextProvider = provider;
        this.notificationLockscreenUserManagerProvider = provider2;
    }

    @Override // javax.inject.Provider
    public DynamicPrivacyController get() {
        return new DynamicPrivacyController(this.contextProvider.get(), this.notificationLockscreenUserManagerProvider.get());
    }

    public static DynamicPrivacyController_Factory create(Provider<Context> provider, Provider<NotificationLockscreenUserManager> provider2) {
        return new DynamicPrivacyController_Factory(provider, provider2);
    }

    public static DynamicPrivacyController newDynamicPrivacyController(Context context, NotificationLockscreenUserManager notificationLockscreenUserManager) {
        return new DynamicPrivacyController(context, notificationLockscreenUserManager);
    }
}
