package com.coloros.anim.value;

import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;

/* JADX INFO: loaded from: classes2.dex */
abstract class EffectiveInterpolatedValue<T> extends EffectiveValueCallback<T> {
    private final T endValue;
    private final Interpolator interpolator;
    private final T startValue;

    abstract T interpolateValue(T t, T t2, float f);

    EffectiveInterpolatedValue(T t, T t2) {
        this(t, t2, new LinearInterpolator());
    }

    EffectiveInterpolatedValue(T t, T t2, Interpolator interpolator) {
        this.startValue = t;
        this.endValue = t2;
        this.interpolator = interpolator;
    }

    @Override // com.coloros.anim.value.EffectiveValueCallback
    public T getValue(EffectiveFrameInfo<T> effectiveFrameInfo) {
        return interpolateValue(this.startValue, this.endValue, this.interpolator.getInterpolation(effectiveFrameInfo.getOverallProgress()));
    }
}
