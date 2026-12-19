package com.color.support.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.LinearLayout;
import color.support.v7.appcompat.R;
import com.coloros.systemui.common.CommonConst;

/* JADX INFO: loaded from: classes2.dex */
class ColorMaxLinearLayout extends LinearLayout {
    private int mLandscapeMaxHeight;
    private int mPortraitMaxHeight;

    public ColorMaxLinearLayout(Context context) {
        super(context);
    }

    public ColorMaxLinearLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorMaxLinearLayout);
        this.mPortraitMaxHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorMaxLinearLayout_portraitMaxHeight, 0);
        this.mLandscapeMaxHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorMaxLinearLayout_landscapeMaxHeight, 0);
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int measuredWidth = getMeasuredWidth();
        int measuredHeight = getMeasuredHeight();
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(measuredWidth, CommonConst.MATCH_OPPO_FREEZE_APP);
        int maxHeight = getMaxHeight();
        if (measuredHeight > maxHeight) {
            super.onMeasure(iMakeMeasureSpec, View.MeasureSpec.makeMeasureSpec(maxHeight, CommonConst.MATCH_OPPO_FREEZE_APP));
        }
    }

    private int getMaxHeight() {
        DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();
        return displayMetrics.widthPixels < displayMetrics.heightPixels ? this.mPortraitMaxHeight : this.mLandscapeMaxHeight;
    }
}
