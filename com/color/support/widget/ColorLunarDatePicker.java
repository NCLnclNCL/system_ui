package com.color.support.widget;

import android.R;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.CalendarView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.color.support.util.ColorDarkModeUtil;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorLunarDatePicker extends FrameLayout {
    private static final int DAY_OF_REFRESH_SPINNER = 27;
    private static final boolean DEFAULT_CALENDAR_VIEW_SHOWN = true;
    private static final boolean DEFAULT_ENABLED_STATE = true;
    private static final int DEFAULT_END_DAY = 31;
    private static final int DEFAULT_END_HOUR = 23;
    private static final int DEFAULT_END_MINUTE = 59;
    private static final int DEFAULT_END_MONTH = 11;
    private static final int DEFAULT_END_YEAR = 2036;
    private static final boolean DEFAULT_SPINNERS_SHOWN = true;
    private static final int DEFAULT_START_YEAR = 1910;
    public static final int IGNORED_YEAR = Integer.MIN_VALUE;
    private static final int IGNORED_YEAR_MONTH_COUNT = 24;
    private static final int LEAPYEAR_MONTH_COUNT = 13;
    private static final int LONGPRESS_UPDATE_INTERVAL = 100;
    private static final int MONTH_LONGPRESS_UPDATE_INTERVAL = 200;
    private static final int NORMAL_MONTH_COUNT = 12;
    private static final int PICKER_CHILD_COUNT = 3;
    private static final String TAG = "ColorLunarDatePicker";
    private static String sLeapString;
    private IncompleteDate mCurrentDate;
    private Locale mCurrentLocale;
    private final ColorNumberPicker mDaySpinner;
    private boolean mIsEnabled;
    private final ColorNumberPicker mMonthSpinner;
    private int mNumberOfMonths;
    private OnDateChangedListener mOnDateChangedListener;
    private String[] mShortMonths;
    private final LinearLayout mSpinners;
    private IncompleteDate mTempDate;
    private boolean mYearIgnorable;
    private final ColorNumberPicker mYearSpinner;
    private static final String[] CHINESE_NUMBER = {"一", "二", "三", "四", "五", "六", "七", "八", "九", "十", "十一", "十二"};
    private static Calendar sMinDate = Calendar.getInstance();
    private static Calendar sMaxDate = Calendar.getInstance();

    public interface OnDateChangedListener {
        void onLunarDateChanged(ColorLunarDatePicker colorLunarDatePicker, int i, int i2, int i3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCalendarView() {
    }

    public CalendarView getCalendarView() {
        return null;
    }

    public boolean getCalendarViewShown() {
        return false;
    }

    public void setCalendarViewShown(boolean z) {
    }

    static {
        sMinDate.set(DEFAULT_START_YEAR, 2, 10, 0, 0);
        sMaxDate.set(DEFAULT_END_YEAR, 11, 31, 23, 59);
    }

    public ColorLunarDatePicker(Context context) {
        this(context, null);
    }

    public ColorLunarDatePicker(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.datePickerStyle);
    }

    public ColorLunarDatePicker(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mNumberOfMonths = 12;
        this.mIsEnabled = true;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        setCurrentLocale(Locale.getDefault());
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.ColorLunarDatePicker, i, 0);
        this.mYearIgnorable = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.ColorLunarDatePicker_colorYearIgnorable, false);
        typedArrayObtainStyledAttributes.recycle();
        int i2 = color.support.v7.appcompat.R.layout.oppo_lunar_date_picker;
        this.mShortMonths = getResources().getStringArray(color.support.v7.appcompat.R.array.color_lunar_mounth);
        ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(i2, (ViewGroup) this, true);
        sLeapString = getResources().getString(color.support.v7.appcompat.R.string.oppo_lunar_leap_string);
        ColorNumberPicker.OnValueChangeListener onValueChangeListener = new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.ColorLunarDatePicker.1
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i3, int i4) {
                ColorLunarDatePicker.this.mTempDate.setWith(ColorLunarDatePicker.this.mCurrentDate);
                ColorLunarUtil.calculateLunarByGregorian(ColorLunarDatePicker.this.mTempDate.get(1), ColorLunarDatePicker.this.mTempDate.get(2) + 1, ColorLunarDatePicker.this.mTempDate.get(5));
                if (colorNumberPicker == ColorLunarDatePicker.this.mDaySpinner) {
                    ColorLunarDatePicker.this.mTempDate.change(5, i3, i4);
                } else if (colorNumberPicker == ColorLunarDatePicker.this.mMonthSpinner) {
                    ColorLunarDatePicker.this.mTempDate.change(2, i3, i4);
                } else if (colorNumberPicker == ColorLunarDatePicker.this.mYearSpinner) {
                    ColorLunarDatePicker.this.mTempDate.change(1, i3, i4);
                } else {
                    throw new IllegalArgumentException();
                }
                ColorLunarDatePicker colorLunarDatePicker = ColorLunarDatePicker.this;
                colorLunarDatePicker.setDate(colorLunarDatePicker.mTempDate);
                ColorLunarDatePicker.this.updateSpinners();
                ColorLunarDatePicker.this.updateCalendarView();
                ColorLunarDatePicker.this.notifyDateChanged();
            }
        };
        this.mSpinners = (LinearLayout) findViewById(color.support.v7.appcompat.R.id.pickers);
        this.mDaySpinner = (ColorNumberPicker) findViewById(color.support.v7.appcompat.R.id.day);
        this.mDaySpinner.setOnLongPressUpdateInterval(100L);
        this.mDaySpinner.setOnValueChangedListener(onValueChangeListener);
        this.mMonthSpinner = (ColorNumberPicker) findViewById(color.support.v7.appcompat.R.id.month);
        this.mMonthSpinner.setMinValue(0);
        this.mMonthSpinner.setMaxValue(this.mNumberOfMonths - 1);
        this.mMonthSpinner.setDisplayedValues(this.mShortMonths);
        this.mMonthSpinner.setOnLongPressUpdateInterval(200L);
        this.mMonthSpinner.setOnValueChangedListener(onValueChangeListener);
        this.mYearSpinner = (ColorNumberPicker) findViewById(color.support.v7.appcompat.R.id.year);
        this.mYearSpinner.setOnLongPressUpdateInterval(100L);
        this.mYearSpinner.setOnValueChangedListener(onValueChangeListener);
        this.mYearSpinner.setIgnorable(this.mYearIgnorable);
        setSpinnersShown(true);
        setCalendarViewShown(true);
        this.mTempDate.clear();
        this.mTempDate.set(DEFAULT_START_YEAR, 0, 1);
        setMinDate(this.mTempDate.getTimeInMillis());
        this.mTempDate.clear();
        this.mTempDate.set(DEFAULT_END_YEAR, 11, 31, 23, 59);
        setMaxDate(this.mTempDate.getTimeInMillis());
        this.mCurrentDate.setTimeInMillis(System.currentTimeMillis());
        init(this.mCurrentDate.get(1), this.mCurrentDate.get(2), this.mCurrentDate.get(5), null);
        if (this.mYearSpinner.isAccessibilityEnable()) {
            String string = context.getResources().getString(color.support.v7.appcompat.R.string.picker_talkback_tip);
            this.mYearSpinner.addTalkbackSuffix(string);
            this.mMonthSpinner.addTalkbackSuffix(string);
            this.mDaySpinner.addTalkbackSuffix(string);
        }
    }

    private static String getLunarDateString2(IncompleteDate incompleteDate) {
        int[] iArrCalculateLunarByGregorian = ColorLunarUtil.calculateLunarByGregorian(incompleteDate.get(1), incompleteDate.get(2) + 1, incompleteDate.get(5));
        return getLunarDateString(iArrCalculateLunarByGregorian[0], iArrCalculateLunarByGregorian[1], iArrCalculateLunarByGregorian[2], iArrCalculateLunarByGregorian[3]);
    }

    @Deprecated
    public static String getLunarDateString(Calendar calendar) {
        int[] iArrCalculateLunarByGregorian = ColorLunarUtil.calculateLunarByGregorian(calendar.get(1), calendar.get(2) + 1, calendar.get(5));
        return getLunarDateString(iArrCalculateLunarByGregorian[0], iArrCalculateLunarByGregorian[1], iArrCalculateLunarByGregorian[2], iArrCalculateLunarByGregorian[3]);
    }

    private static String getLunarDateString(int i, int i2, int i3, int i4) {
        if (i != Integer.MIN_VALUE) {
            StringBuilder sb = new StringBuilder();
            sb.append(i);
            sb.append("年");
            sb.append(i4 == 0 ? sLeapString : "");
            sb.append(CHINESE_NUMBER[i2 - 1]);
            sb.append("月");
            sb.append(ColorLunarUtil.chineseStringOfALunarDay(i3));
            return sb.toString();
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(i4 == 0 ? sLeapString : "");
        sb2.append(CHINESE_NUMBER[i2 - 1]);
        sb2.append("月");
        sb2.append(ColorLunarUtil.chineseStringOfALunarDay(i3));
        return sb2.toString();
    }

    public long getMinDate() {
        return sMinDate.getTimeInMillis();
    }

    public void setMinDate(long j) {
        this.mTempDate.setTimeInMillis(j);
        if (this.mTempDate.get(1) == sMinDate.get(1) && this.mTempDate.get(6) != sMinDate.get(6)) {
            Log.w(TAG, "setMinDate failed!:" + this.mTempDate.get(1) + "<->" + sMinDate.get(1) + ":" + this.mTempDate.get(6) + "<->" + sMinDate.get(6));
            return;
        }
        sMinDate.setTimeInMillis(j);
        if (this.mCurrentDate.before(sMinDate)) {
            this.mCurrentDate.setTimeInMillis(sMinDate.getTimeInMillis());
            updateCalendarView();
        }
        updateSpinners();
    }

    public long getMaxDate() {
        return sMaxDate.getTimeInMillis();
    }

    public void setMaxDate(long j) {
        this.mTempDate.setTimeInMillis(j);
        if (this.mTempDate.get(1) == sMaxDate.get(1) && this.mTempDate.get(6) != sMaxDate.get(6)) {
            Log.w(TAG, "setMaxDate failed!:" + this.mTempDate.get(1) + "<->" + sMaxDate.get(1) + ":" + this.mTempDate.get(6) + "<->" + sMaxDate.get(6));
            return;
        }
        sMaxDate.setTimeInMillis(j);
        if (this.mCurrentDate.after(sMaxDate)) {
            this.mCurrentDate.setTimeInMillis(sMaxDate.getTimeInMillis());
            updateCalendarView();
        }
        updateSpinners();
    }

    @Override // android.view.View
    public boolean isEnabled() {
        return this.mIsEnabled;
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        if (this.mIsEnabled == z) {
            return;
        }
        super.setEnabled(z);
        this.mDaySpinner.setEnabled(z);
        this.mMonthSpinner.setEnabled(z);
        this.mYearSpinner.setEnabled(z);
        this.mIsEnabled = z;
    }

    @Override // android.view.View
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        onPopulateAccessibilityEvent(accessibilityEvent);
        return true;
    }

    @Override // android.view.View
    public void onPopulateAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        super.onPopulateAccessibilityEvent(accessibilityEvent);
        accessibilityEvent.getText().add(DateUtils.formatDateTime(getContext(), this.mCurrentDate.getTimeInMillis(), 20));
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        setCurrentLocale(configuration.locale);
    }

    public boolean getSpinnersShown() {
        return this.mSpinners.isShown();
    }

    public void setSpinnersShown(boolean z) {
        this.mSpinners.setVisibility(z ? 0 : 8);
    }

    private void setCurrentLocale(Locale locale) {
        if (locale.equals(this.mCurrentLocale)) {
            return;
        }
        this.mCurrentLocale = locale;
        this.mTempDate = getCalendarForLocale(this.mTempDate, locale);
        sMinDate = getCalendarForLocale(sMinDate, locale);
        sMaxDate = getCalendarForLocale(sMaxDate, locale);
        this.mCurrentDate = getCalendarForLocale(this.mCurrentDate, locale);
    }

    private IncompleteDate getCalendarForLocale(IncompleteDate incompleteDate, Locale locale) {
        if (incompleteDate == null) {
            return new IncompleteDate(locale);
        }
        IncompleteDate incompleteDate2 = new IncompleteDate(locale);
        if (!incompleteDate.isIncomplete) {
            incompleteDate2.setTimeInMillis(incompleteDate.getTimeInMillis());
        } else {
            incompleteDate2.setWith(incompleteDate);
        }
        return incompleteDate2;
    }

    private Calendar getCalendarForLocale(Calendar calendar, Locale locale) {
        if (calendar == null) {
            return Calendar.getInstance(locale);
        }
        long timeInMillis = calendar.getTimeInMillis();
        Calendar calendar2 = Calendar.getInstance(locale);
        calendar2.setTimeInMillis(timeInMillis);
        return calendar2;
    }

    private void reorderSpinners() {
        this.mSpinners.removeAllViews();
        char[] dateFormatOrder = DateFormat.getDateFormatOrder(getContext());
        int length = dateFormatOrder.length;
        for (int i = 0; i < length; i++) {
            char c = dateFormatOrder[i];
            if (c == 'M') {
                this.mSpinners.addView(this.mMonthSpinner);
                setImeOptions(this.mMonthSpinner, length, i);
            } else if (c == 'd') {
                this.mSpinners.addView(this.mDaySpinner);
                setImeOptions(this.mDaySpinner, length, i);
            } else if (c == 'y') {
                this.mSpinners.addView(this.mYearSpinner);
                setImeOptions(this.mYearSpinner, length, i);
            } else {
                throw new IllegalArgumentException();
            }
        }
    }

    public void updateDate(int i, int i2, int i3) {
        if (isNewDate(i, i2, i3)) {
            setDate(i, i2, i3);
            updateSpinners();
            updateCalendarView();
            notifyDateChanged();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchRestoreInstanceState(SparseArray<Parcelable> sparseArray) {
        dispatchThawSelfOnly(sparseArray);
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        return new SavedState(super.onSaveInstanceState(), getYear(), getMonth(), getDayOfMonth());
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable parcelable) {
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.getSuperState());
        setDate(savedState.mYear, savedState.mMonth, savedState.mDay);
        updateSpinners();
        updateCalendarView();
    }

    public void init(int i, int i2, int i3, OnDateChangedListener onDateChangedListener) {
        setDate(i, i2, i3);
        updateSpinners();
        updateCalendarView();
        this.mOnDateChangedListener = onDateChangedListener;
    }

    private boolean isNewDate(int i, int i2, int i3) {
        return (this.mCurrentDate.get(1) == i && this.mCurrentDate.get(2) == i3 && this.mCurrentDate.get(5) == i2) ? false : true;
    }

    private void setDate(int i, int i2, int i3) {
        this.mCurrentDate.set(i, i2, i3);
        clampDate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDate(IncompleteDate incompleteDate) {
        this.mCurrentDate.setWith(incompleteDate);
        clampDate();
    }

    private void clampDate() {
        this.mCurrentDate.clampDate(sMinDate, sMaxDate);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:32:0x0084  */
    /* JADX WARN: Code duplicated, block: B:33:0x00b2  */
    /* JADX WARN: Code duplicated, block: B:35:0x00bc  */
    /* JADX WARN: Code duplicated, block: B:36:0x00e7  */
    /* JADX WARN: Code duplicated, block: B:39:0x011a  */
    /* JADX WARN: Code duplicated, block: B:41:0x011d A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:42:0x011f  */
    /* JADX WARN: Code duplicated, block: B:43:0x0126  */
    /* JADX WARN: Code duplicated, block: B:45:0x0142 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:46:0x0144  */
    /* JADX WARN: Code duplicated, block: B:48:0x0147 A[LOOP:2: B:47:0x0145->B:48:0x0147, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:51:0x016e A[LOOP:3: B:50:0x016c->B:51:0x016e, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:53:0x018e  */
    /* JADX WARN: Code duplicated, block: B:56:0x01bd A[LOOP:1: B:55:0x01bb->B:56:0x01bd, LOOP_END] */
    /* JADX WARN: Instruction removed from duplicated block: B:43:0x0126, please report this as an issue */
    public void updateSpinners() {
        boolean z;
        int iDaysOfALunarMonth;
        String[] strArr;
        String[] strArr2;
        int i;
        int i2;
        int maxValue;
        int minValue;
        String[] strArr3;
        int i3;
        int i4;
        int i5 = this.mCurrentDate.get(1);
        int[] iArrCalculateLunarByGregorian = ColorLunarUtil.calculateLunarByGregorian(i5, this.mCurrentDate.get(2) + 1, this.mCurrentDate.get(5));
        int iLeapMonth = ColorLunarUtil.leapMonth(iArrCalculateLunarByGregorian[0]);
        int i6 = iArrCalculateLunarByGregorian[1];
        String lunarDateString2 = getLunarDateString2(this.mCurrentDate);
        if (iLeapMonth == 0 || ((i6 < iLeapMonth && iLeapMonth != 0) || (i6 == iLeapMonth && !lunarDateString2.contains(sLeapString)))) {
            i6--;
        }
        if (i5 == Integer.MIN_VALUE && iArrCalculateLunarByGregorian[3] == 0) {
            i6 += 12;
        }
        if (i5 == Integer.MIN_VALUE) {
            this.mNumberOfMonths = 24;
        } else {
            if (iLeapMonth != 0) {
                this.mNumberOfMonths = 13;
                z = true;
            } else {
                this.mNumberOfMonths = 12;
            }
            iDaysOfALunarMonth = ColorLunarUtil.daysOfALunarMonth(iArrCalculateLunarByGregorian[0], iArrCalculateLunarByGregorian[1]);
            if (iLeapMonth != 0 && i6 == iLeapMonth && lunarDateString2.contains(sLeapString)) {
                iDaysOfALunarMonth = ColorLunarUtil.daysOfLeapMonthInLunarYear(iArrCalculateLunarByGregorian[0]);
            }
            if (this.mCurrentDate.beforeOrEqual(sMinDate)) {
                this.mDaySpinner.setDisplayedValues(null);
                this.mDaySpinner.setMinValue(iArrCalculateLunarByGregorian[2]);
                this.mDaySpinner.setMaxValue(iDaysOfALunarMonth);
                this.mDaySpinner.setWrapSelectorWheel(false);
                this.mMonthSpinner.setDisplayedValues(null);
                this.mMonthSpinner.setMinValue(i6);
                this.mMonthSpinner.setMaxValue(this.mNumberOfMonths - 1);
                this.mMonthSpinner.setWrapSelectorWheel(false);
            } else if (this.mCurrentDate.afterOrEqual(sMaxDate)) {
                this.mDaySpinner.setDisplayedValues(null);
                this.mDaySpinner.setMinValue(1);
                this.mDaySpinner.setMaxValue(iArrCalculateLunarByGregorian[2]);
                this.mDaySpinner.setWrapSelectorWheel(false);
                this.mMonthSpinner.setDisplayedValues(null);
                this.mMonthSpinner.setMinValue(0);
                this.mMonthSpinner.setMaxValue(i6);
                this.mMonthSpinner.setWrapSelectorWheel(false);
            } else {
                this.mDaySpinner.setDisplayedValues(null);
                this.mDaySpinner.setMinValue(1);
                this.mDaySpinner.setMaxValue(iDaysOfALunarMonth);
                this.mDaySpinner.setWrapSelectorWheel(true);
                this.mMonthSpinner.setDisplayedValues(null);
                this.mMonthSpinner.setMinValue(0);
                this.mMonthSpinner.setMaxValue(this.mNumberOfMonths - 1);
                this.mMonthSpinner.setWrapSelectorWheel(true);
            }
            int i7 = this.mNumberOfMonths;
            strArr = new String[i7];
            strArr2 = new String[i7];
            if (i5 == Integer.MIN_VALUE) {
                for (i4 = 0; i4 < 24; i4++) {
                    if (i4 < 12) {
                        strArr[i4] = this.mShortMonths[i4];
                    } else {
                        strArr[i4] = sLeapString + this.mShortMonths[i4 - 12];
                    }
                }
            } else if (z) {
                i = 0;
                while (i < iLeapMonth) {
                    strArr2[i] = this.mShortMonths[i];
                    i++;
                }
                strArr2[iLeapMonth] = sLeapString + this.mShortMonths[iLeapMonth - 1];
                for (i2 = i + 1; i2 < 13; i2++) {
                    strArr2[i2] = this.mShortMonths[i2 - 1];
                }
                strArr = (String[]) Arrays.copyOfRange(strArr2, this.mMonthSpinner.getMinValue(), this.mMonthSpinner.getMaxValue() + 1);
            } else {
                strArr = (String[]) Arrays.copyOfRange(this.mShortMonths, this.mMonthSpinner.getMinValue(), this.mMonthSpinner.getMaxValue() + 1);
            }
            this.mMonthSpinner.setDisplayedValues(strArr);
            maxValue = this.mDaySpinner.getMaxValue();
            minValue = this.mDaySpinner.getMinValue();
            strArr3 = new String[(maxValue - minValue) + 1];
            for (i3 = minValue; i3 <= maxValue; i3++) {
                strArr3[i3 - minValue] = ColorLunarUtil.chineseStringOfALunarDay(i3);
            }
            this.mDaySpinner.setDisplayedValues(strArr3);
            int[] iArrCalculateLunarByGregorian2 = ColorLunarUtil.calculateLunarByGregorian(sMinDate.get(1), sMinDate.get(2) + 1, sMinDate.get(5));
            int i8 = sMaxDate.get(1);
            int i9 = sMaxDate.get(2) + 1;
            int[] iArrCalculateLunarByGregorian3 = ColorLunarUtil.calculateLunarByGregorian(i8, i9, i9);
            this.mYearSpinner.setMinValue(iArrCalculateLunarByGregorian2[0]);
            this.mYearSpinner.setMaxValue(iArrCalculateLunarByGregorian3[0]);
            this.mYearSpinner.setWrapSelectorWheel(true);
            this.mYearSpinner.setValue(iArrCalculateLunarByGregorian[0]);
            this.mMonthSpinner.setValue(i6);
            this.mDaySpinner.setValue(iArrCalculateLunarByGregorian[2]);
        }
        z = false;
        iDaysOfALunarMonth = ColorLunarUtil.daysOfALunarMonth(iArrCalculateLunarByGregorian[0], iArrCalculateLunarByGregorian[1]);
        if (iLeapMonth != 0) {
            iDaysOfALunarMonth = ColorLunarUtil.daysOfLeapMonthInLunarYear(iArrCalculateLunarByGregorian[0]);
        }
        if (this.mCurrentDate.beforeOrEqual(sMinDate)) {
            this.mDaySpinner.setDisplayedValues(null);
            this.mDaySpinner.setMinValue(iArrCalculateLunarByGregorian[2]);
            this.mDaySpinner.setMaxValue(iDaysOfALunarMonth);
            this.mDaySpinner.setWrapSelectorWheel(false);
            this.mMonthSpinner.setDisplayedValues(null);
            this.mMonthSpinner.setMinValue(i6);
            this.mMonthSpinner.setMaxValue(this.mNumberOfMonths - 1);
            this.mMonthSpinner.setWrapSelectorWheel(false);
        } else if (this.mCurrentDate.afterOrEqual(sMaxDate)) {
            this.mDaySpinner.setDisplayedValues(null);
            this.mDaySpinner.setMinValue(1);
            this.mDaySpinner.setMaxValue(iArrCalculateLunarByGregorian[2]);
            this.mDaySpinner.setWrapSelectorWheel(false);
            this.mMonthSpinner.setDisplayedValues(null);
            this.mMonthSpinner.setMinValue(0);
            this.mMonthSpinner.setMaxValue(i6);
            this.mMonthSpinner.setWrapSelectorWheel(false);
        } else {
            this.mDaySpinner.setDisplayedValues(null);
            this.mDaySpinner.setMinValue(1);
            this.mDaySpinner.setMaxValue(iDaysOfALunarMonth);
            this.mDaySpinner.setWrapSelectorWheel(true);
            this.mMonthSpinner.setDisplayedValues(null);
            this.mMonthSpinner.setMinValue(0);
            this.mMonthSpinner.setMaxValue(this.mNumberOfMonths - 1);
            this.mMonthSpinner.setWrapSelectorWheel(true);
        }
        int i10 = this.mNumberOfMonths;
        strArr = new String[i10];
        strArr2 = new String[i10];
        if (i5 == Integer.MIN_VALUE) {
            while (i4 < 24) {
                if (i4 < 12) {
                    strArr[i4] = this.mShortMonths[i4];
                } else {
                    strArr[i4] = sLeapString + this.mShortMonths[i4 - 12];
                }
            }
        } else if (z) {
            i = 0;
            while (i < iLeapMonth) {
                strArr2[i] = this.mShortMonths[i];
                i++;
            }
            strArr2[iLeapMonth] = sLeapString + this.mShortMonths[iLeapMonth - 1];
            while (i2 < 13) {
                strArr2[i2] = this.mShortMonths[i2 - 1];
            }
            strArr = (String[]) Arrays.copyOfRange(strArr2, this.mMonthSpinner.getMinValue(), this.mMonthSpinner.getMaxValue() + 1);
        } else {
            strArr = (String[]) Arrays.copyOfRange(this.mShortMonths, this.mMonthSpinner.getMinValue(), this.mMonthSpinner.getMaxValue() + 1);
        }
        this.mMonthSpinner.setDisplayedValues(strArr);
        maxValue = this.mDaySpinner.getMaxValue();
        minValue = this.mDaySpinner.getMinValue();
        strArr3 = new String[(maxValue - minValue) + 1];
        while (i3 <= maxValue) {
            strArr3[i3 - minValue] = ColorLunarUtil.chineseStringOfALunarDay(i3);
        }
        this.mDaySpinner.setDisplayedValues(strArr3);
        int[] iArrCalculateLunarByGregorian4 = ColorLunarUtil.calculateLunarByGregorian(sMinDate.get(1), sMinDate.get(2) + 1, sMinDate.get(5));
        int i11 = sMaxDate.get(1);
        int i12 = sMaxDate.get(2) + 1;
        int[] iArrCalculateLunarByGregorian5 = ColorLunarUtil.calculateLunarByGregorian(i11, i12, i12);
        this.mYearSpinner.setMinValue(iArrCalculateLunarByGregorian4[0]);
        this.mYearSpinner.setMaxValue(iArrCalculateLunarByGregorian5[0]);
        this.mYearSpinner.setWrapSelectorWheel(true);
        this.mYearSpinner.setValue(iArrCalculateLunarByGregorian[0]);
        this.mMonthSpinner.setValue(i6);
        this.mDaySpinner.setValue(iArrCalculateLunarByGregorian[2]);
    }

    public int getYear() {
        return this.mCurrentDate.get(1);
    }

    public int getMonth() {
        return this.mCurrentDate.get(2);
    }

    public int getDayOfMonth() {
        return this.mCurrentDate.get(5);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDateChanged() {
        sendAccessibilityEvent(4);
        OnDateChangedListener onDateChangedListener = this.mOnDateChangedListener;
        if (onDateChangedListener != null) {
            onDateChangedListener.onLunarDateChanged(this, getYear(), getMonth(), getDayOfMonth());
        }
    }

    private void setImeOptions(ColorNumberPicker colorNumberPicker, int i, int i2) {
        int i3 = i2 < i - 1 ? 5 : 6;
        if (colorNumberPicker.getChildCount() != 3) {
            Log.e(TAG, "spinner.getChildCount() != 3,It isn't init ok.return");
        } else {
            ((TextView) colorNumberPicker.getChildAt(1)).setImeOptions(i3);
        }
    }

    public int[] getLunarDate() {
        return ColorLunarUtil.calculateLunarByGregorian(this.mCurrentDate.get(1), this.mCurrentDate.get(2) + 1, this.mCurrentDate.get(5));
    }

    public boolean isLeapMonth(int i) {
        return i == ColorLunarUtil.leapMonth(this.mCurrentDate.get(1));
    }

    public int getLeapMonth() {
        return ColorLunarUtil.leapMonth(this.mCurrentDate.get(1));
    }

    public OnDateChangedListener getOnDateChangedListener() {
        return this.mOnDateChangedListener;
    }

    public void setOnDateChangedListener(OnDateChangedListener onDateChangedListener) {
        this.mOnDateChangedListener = onDateChangedListener;
    }

    static class IncompleteDate {
        static final int LEAP_MONTH_ADDED_VALUE = 12;
        private Calendar date;
        private int day;
        private int hour;
        private boolean isIncomplete;
        private int minute;
        private int month;
        private int year;

        IncompleteDate() {
            init(Calendar.getInstance());
        }

        IncompleteDate(Locale locale) {
            init(Calendar.getInstance(locale));
        }

        void init(Calendar calendar) {
            this.date = calendar;
            this.isIncomplete = false;
        }

        public void setWith(IncompleteDate incompleteDate) {
            this.date.setTimeInMillis(incompleteDate.date.getTimeInMillis());
            this.year = incompleteDate.year;
            this.month = incompleteDate.month;
            this.day = incompleteDate.day;
            this.hour = incompleteDate.hour;
            this.minute = incompleteDate.minute;
            this.isIncomplete = incompleteDate.isIncomplete;
        }

        public Date getTime() {
            return this.date.getTime();
        }

        long getTimeInMillis() {
            return this.date.getTimeInMillis();
        }

        void setTimeInMillis(long j) {
            this.date.setTimeInMillis(j);
            this.isIncomplete = false;
        }

        int get(int i) {
            if (!this.isIncomplete) {
                return this.date.get(i);
            }
            if (i == 5) {
                return this.day;
            }
            if (i == 2) {
                return this.month;
            }
            if (i == 1) {
                return this.year;
            }
            return this.date.get(i);
        }

        void set(int i, int i2, int i3) {
            if (i != Integer.MIN_VALUE) {
                this.date.set(1, i);
                this.date.set(2, i2);
                this.date.set(5, i3);
                this.isIncomplete = false;
                return;
            }
            this.year = Integer.MIN_VALUE;
            this.month = i2;
            this.day = i3;
            this.isIncomplete = true;
        }

        void set(int i, int i2, int i3, int i4, int i5) {
            if (i != Integer.MIN_VALUE) {
                this.date.set(1, i);
                this.date.set(2, i2);
                this.date.set(5, i3);
                this.date.set(11, i4);
                this.date.set(12, i5);
                this.isIncomplete = false;
                return;
            }
            this.year = Integer.MIN_VALUE;
            this.month = i2;
            this.day = i3;
            this.hour = i4;
            this.minute = i5;
            this.isIncomplete = true;
        }

        void clear() {
            this.date.clear();
            this.year = 0;
            this.month = 0;
            this.day = 0;
            this.hour = 0;
            this.minute = 0;
            this.isIncomplete = false;
        }

        void add(int i, int i2) {
            if (!this.isIncomplete) {
                this.date.add(i, i2);
            } else if (i == 5) {
                this.day += i2;
            } else if (i == 2) {
                this.month += i2;
            }
        }

        boolean before(Calendar calendar) {
            if (this.isIncomplete) {
                return false;
            }
            return this.date.before(calendar);
        }

        public boolean beforeOrEqual(Calendar calendar) {
            if (this.isIncomplete) {
                return false;
            }
            return this.date.before(calendar) || this.date.equals(calendar);
        }

        boolean after(Calendar calendar) {
            if (this.isIncomplete) {
                return false;
            }
            return this.date.after(calendar);
        }

        public boolean afterOrEqual(Calendar calendar) {
            if (this.isIncomplete) {
                return false;
            }
            return this.date.after(calendar) || this.date.equals(calendar);
        }

        int getActualMinimum(int i) {
            return this.date.getActualMinimum(i);
        }

        int getActualMaximum(int i) {
            return this.date.getActualMaximum(i);
        }

        void clampDate(Calendar calendar, Calendar calendar2) {
            if (this.isIncomplete) {
                return;
            }
            if (this.date.before(calendar)) {
                setTimeInMillis(calendar.getTimeInMillis());
            } else if (this.date.after(calendar2)) {
                setTimeInMillis(calendar2.getTimeInMillis());
            }
        }

        public void change(int i, int i2, int i3) {
            boolean z = true;
            int[] iArrCalculateLunarByGregorian = ColorLunarUtil.calculateLunarByGregorian(get(1), get(2) + 1, get(5));
            if (i == 5) {
                if (this.isIncomplete) {
                    this.day = i3;
                    return;
                }
                if (i2 > 27 && i3 == 1) {
                    this.date.add(5, 1 - i2);
                    return;
                } else if (i2 == 1 && i3 > 27) {
                    this.date.add(5, i3 - 1);
                    return;
                } else {
                    this.date.add(5, i3 - i2);
                    return;
                }
            }
            boolean z2 = false;
            z2 = false;
            if (i == 2) {
                if (!this.isIncomplete) {
                    int i4 = i3 + 1;
                    int iLeapMonth = ColorLunarUtil.leapMonth(iArrCalculateLunarByGregorian[0]);
                    if (iLeapMonth == 0 || i4 <= iLeapMonth) {
                        z = false;
                    } else if (i4 == iLeapMonth + 1) {
                        i4 = iLeapMonth;
                    } else {
                        i4--;
                        z = false;
                    }
                    Date dateLunarToSolar = ColorLunarUtil.lunarToSolar(iArrCalculateLunarByGregorian[0], i4, ColorLunarUtil.clampDay(iArrCalculateLunarByGregorian[0], i4, iArrCalculateLunarByGregorian[2], z), z);
                    if (dateLunarToSolar != null) {
                        setTimeInMillis(dateLunarToSolar.getTime());
                        return;
                    }
                    return;
                }
                this.month = i3;
                return;
            }
            if (i == 1) {
                if (!this.isIncomplete && i3 != Integer.MIN_VALUE) {
                    setWith(ColorLunarUtil.changeALunarYear(i3, iArrCalculateLunarByGregorian[1], iArrCalculateLunarByGregorian[2], iArrCalculateLunarByGregorian[3]));
                    return;
                }
                if (!this.isIncomplete && i3 == Integer.MIN_VALUE) {
                    this.isIncomplete = true;
                    this.year = i3;
                    this.month = (iArrCalculateLunarByGregorian[1] - 1) + (iArrCalculateLunarByGregorian[3] != 1 ? 12 : 0);
                    this.day = iArrCalculateLunarByGregorian[2];
                    this.hour = this.date.get(11);
                    this.minute = this.date.get(12);
                    return;
                }
                if (this.isIncomplete && i3 != Integer.MIN_VALUE) {
                    this.isIncomplete = false;
                    this.year = i3;
                    int i5 = this.month;
                    int i6 = (i5 % 12) + 1;
                    if (i5 / 12 > 0 && ColorLunarUtil.leapMonth(this.year) == i6) {
                        z2 = true;
                    }
                    this.day = ColorLunarUtil.clampDay(this.year, i6, this.day, z2);
                    Date dateLunarToSolar2 = ColorLunarUtil.lunarToSolar(this.year, i6, this.day, z2);
                    if (dateLunarToSolar2 != null) {
                        setTimeInMillis(dateLunarToSolar2.getTime());
                        return;
                    }
                    return;
                }
                this.year = i3;
            }
        }
    }

    private static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.color.support.widget.ColorLunarDatePicker.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel parcel) {
                return new SavedState(parcel);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int i) {
                return new SavedState[i];
            }
        };
        private final int mDay;
        private final int mMonth;
        private final int mYear;

        private SavedState(Parcelable parcelable, int i, int i2, int i3) {
            super(parcelable);
            this.mYear = i;
            this.mMonth = i2;
            this.mDay = i3;
        }

        private SavedState(Parcel parcel) {
            super(parcel);
            this.mYear = parcel.readInt();
            this.mMonth = parcel.readInt();
            this.mDay = parcel.readInt();
        }

        @Override // android.view.View.BaseSavedState, android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel parcel, int i) {
            super.writeToParcel(parcel, i);
            parcel.writeInt(this.mYear);
            parcel.writeInt(this.mMonth);
            parcel.writeInt(this.mDay);
        }
    }

    public void scrollForceFinished() {
        ColorNumberPicker colorNumberPicker = this.mDaySpinner;
        if (colorNumberPicker != null) {
            colorNumberPicker.scrollForceFinished();
        }
        ColorNumberPicker colorNumberPicker2 = this.mMonthSpinner;
        if (colorNumberPicker2 != null) {
            colorNumberPicker2.scrollForceFinished();
        }
        ColorNumberPicker colorNumberPicker3 = this.mYearSpinner;
        if (colorNumberPicker3 != null) {
            colorNumberPicker3.scrollForceFinished();
        }
    }
}
