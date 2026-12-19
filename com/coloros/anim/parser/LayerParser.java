package com.coloros.anim.parser;

import android.graphics.Color;
import android.graphics.Rect;
import android.util.JsonReader;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.L;
import com.coloros.anim.model.animatable.AnimatableFloatValue;
import com.coloros.anim.model.animatable.AnimatableTextFrame;
import com.coloros.anim.model.animatable.AnimatableTextProperties;
import com.coloros.anim.model.animatable.AnimatableTransform;
import com.coloros.anim.model.content.ContentModel;
import com.coloros.anim.model.layer.Layer;
import com.coloros.anim.utils.Utils;
import com.coloros.anim.value.Keyframe;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

/* JADX INFO: loaded from: classes2.dex */
public class LayerParser {
    private LayerParser() {
    }

    public static Layer parse(EffectiveAnimationComposition effectiveAnimationComposition) {
        Rect bounds = effectiveAnimationComposition.getBounds();
        return new Layer(Collections.emptyList(), effectiveAnimationComposition, "__container", -1L, Layer.LayerType.PRE_COMP, -1L, null, Collections.emptyList(), new AnimatableTransform(), 0, 0, 0, 0.0f, 0.0f, bounds.width(), bounds.height(), null, null, Collections.emptyList(), Layer.MatteType.NONE, null, false);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:123:0x0275  */
    /* JADX WARN: Code duplicated, block: B:77:0x016f  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v10 */
    /* JADX WARN: Type inference failed for: r2v12 */
    /* JADX WARN: Type inference failed for: r2v14 */
    /* JADX WARN: Type inference failed for: r2v16 */
    /* JADX WARN: Type inference failed for: r2v18 */
    /* JADX WARN: Type inference failed for: r2v20 */
    /* JADX WARN: Type inference failed for: r2v22 */
    /* JADX WARN: Type inference failed for: r2v24 */
    /* JADX WARN: Type inference failed for: r2v26 */
    /* JADX WARN: Type inference failed for: r2v28 */
    /* JADX WARN: Type inference failed for: r2v30 */
    /* JADX WARN: Type inference failed for: r2v32 */
    /* JADX WARN: Type inference failed for: r2v34 */
    /* JADX WARN: Type inference failed for: r2v36 */
    /* JADX WARN: Type inference failed for: r2v38 */
    /* JADX WARN: Type inference failed for: r2v40 */
    /* JADX WARN: Type inference failed for: r2v42 */
    /* JADX WARN: Type inference failed for: r2v44 */
    /* JADX WARN: Type inference failed for: r2v46 */
    /* JADX WARN: Type inference failed for: r2v48 */
    /* JADX WARN: Type inference failed for: r2v50 */
    /* JADX WARN: Type inference failed for: r2v52 */
    /* JADX WARN: Type inference failed for: r2v53 */
    /* JADX WARN: Type inference failed for: r2v79 */
    /* JADX WARN: Type inference failed for: r2v8 */
    public static Layer parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        ArrayList arrayList;
        ?? r2;
        byte b;
        Layer.MatteType matteType = Layer.MatteType.NONE;
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        jsonReader.beginObject();
        Float fValueOf = Float.valueOf(1.0f);
        Float fValueOf2 = Float.valueOf(0.0f);
        boolean z = false;
        Layer.MatteType matteType2 = matteType;
        float fNextDouble = 1.0f;
        Layer.LayerType layerType = null;
        String strNextString = null;
        AnimatableTransform animatableTransform = null;
        AnimatableTextFrame documentData = null;
        AnimatableTextProperties animatableTextProperties = null;
        AnimatableFloatValue animatableFloatValue = null;
        int iNextInt = 0;
        int iNextInt2 = 0;
        int color2 = 0;
        int iNextInt3 = 0;
        int iNextInt4 = 0;
        boolean zNextBoolean = false;
        long jNextInt = 0;
        float fNextDouble2 = 0.0f;
        float fNextDouble3 = 0.0f;
        float fNextDouble4 = 0.0f;
        long jNextInt2 = -1;
        String strNextString2 = null;
        String strNextString3 = "UNSET";
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            switch (strNextName.hashCode()) {
                case -995424086:
                    if (!strNextName.equals("parent")) {
                        r2 = -1;
                    } else {
                        r2 = 4;
                    }
                    break;
                case -903568142:
                    if (!strNextName.equals("shapes")) {
                        r2 = -1;
                    } else {
                        r2 = 11;
                    }
                    break;
                case 104:
                    if (!strNextName.equals("h")) {
                        r2 = -1;
                    } else {
                        r2 = 17;
                    }
                    break;
                case 116:
                    if (!strNextName.equals("t")) {
                        r2 = -1;
                    } else {
                        r2 = 12;
                    }
                    break;
                case 119:
                    if (!strNextName.equals("w")) {
                        r2 = -1;
                    } else {
                        r2 = 16;
                    }
                    break;
                case 3177:
                    if (!strNextName.equals("cl")) {
                        r2 = -1;
                    } else {
                        r2 = 21;
                    }
                    break;
                case 3233:
                    if (!strNextName.equals("ef")) {
                        r2 = -1;
                    } else {
                        r2 = 13;
                    }
                    break;
                case 3324:
                    if (!strNextName.equals("hd")) {
                        r2 = -1;
                    } else {
                        r2 = 22;
                    }
                    break;
                case 3367:
                    if (!strNextName.equals("ip")) {
                        r2 = -1;
                    } else {
                        r2 = 18;
                    }
                    break;
                case 3432:
                    if (!strNextName.equals("ks")) {
                        r2 = -1;
                    } else {
                        r2 = 8;
                    }
                    break;
                case 3519:
                    if (!strNextName.equals("nm")) {
                        r2 = -1;
                    } else {
                        r2 = z;
                    }
                    break;
                case 3553:
                    if (!strNextName.equals("op")) {
                        r2 = -1;
                    } else {
                        r2 = 19;
                    }
                    break;
                case 3664:
                    if (!strNextName.equals("sc")) {
                        r2 = -1;
                    } else {
                        r2 = 7;
                    }
                    break;
                case 3669:
                    if (!strNextName.equals("sh")) {
                        r2 = -1;
                    } else {
                        r2 = 6;
                    }
                    break;
                case 3679:
                    if (!strNextName.equals("sr")) {
                        r2 = -1;
                    } else {
                        r2 = 14;
                    }
                    break;
                case 3681:
                    if (!strNextName.equals("st")) {
                        r2 = -1;
                    } else {
                        r2 = 15;
                    }
                    break;
                case 3684:
                    if (!strNextName.equals("sw")) {
                        r2 = -1;
                    } else {
                        r2 = 5;
                    }
                    break;
                case 3705:
                    if (!strNextName.equals("tm")) {
                        r2 = -1;
                    } else {
                        r2 = 20;
                    }
                    break;
                case 3712:
                    if (!strNextName.equals("tt")) {
                        r2 = -1;
                    } else {
                        r2 = 9;
                    }
                    break;
                case 3717:
                    if (!strNextName.equals("ty")) {
                        r2 = -1;
                    } else {
                        r2 = 3;
                    }
                    break;
                case 104415:
                    if (!strNextName.equals("ind")) {
                        r2 = -1;
                    } else {
                        r2 = 1;
                    }
                    break;
                case 108390670:
                    if (!strNextName.equals("refId")) {
                        r2 = -1;
                    } else {
                        r2 = 2;
                    }
                    break;
                case 1441620890:
                    if (!strNextName.equals("masksProperties")) {
                        r2 = -1;
                    } else {
                        r2 = 10;
                    }
                    break;
                default:
                    r2 = -1;
                    break;
            }
            switch (r2) {
                case 0:
                    strNextString3 = jsonReader.nextString();
                    continue;
                    z = false;
                    break;
                case 1:
                    jNextInt = jsonReader.nextInt();
                    continue;
                    z = false;
                    break;
                case 2:
                    strNextString = jsonReader.nextString();
                    continue;
                    z = false;
                    break;
                case 3:
                    int iNextInt5 = jsonReader.nextInt();
                    if (iNextInt5 < Layer.LayerType.UNKNOWN.ordinal()) {
                        layerType = Layer.LayerType.values()[iNextInt5];
                        continue;
                    } else {
                        layerType = Layer.LayerType.UNKNOWN;
                    }
                    z = false;
                    break;
                case 4:
                    jNextInt2 = jsonReader.nextInt();
                    continue;
                    z = false;
                    break;
                case 5:
                    iNextInt = (int) (jsonReader.nextInt() * Utils.dpScale());
                    continue;
                    z = false;
                    break;
                case 6:
                    iNextInt2 = (int) (jsonReader.nextInt() * Utils.dpScale());
                    continue;
                    z = false;
                    break;
                case 7:
                    color2 = Color.parseColor(jsonReader.nextString());
                    continue;
                    z = false;
                    break;
                case 8:
                    L.debug("LayerParser::case ks: start!!!");
                    animatableTransform = AnimatableTransformParser.parse(jsonReader, effectiveAnimationComposition);
                    L.debug("LayerParser::case ks: end!!!");
                    continue;
                    z = false;
                    break;
                case 9:
                    matteType2 = Layer.MatteType.values()[jsonReader.nextInt()];
                    effectiveAnimationComposition.incrementMatteOrMaskCount(1);
                    continue;
                    z = false;
                    break;
                case 10:
                    L.debug("LayerParser::case masksProperties: start!!!");
                    jsonReader.beginArray();
                    while (jsonReader.hasNext()) {
                        arrayList2.add(MaskParser.parse(jsonReader, effectiveAnimationComposition));
                    }
                    effectiveAnimationComposition.incrementMatteOrMaskCount(arrayList2.size());
                    jsonReader.endArray();
                    L.debug("LayerParser::case masksProperties: end!!!");
                    continue;
                    z = false;
                    break;
                case 11:
                    L.debug("LayerParser::case shapes: start!!!");
                    jsonReader.beginArray();
                    while (jsonReader.hasNext()) {
                        ContentModel contentModel = ContentModelParser.parse(jsonReader, effectiveAnimationComposition);
                        if (contentModel != null) {
                            arrayList3.add(contentModel);
                        }
                    }
                    jsonReader.endArray();
                    L.debug("LayerParser::case shapes: end!!!");
                    continue;
                    z = false;
                    break;
                case 12:
                    L.debug("LayerParser::case t: start!!!");
                    jsonReader.beginObject();
                    while (jsonReader.hasNext()) {
                        String strNextName2 = jsonReader.nextName();
                        int iHashCode = strNextName2.hashCode();
                        if (iHashCode != 97) {
                            if (iHashCode == 100 && strNextName2.equals("d")) {
                                b = 0;
                            } else {
                                b = -1;
                            }
                        } else if (strNextName2.equals("a")) {
                            b = 1;
                        } else {
                            b = -1;
                        }
                        if (b == 0) {
                            documentData = AnimatableValueParser.parseDocumentData(jsonReader, effectiveAnimationComposition);
                        } else if (b == 1) {
                            jsonReader.beginArray();
                            if (jsonReader.hasNext()) {
                                animatableTextProperties = AnimatableTextPropertiesParser.parse(jsonReader, effectiveAnimationComposition);
                            }
                            while (jsonReader.hasNext()) {
                                jsonReader.skipValue();
                            }
                            jsonReader.endArray();
                        } else {
                            jsonReader.skipValue();
                        }
                    }
                    jsonReader.endObject();
                    L.debug("LayerParser::case t: end!!!");
                    continue;
                    z = false;
                    break;
                case 13:
                    L.debug("LayerParser::case ef: start!!!");
                    jsonReader.beginArray();
                    ArrayList arrayList4 = new ArrayList();
                    while (jsonReader.hasNext()) {
                        jsonReader.beginObject();
                        while (jsonReader.hasNext()) {
                            String strNextName3 = jsonReader.nextName();
                            if (((strNextName3.hashCode() == 3519 && strNextName3.equals("nm")) ? (byte) 0 : (byte) -1) == 0) {
                                arrayList4.add(jsonReader.nextString());
                            } else {
                                jsonReader.skipValue();
                            }
                        }
                        jsonReader.endObject();
                    }
                    jsonReader.endArray();
                    effectiveAnimationComposition.addWarning("EffectiveAnimation doesn't support layer effects. If you are using them for  fills, strokes, trim paths etc. then try adding them directly as contents  in your shape. Found: " + arrayList4);
                    L.debug("LayerParser::case ef: end!!!");
                    continue;
                    z = false;
                    break;
                case 14:
                    fNextDouble = (float) jsonReader.nextDouble();
                    continue;
                    z = false;
                    break;
                case 15:
                    fNextDouble4 = (float) jsonReader.nextDouble();
                    continue;
                    z = false;
                    break;
                case 16:
                    iNextInt3 = (int) (jsonReader.nextInt() * Utils.dpScale());
                    continue;
                    z = false;
                    break;
                case 17:
                    iNextInt4 = (int) (jsonReader.nextInt() * Utils.dpScale());
                    continue;
                    z = false;
                    break;
                case 18:
                    fNextDouble2 = (float) jsonReader.nextDouble();
                    continue;
                    z = false;
                    break;
                case 19:
                    fNextDouble3 = (float) jsonReader.nextDouble();
                    continue;
                    z = false;
                    break;
                case 20:
                    animatableFloatValue = AnimatableValueParser.parseFloat(jsonReader, effectiveAnimationComposition, z);
                    continue;
                    z = false;
                    break;
                case 21:
                    strNextString2 = jsonReader.nextString();
                    break;
                case 22:
                    zNextBoolean = jsonReader.nextBoolean();
                    break;
                default:
                    jsonReader.skipValue();
                    continue;
                    z = false;
                    break;
            }
            z = false;
        }
        jsonReader.endObject();
        float f = fNextDouble2 / fNextDouble;
        float endFrame = fNextDouble3 / fNextDouble;
        ArrayList arrayList5 = new ArrayList();
        if (f > 0.0f) {
            arrayList = arrayList5;
            arrayList.add(new Keyframe(effectiveAnimationComposition, fValueOf2, fValueOf2, null, 0.0f, Float.valueOf(f)));
        } else {
            arrayList = arrayList5;
        }
        if (endFrame <= 0.0f) {
            endFrame = effectiveAnimationComposition.getEndFrame();
        }
        arrayList.add(new Keyframe(effectiveAnimationComposition, fValueOf, fValueOf, null, f, Float.valueOf(endFrame)));
        arrayList.add(new Keyframe(effectiveAnimationComposition, fValueOf2, fValueOf2, null, endFrame, Float.valueOf(Float.MAX_VALUE)));
        if (strNextString3.endsWith(".ai") || "ai".equals(strNextString2)) {
            effectiveAnimationComposition.addWarning("Convert your Illustrator layers to shape layers.");
        }
        return new Layer(arrayList3, effectiveAnimationComposition, strNextString3, jNextInt, layerType, jNextInt2, strNextString, arrayList2, animatableTransform, iNextInt, iNextInt2, color2, fNextDouble, fNextDouble4, iNextInt3, iNextInt4, documentData, animatableTextProperties, arrayList, matteType2, animatableFloatValue, zNextBoolean);
    }
}
