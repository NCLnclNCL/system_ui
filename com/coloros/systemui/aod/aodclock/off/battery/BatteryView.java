package com.coloros.systemui.aod.aodclock.off.battery;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryView extends View {
    private static final int NUM_100 = 100;
    private static final int NUM_2 = 2;
    private float mBatteryLevel;
    private Paint mDrawIconPaint;
    private float mHeadHeight;
    private float mHeadRadius;
    private RectF mHeadRectF;
    private float mHeadWidth;
    private Paint mInlinePaint;
    private float mInlineRadius;
    private RectF mInlineRectF;
    private float mOutAndInDistance;
    private float mOutlineHeight;
    private Paint mOutlinePaint;
    private float mOutlineRadius;
    private RectF mOutlineRectF;
    private float mOutlineStrokeWidth;
    private float mOutlineWidth;
    private int mPaintColor;

    public BatteryView(Context context) {
        this(context, null);
    }

    public BatteryView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BatteryView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mPaintColor = AodClockHelper.getInstance().getTextColorForLockScreen(getContext());
        this.mOutlineRectF = new RectF();
        this.mInlineRectF = new RectF();
        this.mHeadRectF = new RectF();
        this.mOutlineStrokeWidth = getResources().getDimensionPixelSize(R.dimen.aod_battery_outline_stroke_width);
        this.mOutlineHeight = getResources().getDimensionPixelSize(R.dimen.aod_battery_outline_height);
        this.mOutlineWidth = getResources().getDimensionPixelSize(R.dimen.aod_battery_outline_width);
        this.mOutlineRadius = getResources().getDimensionPixelSize(R.dimen.aod_battery_outline_radius);
        this.mInlineRadius = getResources().getDimensionPixelSize(R.dimen.aod_battery_inline_radius);
        this.mHeadRadius = getResources().getDimensionPixelSize(R.dimen.aod_battery_head_radius);
        this.mOutAndInDistance = getResources().getDimensionPixelSize(R.dimen.aod_battery_inline_outline_distance);
        this.mHeadWidth = getResources().getDimensionPixelSize(R.dimen.aod_battery_head_width);
        this.mHeadHeight = getResources().getDimensionPixelSize(R.dimen.aod_battery_head_height);
        this.mOutlinePaint = new Paint();
        this.mOutlinePaint.setAntiAlias(true);
        this.mOutlinePaint.setColor(this.mPaintColor);
        this.mOutlinePaint.setStyle(Paint.Style.STROKE);
        this.mOutlinePaint.setStrokeWidth(this.mOutlineStrokeWidth);
        this.mInlinePaint = new Paint();
        this.mInlinePaint.setAntiAlias(true);
        this.mInlinePaint.setColor(this.mPaintColor);
        this.mInlinePaint.setStyle(Paint.Style.FILL);
        this.mDrawIconPaint = new Paint();
        this.mDrawIconPaint.setAntiAlias(true);
        this.mDrawIconPaint.setColor(this.mPaintColor);
        RectF rectF = this.mOutlineRectF;
        float f = this.mOutlineStrokeWidth;
        rectF.left = f / 2.0f;
        rectF.top = f / 2.0f;
        float f2 = this.mOutlineWidth;
        rectF.right = f2 - (f / 2.0f);
        float f3 = this.mOutlineHeight;
        rectF.bottom = f3 - (f / 2.0f);
        RectF rectF2 = this.mInlineRectF;
        float f4 = this.mOutAndInDistance;
        rectF2.left = f + f4;
        rectF2.top = f + f4;
        rectF2.bottom = (f3 - f) - f4;
        RectF rectF3 = this.mHeadRectF;
        rectF3.left = f2 - (f / 2.0f);
        float f5 = this.mHeadHeight;
        rectF3.top = (f3 / 2.0f) - (f5 / 2.0f);
        rectF3.right = (f2 + this.mHeadWidth) - (f / 2.0f);
        rectF3.bottom = (f3 / 2.0f) + (f5 / 2.0f);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        setMeasuredDimension((int) (this.mOutlineWidth + this.mHeadWidth), (int) this.mOutlineHeight);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        RectF rectF = this.mOutlineRectF;
        float f = this.mOutlineRadius;
        canvas.drawRoundRect(rectF, f, f, this.mOutlinePaint);
        RectF rectF2 = this.mInlineRectF;
        float f2 = this.mOutlineStrokeWidth;
        float f3 = this.mOutAndInDistance;
        rectF2.right = f2 + f3 + ((this.mOutlineWidth - ((f2 + f3) * 2.0f)) * (this.mBatteryLevel / 100.0f));
        float f4 = this.mInlineRadius;
        canvas.drawRoundRect(rectF2, f4, f4, this.mInlinePaint);
        RectF rectF3 = this.mHeadRectF;
        float f5 = this.mHeadRadius;
        canvas.drawRoundRect(rectF3, f5, f5, this.mInlinePaint);
    }

    public void setBatteryLevel(int i) {
        this.mBatteryLevel = i;
        invalidate();
    }

    public void setBatteryColor(int i) {
        this.mPaintColor = i;
        this.mOutlinePaint.setColor(i);
        this.mInlinePaint.setColor(i);
        this.mDrawIconPaint.setColor(i);
        invalidate();
    }
}
