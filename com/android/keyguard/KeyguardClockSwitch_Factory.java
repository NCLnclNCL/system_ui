package com.android.keyguard;

import android.content.Context;
import android.util.AttributeSet;
import com.android.keyguard.clock.ClockManager;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes.dex */
public final class KeyguardClockSwitch_Factory implements Factory<KeyguardClockSwitch> {
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<ClockManager> clockManagerProvider;
    private final Provider<SysuiColorExtractor> colorExtractorProvider;
    private final Provider<Context> contextProvider;
    private final Provider<StatusBarStateController> statusBarStateControllerProvider;

    public KeyguardClockSwitch_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<StatusBarStateController> provider3, Provider<SysuiColorExtractor> provider4, Provider<ClockManager> provider5) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.statusBarStateControllerProvider = provider3;
        this.colorExtractorProvider = provider4;
        this.clockManagerProvider = provider5;
    }

    @Override // javax.inject.Provider
    public KeyguardClockSwitch get() {
        return new KeyguardClockSwitch(this.contextProvider.get(), this.attrsProvider.get(), this.statusBarStateControllerProvider.get(), this.colorExtractorProvider.get(), this.clockManagerProvider.get());
    }

    public static KeyguardClockSwitch_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<StatusBarStateController> provider3, Provider<SysuiColorExtractor> provider4, Provider<ClockManager> provider5) {
        return new KeyguardClockSwitch_Factory(provider, provider2, provider3, provider4, provider5);
    }
}
