package com.coloros.anim.parser;

import android.util.JsonReader;
import android.util.JsonToken;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.animation.keyframe.PathKeyframe;
import com.coloros.anim.utils.Utils;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
class PathKeyframeParser {
    private PathKeyframeParser() {
    }

    static PathKeyframe parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition) throws IOException {
        return new PathKeyframe(effectiveAnimationComposition, KeyframeParser.parse(jsonReader, effectiveAnimationComposition, Utils.dpScale(), PathParser.INSTANCE, jsonReader.peek() == JsonToken.BEGIN_OBJECT));
    }
}
