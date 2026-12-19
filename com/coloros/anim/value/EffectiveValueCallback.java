package com.coloros.anim.value;

import androidx.annotation.Nullable;
import com.coloros.anim.animation.keyframe.BaseKeyframeAnimation;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveValueCallback<T> {

    @Nullable
    private BaseKeyframeAnimation<?, ?> animation;
    private final EffectiveFrameInfo<T> frameInfo;

    @Nullable
    protected T value;

    public EffectiveValueCallback() {
        this.frameInfo = new EffectiveFrameInfo<>();
        this.value = null;
    }

    public EffectiveValueCallback(@Nullable T t) {
        this.frameInfo = new EffectiveFrameInfo<>();
        this.value = null;
        this.value = t;
    }

    @Nullable
    public T getValue(EffectiveFrameInfo<T> effectiveFrameInfo) {
        return this.value;
    }

    public final void setValue(@Nullable T t) {
        this.value = t;
        BaseKeyframeAnimation<?, ?> baseKeyframeAnimation = this.animation;
        if (baseKeyframeAnimation != null) {
            baseKeyframeAnimation.notifyListeners();
        }
    }

    @Nullable
    public final T getValueInternal(float f, float f2, T t, T t2, float f3, float f4, float f5) {
        return getValue(this.frameInfo.set(f, f2, t, t2, f3, f4, f5));
    }

    public final void setAnimation(@Nullable BaseKeyframeAnimation<?, ?> baseKeyframeAnimation) {
        this.animation = baseKeyframeAnimation;
    }
}
