package com.color.compat.os;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.TraceWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class TraceNative {
    private static final String TAG = "TraceNative";

    @RequiresApi(api = 29)
    public static long TRACE_TAG_GRAPHICS = 2;

    private TraceNative() {
    }

    @RequiresApi(api = 29)
    public static void traceBegin(long j, String str) {
        try {
            if (VersionUtils.isQ()) {
                TraceWrapper.traceBegin(j, str);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void traceEnd(long j) {
        try {
            if (VersionUtils.isQ()) {
                TraceWrapper.traceEnd(j);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void asyncTraceBegin(long j, String str, int i) {
        try {
            if (VersionUtils.isQ()) {
                TraceWrapper.asyncTraceBegin(j, str, i);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void asyncTraceEnd(long j, String str, int i) {
        try {
            if (VersionUtils.isQ()) {
                TraceWrapper.asyncTraceEnd(j, str, i);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
