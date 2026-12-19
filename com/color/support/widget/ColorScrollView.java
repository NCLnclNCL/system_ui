package com.color.support.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ScrollView;
import color.support.v7.appcompat.R;
import com.coloros.systemui.common.CommonConst;

/* JADX INFO: loaded from: classes2.dex */
class ColorScrollView extends ScrollView {
    private Context mContext;

    public ColorScrollView(Context context) {
        super(context);
        this.mContext = context;
    }

    public ColorScrollView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mContext = context;
    }

    @Override // android.widget.ScrollView, android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int measuredWidth = getMeasuredWidth();
        int measuredHeight = getMeasuredHeight();
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(measuredWidth, CommonConst.MATCH_OPPO_FREEZE_APP);
        View.MeasureSpec.makeMeasureSpec(measuredHeight, CommonConst.MATCH_OPPO_FREEZE_APP);
        int dimensionPixelOffset = this.mContext.getResources().getDimensionPixelOffset(R.dimen.color_dialog_scrollview_height);
        if (measuredHeight > dimensionPixelOffset) {
            super.onMeasure(iMakeMeasureSpec, View.MeasureSpec.makeMeasureSpec(dimensionPixelOffset, CommonConst.MATCH_OPPO_FREEZE_APP));
        }
    }
}
