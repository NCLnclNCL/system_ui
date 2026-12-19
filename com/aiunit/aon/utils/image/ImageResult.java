package com.aiunit.aon.utils.image;

import android.graphics.Bitmap;

/* JADX INFO: loaded from: classes.dex */
public class ImageResult {
    private Bitmap mBitmap;
    private int mResultCode;

    public ImageResult(Bitmap bitmap, int i) {
        this.mResultCode = -1;
        this.mBitmap = bitmap;
        this.mResultCode = i;
    }

    public Bitmap getBitmap() {
        return this.mBitmap;
    }

    public int getResultCode() {
        return this.mResultCode;
    }

    public void setBitmap(Bitmap bitmap) {
        this.mBitmap = bitmap;
    }

    public void setResultCode(int i) {
        this.mResultCode = i;
    }
}
