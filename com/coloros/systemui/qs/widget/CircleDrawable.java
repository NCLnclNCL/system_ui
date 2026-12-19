package com.coloros.systemui.qs.widget;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;

/* JADX INFO: loaded from: classes2.dex */
public class CircleDrawable extends BitmapDrawable {
    private final Paint mPaint;

    public CircleDrawable(Resources resources, Bitmap bitmap) {
        super(resources, bitmap);
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setFilterBitmap(true);
        this.mPaint.setShader(new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
    }

    @Override // android.graphics.drawable.BitmapDrawable, android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        int width = getBitmap().getWidth();
        int height = getBitmap().getHeight();
        int i = width / 2;
        int i2 = height / 2;
        int iMin = Math.min(i, i2);
        int i3 = iMin + iMin;
        if (width <= i3) {
            i = iMin;
        }
        if (height <= i3) {
            i2 = iMin;
        }
        canvas.drawCircle(i, i2, iMin, this.mPaint);
    }
}
