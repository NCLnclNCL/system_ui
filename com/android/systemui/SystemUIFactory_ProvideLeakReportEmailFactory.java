package com.android.systemui;

import dagger.internal.Factory;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUIFactory_ProvideLeakReportEmailFactory implements Factory<String> {
    private final SystemUIFactory module;

    public SystemUIFactory_ProvideLeakReportEmailFactory(SystemUIFactory systemUIFactory) {
        this.module = systemUIFactory;
    }

    @Override // javax.inject.Provider
    public String get() {
        return this.module.provideLeakReportEmail();
    }

    public static SystemUIFactory_ProvideLeakReportEmailFactory create(SystemUIFactory systemUIFactory) {
        return new SystemUIFactory_ProvideLeakReportEmailFactory(systemUIFactory);
    }
}
