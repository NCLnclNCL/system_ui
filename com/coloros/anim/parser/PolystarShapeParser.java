package com.coloros.anim.parser;

import android.graphics.PointF;
import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableValue;
import com.coloros.anim.model.content.PolystarShape;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class PolystarShapeParser {
    private PolystarShapeParser() {
    }

    /* JADX WARN: Code duplicated, block: B:56:0x00b4  */
    static PolystarShape parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        boolean zNextBoolean = false;
        String strNextString = null;
        PolystarShape.Type typeForValue = null;
        AnimatableFloatValue animatableFloatValue = null;
        AnimatableValue<PointF, PointF> splitPath = null;
        AnimatableFloatValue animatableFloatValue2 = null;
        AnimatableFloatValue animatableFloatValue3 = null;
        AnimatableFloatValue animatableFloatValue4 = null;
        AnimatableFloatValue animatableFloatValue5 = null;
        AnimatableFloatValue animatableFloatValue6 = null;
        while (jsonReader.hasNext()) {
            switch (jsonReader.nextName()) {
                case "nm":
                    strNextString = jsonReader.nextString();
                    break;
                case "sy":
                    typeForValue = PolystarShape.Type.forValue(jsonReader.nextInt());
                    break;
                case "pt":
                    animatableFloatValue = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    break;
                case "p":
                    splitPath = AnimatablePathValueParser.parseSplitPath(jsonReader, effectiveAnimationComposition);
                    break;
                case "r":
                    animatableFloatValue2 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    break;
                case "or":
                    animatableFloatValue4 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
                    break;
                case "os":
                    animatableFloatValue6 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    break;
                case "ir":
                    animatableFloatValue3 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
                    break;
                case "is":
                    animatableFloatValue5 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
                    break;
                case "hd":
                    zNextBoolean = jsonReader.nextBoolean();
                    break;
                default:
                    jsonReader.skipValue();
                    break;
            }
        }
        return new PolystarShape(strNextString, typeForValue, animatableFloatValue, splitPath, animatableFloatValue2, animatableFloatValue3, animatableFloatValue4, animatableFloatValue5, animatableFloatValue6, zNextBoolean);
    }
}
