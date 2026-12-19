package com.coloros.anim.value;

import androidx.annotation.NonNull;
import com.coloros.anim.utils.MiscUtils;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveRelativeFloatValueCallback extends EffectiveValueCallback<Float> {
    public EffectiveRelativeFloatValueCallback() {
    }

    public EffectiveRelativeFloatValueCallback(@NonNull Float f) {
        super(f);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.coloros.anim.value.EffectiveValueCallback
    public Float getValue(EffectiveFrameInfo<Float> effectiveFrameInfo) {
        return Float.valueOf(MiscUtils.lerp(effectiveFrameInfo.getStartValue().floatValue(), effectiveFrameInfo.getEndValue().floatValue(), effectiveFrameInfo.getInterpolatedKeyframeProgress()) + getOffset(effectiveFrameInfo).floatValue());
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Float getOffset(EffectiveFrameInfo<Float> effectiveFrameInfo) {
        if (this.value == 0) {
            throw new IllegalArgumentException("You must provide a static value in the constructor , call setValue, or override getValue.");
        }
        return (Float) this.value;
    }
}
