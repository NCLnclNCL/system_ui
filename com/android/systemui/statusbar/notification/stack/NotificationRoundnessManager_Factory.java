package com.android.systemui.statusbar.notification.stack;

import com.android.systemui.statusbar.AmbientPulseManager;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationRoundnessManager_Factory implements Factory<NotificationRoundnessManager> {
    private final Provider<AmbientPulseManager> ambientPulseManagerProvider;

    public NotificationRoundnessManager_Factory(Provider<AmbientPulseManager> provider) {
        this.ambientPulseManagerProvider = provider;
    }

    @Override // javax.inject.Provider
    public NotificationRoundnessManager get() {
        return new NotificationRoundnessManager(this.ambientPulseManagerProvider.get());
    }

    public static NotificationRoundnessManager_Factory create(Provider<AmbientPulseManager> provider) {
        return new NotificationRoundnessManager_Factory(provider);
    }

    public static NotificationRoundnessManager newNotificationRoundnessManager(AmbientPulseManager ambientPulseManager) {
        return new NotificationRoundnessManager(ambientPulseManager);
    }
}
