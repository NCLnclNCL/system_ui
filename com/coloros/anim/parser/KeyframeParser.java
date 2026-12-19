package com.coloros.anim.parser;

import android.graphics.PointF;
import android.util.JsonReader;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import androidx.annotation.Nullable;
import androidx.collection.SparseArrayCompat;
import androidx.core.view.animation.PathInterpolatorCompat;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.utils.MiscUtils;
import com.coloros.anim.utils.Utils;
import com.coloros.anim.value.Keyframe;
import java.io.IOException;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes2.dex */
class KeyframeParser {
    private static final Interpolator LINEAR_INTERPOLATOR = new LinearInterpolator();
    private static final float MAX_CP_VALUE = 100.0f;
    private static SparseArrayCompat<WeakReference<Interpolator>> pathInterpolatorCache;

    KeyframeParser() {
    }

    private static SparseArrayCompat<WeakReference<Interpolator>> pathInterpolatorCache() {
        if (pathInterpolatorCache == null) {
            pathInterpolatorCache = new SparseArrayCompat<>();
        }
        return pathInterpolatorCache;
    }

    @Nullable
    private static WeakReference<Interpolator> getInterpolator(int i) {
        WeakReference<Interpolator> weakReference;
        synchronized (KeyframeParser.class) {
            weakReference = pathInterpolatorCache().get(i);
        }
        return weakReference;
    }

    private static void putInterpolator(int i, WeakReference<Interpolator> weakReference) {
        synchronized (KeyframeParser.class) {
            pathInterpolatorCache.put(i, weakReference);
        }
    }

    static <T> Keyframe<T> parse(JsonReader jsonReader, EffectiveAnimationComposition effectiveAnimationComposition, float f, ValueParser<T> valueParser, boolean z) throws IOException {
        if (z) {
            return parseKeyframe(effectiveAnimationComposition, jsonReader, f, valueParser);
        }
        return parseStaticValue(jsonReader, f, valueParser);
    }

    private static <T> Keyframe<T> parseStaticValue(JsonReader jsonReader, float f, ValueParser<T> valueParser) throws IOException {
        return new Keyframe<>(valueParser.parse(jsonReader, f));
    }

    /* JADX WARN: Code duplicated, block: B:46:0x0097  */
    private static <T> Keyframe<T> parseKeyframe(EffectiveAnimationComposition effectiveAnimationComposition, JsonReader jsonReader, float f, ValueParser<T> valueParser) throws IOException {
        Interpolator interpolator;
        T t;
        jsonReader.beginObject();
        float fNextDouble = 0.0f;
        boolean z = false;
        PointF pointFJsonToPoint = null;
        PointF pointFJsonToPoint2 = null;
        T t2 = null;
        T t3 = null;
        PointF pointFJsonToPoint3 = null;
        PointF pointFJsonToPoint4 = null;
        while (jsonReader.hasNext()) {
            switch (jsonReader.nextName()) {
                case "t":
                    fNextDouble = (float) jsonReader.nextDouble();
                    break;
                case "s":
                    t3 = valueParser.parse(jsonReader, f);
                    break;
                case "e":
                    t2 = valueParser.parse(jsonReader, f);
                    break;
                case "o":
                    pointFJsonToPoint = JsonUtils.jsonToPoint(jsonReader, f);
                    break;
                case "i":
                    pointFJsonToPoint2 = JsonUtils.jsonToPoint(jsonReader, f);
                    break;
                case "h":
                    z = jsonReader.nextInt() == 1;
                    break;
                case "to":
                    pointFJsonToPoint3 = JsonUtils.jsonToPoint(jsonReader, f);
                    break;
                case "ti":
                    pointFJsonToPoint4 = JsonUtils.jsonToPoint(jsonReader, f);
                    break;
                default:
                    jsonReader.skipValue();
                    break;
            }
        }
        jsonReader.endObject();
        if (z) {
            interpolator = LINEAR_INTERPOLATOR;
            t = t3;
        } else if (pointFJsonToPoint != null && pointFJsonToPoint2 != null) {
            float f2 = -f;
            pointFJsonToPoint.x = MiscUtils.clamp(pointFJsonToPoint.x, f2, f);
            pointFJsonToPoint.y = MiscUtils.clamp(pointFJsonToPoint.y, -100.0f, 100.0f);
            pointFJsonToPoint2.x = MiscUtils.clamp(pointFJsonToPoint2.x, f2, f);
            pointFJsonToPoint2.y = MiscUtils.clamp(pointFJsonToPoint2.y, -100.0f, 100.0f);
            int iHashFor = Utils.hashFor(pointFJsonToPoint.x, pointFJsonToPoint.y, pointFJsonToPoint2.x, pointFJsonToPoint2.y);
            WeakReference<Interpolator> interpolator2 = getInterpolator(iHashFor);
            Interpolator interpolator3 = interpolator2 != null ? interpolator2.get() : null;
            if (interpolator2 == null || interpolator3 == null) {
                Interpolator interpolatorCreate = PathInterpolatorCompat.create(pointFJsonToPoint.x / f, pointFJsonToPoint.y / f, pointFJsonToPoint2.x / f, pointFJsonToPoint2.y / f);
                try {
                    putInterpolator(iHashFor, new WeakReference(interpolatorCreate));
                } catch (ArrayIndexOutOfBoundsException unused) {
                }
                interpolator3 = interpolatorCreate;
            }
            t = t2;
            interpolator = interpolator3;
        } else {
            interpolator = LINEAR_INTERPOLATOR;
            t = t2;
        }
        Keyframe<T> keyframe = new Keyframe<>(effectiveAnimationComposition, t3, t, interpolator, fNextDouble, null);
        keyframe.pathCp1 = pointFJsonToPoint3;
        keyframe.pathCp2 = pointFJsonToPoint4;
        return keyframe;
    }
}
