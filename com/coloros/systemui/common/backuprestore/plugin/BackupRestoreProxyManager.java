package com.coloros.systemui.common.backuprestore.plugin;

import android.content.Context;
import android.util.ArraySet;
import androidx.annotation.NonNull;
import com.coloros.systemui.navbar.proxy.NavBarBackupRestoreProxy;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeBackupRestoreProxy;
import com.coloros.systemui.qs.proxy.QsBackupRestoreProxy;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsBackupRestoreProxy;
import java.util.HashMap;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
final class BackupRestoreProxyManager {
    private static volatile BackupRestoreProxyManager sInstance;
    private final Set<AbsBackupRestoreProxy> mProxies = new ArraySet();

    private BackupRestoreProxyManager() {
        addProxy(new NavBarBackupRestoreProxy());
        addProxy(new EnvelopeBackupRestoreProxy());
        addProxy(new SplitScreenSettingsBackupRestoreProxy());
        addProxy(new QsBackupRestoreProxy());
    }

    static BackupRestoreProxyManager getInstance() {
        if (sInstance == null) {
            synchronized (BackupRestoreProxyManager.class) {
                if (sInstance == null) {
                    sInstance = new BackupRestoreProxyManager();
                }
            }
        }
        return sInstance;
    }

    private void addProxy(@NonNull AbsBackupRestoreProxy absBackupRestoreProxy) {
        this.mProxies.add(absBackupRestoreProxy);
    }

    ArraySet<String> getAllKeys() {
        final ArraySet<String> arraySet = new ArraySet<>();
        this.mProxies.forEach(new Consumer() { // from class: com.coloros.systemui.common.backuprestore.plugin.-$$Lambda$BackupRestoreProxyManager$nYQ-9wksl5dqaAWVJStQhHShSpg
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                arraySet.addAll((ArraySet) ((AbsBackupRestoreProxy) obj).loadKeys());
            }
        });
        return arraySet;
    }

    HashMap<String, String> handleBackup(final Context context) {
        final HashMap<String, String> map = new HashMap<>();
        this.mProxies.forEach(new Consumer() { // from class: com.coloros.systemui.common.backuprestore.plugin.-$$Lambda$BackupRestoreProxyManager$gsahCqSjZBZJG5INeZACGJu2Ufk
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                map.putAll(((AbsBackupRestoreProxy) obj).onBackup(context));
            }
        });
        return map;
    }

    void handleRestore(final Context context, final HashMap<String, String> map) {
        if (map == null) {
            return;
        }
        this.mProxies.forEach(new Consumer() { // from class: com.coloros.systemui.common.backuprestore.plugin.-$$Lambda$BackupRestoreProxyManager$HsnJXbMD5ZYx6fl8Ws8k5nbzyWs
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                BackupRestoreProxyManager.lambda$handleRestore$3(map, context, (AbsBackupRestoreProxy) obj);
            }
        });
    }

    static /* synthetic */ void lambda$handleRestore$3(HashMap map, Context context, AbsBackupRestoreProxy absBackupRestoreProxy) {
        final HashMap<String, String> map2 = new HashMap<>();
        final ArraySet<String> arraySetLoadKeys = absBackupRestoreProxy.loadKeys();
        map.forEach(new BiConsumer() { // from class: com.coloros.systemui.common.backuprestore.plugin.-$$Lambda$BackupRestoreProxyManager$5gt2zltuQhg7p4fkq9-HpzXawMA
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                BackupRestoreProxyManager.lambda$null$2(arraySetLoadKeys, map2, (String) obj, (String) obj2);
            }
        });
        absBackupRestoreProxy.onRestore(context, map2);
    }

    static /* synthetic */ void lambda$null$2(ArraySet arraySet, HashMap map, String str, String str2) {
        if (arraySet.contains(str)) {
            map.put(str, str2);
        }
    }
}
