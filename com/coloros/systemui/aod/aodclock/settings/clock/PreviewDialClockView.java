package com.coloros.systemui.aod.aodclock.settings.clock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.R;
import java.util.Calendar;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes2.dex */
public class PreviewDialClockView extends View {
    private int mClockType;
    private PaintFlagsDrawFilter mDrawFilter;
    private Drawable mDrawableCenter;
    private Drawable mDrawableHourHand;
    private Drawable mDrawableMinuteHand;
    private final BroadcastReceiver mIntentReceiver;
    private Calendar mTime;
    private TimeZone mTimeZone;
    private int mWidth;

    public PreviewDialClockView(Context context) {
        this(context, null);
    }

    public PreviewDialClockView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public PreviewDialClockView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIntentReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.aodclock.settings.clock.PreviewDialClockView.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (PreviewDialClockView.this.mTimeZone == null && "android.intent.action.TIMEZONE_CHANGED".equals(intent.getAction())) {
                    String stringExtra = intent.getStringExtra("time-zone");
                    PreviewDialClockView.this.mTime = Calendar.getInstance(TimeZone.getTimeZone(stringExtra));
                }
                PreviewDialClockView.this.onTimeChanged();
            }
        };
        this.mDrawFilter = new PaintFlagsDrawFilter(0, 3);
        this.mWidth = Math.min(context.getResources().getDisplayMetrics().widthPixels, context.getResources().getDisplayMetrics().heightPixels);
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.TIME_TICK");
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        getContext().registerReceiver(this.mIntentReceiver, intentFilter);
        TimeZone timeZone = this.mTimeZone;
        if (timeZone == null) {
            timeZone = TimeZone.getDefault();
        }
        this.mTime = Calendar.getInstance(timeZone);
        onTimeChanged();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        getContext().unregisterReceiver(this.mIntentReceiver);
    }

    public void onTimeChanged() {
        invalidate();
    }

    public void setTimeZone(String str) {
        this.mTimeZone = TimeZone.getTimeZone(str);
        this.mTime.setTimeZone(this.mTimeZone);
        onTimeChanged();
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
        int i3 = this.mClockType;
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
        Drawable drawable = this.mDrawableCenter;
        if (drawable != null) {
            int intrinsicWidth = drawable.getIntrinsicWidth();
            int intrinsicHeight = this.mDrawableCenter.getIntrinsicHeight();
            Drawable drawable2 = this.mDrawableCenter;
            int i = this.mWidth;
            int i2 = intrinsicWidth / 2;
            int i3 = intrinsicHeight / 2;
            drawable2.setBounds((i / 2) - i2, (i / 2) - i3, (i / 2) + i2, (i / 2) + i3);
            this.mDrawableCenter.draw(canvas);
        }
        canvas.restore();
    }

    private void drawMinuteHand(Canvas canvas, float f) {
        canvas.save();
        int i = this.mWidth;
        canvas.rotate(f, i / 2, i / 2);
        if (this.mDrawableMinuteHand == null) {
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_1);
        }
        Drawable drawable = this.mDrawableMinuteHand;
        if (drawable != null) {
            int intrinsicWidth = drawable.getIntrinsicWidth();
            int intrinsicHeight = this.mDrawableMinuteHand.getIntrinsicHeight();
            Drawable drawable2 = this.mDrawableMinuteHand;
            int i2 = this.mWidth;
            int i3 = intrinsicWidth / 2;
            int i4 = intrinsicHeight / 2;
            drawable2.setBounds((i2 / 2) - i3, (i2 / 2) - i4, (i2 / 2) + i3, (i2 / 2) + i4);
            this.mDrawableMinuteHand.draw(canvas);
        }
        canvas.restore();
    }

    private void drawHourHand(Canvas canvas, float f) {
        canvas.save();
        int i = this.mWidth;
        canvas.rotate(f, i / 2, i / 2);
        if (this.mDrawableHourHand == null) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_1);
        }
        Drawable drawable = this.mDrawableHourHand;
        if (drawable != null) {
            int intrinsicWidth = drawable.getIntrinsicWidth();
            int intrinsicHeight = this.mDrawableHourHand.getIntrinsicHeight();
            Drawable drawable2 = this.mDrawableHourHand;
            int i2 = this.mWidth;
            int i3 = intrinsicWidth / 2;
            int i4 = intrinsicHeight / 2;
            drawable2.setBounds((i2 / 2) - i3, (i2 / 2) - i4, (i2 / 2) + i3, (i2 / 2) + i4);
            this.mDrawableHourHand.draw(canvas);
        }
        canvas.restore();
    }

    public void updateClock(int i, boolean z) {
        this.mClockType = i;
        if (i == 0) {
            if (z) {
                this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_hour_1);
                this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_minute_1);
                this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_radius_1);
                setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_little_bg_1));
                return;
            }
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_1);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_1);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_1);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_1));
            return;
        }
        if (i == 1) {
            if (z) {
                this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_hour_2);
                this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_minute_2);
                this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_radius_2);
                setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_little_bg_2));
                return;
            }
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_2);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_2);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_2);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_2));
            return;
        }
        if (i == 2) {
            if (z) {
                this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_hour_3);
                this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_minute_3);
                this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_radius_3);
                setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_little_bg_3));
                return;
            }
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_3);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_3);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_3);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_3));
            return;
        }
        if (i == 3) {
            if (z) {
                this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_hour_4);
                this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_minute_4);
                this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_radius_4);
                setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_little_bg_4));
                return;
            }
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_4);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_4);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_4);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_4));
            return;
        }
        if (i == 4) {
            if (z) {
                this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_hour_5);
                this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_minute_5);
                this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_radius_5);
                setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_little_bg_5));
                return;
            }
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_5);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_5);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_5);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_5));
            return;
        }
        if (i != 5) {
            return;
        }
        if (z) {
            this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_hour_6);
            this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_minute_6);
            this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_little_radius_6);
            setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_little_bg_6));
            return;
        }
        this.mDrawableHourHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_hour_6);
        this.mDrawableMinuteHand = this.mContext.getDrawable(R.drawable.aod_clock_dial_minute_6);
        this.mDrawableCenter = this.mContext.getDrawable(R.drawable.aod_clock_dial_radius_6);
        setBackground(this.mContext.getDrawable(R.drawable.aod_clock_dial_bg_6));
    }

    public void clear() {
        this.mDrawableHourHand = null;
        this.mDrawableMinuteHand = null;
        this.mDrawableCenter = null;
    }
}
