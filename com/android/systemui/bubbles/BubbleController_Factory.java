package com.android.systemui.bubbles;

import android.content.Context;
import com.android.systemui.statusbar.notification.NotificationInterruptionStateProvider;
import com.android.systemui.statusbar.phone.StatusBarWindowController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.ZenModeController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class BubbleController_Factory implements Factory<BubbleController> {
    private final Provider<ConfigurationController> configurationControllerProvider;
    private final Provider<Context> contextProvider;
    private final Provider<BubbleData> dataProvider;
    private final Provider<NotificationInterruptionStateProvider> interruptionStateProvider;
    private final Provider<StatusBarWindowController> statusBarWindowControllerProvider;
    private final Provider<ZenModeController> zenModeControllerProvider;

    public BubbleController_Factory(Provider<Context> provider, Provider<StatusBarWindowController> provider2, Provider<BubbleData> provider3, Provider<ConfigurationController> provider4, Provider<NotificationInterruptionStateProvider> provider5, Provider<ZenModeController> provider6) {
        this.contextProvider = provider;
        this.statusBarWindowControllerProvider = provider2;
        this.dataProvider = provider3;
        this.configurationControllerProvider = provider4;
        this.interruptionStateProvider = provider5;
        this.zenModeControllerProvider = provider6;
    }

    @Override // javax.inject.Provider
    public BubbleController get() {
        return new BubbleController(this.contextProvider.get(), this.statusBarWindowControllerProvider.get(), this.dataProvider.get(), this.configurationControllerProvider.get(), this.interruptionStateProvider.get(), this.zenModeControllerProvider.get());
    }

    public static BubbleController_Factory create(Provider<Context> provider, Provider<StatusBarWindowController> provider2, Provider<BubbleData> provider3, Provider<ConfigurationController> provider4, Provider<NotificationInterruptionStateProvider> provider5, Provider<ZenModeController> provider6) {
        return new BubbleController_Factory(provider, provider2, provider3, provider4, provider5, provider6);
    }
}
