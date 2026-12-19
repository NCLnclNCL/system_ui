package com.coloros.anim.parser;

import android.graphics.PointF;
import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatablePointValue;
import com.coloros.anim.model.animatable.AnimatableValue;
import com.coloros.anim.model.content.RectangleShape;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class RectangleShapeParser {
    private RectangleShapeParser() {
    }

    static RectangleShape parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        boolean zNextBoolean = false;
        String strNextString = null;
        AnimatableValue<PointF, PointF> splitPath = null;
        AnimatablePointValue point = null;
        AnimatableFloatValue animatableFloatValue = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 112) {
                if (iHashCode != 3324) {
                    if (iHashCode != 3519) {
                        if (iHashCode != 114) {
                            if (iHashCode == 115 && strNextName.equals("s")) {
                                b = 2;
                            }
                        } else if (strNextName.equals("r")) {
                            b = 3;
                        }
                    } else if (strNextName.equals("nm")) {
                        b = 0;
                    }
                } else if (strNextName.equals("hd")) {
                    b = 4;
                }
            } else if (strNextName.equals("p")) {
                b = 1;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
            } else if (b == 1) {
                splitPath = AnimatablePathValueParser.parseSplitPath(jsonReader, effectiveAnimationComposition);
            } else if (b == 2) {
                point = AnimatableValueParser.parsePoint(jsonReader, effectiveAnimationComposition);
            } else if (b == 3) {
                animatableFloatValue = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
            } else if (b == 4) {
                zNextBoolean = jsonReader.nextBoolean();
            } else {
                jsonReader.skipValue();
            }
        }
        return new RectangleShape(strNextString, splitPath, point, animatableFloatValue, zNextBoolean);
    }
}
