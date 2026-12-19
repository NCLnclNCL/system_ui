package com.coloros.anim.model.animatable;

import android.graphics.Path;
import com.coloros.anim.animation.keyframe.BaseKeyframeAnimation;
import com.coloros.anim.animation.keyframe.ShapeKeyframeAnimation;
import com.coloros.anim.model.content.ShapeData;
import com.coloros.anim.utils.ColorLog;
import com.coloros.anim.value.Keyframe;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableShapeValue extends BaseAnimatableValue<ShapeData, Path> {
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

    public AnimatableShapeValue(List<Keyframe<ShapeData>> list) {
        super((List) list);
    }

    @Override // com.coloros.anim.model.animatable.AnimatableValue
    public BaseKeyframeAnimation<ShapeData, Path> createAnimation() {
        if (ColorLog.DEBUG_BUILD_LAYER) {
            ColorLog.i("AnimatableShapeValue create ShapeKeyframeAnimation, keyframes is :" + toString());
        }
        return new ShapeKeyframeAnimation(this.keyframes);
    }
}
