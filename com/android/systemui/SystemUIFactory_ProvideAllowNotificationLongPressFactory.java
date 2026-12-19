package com.android.systemui;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUIFactory_ProvideAllowNotificationLongPressFactory implements Factory<Boolean> {
    private final SystemUIFactory module;

    public SystemUIFactory_ProvideAllowNotificationLongPressFactory(SystemUIFactory systemUIFactory) {
        this.module = systemUIFactory;
    }

    @Override // javax.inject.Provider
    public Boolean get() {
        return Boolean.valueOf(this.module.provideAllowNotificationLongPress());
    }

    public static SystemUIFactory_ProvideAllowNotificationLongPressFactory create(SystemUIFactory systemUIFactory) {
        return new SystemUIFactory_ProvideAllowNotificationLongPressFactory(systemUIFactory);
    }
}
