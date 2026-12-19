package com.coloros.systemui.notification.helper;

/* JADX INFO: loaded from: classes2.dex */
public interface KeyListenerController<K, V> {
    void addListener(K k, V v);

    <K> void removeListener(K k);
}
