package com.android.keyguard;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.policy.ConfigurationController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes.dex */
public final class KeyguardSliceView_Factory implements Factory<KeyguardSliceView> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<ConfigurationController> configurationControllerProvider;
    private final Provider<Context> contextProvider;

    public KeyguardSliceView_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3, Provider<ConfigurationController> provider4) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.activityStarterProvider = provider3;
        this.configurationControllerProvider = provider4;
    }

    @Override // javax.inject.Provider
    public KeyguardSliceView get() {
        return new KeyguardSliceView(this.contextProvider.get(), this.attrsProvider.get(), this.activityStarterProvider.get(), this.configurationControllerProvider.get());
    }

    public static KeyguardSliceView_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3, Provider<ConfigurationController> provider4) {
        return new KeyguardSliceView_Factory(provider, provider2, provider3, provider4);
    }
}
