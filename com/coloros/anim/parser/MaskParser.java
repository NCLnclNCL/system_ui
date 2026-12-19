package com.coloros.anim.parser;

import android.util.JsonReader;
import android.util.Log;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.L;
import com.coloros.anim.model.animatable.AnimatableIntegerValue;
import com.coloros.anim.model.animatable.AnimatableShapeValue;
import com.coloros.anim.model.content.Mask;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class MaskParser {
    private MaskParser() {
    }

    /* JADX WARN: Code duplicated, block: B:26:0x0056  */
    static Mask parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        byte b;
        jsonReader.beginObject();
        Mask.MaskMode maskMode = null;
        boolean zNextBoolean = false;
        AnimatableShapeValue shapeData = null;
        AnimatableIntegerValue integer = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            int iHashCode = strNextName.hashCode();
            byte b2 = -1;
            if (iHashCode != 111) {
                if (iHashCode != 3588) {
                    if (iHashCode != 104433) {
                        if (iHashCode == 3357091 && strNextName.equals("mode")) {
                            b = 0;
                        } else {
                            b = -1;
                        }
                    } else if (strNextName.equals("inv")) {
                        b = 3;
                    } else {
                        b = -1;
                    }
                } else if (strNextName.equals("pt")) {
                    b = 1;
                } else {
                    b = -1;
                }
            } else if (strNextName.equals("o")) {
                b = 2;
            } else {
                b = -1;
            }
            if (b == 0) {
                String strNextString = jsonReader.nextString();
                int iHashCode2 = strNextString.hashCode();
                if (iHashCode2 != 97) {
                    if (iHashCode2 != 105) {
                        if (iHashCode2 == 115 && strNextString.equals("s")) {
                            b2 = 1;
                        }
                    } else if (strNextString.equals("i")) {
                        b2 = 2;
                    }
                } else if (strNextString.equals("a")) {
                    b2 = 0;
                }
                if (b2 == 0) {
                    maskMode = Mask.MaskMode.MASK_MODE_ADD;
                } else if (b2 == 1) {
                    maskMode = Mask.MaskMode.MASK_MODE_SUBTRACT;
                } else if (b2 == 2) {
                    effectiveAnimationComposition.addWarning("Animation contains intersect masks. They are not supported but will be treated like add masks.");
                    maskMode = Mask.MaskMode.MASK_MODE_INTERSECT;
                } else {
                    Log.w(L.TAG, "Unknown mask mode " + strNextName + ". Defaulting to Add.");
                    maskMode = Mask.MaskMode.MASK_MODE_ADD;
                }
            } else if (b == 1) {
                shapeData = AnimatableValueParser.parseShapeData(jsonReader, effectiveAnimationComposition);
            } else if (b == 2) {
                integer = AnimatableValueParser.parseInteger(jsonReader, effectiveAnimationComposition);
            } else if (b == 3) {
                zNextBoolean = jsonReader.nextBoolean();
            } else {
                jsonReader.skipValue();
            }
        }
        jsonReader.endObject();
        return new Mask(maskMode, shapeData, integer, zNextBoolean);
    }
}
