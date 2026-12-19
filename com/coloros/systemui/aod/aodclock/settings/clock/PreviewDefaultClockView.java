package com.coloros.systemui.aod.aodclock.settings.clock;

import android.content.Context;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextClock;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;

/* JADX INFO: loaded from: classes2.dex */
public class PreviewDefaultClockView extends ViewGroup {
    private static final String TAG = "DefaultClockView";
    private boolean mCurIsHorizontal;
    private TextClock mCustomClockView;
    private int mDp1;
    private int mDp17;
    private int mDp28;
    private int mDp50;
    private int mDp53;
    private int mDp56;
    private TextClock mHour;
    private boolean mIs24HourFormat;
    private TextClock mMin;

    public PreviewDefaultClockView(Context context) {
        this(context, null);
    }

    public PreviewDefaultClockView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public PreviewDefaultClockView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIs24HourFormat = DateFormat.is24HourFormat(this.mContext, -2);
        setLayoutDirection(3);
        initViews();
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
        int measuredWidth = getMeasuredWidth();
        int measuredHeight = getMeasuredHeight();
        View childAt = getChildAt(0);
        int measuredWidth2 = childAt.getMeasuredWidth();
        int measuredHeight2 = childAt.getMeasuredHeight();
        int i5 = (measuredWidth - measuredWidth2) / 2;
        int i6 = (measuredHeight - this.mDp28) - measuredHeight2;
        childAt.layout(i5, i6, measuredWidth2 + i5, measuredHeight2 + i6);
        View childAt2 = getChildAt(2);
        int measuredWidth3 = childAt2.getMeasuredWidth();
        int measuredHeight3 = childAt2.getMeasuredHeight();
        int i7 = (measuredWidth - measuredWidth3) / 2;
        int i8 = (measuredHeight - this.mDp17) - measuredHeight3;
        childAt2.layout(i7, i8, measuredWidth3 + i7, measuredHeight3 + i8);
        View childAt3 = getChildAt(1);
        int measuredWidth4 = childAt3.getMeasuredWidth();
        int measuredHeight4 = childAt3.getMeasuredHeight();
        if (getLayoutDirection() != 0) {
            i7 = (measuredWidth - i7) - measuredWidth4;
        }
        if (this.mIs24HourFormat) {
            i7 = (measuredWidth - measuredWidth4) / 2;
        }
        int i9 = (i8 - this.mDp1) - measuredHeight4;
        childAt3.layout(i7, i9, measuredWidth4 + i7, measuredHeight4 + i9);
    }

    @Override // android.view.ViewGroup
    public ViewGroup.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        return new ViewGroup.MarginLayoutParams(getContext(), attributeSet);
    }

    private void initViews() {
        this.mDp56 = getContext().getResources().getDimensionPixelSize(R.dimen.aod_horizontal_clock_font_size);
        this.mDp53 = getContext().getResources().getDimensionPixelSize(R.dimen.aod_digital_clock_font_size);
        this.mDp50 = (int) CommonUtils.dpToPixels(getContext(), 50.0f);
        this.mDp28 = getContext().getResources().getDimensionPixelSize(R.dimen.aod_horizontal_clock_margin_bottom);
        this.mDp17 = getContext().getResources().getDimensionPixelSize(R.dimen.aod_digital_clock_margin_bottom);
        this.mDp1 = (int) CommonUtils.dpToPixels(getContext(), 1.0f);
        this.mCustomClockView = new TextClock(getContext());
        addChild(this.mCustomClockView);
        this.mHour = new TextClock(getContext());
        addChild(this.mHour);
        this.mMin = new TextClock(getContext());
        addChild(this.mMin);
    }

    private void addChild(TextClock textClock) {
        textClock.setIncludeFontPadding(false);
        if (textClock == this.mCustomClockView) {
            textClock.setFormat12Hour("h:mm");
            textClock.setFormat24Hour("HH:mm");
            textClock.setTextSize(0, this.mDp56);
        } else if (textClock == this.mHour) {
            textClock.setFormat12Hour("h");
            textClock.setFormat24Hour("HH");
            textClock.setTextSize(0, this.mDp53);
        } else if (textClock == this.mMin) {
            textClock.setFormat12Hour("mm");
            textClock.setFormat24Hour("mm");
            textClock.setTextSize(0, this.mDp53);
        }
        textClock.setShowCurrentUserTime(true);
        textClock.setTextColor(-1);
        textClock.setTypeface(CommonUtils.getClockNumFont(this.mContext));
        textClock.setGravity(16);
        addView(textClock, new ViewGroup.MarginLayoutParams(-2, -2));
    }

    public void updateTime(boolean z) {
        try {
            this.mCurIsHorizontal = z;
            if (z) {
                this.mHour.setVisibility(8);
                this.mMin.setVisibility(8);
                if (CommonUtils.isMyMMLanguage()) {
                    this.mCustomClockView.setHeight(getContext().getResources().getDimensionPixelSize(R.dimen.aod_horizontal_clock_for_rm_mm));
                    this.mCustomClockView.setTextSize(0, this.mDp50);
                }
                this.mCustomClockView.setVisibility(0);
                this.mCustomClockView.refresh();
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateTime: mCustomClockView is " + ((Object) this.mCustomClockView.getText()));
                return;
            }
            this.mCustomClockView.setVisibility(8);
            if (CommonUtils.isMyMMLanguage()) {
                int dimensionPixelSize = getContext().getResources().getDimensionPixelSize(R.dimen.aod_digital_clock_for_rm_mm);
                this.mHour.setHeight(dimensionPixelSize);
                this.mMin.setHeight(dimensionPixelSize);
                this.mHour.setTextSize(0, this.mDp50);
                this.mMin.setTextSize(0, this.mDp50);
            }
            this.mHour.setVisibility(0);
            this.mMin.setVisibility(0);
            this.mHour.refresh();
            this.mMin.refresh();
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateTime: mHour is " + ((Object) this.mHour.getText()) + " mMin is " + ((Object) this.mMin.getText()));
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, e.getMessage());
        }
    }

    public void refreshTimeByHourFormat() {
        boolean zIs24HourFormat = DateFormat.is24HourFormat(this.mContext, -2);
        if (this.mIs24HourFormat == zIs24HourFormat) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "refreshTimeByHourFormat: newIs24HourFormat==mIs24HourFormat ");
            return;
        }
        this.mIs24HourFormat = zIs24HourFormat;
        updateTime(this.mCurIsHorizontal);
        requestLayout();
    }
}
