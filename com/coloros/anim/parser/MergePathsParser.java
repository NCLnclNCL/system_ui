package com.coloros.anim.parser;

import android.util.JsonReader;
import com.coloros.anim.model.content.MergePaths;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class MergePathsParser {
    private MergePathsParser() {
    }

    static MergePaths parse(JsonReader jsonReader) throws IOException {
        String strNextString = null;
        boolean zNextBoolean = false;
        MergePaths.MergePathsMode mergePathsModeForId = null;
        while (jsonReader.hasNext()) {
            String strNextName = jsonReader.nextName();
            byte b = -1;
            int iHashCode = strNextName.hashCode();
            if (iHashCode != 3324) {
                if (iHashCode != 3488) {
                    if (iHashCode == 3519 && strNextName.equals("nm")) {
                        b = 0;
                    }
                } else if (strNextName.equals("mm")) {
                    b = 1;
                }
            } else if (strNextName.equals("hd")) {
                b = 2;
            }
            if (b == 0) {
                strNextString = jsonReader.nextString();
            } else if (b == 1) {
                mergePathsModeForId = MergePaths.MergePathsMode.forId(jsonReader.nextInt());
            } else if (b == 2) {
                zNextBoolean = jsonReader.nextBoolean();
            } else {
                jsonReader.skipValue();
            }
        }
        return new MergePaths(strNextString, mergePathsModeForId, zNextBoolean);
    }
}
