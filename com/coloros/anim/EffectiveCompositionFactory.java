package com.coloros.anim;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.JsonReader;
import androidx.annotation.Nullable;
import androidx.annotation.RawRes;
import androidx.annotation.WorkerThread;
import com.coloros.anim.model.EffectiveCompositionCache;
import com.coloros.anim.network.NetworkFetcher;
import com.coloros.anim.parser.EffectiveCompositionParser;
import com.coloros.anim.utils.ColorLog;
import com.coloros.anim.utils.Utils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class EffectiveCompositionFactory {
    private static final Map<String, EffectiveAnimationTask<EffectiveAnimationComposition>> taskCache = new HashMap();

    private EffectiveCompositionFactory() {
    }

    public static void setMaxCacheSize(int i) {
        EffectiveCompositionCache.getInstance().resize(i);
    }

    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromUrl(final Context context, final String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromUrl url = " + str.toString());
        }
        return cache("url_" + str, new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return NetworkFetcher.fetchSync(context, str);
            }
        });
    }

    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromUrlSync(Context context, String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromUrlSync url = " + str.toString());
        }
        return NetworkFetcher.fetchSync(context, str);
    }

    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromAsset(Context context, final String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromAsset fileName = " + str.toString());
        }
        final Context applicationContext = context.getApplicationContext();
        return cache(str, new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return EffectiveCompositionFactory.fromAssetSync(applicationContext, str);
            }
        });
    }

    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromAssetSync(Context context, String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromAssetSync fileName = " + str.toString());
        }
        try {
            String str2 = "asset_" + str;
            if (str.endsWith(".zip")) {
                return fromZipStreamSync(new ZipInputStream(context.getAssets().open(str)), str2);
            }
            return fromJsonInputStreamSync(context.getAssets().open(str), str2);
        } catch (IOException e) {
            return new EffectiveAnimationResult<>((Throwable) e);
        }
    }

    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromRawRes(Context context, @RawRes final int i) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromRawRes.");
        }
        final Context applicationContext = context.getApplicationContext();
        return cache(rawResCacheKey(i), new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.3
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return EffectiveCompositionFactory.fromRawResSync(applicationContext, i);
            }
        });
    }

    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromRawResSync(Context context, @RawRes int i) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromRawResSync.");
        }
        try {
            return fromJsonInputStreamSync(context.getResources().openRawResource(i), rawResCacheKey(i));
        } catch (Resources.NotFoundException e) {
            return new EffectiveAnimationResult<>((Throwable) e);
        }
    }

    private static String rawResCacheKey(@RawRes int i) {
        return "rawRes_" + i;
    }

    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromJsonInputStream(final InputStream inputStream, @Nullable final String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromJsonInputStream cacheKey = " + str);
        }
        return cache(str, new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.4
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return EffectiveCompositionFactory.fromJsonInputStreamSync(inputStream, str);
            }
        });
    }

    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromJsonInputStreamSync(InputStream inputStream, @Nullable String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromJsonInputStreamSync cacheKey = " + str);
        }
        return fromJsonInputStreamSync(inputStream, str, true);
    }

    @WorkerThread
    private static EffectiveAnimationResult<EffectiveAnimationComposition> fromJsonInputStreamSync(InputStream inputStream, @Nullable String str, boolean z) {
        try {
            return fromJsonReaderSync(new JsonReader(new InputStreamReader(inputStream)), str);
        } finally {
            if (z) {
                Utils.closeQuietly(inputStream);
            }
        }
    }

    @Deprecated
    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromJson(final JSONObject jSONObject, @Nullable final String str) {
        return cache(str, new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.5
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return EffectiveCompositionFactory.fromJsonSync(jSONObject, str);
            }
        });
    }

    @WorkerThread
    @Deprecated
    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromJsonSync(JSONObject jSONObject, @Nullable String str) {
        return fromJsonStringSync(jSONObject.toString(), str);
    }

    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromJsonString(final String str, @Nullable final String str2) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromJsonString cacheKey = " + str2);
        }
        return cache(str2, new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.6
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return EffectiveCompositionFactory.fromJsonStringSync(str, str2);
            }
        });
    }

    @WorkerThread
    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromJsonStringSync(String str, @Nullable String str2) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromJsonStringSync cacheKey = " + str2);
        }
        return fromJsonReaderSync(new JsonReader(new StringReader(str)), str2);
    }

    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromJsonReader(final JsonReader jsonReader, @Nullable final String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromJsonReader cacheKey = " + str);
        }
        return cache(str, new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.7
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return EffectiveCompositionFactory.fromJsonReaderSync(jsonReader, str);
            }
        });
    }

    @WorkerThread
    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromJsonReaderSync(JsonReader jsonReader, @Nullable String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromJsonReaderSync cacheKey = " + str);
        }
        return fromJsonReaderSyncInternal(jsonReader, str, true);
    }

    private static EffectiveAnimationResult<EffectiveAnimationComposition> fromJsonReaderSyncInternal(JsonReader jsonReader, @Nullable String str, boolean z) {
        try {
            EffectiveAnimationComposition effectiveAnimationComposition = EffectiveCompositionParser.parse(jsonReader);
            EffectiveCompositionCache.getInstance().put(str, effectiveAnimationComposition);
            return new EffectiveAnimationResult<>(effectiveAnimationComposition);
        } catch (Exception e) {
            return new EffectiveAnimationResult<>((Throwable) e);
        } finally {
            if (z) {
                Utils.closeQuietly(jsonReader);
            }
        }
    }

    public static EffectiveAnimationTask<EffectiveAnimationComposition> fromZipStream(final ZipInputStream zipInputStream, @Nullable final String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromZipStream cacheKey = " + str);
        }
        return cache(str, new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.8
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                return EffectiveCompositionFactory.fromZipStreamSync(zipInputStream, str);
            }
        });
    }

    @WorkerThread
    public static EffectiveAnimationResult<EffectiveAnimationComposition> fromZipStreamSync(ZipInputStream zipInputStream, @Nullable String str) {
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromZipStreamSync cacheKey = " + str);
        }
        try {
            return fromZipStreamSyncInternal(zipInputStream, str);
        } finally {
            Utils.closeQuietly(zipInputStream);
        }
    }

    @WorkerThread
    private static EffectiveAnimationResult<EffectiveAnimationComposition> fromZipStreamSyncInternal(ZipInputStream zipInputStream, @Nullable String str) {
        HashMap map = new HashMap();
        if (ColorLog.DEBUG_COMPOSITION) {
            ColorLog.i("EffectiveCompositionFactory::fromZipStreamSyncInternal cacheKey = " + str);
        }
        try {
            ZipEntry nextEntry = zipInputStream.getNextEntry();
            if (ColorLog.DEBUG_COMPOSITION) {
                StringBuilder sb = new StringBuilder();
                sb.append("EffectiveCompositionFactory::fromZipStreamSyncInternal entry == null ? ");
                sb.append(nextEntry == null);
                ColorLog.i(sb.toString());
            }
            EffectiveAnimationComposition value = null;
            while (nextEntry != null) {
                if (ColorLog.DEBUG_COMPOSITION) {
                    ColorLog.i("EffectiveCompositionFactory::fromZipStreamSyncInternal entry.getName() = " + nextEntry.getName());
                }
                if (nextEntry.getName().contains("__MACOSX")) {
                    zipInputStream.closeEntry();
                } else if (nextEntry.getName().contains(".json")) {
                    value = fromJsonReaderSyncInternal(new JsonReader(new InputStreamReader(zipInputStream)), null, false).getValue();
                } else if (nextEntry.getName().contains(".png")) {
                    String[] strArrSplit = nextEntry.getName().split("/");
                    map.put(strArrSplit[strArrSplit.length - 1], BitmapFactory.decodeStream(zipInputStream));
                } else {
                    zipInputStream.closeEntry();
                }
                nextEntry = zipInputStream.getNextEntry();
            }
            if (value == null) {
                return new EffectiveAnimationResult<>((Throwable) new IllegalArgumentException("Unable to parse composition"));
            }
            for (Map.Entry entry : map.entrySet()) {
                EffectiveImageAsset effectiveImageAssetFindImageAssetForFileName = findImageAssetForFileName(value, (String) entry.getKey());
                if (effectiveImageAssetFindImageAssetForFileName != null) {
                    effectiveImageAssetFindImageAssetForFileName.setBitmap((Bitmap) entry.getValue());
                }
            }
            for (Map.Entry<String, EffectiveImageAsset> entry2 : value.getImages().entrySet()) {
                if (entry2.getValue().getBitmap() == null) {
                    return new EffectiveAnimationResult<>((Throwable) new IllegalStateException("There is no image for " + entry2.getValue().getFileName()));
                }
            }
            EffectiveCompositionCache.getInstance().put(str, value);
            return new EffectiveAnimationResult<>(value);
        } catch (IOException e) {
            return new EffectiveAnimationResult<>((Throwable) e);
        }
    }

    @Nullable
    private static EffectiveImageAsset findImageAssetForFileName(EffectiveAnimationComposition effectiveAnimationComposition, String str) {
        for (EffectiveImageAsset effectiveImageAsset : effectiveAnimationComposition.getImages().values()) {
            if (effectiveImageAsset.getFileName().equals(str)) {
                return effectiveImageAsset;
            }
        }
        return null;
    }

    private static EffectiveAnimationTask<EffectiveAnimationComposition> cache(@Nullable final String str, Callable<EffectiveAnimationResult<EffectiveAnimationComposition>> callable) {
        final EffectiveAnimationComposition effectiveAnimationComposition = str == null ? null : EffectiveCompositionCache.getInstance().get(str);
        float f = Resources.getSystem().getDisplayMetrics().density;
        if (effectiveAnimationComposition != null && effectiveAnimationComposition.getDensity() == f) {
            ColorLog.i("EffectiveCompositionFactory::cached Composition isn't null, cacheKey is " + str);
            return new EffectiveAnimationTask<>(new Callable<EffectiveAnimationResult<EffectiveAnimationComposition>>() { // from class: com.coloros.anim.EffectiveCompositionFactory.9
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // java.util.concurrent.Callable
                public EffectiveAnimationResult<EffectiveAnimationComposition> call() {
                    return new EffectiveAnimationResult<>(effectiveAnimationComposition);
                }
            }, true);
        }
        if (effectiveAnimationComposition != null && effectiveAnimationComposition.getDensity() != f) {
            Utils.updateDpScale();
            ColorLog.i("EffectiveCompositionFactory::cachedComposition density = " + effectiveAnimationComposition.getDensity() + "; curDensity = " + f);
        }
        if (str != null && taskCache.containsKey(str)) {
            return taskCache.get(str);
        }
        EffectiveAnimationTask<EffectiveAnimationComposition> effectiveAnimationTask = new EffectiveAnimationTask<>(callable);
        effectiveAnimationTask.addListener(new EffectiveAnimationListener<EffectiveAnimationComposition>() { // from class: com.coloros.anim.EffectiveCompositionFactory.10
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(EffectiveAnimationComposition effectiveAnimationComposition2) {
                if (str != null) {
                    EffectiveCompositionCache.getInstance().put(str, effectiveAnimationComposition2);
                }
                EffectiveCompositionFactory.taskCache.remove(str);
            }
        });
        effectiveAnimationTask.addFailureListener(new EffectiveAnimationListener<Throwable>() { // from class: com.coloros.anim.EffectiveCompositionFactory.11
            @Override // com.coloros.anim.EffectiveAnimationListener
            public void onResult(Throwable th) {
                EffectiveCompositionFactory.taskCache.remove(str);
            }
        });
        taskCache.put(str, effectiveAnimationTask);
        return effectiveAnimationTask;
    }
}
