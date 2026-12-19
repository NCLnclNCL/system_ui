package com.coloros.systemui.common.settingsfeature;

import android.content.Context;
import android.text.TextUtils;
import androidx.annotation.NonNull;
import com.android.settingslib.messageentry.MessageEntry;
import com.android.settingslib.messageentry.MessageEntryAgent;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.navbar.proxy.NavBarSettingsFeatureProxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes2.dex */
public class SettingsFeatureProxyManager {
    private static final boolean DEBUG = false;
    private static final String TAG = "SettingsFeatureProxyManager";
    private static volatile SettingsFeatureProxyManager sInstance;
    private final List<AbsSettingsFeatureProxy> mProxies = new ArrayList();

    private SettingsFeatureProxyManager() {
        addProxy(new NavBarSettingsFeatureProxy());
    }

    public static SettingsFeatureProxyManager getInstance() {
        if (sInstance == null) {
            synchronized (SettingsFeatureProxyManager.class) {
                if (sInstance == null) {
                    sInstance = new SettingsFeatureProxyManager();
                }
            }
        }
        return sInstance;
    }

    private void addProxy(@NonNull AbsSettingsFeatureProxy absSettingsFeatureProxy) {
        this.mProxies.add(absSettingsFeatureProxy);
    }

    public void sendMsgs(final Context context) {
        ThreadManager.getInstance().postInThread(new Runnable() { // from class: com.coloros.systemui.common.settingsfeature.-$$Lambda$SettingsFeatureProxyManager$A7UobwK60WmglMLcd1YxAp1VcgU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$sendMsgs$1$SettingsFeatureProxyManager(context);
            }
        });
    }

    public /* synthetic */ void lambda$sendMsgs$1$SettingsFeatureProxyManager(final Context context) {
        this.mProxies.forEach(new Consumer() { // from class: com.coloros.systemui.common.settingsfeature.-$$Lambda$SettingsFeatureProxyManager$nTWR3jUG1ESRXToyDm-dFOiISyQ
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                SettingsFeatureProxyManager.lambda$null$0(context, (AbsSettingsFeatureProxy) obj);
            }
        });
    }

    static /* synthetic */ void lambda$null$0(Context context, AbsSettingsFeatureProxy absSettingsFeatureProxy) {
        if (!absSettingsFeatureProxy.isAvailable(context) || absSettingsFeatureProxy.getShownState(context)) {
            return;
        }
        try {
            MessageEntry messageEntryBuildMessageEntry = absSettingsFeatureProxy.buildMessageEntry(context);
            if (MessageEntryAgent.sendMessage(context, messageEntryBuildMessageEntry) == null) {
                LogUtil.wraning(LogUtil.TAG_COMMON, TAG, "sendMsgs() Illegal entry: " + messageEntryBuildMessageEntry.toString());
            }
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_COMMON, TAG, "sendMsgs() e = " + e);
        }
    }

    public void deleteMsg(final Context context, final String str, final String str2) {
        ThreadManager.getInstance().postInThread(new Runnable() { // from class: com.coloros.systemui.common.settingsfeature.-$$Lambda$SettingsFeatureProxyManager$djj6i3Qm8aCx14DswcDYw812Ijo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$deleteMsg$3$SettingsFeatureProxyManager(str, context, str2);
            }
        });
    }

    public /* synthetic */ void lambda$deleteMsg$3$SettingsFeatureProxyManager(final String str, final Context context, final String str2) {
        this.mProxies.removeIf(new Predicate() { // from class: com.coloros.systemui.common.settingsfeature.-$$Lambda$SettingsFeatureProxyManager$D4wHC1F2GsGiw1dc1ars1DIUT7k
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SettingsFeatureProxyManager.lambda$null$2(str, context, str2, (AbsSettingsFeatureProxy) obj);
            }
        });
    }

    static /* synthetic */ boolean lambda$null$2(String str, Context context, String str2, AbsSettingsFeatureProxy absSettingsFeatureProxy) {
        if (!TextUtils.equals(absSettingsFeatureProxy.getMsgId(), str) || !TextUtils.equals(absSettingsFeatureProxy.getPkgName(context), str2)) {
            return false;
        }
        try {
            if (MessageEntryAgent.deleteMessage(context, str, str2) > 0) {
                LogUtil.internal(LogUtil.TAG_COMMON, TAG, "deleteMsg() msgId = " + str + ", pkgName = " + str2);
                absSettingsFeatureProxy.updateShownState(context, true);
                return true;
            }
            LogUtil.wraning(LogUtil.TAG_COMMON, TAG, "deleteMsg() Illegal value: msgId = " + str + ", pkgName = " + str2);
            return false;
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_COMMON, TAG, "deleteMsg() e = " + e);
            return false;
        }
    }
}
