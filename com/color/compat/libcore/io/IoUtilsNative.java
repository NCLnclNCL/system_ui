package com.color.compat.libcore.io;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.libcore.io.IoUtilsWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.io.FileDescriptor;
import java.net.Socket;
import libcore.io.IoUtils;

/* JADX INFO: loaded from: classes2.dex */
public class IoUtilsNative {
    private static final String TAG = "IoUtilsNative";

    private IoUtilsNative() {
    }

    @RequiresApi(api = 24)
    public static void closeQuietly(AutoCloseable autoCloseable) {
        try {
            if (VersionUtils.isQ()) {
                IoUtilsWrapper.closeQuietly(autoCloseable);
            } else {
                if (VersionUtils.isN()) {
                    IoUtils.closeQuietly(autoCloseable);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void closeQuietly(FileDescriptor fileDescriptor) {
        try {
            if (VersionUtils.isQ()) {
                IoUtilsWrapper.closeQuietly(fileDescriptor);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void closeQuietly(Socket socket) {
        try {
            if (VersionUtils.isQ()) {
                IoUtilsWrapper.closeQuietly(socket);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
