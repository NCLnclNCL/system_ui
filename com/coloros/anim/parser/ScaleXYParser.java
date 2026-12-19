package com.coloros.anim.parser;

import android.util.JsonReader;
import android.util.JsonToken;
import com.coloros.anim.value.ScaleXY;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class ScaleXYParser implements ValueParser<ScaleXY> {
    public static final ScaleXYParser INSTANCE = new ScaleXYParser();

    private ScaleXYParser() {
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.coloros.anim.parser.ValueParser
    public ScaleXY parse(JsonReader jsonReader, float f) throws IOException {
        boolean z = jsonReader.peek() == JsonToken.BEGIN_ARRAY;
        if (z) {
            jsonReader.beginArray();
        }
        float fNextDouble = (float) jsonReader.nextDouble();
        float fNextDouble2 = (float) jsonReader.nextDouble();
        while (jsonReader.hasNext()) {
            jsonReader.skipValue();
        }
        if (z) {
            jsonReader.endArray();
        }
        return new ScaleXY((fNextDouble / 100.0f) * f, (fNextDouble2 / 100.0f) * f);
    }
}
