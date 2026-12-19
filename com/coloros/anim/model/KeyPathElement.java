package com.coloros.anim.model;

import androidx.annotation.Nullable;
import com.coloros.anim.value.EffectiveValueCallback;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public interface KeyPathElement {
    <T> void addValueCallback(T t, @Nullable EffectiveValueCallback<T> effectiveValueCallback);

    void resolveKeyPath(KeyPath keyPath, int i, List<KeyPath> list, KeyPath keyPath2);
}
