package com.color.compat.os;

import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.HandlerThreadWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class HandlerThreadNative {
    private static final String TAG = "HandlerThreadNative";

    private HandlerThreadNative() {
    }

    @RequiresApi(api = 29)
    public static Handler getThreadHandler(HandlerThread handlerThread) {
        try {
            if (VersionUtils.isQ()) {
                return HandlerThreadWrapper.getThreadHandler(handlerThread);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
