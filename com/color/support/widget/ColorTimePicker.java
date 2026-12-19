package com.color.support.widget;

import android.content.Context;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTimePicker extends FrameLayout {
    private static final int HOURS_OF_A_DAY = 23;
    private static final int HOURS_OF_HALF_DAY = 12;
    private static final int LEAPYEAR_STEP_FOUR = 4;
    private static final int LEAPYEAR_STEP_FOUR_HUN = 400;
    private static final int LEAPYEAR_STEP_HUN = 100;
    private static final long MILLISECOND_A_DAY = 86400000;
    private static final int MINUTES_OF_A_HOUR = 59;
    private static final int MINUTES_STEP = 5;
    private static final int START_YEAR = 1900;
    private static final String TAG = "ColorTimePicker";
    private static final int TOTAL_YEAR = 100;
    private static final int YEAR_AMOUNT_LEAP = 366;
    private static final int YEAR_AMOUNT_NOT_LEAP = 365;
    private int mAmPm;
    private Calendar mCalendar;
    private Context mContext;
    private String[] mDateNamesTemp;
    private Calendar mDefaultCalendar;
    private Date mEndDate;
    private boolean mIsMinuteFiveStep;
    private OnTimeChangeListener mOnTimeChangeListener;
    private SimpleDateFormat mOutformatter;
    private ColorNumberPicker mPickerAmPm;
    private ColorNumberPicker mPickerDate;
    private ColorNumberPicker mPickerHour;
    private ColorNumberPicker mPickerMinute;
    private long mStartTime;
    private String[] mTextAMPM;
    private String[] mTextDates;
    private String mTextDay;
    private String mTextToday;
    private Calendar mTodayCalendar;
    private int mTodayDate;
    private int mTodayIndex;
    private int mTodayMonth;
    private int mTodayYear;

    public interface OnTimeChangeListener {
        void onTimeChange(View view, Calendar calendar);
    }

    public void setOnTimeChangeListener(OnTimeChangeListener onTimeChangeListener) {
        this.mOnTimeChangeListener = onTimeChangeListener;
    }

    public ColorTimePicker(Context context) {
        this(context, null);
    }

    public ColorTimePicker(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorTimePicker(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mTodayIndex = -1;
        this.mAmPm = -1;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        this.mContext = context;
        this.mTextAMPM = this.mContext.getResources().getStringArray(R.array.oppo_time_picker_ampm);
        this.mTextToday = this.mContext.getResources().getString(R.string.color_time_picker_today);
        this.mTextDay = this.mContext.getResources().getString(R.string.color_time_picker_day);
        this.mCalendar = Calendar.getInstance();
        this.mTodayCalendar = Calendar.getInstance();
        this.mTodayYear = this.mTodayCalendar.get(1);
        this.mTodayMonth = this.mTodayCalendar.get(2);
        this.mTodayDate = this.mTodayCalendar.get(5);
        this.mOutformatter = new SimpleDateFormat("yyyy MMM dd" + this.mTextDay + " E", Locale.getDefault());
        ViewGroup viewGroup = (ViewGroup) LayoutInflater.from(this.mContext).inflate(R.layout.color_time_picker, (ViewGroup) this, true);
        this.mPickerDate = (ColorNumberPicker) viewGroup.findViewById(R.id.color_time_picker_date);
        this.mPickerHour = (ColorNumberPicker) viewGroup.findViewById(R.id.color_time_picker_hour);
        this.mPickerMinute = (ColorNumberPicker) viewGroup.findViewById(R.id.color_time_picker_minute);
        this.mPickerAmPm = (ColorNumberPicker) viewGroup.findViewById(R.id.color_time_picker_ampm);
        reorderSpinners();
        if (this.mPickerHour.isAccessibilityEnable()) {
            String string = context.getResources().getString(R.string.picker_talkback_tip);
            ColorNumberPicker colorNumberPicker = this.mPickerDate;
            if (colorNumberPicker != null) {
                colorNumberPicker.addTalkbackSuffix(string);
            }
            ColorNumberPicker colorNumberPicker2 = this.mPickerHour;
            if (colorNumberPicker2 != null) {
                colorNumberPicker2.addTalkbackSuffix(context.getResources().getString(R.string.color_hour) + string);
            }
            ColorNumberPicker colorNumberPicker3 = this.mPickerMinute;
            if (colorNumberPicker3 != null) {
                colorNumberPicker3.addTalkbackSuffix(context.getResources().getString(R.string.color_minute) + string);
            }
            ColorNumberPicker colorNumberPicker4 = this.mPickerAmPm;
            if (colorNumberPicker4 != null) {
                colorNumberPicker4.addTalkbackSuffix(context.getResources().getString(R.string.color_minute) + string);
            }
        }
    }

    private void reorderSpinners() {
        ColorNumberPicker colorNumberPicker;
        if (!Locale.getDefault().getLanguage().equals("en") || (colorNumberPicker = this.mPickerAmPm) == null) {
            return;
        }
        ViewGroup viewGroup = (ViewGroup) colorNumberPicker.getParent();
        viewGroup.removeView(this.mPickerAmPm);
        viewGroup.addView(this.mPickerAmPm);
        if (is24Hours()) {
            return;
        }
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mPickerMinute.getLayoutParams();
        layoutParams.weight = 0.0f;
        this.mPickerMinute.setLayoutParams(layoutParams);
        this.mPickerMinute.setAlignPosition(0);
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.mPickerAmPm.getLayoutParams();
        layoutParams2.weight = 1.0f;
        this.mPickerAmPm.setLayoutParams(layoutParams2);
        this.mPickerAmPm.setAlignPosition(1);
    }

    @Deprecated
    public void setColorTimePicker(int i, Calendar calendar) {
        this.mDefaultCalendar = calendar;
        getColorTimePicker();
    }

    public void setColorTimePicker(Calendar calendar) {
        this.mDefaultCalendar = calendar;
        getColorTimePicker();
    }

    public View getColorTimePicker() {
        int i;
        StringBuilder sb;
        Calendar calendar = this.mDefaultCalendar;
        if (calendar != null) {
            i = calendar.get(1);
        } else {
            calendar = this.mTodayCalendar;
            i = calendar.get(1);
        }
        int i2 = i;
        int i3 = calendar.get(2) + 1;
        int i4 = calendar.get(5);
        int i5 = calendar.get(11);
        int i6 = calendar.get(9);
        int i7 = calendar.get(12);
        this.mCalendar.setTimeZone(calendar.getTimeZone());
        this.mOutformatter.setTimeZone(calendar.getTimeZone());
        int i8 = i3 - 1;
        this.mCalendar.set(i2, i8, i4, i5, i7);
        int daysAmountOfYear = 36500;
        for (int i9 = 0; i9 < 100; i9++) {
            daysAmountOfYear += getDaysAmountOfYear((i2 - 50) + i9);
        }
        int daysAmountOfYear2 = 0;
        for (int i10 = 0; i10 < 50; i10++) {
            daysAmountOfYear2 += getDaysAmountOfYear((i2 - 50) + i10);
        }
        this.mTextDates = new String[daysAmountOfYear];
        this.mDateNamesTemp = (String[]) this.mTextDates.clone();
        if (i3 > 2 && !isLeapYear(i2 - 50) && isLeapYear(i2)) {
            daysAmountOfYear2++;
        }
        if (i3 > 2 && isLeapYear(i2 - 50)) {
            daysAmountOfYear2--;
        }
        int i11 = daysAmountOfYear2;
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTimeZone(calendar.getTimeZone());
        int i12 = daysAmountOfYear;
        calendar2.set(i2, i8, i4, i5, i7);
        if (isLeapYear(i2) && i3 == 2 && i4 == 29) {
            calendar2.add(5, 1);
        }
        calendar2.add(1, -50);
        this.mStartTime = calendar2.getTimeInMillis();
        this.mEndDate = new Date();
        if (is24Hours()) {
            this.mPickerHour.setMaxValue(23);
            this.mPickerHour.setMinValue(0);
            this.mPickerAmPm.setVisibility(8);
        } else {
            this.mPickerHour.setMaxValue(12);
            this.mPickerHour.setMinValue(1);
            this.mPickerAmPm.setMaxValue(this.mTextAMPM.length - 1);
            this.mPickerAmPm.setMinValue(0);
            this.mPickerAmPm.setDisplayedValues(this.mTextAMPM);
            this.mPickerAmPm.setVisibility(0);
            this.mPickerAmPm.setWrapSelectorWheel(false);
        }
        this.mPickerHour.setTwoDigitFormatter();
        this.mPickerHour.setWrapSelectorWheel(true);
        if (is24Hours()) {
            this.mPickerHour.setValue(i5);
        } else {
            if (i6 > 0) {
                this.mPickerHour.setValue(i5 - 12);
            } else {
                this.mPickerHour.setValue(i5);
            }
            this.mPickerAmPm.setValue(i6);
            this.mAmPm = i6;
        }
        this.mPickerAmPm.setOnValueChangedListener(new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.ColorTimePicker.1
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i13, int i14) {
                ColorTimePicker.this.mAmPm = colorNumberPicker.getValue();
                ColorTimePicker.this.mCalendar.set(9, colorNumberPicker.getValue());
                if (ColorTimePicker.this.mOnTimeChangeListener != null) {
                    OnTimeChangeListener onTimeChangeListener = ColorTimePicker.this.mOnTimeChangeListener;
                    ColorTimePicker colorTimePicker = ColorTimePicker.this;
                    onTimeChangeListener.onTimeChange(colorTimePicker, colorTimePicker.mCalendar);
                }
            }
        });
        this.mPickerHour.setOnValueChangedListener(new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.ColorTimePicker.2
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i13, int i14) {
                if (ColorTimePicker.this.is24Hours() || ColorTimePicker.this.mAmPm == 0) {
                    ColorTimePicker.this.mCalendar.set(11, colorNumberPicker.getValue());
                } else if (ColorTimePicker.this.mAmPm == 1) {
                    if (colorNumberPicker.getValue() != 12) {
                        ColorTimePicker.this.mCalendar.set(11, colorNumberPicker.getValue() + 12);
                    } else {
                        ColorTimePicker.this.mCalendar.set(11, 0);
                    }
                }
                if (!ColorTimePicker.this.is24Hours() && colorNumberPicker.getValue() == 12) {
                    ColorTimePicker colorTimePicker = ColorTimePicker.this;
                    colorTimePicker.mAmPm = 1 - colorTimePicker.mAmPm;
                    ColorTimePicker.this.mPickerAmPm.setValue(ColorTimePicker.this.mAmPm);
                }
                if (ColorTimePicker.this.mOnTimeChangeListener != null) {
                    OnTimeChangeListener onTimeChangeListener = ColorTimePicker.this.mOnTimeChangeListener;
                    ColorTimePicker colorTimePicker2 = ColorTimePicker.this;
                    onTimeChangeListener.onTimeChange(colorTimePicker2, colorTimePicker2.mCalendar);
                }
            }
        });
        this.mPickerMinute.setMinValue(0);
        if (this.mIsMinuteFiveStep) {
            this.mPickerMinute.setMinValue(0);
            this.mPickerMinute.setMaxValue(11);
            String[] strArr = new String[12];
            int i13 = 0;
            for (int i14 = 12; i13 < i14; i14 = 12) {
                int i15 = i13 * 5;
                if (i15 < 10) {
                    sb = new StringBuilder();
                    sb.append("0");
                    sb.append(i15);
                } else {
                    sb = new StringBuilder();
                    sb.append(i15);
                    sb.append("");
                }
                strArr[i13] = sb.toString();
                i13++;
            }
            this.mPickerMinute.setDisplayedValues(strArr);
            int i16 = i7 / 5;
            this.mPickerMinute.setValue(i16);
            this.mCalendar.set(12, Integer.parseInt(strArr[i16]));
        } else {
            this.mPickerMinute.setMaxValue(59);
            this.mPickerMinute.setValue(i7);
        }
        this.mPickerMinute.setTwoDigitFormatter();
        this.mPickerMinute.setWrapSelectorWheel(true);
        this.mPickerMinute.setOnValueChangedListener(new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.ColorTimePicker.3
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i17, int i18) {
                if (ColorTimePicker.this.mIsMinuteFiveStep) {
                    ColorTimePicker.this.mCalendar.set(12, colorNumberPicker.getValue() * 5);
                } else {
                    ColorTimePicker.this.mCalendar.set(12, colorNumberPicker.getValue());
                }
                if (ColorTimePicker.this.mOnTimeChangeListener != null) {
                    OnTimeChangeListener onTimeChangeListener = ColorTimePicker.this.mOnTimeChangeListener;
                    ColorTimePicker colorTimePicker = ColorTimePicker.this;
                    onTimeChangeListener.onTimeChange(colorTimePicker, colorTimePicker.mCalendar);
                }
            }
        });
        this.mPickerDate.setMinValue(1);
        this.mPickerDate.setMaxValue(i12);
        this.mPickerDate.setWrapSelectorWheel(false);
        this.mPickerDate.setValue(i11);
        this.mPickerDate.setFormatter(new Format());
        this.mPickerDate.setOnValueChangedListener(new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.ColorTimePicker.4
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i17, int i18) {
                Date dateFromValue = ColorTimePicker.this.getDateFromValue(colorNumberPicker.getValue());
                if (dateFromValue != null) {
                    ColorTimePicker.this.mCalendar.set(2, dateFromValue.getMonth());
                    ColorTimePicker.this.mCalendar.set(5, dateFromValue.getDate());
                    ColorTimePicker.this.mCalendar.set(1, dateFromValue.getYear() + ColorTimePicker.START_YEAR);
                    if (ColorTimePicker.this.mOnTimeChangeListener != null) {
                        OnTimeChangeListener onTimeChangeListener = ColorTimePicker.this.mOnTimeChangeListener;
                        ColorTimePicker colorTimePicker = ColorTimePicker.this;
                        onTimeChangeListener.onTimeChange(colorTimePicker, colorTimePicker.mCalendar);
                    }
                }
            }
        });
        return this;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean is24Hours() {
        String string = Settings.System.getString(this.mContext.getContentResolver(), "time_12_24");
        return string != null && string.equals("24");
    }

    private int getDaysAmountOfYear(int i) {
        return isLeapYear(i) ? YEAR_AMOUNT_LEAP : YEAR_AMOUNT_NOT_LEAP;
    }

    class Format implements ColorNumberPicker.Formatter {
        Format() {
        }

        @Override // com.color.support.widget.ColorNumberPicker.Formatter
        public String format(int i) {
            String dateYMDW = ColorTimePicker.this.getDateYMDW(i);
            int i2 = i - 1;
            ColorTimePicker.this.mDateNamesTemp[i2] = dateYMDW;
            boolean z = true;
            ColorTimePicker.this.mTextDates[i2] = dateYMDW.substring(dateYMDW.indexOf(" ") + 1);
            if (i == ColorTimePicker.this.mTodayIndex) {
                ColorTimePicker.this.mTextDates[i2] = ColorTimePicker.this.mTextToday;
                return ColorTimePicker.this.mTextDates[i2];
            }
            String str = ColorTimePicker.this.mTextDates[i2];
            StringBuilder sb = new StringBuilder();
            for (int i3 = 0; i3 < str.length(); i3++) {
                if (str.charAt(i3) != ' ' || !z) {
                    sb.append(str.charAt(i3));
                }
                if (z && str.charAt(i3) == ' ') {
                    z = false;
                }
            }
            return sb.toString();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getDateYMDW(int i) {
        this.mEndDate.setTime(this.mStartTime + (((long) i) * 86400000));
        if (isToday(this.mEndDate.getYear() + START_YEAR, this.mEndDate.getMonth(), this.mEndDate.getDate())) {
            this.mTodayIndex = i;
        } else {
            this.mTodayIndex = -1;
        }
        return this.mOutformatter.format(Long.valueOf(this.mEndDate.getTime()));
    }

    private boolean isToday(int i, int i2, int i3) {
        return i == this.mTodayYear && i2 == this.mTodayMonth && i3 == this.mTodayDate;
    }

    private boolean isLeapYear(int i) {
        return (i % 4 == 0 && i % 100 != 0) || i % 400 == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Date getDateFromValue(int i) {
        try {
            return this.mOutformatter.parse(this.mDateNamesTemp[i - 1]);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setMinuteStepToFive() {
        this.mIsMinuteFiveStep = true;
    }

    public void scrollForceFinished() {
        ColorNumberPicker colorNumberPicker = this.mPickerDate;
        if (colorNumberPicker != null) {
            colorNumberPicker.scrollForceFinished();
        }
        ColorNumberPicker colorNumberPicker2 = this.mPickerHour;
        if (colorNumberPicker2 != null) {
            colorNumberPicker2.scrollForceFinished();
        }
        ColorNumberPicker colorNumberPicker3 = this.mPickerMinute;
        if (colorNumberPicker3 != null) {
            colorNumberPicker3.scrollForceFinished();
        }
        if (this.mPickerAmPm == null || is24Hours()) {
            return;
        }
        this.mPickerAmPm.scrollForceFinished();
    }
}
