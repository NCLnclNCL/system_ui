package com.coloros.anim.parser;

import android.graphics.Rect;
import android.util.JsonReader;
import android.util.LongSparseArray;
import androidx.collection.SparseArrayCompat;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.EffectiveImageAsset;
import com.coloros.anim.L;
import com.coloros.anim.model.Font;
import com.coloros.anim.model.FontCharacter;
import com.coloros.anim.model.Marker;
import com.coloros.anim.model.layer.Layer;
import com.coloros.anim.utils.Utils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveCompositionParser {
    private EffectiveCompositionParser() {
    }

    /* JADX WARN: Code duplicated, block: B:41:0x00e1 A[PHI: r18
  0x00e1: PHI (r18v16 float) = 
  (r18v2 float)
  (r18v3 float)
  (r18v4 float)
  (r18v5 float)
  (r18v6 float)
  (r18v7 float)
  (r18v8 float)
  (r18v9 float)
  (r18v10 float)
  (r18v11 float)
  (r18v12 float)
  (r18v17 float)
 binds: [B:39:0x00dd, B:36:0x00d1, B:33:0x00c4, B:30:0x00b8, B:27:0x00ab, B:24:0x009e, B:21:0x0091, B:18:0x0085, B:15:0x0076, B:12:0x0068, B:9:0x005a, B:7:0x004e] A[DONT_GENERATE, DONT_INLINE]] */
    public static EffectiveAnimationComposition parse(JsonReader jsonReader) throws IOException {
        float fNextDouble;
        byte b;
        float fDpScale = Utils.dpScale();
        LongSparseArray<Layer> longSparseArray = new LongSparseArray<>();
        ArrayList arrayList = new ArrayList();
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        HashMap map3 = new HashMap();
        ArrayList arrayList2 = new ArrayList();
        SparseArrayCompat<FontCharacter> sparseArrayCompat = new SparseArrayCompat<>();
        EffectiveAnimationComposition effectiveAnimationComposition = new EffectiveAnimationComposition();
        jsonReader.beginObject();
        float fNextDouble2 = 0.0f;
        float fNextDouble3 = 0.0f;
        float f = 0.0f;
        int iNextInt = 0;
        int iNextInt2 = 0;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            switch (strNextName.hashCode()) {
                case -1408207997:
                    fNextDouble = f;
                    if (!strNextName.equals("assets")) {
                        b = -1;
                    } else {
                        b = 7;
                    }
                    break;
                case -1109732030:
                    fNextDouble = f;
                    if (!strNextName.equals("layers")) {
                        b = -1;
                    } else {
                        b = 6;
                    }
                    break;
                case 104:
                    fNextDouble = f;
                    if (!strNextName.equals("h")) {
                        b = -1;
                    } else {
                        b = 1;
                    }
                    break;
                case 118:
                    fNextDouble = f;
                    if (!strNextName.equals("v")) {
                        b = -1;
                    } else {
                        b = 5;
                    }
                    break;
                case 119:
                    fNextDouble = f;
                    if (!strNextName.equals("w")) {
                        b = -1;
                    } else {
                        b = 0;
                    }
                    break;
                case 3276:
                    fNextDouble = f;
                    if (!strNextName.equals("fr")) {
                        b = -1;
                    } else {
                        b = 4;
                    }
                    break;
                case 3367:
                    fNextDouble = f;
                    if (!strNextName.equals("ip")) {
                        b = -1;
                    } else {
                        b = 2;
                    }
                    break;
                case 3553:
                    fNextDouble = f;
                    if (!strNextName.equals("op")) {
                        b = -1;
                    } else {
                        b = 3;
                    }
                    break;
                case 94623709:
                    fNextDouble = f;
                    if (!strNextName.equals("chars")) {
                        b = -1;
                    } else {
                        b = 9;
                    }
                    break;
                case 97615364:
                    fNextDouble = f;
                    if (!strNextName.equals("fonts")) {
                        b = -1;
                    } else {
                        b = 8;
                    }
                    break;
                case 839250809:
                    fNextDouble = f;
                    if (!strNextName.equals("markers")) {
                        b = -1;
                    } else {
                        b = 10;
                    }
                    break;
                default:
                    fNextDouble = f;
                    b = -1;
                    break;
            }
            switch (b) {
                case 0:
                    iNextInt = jsonReader.nextInt();
                    continue;
                    map3 = map3;
                    arrayList2 = arrayList2;
                    f = fNextDouble;
                    break;
                case 1:
                    iNextInt2 = jsonReader.nextInt();
                    continue;
                    map3 = map3;
                    arrayList2 = arrayList2;
                    f = fNextDouble;
                    break;
                case 2:
                    fNextDouble2 = (float) jsonReader.nextDouble();
                    continue;
                    map3 = map3;
                    arrayList2 = arrayList2;
                    f = fNextDouble;
                    break;
                case 3:
                    fNextDouble3 = ((float) jsonReader.nextDouble()) - 0.01f;
                    continue;
                    map3 = map3;
                    arrayList2 = arrayList2;
                    f = fNextDouble;
                    break;
                case 4:
                    fNextDouble = (float) jsonReader.nextDouble();
                    continue;
                    map3 = map3;
                    arrayList2 = arrayList2;
                    f = fNextDouble;
                    break;
                case 5:
                    String[] strArrSplit = jsonReader.nextString().split("\\.");
                    if (!Utils.isAtLeastVersion(Integer.parseInt(strArrSplit[0]), Integer.parseInt(strArrSplit[1]), Integer.parseInt(strArrSplit[2]), 4, 4, 0)) {
                        effectiveAnimationComposition.addWarning("EffectiveAnimation only supports bodymovin >= 4.4.0");
                    }
                    break;
                case 6:
                    L.debug("parseLayers start!!!");
                    parseLayers(jsonReader, effectiveAnimationComposition, arrayList, longSparseArray);
                    L.debug("parseLayers end!!!");
                    break;
                case 7:
                    L.debug("parseAssets start!!!");
                    parseAssets(jsonReader, effectiveAnimationComposition, map, map2);
                    L.debug("parseAssets end!!!");
                    break;
                case 8:
                    L.debug("parseFonts start!!!");
                    parseFonts(jsonReader, map3);
                    L.debug("parseFonts end!!!");
                    break;
                case 9:
                    L.debug("parseChars start!!!");
                    parseChars(jsonReader, effectiveAnimationComposition, sparseArrayCompat);
                    L.debug("parseChars end!!!");
                    break;
                case 10:
                    L.debug("parseMarkers start!!!");
                    parseMarkers(jsonReader, effectiveAnimationComposition, arrayList2);
                    L.debug("parseMarkers end!!!");
                    break;
                default:
                    jsonReader.skipValue();
                    continue;
                    map3 = map3;
                    arrayList2 = arrayList2;
                    f = fNextDouble;
                    break;
            }
            map3 = map3;
            arrayList2 = arrayList2;
            f = fNextDouble;
        }
        jsonReader.endObject();
        effectiveAnimationComposition.init(new Rect(0, 0, (int) (iNextInt * fDpScale), (int) (iNextInt2 * fDpScale)), fNextDouble2, fNextDouble3, f, arrayList, longSparseArray, map, map2, sparseArrayCompat, map3, arrayList2, fDpScale);
        L.debug("CompositionParser::parse end!!!");
        return effectiveAnimationComposition;
    }

    private static void parseLayers(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, List<Layer> list, LongSparseArray<Layer> longSparseArray) throws IOException {
        jsonReader.beginArray();
        int i = 0;
        while (jsonReader.hasNext()) {
            Layer layer = LayerParser.parse(jsonReader, effectiveAnimationComposition);
            if (layer.getLayerType() == Layer.LayerType.IMAGE) {
                i++;
            }
            list.add(layer);
            longSparseArray.put(layer.getId(), layer);
            if (i > 4) {
                L.warn("You have " + i + " images. EffectiveAnimation should primarily be used with shapes. If you are using Adobe Illustrator, convert the Illustrator layers to shape layers.");
            }
        }
        jsonReader.endArray();
    }

    private static void parseAssets(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, Map<String, List<Layer>> map, Map<String, EffectiveImageAsset> map2) throws IOException {
        jsonReader.beginArray();
        while (jsonReader.hasNext()) {
            ArrayList arrayList = new ArrayList();
            LongSparseArray longSparseArray = new LongSparseArray();
            jsonReader.beginObject();
            String strNextString = null;
            String strNextString2 = null;
            String strNextString3 = null;
            int iNextInt = 0;
            int iNextInt2 = 0;
            while (jsonReader.hasNext()) {
                String strNextName = jsonReader.nextName();
                byte b = -1;
                int iHashCode = strNextName.hashCode();
                if (iHashCode != -1109732030) {
                    if (iHashCode != 104) {
                        if (iHashCode != 112) {
                            if (iHashCode != 117) {
                                if (iHashCode != 119) {
                                    if (iHashCode == 3355 && strNextName.equals("id")) {
                                        b = 0;
                                    }
                                } else if (strNextName.equals("w")) {
                                    b = 2;
                                }
                            } else if (strNextName.equals("u")) {
                                b = 5;
                            }
                        } else if (strNextName.equals("p")) {
                            b = 4;
                        }
                    } else if (strNextName.equals("h")) {
                        b = 3;
                    }
                } else if (strNextName.equals("layers")) {
                    b = 1;
                }
                if (b == 0) {
                    strNextString = jsonReader.nextString();
                } else if (b == 1) {
                    jsonReader.beginArray();
                    while (jsonReader.hasNext()) {
                        Layer layer = LayerParser.parse(jsonReader, effectiveAnimationComposition);
                        longSparseArray.put(layer.getId(), layer);
                        arrayList.add(layer);
                    }
                    jsonReader.endArray();
                } else if (b == 2) {
                    iNextInt = jsonReader.nextInt();
                } else if (b == 3) {
                    iNextInt2 = jsonReader.nextInt();
                } else if (b == 4) {
                    strNextString2 = jsonReader.nextString();
                } else if (b == 5) {
                    strNextString3 = jsonReader.nextString();
                } else {
                    jsonReader.skipValue();
                }
            }
            jsonReader.endObject();
            if (strNextString2 != null) {
                EffectiveImageAsset effectiveImageAsset = new EffectiveImageAsset(iNextInt, iNextInt2, strNextString, strNextString2, strNextString3);
                map2.put(effectiveImageAsset.getId(), effectiveImageAsset);
            } else {
                map.put(strNextString, arrayList);
            }
        }
        jsonReader.endArray();
    }

    private static void parseFonts(JsonReader jsonReader, Map<String, Font> map) throws IOException {
        jsonReader.beginObject();
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            if (strNextName.hashCode() == 3322014 && strNextName.equals("list")) {
                b = 0;
            }
            if (b == 0) {
                jsonReader.beginArray();
                while (jsonReader.hasNext()) {
                    Font font = FontParser.parse(jsonReader);
                    map.put(font.getName(), font);
                }
                jsonReader.endArray();
            } else {
                jsonReader.skipValue();
            }
        }
        jsonReader.endObject();
    }

    private static void parseChars(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, SparseArrayCompat<FontCharacter> sparseArrayCompat) throws IOException {
        jsonReader.beginArray();
        while (jsonReader.hasNext()) {
            FontCharacter fontCharacter = FontCharacterParser.parse(jsonReader, effectiveAnimationComposition);
            sparseArrayCompat.put(fontCharacter.hashCode(), fontCharacter);
        }
        jsonReader.endArray();
    }

    private static void parseMarkers(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, List<Marker> list) throws IOException {
        jsonReader.beginArray();
        while (jsonReader.hasNext()) {
            String strNextString = null;
            jsonReader.beginObject();
            float fNextDouble = 0.0f;
            float fNextDouble2 = 0.0f;
            while (jsonReader.hasNext()) {
                String strNextName = jsonReader.nextName();
                byte b = -1;
                int iHashCode = strNextName.hashCode();
                if (iHashCode != 3178) {
                    if (iHashCode != 3214) {
                        if (iHashCode == 3705 && strNextName.equals("tm")) {
                            b = 1;
                        }
                    } else if (strNextName.equals("dr")) {
                        b = 2;
                    }
                } else if (strNextName.equals("cm")) {
                    b = 0;
                }
                if (b == 0) {
                    strNextString = jsonReader.nextString();
                } else if (b == 1) {
                    fNextDouble = (float) jsonReader.nextDouble();
                } else if (b == 2) {
                    fNextDouble2 = (float) jsonReader.nextDouble();
                } else {
                    jsonReader.skipValue();
                }
            }
            jsonReader.endObject();
            list.add(new Marker(strNextString, fNextDouble, fNextDouble2));
        }
        jsonReader.endArray();
    }
}
