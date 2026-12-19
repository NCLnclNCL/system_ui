package com.coloros.anim.parser;

import android.graphics.PointF;
import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatablePointValue;
import com.coloros.anim.model.animatable.AnimatableValue;
import com.coloros.anim.model.content.CircleShape;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class CircleShapeParser {
    private CircleShapeParser() {
    }

    static CircleShape parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, int i) throws IOException {
        boolean z = i == 3;
        boolean zNextBoolean = false;
        String strNextString = null;
        AnimatableValue<PointF, PointF> splitPath = null;
        AnimatablePointValue point = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 100) {
                if (iHashCode != 112) {
                    if (iHashCode != 115) {
                        if (iHashCode != 3324) {
                            if (iHashCode == 3519 && strNextName.equals("nm")) {
                                b = 0;
                            }
                        } else if (strNextName.equals("hd")) {
                            b = 3;
                        }
                    } else if (strNextName.equals("s")) {
                        b = 2;
                    }
                } else if (strNextName.equals("p")) {
                    b = 1;
                }
            } else if (strNextName.equals("d")) {
                b = 4;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
            } else if (b == 1) {
                splitPath = AnimatablePathValueParser.parseSplitPath(jsonReader, effectiveAnimationComposition);
            } else if (b == 2) {
                point = AnimatableValueParser.parsePoint(jsonReader, effectiveAnimationComposition);
            } else if (b == 3) {
                zNextBoolean = jsonReader.nextBoolean();
            } else if (b == 4) {
                z = jsonReader.nextInt() == 3;
            } else {
                jsonReader.skipValue();
            }
        }
        return new CircleShape(strNextString, splitPath, point, z, zNextBoolean);
    }
}
