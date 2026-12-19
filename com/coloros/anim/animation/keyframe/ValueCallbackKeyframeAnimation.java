package com.coloros.anim.animation.keyframe;

import androidx.annotation.Nullable;
import com.coloros.anim.value.EffectiveFrameInfo;
import com.coloros.anim.value.EffectiveValueCallback;
import com.coloros.anim.value.Keyframe;
import java.util.Collections;

/* JADX INFO: loaded from: classes2.dex */
public class ValueCallbackKeyframeAnimation<K, A> extends BaseKeyframeAnimation<K, A> {
    private final EffectiveFrameInfo<A> frameInfo;
    private final A valueCallbackValue;

    @Override // com.coloros.anim.animation.keyframe.BaseKeyframeAnimation
    float getEndProgress() {
        return 1.0f;
    }

    public ValueCallbackKeyframeAnimation(EffectiveValueCallback<A> effectiveValueCallback) {
        this(effectiveValueCallback, null);
    }

    public ValueCallbackKeyframeAnimation(EffectiveValueCallback<A> effectiveValueCallback, @Nullable A a) {
        super(Collections.emptyList());
        this.frameInfo = new EffectiveFrameInfo<>();
        setValueCallback(effectiveValueCallback);
        this.valueCallbackValue = a;
    }

    @Override // com.coloros.anim.animation.keyframe.BaseKeyframeAnimation
    public void notifyListeners() {
        if (this.valueCallback != null) {
            super.notifyListeners();
        }
    }

    @Override // com.coloros.anim.animation.keyframe.BaseKeyframeAnimation
    public A getValue() {
        EffectiveValueCallback<A> effectiveValueCallback = this.valueCallback;
        A a = this.valueCallbackValue;
        return effectiveValueCallback.getValueInternal(0.0f, 0.0f, a, a, getProgress(), getProgress(), getProgress());
    }

    @Override // com.coloros.anim.animation.keyframe.BaseKeyframeAnimation
    A getValue(Keyframe<K> keyframe, float f) {
        return getValue();
    }
}
