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
import com.color.support.widget.ColorLoadingView;
import com.color.support.widget.ColorSwitch;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSwitchLoadingPreference extends SwitchPreferenceCompat {
    View mCheckableView;
    private Drawable mDividerDrawable;
    private boolean mIsEnableClickSpan;
    private final Listener mListener;
    private ColorLoadingView mLoadingView;
    private ColorSwitch.OnLoadingStateChangedListener mOnLoadingStateChangedListener;
    private boolean mShowDivider;
    private ColorSwitch mSwitchView;

    private class Listener implements CompoundButton.OnCheckedChangeListener {
        private Listener() {
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            if (!ColorSwitchLoadingPreference.this.callCustomChangeListener(Boolean.valueOf(z))) {
                compoundButton.setChecked(!z);
            } else {
                ColorSwitchLoadingPreference.this.setChecked(z);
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

    public ColorSwitchLoadingPreference(Context context) {
        this(context, null);
    }

    public ColorSwitchLoadingPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorSwitchLoadPreferenceStyle);
    }

    public ColorSwitchLoadingPreference(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public ColorSwitchLoadingPreference(Context context, AttributeSet attributeSet, int i, int i2) {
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
            viewFindViewById.setHapticFeedbackEnabled(false);
        }
        this.mCheckableView = preferenceViewHolder.findViewById(R.id.switchWidget);
        View view = this.mCheckableView;
        if (view instanceof ColorSwitch) {
            ColorSwitch colorSwitch = (ColorSwitch) view;
            colorSwitch.setOnCheckedChangeListener(null);
            this.mSwitchView = colorSwitch;
        }
        super.onBindViewHolder(preferenceViewHolder);
        View view2 = this.mCheckableView;
        if (view2 instanceof ColorSwitch) {
            ColorSwitch colorSwitch2 = (ColorSwitch) view2;
            colorSwitch2.setLoadingStyle(true);
            colorSwitch2.setLaidOut();
            colorSwitch2.setOnLoadingStateChangedListener(this.mOnLoadingStateChangedListener);
            colorSwitch2.setOnCheckedChangeListener(this.mListener);
        }
        if (!this.mIsEnableClickSpan || (textView = (TextView) preferenceViewHolder.findViewById(android.R.id.summary)) == null) {
            return;
        }
        textView.setHighlightColor(getContext().getResources().getColor(android.R.color.transparent));
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.color.support.preference.ColorSwitchLoadingPreference.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view3, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                int selectionStart = textView.getSelectionStart();
                int selectionEnd = textView.getSelectionEnd();
                int offsetForPosition = textView.getOffsetForPosition(motionEvent.getX(), motionEvent.getY());
                boolean z = selectionStart == selectionEnd || offsetForPosition <= selectionStart || offsetForPosition >= selectionEnd;
                if (actionMasked != 0) {
                    if (actionMasked == 1 || actionMasked == 3) {
                        textView.setPressed(false);
                        textView.postInvalidateDelayed(70L);
                    }
                } else {
                    if (z) {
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
            this.mSwitchView.setTactileFeedbackEnabled(true);
            this.mSwitchView.startLoading();
        }
    }

    public void stopLoading() {
        View view = this.mCheckableView;
        if (view == null || !(view instanceof ColorSwitch)) {
            return;
        }
        ((ColorSwitch) view).stopLoading();
    }

    public void startLoading() {
        View view = this.mCheckableView;
        if (view == null || !(view instanceof ColorSwitch)) {
            return;
        }
        ((ColorSwitch) view).startLoading();
    }

    @Deprecated
    public void showProgressBar(boolean z) {
        ColorLoadingView colorLoadingView = this.mLoadingView;
        if (colorLoadingView == null || this.mCheckableView == null) {
            return;
        }
        if (z) {
            colorLoadingView.setVisibility(0);
            this.mCheckableView.setVisibility(8);
        } else {
            colorLoadingView.setVisibility(8);
            this.mCheckableView.setVisibility(0);
        }
    }

    @Deprecated
    public ColorLoadingView getProgressBar() {
        return this.mLoadingView;
    }

    public View getSwitch() {
        return this.mCheckableView;
    }

    public void setOnLoadingStateChangedListener(ColorSwitch.OnLoadingStateChangedListener onLoadingStateChangedListener) {
        this.mOnLoadingStateChangedListener = onLoadingStateChangedListener;
        View view = this.mCheckableView;
        if (view instanceof ColorSwitch) {
            ((ColorSwitch) view).setOnLoadingStateChangedListener(onLoadingStateChangedListener);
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
}
