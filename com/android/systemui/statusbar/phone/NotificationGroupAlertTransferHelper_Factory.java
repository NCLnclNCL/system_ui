package com.android.systemui.statusbar.phone;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationGroupAlertTransferHelper_Factory implements Factory<NotificationGroupAlertTransferHelper> {
    private static final NotificationGroupAlertTransferHelper_Factory INSTANCE = new NotificationGroupAlertTransferHelper_Factory();

    @Override // javax.inject.Provider
    public NotificationGroupAlertTransferHelper get() {
        return new NotificationGroupAlertTransferHelper();
    }

    public static NotificationGroupAlertTransferHelper_Factory create() {
        return INSTANCE;
    }
}
