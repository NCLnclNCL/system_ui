package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.content.ShapeTrimPath;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class ShapeTrimPathParser {
    private ShapeTrimPathParser() {
    }

    /* JADX WARN: Code duplicated, block: B:36:0x0074  */
    static ShapeTrimPath parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        byte b;
        String strNextString = null;
        ShapeTrimPath.Type typeForId = null;
        AnimatableFloatValue animatableFloatValue = null;
        AnimatableFloatValue animatableFloatValue2 = null;
        AnimatableFloatValue animatableFloatValue3 = null;
        boolean zNextBoolean = false;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 101) {
                if (iHashCode != 109) {
                    if (iHashCode != 111) {
                        if (iHashCode != 115) {
                            if (iHashCode != 3324) {
                                if (iHashCode == 3519 && strNextName.equals("nm")) {
                                    b = 3;
                                } else {
                                    b = -1;
                                }
                            } else if (strNextName.equals("hd")) {
                                b = 5;
                            } else {
                                b = -1;
                            }
                        } else if (strNextName.equals("s")) {
                            b = 0;
                        } else {
                            b = -1;
                        }
                    } else if (strNextName.equals("o")) {
                        b = 2;
                    } else {
                        b = -1;
                    }
                } else if (strNextName.equals("m")) {
                    b = 4;
                } else {
                    b = -1;
                }
            } else if (strNextName.equals("e")) {
                b = 1;
            } else {
                b = -1;
            }
            if (b == 0) {
                animatableFloatValue = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
            } else if (b == 1) {
                animatableFloatValue2 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
            } else if (b == 2) {
                animatableFloatValue3 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
            } else if (b == 3) {
                strNextString = jsonReader.nextString();
            } else if (b == 4) {
                typeForId = ShapeTrimPath.Type.forId(jsonReader.nextInt());
            } else if (b == 5) {
                zNextBoolean = jsonReader.nextBoolean();
            } else {
                jsonReader.skipValue();
            }
        }
        return new ShapeTrimPath(strNextString, typeForId, animatableFloatValue, animatableFloatValue2, animatableFloatValue3, zNextBoolean);
    }
}
