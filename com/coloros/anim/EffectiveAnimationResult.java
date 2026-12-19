package com.coloros.anim;

import androidx.annotation.Nullable;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public final class EffectiveAnimationResult<V> {

    @Nullable
    private final Throwable exception;

    @Nullable
    private final V value;

    public EffectiveAnimationResult(V v) {
        this.value = v;
        this.exception = null;
    }

    public EffectiveAnimationResult(Throwable th) {
        this.exception = th;
        this.value = null;
    }

    @Nullable
    public V getValue() {
        return this.value;
    }

    @Nullable
    public Throwable getException() {
        return this.exception;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof EffectiveAnimationResult)) {
            return false;
        }
        EffectiveAnimationResult effectiveAnimationResult = (EffectiveAnimationResult) obj;
        if (getValue() != null && getValue().equals(effectiveAnimationResult.getValue())) {
            return true;
        }
        if (getException() == null || effectiveAnimationResult.getException() == null) {
            return false;
        }
        return getException().toString().equals(getException().toString());
    }

    public int hashCode() {
        return Arrays.hashCode(new Object[]{getValue(), getException()});
    }
}
