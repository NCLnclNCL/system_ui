package com.coloros.anim.value;

import android.view.animation.Interpolator;
import com.coloros.anim.utils.MiscUtils;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveInterpolatedIntegerValue extends EffectiveInterpolatedValue<Integer> {
    public EffectiveInterpolatedIntegerValue(Integer num, Integer num2) {
        super(num, num2);
    }

    public EffectiveInterpolatedIntegerValue(Integer num, Integer num2, Interpolator interpolator) {
        super(num, num2, interpolator);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // com.coloros.anim.value.EffectiveInterpolatedValue
    public Integer interpolateValue(Integer num, Integer num2, float f) {
        return Integer.valueOf(MiscUtils.lerp(num.intValue(), num2.intValue(), f));
    }
}
