package com.color.compat.hardware.camera2;

import android.hardware.camera2.CaptureRequest;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.hardware.camera2.CaptureRequestWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class CaptureRequestNative {
    private static final String TAG = "CameDeviceNative";

    private CaptureRequestNative() {
    }

    @RequiresApi(api = 29)
    public static <T> CaptureRequest.Key<T> captureRequestKey(String str, Class<T> cls, long j) {
        try {
            if (VersionUtils.isQ()) {
                return CaptureRequestWrapper.captureRequestKey(str, cls, j);
            }
            throw new UnsupportedOperationException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static <T> CaptureRequest.Key<T> captureRequestKey(String str, Class<T> cls) {
        try {
            if (VersionUtils.isQ()) {
                return CaptureRequestWrapper.captureRequestKey(str, cls);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
