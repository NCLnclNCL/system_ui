package com.coloros.anim.model.animatable;

import android.graphics.PointF;
import com.coloros.anim.animation.keyframe.BaseKeyframeAnimation;
import com.coloros.anim.animation.keyframe.PathKeyframeAnimation;
import com.coloros.anim.animation.keyframe.PointKeyframeAnimation;
import com.coloros.anim.utils.ColorLog;
import com.coloros.anim.value.Keyframe;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatablePathValue implements AnimatableValue<PointF, PointF> {
    private final List<Keyframe<PointF>> keyframes;

    public AnimatablePathValue() {
        this.keyframes = Collections.singletonList(new Keyframe(new PointF(0.0f, 0.0f)));
    }

    public AnimatablePathValue(List<Keyframe<PointF>> list) {
        this.keyframes = list;
    }

    @Override // com.coloros.anim.model.animatable.AnimatableValue
    public List<Keyframe<PointF>> getKeyframes() {
        return this.keyframes;
    }

    @Override // com.coloros.anim.model.animatable.AnimatableValue
    public boolean isStatic() {
        return this.keyframes.size() == 1 && this.keyframes.get(0).isStatic();
    }

    @Override // com.coloros.anim.model.animatable.AnimatableValue
    public BaseKeyframeAnimation<PointF, PointF> createAnimation() {
        if (this.keyframes.get(0).isStatic()) {
            if (ColorLog.DEBUG_BUILD_LAYER) {
                ColorLog.i("AnimatablePathValue.create PointKeyframeAnimation, keyframes is :" + toString());
            }
            return new PointKeyframeAnimation(this.keyframes);
        }
        if (ColorLog.DEBUG_BUILD_LAYER) {
            ColorLog.i("AnimatablePathValue.create PathKeyframeAnimation, keyframes is :" + toString());
        }
        return new PathKeyframeAnimation(this.keyframes);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (!this.keyframes.isEmpty()) {
            sb.append("values=");
            sb.append(Arrays.toString(this.keyframes.toArray()));
        }
        return sb.toString();
    }
}
