package com.coloros.anim.parser;

import android.util.JsonReader;
import android.util.Log;
import androidx.annotation.Nullable;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.L;
import com.coloros.anim.model.content.ContentModel;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class ContentModelParser {
    private ContentModelParser() {
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0035  */
    @Nullable
    static ContentModel parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        ContentModel contentModel;
        String strNextString;
        byte b;
        jsonReader.beginObject();
        byte b2 = 2;
        int iNextInt = 2;
        while (true) {
            contentModel = null;
            if (!jsonReader.hasNext()) {
                strNextString = null;
                break;
            }
            String strNextName = jsonReader.nextName();
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 100) {
                if (iHashCode == 3717 && strNextName.equals("ty")) {
                    b = 0;
                } else {
                    b = -1;
                }
            } else if (strNextName.equals("d")) {
                b = 1;
            } else {
                b = -1;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
                break;
            }
            if (b == 1) {
                iNextInt = jsonReader.nextInt();
            } else {
                jsonReader.skipValue();
            }
        }
        if (strNextString == null) {
            return null;
        }
        switch (strNextString.hashCode()) {
            case 3239:
                b2 = !strNextString.equals("el") ? (byte) -1 : (byte) 7;
                break;
            case 3270:
                b2 = !strNextString.equals("fl") ? (byte) -1 : (byte) 3;
                break;
            case 3295:
                b2 = !strNextString.equals("gf") ? (byte) -1 : (byte) 4;
                break;
            case 3307:
                b2 = !strNextString.equals("gr") ? (byte) -1 : (byte) 0;
                break;
            case 3308:
                if (!strNextString.equals("gs")) {
                    b2 = -1;
                }
                break;
            case 3488:
                b2 = !strNextString.equals("mm") ? (byte) -1 : (byte) 11;
                break;
            case 3633:
                b2 = !strNextString.equals("rc") ? (byte) -1 : (byte) 8;
                break;
            case 3646:
                b2 = !strNextString.equals("rp") ? (byte) -1 : (byte) 12;
                break;
            case 3669:
                b2 = !strNextString.equals("sh") ? (byte) -1 : (byte) 6;
                break;
            case 3679:
                b2 = !strNextString.equals("sr") ? (byte) -1 : (byte) 10;
                break;
            case 3681:
                b2 = !strNextString.equals("st") ? (byte) -1 : (byte) 1;
                break;
            case 3705:
                b2 = !strNextString.equals("tm") ? (byte) -1 : (byte) 9;
                break;
            case 3710:
                b2 = !strNextString.equals("tr") ? (byte) -1 : (byte) 5;
                break;
            default:
                b2 = -1;
                break;
        }
        switch (b2) {
            case 0:
                L.debug("ContentModeParser::case gr: start!!!");
                contentModel = ShapeGroupParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case gr: end!!!");
                break;
            case 1:
                L.debug("ContentModeParser::case st: start!!!");
                contentModel = ShapeStrokeParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case st: end!!!");
                break;
            case 2:
                L.debug("ContentModeParser::case gs: start!!!");
                contentModel = GradientStrokeParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case gs: end!!!");
                break;
            case 3:
                L.debug("ContentModeParser::case fl: start!!!");
                contentModel = ShapeFillParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case fl: end!!!");
                break;
            case 4:
                L.debug("ContentModeParser::case gf: start!!!");
                contentModel = GradientFillParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case gf: end!!!");
                break;
            case 5:
                L.debug("ContentModeParser::case tr: start!!!");
                contentModel = AnimatableTransformParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case tr: end!!!");
                break;
            case 6:
                L.debug("ContentModeParser::case sh: start!!!");
                contentModel = ShapePathParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case sh: end!!!");
                break;
            case 7:
                L.debug("ContentModeParser::case el: start!!!");
                contentModel = CircleShapeParser.parse(jsonReader, effectiveAnimationComposition, iNextInt);
                L.debug("ContentModeParser::case el: end!!!");
                break;
            case 8:
                L.debug("ContentModeParser::case rc: start!!!");
                contentModel = RectangleShapeParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case rc: end!!!");
                break;
            case 9:
                L.debug("ContentModeParser::case tm: start!!!");
                contentModel = ShapeTrimPathParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case tm: end!!!");
                break;
            case 10:
                L.debug("ContentModeParser::case sr: start!!!");
                contentModel = PolystarShapeParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case sr: end!!!");
                break;
            case 11:
                L.debug("ContentModeParser::case mm: start!!!");
                contentModel = MergePathsParser.parse(jsonReader);
                effectiveAnimationComposition.addWarning("Animation contains merge paths. Merge paths are only supported on KitKat+ and must be manually enabled by calling enableMergePathsForKitKatAndAbove().");
                L.debug("ContentModeParser::case mm: end!!!");
                break;
            case 12:
                L.debug("ContentModeParser::case rp: start!!!");
                contentModel = RepeaterParser.parse(jsonReader, effectiveAnimationComposition);
                L.debug("ContentModeParser::case rp: end!!!");
                break;
            default:
                Log.w(L.TAG, "Unknown shape type " + strNextString);
                break;
        }
        while (jsonReader.hasNext()) {
            jsonReader.skipValue();
        }
        jsonReader.endObject();
        return contentModel;
    }
}
