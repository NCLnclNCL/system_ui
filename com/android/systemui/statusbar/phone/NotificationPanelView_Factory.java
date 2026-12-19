package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.statusbar.PulseExpansionHandler;
import com.android.systemui.statusbar.notification.DynamicPrivacyController;
import com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator;
import com.android.systemui.util.InjectionInflationController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationPanelView_Factory implements Factory<NotificationPanelView> {
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<Context> contextProvider;
    private final Provider<NotificationWakeUpCoordinator> coordinatorProvider;
    private final Provider<DynamicPrivacyController> dynamicPrivacyControllerProvider;
    private final Provider<InjectionInflationController> injectionInflationControllerProvider;
    private final Provider<PulseExpansionHandler> pulseExpansionHandlerProvider;

    public NotificationPanelView_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<InjectionInflationController> provider3, Provider<NotificationWakeUpCoordinator> provider4, Provider<PulseExpansionHandler> provider5, Provider<DynamicPrivacyController> provider6) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.injectionInflationControllerProvider = provider3;
        this.coordinatorProvider = provider4;
        this.pulseExpansionHandlerProvider = provider5;
        this.dynamicPrivacyControllerProvider = provider6;
    }

    @Override // javax.inject.Provider
    public NotificationPanelView get() {
        return new NotificationPanelView(this.contextProvider.get(), this.attrsProvider.get(), this.injectionInflationControllerProvider.get(), this.coordinatorProvider.get(), this.pulseExpansionHandlerProvider.get(), this.dynamicPrivacyControllerProvider.get());
    }

    public static NotificationPanelView_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<InjectionInflationController> provider3, Provider<NotificationWakeUpCoordinator> provider4, Provider<PulseExpansionHandler> provider5, Provider<DynamicPrivacyController> provider6) {
        return new NotificationPanelView_Factory(provider, provider2, provider3, provider4, provider5, provider6);
    }
}
