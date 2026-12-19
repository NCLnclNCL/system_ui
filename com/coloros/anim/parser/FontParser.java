package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.model.Font;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class FontParser {
    private FontParser() {
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    static Font parse(JsonReader jsonReader) throws IOException {
        jsonReader.beginObject();
        String strNextString = null;
        String strNextString2 = null;
        float fNextDouble = 0.0f;
        String strNextString3 = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            switch (strNextName.hashCode()) {
                case -1866931350:
                    if (strNextName.equals("fFamily")) {
                        b = 0;
                    }
                    break;
                case -1408684838:
                    if (strNextName.equals("ascent")) {
                        b = 3;
                    }
                    break;
                case -1294566165:
                    if (strNextName.equals("fStyle")) {
                        b = 2;
                    }
                    break;
                case 96619537:
                    if (strNextName.equals("fName")) {
                        b = 1;
                    }
                    break;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
            } else if (b == 1) {
                strNextString3 = jsonReader.nextString();
            } else if (b == 2) {
                strNextString2 = jsonReader.nextString();
            } else if (b == 3) {
                fNextDouble = (float) jsonReader.nextDouble();
            } else {
                jsonReader.skipValue();
            }
        }
        jsonReader.endObject();
        return new Font(strNextString, strNextString3, strNextString2, fNextDouble);
    }
}
