package com.aiunit.aon.utils.common;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class BitmapUtils {
    private static final int DEFAULTINSAMPLESIZE = 1;
    private static final int QUALITY_HIGH = 100;
    private static final String TAG = "BitmapUtils";

    public static float getScaleBySideLength(int i, int i2, int i3) {
        float f = i3;
        float f2 = f / i;
        float f3 = f / i2;
        return f2 > f3 ? f3 : f2;
    }

    private static int nextPowerOf2(int i) {
        if (i <= 0 || i > 1073741824) {
            i--;
        }
        int i2 = i | (i >> 16);
        int i3 = i2 | (i2 >> 8);
        int i4 = i3 | (i3 >> 4);
        int i5 = i4 | (i4 >> 2);
        return (i5 | (i5 >> 1)) + 1;
    }

    public static int computeSampleSize(float f) {
        if (f <= 0.0f) {
            return 1;
        }
        int iCeil = (int) Math.ceil(1.0f / f);
        if (1 > iCeil) {
            iCeil = 1;
        }
        return iCeil <= 8 ? nextPowerOf2(iCeil) : ((iCeil + 7) / 8) * 8;
    }

    public static String encodeImage(Bitmap bitmap) {
        if (bitmap == null) {
            return null;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        String strEncodeToString = Base64.encodeToString(byteArrayOutputStream.toByteArray(), 2);
        try {
            byteArrayOutputStream.close();
            return strEncodeToString;
        } catch (IOException e) {
            CVLog.e(TAG, e.getMessage());
            return strEncodeToString;
        }
    }

    private static Bitmap.Config getConfig(Bitmap bitmap) {
        Bitmap.Config config = bitmap.getConfig();
        return config == null ? Bitmap.Config.ARGB_8888 : config;
    }

    public static Bitmap resizeBitmap(Bitmap bitmap, int i) {
        if (bitmap == null) {
            CVLog.e(TAG, "bitmap is null");
            return null;
        }
        Matrix matrix = new Matrix();
        float fSqrt = (float) Math.sqrt(i / bitmap.getByteCount());
        CVLog.i(TAG, "compressSize=" + fSqrt);
        matrix.postScale(fSqrt, fSqrt);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    public static Bitmap resizeBitmap(Bitmap bitmap, int i, int i2) {
        CVLog.d(TAG, "resizeBitmap started");
        long jCurrentTimeMillis = System.currentTimeMillis();
        Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmap, i, i2, false);
        bitmapCreateScaledBitmap.setConfig(Bitmap.Config.ARGB_8888);
        CVLog.d(TAG, "resizeBitmap stopped, cost " + (System.currentTimeMillis() - jCurrentTimeMillis) + " ms.");
        return bitmapCreateScaledBitmap;
    }
}
