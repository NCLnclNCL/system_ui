package com.coloros.systemui.aod.aodclock.widget;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.helper.AodDrawableHelper;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class ClockStyleHorizontalOne extends LinearLayout {
    private static final String TAG = "ClockStyleHorizontalOne";
    private ImageView mClockColon;
    private ImageView mClockHour1;
    private ImageView mClockHour2;
    private ImageView mClockMinute1;
    private ImageView mClockMinute2;
    private int mCurClockMode;
    private int mDp19;
    private int mDp52;
    private int mDp53;
    private int mDp86;
    private int mHour1;
    private int mHour2;
    private boolean mIs24HourFormat;
    private int mMin1;
    private int mMin2;

    public ClockStyleHorizontalOne(@NonNull Context context) {
        this(context, null);
    }

    public ClockStyleHorizontalOne(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockStyleHorizontalOne(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        setOrientation(0);
        setLayoutDirection(0);
        setGravity(1);
        this.mIs24HourFormat = DateFormat.is24HourFormat(this.mContext, -2);
        initView();
    }

    private void initView() {
        this.mDp86 = (int) CommonUtils.dpToPixels(getContext(), 86.0f);
        this.mDp53 = (int) CommonUtils.dpToPixels(getContext(), 53.0f);
        this.mDp52 = (int) CommonUtils.dpToPixels(getContext(), 52.0f);
        this.mDp19 = (int) CommonUtils.dpToPixels(getContext(), 19.0f);
        this.mClockHour1 = new ImageView(this.mContext);
        addChild(this.mClockHour1);
        this.mClockHour2 = new ImageView(this.mContext);
        addChild(this.mClockHour2);
        this.mClockColon = new ImageView(this.mContext);
        this.mClockColon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        addChild(this.mClockColon);
        this.mClockMinute1 = new ImageView(this.mContext);
        addChild(this.mClockMinute1);
        this.mClockMinute2 = new ImageView(this.mContext);
        addChild(this.mClockMinute2);
    }

    private void addChild(ImageView imageView) {
        LinearLayout.LayoutParams layoutParams;
        if (imageView == this.mClockColon) {
            layoutParams = new LinearLayout.LayoutParams(this.mDp19, this.mDp86);
            layoutParams.topMargin = this.mDp53;
        } else {
            layoutParams = new LinearLayout.LayoutParams(this.mDp52, this.mDp86);
            layoutParams.topMargin = this.mDp53;
        }
        addView(imageView, layoutParams);
    }

    public void refreshTime(int i) {
        try {
            this.mCurClockMode = i;
            int i2 = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(3)));
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "refreshTime: position is " + i2);
            getTime();
            if (this.mClockHour1 != null) {
                if (!this.mIs24HourFormat && this.mHour1 == 0) {
                    this.mClockHour1.setVisibility(8);
                } else {
                    this.mClockHour1.setVisibility(0);
                    this.mClockHour1.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalOneClock().get(i2).get(this.mHour1).intValue());
                }
            }
            if (this.mClockHour2 != null) {
                this.mClockHour2.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalOneClock().get(i2).get(this.mHour2).intValue());
            }
            if (this.mClockMinute1 != null) {
                this.mClockMinute1.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalOneClock().get(i2).get(this.mMin1).intValue());
            }
            if (this.mClockMinute2 != null) {
                this.mClockMinute2.setImageResource(AodDrawableHelper.getInstance(this.mContext).getHorizontalOneClock().get(i2).get(this.mMin2).intValue());
            }
            setBackground(this.mContext.getResources().getDrawable(AodDrawableHelper.getInstance(this.mContext).getHorizontalOneBg().get(i2)));
            if (this.mClockColon != null) {
                this.mClockColon.setBackground(this.mContext.getResources().getDrawable(AodDrawableHelper.getInstance(this.mContext).getHorizontalOneColon().get(i2)));
            }
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, e.getMessage());
        }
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

    public void clear() {
        this.mClockHour1 = null;
        this.mClockHour2 = null;
        this.mClockColon = null;
        this.mClockMinute1 = null;
        this.mClockMinute2 = null;
    }

    public void refreshTimeByHourFormat() {
        boolean zIs24HourFormat = DateFormat.is24HourFormat(this.mContext, -2);
        if (this.mIs24HourFormat == zIs24HourFormat) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "refreshTimeByHourFormat: newIs24HourFormat==mIs24HourFormat ");
            return;
        }
        this.mIs24HourFormat = zIs24HourFormat;
        refreshTime(this.mCurClockMode);
        requestLayout();
    }
}
