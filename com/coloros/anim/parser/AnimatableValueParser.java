package com.coloros.anim.parser;

import android.util.JsonReader;
import androidx.annotation.Nullable;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableColorValue;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableGradientColorValue;
import com.coloros.anim.model.animatable.AnimatableIntegerValue;
import com.coloros.anim.model.animatable.AnimatablePointValue;
import com.coloros.anim.model.animatable.AnimatableScaleValue;
import com.coloros.anim.model.animatable.AnimatableShapeValue;
import com.coloros.anim.model.animatable.AnimatableTextFrame;
import com.coloros.anim.utils.Utils;
import com.coloros.anim.value.Keyframe;
import com.coloros.anim.value.ScaleXY;
import java.io.IOException;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableValueParser {
    private AnimatableValueParser() {
    }

    public static AnimatableFloatValue parseFloat(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return parseFloat(jsonReader, effectiveAnimationComposition, true);
    }

    public static AnimatableFloatValue parseFloat(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, boolean z) throws IOException {
        return new AnimatableFloatValue(parse(jsonReader, z ? Utils.dpScale() : 1.0f, effectiveAnimationComposition, FloatParser.INSTANCE));
    }

    static AnimatableIntegerValue parseInteger(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return new AnimatableIntegerValue(parse(jsonReader, effectiveAnimationComposition, IntegerParser.INSTANCE));
    }

    static AnimatablePointValue parsePoint(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return new AnimatablePointValue(parse(jsonReader, Utils.dpScale(), effectiveAnimationComposition, PointFParser.INSTANCE));
    }

    static AnimatableScaleValue parseScale(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return new AnimatableScaleValue((List<Keyframe<ScaleXY>>) parse(jsonReader, effectiveAnimationComposition, ScaleXYParser.INSTANCE));
    }

    static AnimatableShapeValue parseShapeData(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return new AnimatableShapeValue(parse(jsonReader, Utils.dpScale(), effectiveAnimationComposition, ShapeDataParser.INSTANCE));
    }

    static AnimatableTextFrame parseDocumentData(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return new AnimatableTextFrame(parse(jsonReader, effectiveAnimationComposition, DocumentDataParser.INSTANCE));
    }

    static AnimatableColorValue parseColor(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return new AnimatableColorValue(parse(jsonReader, effectiveAnimationComposition, ColorParser.INSTANCE));
    }

    static AnimatableGradientColorValue parseGradientColor(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, int i) throws IOException {
        return new AnimatableGradientColorValue(parse(jsonReader, effectiveAnimationComposition, new GradientColorParser(i)));
    }

    @Nullable
    private static <T> List<Keyframe<T>> parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, ValueParser<T> valueParser) throws IOException {
        return KeyframesParser.parse(jsonReader, effectiveAnimationComposition, 1.0f, valueParser);
    }

    @Nullable
    private static <T> List<Keyframe<T>> parse(JsonReader jsonReader, float f, EffectiveAnimationComposition effectiveAnimationComposition, ValueParser<T> valueParser) throws IOException {
        return KeyframesParser.parse(jsonReader, effectiveAnimationComposition, f, valueParser);
    }
}
