package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.FontCharacter;
import com.coloros.anim.model.content.ShapeGroup;
import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
class FontCharacterParser {
    private FontCharacterParser() {
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:26:0x0067  */
    static FontCharacter parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        byte b;
        ArrayList arrayList = new ArrayList();
        jsonReader.beginObject();
        String strNextString = null;
        String strNextString2 = null;
        double dNextDouble = 0.0d;
        double dNextDouble2 = 0.0d;
        char cCharAt = 0;
        while (jsonReader.hasNext()) {
            switch (jsonReader.nextName()) {
                case "fFamily":
                    b = 4;
                    break;
                case "w":
                    b = 2;
                    break;
                case "ch":
                    b = 0;
                    break;
                case "data":
                    b = 5;
                    break;
                case "size":
                    b = 1;
                    break;
                case "style":
                    b = 3;
                    break;
                default:
                    b = -1;
                    break;
            }
            if (b == 0) {
                cCharAt = jsonReader.nextString().charAt(0);
            } else if (b == 1) {
                dNextDouble = jsonReader.nextDouble();
            } else if (b == 2) {
                dNextDouble2 = jsonReader.nextDouble();
            } else if (b == 3) {
                strNextString = jsonReader.nextString();
            } else if (b == 4) {
                strNextString2 = jsonReader.nextString();
            } else if (b == 5) {
                jsonReader.beginObject();
                while (jsonReader.hasNext()) {
                    if ("shapes".equals(jsonReader.nextName())) {
                        jsonReader.beginArray();
                        while (jsonReader.hasNext()) {
                            arrayList.add((ShapeGroup) ContentModelParser.parse(jsonReader, effectiveAnimationComposition));
                        }
                        jsonReader.endArray();
                    } else {
                        jsonReader.skipValue();
                    }
                }
                jsonReader.endObject();
            } else {
                jsonReader.skipValue();
            }
        }
        jsonReader.endObject();
        return new FontCharacter(arrayList, cCharAt, dNextDouble, dNextDouble2, strNextString, strNextString2);
    }
}
