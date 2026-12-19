package com.color.support.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.preference.PreferenceViewHolder;
import androidx.preference.SwitchPreferenceCompat;
import color.support.v7.appcompat.R;
import com.color.support.widget.ColorSwitch;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSwitchPreferenceCompat extends SwitchPreferenceCompat {
    private Drawable mDividerDrawable;
    private boolean mIsEnableClickSpan;
    private final Listener mListener;
    private boolean mShowDivider;
    private ColorSwitch mSwitchView;

    private class Listener implements CompoundButton.OnCheckedChangeListener {
        private Listener() {
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            if (ColorSwitchPreferenceCompat.this.isChecked() == z) {
                return;
            }
            if (!ColorSwitchPreferenceCompat.this.callCustomChangeListener(Boolean.valueOf(z))) {
                compoundButton.setChecked(!z);
            } else {
                ColorSwitchPreferenceCompat.this.setChecked(z);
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

    public ColorSwitchPreferenceCompat(Context context) {
        this(context, null);
    }

    public ColorSwitchPreferenceCompat(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.switchPreferenceCompatStyle);
    }

    public ColorSwitchPreferenceCompat(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public ColorSwitchPreferenceCompat(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i);
        this.mListener = new Listener();
        this.mShowDivider = true;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorPreference, i, 0);
        this.mShowDivider = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorPreference_colorShowDivider, this.mShowDivider);
        this.mDividerDrawable = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorPreference_colorDividerDrawable);
        this.mIsEnableClickSpan = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorPreference_colorEnalbeClickSpan, false);
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // androidx.preference.SwitchPreferenceCompat, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        final TextView textView;
        View viewFindViewById = preferenceViewHolder.findViewById(R.id.color_preference);
        if (viewFindViewById != null) {
            viewFindViewById.setSoundEffectsEnabled(false);
        }
        View viewFindViewById2 = preferenceViewHolder.findViewById(R.id.switchWidget);
        boolean z = viewFindViewById2 instanceof ColorSwitch;
        if (z) {
            ColorSwitch colorSwitch = (ColorSwitch) viewFindViewById2;
            colorSwitch.setOnCheckedChangeListener(null);
            this.mSwitchView = colorSwitch;
        }
        super.onBindViewHolder(preferenceViewHolder);
        if (z) {
            ColorSwitch colorSwitch2 = (ColorSwitch) viewFindViewById2;
            colorSwitch2.setLaidOut();
            colorSwitch2.setOnCheckedChangeListener(this.mListener);
        }
        if (!this.mIsEnableClickSpan || (textView = (TextView) preferenceViewHolder.findViewById(android.R.id.summary)) == null) {
            return;
        }
        textView.setHighlightColor(getContext().getResources().getColor(android.R.color.transparent));
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.color.support.preference.ColorSwitchPreferenceCompat.1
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

    @Override // androidx.preference.TwoStatePreference, androidx.preference.Preference
    protected void onClick() {
        ColorSwitch colorSwitch = this.mSwitchView;
        if (colorSwitch != null) {
            colorSwitch.setShouldPlaySound(true);
        }
        super.onClick();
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
}
