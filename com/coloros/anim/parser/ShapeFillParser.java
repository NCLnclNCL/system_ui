package com.coloros.anim.parser;

import android.graphics.Path;
import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableColorValue;
import com.coloros.anim.model.animatable.AnimatableIntegerValue;
import com.coloros.anim.model.content.ShapeFill;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class ShapeFillParser {
    private ShapeFillParser() {
    }

    static ShapeFill parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        boolean zNextBoolean = false;
        boolean zNextBoolean2 = false;
        String strNextString = null;
        AnimatableColorValue color2 = null;
        AnimatableIntegerValue integer = null;
        int iNextInt = 1;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            int iHashCode = strNextName.hashCode();
            if (iHashCode != -396065730) {
                if (iHashCode != 99) {
                    if (iHashCode != 111) {
                        if (iHashCode != 114) {
                            if (iHashCode != 3324) {
                                if (iHashCode == 3519 && strNextName.equals("nm")) {
                                    b = 0;
                                }
                            } else if (strNextName.equals("hd")) {
                                b = 5;
                            }
                        } else if (strNextName.equals("r")) {
                            b = 4;
                        }
                    } else if (strNextName.equals("o")) {
                        b = 2;
                    }
                } else if (strNextName.equals("c")) {
                    b = 1;
                }
            } else if (strNextName.equals("fillEnabled")) {
                b = 3;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
            } else if (b == 1) {
                color2 = AnimatableValueParser.parseColor(jsonReader, effectiveAnimationComposition);
            } else if (b == 2) {
                integer = AnimatableValueParser.parseInteger(jsonReader, effectiveAnimationComposition);
            } else if (b == 3) {
                zNextBoolean = jsonReader.nextBoolean();
            } else if (b == 4) {
                iNextInt = jsonReader.nextInt();
            } else if (b == 5) {
                zNextBoolean2 = jsonReader.nextBoolean();
            } else {
                jsonReader.skipValue();
            }
        }
        return new ShapeFill(strNextString, zNextBoolean, iNextInt == 1 ? Path.FillType.WINDING : Path.FillType.EVEN_ODD, color2, integer, zNextBoolean2);
    }
}
