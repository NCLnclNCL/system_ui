package com.color.support.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.preference.PreferenceViewHolder;
import androidx.preference.SwitchPreference;
import color.support.v7.appcompat.R;
import com.color.support.widget.ColorRoundImageView;
import com.color.support.widget.ColorSwitch;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSwitchPreference extends SwitchPreference {
    private CharSequence mAssignment;
    private Drawable mDividerDrawable;
    private boolean mHasBorder;
    private boolean mIsEnableClickSpan;
    private final Listener mListener;
    private int mMaxRadius;
    private int mMinRadius;
    private int mRadius;
    private float mScale;
    private boolean mShowDivider;
    private ColorSwitch mSwitchView;

    public int getBorderRectRadius(int i) {
        return (i == 1 || i == 2 || i != 3) ? 14 : 16;
    }

    private class Listener implements CompoundButton.OnCheckedChangeListener {
        private Listener() {
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            if (ColorSwitchPreference.this.isChecked() == z) {
                return;
            }
            if (!ColorSwitchPreference.this.callCustomChangeListener(Boolean.valueOf(z))) {
                compoundButton.setChecked(!z);
            } else {
                ColorSwitchPreference.this.setChecked(z);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean callCustomChangeListener(Object obj) {
        if (getOnPreferenceChangeListener() == null) {
            return true;
        }
        return getOnPreferenceChangeListener().onPreferenceChange(this, obj);
    }

    public ColorSwitchPreference(Context context) {
        this(context, null);
    }

    public ColorSwitchPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.switchPreferenceStyle);
    }

    public ColorSwitchPreference(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public ColorSwitchPreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i);
        this.mListener = new Listener();
        this.mShowDivider = true;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorPreference, i, 0);
        this.mShowDivider = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorPreference_colorShowDivider, this.mShowDivider);
        this.mDividerDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorPreference_colorDividerDrawable);
        this.mIsEnableClickSpan = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorPreference_colorEnalbeClickSpan, false);
        this.mHasBorder = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorPreference_hasBorder, false);
        this.mRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorPreference_preference_icon_radius, 14);
        this.mAssignment = typedArrayObtainStyledAttributes.getText(R.styleable.ColorPreference_colorAssignment);
        typedArrayObtainStyledAttributes.recycle();
        this.mScale = context.getResources().getDisplayMetrics().density;
        float f = this.mScale;
        this.mMinRadius = (int) ((14.0f * f) / 3.0f);
        this.mMaxRadius = (int) ((f * 36.0f) / 3.0f);
    }

    @Override // androidx.preference.SwitchPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        Drawable drawable;
        final TextView textView;
        View viewFindViewById = preferenceViewHolder.findViewById(R.id.color_preference);
        if (viewFindViewById != null) {
            viewFindViewById.setSoundEffectsEnabled(false);
            viewFindViewById.setHapticFeedbackEnabled(false);
        }
        View viewFindViewById2 = preferenceViewHolder.findViewById(android.R.id.switch_widget);
        boolean z = viewFindViewById2 instanceof ColorSwitch;
        if (z) {
            ColorSwitch colorSwitch = (ColorSwitch) viewFindViewById2;
            colorSwitch.setOnCheckedChangeListener(null);
            this.mSwitchView = colorSwitch;
        }
        if (z) {
            ColorSwitch colorSwitch2 = (ColorSwitch) viewFindViewById2;
            colorSwitch2.setLaidOut();
            colorSwitch2.setOnCheckedChangeListener(this.mListener);
        }
        super.onBindViewHolder(preferenceViewHolder);
        if (this.mIsEnableClickSpan && (textView = (TextView) preferenceViewHolder.findViewById(android.R.id.summary)) != null) {
            textView.setHighlightColor(getContext().getResources().getColor(android.R.color.transparent));
            textView.setMovementMethod(LinkMovementMethod.getInstance());
            textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.color.support.preference.ColorSwitchPreference.1
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int actionMasked = motionEvent.getActionMasked();
                    int selectionStart = textView.getSelectionStart();
                    int selectionEnd = textView.getSelectionEnd();
                    int offsetForPosition = textView.getOffsetForPosition(motionEvent.getX(), motionEvent.getY());
                    boolean z2 = selectionStart == selectionEnd || offsetForPosition <= selectionStart || offsetForPosition >= selectionEnd;
                    if (actionMasked != 0) {
                        if (actionMasked == 1 || actionMasked == 3) {
                            textView.setPressed(false);
                            textView.postInvalidateDelayed(70L);
                        }
                    } else {
                        if (z2) {
                            return false;
                        }
                        textView.setPressed(true);
                        textView.invalidate();
                    }
                    return false;
                }
            });
        }
        View viewFindViewById3 = preferenceViewHolder.itemView.findViewById(android.R.id.icon);
        if (viewFindViewById3 != null && (viewFindViewById3 instanceof ColorRoundImageView)) {
            if (viewFindViewById3.getHeight() != 0 && (drawable = ((ColorRoundImageView) viewFindViewById3).getDrawable()) != null) {
                this.mRadius = drawable.getIntrinsicHeight() / 6;
                int i = this.mRadius;
                int i2 = this.mMinRadius;
                if (i < i2) {
                    this.mRadius = i2;
                } else {
                    int i3 = this.mMaxRadius;
                    if (i > i3) {
                        this.mRadius = i3;
                    }
                }
            }
            ColorRoundImageView colorRoundImageView = (ColorRoundImageView) viewFindViewById3;
            colorRoundImageView.setHasBorder(this.mHasBorder);
            colorRoundImageView.setBorderRectRadius(this.mRadius);
        }
        TextView textView2 = (TextView) preferenceViewHolder.itemView.findViewById(R.id.assignment);
        if (textView2 != null) {
            CharSequence assignment = getAssignment();
            if (!TextUtils.isEmpty(assignment)) {
                textView2.setText(assignment);
                textView2.setVisibility(0);
            } else {
                textView2.setVisibility(8);
            }
        }
    }

    @Override // androidx.preference.TwoStatePreference, androidx.preference.Preference
    protected void onClick() {
        setPlaySound(true);
        setPerformFeedBack(true);
        super.onClick();
    }

    public void setPlaySound(boolean z) {
        ColorSwitch colorSwitch = this.mSwitchView;
        if (colorSwitch != null) {
            colorSwitch.setShouldPlaySound(z);
        }
    }

    public void setPerformFeedBack(boolean z) {
        ColorSwitch colorSwitch = this.mSwitchView;
        if (colorSwitch != null) {
            colorSwitch.setTactileFeedbackEnabled(z);
        }
    }

    public void setShowDivider(boolean z) {
        if (this.mShowDivider != z) {
            this.mShowDivider = z;
            notifyChanged();
        }
    }

    public void setDividerDrawable(Drawable drawable) {
        if (drawable != null) {
            this.mDividerDrawable = drawable;
            notifyChanged();
        }
    }

    public CharSequence getAssignment() {
        return this.mAssignment;
    }

    public void setAssignment(CharSequence charSequence) {
        if (TextUtils.equals(this.mAssignment, charSequence)) {
            return;
        }
        this.mAssignment = charSequence;
        notifyChanged();
    }
}
