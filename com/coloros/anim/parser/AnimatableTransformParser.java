package com.coloros.anim.parser;

import android.graphics.PointF;
import android.util.JsonReader;
import android.util.JsonToken;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableIntegerValue;
import com.coloros.anim.model.animatable.AnimatablePathValue;
import com.coloros.anim.model.animatable.AnimatableScaleValue;
import com.coloros.anim.model.animatable.AnimatableSplitDimensionPathValue;
import com.coloros.anim.model.animatable.AnimatableTransform;
import com.coloros.anim.model.animatable.AnimatableValue;
import com.coloros.anim.value.Keyframe;
import com.coloros.anim.value.ScaleXY;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableTransformParser {
    private AnimatableTransformParser() {
    }

    /* JADX WARN: Code duplicated, block: B:62:0x00c9  */
    public static AnimatableTransform parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        boolean z = jsonReader.peek() == JsonToken.BEGIN_OBJECT;
        if (z) {
            jsonReader.beginObject();
        }
        AnimatableFloatValue animatableFloatValue = null;
        AnimatablePathValue animatablePathValue = null;
        AnimatableValue<PointF, PointF> splitPath = null;
        AnimatableScaleValue scale = null;
        AnimatableFloatValue animatableFloatValue2 = null;
        AnimatableFloatValue animatableFloatValue3 = null;
        AnimatableIntegerValue integer = null;
        AnimatableFloatValue animatableFloatValue4 = null;
        AnimatableFloatValue animatableFloatValue5 = null;
        while (jsonReader.hasNext()) {
            switch (jsonReader.nextName()) {
                case "a":
                    jsonReader.beginObject();
                    while (jsonReader.hasNext()) {
                        if (jsonReader.nextName().equals("k")) {
                            animatablePathValue = AnimatablePathValueParser.parse(jsonReader, effectiveAnimationComposition);
                        } else {
                            jsonReader.skipValue();
                        }
                    }
                    jsonReader.endObject();
                    continue;
                    break;
                case "p":
                    splitPath = AnimatablePathValueParser.parseSplitPath(jsonReader, effectiveAnimationComposition);
                    continue;
                    break;
                case "s":
                    scale = AnimatableValueParser.parseScale(jsonReader, effectiveAnimationComposition);
                    continue;
                    break;
                case "rz":
                    effectiveAnimationComposition.addWarning("EffectiveAnimation doesn't support 3D layers.");
                    break;
                case "r":
                    break;
                case "o":
                    integer = AnimatableValueParser.parseInteger(jsonReader, effectiveAnimationComposition);
                    continue;
                    break;
                case "so":
                    animatableFloatValue4 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    continue;
                    break;
                case "eo":
                    animatableFloatValue5 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    continue;
                    break;
                case "sk":
                    animatableFloatValue2 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    continue;
                    break;
                case "sa":
                    animatableFloatValue3 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    continue;
                    break;
                default:
                    jsonReader.skipValue();
                    continue;
                    break;
            }
            AnimatableFloatValue animatableFloatValue6 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
            if (animatableFloatValue6.getKeyframes().isEmpty()) {
                animatableFloatValue6.getKeyframes().add(new Keyframe(effectiveAnimationComposition, Float.valueOf(0.0f), Float.valueOf(0.0f), null, 0.0f, Float.valueOf(effectiveAnimationComposition.getEndFrame())));
            } else if (((Keyframe) animatableFloatValue6.getKeyframes().get(0)).startValue == 0) {
                animatableFloatValue6.getKeyframes().set(0, new Keyframe(effectiveAnimationComposition, Float.valueOf(0.0f), Float.valueOf(0.0f), null, 0.0f, Float.valueOf(effectiveAnimationComposition.getEndFrame())));
            }
            animatableFloatValue = animatableFloatValue6;
        }
        if (z) {
            jsonReader.endObject();
        }
        if (isAnchorPointIdentity(animatablePathValue)) {
            animatablePathValue = null;
        }
        return new AnimatableTransform(animatablePathValue, isPositionIdentity(splitPath) ? null : splitPath, isScaleIdentity(scale) ? null : scale, isRotationIdentity(animatableFloatValue) ? null : animatableFloatValue, integer, animatableFloatValue4, animatableFloatValue5, isSkewIdentity(animatableFloatValue2) ? null : animatableFloatValue2, isSkewAngleIdentity(animatableFloatValue3) ? null : animatableFloatValue3);
    }

    private static boolean isAnchorPointIdentity(AnimatablePathValue animatablePathValue) {
        return animatablePathValue == null || (animatablePathValue.isStatic() && animatablePathValue.getKeyframes().get(0).startValue.equals(0.0f, 0.0f));
    }

    private static boolean isPositionIdentity(AnimatableValue<PointF, PointF> animatableValue) {
        return animatableValue == null || (!(animatableValue instanceof AnimatableSplitDimensionPathValue) && animatableValue.isStatic() && animatableValue.getKeyframes().get(0).startValue.equals(0.0f, 0.0f));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static boolean isRotationIdentity(AnimatableFloatValue animatableFloatValue) {
        return animatableFloatValue == null || (animatableFloatValue.isStatic() && ((Float) ((Keyframe) animatableFloatValue.getKeyframes().get(0)).startValue).floatValue() == 0.0f);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static boolean isScaleIdentity(AnimatableScaleValue animatableScaleValue) {
        return animatableScaleValue == null || (animatableScaleValue.isStatic() && ((ScaleXY) ((Keyframe) animatableScaleValue.getKeyframes().get(0)).startValue).equals(1.0f, 1.0f));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static boolean isSkewIdentity(AnimatableFloatValue animatableFloatValue) {
        return animatableFloatValue == null || (animatableFloatValue.isStatic() && ((Float) ((Keyframe) animatableFloatValue.getKeyframes().get(0)).startValue).floatValue() == 0.0f);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static boolean isSkewAngleIdentity(AnimatableFloatValue animatableFloatValue) {
        return animatableFloatValue == null || (animatableFloatValue.isStatic() && ((Float) ((Keyframe) animatableFloatValue.getKeyframes().get(0)).startValue).floatValue() == 0.0f);
    }
}
