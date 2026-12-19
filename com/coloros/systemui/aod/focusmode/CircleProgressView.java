package com.coloros.systemui.aod.focusmode;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class CircleProgressView extends View {
    private static final int CIRCLE_ANGEL = 360;
    private static final float CIRCLE_STROKE_WIDTH = 1.3f;
    private static final float START_ANGEL = -90.0f;
    private int mCircleBgColor;
    private int mCircleColor;
    private float mCircleStrokeWidth;
    private Context mContext;
    private Paint mPaint;
    private float mProgress;
    private RectF mRectF;

    public CircleProgressView(Context context) {
        this(context, null);
    }

    public CircleProgressView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CircleProgressView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mPaint = new Paint();
        this.mRectF = new RectF();
        this.mContext = context;
        initAttrs(attributeSet);
        this.mPaint.setDither(true);
        this.mPaint.setFlags(1);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStrokeWidth(this.mCircleStrokeWidth);
        this.mPaint.setStyle(Paint.Style.STROKE);
    }

    private void initAttrs(AttributeSet attributeSet) {
        TypedArray typedArrayObtainStyledAttributes = this.mContext.obtainStyledAttributes(attributeSet, R.styleable.CircleProgressView);
        this.mCircleBgColor = typedArrayObtainStyledAttributes.getColor(0, ContextCompat.getColor(this.mContext, R.color.aod_focus_circle_bg));
        this.mCircleColor = typedArrayObtainStyledAttributes.getColor(1, -1);
        this.mCircleStrokeWidth = typedArrayObtainStyledAttributes.getDimension(2, FocusUtils.dip2pixel(this.mContext, 1.3f));
        typedArrayObtainStyledAttributes.recycle();
    }

    public void setProgress(float f) {
        if (f > 1.0f) {
            f = 1.0f;
        }
        this.mProgress = f;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth() / 2;
        int height = getHeight() / 2;
        int i = width < height ? width : height;
        float f = this.mCircleStrokeWidth / 2.0f;
        RectF rectF = this.mRectF;
        rectF.top = (height - i) + f;
        rectF.bottom = (height + i) - f;
        rectF.left = (width - i) + f;
        rectF.right = (width + i) - f;
        this.mPaint.setColor(this.mCircleBgColor);
        canvas.drawCircle(width, height, i - f, this.mPaint);
        this.mPaint.setColor(this.mCircleColor);
        canvas.drawArc(this.mRectF, START_ANGEL, this.mProgress * 360.0f, false, this.mPaint);
    }
}
