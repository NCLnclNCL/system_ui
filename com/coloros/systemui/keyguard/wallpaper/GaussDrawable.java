package com.coloros.systemui.keyguard.wallpaper;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.support.annotation.Nullable;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.oppo.launcher.graphic.GaussianBlur;

/* JADX INFO: loaded from: classes2.dex */
public class GaussDrawable extends Drawable {
    private static final int GAUSS_BLUR_PARMS_1 = 7;
    private static final int GAUSS_BLUR_PARMS_2 = 7;
    private static final int GAUSS_BLUR_PARMS_3 = 5;
    private static final float GAUSS_BRIGHTNESS = 0.72f;
    private static final float GAUSS_SCALE_FACTOR = 0.2f;
    public static final int MAX_ALPHA = 255;
    public static final int MIN_ALPHA = 0;
    private static final String TAG = "GaussDrawable";
    private Bitmap mGauss;
    private int mGaussAlpha;
    private Rect mGaussRect;
    private GaussianBlur mGaussianBlur;
    private Paint mPaint;
    private Bitmap mSrc;
    private Rect mSrcRect;
    private ConstantState mState;

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return 0;
    }

    public GaussDrawable(Bitmap bitmap) {
        if (bitmap == null) {
            throw new IllegalStateException("GaussDrawable creating drawable cannot be null or empty");
        }
        this.mSrc = bitmap;
        this.mSrcRect = getBitmapRect(this.mSrc);
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mState = new ConstantState(this.mSrc);
    }

    public void initGauss() {
        if (this.mSrc == null || this.mGauss != null) {
            return;
        }
        this.mGaussianBlur = GaussianBlur.getInstance();
        this.mGaussianBlur.setParameter(7, 7, 5);
        this.mGauss = this.mGaussianBlur.generateGaussianBitmap(KeyguardUtils.captureBitmap(this.mSrc, 0.2f), GAUSS_BRIGHTNESS, false);
        this.mGaussRect = getBitmapRect(this.mGauss);
        this.mState.setGaussSrc(this.mGauss);
    }

    public void setGaussSrc(Bitmap bitmap) {
        if (bitmap != null) {
            this.mGauss = bitmap;
            this.mGaussRect = getBitmapRect(this.mGauss);
            this.mState.setGaussSrc(this.mGauss);
        }
    }

    public void releaseGauss() {
        Bitmap bitmap = this.mGauss;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.mGauss.recycle();
        }
        this.mGauss = null;
        this.mGaussRect = null;
        this.mState = null;
    }

    @Override // android.graphics.drawable.Drawable
    @Nullable
    public Drawable.ConstantState getConstantState() {
        return this.mState;
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int i = this.mGaussAlpha;
        if (i == 0) {
            Bitmap bitmap = this.mSrc;
            if (bitmap == null || bitmap.isRecycled()) {
                return;
            }
            this.mPaint.setAlpha(255);
            canvas.drawBitmap(this.mSrc, this.mSrcRect, bounds, this.mPaint);
            return;
        }
        if (i == 255) {
            Bitmap bitmap2 = this.mGauss;
            if (bitmap2 == null || bitmap2.isRecycled()) {
                return;
            }
            this.mPaint.setAlpha(255);
            canvas.drawBitmap(this.mGauss, this.mGaussRect, bounds, this.mPaint);
            return;
        }
        Bitmap bitmap3 = this.mSrc;
        if (bitmap3 != null && !bitmap3.isRecycled()) {
            this.mPaint.setAlpha(255);
            canvas.drawBitmap(this.mSrc, this.mSrcRect, bounds, this.mPaint);
        }
        Bitmap bitmap4 = this.mGauss;
        if (bitmap4 == null || bitmap4.isRecycled()) {
            return;
        }
        this.mPaint.setAlpha(this.mGaussAlpha);
        canvas.drawBitmap(this.mGauss, this.mGaussRect, bounds, this.mPaint);
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
        if (this.mGaussAlpha != i) {
            this.mGaussAlpha = i;
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.Drawable
    public int getAlpha() {
        return this.mGaussAlpha;
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.mPaint.setColorFilter(colorFilter);
    }

    private Rect getBitmapRect(Bitmap bitmap) {
        return new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
    }

    public Bitmap getSrc() {
        return this.mSrc;
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicWidth() {
        Bitmap bitmap = this.mSrc;
        if (bitmap != null && !bitmap.isRecycled()) {
            return this.mSrc.getWidth();
        }
        Bitmap bitmap2 = this.mGauss;
        if (bitmap2 != null && !bitmap2.isRecycled()) {
            return this.mGauss.getWidth();
        }
        return super.getIntrinsicWidth();
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicHeight() {
        Bitmap bitmap = this.mSrc;
        if (bitmap != null && !bitmap.isRecycled()) {
            return this.mSrc.getHeight();
        }
        Bitmap bitmap2 = this.mGauss;
        if (bitmap2 != null && !bitmap2.isRecycled()) {
            return this.mGauss.getHeight();
        }
        return super.getIntrinsicHeight();
    }

    static class ConstantState extends Drawable.ConstantState {
        private Bitmap mGauss;
        private final Bitmap mSrc;

        @Override // android.graphics.drawable.Drawable.ConstantState
        public int getChangingConfigurations() {
            return 0;
        }

        ConstantState(Bitmap bitmap) {
            this.mSrc = bitmap;
        }

        public void setGaussSrc(Bitmap bitmap) {
            this.mGauss = bitmap;
        }

        @Override // android.graphics.drawable.Drawable.ConstantState
        public Drawable newDrawable() {
            return newDrawable(null);
        }

        @Override // android.graphics.drawable.Drawable.ConstantState
        public Drawable newDrawable(Resources resources) {
            GaussDrawable gaussDrawable = new GaussDrawable(this.mSrc);
            gaussDrawable.setGaussSrc(this.mGauss);
            return gaussDrawable;
        }
    }
}
