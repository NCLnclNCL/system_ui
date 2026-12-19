package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableTransform;
import com.coloros.anim.model.content.Repeater;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class RepeaterParser {
    private RepeaterParser() {
    }

    static Repeater parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        boolean zNextBoolean = false;
        String strNextString = null;
        AnimatableFloatValue animatableFloatValue = null;
        AnimatableFloatValue animatableFloatValue2 = null;
        AnimatableTransform animatableTransform = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 99) {
                if (iHashCode != 111) {
                    if (iHashCode != 3324) {
                        if (iHashCode != 3519) {
                            if (iHashCode == 3710 && strNextName.equals("tr")) {
                                b = 3;
                            }
                        } else if (strNextName.equals("nm")) {
                            b = 0;
                        }
                    } else if (strNextName.equals("hd")) {
                        b = 4;
                    }
                } else if (strNextName.equals("o")) {
                    b = 2;
                }
            } else if (strNextName.equals("c")) {
                b = 1;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
            } else if (b == 1) {
                animatableFloatValue = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
            } else if (b == 2) {
                animatableFloatValue2 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, false);
            } else if (b == 3) {
                animatableTransform = AnimatableTransformParser.parse(jsonReader, effectiveAnimationComposition);
            } else if (b == 4) {
                zNextBoolean = jsonReader.nextBoolean();
            } else {
                jsonReader.skipValue();
            }
        }
        return new Repeater(strNextString, animatableFloatValue, animatableFloatValue2, animatableTransform, zNextBoolean);
    }
}
