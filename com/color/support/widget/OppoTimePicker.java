package com.color.support.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;
import java.util.Calendar;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class OppoTimePicker extends FrameLayout {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final boolean DEFAULT_ENABLED_STATE = true;
    private static final int HOURS_IN_HALF_DAY = 12;
    private static final int LONGPRESS_UPDATE_INTERVAL = 100;
    private static final OnTimeChangedListener NO_OP_CHANGE_LISTENER = new OnTimeChangedListener() { // from class: com.color.support.widget.OppoTimePicker.1
        @Override // com.color.support.widget.OppoTimePicker.OnTimeChangedListener
        public void onTimeChanged(OppoTimePicker oppoTimePicker, int i, int i2) {
        }
    };
    private final Button mAmPmButton;
    private final String[] mAmPmStrings;
    private Locale mCurrentLocale;
    private TextView mHourText;
    private boolean mIs24HourView;
    private boolean mIsAm;
    private boolean mIsEnabled;
    private ViewGroup mMinuteLayout;
    private TextView mMinuteText;
    private OnTimeChangedListener mOnTimeChangedListener;
    private final ColorNumberPicker mOppoAmPmSpinner;
    private final ColorNumberPicker mOppoHourSpinner;
    private final ColorNumberPicker mOppoMinuteSpinner;
    private Calendar mTempCalendar;

    public interface OnTimeChangedListener {
        void onTimeChanged(OppoTimePicker oppoTimePicker, int i, int i2);
    }

    public OppoTimePicker(Context context) {
        this(context, null);
    }

    public OppoTimePicker(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.oppoTimePickerStyle);
    }

    public OppoTimePicker(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIsEnabled = true;
        ColorDarkModeUtil.setForceDarkAllow(this, false);
        setCurrentLocale(Locale.getDefault());
        ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(R.layout.oppo_time_picker, (ViewGroup) this, true);
        this.mMinuteText = (TextView) findViewById(R.id.oppo_timepicker_minute_text);
        this.mHourText = (TextView) findViewById(R.id.oppo_timepicker_hour_text);
        this.mMinuteLayout = (ViewGroup) findViewById(R.id.minute_layout);
        this.mOppoHourSpinner = (ColorNumberPicker) findViewById(R.id.hour);
        this.mOppoHourSpinner.setTwoDigitFormatter();
        this.mOppoHourSpinner.setOnValueChangedListener(new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.OppoTimePicker.2
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i2, int i3) {
                OppoTimePicker.this.onTimeChanged();
            }
        });
        this.mMinuteText.setTextAlignment(5);
        this.mHourText.setTextAlignment(5);
        this.mOppoMinuteSpinner = (ColorNumberPicker) findViewById(R.id.minute);
        this.mOppoMinuteSpinner.setTwoDigitFormatter();
        this.mOppoMinuteSpinner.setMinValue(0);
        this.mOppoMinuteSpinner.setMaxValue(59);
        this.mOppoMinuteSpinner.setOnLongPressUpdateInterval(100L);
        this.mOppoMinuteSpinner.setOnValueChangedListener(new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.OppoTimePicker.3
            @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
            public void onValueChange(ColorNumberPicker colorNumberPicker, int i2, int i3) {
                OppoTimePicker.this.onTimeChanged();
            }
        });
        this.mAmPmStrings = getContext().getResources().getStringArray(R.array.oppo_time_picker_ampm);
        View viewFindViewById = findViewById(R.id.amPm);
        if (viewFindViewById instanceof Button) {
            this.mOppoAmPmSpinner = null;
            this.mAmPmButton = (Button) viewFindViewById;
            this.mAmPmButton.setOnClickListener(new View.OnClickListener() { // from class: com.color.support.widget.OppoTimePicker.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    view.requestFocus();
                    OppoTimePicker oppoTimePicker = OppoTimePicker.this;
                    oppoTimePicker.mIsAm = !oppoTimePicker.mIsAm;
                    OppoTimePicker.this.updateAmPmControl();
                }
            });
        } else {
            this.mAmPmButton = null;
            this.mOppoAmPmSpinner = (ColorNumberPicker) viewFindViewById;
            this.mOppoAmPmSpinner.setMinValue(0);
            this.mOppoAmPmSpinner.setMaxValue(1);
            this.mOppoAmPmSpinner.setDisplayedValues(this.mAmPmStrings);
            this.mOppoAmPmSpinner.setOnValueChangedListener(new ColorNumberPicker.OnValueChangeListener() { // from class: com.color.support.widget.OppoTimePicker.5
                @Override // com.color.support.widget.ColorNumberPicker.OnValueChangeListener
                public void onValueChange(ColorNumberPicker colorNumberPicker, int i2, int i3) {
                    colorNumberPicker.requestFocus();
                    OppoTimePicker oppoTimePicker = OppoTimePicker.this;
                    oppoTimePicker.mIsAm = !oppoTimePicker.mIsAm;
                    OppoTimePicker.this.updateAmPmControl();
                    OppoTimePicker.this.onTimeChanged();
                }
            });
        }
        updateHourControl();
        updateAmPmControl();
        setOnTimeChangedListener(NO_OP_CHANGE_LISTENER);
        setCurrentHour(Integer.valueOf(this.mTempCalendar.get(11)));
        setCurrentMinute(Integer.valueOf(this.mTempCalendar.get(12)));
        if (!isEnabled()) {
            setEnabled(false);
        }
        reorderSpinners();
        if (this.mOppoHourSpinner.isAccessibilityEnable()) {
            String string = context.getResources().getString(R.string.picker_talkback_tip);
            this.mOppoHourSpinner.addTalkbackSuffix(context.getString(R.string.color_hour) + string);
            this.mOppoMinuteSpinner.addTalkbackSuffix(context.getString(R.string.color_minute) + string);
            ColorNumberPicker colorNumberPicker = this.mOppoAmPmSpinner;
            if (colorNumberPicker != null) {
                colorNumberPicker.addTalkbackSuffix(string);
            }
        }
    }

    private void reorderSpinners() {
        ColorNumberPicker colorNumberPicker;
        if (!Locale.getDefault().getLanguage().equals("en") || (colorNumberPicker = this.mOppoAmPmSpinner) == null) {
            return;
        }
        ViewGroup viewGroup = (ViewGroup) colorNumberPicker.getParent();
        viewGroup.removeView(this.mOppoAmPmSpinner);
        this.mOppoAmPmSpinner.setAlignPosition(1);
        viewGroup.addView(this.mOppoAmPmSpinner);
    }

    public void setTextVisibility(boolean z) {
        if (z) {
            this.mMinuteText.setVisibility(0);
            this.mHourText.setVisibility(0);
        } else {
            this.mMinuteText.setVisibility(8);
            this.mHourText.setVisibility(8);
        }
    }

    @Override // android.view.View
    public void setEnabled(boolean z) {
        if (this.mIsEnabled == z) {
            return;
        }
        super.setEnabled(z);
        this.mOppoMinuteSpinner.setEnabled(z);
        this.mOppoHourSpinner.setEnabled(z);
        ColorNumberPicker colorNumberPicker = this.mOppoAmPmSpinner;
        if (colorNumberPicker != null) {
            colorNumberPicker.setEnabled(z);
        } else {
            this.mAmPmButton.setEnabled(z);
        }
        this.mIsEnabled = z;
    }

    @Override // android.view.View
    public boolean isEnabled() {
        return this.mIsEnabled;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        setCurrentLocale(configuration.locale);
    }

    private void setCurrentLocale(Locale locale) {
        if (locale.equals(this.mCurrentLocale)) {
            return;
        }
        this.mCurrentLocale = locale;
        this.mTempCalendar = Calendar.getInstance(locale);
    }

    private static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.color.support.widget.OppoTimePicker.SavedState.1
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
        private final int mHour;
        private final int mMinute;

        private SavedState(Parcelable parcelable, int i, int i2) {
            super(parcelable);
            this.mHour = i;
            this.mMinute = i2;
        }

        private SavedState(Parcel parcel) {
            super(parcel);
            this.mHour = parcel.readInt();
            this.mMinute = parcel.readInt();
        }

        int getHour() {
            return this.mHour;
        }

        int getMinute() {
            return this.mMinute;
        }

        @Override // android.view.View.BaseSavedState, android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel parcel, int i) {
            super.writeToParcel(parcel, i);
            parcel.writeInt(this.mHour);
            parcel.writeInt(this.mMinute);
        }
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        return new SavedState(super.onSaveInstanceState(), getCurrentHour().intValue(), getCurrentMinute().intValue());
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable parcelable) {
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.getSuperState());
        setCurrentHour(Integer.valueOf(savedState.getHour()));
        setCurrentMinute(Integer.valueOf(savedState.getMinute()));
    }

    public void setOnTimeChangedListener(OnTimeChangedListener onTimeChangedListener) {
        this.mOnTimeChangedListener = onTimeChangedListener;
    }

    public Integer getCurrentHour() {
        int value = this.mOppoHourSpinner.getValue();
        if (is24HourView()) {
            return Integer.valueOf(value);
        }
        if (this.mIsAm) {
            return Integer.valueOf(value % 12);
        }
        return Integer.valueOf((value % 12) + 12);
    }

    public void setCurrentHour(Integer num) {
        if (num == null || num == getCurrentHour()) {
            return;
        }
        if (!is24HourView()) {
            if (num.intValue() >= 12) {
                this.mIsAm = false;
                if (num.intValue() > 12) {
                    num = Integer.valueOf(num.intValue() - 12);
                }
            } else {
                this.mIsAm = true;
                if (num.intValue() == 0) {
                    num = 12;
                }
            }
            updateAmPmControl();
        }
        this.mOppoHourSpinner.setValue(num.intValue());
        onTimeChanged();
    }

    public void setIs24HourView(Boolean bool) {
        if (this.mIs24HourView == bool.booleanValue()) {
            return;
        }
        int iIntValue = getCurrentHour().intValue();
        this.mIs24HourView = bool.booleanValue();
        updateHourControl();
        setCurrentHour(Integer.valueOf(iIntValue));
        updateAmPmControl();
        this.mOppoHourSpinner.requestLayout();
    }

    public boolean is24HourView() {
        return this.mIs24HourView;
    }

    public Integer getCurrentMinute() {
        return Integer.valueOf(this.mOppoMinuteSpinner.getValue());
    }

    public void setCurrentMinute(@NonNull Integer num) {
        if (num.equals(getCurrentMinute())) {
            return;
        }
        this.mOppoMinuteSpinner.setValue(num.intValue());
        onTimeChanged();
    }

    @Override // android.view.View
    public int getBaseline() {
        return this.mOppoHourSpinner.getBaseline();
    }

    private void updateHourControl() {
        if (is24HourView()) {
            this.mOppoHourSpinner.setMinValue(0);
            this.mOppoHourSpinner.setMaxValue(23);
        } else {
            this.mOppoHourSpinner.setMinValue(1);
            this.mOppoHourSpinner.setMaxValue(12);
        }
        this.mOppoHourSpinner.setWrapSelectorWheel(true);
        this.mOppoMinuteSpinner.setWrapSelectorWheel(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAmPmControl() {
        if (is24HourView()) {
            ColorNumberPicker colorNumberPicker = this.mOppoAmPmSpinner;
            if (colorNumberPicker != null) {
                colorNumberPicker.setVisibility(8);
                setWeight();
            } else {
                this.mAmPmButton.setVisibility(8);
            }
        } else {
            int i = !this.mIsAm ? 1 : 0;
            ColorNumberPicker colorNumberPicker2 = this.mOppoAmPmSpinner;
            if (colorNumberPicker2 != null) {
                colorNumberPicker2.setValue(i);
                this.mOppoAmPmSpinner.setVisibility(0);
                setWeight();
            } else {
                this.mAmPmButton.setText(this.mAmPmStrings[i]);
                this.mAmPmButton.setVisibility(0);
            }
        }
        setWeight();
    }

    public boolean isLayoutRtl() {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
    }

    private void setWeight() {
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mOppoHourSpinner.getLayoutParams();
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.mMinuteLayout.getLayoutParams();
        if (is24HourView()) {
            if (!isLayoutRtl()) {
                layoutParams.weight = 1.0f;
                layoutParams2.weight = 1.0f;
            }
            this.mOppoHourSpinner.setLayoutParams(layoutParams);
            this.mMinuteLayout.setLayoutParams(layoutParams2);
            return;
        }
        if (Locale.getDefault().getLanguage().equals("en")) {
            layoutParams.weight = 1.0f;
            layoutParams2.weight = 0.0f;
        } else {
            layoutParams.weight = 0.0f;
            if (is24HourView() && !isLayoutRtl()) {
                layoutParams2.weight = 1.0f;
            }
        }
        this.mOppoHourSpinner.setLayoutParams(layoutParams);
        this.mMinuteLayout.setLayoutParams(layoutParams2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onTimeChanged() {
        OnTimeChangedListener onTimeChangedListener = this.mOnTimeChangedListener;
        if (onTimeChangedListener != null) {
            onTimeChangedListener.onTimeChanged(this, getCurrentHour().intValue(), getCurrentMinute().intValue());
        }
    }

    public void setRowNumber(int i) {
        ColorNumberPicker colorNumberPicker;
        if (i <= 0 || (colorNumberPicker = this.mOppoHourSpinner) == null || this.mOppoMinuteSpinner == null || this.mOppoAmPmSpinner == null) {
            return;
        }
        colorNumberPicker.setPickerRowNumber(i);
        this.mOppoMinuteSpinner.setPickerRowNumber(i);
        this.mOppoAmPmSpinner.setPickerRowNumber(i);
    }

    public void scrollForceFinished() {
        ColorNumberPicker colorNumberPicker = this.mOppoHourSpinner;
        if (colorNumberPicker != null) {
            colorNumberPicker.scrollForceFinished();
        }
        ColorNumberPicker colorNumberPicker2 = this.mOppoMinuteSpinner;
        if (colorNumberPicker2 != null) {
            colorNumberPicker2.scrollForceFinished();
        }
        ColorNumberPicker colorNumberPicker3 = this.mOppoAmPmSpinner;
        if (colorNumberPicker3 != null) {
            colorNumberPicker3.scrollForceFinished();
        }
    }
}
