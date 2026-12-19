package com.coloros.systemui.qs;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.policy.UserInfoController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorQSExpandImpl_Factory implements Factory<ColorQSExpandImpl> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<Context> contextProvider;
    private final Provider<UserInfoController> userInfoControllerProvider;

    public ColorQSExpandImpl_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3, Provider<UserInfoController> provider4) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.activityStarterProvider = provider3;
        this.userInfoControllerProvider = provider4;
    }

    @Override // javax.inject.Provider
    public ColorQSExpandImpl get() {
        return new ColorQSExpandImpl(this.contextProvider.get(), this.attrsProvider.get(), this.activityStarterProvider.get(), this.userInfoControllerProvider.get());
    }

    public static ColorQSExpandImpl_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3, Provider<UserInfoController> provider4) {
        return new ColorQSExpandImpl_Factory(provider, provider2, provider3, provider4);
    }
}
