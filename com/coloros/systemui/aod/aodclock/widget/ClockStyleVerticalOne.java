package com.coloros.systemui.aod.aodclock.widget;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.helper.AodDrawableHelper;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class ClockStyleVerticalOne extends ViewGroup {
    private static final String TAG = "ClockStyleVerticalOne";
    private ImageView mClockHour1;
    private ImageView mClockHour2;
    private ImageView mClockMinute1;
    private ImageView mClockMinute2;
    private int mCurClockMode;
    private int mDp68;
    private int mDp85;
    private int mDp9;
    private int mHour1;
    private int mHour2;
    private boolean mIs24HourFormat;
    private int mMin1;
    private int mMin2;

    public ClockStyleVerticalOne(@NonNull Context context) {
        this(context, null);
    }

    public ClockStyleVerticalOne(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockStyleVerticalOne(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIs24HourFormat = DateFormat.is24HourFormat(this.mContext, -2);
        initDimens();
        initViews();
        setLayoutDirection(3);
    }

    private void initDimens() {
        this.mDp68 = (int) CommonUtils.dpToPixels(getContext(), 68.0f);
        this.mDp85 = (int) CommonUtils.dpToPixels(getContext(), 85.0f);
        this.mDp9 = (int) CommonUtils.dpToPixels(getContext(), 9.0f);
    }

    private void initViews() {
        for (int i = 0; i < 4; i++) {
            ImageView imageView = new ImageView(getContext());
            ViewGroup.MarginLayoutParams marginLayoutParams = new ViewGroup.MarginLayoutParams(this.mDp68, this.mDp85);
            if (i < 2) {
                marginLayoutParams.topMargin = this.mDp9;
            }
            addView(imageView, marginLayoutParams);
            if (i == 0) {
                this.mClockHour1 = imageView;
            } else if (i == 1) {
                this.mClockHour2 = imageView;
            } else if (i == 2) {
                this.mClockMinute1 = imageView;
            } else if (i == 3) {
                this.mClockMinute2 = imageView;
            }
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        for (int i3 = 0; i3 < getChildCount(); i3++) {
            measureChild(getChildAt(i3), i, i2);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int i5;
        int i6;
        boolean z2 = !this.mIs24HourFormat && this.mHour1 == 0;
        int measuredWidth = (getMeasuredWidth() / 2) - this.mDp68;
        int measuredWidth2 = getMeasuredWidth() / 2;
        for (int i7 = 0; i7 < getChildCount(); i7++) {
            View childAt = getChildAt(i7);
            if (i7 == 0) {
                i5 = z2 ? 0 : measuredWidth;
                i6 = this.mDp9;
            } else if (i7 == 1) {
                i5 = (z2 && getLayoutDirection() == 0) ? measuredWidth : measuredWidth2;
                i6 = this.mDp9;
            } else if (i7 == 2) {
                i6 = this.mDp9 + this.mDp85;
                i5 = measuredWidth;
            } else if (i7 != 3) {
                i5 = 0;
                i6 = 0;
            } else {
                i6 = this.mDp9 + this.mDp85;
                i5 = measuredWidth2;
            }
            if (!z2 || i7 != 0) {
                childAt.layout(i5, i6, this.mDp68 + i5, this.mDp85 + i6);
            }
        }
    }

    @Override // android.view.ViewGroup
    public ViewGroup.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        return new ViewGroup.MarginLayoutParams(getContext(), attributeSet);
    }

    public void refreshTime(int i) {
        try {
            this.mCurClockMode = i;
            int i2 = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(3)));
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "refreshTime: position is " + i2);
            StringBuilder sb = new StringBuilder();
            sb.append("mClockHour1 null is ");
            sb.append(this.mClockHour1 == null);
            LogUtil.normal(LogUtil.TAG_AOD, TAG, sb.toString());
            getTime();
            if (this.mClockHour1 != null) {
                if (!this.mIs24HourFormat && this.mHour1 == 0) {
                    this.mClockHour1.setVisibility(8);
                } else {
                    this.mClockHour1.setVisibility(0);
                    this.mClockHour1.setImageResource(AodDrawableHelper.getInstance(this.mContext).getVerticalOneClock().get(i2).get(this.mHour1).intValue());
                }
            }
            if (this.mClockHour2 != null) {
                this.mClockHour2.setImageResource(AodDrawableHelper.getInstance(this.mContext).getVerticalOneClock().get(i2).get(this.mHour2).intValue());
            }
            if (this.mClockMinute1 != null) {
                this.mClockMinute1.setImageResource(AodDrawableHelper.getInstance(this.mContext).getVerticalOneClock().get(i2).get(this.mMin1).intValue());
            }
            if (this.mClockMinute2 != null) {
                this.mClockMinute2.setImageResource(AodDrawableHelper.getInstance(this.mContext).getVerticalOneClock().get(i2).get(this.mMin2).intValue());
            }
            setBackground(this.mContext.getResources().getDrawable(AodDrawableHelper.getInstance(this.mContext).getVerticalOneBg().get(i2)));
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

    public void clear() {
        this.mClockHour1 = null;
        this.mClockHour2 = null;
        this.mClockMinute1 = null;
        this.mClockMinute2 = null;
    }
}
