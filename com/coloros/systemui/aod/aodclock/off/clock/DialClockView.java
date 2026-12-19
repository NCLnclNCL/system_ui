package com.coloros.systemui.aod.aodclock.off.clock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class DialClockView extends View {
    private static final String TAG = "DialClockView";
    private int mClockPosition;
    private Context mContext;
    private PaintFlagsDrawFilter mDrawFilter;
    private Drawable mDrawableCenter;
    private Drawable mDrawableHourHand;
    private Drawable mDrawableMinuteHand;
    private boolean mIsDefaultTheme;
    private int mWidth;

    public DialClockView(Context context) {
        this(context, null);
    }

    public DialClockView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public DialClockView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mClockPosition = -1;
        this.mContext = context;
        this.mDrawFilter = new PaintFlagsDrawFilter(0, 3);
        this.mWidth = Math.min(context.getResources().getDisplayMetrics().widthPixels, context.getResources().getDisplayMetrics().heightPixels);
        setBackground(context.getDrawable(R.drawable.aod_clock_dial_bg_1));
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
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        setMeasuredDimension(measureSpecSize(i), measureSpecSize(i2));
    }

    private int measureSpecSize(int i) {
        this.mWidth = Math.min(this.mWidth, View.MeasureSpec.getSize(i));
        return this.mWidth;
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.setDrawFilter(this.mDrawFilter);
        drawPointer(canvas);
    }

    private void drawPointer(Canvas canvas) {
        Calendar calendar = Calendar.getInstance();
        int i = calendar.get(10);
        int i2 = calendar.get(12);
        float f = ((i + (i2 / 60.0f)) * 360.0f) / 12.0f;
        float f2 = i2 * 6;
        int i3 = this.mClockPosition;
        if (i3 == 0 || i3 == 4) {
            drawMinuteHand(canvas, f2);
            drawHourHand(canvas, f);
        } else {
            drawHourHand(canvas, f);
            drawMinuteHand(canvas, f2);
        }
        drawCenter(canvas);
    }

    private void drawCenter(Canvas canvas) {
        canvas.save();
        if (this.mDrawableCenter == null) {
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_1);
        }
        int intrinsicWidth = this.mDrawableCenter.getIntrinsicWidth();
        int intrinsicHeight = this.mDrawableCenter.getIntrinsicHeight();
        Drawable drawable = this.mDrawableCenter;
        int i = this.mWidth;
        int i2 = intrinsicWidth / 2;
        int i3 = intrinsicHeight / 2;
        drawable.setBounds((i / 2) - i2, (i / 2) - i3, (i / 2) + i2, (i / 2) + i3);
        this.mDrawableCenter.draw(canvas);
        canvas.restore();
    }

    private void drawMinuteHand(Canvas canvas, float f) {
        canvas.save();
        int i = this.mWidth;
        canvas.rotate(f, i >> 1, i >> 1);
        if (this.mDrawableMinuteHand == null) {
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_1);
        }
        int intrinsicWidth = this.mDrawableMinuteHand.getIntrinsicWidth();
        int intrinsicHeight = this.mDrawableMinuteHand.getIntrinsicHeight();
        Drawable drawable = this.mDrawableMinuteHand;
        int i2 = this.mWidth;
        int i3 = intrinsicWidth / 2;
        int i4 = intrinsicHeight / 2;
        drawable.setBounds((i2 / 2) - i3, (i2 / 2) - i4, (i2 / 2) + i3, (i2 / 2) + i4);
        this.mDrawableMinuteHand.draw(canvas);
        canvas.restore();
    }

    private void drawHourHand(Canvas canvas, float f) {
        canvas.save();
        int i = this.mWidth;
        canvas.rotate(f, i >> 1, i >> 1);
        if (this.mDrawableHourHand == null) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_1);
        }
        int intrinsicWidth = this.mDrawableHourHand.getIntrinsicWidth();
        int intrinsicHeight = this.mDrawableHourHand.getIntrinsicHeight();
        Drawable drawable = this.mDrawableHourHand;
        int i2 = this.mWidth;
        int i3 = intrinsicWidth / 2;
        int i4 = intrinsicHeight / 2;
        drawable.setBounds((i2 / 2) - i3, (i2 / 2) - i4, (i2 / 2) + i3, (i2 / 2) + i4);
        this.mDrawableHourHand.draw(canvas);
        canvas.restore();
    }

    public void updateTime() {
        invalidate();
    }

    public void initClock(int i, boolean z) {
        this.mIsDefaultTheme = z;
        this.mClockPosition = i;
        if (this.mIsDefaultTheme) {
            initDefaultDial(i);
        } else {
            initGlobalDial();
        }
        invalidate();
    }

    private void initGlobalDial() {
        this.mDrawableHourHand = this.mContext.getResources().getDrawable(R.drawable.aod_clock_drawable_dial_hour);
        this.mDrawableMinuteHand = this.mContext.getResources().getDrawable(R.drawable.aod_clock_drawable_dial_minute);
        this.mDrawableCenter = this.mContext.getResources().getDrawable(R.drawable.aod_clock_drawable_dial_radius);
        setBackground(this.mContext.getResources().getDrawable(R.drawable.aod_clock_drawable_dial_bg));
    }

    private void initDefaultDial(int i) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "initDefaultDial: clockPosition is " + i);
        if (i == 0) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_1);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_1);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_1);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_1));
            return;
        }
        if (i == 1) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_2);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_2);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_2);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_2));
            return;
        }
        if (i == 2) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_3);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_3);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_3);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_3));
            return;
        }
        if (i == 3) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_4);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_4);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_4);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_4));
            return;
        }
        if (i == 4) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_5);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_5);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_5);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_5));
            return;
        }
        if (i != 5) {
            return;
        }
        this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_6);
        this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_6);
        this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_6);
        setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_6));
    }
}
