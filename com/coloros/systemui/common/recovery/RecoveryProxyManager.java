package com.coloros.systemui.common.recovery;

import android.content.Context;
import android.util.ArraySet;
import androidx.annotation.NonNull;
import com.coloros.systemui.navbar.proxy.NavBarRecoveryProxy;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeRecoveryProxy;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsRecoveryProxy;
import java.util.Set;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
final class RecoveryProxyManager {
    private static volatile RecoveryProxyManager sInstance;
    private final Set<AbsRecoveryProxy> mProxies = new ArraySet();

    private RecoveryProxyManager() {
        addProxy(new NavBarRecoveryProxy());
        addProxy(new EnvelopeRecoveryProxy());
        addProxy(new SplitScreenSettingsRecoveryProxy());
    }

    static RecoveryProxyManager getInstance() {
        if (sInstance == null) {
            synchronized (RecoveryProxyManager.class) {
                if (sInstance == null) {
                    sInstance = new RecoveryProxyManager();
                }
            }
        }
        return sInstance;
    }

    private void addProxy(@NonNull AbsRecoveryProxy absRecoveryProxy) {
        this.mProxies.add(absRecoveryProxy);
    }

    boolean handleRecovery(final Context context) {
        this.mProxies.forEach(new Consumer() { // from class: com.coloros.systemui.common.recovery.-$$Lambda$RecoveryProxyManager$FFSLIY8kJih27cvBnO5rotpSv9k
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((AbsRecoveryProxy) obj).doRecoveryOperation(context);
            }
        });
        return true;
    }
}
