package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableColorValue;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableTextProperties;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class AnimatableTextPropertiesParser {
    private AnimatableTextPropertiesParser() {
    }

    public static AnimatableTextProperties parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        jsonReader.beginObject();
        AnimatableTextProperties animatableTextProperties = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            if (strNextName.hashCode() == 97 && strNextName.equals("a")) {
                b = 0;
            }
            if (b == 0) {
                animatableTextProperties = parseAnimatableTextProperties(jsonReader, effectiveAnimationComposition);
            } else {
                jsonReader.skipValue();
            }
        }
        jsonReader.endObject();
        return animatableTextProperties == null ? new AnimatableTextProperties(null, null, null, null) : animatableTextProperties;
    }

    private static AnimatableTextProperties parseAnimatableTextProperties(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        jsonReader.beginObject();
        AnimatableColorValue color2 = null;
        AnimatableColorValue color3 = null;
        AnimatableFloatValue animatableFloatValue = null;
        AnimatableFloatValue animatableFloatValue2 = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 116) {
                if (iHashCode != 3261) {
                    if (iHashCode != 3664) {
                        if (iHashCode == 3684 && strNextName.equals("sw")) {
                            b = 2;
                        }
                    } else if (strNextName.equals("sc")) {
                        b = 1;
                    }
                } else if (strNextName.equals("fc")) {
                    b = 0;
                }
            } else if (strNextName.equals("t")) {
                b = 3;
            }
            if (b == 0) {
                color2 = AnimatableValueParser.parseColor(jsonReader, effectiveAnimationComposition);
            } else if (b == 1) {
                color3 = AnimatableValueParser.parseColor(jsonReader, effectiveAnimationComposition);
            } else if (b == 2) {
                animatableFloatValue = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
            } else if (b == 3) {
                animatableFloatValue2 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
            } else {
                jsonReader.skipValue();
            }
        }
        jsonReader.endObject();
        return new AnimatableTextProperties(color2, color3, animatableFloatValue, animatableFloatValue2);
    }
}
