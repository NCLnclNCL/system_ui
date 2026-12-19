package com.color.commons.io;

import android.os.StatFs;
import android.util.Log;

/* JADX INFO: loaded from: classes2.dex */
public class StorageUtils {
    private static final String TAG = "storage";

    public static long getTotalSize(String str) {
        long blockSizeLong;
        if (str == null) {
            throw new NullPointerException("path is null.");
        }
        long blockCountLong = 0;
        try {
            StatFs statFs = new StatFs(str);
            blockSizeLong = statFs.getBlockSizeLong();
            blockCountLong = statFs.getBlockCountLong();
        } catch (Exception unused) {
            Log.e("storage", "get total size exception catch");
            blockSizeLong = 0;
        }
        return blockCountLong * blockSizeLong;
    }

    public static long getAvailableSize(String str) {
        long blockSizeLong;
        if (str == null) {
            throw new NullPointerException("path is null.");
        }
        long availableBlocksLong = 0;
        try {
            StatFs statFs = new StatFs(str);
            blockSizeLong = statFs.getBlockSizeLong();
            availableBlocksLong = statFs.getAvailableBlocksLong();
        } catch (Exception unused) {
            Log.e("storage", "get storage available size exception catch");
            blockSizeLong = 0;
        }
        return availableBlocksLong * blockSizeLong;
    }
}
