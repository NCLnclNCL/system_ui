package com.coloros.systemui.aod.aodclock.off.clock;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextClock;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.Arrays;
import java.util.Calendar;

/* JADX INFO: loaded from: classes2.dex */
public class DefaultClockView extends RelativeLayout {
    private static final int CLOCK_HEIGHT_OFFSET = 6;
    private static final int CLOCK_MAX_WIDTH = 300;
    private static final int CLOCK_SIZE = 10;
    private static final String TAG = "DefaultClockView";
    private Context mContext;
    private TextClock mCustomClockView;
    private RelativeLayout mDefaultHorizontal;
    private RelativeLayout mDefaultVertical;
    private LinearLayout mGlobalHorizontal;
    private LinearLayout mGlobalVertical;
    private int[] mHorizontalClock;
    private ImageView mHorizontalColon;
    private ImageView mHorizontalHourOne;
    private ImageView mHorizontalHourTwo;
    private ImageView mHorizontalMinuteOne;
    private ImageView mHorizontalMinuteTwo;
    private TextClock mHour;
    private int mHour1;
    private int mHour2;
    private boolean mIs24HourFormat;
    private boolean mIsSupportRamLessAod;
    private TextClock mMin;
    private int mMin1;
    private int mMin2;
    private boolean mShowSamllFontLanaguage;
    private int[] mVerticalClock;
    private ImageView mVerticalHourOne;
    private ImageView mVerticalHourTwo;
    private ImageView mVerticalMinuteOne;
    private ImageView mVerticalMinuteTwo;

    public DefaultClockView(Context context) {
        this(context, null);
    }

    public DefaultClockView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public DefaultClockView(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mContext = context;
        this.mIsSupportRamLessAod = AodFeatureOptions.isSupportRamLessAod();
        this.mIs24HourFormat = DateFormat.is24HourFormat(this.mContext, -2);
        LayoutInflater.from(context).inflate(R.layout.aod_off_clock_layout, (ViewGroup) this, true);
        TypedArray typedArrayObtainTypedArray = getResources().obtainTypedArray(R.array.aod_global_off_horizontal_drawable);
        TypedArray typedArrayObtainTypedArray2 = getResources().obtainTypedArray(R.array.aod_global_off_vertical_drawable);
        this.mHorizontalClock = new int[10];
        this.mVerticalClock = new int[10];
        for (int i2 = 0; i2 < 10; i2++) {
            this.mHorizontalClock[i2] = typedArrayObtainTypedArray.getResourceId(i2, -1);
            this.mVerticalClock[i2] = typedArrayObtainTypedArray2.getResourceId(i2, -1);
        }
        typedArrayObtainTypedArray.recycle();
        typedArrayObtainTypedArray2.recycle();
        initGlobalClock();
        initDefaultClock();
    }

    private void initGlobalClock() {
        this.mGlobalHorizontal = (LinearLayout) findViewById(R.id.aod_global_horizontal_clock_layout);
        this.mHorizontalHourOne = (ImageView) findViewById(R.id.aod_horizontal_clock_hour_1);
        this.mHorizontalHourTwo = (ImageView) findViewById(R.id.aod_horizontal_clock_hour_2);
        this.mHorizontalColon = (ImageView) findViewById(R.id.aod_horizontal_clock_colon);
        this.mHorizontalMinuteOne = (ImageView) findViewById(R.id.aod_horizontal_clock_min_1);
        this.mHorizontalMinuteTwo = (ImageView) findViewById(R.id.aod_horizontal_clock_min_2);
        this.mGlobalVertical = (LinearLayout) findViewById(R.id.aod_global_vertical_clock_layout);
        this.mVerticalHourOne = (ImageView) findViewById(R.id.aod_off_clock_hour_1);
        this.mVerticalHourTwo = (ImageView) findViewById(R.id.aod_off_clock_hour_2);
        this.mVerticalMinuteOne = (ImageView) findViewById(R.id.aod_off_clock_min_1);
        this.mVerticalMinuteTwo = (ImageView) findViewById(R.id.aod_off_clock_min_2);
    }

    private void initDefaultClock() {
        this.mDefaultHorizontal = (RelativeLayout) findViewById(R.id.aod_default_horizontal_clock_layout);
        this.mDefaultVertical = (RelativeLayout) findViewById(R.id.aod_default_vertical_clock_layout);
        this.mHour = (TextClock) findViewById(R.id.aod_off_digital_clock_hour);
        this.mMin = (TextClock) findViewById(R.id.aod_off_digital_clock_min);
        this.mCustomClockView = (TextClock) findViewById(R.id.aod_off_horizontal_clock);
        this.mHour.setShowCurrentUserTime(true);
        this.mMin.setShowCurrentUserTime(true);
        this.mCustomClockView.setShowCurrentUserTime(true);
        this.mHour.setTypeface(CommonUtils.getClockNumFont(this.mContext));
        this.mMin.setTypeface(CommonUtils.getClockNumFont(this.mContext));
        this.mCustomClockView.setTypeface(CommonUtils.getClockNumFont(this.mContext));
        this.mHour.setGravity(16);
        this.mMin.setGravity(16);
        this.mCustomClockView.setGravity(16);
        this.mShowSamllFontLanaguage = AodData.getInstance(this.mContext).isShowSamllFontLanaguage();
    }

    public void updateTime(boolean z, boolean z2) {
        if (z2) {
            this.mDefaultHorizontal.setVisibility(0);
            this.mDefaultVertical.setVisibility(0);
            this.mGlobalHorizontal.setVisibility(8);
            this.mGlobalVertical.setVisibility(8);
            updateDefaultClock(z);
            return;
        }
        this.mDefaultHorizontal.setVisibility(8);
        this.mDefaultVertical.setVisibility(8);
        this.mGlobalHorizontal.setVisibility(0);
        this.mGlobalVertical.setVisibility(0);
        updateGlobalClock(z);
    }

    private void updateDefaultClock(boolean z) {
        int i = R.dimen.aod_digital_clock_for_ramless_rm_mm;
        if (z) {
            this.mHour.setVisibility(8);
            this.mMin.setVisibility(8);
            if (this.mShowSamllFontLanaguage) {
                TextClock textClock = this.mCustomClockView;
                Resources resources = getResources();
                if (!this.mIsSupportRamLessAod) {
                    i = R.dimen.aod_digital_clock_for_rm_mm;
                }
                textClock.setHeight(resources.getDimensionPixelSize(i));
                this.mCustomClockView.setTextSize(1, this.mIsSupportRamLessAod ? 30.0f : 50.0f);
            }
            this.mCustomClockView.setVisibility(0);
            this.mCustomClockView.refresh();
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateTime: mCustomClockView is " + ((Object) this.mCustomClockView.getText()));
            return;
        }
        this.mCustomClockView.setVisibility(8);
        if (this.mShowSamllFontLanaguage) {
            this.mHour.setHeight(getResources().getDimensionPixelSize(this.mIsSupportRamLessAod ? R.dimen.aod_digital_clock_for_ramless_rm_mm : R.dimen.aod_digital_clock_for_rm_mm));
            TextClock textClock2 = this.mMin;
            Resources resources2 = getResources();
            if (!this.mIsSupportRamLessAod) {
                i = R.dimen.aod_digital_clock_for_rm_mm;
            }
            textClock2.setHeight(resources2.getDimensionPixelSize(i));
            this.mHour.setTextSize(1, this.mIsSupportRamLessAod ? 30.0f : 50.0f);
            this.mMin.setTextSize(1, this.mIsSupportRamLessAod ? 30.0f : 50.0f);
        }
        this.mHour.setVisibility(0);
        this.mMin.setVisibility(0);
        this.mHour.refresh();
        this.mMin.refresh();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateTime: mHour is " + ((Object) this.mHour.getText()) + " mMin is " + ((Object) this.mMin.getText()));
    }

    public int[] getClockPosition() {
        int[] locationOnScreen = this.mDefaultVertical.getLocationOnScreen();
        int[] iArr = {locationOnScreen[0], locationOnScreen[1], 300, this.mDefaultVertical.getHeight()};
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "getClockPosition: clockPosition " + Arrays.toString(iArr));
        return iArr;
    }

    private void updateGlobalClock(boolean z) {
        getTime();
        if (z) {
            this.mHorizontalColon.setVisibility(0);
            this.mHorizontalColon.setImageDrawable(getResources().getDrawable(R.drawable.aod_clock_drawable_horizontal_colon));
            updateGlobalHorizontalTime();
        } else {
            this.mHorizontalColon.setVisibility(8);
            updateGlobalVerticalTime();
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
        LogUtil.normal(LogUtil.TAG_AOD, TAG, ": Hour = " + this.mHour1 + " : " + this.mHour2 + " minute = " + this.mMin1 + " : " + this.mMin2);
    }

    private void updateGlobalHorizontalTime() {
        if (!this.mIs24HourFormat && this.mHour1 == 0) {
            this.mHorizontalHourOne.setVisibility(8);
        } else {
            this.mHorizontalHourOne.setVisibility(0);
            this.mHorizontalHourOne.setImageResource(this.mHorizontalClock[this.mHour1]);
        }
        this.mHorizontalHourTwo.setImageResource(this.mHorizontalClock[this.mHour2]);
        this.mHorizontalMinuteOne.setImageResource(this.mHorizontalClock[this.mMin1]);
        this.mHorizontalMinuteTwo.setImageResource(this.mHorizontalClock[this.mMin2]);
    }

    private void updateGlobalVerticalTime() {
        if (!this.mIs24HourFormat && this.mHour1 == 0) {
            this.mVerticalHourOne.setVisibility(8);
        } else {
            this.mVerticalHourOne.setVisibility(0);
            this.mVerticalHourOne.setImageResource(this.mVerticalClock[this.mHour1]);
        }
        this.mVerticalHourTwo.setImageResource(this.mVerticalClock[this.mHour2]);
        this.mVerticalMinuteOne.setImageResource(this.mVerticalClock[this.mMin1]);
        this.mVerticalMinuteTwo.setImageResource(this.mVerticalClock[this.mMin2]);
    }
}
