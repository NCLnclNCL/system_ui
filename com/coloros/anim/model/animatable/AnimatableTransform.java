package com.coloros.anim.model.animatable;

import android.graphics.PointF;
import androidx.annotation.Nullable;
import com.coloros.anim.EffectiveAnimationDrawable;
import com.coloros.anim.animation.content.Content;
import com.coloros.anim.animation.content.ModifierContent;
import com.coloros.anim.animation.keyframe.TransformKeyframeAnimation;
import com.coloros.anim.model.content.ContentModel;
import com.coloros.anim.model.layer.BaseLayer;
import com.coloros.anim.utils.ColorLog;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableTransform implements ModifierContent, ContentModel {

    @Nullable
    private final AnimatablePathValue anchorPoint;

    @Nullable
    private final AnimatableFloatValue endOpacity;

    @Nullable
    private final AnimatableIntegerValue opacity;

    @Nullable
    private final AnimatableValue<PointF, PointF> position;

    @Nullable
    private final AnimatableFloatValue rotation;

    @Nullable
    private final AnimatableScaleValue scale;

    @Nullable
    private final AnimatableFloatValue skew;

    @Nullable
    private final AnimatableFloatValue skewAngle;

    @Nullable
    private final AnimatableFloatValue startOpacity;

    @Override // com.coloros.anim.model.content.ContentModel
    @Nullable
    public Content toContent(EffectiveAnimationDrawable effectiveAnimationDrawable, BaseLayer baseLayer) {
        return null;
    }

    public AnimatableTransform() {
        this(null, null, null, null, null, null, null, null, null);
    }

    public AnimatableTransform(@Nullable AnimatablePathValue animatablePathValue, @Nullable AnimatableValue<PointF, PointF> animatableValue, @Nullable AnimatableScaleValue animatableScaleValue, @Nullable AnimatableFloatValue animatableFloatValue, @Nullable AnimatableIntegerValue animatableIntegerValue, @Nullable AnimatableFloatValue animatableFloatValue2, @Nullable AnimatableFloatValue animatableFloatValue3, @Nullable AnimatableFloatValue animatableFloatValue4, @Nullable AnimatableFloatValue animatableFloatValue5) {
        this.anchorPoint = animatablePathValue;
        this.position = animatableValue;
        this.scale = animatableScaleValue;
        this.rotation = animatableFloatValue;
        this.opacity = animatableIntegerValue;
        this.startOpacity = animatableFloatValue2;
        this.endOpacity = animatableFloatValue3;
        this.skew = animatableFloatValue4;
        this.skewAngle = animatableFloatValue5;
    }

    @Nullable
    public AnimatablePathValue getAnchorPoint() {
        return this.anchorPoint;
    }

    @Nullable
    public AnimatableValue<PointF, PointF> getPosition() {
        return this.position;
    }

    @Nullable
    public AnimatableScaleValue getScale() {
        return this.scale;
    }

    @Nullable
    public AnimatableFloatValue getRotation() {
        return this.rotation;
    }

    @Nullable
    public AnimatableIntegerValue getOpacity() {
        return this.opacity;
    }

    @Nullable
    public AnimatableFloatValue getStartOpacity() {
        return this.startOpacity;
    }

    @Nullable
    public AnimatableFloatValue getEndOpacity() {
        return this.endOpacity;
    }

    @Nullable
    public AnimatableFloatValue getSkew() {
        return this.skew;
    }

    @Nullable
    public AnimatableFloatValue getSkewAngle() {
        return this.skewAngle;
    }

    public TransformKeyframeAnimation createAnimation() {
        if (ColorLog.DEBUG_BUILD_LAYER) {
            ColorLog.i("AnimatableTransform create TransformKeyframeAnimation, " + print());
        }
        return new TransformKeyframeAnimation(this);
    }

    private String print() {
        StringBuilder sb = new StringBuilder();
        sb.append("AnimatableTransform:{");
        if (this.anchorPoint != null) {
            sb.append("anchorPoint = ");
            sb.append(this.anchorPoint.toString());
        }
        if (this.scale != null) {
            sb.append("scale = ");
            sb.append(this.scale.toString());
        }
        if (this.rotation != null) {
            sb.append("rotation = ");
            sb.append(this.rotation.toString());
        }
        if (this.opacity != null) {
            sb.append("opacity = ");
            sb.append(this.opacity.toString());
        }
        if (this.skew != null) {
            sb.append("skew = ");
            sb.append(this.skew.toString());
        }
        if (this.skewAngle != null) {
            sb.append("skewAngle = ");
            sb.append(this.skewAngle.toString());
        }
        if (this.startOpacity != null) {
            sb.append("startOpacity = ");
            sb.append(this.startOpacity.toString());
        }
        if (this.endOpacity != null) {
            sb.append("endOpacity = ");
            sb.append(this.endOpacity.toString());
        }
        sb.append("}");
        return sb.toString();
    }
}
