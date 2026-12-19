package com.aiunit.aon.utils.common;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicYuvToRGB;
import android.renderscript.Type;
import android.text.TextUtils;

/* JADX INFO: loaded from: classes.dex */
public class CVFrame {
    private static final int MAX_LENGTH = 2560;
    private static final int MIN_LENGTH = 224;
    public static final int SOURCE_BITMAP = 3;
    public static final int SOURCE_FILE = 2;
    public static final int SOURCE_YUV_BYTES = 1;
    private static final String TAG = "CVFrame";
    private Bitmap mBitmap;
    private String mFilePath;
    private int imageSource = 0;
    private float mScale = 1.0f;

    public Bitmap getBitmap() {
        if (this.mBitmap == null && !TextUtils.isEmpty(this.mFilePath)) {
            this.mBitmap = BitmapFactory.decodeFile(this.mFilePath);
        }
        return this.mBitmap;
    }

    public String getFilePath() {
        return this.mFilePath;
    }

    public int getImageSourceType() {
        return this.imageSource;
    }

    public float getScale() {
        return this.mScale;
    }

    public Bitmap getTargetBitmap() {
        Bitmap bitmapDecodeFile;
        float scaleBySideLength;
        if (TextUtils.isEmpty(getFilePath())) {
            Bitmap bitmap = getBitmap();
            scaleBySideLength = BitmapUtils.getScaleBySideLength(bitmap.getWidth(), bitmap.getHeight(), MAX_LENGTH);
            bitmapDecodeFile = BitmapUtils.resizeBitmap(bitmap, (int) (bitmap.getWidth() * scaleBySideLength), (int) (bitmap.getHeight() * scaleBySideLength));
        } else {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(getFilePath(), options);
            int i = options.outWidth;
            float scaleBySideLength2 = BitmapUtils.getScaleBySideLength(i, options.outHeight, MAX_LENGTH);
            options.inJustDecodeBounds = false;
            options.inScaled = true;
            options.inSampleSize = BitmapUtils.computeSampleSize(scaleBySideLength2);
            options.inDensity = i;
            options.inTargetDensity = options.inSampleSize * MAX_LENGTH;
            bitmapDecodeFile = BitmapFactory.decodeFile(getFilePath(), options);
            scaleBySideLength = scaleBySideLength2;
        }
        setScale(scaleBySideLength);
        return bitmapDecodeFile;
    }

    public boolean isNeedResize() {
        int height;
        int width;
        if (!TextUtils.isEmpty(getFilePath())) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(getFilePath(), options);
            width = options.outWidth;
            height = options.outHeight;
        } else {
            if (getBitmap() == null) {
                return false;
            }
            height = getBitmap().getHeight();
            width = getBitmap().getWidth();
        }
        int i = height > width ? height : width;
        if (height <= width) {
            width = height;
        }
        return width >= 224 && i > MAX_LENGTH;
    }

    public void setBitmap(Bitmap bitmap) {
        this.imageSource = 3;
        CVLog.d(TAG, "setBitmap is called!");
        this.mBitmap = bitmap;
    }

    public void setFilePath(String str) {
        this.imageSource = 2;
        this.mFilePath = str;
    }

    public void setScale(float f) {
        this.mScale = f;
    }

    public void setYUVBytes(byte[] bArr, int i, int i2, Context context) {
        this.imageSource = 1;
        CVLog.d(TAG, "setBytes is called");
        RenderScript renderScriptCreate = RenderScript.create(context);
        ScriptIntrinsicYuvToRGB scriptIntrinsicYuvToRGBCreate = ScriptIntrinsicYuvToRGB.create(renderScriptCreate, Element.U8_4(renderScriptCreate));
        Allocation allocationCreateTyped = Allocation.createTyped(renderScriptCreate, new Type.Builder(renderScriptCreate, Element.YUV(renderScriptCreate)).setX(bArr.length).create(), 1);
        Allocation allocationCreateTyped2 = Allocation.createTyped(renderScriptCreate, new Type.Builder(renderScriptCreate, Element.RGBA_8888(renderScriptCreate)).setX(i).setY(i2).create(), 1);
        allocationCreateTyped.copyFrom(bArr);
        scriptIntrinsicYuvToRGBCreate.setInput(allocationCreateTyped);
        scriptIntrinsicYuvToRGBCreate.forEach(allocationCreateTyped2);
        this.mBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        allocationCreateTyped2.copyTo(this.mBitmap);
    }
}
