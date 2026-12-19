package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableColorValue;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableIntegerValue;
import com.coloros.anim.model.content.ShapeStroke;
import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
class ShapeStrokeParser {
    private ShapeStrokeParser() {
    }

    /* JADX WARN: Code duplicated, block: B:51:0x00a0  */
    /* JADX WARN: Code duplicated, block: B:71:0x00e9  */
    /* JADX WARN: Code duplicated, block: B:95:0x0136  */
    static ShapeStroke parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        byte b;
        byte b2;
        ArrayList arrayList = new ArrayList();
        float fNextDouble = 0.0f;
        String strNextString = null;
        AnimatableFloatValue animatableFloatValue = null;
        AnimatableColorValue color2 = null;
        AnimatableIntegerValue integer = null;
        AnimatableFloatValue animatableFloatValue2 = null;
        ShapeStroke.LineCapType lineCapType = null;
        ShapeStroke.LineJoinType lineJoinType = null;
        boolean zNextBoolean = false;
        while (jsonReader.hasNext()) {
            switch (jsonReader.nextName()) {
                case "nm":
                    strNextString = jsonReader.nextString();
                    break;
                case "c":
                    color2 = AnimatableValueParser.parseColor(jsonReader, effectiveAnimationComposition);
                    break;
                case "w":
                    animatableFloatValue2 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
                    break;
                case "o":
                    integer = AnimatableValueParser.parseInteger(jsonReader, effectiveAnimationComposition);
                    break;
                case "lc":
                    lineCapType = ShapeStroke.LineCapType.values()[jsonReader.nextInt() - 1];
                    break;
                case "lj":
                    lineJoinType = ShapeStroke.LineJoinType.values()[jsonReader.nextInt() - 1];
                    break;
                case "ml":
                    fNextDouble = (float) jsonReader.nextDouble();
                    break;
                case "hd":
                    zNextBoolean = jsonReader.nextBoolean();
                    break;
                case "d":
                    jsonReader.beginArray();
                    while (jsonReader.hasNext()) {
                        jsonReader.beginObject();
                        String strNextString2 = null;
                        AnimatableFloatValue animatableFloatValue3 = null;
                        while (jsonReader.hasNext()) {
                            String strNextName = jsonReader.nextName();
                            int iHashCode = strNextName.hashCode();
                            AnimatableFloatValue animatableFloatValue4 = animatableFloatValue;
                            if (iHashCode != 110) {
                                if (iHashCode == 118 && strNextName.equals("v")) {
                                    b2 = 1;
                                } else {
                                    b2 = -1;
                                }
                            } else if (strNextName.equals("n")) {
                                b2 = 0;
                            } else {
                                b2 = -1;
                            }
                            if (b2 == 0) {
                                strNextString2 = jsonReader.nextString();
                            } else if (b2 == 1) {
                                animatableFloatValue3 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
                            } else {
                                jsonReader.skipValue();
                            }
                            animatableFloatValue = animatableFloatValue4;
                        }
                        AnimatableFloatValue animatableFloatValue5 = animatableFloatValue;
                        jsonReader.endObject();
                        int iHashCode2 = strNextString2.hashCode();
                        if (iHashCode2 != 100) {
                            if (iHashCode2 != 103) {
                                if (iHashCode2 == 111 && strNextString2.equals("o")) {
                                    b = 0;
                                } else {
                                    b = -1;
                                }
                            } else if (strNextString2.equals("g")) {
                                b = 2;
                            } else {
                                b = -1;
                            }
                        } else if (strNextString2.equals("d")) {
                            b = 1;
                        } else {
                            b = -1;
                        }
                        if (b == 0) {
                            animatableFloatValue5 = animatableFloatValue3;
                        } else if (b == 1 || b == 2) {
                            effectiveAnimationComposition.setHasDashPattern(true);
                            arrayList.add(animatableFloatValue3);
                        }
                        animatableFloatValue = animatableFloatValue5;
                    }
                    AnimatableFloatValue animatableFloatValue6 = animatableFloatValue;
                    jsonReader.endArray();
                    if (arrayList.size() == 1) {
                        arrayList.add(arrayList.get(0));
                    }
                    animatableFloatValue = animatableFloatValue6;
                    break;
                default:
                    jsonReader.skipValue();
                    break;
            }
        }
        return new ShapeStroke(strNextString, animatableFloatValue, arrayList, color2, integer, animatableFloatValue2, lineCapType, lineJoinType, fNextDouble, zNextBoolean);
    }
}
