package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableShapeValue;
import com.coloros.anim.model.content.ShapePath;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class ShapePathParser {
    private ShapePathParser() {
    }

    static ShapePath parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        String strNextString = null;
        AnimatableShapeValue shapeData = null;
        int iNextInt = 0;
        boolean zNextBoolean = false;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 3324) {
                if (iHashCode != 3432) {
                    if (iHashCode != 3519) {
                        if (iHashCode == 104415 && strNextName.equals("ind")) {
                            b = 1;
                        }
                    } else if (strNextName.equals("nm")) {
                        b = 0;
                    }
                } else if (strNextName.equals("ks")) {
                    b = 2;
                }
            } else if (strNextName.equals("hd")) {
                b = 3;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
            } else if (b == 1) {
                iNextInt = jsonReader.nextInt();
            } else if (b == 2) {
                shapeData = AnimatableValueParser.parseShapeData(jsonReader, effectiveAnimationComposition);
            } else if (b == 3) {
                zNextBoolean = jsonReader.nextBoolean();
            } else {
                jsonReader.skipValue();
            }
        }
        return new ShapePath(strNextString, iNextInt, shapeData, zNextBoolean);
    }
}
