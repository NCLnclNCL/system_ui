package com.color.support.widget.progressbar;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.util.AttributeSet;
import android.widget.ProgressBar;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorContextUtil;
import com.color.support.util.ColorStateListUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorHorizontalProgressBar extends ProgressBar {
    private static final int DEFAULT_BACKGROUND_COLOR = Color.argb(12, 0, 0, 0);
    private static final int DEFAULT_PROGRESS_COLOR = Color.parseColor("#FF2AD181");
    private ColorStateList mBackgroundColor;
    private RectF mBackgroundRect;
    private Paint mPaint;
    private Path mPath;
    private ColorStateList mProgressColor;
    private Path mProgressPath;
    private RectF mProgressRect;
    private int mRadius;

    public ColorHorizontalProgressBar(Context context) {
        this(context, null);
    }

    public ColorHorizontalProgressBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorHorizontalProgressBarStyle);
    }

    public ColorHorizontalProgressBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, R.attr.colorHorizontalProgressBarStyle);
        this.mPaint = new Paint();
        this.mBackgroundRect = new RectF();
        this.mProgressRect = new RectF();
        this.mRadius = Integer.MAX_VALUE;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorHorizontalProgressBar, i, 0);
        this.mBackgroundColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorHorizontalProgressBar_colorHorizontalProgressBarBackgroundColor);
        if (Build.VERSION.SDK_INT >= 23) {
            this.mProgressColor = typedArrayObtainStyledAttributes.getColorStateList(R.styleable.ColorHorizontalProgressBar_colorHorizontalProgressBarProgressColor);
        } else {
            this.mProgressColor = ColorStateListUtil.createColorStateList(ColorContextUtil.getAttrColor(context, R.attr.colorTintControlNormal, 0), getResources().getColor(R.color.color_seekbar_progress_color_disabled));
        }
        typedArrayObtainStyledAttributes.recycle();
        this.mPaint.setDither(true);
        this.mPaint.setAntiAlias(true);
        setLayerType(1, this.mPaint);
        this.mPath = new Path();
        this.mProgressPath = new Path();
    }

    @Override // android.widget.ProgressBar, android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        int paddingRight = (i - getPaddingRight()) - getPaddingLeft();
        int paddingTop = (i2 - getPaddingTop()) - getPaddingBottom();
        this.mRadius = paddingRight >= paddingTop ? paddingTop / 2 : paddingRight / 2;
    }

    @Override // android.widget.ProgressBar, android.view.View
    protected void onDraw(Canvas canvas) {
        this.mProgressPath.reset();
        this.mPath.reset();
        int width = (getWidth() - getPaddingLeft()) - getPaddingRight();
        this.mPaint.setColor(getStateColor(this.mBackgroundColor, DEFAULT_BACKGROUND_COLOR));
        this.mBackgroundRect.set(getPaddingLeft(), getPaddingTop(), getWidth() - getPaddingRight(), getHeight() - getPaddingBottom());
        RectF rectF = this.mBackgroundRect;
        int i = this.mRadius;
        canvas.drawRoundRect(rectF, i, i, this.mPaint);
        Path path = this.mPath;
        RectF rectF2 = this.mBackgroundRect;
        int i2 = this.mRadius;
        path.addRoundRect(rectF2, i2, i2, Path.Direction.CCW);
        boolean z = Build.VERSION.SDK_INT >= 19;
        float progress = getProgress() / getMax();
        if (isLayoutRtl()) {
            if (z) {
                int iRound = Math.round((getWidth() - getPaddingRight()) - (progress * width));
                this.mProgressRect.set(iRound, getPaddingTop(), iRound + width, getHeight() - getPaddingBottom());
            } else {
                this.mProgressRect.set(getPaddingLeft() + ((1.0f - progress) * width), getPaddingTop(), getPaddingLeft() + width, getHeight() - getPaddingBottom());
            }
        } else if (z) {
            int iRound2 = Math.round(getPaddingLeft() - ((1.0f - progress) * width));
            this.mProgressRect.set(iRound2, getPaddingTop(), iRound2 + width, getHeight() - getPaddingBottom());
        } else {
            this.mProgressRect.set(getPaddingLeft(), getPaddingTop(), getPaddingLeft() + (progress * width), getHeight() - getPaddingBottom());
        }
        this.mPaint.setColor(getStateColor(this.mProgressColor, DEFAULT_PROGRESS_COLOR));
        if (Build.VERSION.SDK_INT >= 19) {
            Path path2 = this.mProgressPath;
            RectF rectF3 = this.mProgressRect;
            int i3 = this.mRadius;
            path2.addRoundRect(rectF3, i3, i3, Path.Direction.CCW);
            this.mProgressPath.op(this.mPath, Path.Op.INTERSECT);
            canvas.drawPath(this.mProgressPath, this.mPaint);
            return;
        }
        RectF rectF4 = this.mProgressRect;
        int i4 = this.mRadius;
        canvas.drawRoundRect(rectF4, i4, i4, this.mPaint);
    }

    private int getStateColor(ColorStateList colorStateList, int i) {
        return colorStateList == null ? i : colorStateList.getColorForState(getDrawableState(), i);
    }

    public boolean isLayoutRtl() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }
}
