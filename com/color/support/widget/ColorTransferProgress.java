package com.color.support.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ProgressBar;
import androidx.appcompat.widget.ViewUtils;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTransferProgress extends ColorLoadProgress {
    private static final boolean DEBUG = false;
    private static final float FULLANGLE = 360.0f;
    private static final float INITANGLE = 270.0f;
    private static final String TAG = "ColorDownAndUp";
    private Context mContext;
    private Drawable mDrawable;
    private PaintFlagsDrawFilter mFilter;
    private Paint mPaint;
    private int mPaintColor;
    private Path mPath;
    private int mStrokeWidth;

    public ColorTransferProgress(Context context) {
        this(context, null);
    }

    public ColorTransferProgress(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorLoadProgressStyle);
    }

    public ColorTransferProgress(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mFilter = null;
        this.mPath = null;
        this.mStrokeWidth = getResources().getDimensionPixelSize(R.dimen.color_upload_or_download_strokewidth);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorLoadProgress, i, 0);
        this.mDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorLoadProgress_colorDefaultDrawable);
        this.mPaintColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorLoadProgress_colorLoadProgressColor, -1);
        typedArrayObtainStyledAttributes.recycle();
        init();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(this.mDrawable.getIntrinsicWidth(), this.mDrawable.getIntrinsicHeight());
    }

    private void init() {
        this.mPaint = new Paint();
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setStrokeWidth(this.mStrokeWidth);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setDither(true);
        this.mPaint.setColor(this.mPaintColor);
        this.mFilter = new PaintFlagsDrawFilter(0, 3);
        this.mPath = new Path();
    }

    @Override // com.color.support.widget.ColorLoadProgress, android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        int height;
        int i;
        int intrinsicWidth;
        super.onDraw(canvas);
        float f = (this.mProgress * FULLANGLE) / this.mMax;
        Drawable drawable = this.mDrawable;
        int width = 0;
        if (drawable != null) {
            int gravity = getGravity() & 112;
            int intrinsicHeight = drawable.getIntrinsicHeight();
            intrinsicWidth = drawable.getIntrinsicWidth();
            if (gravity != 16) {
                height = gravity != 80 ? 0 : getHeight() - intrinsicHeight;
            } else {
                height = (getHeight() - intrinsicHeight) / 2;
            }
            i = intrinsicHeight + height;
            width = ViewUtils.isLayoutRtl(this) ? getWidth() - intrinsicWidth : 0;
            if (ViewUtils.isLayoutRtl(this)) {
                intrinsicWidth = getWidth();
            }
            drawable.setBounds(width, height, intrinsicWidth, i);
            drawable.draw(canvas);
        } else {
            height = 0;
            i = 0;
            intrinsicWidth = 0;
        }
        int i2 = this.mStrokeWidth;
        Rect rect = new Rect(width + (i2 / 2), height + (i2 / 2), intrinsicWidth - (i2 / 2), i - (i2 / 2));
        this.mPath.reset();
        this.mPath.addArc(new RectF(rect), INITANGLE, f);
        canvas.drawPath(this.mPath, this.mPaint);
    }

    @Override // android.widget.Button, android.widget.TextView, android.view.View
    public CharSequence getAccessibilityClassName() {
        return ProgressBar.class.getName();
    }

    @Override // androidx.appcompat.widget.AppCompatButton, android.view.View
    public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        super.onInitializeAccessibilityEvent(accessibilityEvent);
        accessibilityEvent.setItemCount(this.mMax);
        accessibilityEvent.setCurrentItemIndex(this.mProgress);
    }

    @Override // androidx.appcompat.widget.AppCompatButton, android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
    }
}
