package com.android.systemui.statusbar.phone;

import com.android.systemui.statusbar.PulseExpansionHandler;
import com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator;
import com.android.systemui.util.InjectionInflationController;
import dagger.MembersInjector;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class StatusBar_MembersInjector implements MembersInjector<StatusBar> {
    private final Provider<InjectionInflationController> mInjectionInflaterProvider;
    private final Provider<PulseExpansionHandler> mPulseExpansionHandlerProvider;
    private final Provider<NotificationWakeUpCoordinator> mWakeUpCoordinatorProvider;

    public StatusBar_MembersInjector(Provider<InjectionInflationController> provider, Provider<PulseExpansionHandler> provider2, Provider<NotificationWakeUpCoordinator> provider3) {
        this.mInjectionInflaterProvider = provider;
        this.mPulseExpansionHandlerProvider = provider2;
        this.mWakeUpCoordinatorProvider = provider3;
    }

    public static MembersInjector<StatusBar> create(Provider<InjectionInflationController> provider, Provider<PulseExpansionHandler> provider2, Provider<NotificationWakeUpCoordinator> provider3) {
        return new StatusBar_MembersInjector(provider, provider2, provider3);
    }

    @Override // dagger.MembersInjector
    public void injectMembers(StatusBar statusBar) {
        injectMInjectionInflater(statusBar, this.mInjectionInflaterProvider.get());
        injectMPulseExpansionHandler(statusBar, this.mPulseExpansionHandlerProvider.get());
        injectMWakeUpCoordinator(statusBar, this.mWakeUpCoordinatorProvider.get());
    }

    public static void injectMInjectionInflater(StatusBar statusBar, InjectionInflationController injectionInflationController) {
        statusBar.mInjectionInflater = injectionInflationController;
    }

    public static void injectMPulseExpansionHandler(StatusBar statusBar, PulseExpansionHandler pulseExpansionHandler) {
        statusBar.mPulseExpansionHandler = pulseExpansionHandler;
    }

    public static void injectMWakeUpCoordinator(StatusBar statusBar, NotificationWakeUpCoordinator notificationWakeUpCoordinator) {
        statusBar.mWakeUpCoordinator = notificationWakeUpCoordinator;
    }
}
