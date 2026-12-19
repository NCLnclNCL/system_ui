package com.coloros.systemui.qs;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.plugins.ActivityStarter;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorQSFooterImpl_Factory implements Factory<ColorQSFooterImpl> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<Context> contextProvider;

    public ColorQSFooterImpl_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.activityStarterProvider = provider3;
    }

    @Override // javax.inject.Provider
    public ColorQSFooterImpl get() {
        return new ColorQSFooterImpl(this.contextProvider.get(), this.attrsProvider.get(), this.activityStarterProvider.get());
    }

    public static ColorQSFooterImpl_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3) {
        return new ColorQSFooterImpl_Factory(provider, provider2, provider3);
    }
}
