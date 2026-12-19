package com.color.compat.sun.nio.ch;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.sun.nio.ch.FileChannelImplWrapper;
import java.nio.MappedByteBuffer;

/* JADX INFO: loaded from: classes2.dex */
public class FileChannelImplNative {
    private static final String TAG = "FileChannelImplNative";

    private FileChannelImplNative() {
    }

    @RequiresApi(api = 29)
    public static void unmap(MappedByteBuffer mappedByteBuffer) {
        try {
            FileChannelImplWrapper.unmap(mappedByteBuffer);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
