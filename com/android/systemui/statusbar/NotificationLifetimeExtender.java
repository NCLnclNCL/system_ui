package com.android.systemui.statusbar;

import androidx.annotation.NonNull;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;

/* JADX INFO: loaded from: classes2.dex */
public interface NotificationLifetimeExtender {

    public interface NotificationSafeToRemoveCallback {
        void onSafeToRemove(String str);
    }

    void setCallback(@NonNull NotificationSafeToRemoveCallback notificationSafeToRemoveCallback);

    void setShouldManageLifetime(@NonNull NotificationEntry notificationEntry, boolean z);

    boolean shouldExtendLifetime(@NonNull NotificationEntry notificationEntry);
}
