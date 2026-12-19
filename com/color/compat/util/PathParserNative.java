package com.color.compat.util;

import android.graphics.Path;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.util.PathParserWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class PathParserNative {
    private static final String TAG = "PathParserNative";

    private PathParserNative() {
    }

    @RequiresApi(api = 29)
    public static Path createPathFromPathData(String str) {
        try {
            return PathParserWrapper.createPathFromPathData(str);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
