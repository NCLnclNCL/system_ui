package com.android.systemui.statusbar.phone;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationGroupManager_Factory implements Factory<NotificationGroupManager> {
    private static final NotificationGroupManager_Factory INSTANCE = new NotificationGroupManager_Factory();

    @Override // javax.inject.Provider
    public NotificationGroupManager get() {
        return new NotificationGroupManager();
    }

    public static NotificationGroupManager_Factory create() {
        return INSTANCE;
    }
}
