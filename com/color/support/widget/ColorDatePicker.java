package com.color.support.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.CalendarView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.annotation.ColorInt;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDatePicker extends FrameLayout {
    private static final int A_LEAP_YEAR = 2020;
    private static final String DATE_FORMAT = "MM/dd/yyyy";
    private static final boolean DEFAULT_CALENDAR_VIEW_SHOWN = true;
    private static final boolean DEFAULT_ENABLED_STATE = true;
    private static final int DEFAULT_END_YEAR = 2100;
    private static final boolean DEFAULT_SPINNERS_SHOWN = true;
    private static final int DEFAULT_START_YEAR = 1900;
    private static final int HOURS_OF_HALF_DAY = 12;
    public static final int IGNORED_YEAR = Integer.MIN_VALUE;
    private static final String LOG_TAG = "ColorDatePicker";
    private static final int LONGPRESS_UPDATE_INTERVAL = 100;
    private static final String MD_FORMAT = "MM/dd";
    private static final int MONTH_LONGPRESS_UPDATE_INTERVAL = 200;
    private static final String TAG = "ColorDatePicker";
    private static char[] sOrderEn = {'d', 'M', 'y'};
    private Context mContext;
    private IncompleteDate mCurrentDate;
    private Locale mCurrentLocale;
    private final DateFormat mDateFormat;
    private Format mDayFormat;
    private final ColorNumberPicker mDaySpinner;
    private int mFocusColor;
    private boolean mIsEnabled;
    private Calendar mMaxDate;
    private Calendar mMinDate;
    private Format mMonthFormat;
    private final ColorNumberPicker mMonthSpinner;
    private int mNormalColor;
    private int mNumberOfMonths;
    private OnDateChangedListener mOnDateChangedListener;
    private String[] mShortMonths;
    private final LinearLayout mSpinners;
    private IncompleteDate mTempDate;
    private Format mYearFormat;
    private boolean mYearIgnorable;
    private final ColorNumberPicker mYearSpinner;

    public interface OnDateChangedListener {
        void onDateChanged(ColorDatePicker colorDatePicker, int i, int i2, int i3);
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

    public ColorDatePicker(Context context) {
        this(context, null);
    }

    public ColorDatePicker(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.oppoDatePickerStyle);
    }

    public ColorDatePicker(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mDateFormat = new SimpleDateFormat(DATE_FORMAT);
        this.mIsEnabled = true;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        this.mContext = context;
        setCurrentLocale(Locale.getDefault());
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorDatePicker, i, 0);
        boolean z = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorDatePicker_spinnerShown, true);
        boolean z2 = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorDatePicker_calendarViewShown, true);
        int i2 = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorDatePicker_beginYear, DEFAULT_START_YEAR);
        int i3 = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorDatePicker_endYear, DEFAULT_END_YEAR);
        String string = typedArrayObtainStyledAttributes.getString(R.styleable.ColorDatePicker_minDate);
        String string2 = typedArrayObtainStyledAttributes.getString(R.styleable.ColorDatePicker_maxDate);
        this.mShortMonths = getResources().getStringArray(R.array.color_solor_mounth);
        this.mNormalColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorDatePicker_calendarTextColor, -1);
        this.mFocusColor = typedArrayObtainStyledAttributes.getColor(R.styleable.ColorDatePicker_calendarSelectedTextColor, -1);
        int i4 = R.layout.oppo_date_picker;
        this.mYearIgnorable = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorDatePicker_colorYearIgnorable, false);
        typedArrayObtainStyledAttributes.recycle();
        ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(i4, (ViewGroup) this, true);
        ColorNumberPicker.OnValueChangeListener onValueChangeListener = new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.ColorDatePicker.1
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i5, int i6) {
                ColorDatePicker.this.mTempDate.setWith(ColorDatePicker.this.mCurrentDate);
                if (colorNumberPicker == ColorDatePicker.this.mDaySpinner) {
                    ColorDatePicker.this.mTempDate.set(5, i6);
                } else if (colorNumberPicker == ColorDatePicker.this.mMonthSpinner) {
                    ColorDatePicker.this.mTempDate.set(2, i6);
                } else if (colorNumberPicker == ColorDatePicker.this.mYearSpinner) {
                    ColorDatePicker.this.mTempDate.set(1, i6);
                } else {
                    throw new IllegalArgumentException();
                }
                ColorDatePicker colorDatePicker = ColorDatePicker.this;
                colorDatePicker.setDate(colorDatePicker.mTempDate);
                ColorDatePicker.this.updateSpinners();
                ColorDatePicker.this.updateCalendarView();
                ColorDatePicker.this.notifyDateChanged();
            }
        };
        this.mSpinners = (LinearLayout) findViewById(R.id.pickers);
        this.mYearFormat = new Format(R.string.color_year, "");
        this.mMonthFormat = new Format(R.string.color_month, "MONTH");
        this.mDayFormat = new Format(R.string.color_day, "");
        this.mDaySpinner = (ColorNumberPicker) findViewById(R.id.day);
        this.mDaySpinner.setOnLongPressUpdateInterval(100L);
        this.mDaySpinner.setOnValueChangedListener(onValueChangeListener);
        this.mMonthSpinner = (ColorNumberPicker) findViewById(R.id.month);
        this.mMonthSpinner.setMinValue(0);
        this.mMonthSpinner.setMaxValue(this.mNumberOfMonths - 1);
        this.mMonthSpinner.setOnLongPressUpdateInterval(200L);
        this.mMonthSpinner.setOnValueChangedListener(onValueChangeListener);
        this.mYearSpinner = (ColorNumberPicker) findViewById(R.id.year);
        this.mYearSpinner.setOnLongPressUpdateInterval(100L);
        this.mYearSpinner.setOnValueChangedListener(onValueChangeListener);
        this.mYearSpinner.setIgnorable(this.mYearIgnorable);
        updateSpinnerColor();
        if (!z && !z2) {
            setSpinnersShown(true);
        } else {
            setSpinnersShown(z);
            setCalendarViewShown(z2);
        }
        this.mTempDate.clear();
        if (TextUtils.isEmpty(string) || !parseDate(string, this.mTempDate.date)) {
            this.mTempDate.set(i2, 0, 1);
        }
        setMinDate(this.mTempDate.date.getTimeInMillis());
        this.mTempDate.clear();
        if (TextUtils.isEmpty(string2) || !parseDate(string2, this.mTempDate.date)) {
            this.mTempDate.set(i3, 11, 31);
        }
        setMaxDate(this.mTempDate.date.getTimeInMillis());
        this.mCurrentDate.setTimeInMillis(System.currentTimeMillis());
        init(this.mCurrentDate.get(1), this.mCurrentDate.get(2), this.mCurrentDate.get(5), null);
        reorderSpinners();
        if (this.mYearSpinner.isAccessibilityEnable()) {
            String string3 = context.getResources().getString(R.string.picker_talkback_tip);
            this.mYearSpinner.addTalkbackSuffix(string3);
            this.mMonthSpinner.addTalkbackSuffix(string3);
            this.mDaySpinner.addTalkbackSuffix(string3);
        }
    }

    private String formatDate() {
        return !this.mCurrentDate.isIncomplete ? DateUtils.formatDateTime(this.mContext, this.mCurrentDate.date.getTimeInMillis(), 20) : DateUtils.formatDateTime(this.mContext, this.mCurrentDate.date.getTimeInMillis(), 24);
    }

    public long getMinDate() {
        return this.mMinDate.getTimeInMillis();
    }

    public void setMinDate(long j) {
        this.mTempDate.setTimeInMillis(j);
        if (this.mTempDate.get(1) != this.mMinDate.get(1) || this.mTempDate.get(6) == this.mMinDate.get(6)) {
            this.mMinDate.setTimeInMillis(j);
            if (this.mCurrentDate.before(this.mMinDate)) {
                this.mCurrentDate.setTimeInMillis(this.mMinDate.getTimeInMillis());
                updateCalendarView();
            }
            updateSpinners();
        }
    }

    public long getMaxDate() {
        return this.mMaxDate.getTimeInMillis();
    }

    public void setMaxDate(long j) {
        this.mTempDate.setTimeInMillis(j);
        if (this.mTempDate.get(1) != this.mMaxDate.get(1) || this.mTempDate.get(6) == this.mMaxDate.get(6)) {
            this.mMaxDate.setTimeInMillis(j);
            if (this.mCurrentDate.after(this.mMaxDate)) {
                this.mCurrentDate.setTimeInMillis(this.mMaxDate.getTimeInMillis());
                updateCalendarView();
            }
            updateSpinners();
        }
    }

    @Override // android.view.View
    public void setBackground(Drawable drawable) {
        setBackgroundDrawable(drawable);
    }

    public void setBackground(int i) {
        setBackgroundDrawable(getContext().getResources().getDrawable(i));
    }

    public void setNormalColor(@ColorInt int i) {
        this.mNormalColor = i;
        updateSpinnerColor();
    }

    public void setFocusColor(@ColorInt int i) {
        this.mFocusColor = i;
        updateSpinnerColor();
    }

    private void updateSpinnerColor() {
        int i = this.mNormalColor;
        if (i != -1) {
            this.mDaySpinner.setPickerNormalColor(i);
            this.mMonthSpinner.setPickerNormalColor(this.mNormalColor);
            this.mYearSpinner.setPickerNormalColor(this.mNormalColor);
        }
        int i2 = this.mFocusColor;
        if (i2 != -1) {
            this.mDaySpinner.setPickerFocusColor(i2);
            this.mMonthSpinner.setPickerFocusColor(this.mFocusColor);
            this.mYearSpinner.setPickerFocusColor(this.mFocusColor);
        }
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
        accessibilityEvent.getText().add(formatDate());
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
        this.mMinDate = getCalendarForLocale(this.mMinDate, locale);
        this.mMaxDate = getCalendarForLocale(this.mMaxDate, locale);
        this.mCurrentDate = getCalendarForLocale(this.mCurrentDate, locale);
        this.mNumberOfMonths = this.mTempDate.getActualMaximum(2) + 1;
        this.mShortMonths = new String[this.mNumberOfMonths];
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
        int length = android.text.format.DateFormat.getDateFormatOrder(getContext()).length;
        if (Locale.getDefault().getLanguage().equals("en")) {
            char[] cArr = sOrderEn;
            this.mSpinners.removeAllViews();
            for (int i = 0; i < length; i++) {
                char c = cArr[i];
                if (c == 'M') {
                    this.mSpinners.addView(this.mMonthSpinner);
                } else if (c == 'd') {
                    this.mSpinners.addView(this.mDaySpinner);
                    this.mDaySpinner.setAlignPosition(2);
                } else if (c == 'y') {
                    this.mSpinners.addView(this.mYearSpinner);
                    this.mYearSpinner.setAlignPosition(1);
                } else {
                    throw new IllegalArgumentException();
                }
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

    private boolean parseDate(String str, Calendar calendar) {
        try {
            calendar.setTime(this.mDateFormat.parse(str));
            return true;
        } catch (ParseException unused) {
            return false;
        }
    }

    private boolean isNewDate(int i, int i2, int i3) {
        return (this.mCurrentDate.get(1) == i && this.mCurrentDate.get(2) == i2 && this.mCurrentDate.get(5) == i3) ? false : true;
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
        this.mCurrentDate.clampDate(this.mMinDate, this.mMaxDate);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSpinners() {
        this.mMonthSpinner.setFormatter(this.mMonthFormat);
        boolean z = false;
        if (this.mCurrentDate.get(1) == this.mMinDate.get(1) && this.mCurrentDate.get(1) != this.mMaxDate.get(1)) {
            this.mMonthSpinner.setMinValue(this.mMinDate.get(2));
            this.mMonthSpinner.setMaxValue(this.mMinDate.getActualMaximum(2));
            this.mMonthSpinner.setWrapSelectorWheel(this.mMinDate.get(2) == 0);
        } else if (this.mCurrentDate.get(1) != this.mMinDate.get(1) && this.mCurrentDate.get(1) == this.mMaxDate.get(1)) {
            this.mMonthSpinner.setMinValue(0);
            this.mMonthSpinner.setMaxValue(this.mMaxDate.get(2));
            this.mMonthSpinner.setWrapSelectorWheel(this.mMaxDate.get(2) == this.mMaxDate.getActualMaximum(2));
        } else if (this.mCurrentDate.get(1) == this.mMinDate.get(1) && this.mCurrentDate.get(1) == this.mMaxDate.get(1)) {
            this.mMonthSpinner.setMinValue(this.mMinDate.get(2));
            this.mMonthSpinner.setMaxValue(this.mMaxDate.get(2));
            this.mMonthSpinner.setWrapSelectorWheel(this.mMaxDate.get(2) == this.mMaxDate.getActualMaximum(2) && this.mMinDate.get(2) == 0);
        } else {
            this.mMonthSpinner.setMinValue(this.mCurrentDate.getActualMinimum(2));
            this.mMonthSpinner.setMaxValue(this.mCurrentDate.getActualMaximum(2));
            this.mMonthSpinner.setWrapSelectorWheel(true);
        }
        if (this.mCurrentDate.get(1) == this.mMinDate.get(1) && this.mCurrentDate.get(2) == this.mMinDate.get(2) && (this.mCurrentDate.get(1) != this.mMaxDate.get(1) || this.mCurrentDate.get(2) != this.mMaxDate.get(2))) {
            this.mDaySpinner.setMinValue(this.mMinDate.get(5));
            this.mDaySpinner.setMaxValue(this.mMinDate.getActualMaximum(5));
            this.mDaySpinner.setWrapSelectorWheel(this.mMinDate.get(5) == 1);
        } else if ((this.mCurrentDate.get(1) != this.mMinDate.get(1) || this.mCurrentDate.get(2) != this.mMinDate.get(2)) && this.mCurrentDate.get(1) == this.mMaxDate.get(1) && this.mCurrentDate.get(2) == this.mMaxDate.get(2)) {
            this.mDaySpinner.setMinValue(1);
            this.mDaySpinner.setMaxValue(this.mMaxDate.get(5));
            this.mDaySpinner.setWrapSelectorWheel(this.mMaxDate.get(5) == this.mMaxDate.getActualMaximum(5));
        } else if (this.mCurrentDate.get(1) == this.mMinDate.get(1) && this.mCurrentDate.get(2) == this.mMinDate.get(2) && this.mCurrentDate.get(1) == this.mMaxDate.get(1) && this.mCurrentDate.get(2) == this.mMaxDate.get(2)) {
            this.mDaySpinner.setMinValue(this.mMinDate.get(5));
            this.mDaySpinner.setMaxValue(this.mMaxDate.get(5));
            ColorNumberPicker colorNumberPicker = this.mDaySpinner;
            if (this.mMaxDate.get(5) == this.mMaxDate.getActualMaximum(5) && this.mMinDate.get(5) == 1) {
                z = true;
            }
            colorNumberPicker.setWrapSelectorWheel(z);
        } else {
            this.mDaySpinner.setMinValue(this.mCurrentDate.getActualMinimum(5));
            this.mDaySpinner.setMaxValue(this.mCurrentDate.getActualMaximum(5));
            this.mDaySpinner.setWrapSelectorWheel(true);
        }
        this.mYearSpinner.setMinValue(this.mMinDate.get(1));
        this.mYearSpinner.setMaxValue(this.mMaxDate.get(1));
        this.mYearSpinner.setWrapSelectorWheel(true);
        this.mYearSpinner.setFormatter(this.mYearFormat);
        this.mYearSpinner.setValue(this.mCurrentDate.get(1));
        this.mMonthSpinner.setValue(this.mCurrentDate.get(2));
        this.mDaySpinner.setValue(this.mCurrentDate.get(5));
        this.mDaySpinner.setFormatter(this.mDayFormat);
        if (this.mDaySpinner.getValue() > 27) {
            this.mDaySpinner.invalidate();
        }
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
            onDateChangedListener.onDateChanged(this, getYear(), getMonth(), getDayOfMonth());
        }
    }

    public OnDateChangedListener getOnDateChangedListener() {
        return this.mOnDateChangedListener;
    }

    public void setOnDateChangedListener(OnDateChangedListener onDateChangedListener) {
        this.mOnDateChangedListener = onDateChangedListener;
    }

    private static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.color.support.widget.ColorDatePicker.SavedState.1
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

    private static class IncompleteDate {
        private Calendar date;
        private boolean isIncomplete;

        public IncompleteDate(Locale locale) {
            this.date = Calendar.getInstance(locale);
        }

        public void setWith(IncompleteDate incompleteDate) {
            this.date.setTimeInMillis(incompleteDate.date.getTimeInMillis());
            this.isIncomplete = incompleteDate.isIncomplete;
        }

        public Date getTime() {
            return this.date.getTime();
        }

        public long getTimeInMillis() {
            return this.date.getTimeInMillis();
        }

        public void setTimeInMillis(long j) {
            this.date.setTimeInMillis(j);
            this.isIncomplete = false;
        }

        public int get(int i) {
            if (!this.isIncomplete) {
                return this.date.get(i);
            }
            if (i == 5) {
                return this.date.get(i);
            }
            if (i == 2) {
                return this.date.get(i);
            }
            if (i == 1) {
                return Integer.MIN_VALUE;
            }
            return this.date.get(i);
        }

        public void set(int i, int i2) {
            if (i != 1) {
                if (i != 2) {
                    if (i == 5) {
                        this.date.set(5, clampDay(i2));
                        return;
                    }
                    return;
                } else {
                    int i3 = this.date.get(1);
                    int i4 = this.date.get(5);
                    this.date.clear();
                    this.date.set(1, i3);
                    this.date.set(2, i2);
                    this.date.set(5, clampDay(i4));
                    return;
                }
            }
            if (i2 != Integer.MIN_VALUE) {
                this.isIncomplete = false;
                int i5 = this.date.get(2);
                int i6 = this.date.get(5);
                this.date.clear();
                this.date.set(1, i2);
                this.date.set(2, i5);
                this.date.set(5, clampDay(i6));
                return;
            }
            this.isIncomplete = true;
            int i7 = this.date.get(2);
            int i8 = this.date.get(5);
            this.date.clear();
            this.date.set(i, ColorDatePicker.A_LEAP_YEAR);
            this.date.set(2, i7);
            this.date.set(5, clampDay(i8));
        }

        public void set(int i, int i2, int i3) {
            set(1, i);
            set(2, i2);
            set(5, i3);
        }

        public void clear() {
            this.date.clear();
            this.isIncomplete = false;
        }

        public boolean before(Calendar calendar) {
            if (this.isIncomplete) {
                return false;
            }
            return this.date.before(calendar);
        }

        public boolean after(Calendar calendar) {
            if (this.isIncomplete) {
                return false;
            }
            return this.date.after(calendar);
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
                set(1, calendar.get(1));
                set(2, calendar.get(2));
                set(5, calendar.get(5));
            } else if (this.date.after(calendar2)) {
                set(1, calendar2.get(1));
                set(2, calendar2.get(2));
                set(5, calendar2.get(5));
            }
        }

        int clampDay(int i) {
            int actualMaximum = this.date.getActualMaximum(5);
            return i > actualMaximum ? actualMaximum : i;
        }
    }

    class Format implements ColorNumberPicker.Formatter {
        int mId;
        String mTag;

        Format(int i, String str) {
            this.mId = i;
            this.mTag = str;
        }

        @Override // com.color.support.widget.ColorNumberPicker.Formatter
        public String format(int i) {
            if (this.mTag.equals("MONTH")) {
                if (Locale.getDefault().getLanguage().equals("en")) {
                    return ColorDatePicker.this.mShortMonths[i];
                }
                return (i + 1) + ColorDatePicker.this.getResources().getString(this.mId);
            }
            return i + ColorDatePicker.this.getResources().getString(this.mId);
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
