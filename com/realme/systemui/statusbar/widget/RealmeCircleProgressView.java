package com.realme.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.view.ViewCompat;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;

/* JADX INFO: loaded from: classes.dex */
public class RealmeCircleProgressView extends View implements DarkIconDispatcher.DarkReceiver {
    private static final int COORD_CALCULATE_100 = 100;
    private static final int FULL_ANGLE = 360;
    private static final int MAX_PROGRESS = 100;
    private static final float NUM_TWO = 2.0f;
    private static final int START_ANGLE = 270;
    private float mCenterPositionX;
    private float mCenterPositionY;
    private float mCircleRadiusX;
    private float mCircleRadiusY;
    private RectF mCircleRectF;
    private Paint mPaint;
    private int mProgress;
    private int mProgressBgColor;
    private int mProgressColor;
    private int mProgressColorInBlackBg;
    private int mProgressColorInWhiteBg;
    private int mProgressWidth;

    public RealmeCircleProgressView(Context context) {
        this(context, null);
    }

    public RealmeCircleProgressView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public RealmeCircleProgressView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mCircleRectF = new RectF();
        this.mProgress = 0;
        this.mContext = context;
        this.mPaint = new Paint();
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.RealmeCircleProgressView, i, 0);
        this.mProgressBgColor = typedArrayObtainStyledAttributes.getColor(0, -7829368);
        this.mProgressColorInBlackBg = typedArrayObtainStyledAttributes.getColor(1, -1);
        this.mProgressColorInWhiteBg = typedArrayObtainStyledAttributes.getColor(2, ViewCompat.MEASURED_STATE_MASK);
        this.mProgressColor = this.mProgressColorInBlackBg;
        this.mProgressWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(3, 0);
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        this.mCenterPositionX = Math.round((getMeasuredWidth() / NUM_TWO) * 100.0f) / 100.0f;
        this.mCenterPositionY = this.mCenterPositionX;
        this.mCircleRadiusX = Math.round(((this.mCenterPositionY - 1.0f) - (this.mProgressWidth / NUM_TWO)) * 100.0f) / 100.0f;
        this.mCircleRadiusY = Math.round(((this.mCenterPositionY - 1.0f) - (this.mProgressWidth / NUM_TWO)) * 100.0f) / 100.0f;
        RectF rectF = this.mCircleRectF;
        float f = this.mCenterPositionX;
        float f2 = this.mCircleRadiusX;
        float f3 = this.mCenterPositionY;
        float f4 = this.mCircleRadiusY;
        rectF.set(f - f2, f3 - f4, f + f2, f3 + f4);
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        boolean z = true;
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStrokeWidth(this.mProgressWidth);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setColor(this.mProgressBgColor);
        canvas.drawCircle(this.mCenterPositionX, this.mCenterPositionY, this.mCircleRadiusX, this.mPaint);
        this.mPaint.setAntiAlias(true);
        int i = this.mProgressColor;
        if (i != -1 && i != 0) {
            z = false;
        }
        this.mPaint.setColor(z ? this.mProgressColorInBlackBg : this.mProgressColor);
        canvas.drawArc(this.mCircleRectF, 270.0f, -((this.mProgress * 360) / 100), false, this.mPaint);
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        DarkIconDispatcher.isInArea(rect, this);
        updateProgressColor(i);
    }

    public void updateProgressColor(int i) {
        int i2 = this.mProgressColor;
        if (i != i2) {
            if (i == -1) {
                i = this.mProgressColorInBlackBg;
            } else if (i == 0) {
                i = i2;
            }
            this.mProgressColor = i;
            invalidate();
        }
    }

    public void updateProgress(int i) {
        if (this.mProgress != i) {
            this.mProgress = i;
            invalidate();
        }
    }
}
