package com.coloros.anim.network;

import android.content.Context;
import android.util.Pair;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;
import com.coloros.anim.EffectiveAnimationComposition;
import com.coloros.anim.EffectiveAnimationResult;
import com.coloros.anim.EffectiveCompositionFactory;
import com.coloros.anim.L;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.ZipInputStream;

/* JADX INFO: loaded from: classes2.dex */
public class NetworkFetcher {
    private final Context appContext;
    private final NetworkCache networkCache;
    private final String url;

    private NetworkFetcher(Context context, String str) {
        this.appContext = context.getApplicationContext();
        this.url = str;
        this.networkCache = new NetworkCache(this.appContext, str);
    }

    public static EffectiveAnimationResult<EffectiveAnimationComposition> fetchSync(Context context, String str) {
        return new NetworkFetcher(context, str).fetchSync();
    }

    @WorkerThread
    public EffectiveAnimationResult<EffectiveAnimationComposition> fetchSync() {
        EffectiveAnimationComposition effectiveAnimationCompositionFetchFromCache = fetchFromCache();
        if (effectiveAnimationCompositionFetchFromCache != null) {
            return new EffectiveAnimationResult<>(effectiveAnimationCompositionFetchFromCache);
        }
        L.debug("Animation for " + this.url + " not found in cache. Fetching from network.");
        return fetchFromNetwork();
    }

    @Nullable
    @WorkerThread
    private EffectiveAnimationComposition fetchFromCache() {
        EffectiveAnimationResult<EffectiveAnimationComposition> effectiveAnimationResultFromJsonInputStreamSync;
        Pair<FileExtension, InputStream> pairFetch = this.networkCache.fetch();
        if (pairFetch == null) {
            return null;
        }
        FileExtension fileExtension = (FileExtension) pairFetch.first;
        InputStream inputStream = (InputStream) pairFetch.second;
        if (fileExtension == FileExtension.ZIP) {
            effectiveAnimationResultFromJsonInputStreamSync = EffectiveCompositionFactory.fromZipStreamSync(new ZipInputStream(inputStream), this.url);
        } else {
            effectiveAnimationResultFromJsonInputStreamSync = EffectiveCompositionFactory.fromJsonInputStreamSync(inputStream, this.url);
        }
        if (effectiveAnimationResultFromJsonInputStreamSync.getValue() != null) {
            return effectiveAnimationResultFromJsonInputStreamSync.getValue();
        }
        return null;
    }

    @WorkerThread
    private EffectiveAnimationResult<EffectiveAnimationComposition> fetchFromNetwork() {
        try {
            return fetchFromNetworkInternal();
        } catch (IOException e) {
            return new EffectiveAnimationResult<>((Throwable) e);
        }
    }

    @WorkerThread
    private EffectiveAnimationResult fetchFromNetworkInternal() throws IOException {
        FileExtension fileExtension;
        EffectiveAnimationResult<EffectiveAnimationComposition> effectiveAnimationResultFromZipStreamSync;
        L.debug("Fetching " + this.url);
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(this.url).openConnection();
        httpURLConnection.setRequestMethod("GET");
        httpURLConnection.connect();
        if (httpURLConnection.getErrorStream() != null || httpURLConnection.getResponseCode() != 200) {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getErrorStream()));
            StringBuilder sb = new StringBuilder();
            while (true) {
                String line = bufferedReader.readLine();
                if (line != null) {
                    sb.append(line);
                    sb.append('\n');
                } else {
                    return new EffectiveAnimationResult((Throwable) new IllegalArgumentException("Unable to fetch " + this.url + ". Failed with " + httpURLConnection.getResponseCode() + "\n" + ((Object) sb)));
                }
            }
        } else {
            String contentType = httpURLConnection.getContentType();
            byte b = -1;
            int iHashCode = contentType.hashCode();
            if (iHashCode != -1248325150) {
                if (iHashCode == -43840953 && contentType.equals("application/json")) {
                    b = 1;
                }
            } else if (contentType.equals("application/zip")) {
                b = 0;
            }
            if (b == 0) {
                L.debug("Handling zip response.");
                fileExtension = FileExtension.ZIP;
                effectiveAnimationResultFromZipStreamSync = EffectiveCompositionFactory.fromZipStreamSync(new ZipInputStream(new FileInputStream(this.networkCache.writeTempCacheFile(httpURLConnection.getInputStream(), fileExtension))), this.url);
            } else {
                L.debug("Received json response.");
                fileExtension = FileExtension.JSON;
                effectiveAnimationResultFromZipStreamSync = EffectiveCompositionFactory.fromJsonInputStreamSync(new FileInputStream(new File(this.networkCache.writeTempCacheFile(httpURLConnection.getInputStream(), fileExtension).getAbsolutePath())), this.url);
            }
            if (effectiveAnimationResultFromZipStreamSync.getValue() != null) {
                this.networkCache.renameTempFile(fileExtension);
            }
            StringBuilder sb2 = new StringBuilder();
            sb2.append("Completed fetch from network. Success: ");
            sb2.append(effectiveAnimationResultFromZipStreamSync.getValue() != null);
            L.debug(sb2.toString());
            return effectiveAnimationResultFromZipStreamSync;
        }
    }
}
