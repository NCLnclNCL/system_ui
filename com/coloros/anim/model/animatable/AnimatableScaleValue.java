package com.coloros.anim.model.animatable;

import com.coloros.anim.animation.keyframe.BaseKeyframeAnimation;
import com.coloros.anim.animation.keyframe.ScaleKeyframeAnimation;
import com.coloros.anim.utils.ColorLog;
import com.coloros.anim.value.Keyframe;
import com.coloros.anim.value.ScaleXY;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableScaleValue extends BaseAnimatableValue<ScaleXY, ScaleXY> {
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

    AnimatableScaleValue() {
        this(new ScaleXY(1.0f, 1.0f));
    }

    public AnimatableScaleValue(ScaleXY scaleXY) {
        super(scaleXY);
    }

    public AnimatableScaleValue(List<Keyframe<ScaleXY>> list) {
        super((List) list);
    }

    @Override // com.coloros.anim.model.animatable.AnimatableValue
    public BaseKeyframeAnimation<ScaleXY, ScaleXY> createAnimation() {
        if (ColorLog.DEBUG_BUILD_LAYER) {
            ColorLog.i("AnimatableScaleValue create ScaleKeyframeAnimation, keyframes is :" + toString());
        }
        return new ScaleKeyframeAnimation(this.keyframes);
    }
}
