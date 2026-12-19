package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;

/* JADX INFO: loaded from: classes2.dex */
public class CircleBatteryProgressView extends View implements DarkIconDispatcher.DarkReceiver {
    private static final int FULL_ANGLE = 360;
    private static final int MAX_PROGRESS = 100;
    private static final float NUM_TWO = 2.0f;
    private static final int START_ANGLE = 270;
    private Paint mBgPaint;
    private float mBgWidth;
    private float mCenterPositionX;
    private float mCenterPositionY;
    private float mCircleRadiusX;
    private float mCircleRadiusY;
    private RectF mCircleRectF;
    private Context mContext;
    private Paint mPaint;
    private int mProgress;
    private int mProgressBgColor;
    private int mProgressColor;
    private int mProgressColorInBlackBg;
    private int mProgressColorInWhiteBg;
    private int mProgressWidth;

    public CircleBatteryProgressView(Context context) {
        this(context, null);
    }

    public CircleBatteryProgressView(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CircleBatteryProgressView(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mContext = context;
        this.mPaint = new Paint();
        this.mBgPaint = new Paint();
        initData();
    }

    private void initData() {
        this.mProgressColor = this.mContext.getResources().getColor(R.color.circle_power_progress_color);
        this.mProgressColorInBlackBg = this.mContext.getResources().getColor(R.color.circle_power_bg_color_black_bg);
        this.mProgressColorInWhiteBg = this.mContext.getResources().getColor(R.color.circle_power_bg_color_white_bg);
        this.mBgWidth = Math.round(getResources().getDimension(R.dimen.circle_power_progress_bg_radius) * 100.0f) / 100.0f;
        this.mProgressBgColor = this.mProgressColorInWhiteBg;
        this.mProgressWidth = getResources().getDimensionPixelSize(R.dimen.circle_power_progress_width);
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).removeDarkReceiver(this);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        this.mCenterPositionX = Math.round((getWidth() / NUM_TWO) * 100.0f) / 100.0f;
        this.mCenterPositionY = Math.round((getHeight() / NUM_TWO) * 100.0f) / 100.0f;
        this.mCircleRadiusX = Math.round((this.mCenterPositionY - (this.mProgressWidth / NUM_TWO)) * 100.0f) / 100.0f;
        this.mCircleRadiusY = Math.round((this.mCenterPositionY - (this.mProgressWidth / NUM_TWO)) * 100.0f) / 100.0f;
        float f = this.mCenterPositionX;
        float f2 = this.mCircleRadiusX;
        float f3 = this.mCenterPositionY;
        float f4 = this.mCircleRadiusY;
        this.mCircleRectF = new RectF(f - f2, f3 - f4, f + f2, f3 + f4);
        this.mBgPaint.setAntiAlias(true);
        this.mBgPaint.setStrokeWidth(this.mProgressWidth);
        this.mBgPaint.setColor(getResources().getColor(R.color.circle_power_bg_color));
        canvas.drawCircle(this.mCenterPositionX, this.mCenterPositionY, this.mBgWidth, this.mBgPaint);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStrokeWidth(this.mProgressWidth);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setColor(this.mProgressBgColor);
        canvas.drawCircle(this.mCenterPositionX, this.mCenterPositionY, this.mCircleRadiusX, this.mPaint);
        this.mPaint.setColor(this.mProgressColor);
        canvas.drawArc(this.mCircleRectF, 270.0f, (this.mProgress * 360) / 100, false, this.mPaint);
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        updateProgressBgColor(i);
    }

    public void updateProgressColor(int i) {
        this.mProgressColor = i;
        invalidate();
    }

    public void updateProgress(int i) {
        this.mProgress = i;
        postInvalidate();
    }

    public void updateProgressBgColor(int i) {
        if (-1 == i) {
            this.mProgressBgColor = this.mProgressColorInWhiteBg;
        } else {
            this.mProgressBgColor = this.mProgressColorInBlackBg;
        }
        invalidate();
    }
}
