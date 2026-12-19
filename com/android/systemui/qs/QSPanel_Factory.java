package com.android.systemui.qs;

import android.content.Context;
import android.util.AttributeSet;
import com.android.systemui.DumpController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class QSPanel_Factory implements Factory<QSPanel> {
    private final Provider<AttributeSet> attrsProvider;
    private final Provider<Context> contextProvider;
    private final Provider<DumpController> dumpControllerProvider;

    public QSPanel_Factory(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<DumpController> provider3) {
        this.contextProvider = provider;
        this.attrsProvider = provider2;
        this.dumpControllerProvider = provider3;
    }

    @Override // javax.inject.Provider
    public QSPanel get() {
        return new QSPanel(this.contextProvider.get(), this.attrsProvider.get(), this.dumpControllerProvider.get());
    }

    public static QSPanel_Factory create(Provider<Context> provider, Provider<AttributeSet> provider2, Provider<DumpController> provider3) {
        return new QSPanel_Factory(provider, provider2, provider3);
    }
}
