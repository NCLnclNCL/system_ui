package com.color.support.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import androidx.preference.EditTextPreference;
import androidx.preference.PreferenceViewHolder;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorEditTextPreference extends EditTextPreference {
    private CharSequence mAssignment;
    private Context mContext;
    private Drawable mDividerDrawable;
    private Drawable mJumpRes;
    private boolean mShowDivider;
    private CharSequence mStatusText1;
    private CharSequence mStatusText2;
    private CharSequence mStatusText3;

    public ColorEditTextPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mShowDivider = true;
        this.mContext = context;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorJumpPreference, 0, 0);
        this.mJumpRes = typedArrayObtainStyledAttributes.getDrawable(R.styleable.ColorJumpPreference_color_jump_mark);
        this.mStatusText1 = typedArrayObtainStyledAttributes.getText(R.styleable.ColorJumpPreference_color_jump_status1);
        this.mStatusText2 = typedArrayObtainStyledAttributes.getText(R.styleable.ColorJumpPreference_color_jump_status2);
        this.mStatusText3 = typedArrayObtainStyledAttributes.getText(R.styleable.ColorJumpPreference_color_jump_status3);
        typedArrayObtainStyledAttributes.recycle();
        TypedArray typedArrayObtainStyledAttributes2 = context.obtainStyledAttributes(attributeSet, R.styleable.ColorPreference, 0, 0);
        this.mShowDivider = typedArrayObtainStyledAttributes2.getBoolean(R.styleable.ColorPreference_colorShowDivider, this.mShowDivider);
        this.mDividerDrawable = typedArrayObtainStyledAttributes2.getDrawable(R.styleable.ColorPreference_colorDividerDrawable);
        this.mAssignment = typedArrayObtainStyledAttributes2.getText(R.styleable.ColorPreference_colorAssignment);
        typedArrayObtainStyledAttributes2.recycle();
    }

    public ColorEditTextPreference(Context context) {
        this(context, null);
    }

    public CharSequence getStatusText1() {
        return this.mStatusText1;
    }

    public void setStatusText1(CharSequence charSequence) {
        if ((charSequence != null || this.mStatusText1 == null) && (charSequence == null || charSequence.equals(this.mStatusText1))) {
            return;
        }
        this.mStatusText1 = charSequence;
        notifyChanged();
    }

    public CharSequence getStatusText2() {
        return this.mStatusText2;
    }

    public void setStatusText2(CharSequence charSequence) {
        if ((charSequence != null || this.mStatusText2 == null) && (charSequence == null || charSequence.equals(this.mStatusText2))) {
            return;
        }
        this.mStatusText2 = charSequence;
        notifyChanged();
    }

    public CharSequence getStatusText3() {
        return this.mStatusText3;
    }

    public void setStatusText3(CharSequence charSequence) {
        if ((charSequence != null || this.mStatusText3 == null) && (charSequence == null || charSequence.equals(this.mStatusText3))) {
            return;
        }
        this.mStatusText3 = charSequence;
        notifyChanged();
    }

    public void setJump(Drawable drawable) {
        if (this.mJumpRes != drawable) {
            this.mJumpRes = drawable;
            notifyChanged();
        }
    }

    public void setJump(int i) {
        setJump(this.mContext.getResources().getDrawable(i));
    }

    public Drawable getJump() {
        return this.mJumpRes;
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        View viewFindViewById = preferenceViewHolder.findViewById(R.id.color_preference_widget_jump);
        if (viewFindViewById != null) {
            ColorDarkModeUtil.setForceDarkAllow(viewFindViewById, false);
            Drawable drawable = this.mJumpRes;
            if (drawable != null) {
                viewFindViewById.setBackgroundDrawable(drawable);
                viewFindViewById.setVisibility(0);
            } else {
                viewFindViewById.setVisibility(8);
            }
        }
        TextView textView = (TextView) preferenceViewHolder.findViewById(R.id.color_statusText1);
        if (textView != null) {
            CharSequence charSequence = this.mStatusText1;
            if (!TextUtils.isEmpty(charSequence)) {
                textView.setText(charSequence);
                textView.setVisibility(0);
            } else {
                textView.setVisibility(8);
            }
        }
        TextView textView2 = (TextView) preferenceViewHolder.findViewById(R.id.color_statusText2);
        if (textView2 != null) {
            CharSequence charSequence2 = this.mStatusText2;
            if (!TextUtils.isEmpty(charSequence2)) {
                textView2.setText(charSequence2);
                textView2.setVisibility(0);
            } else {
                textView2.setVisibility(8);
            }
        }
        TextView textView3 = (TextView) preferenceViewHolder.findViewById(R.id.color_statusText3);
        if (textView3 != null) {
            CharSequence charSequence3 = this.mStatusText3;
            if (!TextUtils.isEmpty(charSequence3)) {
                textView3.setText(charSequence3);
                textView3.setVisibility(0);
            } else {
                textView3.setVisibility(8);
            }
        }
        TextView textView4 = (TextView) preferenceViewHolder.findViewById(R.id.assignment);
        if (textView4 != null) {
            CharSequence assignment = getAssignment();
            if (!TextUtils.isEmpty(assignment)) {
                textView4.setText(assignment);
                textView4.setVisibility(0);
            } else {
                textView4.setVisibility(8);
            }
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
