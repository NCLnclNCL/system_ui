package com.color.support.widget.navigation;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorOrientationUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTabNavigationMenuView extends ColorNavigationMenuView {
    public ColorTabNavigationMenuView(Context context) {
        this(context, null);
    }

    public ColorTabNavigationMenuView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public ColorTabNavigationMenuView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    @Override // com.color.support.widget.navigation.ColorNavigationMenuView, android.view.View
    protected void onMeasure(int i, int i2) {
        if (ColorOrientationUtil.isPortrait(getContext())) {
            int childCount = getChildCount();
            for (int i3 = 0; i3 < childCount; i3++) {
                View childAt = getChildAt(i3);
                if (childAt.getVisibility() != 8) {
                    ((RelativeLayout.LayoutParams) childAt.findViewById(R.id.icon).getLayoutParams()).addRule(14, -1);
                }
            }
        }
        super.onMeasure(i, i2);
    }
}
