package com.coloros.systemui.common.settings.search;

import androidx.annotation.NonNull;
import com.coloros.systemui.aod.aodclock.settings.signature.AodSignatureSearchProxy;
import com.coloros.systemui.navbar.proxy.NavBarSettingsSearchMoreProxy;
import com.coloros.systemui.navbar.proxy.NavBarSettingsSearchProxy;
import com.coloros.systemui.notification.envelope.settings.EnvelopeSettingsSearchProxy;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingSearchProxy;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
final class SettingsSearchProxyManager {
    private static final String TAG = "SettingsSearchProxyManager";
    private static volatile SettingsSearchProxyManager sInstance;
    private final List<AbsSettingsSearchProxy> mProxies = new ArrayList();

    private SettingsSearchProxyManager() {
        addProxy(new NavBarSettingsSearchMoreProxy());
        addProxy(new NavBarSettingsSearchProxy());
        addProxy(new EnvelopeSettingsSearchProxy());
        addProxy(new SplitScreenSettingSearchProxy());
        addProxy(new AodSignatureSearchProxy());
    }

    static SettingsSearchProxyManager getInstance() {
        if (sInstance == null) {
            synchronized (SettingsSearchProxyManager.class) {
                if (sInstance == null) {
                    sInstance = new SettingsSearchProxyManager();
                }
            }
        }
        return sInstance;
    }

    private void addProxy(@NonNull AbsSettingsSearchProxy absSettingsSearchProxy) {
        this.mProxies.add(absSettingsSearchProxy);
    }

    int getDataSize() {
        return this.mProxies.size();
    }

    List<AbsSettingsSearchProxy> getProxies() {
        return this.mProxies;
    }

    AbsSettingsSearchProxy getProxy(int i) {
        return this.mProxies.get(i);
    }
}
