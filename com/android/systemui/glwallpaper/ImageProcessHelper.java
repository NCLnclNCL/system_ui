package com.android.systemui.glwallpaper;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
class ImageProcessHelper {
    private static final float DEFAULT_OTSU_THRESHOLD = 0.0f;
    private static final float DEFAULT_THRESHOLD = 0.8f;
    private static final float[] LUMINOSITY_MATRIX = {0.2126f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.7152f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0722f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};
    private static final float MAX_THRESHOLD = 0.89f;
    private static final int MSG_UPDATE_THRESHOLD = 1;
    private static final String TAG = "ImageProcessHelper";
    private final Handler mHandler = new Handler(new Handler.Callback() { // from class: com.android.systemui.glwallpaper.ImageProcessHelper.1
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message message) {
            if (message.what != 1) {
                return false;
            }
            ImageProcessHelper.this.mThreshold = ((Float) message.obj).floatValue();
            return true;
        }
    });
    private float mThreshold = 0.8f;

    private interface ThresholdAlgorithm {
        float compute(Bitmap bitmap, int[] iArr);
    }

    ImageProcessHelper() {
    }

    void start(Bitmap bitmap) {
        new ThresholdComputeTask(this.mHandler).execute(bitmap);
    }

    float getThreshold() {
        return Math.min(this.mThreshold, MAX_THRESHOLD);
    }

    private static class ThresholdComputeTask extends AsyncTask<Bitmap, Void, Float> {
        private Handler mUpdateHandler;

        ThresholdComputeTask(Handler handler) {
            super(handler);
            this.mUpdateHandler = handler;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Float doInBackground(Bitmap... bitmapArr) {
            Bitmap bitmap = bitmapArr[0];
            Float fValueOf = Float.valueOf(0.8f);
            if (bitmap == null) {
                Log.e(ImageProcessHelper.TAG, "ThresholdComputeTask: Can't get bitmap");
                return fValueOf;
            }
            try {
                return Float.valueOf(new Threshold().compute(bitmap));
            } catch (RuntimeException e) {
                Log.e(ImageProcessHelper.TAG, "Failed at computing threshold, color space=" + bitmap.getColorSpace(), e);
                return fValueOf;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Float f) {
            this.mUpdateHandler.sendMessage(this.mUpdateHandler.obtainMessage(1, f));
        }
    }

    private static class Threshold {
        private Threshold() {
        }

        public float compute(Bitmap bitmap) {
            Bitmap grayscale = toGrayscale(bitmap);
            int[] histogram = getHistogram(grayscale);
            return (isSolidColor(grayscale, histogram) ? new Percentile85() : new Otsus()).compute(grayscale, histogram);
        }

        private Bitmap toGrayscale(Bitmap bitmap) {
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), bitmap.getConfig(), false, bitmap.getColorSpace());
            Canvas canvas = new Canvas(bitmapCreateBitmap);
            ColorMatrix colorMatrix = new ColorMatrix(ImageProcessHelper.LUMINOSITY_MATRIX);
            Paint paint = new Paint();
            paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
            canvas.drawBitmap(bitmap, new Matrix(), paint);
            return bitmapCreateBitmap;
        }

        private int[] getHistogram(Bitmap bitmap) {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            int[] iArr = new int[256];
            for (int i = 0; i < height; i++) {
                for (int i2 = 0; i2 < width; i2++) {
                    int pixel = bitmap.getPixel(i2, i);
                    int iRed = Color.red(pixel) + Color.green(pixel) + Color.blue(pixel);
                    if (iRed >= 256) {
                        LogUtil.normal(LogUtil.TAG_COMMON, ImageProcessHelper.TAG, "y > 255 !!!---> y: " + iRed);
                    } else {
                        iArr[iRed] = iArr[iRed] + 1;
                    }
                }
            }
            return iArr;
        }

        private boolean isSolidColor(Bitmap bitmap, int[] iArr) {
            int width = bitmap.getWidth() * bitmap.getHeight();
            for (int i : iArr) {
                if (i != 0 && i != width) {
                    return false;
                }
                if (i == width) {
                    return true;
                }
            }
            return false;
        }
    }

    private static class Percentile85 implements ThresholdAlgorithm {
        private Percentile85() {
        }

        @Override // com.android.systemui.glwallpaper.ImageProcessHelper.ThresholdAlgorithm
        public float compute(Bitmap bitmap, int[] iArr) {
            int width = bitmap.getWidth() * bitmap.getHeight();
            float[] fArr = new float[256];
            float f = 0.8f;
            int i = 0;
            while (i < fArr.length) {
                fArr[i] = iArr[i] / width;
                float f2 = i == 0 ? 0.0f : fArr[i - 1];
                int i2 = i + 1;
                float f3 = i2 / 255.0f;
                float f4 = fArr[i] + f2;
                if (f2 < 0.85f && f4 >= 0.85f) {
                    f = f3;
                }
                if (i > 0) {
                    fArr[i] = fArr[i] + fArr[i - 1];
                }
                i = i2;
            }
            return f;
        }
    }

    private static class Otsus implements ThresholdAlgorithm {
        private Otsus() {
        }

        @Override // com.android.systemui.glwallpaper.ImageProcessHelper.ThresholdAlgorithm
        public float compute(Bitmap bitmap, int[] iArr) {
            float width = bitmap.getWidth() * bitmap.getHeight();
            float[] fArr = new float[2];
            float[] fArr2 = new float[2];
            float[] fArr3 = new float[2];
            for (int i = 0; i < iArr.length; i++) {
                fArr2[1] = fArr2[1] + (iArr[i] * i);
            }
            fArr[1] = width;
            float length = 0.0f;
            float f = 0.0f;
            for (int i2 = 0; i2 < iArr.length; i2++) {
                float f2 = iArr[i2];
                float f3 = i2;
                float f4 = f2 * f3;
                fArr[0] = fArr[0] + f2;
                fArr[1] = fArr[1] - f2;
                if (fArr[0] != 0.0f && fArr[1] != 0.0f) {
                    fArr2[0] = fArr2[0] + f4;
                    fArr2[1] = fArr2[1] - f4;
                    fArr3[0] = fArr2[0] / fArr[0];
                    fArr3[1] = fArr2[1] / fArr[1];
                    float f5 = fArr3[0] - fArr3[1];
                    float f6 = fArr[0] * fArr[1] * f5 * f5;
                    if (f6 > f) {
                        length = (f3 + 1.0f) / iArr.length;
                        f = f6;
                    }
                }
            }
            return length;
        }
    }
}
