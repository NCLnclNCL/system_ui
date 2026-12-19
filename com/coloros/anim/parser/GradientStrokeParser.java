package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableGradientColorValue;
import com.coloros.anim.model.animatable.AnimatableIntegerValue;
import com.coloros.anim.model.animatable.AnimatablePointValue;
import com.coloros.anim.model.content.GradientStroke;
import com.coloros.anim.model.content.GradientType;
import com.coloros.anim.model.content.ShapeStroke;
import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
class GradientStrokeParser {
    private GradientStrokeParser() {
    }

    /* JADX WARN: Code duplicated, block: B:140:0x0263  */
    /* JADX WARN: Code duplicated, block: B:66:0x00df  */
    /* JADX WARN: Code duplicated, block: B:89:0x0136  */
    static GradientStroke parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        ShapeStroke.LineCapType lineCapType;
        byte b;
        byte b2;
        ArrayList arrayList = new ArrayList();
        float fNextDouble = 0.0f;
        String strNextString = null;
        GradientType gradientType = null;
        AnimatableGradientColorValue gradientColor = null;
        AnimatableIntegerValue integer = null;
        AnimatablePointValue point = null;
        AnimatablePointValue point2 = null;
        AnimatableFloatValue animatableFloatValue = null;
        ShapeStroke.LineCapType lineCapType2 = null;
        ShapeStroke.LineJoinType lineJoinType = null;
        AnimatableFloatValue animatableFloatValue2 = null;
        boolean zNextBoolean = false;
        while (jsonReader.hasNext()) {
            boolean z = zNextBoolean;
            AnimatableFloatValue animatableFloatValue3 = animatableFloatValue2;
            float f = fNextDouble;
            ShapeStroke.LineJoinType lineJoinType2 = lineJoinType;
            switch (jsonReader.nextName()) {
                case "nm":
                    animatableFloatValue = animatableFloatValue;
                    strNextString = jsonReader.nextString();
                    zNextBoolean = z;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "g":
                    animatableFloatValue = animatableFloatValue;
                    lineCapType = lineCapType2;
                    jsonReader.beginObject();
                    int iNextInt = -1;
                    while (jsonReader.hasNext()) {
                        String strNextName = jsonReader.nextName();
                        int iHashCode = strNextName.hashCode();
                        if (iHashCode != 107) {
                            if (iHashCode == 112 && strNextName.equals("p")) {
                                b = 0;
                            } else {
                                b = -1;
                            }
                        } else if (strNextName.equals("k")) {
                            b = 1;
                        } else {
                            b = -1;
                        }
                        if (b == 0) {
                            iNextInt = jsonReader.nextInt();
                        } else if (b == 1) {
                            gradientColor = AnimatableValueParser.parseGradientColor(jsonReader, effectiveAnimationComposition, iNextInt);
                        } else {
                            jsonReader.skipValue();
                        }
                    }
                    jsonReader.endObject();
                    zNextBoolean = z;
                    lineCapType2 = lineCapType;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "o":
                    integer = AnimatableValueParser.parseInteger(jsonReader, effectiveAnimationComposition);
                    zNextBoolean = z;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "t":
                    animatableFloatValue = animatableFloatValue;
                    lineCapType = lineCapType2;
                    gradientType = jsonReader.nextInt() == 1 ? GradientType.LINEAR : GradientType.RADIAL;
                    zNextBoolean = z;
                    lineCapType2 = lineCapType;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "s":
                    point = AnimatableValueParser.parsePoint(jsonReader, effectiveAnimationComposition);
                    zNextBoolean = z;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "e":
                    point2 = AnimatableValueParser.parsePoint(jsonReader, effectiveAnimationComposition);
                    zNextBoolean = z;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "w":
                    animatableFloatValue = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
                    zNextBoolean = z;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "lc":
                    lineCapType2 = ShapeStroke.LineCapType.values()[jsonReader.nextInt() - 1];
                    zNextBoolean = z;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "lj":
                    animatableFloatValue = animatableFloatValue;
                    lineJoinType = ShapeStroke.LineJoinType.values()[jsonReader.nextInt() - 1];
                    zNextBoolean = z;
                    lineCapType2 = lineCapType2;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    break;
                case "ml":
                    animatableFloatValue = animatableFloatValue;
                    fNextDouble = (float) jsonReader.nextDouble();
                    zNextBoolean = z;
                    lineCapType2 = lineCapType2;
                    animatableFloatValue2 = animatableFloatValue3;
                    lineJoinType = lineJoinType2;
                    break;
                case "hd":
                    animatableFloatValue = animatableFloatValue;
                    zNextBoolean = jsonReader.nextBoolean();
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                case "d":
                    jsonReader.beginArray();
                    while (jsonReader.hasNext()) {
                        jsonReader.beginObject();
                        String strNextString2 = null;
                        AnimatableFloatValue animatableFloatValue4 = null;
                        while (jsonReader.hasNext()) {
                            String strNextName2 = jsonReader.nextName();
                            ShapeStroke.LineCapType lineCapType3 = lineCapType2;
                            int iHashCode2 = strNextName2.hashCode();
                            AnimatableFloatValue animatableFloatValue5 = animatableFloatValue;
                            if (iHashCode2 != 110) {
                                if (iHashCode2 == 118 && strNextName2.equals("v")) {
                                    b2 = 1;
                                } else {
                                    b2 = -1;
                                }
                            } else if (strNextName2.equals("n")) {
                                b2 = 0;
                            } else {
                                b2 = -1;
                            }
                            if (b2 == 0) {
                                strNextString2 = jsonReader.nextString();
                            } else if (b2 == 1) {
                                animatableFloatValue4 = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition);
                            } else {
                                jsonReader.skipValue();
                            }
                            lineCapType2 = lineCapType3;
                            animatableFloatValue = animatableFloatValue5;
                        }
                        AnimatableFloatValue animatableFloatValue6 = animatableFloatValue;
                        ShapeStroke.LineCapType lineCapType4 = lineCapType2;
                        jsonReader.endObject();
                        if (strNextString2.equals("o")) {
                            animatableFloatValue3 = animatableFloatValue4;
                        } else {
                            if (strNextString2.equals("d") || strNextString2.equals("g")) {
                                effectiveAnimationComposition.setHasDashPattern(true);
                                arrayList.add(animatableFloatValue4);
                            }
                            lineCapType2 = lineCapType4;
                            animatableFloatValue = animatableFloatValue6;
                        }
                        lineCapType2 = lineCapType4;
                        animatableFloatValue = animatableFloatValue6;
                    }
                    animatableFloatValue = animatableFloatValue;
                    lineCapType = lineCapType2;
                    jsonReader.endArray();
                    if (arrayList.size() == 1) {
                        arrayList.add(arrayList.get(0));
                    }
                    zNextBoolean = z;
                    lineCapType2 = lineCapType;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
                default:
                    animatableFloatValue = animatableFloatValue;
                    jsonReader.skipValue();
                    zNextBoolean = z;
                    animatableFloatValue2 = animatableFloatValue3;
                    fNextDouble = f;
                    lineJoinType = lineJoinType2;
                    break;
            }
            animatableFloatValue = animatableFloatValue;
        }
        return new GradientStroke(strNextString, gradientType, gradientColor, integer, point, point2, animatableFloatValue, lineCapType2, lineJoinType, fNextDouble, arrayList, animatableFloatValue2, zNextBoolean);
    }
}
