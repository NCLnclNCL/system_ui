package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.os.Handler;
import android.util.AttributeSet;
import com.android.systemui.dock.DockManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.policy.AccessibilityController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class LockIcon_Factory implements Factory<LockIcon> {
    private final Provider<AccessibilityController> accessibilityControllerProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<ConfigurationController> configurationControllerProvider;
    private final Provider<Context> contextProvider;
    private final Provider<DockManager> dockManagerProvider;
    private final Provider<KeyguardMonitor> keyguardMonitorProvider;
    private final Provider<Handler> mainHandlerProvider;
    private final Provider<StatusBarStateController> statusBarStateControllerProvider;

    public LockIcon_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<StatusBarStateController> provider3, Provider<ConfigurationController> provider4, Provider<AccessibilityController> provider5, Provider<KeyguardMonitor> provider6, Provider<DockManager> provider7, Provider<Handler> provider8) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.statusBarStateControllerProvider = provider3;
        this.configurationControllerProvider = provider4;
        this.accessibilityControllerProvider = provider5;
        this.keyguardMonitorProvider = provider6;
        this.dockManagerProvider = provider7;
        this.mainHandlerProvider = provider8;
    }

    @Override // javax.inject.Provider
    public LockIcon get() {
        return new LockIcon(this.contextProvider.get(), this.attrsProvider.get(), this.statusBarStateControllerProvider.get(), this.configurationControllerProvider.get(), this.accessibilityControllerProvider.get(), this.keyguardMonitorProvider.get(), this.dockManagerProvider.get(), this.mainHandlerProvider.get());
    }

    public static LockIcon_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<StatusBarStateController> provider3, Provider<ConfigurationController> provider4, Provider<AccessibilityController> provider5, Provider<KeyguardMonitor> provider6, Provider<DockManager> provider7, Provider<Handler> provider8) {
        return new LockIcon_Factory(provider, provider2, provider3, provider4, provider5, provider6, provider7, provider8);
    }
}
