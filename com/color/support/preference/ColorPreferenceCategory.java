package com.color.support.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceViewHolder;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorPreferenceCategory extends PreferenceCategory {
    private boolean mIsFirst;
    private int mPadding;

    public ColorPreferenceCategory(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorPreferenceCategory, 0, 0);
        this.mIsFirst = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorPreferenceCategory_isFirstCategory, false);
        this.mPadding = context.getResources().getDimensionPixelSize(R.dimen.support_preference_category_padding_top);
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // androidx.preference.PreferenceCategory, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        if (this.mIsFirst) {
            changeDividerVisibility(preferenceViewHolder, R.id.oppo_category_top_divider, 8, R.id.oppo_category_root, this.mPadding);
        } else {
            changeDividerVisibility(preferenceViewHolder, R.id.oppo_category_top_divider, 0, R.id.oppo_category_root, 0);
        }
    }

    private void changeDividerVisibility(PreferenceViewHolder preferenceViewHolder, int i, int i2, int i3, int i4) {
        View viewFindViewById = preferenceViewHolder.findViewById(i);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(i2);
            LinearLayout linearLayout = (LinearLayout) preferenceViewHolder.findViewById(i3);
            if (linearLayout != null) {
                linearLayout.setPadding(0, i4, 0, 0);
            }
        }
    }

    public void setIsFirstCategory(boolean z) {
        this.mIsFirst = z;
        notifyChanged();
    }
}
