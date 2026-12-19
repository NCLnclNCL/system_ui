package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class RealmeChargeView extends AppCompatImageView {
    private static final int VALUE_HUNDRED = 100;
    private static final float VALUE_LITTLE = 0.01f;
    private static final int VALUE_ONE = 1;
    private static final int VALUE_ZERO = 0;
    private Drawable mBgDrawable;
    private Paint mPaint;
    private int mProgress;
    private Drawable mThumbDrawable;
    private PorterDuffXfermode mXfermode;

    public RealmeChargeView(Context context) {
        super(context, null);
        this.mProgress = 50;
        init(context);
    }

    public RealmeChargeView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mProgress = 50;
        init(context);
    }

    public RealmeChargeView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mProgress = 50;
        init(context);
    }

    public void setProgress(int i) {
        this.mProgress = i;
        invalidate();
    }

    public void setColor(int i, int i2) {
        this.mThumbDrawable.setTint(i2);
        this.mBgDrawable.setTint(i);
        this.mThumbDrawable.setAutoMirrored(true);
        this.mBgDrawable.setAutoMirrored(true);
        invalidate();
    }

    public void setDrawable(Drawable drawable, Drawable drawable2) {
        this.mBgDrawable = drawable;
        this.mThumbDrawable = drawable2;
        setImageDrawable(this.mBgDrawable);
        invalidate();
    }

    private void init(Context context) {
        this.mPaint = new Paint();
        this.mXfermode = new PorterDuffXfermode(PorterDuff.Mode.SRC_IN);
        this.mBgDrawable = ContextCompat.getDrawable(context, R.drawable.stat_charge_realme);
        this.mThumbDrawable = ContextCompat.getDrawable(context, R.drawable.stat_charge_realme);
        this.mBgDrawable.setAutoMirrored(true);
        this.mThumbDrawable.setAutoMirrored(true);
        setImageDrawable(this.mBgDrawable);
    }

    private Bitmap getPrecentBitmapFromDrawable(int i, int i2) {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        this.mThumbDrawable.setBounds(0, 0, i, i2);
        this.mThumbDrawable.setLayoutDirection(this.mBgDrawable.getLayoutDirection());
        this.mThumbDrawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int height = getHeight();
        int width = getWidth();
        int intrinsicWidth = this.mBgDrawable.getIntrinsicWidth();
        int intrinsicHeight = this.mBgDrawable.getIntrinsicHeight();
        int i = (width - intrinsicWidth) >> 1;
        int i2 = (height - intrinsicHeight) >> 1;
        float f = i;
        float f2 = i2;
        float f3 = i + intrinsicWidth;
        float f4 = i2 + intrinsicHeight;
        canvas.saveLayer(f, f2, f3, f4, null);
        canvas.drawRect(f, i2 + ((int) ((100 - this.mProgress) * intrinsicHeight * VALUE_LITTLE)), f3, f4, this.mPaint);
        this.mPaint.setXfermode(this.mXfermode);
        canvas.drawBitmap(getPrecentBitmapFromDrawable(intrinsicWidth, intrinsicHeight), f, f2, this.mPaint);
        this.mPaint.setXfermode(null);
        canvas.restore();
    }
}
