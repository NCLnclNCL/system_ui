package com.coloros.systemui.aod.aodclock.widget;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.helper.AodDrawableHelper;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class ClockStyleHorizontalTwo extends BaseDigitalView {
    private static final String TAG = "ClockStyleHorizontalTwo";
    private ImageView mClockColon;
    private ImageView mClockHour1;
    private ImageView mClockHour2;
    private ImageView mClockMinute1;
    private ImageView mClockMinute2;
    private int mHour1;
    private int mHour2;
    private boolean mIs24HourFormat;
    private FrameLayout mLayoutBg;
    private int mMin1;
    private int mMin2;

    public ClockStyleHorizontalTwo(@NonNull Context context) {
        this(context, null);
    }

    public ClockStyleHorizontalTwo(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockStyleHorizontalTwo(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIs24HourFormat = DateFormat.is24HourFormat(this.mContext, -2);
        LayoutInflater.from(context).inflate(R.layout.aod_clock_horizontal_two, (ViewGroup) this, true);
        initView();
    }

    private void initView() {
        this.mLayoutBg = (FrameLayout) findViewById(R.id.aod_clock_horizontal_two_bg);
        this.mClockHour1 = (ImageView) findViewById(R.id.aod_clock_horizontal_two_hour_1);
        this.mClockHour2 = (ImageView) findViewById(R.id.aod_clock_horizontal_two_hour_2);
        this.mClockColon = (ImageView) findViewById(R.id.aod_horizontal_two_colon);
        this.mClockMinute1 = (ImageView) findViewById(R.id.aod_clock_horizontal_two_minute_1);
        this.mClockMinute2 = (ImageView) findViewById(R.id.aod_clock_horizontal_two_minute_2);
    }

    public void refreshTime(int i) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "refreshTime: clockMode is " + i);
        int i2 = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(3)));
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "refreshTime: position is " + i2);
        getTime();
        if (!this.mIs24HourFormat && this.mHour1 == 0) {
            this.mClockHour1.setVisibility(8);
        } else {
            this.mClockHour1.setVisibility(0);
            this.mClockHour1.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalTwoClock().get(i2).get(this.mHour1).intValue());
        }
        this.mClockHour2.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalTwoClock().get(i2).get(this.mHour2).intValue());
        this.mClockMinute1.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalTwoClock().get(i2).get(this.mMin1).intValue());
        this.mClockMinute2.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalTwoClock().get(i2).get(this.mMin2).intValue());
        this.mLayoutBg.setBackground(this.mContext.getResources().getDrawable(AodDrawableHelper.getInstance(this.mContext).getHorizontalTwoBg().get(i2)));
        this.mClockColon.setBackground(this.mContext.getResources().getDrawable(AodDrawableHelper.getInstance(this.mContext).getHorizontalTwoColon().get(i2)));
    }

    private void getTime() {
        int i;
        if (this.mIs24HourFormat) {
            i = Calendar.getInstance().get(11);
        } else {
            i = Calendar.getInstance().get(10);
            if (i == 0) {
                i = 12;
            }
        }
        this.mHour1 = i / 10;
        this.mHour2 = i % 10;
        int i2 = Calendar.getInstance().get(12);
        this.mMin1 = i2 / 10;
        this.mMin2 = i2 % 10;
    }
}
