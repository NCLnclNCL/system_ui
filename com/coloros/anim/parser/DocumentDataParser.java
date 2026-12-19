package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.model.DocumentData;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class DocumentDataParser implements ValueParser<DocumentData> {
    public static final DocumentDataParser INSTANCE = new DocumentDataParser();

    private DocumentDataParser() {
    }

    /* JADX WARN: Can't rename method to resolve collision */
    /* JADX WARN: Code duplicated, block: B:61:0x00ce  */
    @Override // com.coloros.anim.parser.ValueParser
    public DocumentData parse(JsonReader jsonReader, float f) throws IOException {
        DocumentData.Justification justification;
        DocumentData.Justification justification2 = DocumentData.Justification.CENTER;
        jsonReader.beginObject();
        DocumentData.Justification justification3 = justification2;
        boolean zNextBoolean = true;
        String strNextString = null;
        String strNextString2 = null;
        int iNextInt = 0;
        int iJsonToColor = 0;
        int iJsonToColor2 = 0;
        double dNextDouble = 0.0d;
        double dNextDouble2 = 0.0d;
        double dNextDouble3 = 0.0d;
        double dNextDouble4 = 0.0d;
        while (jsonReader.hasNext()) {
            switch (jsonReader.nextName()) {
                case "t":
                    strNextString = jsonReader.nextString();
                    break;
                case "f":
                    strNextString2 = jsonReader.nextString();
                    break;
                case "s":
                    dNextDouble = jsonReader.nextDouble();
                    break;
                case "j":
                    int iNextInt2 = jsonReader.nextInt();
                    if (iNextInt2 > DocumentData.Justification.CENTER.ordinal() || iNextInt2 < 0) {
                        justification = DocumentData.Justification.CENTER;
                    } else {
                        justification = DocumentData.Justification.values()[iNextInt2];
                    }
                    justification3 = justification;
                    break;
                case "tr":
                    iNextInt = jsonReader.nextInt();
                    break;
                case "lh":
                    dNextDouble2 = jsonReader.nextDouble();
                    break;
                case "ls":
                    dNextDouble3 = jsonReader.nextDouble();
                    break;
                case "fc":
                    iJsonToColor = JsonUtils.jsonToColor(jsonReader);
                    break;
                case "sc":
                    iJsonToColor2 = JsonUtils.jsonToColor(jsonReader);
                    break;
                case "sw":
                    dNextDouble4 = jsonReader.nextDouble();
                    break;
                case "of":
                    zNextBoolean = jsonReader.nextBoolean();
                    break;
                default:
                    jsonReader.skipValue();
                    break;
            }
        }
        jsonReader.endObject();
        return new DocumentData(strNextString, strNextString2, dNextDouble, justification3, iNextInt, dNextDouble2, dNextDouble3, iJsonToColor, iJsonToColor2, dNextDouble4, zNextBoolean);
    }
}
