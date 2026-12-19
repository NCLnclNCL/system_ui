package com.color.support.util;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.util.AttributeSet;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorHintRedDotHelper {
    private static final int CONSTANT_VALUE_10 = 10;
    private static final int CONSTANT_VALUE_100 = 100;
    private static final int CONSTANT_VALUE_1000 = 1000;
    private static final int RATIO = 2;
    private int mBgColor;
    private Paint mBgPaint;
    private int mCornerRadius;
    private int mDotCornerRadius;
    private int mDotDiameter;
    private int mEllipsisDiameter;
    private int mEllipsisSpacing;
    private int mLargeWidth;
    private int mMediumWidth;
    private int mNaviSmallWidth;
    private int mSmallWidth;
    private int mTextColor;
    private TextPaint mTextPaint;
    private int mTextSize;
    private int mViewHeight;

    public ColorHintRedDotHelper(Context context, AttributeSet attributeSet, int[] iArr, int i, int i2) {
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, iArr, i, i2);
        this.mBgColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorHintRedDot_colorHintRedDotColor, 0);
        this.mTextColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorHintRedDot_colorHintRedDotTextColor, 0);
        this.mTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorHintTextSize, 0);
        this.mSmallWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorSmallWidth, 0);
        this.mMediumWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorMediumWidth, 0);
        this.mLargeWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorLargeWidth, 0);
        this.mViewHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorHeight, 0);
        this.mCornerRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorCornerRadius, 0);
        this.mDotDiameter = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorDotDiameter, 0);
        this.mEllipsisDiameter = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorHintRedDot_colorEllipsisDiameter, 0);
        typedArrayObtainStyledAttributes.recycle();
        this.mDotCornerRadius = context.getResources().getDimensionPixelSize(R.dimen.color_hint_red_dot_rect_radius);
        this.mNaviSmallWidth = context.getResources().getDimensionPixelSize(R.dimen.color_hint_red_dot_navi_small_width);
        this.mEllipsisSpacing = context.getResources().getDimensionPixelSize(R.dimen.color_hint_red_dot_ellipsis_spacing);
        this.mTextPaint = new TextPaint();
        this.mTextPaint.setAntiAlias(true);
        this.mTextPaint.setColor(this.mTextColor);
        this.mTextPaint.setTextSize(this.mTextSize);
        this.mTextPaint.setTypeface(Typeface.create(ColorChangeTextUtil.MEDIUM_FONT, 0));
        this.mBgPaint = new Paint();
        this.mBgPaint.setAntiAlias(true);
        this.mBgPaint.setColor(this.mBgColor);
        this.mBgPaint.setStyle(Paint.Style.FILL);
    }

    public void drawRedPoint(Canvas canvas, int i, int i2, RectF rectF) {
        if (i != 0) {
            if (i == 1) {
                drawPointOnly(canvas, rectF);
            } else if (i == 2 || i == 3) {
                drawPointWithNumber(canvas, i2, rectF);
            }
        }
    }

    private void drawPointOnly(Canvas canvas, RectF rectF) {
        float f = (rectF.bottom - rectF.top) / 2.0f;
        canvas.drawCircle(rectF.left + f, rectF.top + f, f, this.mBgPaint);
    }

    private void drawPointWithNumber(Canvas canvas, int i, RectF rectF) {
        if (i <= 0) {
            return;
        }
        canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(rectF, this.mCornerRadius), this.mBgPaint);
        if (i < 1000) {
            String strValueOf = String.valueOf(i);
            Paint.FontMetricsInt fontMetricsInt = this.mTextPaint.getFontMetricsInt();
            canvas.drawText(strValueOf, rectF.left + (((rectF.right - rectF.left) - ((int) this.mTextPaint.measureText(strValueOf))) / 2.0f), (((rectF.top + rectF.bottom) - fontMetricsInt.ascent) - fontMetricsInt.descent) / 2.0f, this.mTextPaint);
            return;
        }
        float f = (rectF.left + rectF.right) / 2.0f;
        float f2 = (rectF.top + rectF.bottom) / 2.0f;
        for (int i2 = -1; i2 <= 1; i2++) {
            int i3 = this.mEllipsisSpacing;
            int i4 = this.mEllipsisDiameter;
            canvas.drawCircle(((i3 + i4) * i2) + f, f2, i4 / 2.0f, this.mTextPaint);
        }
    }

    public int getViewWidth(int i, int i2) {
        if (i == 0) {
            return 0;
        }
        if (i == 1) {
            return this.mDotDiameter;
        }
        if (i == 2) {
            return getBgWidth(i2);
        }
        if (i != 3) {
            return 0;
        }
        return getNaviBgWidth(i2);
    }

    public int getViewHeight(int i) {
        if (i == 0) {
            return 0;
        }
        if (i == 1) {
            return this.mDotDiameter;
        }
        if (i == 2) {
            return getBgHeight();
        }
        if (i != 3) {
            return 0;
        }
        return this.mMediumWidth / 2;
    }

    private int getBgWidth(int i) {
        if (i < 10) {
            return this.mSmallWidth;
        }
        if (i < 100) {
            return this.mMediumWidth;
        }
        if (i < 1000) {
            return this.mLargeWidth;
        }
        return this.mMediumWidth;
    }

    private int getNaviBgWidth(int i) {
        if (i < 10) {
            return this.mNaviSmallWidth;
        }
        if (i < 100) {
            return this.mSmallWidth;
        }
        return this.mMediumWidth;
    }

    private int getBgHeight() {
        return this.mViewHeight;
    }
}
