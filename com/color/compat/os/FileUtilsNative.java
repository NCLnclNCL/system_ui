package com.color.compat.os;

import android.os.FileUtils;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.FileUtilsWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.io.File;
import java.io.FileDescriptor;

/* JADX INFO: loaded from: classes2.dex */
public class FileUtilsNative {
    private static final String TAG = "FileUtilsNative";

    private FileUtilsNative() {
    }

    @RequiresApi(api = 28)
    public static void copyFileOrThrow(File file, File file2) {
        try {
            if (VersionUtils.isQ()) {
                FileUtilsWrapper.copyFileOrThrow(file, file2);
            } else {
                if (VersionUtils.isP()) {
                    FileUtils.copyFileOrThrow(file, file2);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 28)
    public static boolean copyFile(File file, File file2) {
        try {
            if (VersionUtils.isQ()) {
                return FileUtilsWrapper.copyFile(file, file2);
            }
            if (VersionUtils.isP()) {
                return FileUtils.copyFile(file, file2);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 21)
    public static int setPermissions(File file, int i, int i2, int i3) {
        try {
            if (VersionUtils.isQ()) {
                return FileUtilsWrapper.setPermissions(file, i, i2, i3);
            }
            if (VersionUtils.isL()) {
                return FileUtils.setPermissions(file, i, i2, i3);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 21)
    public static int setPermissions(String str, int i, int i2, int i3) {
        try {
            if (VersionUtils.isQ()) {
                return FileUtilsWrapper.setPermissions(str, i, i2, i3);
            }
            if (VersionUtils.isL()) {
                return FileUtils.setPermissions(str, i, i2, i3);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 21)
    public static int setPermissions(FileDescriptor fileDescriptor, int i, int i2, int i3) {
        try {
            if (VersionUtils.isQ()) {
                return FileUtilsWrapper.setPermissions(fileDescriptor, i, i2, i3);
            }
            if (VersionUtils.isL()) {
                return FileUtils.setPermissions(fileDescriptor, i, i2, i3);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static String readTextFile(File file, int i, String str) {
        try {
            if (VersionUtils.isQ()) {
                return FileUtilsWrapper.readTextFile(file, i, str);
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return "";
        }
    }
}
