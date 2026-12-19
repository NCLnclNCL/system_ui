package com.android.systemui.qs;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.statusbar.policy.NextAlarmController;
import com.android.systemui.statusbar.policy.ZenModeController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class QuickStatusBarHeader_Factory implements Factory<QuickStatusBarHeader> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<Context> contextProvider;
    private final Provider<NextAlarmController> nextAlarmControllerProvider;
    private final Provider<StatusBarIconController> statusBarIconControllerProvider;
    private final Provider<ZenModeController> zenModeControllerProvider;

    public QuickStatusBarHeader_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<NextAlarmController> provider3, Provider<ZenModeController> provider4, Provider<StatusBarIconController> provider5, Provider<ActivityStarter> provider6) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.nextAlarmControllerProvider = provider3;
        this.zenModeControllerProvider = provider4;
        this.statusBarIconControllerProvider = provider5;
        this.activityStarterProvider = provider6;
    }

    @Override // javax.inject.Provider
    public QuickStatusBarHeader get() {
        return new QuickStatusBarHeader(this.contextProvider.get(), this.attrsProvider.get(), this.nextAlarmControllerProvider.get(), this.zenModeControllerProvider.get(), this.statusBarIconControllerProvider.get(), this.activityStarterProvider.get());
    }

    public static QuickStatusBarHeader_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<NextAlarmController> provider3, Provider<ZenModeController> provider4, Provider<StatusBarIconController> provider5, Provider<ActivityStarter> provider6) {
        return new QuickStatusBarHeader_Factory(provider, provider2, provider3, provider4, provider5, provider6);
    }
}
