package com.coloros.anim.value;

import android.view.animation.Interpolator;
import com.coloros.anim.utils.MiscUtils;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveInterpolatedFloatValue extends EffectiveInterpolatedValue<Float> {
    public EffectiveInterpolatedFloatValue(Float f, Float f2) {
        super(f, f2);
    }

    public EffectiveInterpolatedFloatValue(Float f, Float f2, Interpolator interpolator) {
        super(f, f2, interpolator);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // com.coloros.anim.value.EffectiveInterpolatedValue
    public Float interpolateValue(Float f, Float f2, float f3) {
        return Float.valueOf(MiscUtils.lerp(f.floatValue(), f2.floatValue(), f3));
    }
}
