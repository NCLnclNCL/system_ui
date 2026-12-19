package com.coloros.anim.model.animatable;

import com.coloros.anim.animation.keyframe.BaseKeyframeAnimation;
import com.coloros.anim.animation.keyframe.FloatKeyframeAnimation;
import com.coloros.anim.utils.ColorLog;
import com.coloros.anim.value.Keyframe;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableFloatValue extends BaseAnimatableValue<Float, Float> {
    @Override // com.coloros.anim.model.animatable.BaseAnimatableValue, com.coloros.anim.model.animatable.AnimatableValue
    public /* bridge */ /* synthetic */ List getKeyframes() {
        return super.getKeyframes();
    }

    @Override // com.coloros.anim.model.animatable.BaseAnimatableValue, com.coloros.anim.model.animatable.AnimatableValue
    public /* bridge */ /* synthetic */ boolean isStatic() {
        return super.isStatic();
    }

    @Override // com.coloros.anim.model.animatable.BaseAnimatableValue
    public /* bridge */ /* synthetic */ String toString() {
        return super.toString();
    }

    AnimatableFloatValue() {
        super(Float.valueOf(0.0f));
    }

    public AnimatableFloatValue(List<Keyframe<Float>> list) {
        super((List) list);
    }

    @Override // com.coloros.anim.model.animatable.AnimatableValue
    public BaseKeyframeAnimation<Float, Float> createAnimation() {
        if (ColorLog.DEBUG_BUILD_LAYER) {
            ColorLog.i("AnimatableFloatValue create FloatKeyframeAnimation, keyframes is :" + toString());
        }
        return new FloatKeyframeAnimation(this.keyframes);
    }
}
