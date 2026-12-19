package com.android.systemui.statusbar.notification.stack;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.AmbientPulseManager;
import com.android.systemui.statusbar.notification.DynamicPrivacyController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationStackScrollLayout_Factory implements Factory<NotificationStackScrollLayout> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<Boolean> allowLongPressProvider;
    private final Provider<AmbientPulseManager> ambientPulseManagerProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<ConfigurationController> configurationControllerProvider;
    private final Provider<Context> contextProvider;
    private final Provider<DynamicPrivacyController> dynamicPrivacyControllerProvider;
    private final Provider<NotificationRoundnessManager> notificationRoundnessManagerProvider;
    private final Provider<StatusBarStateController> statusBarStateControllerProvider;

    public NotificationStackScrollLayout_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<Boolean> provider3, Provider<NotificationRoundnessManager> provider4, Provider<AmbientPulseManager> provider5, Provider<DynamicPrivacyController> provider6, Provider<ConfigurationController> provider7, Provider<ActivityStarter> provider8, Provider<StatusBarStateController> provider9) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.allowLongPressProvider = provider3;
        this.notificationRoundnessManagerProvider = provider4;
        this.ambientPulseManagerProvider = provider5;
        this.dynamicPrivacyControllerProvider = provider6;
        this.configurationControllerProvider = provider7;
        this.activityStarterProvider = provider8;
        this.statusBarStateControllerProvider = provider9;
    }

    @Override // javax.inject.Provider
    public NotificationStackScrollLayout get() {
        return new NotificationStackScrollLayout(this.contextProvider.get(), this.attrsProvider.get(), this.allowLongPressProvider.get().booleanValue(), this.notificationRoundnessManagerProvider.get(), this.ambientPulseManagerProvider.get(), this.dynamicPrivacyControllerProvider.get(), this.configurationControllerProvider.get(), this.activityStarterProvider.get(), this.statusBarStateControllerProvider.get());
    }

    public static NotificationStackScrollLayout_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<Boolean> provider3, Provider<NotificationRoundnessManager> provider4, Provider<AmbientPulseManager> provider5, Provider<DynamicPrivacyController> provider6, Provider<ConfigurationController> provider7, Provider<ActivityStarter> provider8, Provider<StatusBarStateController> provider9) {
        return new NotificationStackScrollLayout_Factory(provider, provider2, provider3, provider4, provider5, provider6, provider7, provider8, provider9);
    }

    public static NotificationStackScrollLayout newNotificationStackScrollLayout(Context context, AttributeSet attributeSet, boolean z, Object obj, AmbientPulseManager ambientPulseManager, DynamicPrivacyController dynamicPrivacyController, ConfigurationController configurationController, ActivityStarter activityStarter, StatusBarStateController statusBarStateController) {
        return new NotificationStackScrollLayout(context, attributeSet, z, (NotificationRoundnessManager) obj, ambientPulseManager, dynamicPrivacyController, configurationController, activityStarter, statusBarStateController);
    }
}
