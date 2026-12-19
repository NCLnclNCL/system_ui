package com.coloros.anim.value;

import com.coloros.anim.utils.MiscUtils;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveRelativeIntegerValueCallback extends EffectiveValueCallback<Integer> {
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.coloros.anim.value.EffectiveValueCallback
    public Integer getValue(EffectiveFrameInfo<Integer> effectiveFrameInfo) {
        return Integer.valueOf(MiscUtils.lerp(effectiveFrameInfo.getStartValue().intValue(), effectiveFrameInfo.getEndValue().intValue(), effectiveFrameInfo.getInterpolatedKeyframeProgress()) + getOffset(effectiveFrameInfo).intValue());
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Integer getOffset(EffectiveFrameInfo<Integer> effectiveFrameInfo) {
        if (this.value == 0) {
            throw new IllegalArgumentException("You must provide a static value in the constructor , call setValue, or override getValue.");
        }
        return (Integer) this.value;
    }
}
