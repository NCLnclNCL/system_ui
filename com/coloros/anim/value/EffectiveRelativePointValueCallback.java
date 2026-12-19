package com.coloros.anim.value;

import android.graphics.PointF;
import androidx.annotation.NonNull;
import com.coloros.anim.utils.MiscUtils;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveRelativePointValueCallback extends EffectiveValueCallback<PointF> {
    private final PointF point;

    public EffectiveRelativePointValueCallback() {
        this.point = new PointF();
    }

    public EffectiveRelativePointValueCallback(@NonNull PointF pointF) {
        super(pointF);
        this.point = new PointF();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.coloros.anim.value.EffectiveValueCallback
    public final PointF getValue(EffectiveFrameInfo<PointF> effectiveFrameInfo) {
        this.point.set(MiscUtils.lerp(effectiveFrameInfo.getStartValue().x, effectiveFrameInfo.getEndValue().x, effectiveFrameInfo.getInterpolatedKeyframeProgress()), MiscUtils.lerp(effectiveFrameInfo.getStartValue().y, effectiveFrameInfo.getEndValue().y, effectiveFrameInfo.getInterpolatedKeyframeProgress()));
        PointF offset = getOffset(effectiveFrameInfo);
        this.point.offset(offset.x, offset.y);
        return this.point;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public PointF getOffset(EffectiveFrameInfo<PointF> effectiveFrameInfo) {
        if (this.value == 0) {
            throw new IllegalArgumentException("You must provide a static value in the constructor , call setValue, or override getValue.");
        }
        return (PointF) this.value;
    }
}
