package com.android.systemui.qs;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.statusbar.policy.UserInfoController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class QSFooterImpl_Factory implements Factory<QSFooterImpl> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<Context> contextProvider;
    private final Provider<DeviceProvisionedController> deviceProvisionedControllerProvider;
    private final Provider<UserInfoController> userInfoControllerProvider;

    public QSFooterImpl_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3, Provider<UserInfoController> provider4, Provider<DeviceProvisionedController> provider5) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.activityStarterProvider = provider3;
        this.userInfoControllerProvider = provider4;
        this.deviceProvisionedControllerProvider = provider5;
    }

    @Override // javax.inject.Provider
    public QSFooterImpl get() {
        return new QSFooterImpl(this.contextProvider.get(), this.attrsProvider.get(), this.activityStarterProvider.get(), this.userInfoControllerProvider.get(), this.deviceProvisionedControllerProvider.get());
    }

    public static QSFooterImpl_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<ActivityStarter> provider3, Provider<UserInfoController> provider4, Provider<DeviceProvisionedController> provider5) {
        return new QSFooterImpl_Factory(provider, provider2, provider3, provider4, provider5);
    }
}
